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
    private val modelFile = File(File(appContext.filesDir, "models").apply { mkdirs() }, MODEL_FILE)
    @Volatile private var engine: Engine? = null
    @Volatile private var conversation: Conversation? = null
    @Volatile private var loading = false
    @Volatile private var references = 0

    @Synchronized fun retain() { references++ }
    @Synchronized fun release() { references = (references - 1).coerceAtLeast(0) }

    fun hasModel(): Boolean = modelFile.isFile && modelFile.length() > 500_000_000L

    fun initialize(ready: () -> Unit, failed: (String) -> Unit) {
        if (!hasModel()) {
            main.post { failed("Primero instala el modelo conversacional local.") }
            return
        }
        if (conversation != null) {
            main.post { ready() }
            return
        }
        synchronized(this) {
            if (loading) return
            loading = true
        }
        io.execute {
            try {
                val createdEngine = Engine(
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
                            "Eres NEXA, un asistente personal conversacional en español de México. " +
                            "Contesta exactamente lo que te preguntan, primero con la respuesta directa. " +
                            "Sé natural, cálida, clara y breve; amplía solo si te lo piden. " +
                            "Mantén el contexto de la conversación. No hables de tu arquitectura ni de que eres un modelo. " +
                            "No inventes datos: reconoce la incertidumbre y pide el dato que falte. " +
                            "Cuando te pidan matemáticas, muestra resultados claros y verifica las operaciones."
                        ),
                        samplerConfig = SamplerConfig(topK = 20, topP = 0.9, temperature = 0.65),
                        maxOutputToken = 384
                    )
                )
                engine = createdEngine
                conversation = createdConversation
                main.post { ready() }
            } catch (error: Throwable) {
                runCatching { engine?.close() }
                engine = null
                conversation = null
                main.post { failed("No pude iniciar el modelo en este teléfono: ${error.message ?: "error de memoria o compatibilidad"}.") }
            } finally {
                loading = false
            }
        }
    }

    fun send(prompt: String, update: (String) -> Unit, complete: (String) -> Unit, failed: (String) -> Unit) {
        val activeConversation = conversation
        if (activeConversation == null) {
            main.post { failed("El modelo conversacional todavía no está listo.") }
            return
        }
        io.execute {
            val answer = StringBuilder()
            try {
                activeConversation.sendMessageAsync(prompt, object : MessageCallback {
                    override fun onMessage(message: Message) {
                        val chunk = message.toString()
                        if (chunk.isNotEmpty()) {
                            answer.append(chunk)
                            main.post { update(answer.toString()) }
                        }
                    }
                    override fun onDone() {
                        val finalAnswer = answer.toString().trim()
                        main.post {
                            if (finalAnswer.isNotBlank()) complete(finalAnswer)
                            else failed("No recibí una respuesta. Inténtalo otra vez.")
                        }
                    }
                    override fun onError(throwable: Throwable) {
                        main.post { failed("Ocurrió un problema al generar la respuesta: ${throwable.message ?: "error local"}.") }
                    }
                })
            } catch (error: Throwable) {
                main.post { failed("No pude procesar esa pregunta: ${error.message ?: "error local"}.") }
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
