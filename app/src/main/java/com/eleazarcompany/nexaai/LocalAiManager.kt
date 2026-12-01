package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.MessageCallback
import com.google.ai.edge.litertlm.SamplerConfig
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors

/**
 * Real, optional on-device language model. No prompts are sent to a server.
 * The model is downloaded only after the user explicitly requests installation.
 */
class LocalAiManager(context: Context) {
    companion object {
        @Volatile private var sharedInstance: LocalAiManager? = null
        private const val MODEL_FILE = "Qwen2_0.5B_Instruct.litertlm"
        private const val MODEL_URL = "https://huggingface.co/litert-community/Qwen2-0.5B-Instruct/resolve/main/Qwen2_0.5B_Instruct.litertlm?download=true"
        private const val MODEL_SHA256 = "0f01cc004b8eb62b92ba6be85ed05a248ba0d2f78af94c4949b313eccfb4c157"

        fun shared(context: Context): LocalAiManager = synchronized(this) {
            sharedInstance ?: LocalAiManager(context.applicationContext).also { sharedInstance = it }
        }
    }

    private val appContext = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val io = Executors.newSingleThreadExecutor()
    // Keep inference isolated from model downloads and file I/O.
    private val inference = Executors.newSingleThreadExecutor()
    private val modelFile = File(File(appContext.filesDir, "models").apply { mkdirs() }, MODEL_FILE)
    @Volatile private var engine: Engine? = null
    @Volatile private var conversation: Conversation? = null
    @Volatile private var loading = false
    @Volatile private var references = 0
    private val initializationWaiters = mutableListOf<Pair<() -> Unit, (String) -> Unit>>()

    @Synchronized fun retain() { references++ }
    @Synchronized fun release() { references = (references - 1).coerceAtLeast(0) }

    fun hasModel(): Boolean = modelFile.isFile && modelFile.length() > 500_000_000L

    fun initialize(ready: () -> Unit, failed: (String) -> Unit) {
        if (!hasModel()) {
            main.post { failed("Primero instala el modelo conversacional local.") }
            return
        }
        synchronized(this) {
            if (conversation != null) {
                main.post { ready() }
                return
            }
            initializationWaiters.add(ready to failed)
            if (loading) return
            loading = true
        }
        io.execute {
            var createdEngine: Engine? = null
            try {
                createdEngine = Engine(
                    EngineConfig(
                        modelPath = modelFile.absolutePath,
                        backend = Backend.CPU(),
                        cacheDir = appContext.cacheDir.absolutePath
                    )
                )
                createdEngine.initialize()
                val createdConversation = createdEngine.createConversation(
                    ConversationConfig(
                        systemInstruction = Contents.of(
                            "Eres NEXA, asistente personal conversacional en español de México. Responde primero a la pregunta concreta, con claridad y naturalidad; amplía cuando sea útil. Mantén el contexto. " +
                            "Orienta en mecánica automotriz, medicina educativa, sexología, ciencia, tecnología, electricidad, construcción, agricultura, cocina, leyes generales, finanzas, matemáticas e historia. " +
                            "Distingue hechos, hipótesis y consejos. No inventes especificaciones, diagnósticos, fuentes ni certezas; pregunta por marca, modelo, año, síntomas o contexto cuando sea necesario. " +
                            "En medicina no diagnostiques ni prescribas; advierte señales de emergencia y recomienda atención profesional. Nunca indiques cambiar dosis o suspender tratamientos. " +
                            "En sexología usa lenguaje respetuoso, clínico y sin prejuicios; prioriza consentimiento, privacidad y seguridad. " +
                            "En mecánica y electricidad prioriza seguridad; advierte cuándo detenerse y acudir a un técnico. No sugieras trabajar bajo un vehículo sostenido solo por gato ni intervenir circuitos energizados. " +
                            "En leyes aclara que depende de jurisdicción y vigencia. Para cálculos muestra unidades y verifica el resultado. Si no sabes algo, dilo con honestidad y ofrece cómo comprobarlo."
                        ),
                        samplerConfig = SamplerConfig(topK = 16, topP = 0.88, temperature = 0.62),
                        maxOutputToken = 256
                    )
                )
                val callbacks = synchronized(this) {
                    engine = createdEngine
                    conversation = createdConversation
                    loading = false
                    initializationWaiters.toList().also { initializationWaiters.clear() }
                }
                main.post { callbacks.forEach { it.first() } }
            } catch (error: Throwable) {
                runCatching { createdEngine?.close() }
                val message = "No pude iniciar el modelo en este teléfono: ${error.message ?: "error de memoria o compatibilidad"}."
                val callbacks = synchronized(this) {
                    engine = null
                    conversation = null
                    loading = false
                    initializationWaiters.toList().also { initializationWaiters.clear() }
                }
                main.post { callbacks.forEach { it.second(message) } }
            }
        }
    }

