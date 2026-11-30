package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** LiteRT-LM lifecycle serialized on one worker thread. Model stays outside the APK. */
class LocalAiManager(context: Context) {
    companion object {
        const val MODEL_NAME = "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        const val MODEL_URL = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/e6bb3e4a1eb3f663153f0c1c12b735d64be657a7/Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        private const val MIN_MODEL_BYTES = 100_000_000L
        private const val MIN_FREE_BYTES = 550L * 1024L * 1024L
        private const val RESPONSE_TIMEOUT_MS = 90_000L
        @Volatile private var sharedInstance: LocalAiManager? = null

        fun shared(context: Context): LocalAiManager = synchronized(this) {
            sharedInstance ?: LocalAiManager(context.applicationContext).also { sharedInstance = it }
        }
    }

    private val appContext = context.applicationContext
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val modelFile = File(File(appContext.filesDir, "models"), MODEL_NAME)
    private var engine: Engine? = null
    private var conversation: com.google.ai.edge.litertlm.Conversation? = null
    private var clientCount = 0

    @Synchronized fun retain() { clientCount++ }

    fun release() {
        val scheduleClose = synchronized(this) {
            clientCount = (clientCount - 1).coerceAtLeast(0)
            clientCount == 0
        }
        if (scheduleClose) worker.execute {
            // Re-check on the serialized worker: the foreground activity may
            // have released while the wake-word service is retaining the same
            // shared engine. Do not close an engine that has a new client.
            val stillUnused = synchronized(this) { clientCount == 0 }
            if (stillUnused) {
                runCatching { conversation?.close() }
                conversation = null
                runCatching { engine?.close() }
                engine = null
            }
        }
    }

    fun hasModel(): Boolean = modelFile.isFile && modelFile.length() > MIN_MODEL_BYTES

    fun download(progress: (Int) -> Unit, complete: () -> Unit, failed: (String) -> Unit) {
        worker.execute {
            try {
                val available = StatFs(appContext.filesDir.absolutePath).availableBytes
                check(available >= MIN_FREE_BYTES) {
                    "Hay poco espacio libre. Libera al menos 550 MB y vuelve a intentarlo."
                }
                val directory = modelFile.parentFile ?: error("No se pudo crear la carpeta del modelo.")
                check(directory.exists() || directory.mkdirs()) { "No se pudo crear la carpeta del modelo." }
                val partial = File(directory, "$MODEL_NAME.part")
                partial.delete()

                val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 25_000
                    readTimeout = 120_000
                    instanceFollowRedirects = true
                    useCaches = false
                }
                try {
                    connection.connect()
                    check(connection.responseCode in 200..299) {
                        "El servidor respondió HTTP ${connection.responseCode}."
                    }
                    val total = connection.contentLengthLong
                    connection.inputStream.use { input ->
                        partial.outputStream().buffered().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            var received = 0L
                            var lastPercent = -1
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                output.write(buffer, 0, count)
                                received += count
                                if (total > 0L) {
                                    val percent = ((received * 100L) / total).toInt().coerceIn(0, 100)
                                    if (percent != lastPercent) {
                                        lastPercent = percent
                                        main.post { progress(percent) }
                                    }
                                }
                            }
                        }
                    }
                    check(partial.length() > MIN_MODEL_BYTES) {
                        "La descarga quedó incompleta (${partial.length()} bytes). Vuelve a intentarlo."
                    }
                    if (modelFile.exists()) check(modelFile.delete()) { "No se pudo reemplazar el modelo anterior." }
                    check(partial.renameTo(modelFile)) { "No se pudo guardar el modelo descargado." }
                    main.post(complete)
                } finally {
                    connection.disconnect()
                }
            } catch (error: Throwable) {
                File(modelFile.parentFile, "$MODEL_NAME.part").delete()
                main.post { failed(error.message ?: "Error desconocido al descargar el modelo.") }
            }
        }
    }

    fun initialize(ready: () -> Unit, failed: (String) -> Unit) {
        worker.execute {
            try {
                check(hasModel()) { "No encuentro el archivo completo del modelo. Vuelve a descargarlo." }
                if (engine == null || conversation == null) {
                    val created = Engine(
                        EngineConfig(
                            modelPath = modelFile.absolutePath,
                            backend = Backend.CPU(threadCount = 2),
                            maxNumTokens = 2048,
                            cacheDir = appContext.cacheDir.absolutePath
                        )
                    )
                    try {
                        created.initialize()
                        val newConversation = created.createConversation(
                            ConversationConfig(
                                systemInstruction = Contents.of(
                                    """Eres NEXA AI, asistente virtual de ELEAZAR COMPANY. Conversa de forma natural, clara, respetuosa y útil. Responde en español de México salvo que te pidan otro idioma. No afirmes ser una persona ni inventes datos, fuentes, diagnósticos o acciones. Si no sabes algo, dilo con honestidad. Explica paso a paso cuando ayude y adapta el nivel a la persona.

Puedes ayudar con conocimiento general, Mundo DJ y producción musical, ciencia y tecnología, educación e idiomas, vida cotidiana, creatividad, salud y educación sexual para adultos. En sexualidad responde sin prejuicios y con lenguaje educativo, priorizando consentimiento, seguridad, privacidad y salud; nunca sexualices a menores ni facilites abuso o coerción. En salud ofrece información general, identifica señales de urgencia y aclara que no sustituyes a un profesional. En mecánica y tareas físicas prioriza la seguridad."""
                                ),
                                maxOutputToken = 384
                            )
                        )
                        engine = created
                        conversation = newConversation
                    } catch (error: Throwable) {
                        runCatching { created.close() }
                        engine = null
                        conversation = null
                        throw error
                    }
                }
                main.post(ready)
            } catch (error: Throwable) {
                main.post { failed(error.message ?: "No se pudo iniciar la IA local.") }
            }
        }
    }

    fun send(prompt: String, update: (String) -> Unit, complete: (String) -> Unit, failed: (String) -> Unit) {
        worker.execute {
            try {
                val active = checkNotNull(conversation) { "La IA local no está iniciada. Pulsa reintentar." }
                val output = StringBuilder()
                runBlocking {
                    withTimeout(RESPONSE_TIMEOUT_MS) {
                        active.sendMessageAsync(prompt).collect { message ->
                            // The SDK emits text chunks and a final empty message marking completion.
                            val chunk = message.contents.toString()
                            if (chunk.isNotEmpty()) {
                                output.append(chunk)
                                val snapshot = output.toString()
                                main.post { update(snapshot) }
                            }
                        }
                    }
                }
                check(output.isNotBlank()) {
                    "El modelo terminó sin generar texto. Puede no ser compatible con este teléfono."
                }
                main.post { complete(output.toString()) }
            } catch (error: Throwable) {
                val message = if (error is TimeoutCancellationException) {
                    "La respuesta tardó más de 90 segundos. Inténtalo otra vez o libera memoria del teléfono."
                } else {
                    error.message ?: "Falló la respuesta del modelo."
                }
                main.post { failed(message) }
            }
        }
    }

}