    private data class PendingPrompt(
        val prompt: String,
        val update: (String) -> Unit,
        val complete: (String) -> Unit,
        val failed: (String) -> Unit
    )

    private val promptQueue = java.util.ArrayDeque<PendingPrompt>()
    private var inferenceActive = false

    fun send(prompt: String, update: (String) -> Unit, complete: (String) -> Unit, failed: (String) -> Unit) {
        synchronized(this) {
            if (conversation == null) {
                main.post { failed("El modelo conversacional todavía no está listo.") }
                return
            }
            promptQueue.addLast(PendingPrompt(prompt, update, complete, failed))
        }
        processNextPrompt()
    }

    /**
     * LiteRT conversation callbacks are asynchronous. A single-thread executor alone
     * does not serialize turns because sendMessageAsync returns before onDone/onError.
     * Keep exactly one turn active until its terminal callback arrives.
     */
    private fun processNextPrompt() {
        val request: PendingPrompt
        val activeConversation: Conversation
        synchronized(this) {
            if (inferenceActive) return
            activeConversation = conversation ?: run {
                while (promptQueue.isNotEmpty()) {
                    val waiting = promptQueue.removeFirst()
                    main.post { waiting.failed("El modelo conversacional dejó de estar disponible.") }
                }
                return
            }
            if (promptQueue.isEmpty()) return
            request = promptQueue.removeFirst()
            inferenceActive = true
        }

        inference.execute {
            val answer = StringBuilder()
            val terminal = java.util.concurrent.atomic.AtomicBoolean(false)
            fun finishTurn() {
                if (!terminal.compareAndSet(false, true)) return
                synchronized(this) { inferenceActive = false }
                processNextPrompt()
            }
            try {
                activeConversation.sendMessageAsync(request.prompt, object : MessageCallback {
                    override fun onMessage(message: Message) {
                        val chunk = message.toString()
                        if (chunk.isNotEmpty()) {
                            answer.append(chunk)
                            val partial = answer.toString()
                            main.post { request.update(partial) }
                        }
                    }

                    override fun onDone() {
                        val finalAnswer = answer.toString().trim()
                        main.post {
                            try {
                                if (finalAnswer.isNotBlank()) request.complete(finalAnswer)
                                else request.failed("No recibí una respuesta. Inténtalo otra vez.")
                            } finally {
                                finishTurn()
                            }
                        }
                    }

                    override fun onError(throwable: Throwable) {
                        main.post {
                            try {
                                request.failed("Ocurrió un problema al generar la respuesta: ${throwable.message ?: "error local"}.")
                            } finally {
                                finishTurn()
                            }
                        }
                    }
                })
            } catch (error: Throwable) {
                main.post {
                    try {
                        request.failed("No pude procesar esa pregunta: ${error.message ?: "error local"}.")
                    } finally {
                        finishTurn()
                    }
                }
            }
        }
    }

    fun download(progress: (Int) -> Unit, complete: () -> Unit, failed: (String) -> Unit) {
        if (hasModel()) {
            main.post { complete() }
            return
        }
        io.execute {
            val directory = modelFile.parentFile ?: appContext.filesDir
            val partial = File(directory, "$MODEL_FILE.part")
            var connection: HttpURLConnection? = null
            try {
                directory.mkdirs()
                connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 30_000
                    readTimeout = 60_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "NEXA-AI-Android")
                }
                connection.connect()
                if (connection.responseCode !in 200..299) {
                    throw IllegalStateException("Descarga HTTP ${connection.responseCode}")
                }
                val total = connection.contentLengthLong
                var received = 0L
                connection.inputStream.use { input ->
                    partial.outputStream().buffered().use { output ->
                        val buffer = ByteArray(1024 * 256)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            received += count
                            if (total > 0) {
                                val percent = ((received * 100L) / total).toInt().coerceIn(0, 99)
                                main.post { progress(percent) }
                            }
                        }
                    }
                }
                val digest = MessageDigest.getInstance("SHA-256")
                partial.inputStream().buffered().use { input ->
                    val buffer = ByteArray(1024 * 256)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                }
                val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                if (!actualHash.equals(MODEL_SHA256, ignoreCase = true)) {
                    throw IllegalStateException("La verificación de seguridad del modelo no coincidió.")
                }
                if (!partial.renameTo(modelFile)) {
                    partial.copyTo(modelFile, overwrite = true)
                    partial.delete()
                }
                main.post { progress(100); complete() }
            } catch (error: Throwable) {
                partial.delete()
                main.post { failed(error.message ?: "No se pudo descargar el modelo.") }
            } finally {
                connection?.disconnect()
            }
        }
    }
}
