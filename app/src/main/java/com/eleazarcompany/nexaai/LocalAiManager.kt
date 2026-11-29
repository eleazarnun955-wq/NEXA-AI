package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** LiteRT-LM lifecycle serialized on one worker thread. The model stays outside the APK. */
class LocalAiManager(context: Context) {
    companion object {
        const val MODEL_NAME = "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        const val MODEL_URL = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/e6bb3e4a1eb3f663153f0c1c12b735d64be657a7/Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
    }

    private val appContext = context.applicationContext
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val modelFile = File(File(appContext.filesDir, "models"), MODEL_NAME)
    private var engine: Engine? = null
    private var conversation: com.google.ai.edge.litertlm.Conversation? = null

    fun hasModel(): Boolean = modelFile.exists() && modelFile.length() > 100_000_000L

    fun download(progress: (Int) -> Unit, complete: () -> Unit, failed: (String) -> Unit) {
        worker.execute {
            try {
                modelFile.parentFile?.mkdirs()
                val partial = File(modelFile.parentFile, "${MODEL_NAME}.part")
                val connection = URL(MODEL_URL).openConnection() as HttpURLConnection
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.instanceFollowRedirects = true
                try {
                    connection.connect()
                    check(connection.responseCode in 200..299) { "HTTP ${connection.responseCode}" }
                    val total = connection.contentLengthLong
                    connection.inputStream.use { input ->
                        partial.outputStream().buffered().use { output ->
                            val buffer = ByteArray(65536)
                            var received = 0L
                            var last = -1
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                output.write(buffer, 0, count)
                                received += count
                                if (total > 0) {
                                    val percent = ((received * 100) / total).toInt().coerceIn(0, 100)
                                    if (percent != last) {
                                        last = percent
                                        main.post { progress(percent) }
                                    }
                                }
                            }
                        }
                    }
                    check(partial.length() > 100_000_000L) { "El archivo descargado parece incompleto." }
                    if (modelFile.exists()) modelFile.delete()
                    check(partial.renameTo(modelFile)) { "No se pudo guardar el modelo." }
                    main.post(complete)
                } finally {
                    connection.disconnect()
                }
            } catch (error: Throwable) {
                File(modelFile.parentFile, "${MODEL_NAME}.part").delete()
                main.post { failed(error.message ?: "Error al descargar el modelo.") }
            }
        }
    }

    fun initialize(ready: () -> Unit, failed: (String) -> Unit) {
        worker.execute {
            try {
                check(hasModel()) { "Primero descarga el modelo." }
                if (engine == null) {
                    val created = Engine(EngineConfig(
                        modelPath = modelFile.absolutePath,
                        backend = Backend.CPU(),
                        cacheDir = appContext.cacheDir.absolutePath
                    ))
                    try {
                        created.initialize()
                        engine = created
                        conversation = created.createConversation()
                    } catch (error: Throwable) {
                        runCatching { created.close() }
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
                val active = checkNotNull(conversation) { "La IA local no está iniciada." }
                val output = StringBuilder()
                runBlocking {
                    withTimeout(90_000L) {
                        active.sendMessageAsync(prompt).collect { message ->
                            val chunk = message.contents.toString()
                            if (chunk.isNotBlank()) {
                                output.append(chunk)
                                val snapshot = output.toString()
                                main.post { update(snapshot) }
                            }
                        }
                    }
                }
                check(output.isNotBlank()) { "El modelo terminó sin generar texto. Revisa la compatibilidad del modelo o vuelve a intentarlo." }
                main.post { complete(output.toString()) }
            } catch (error: Throwable) {
                main.post { failed(error.message ?: "Falló la respuesta del modelo.") }
            }
        }
    }

    fun close() {
        worker.execute {
            runCatching { conversation?.close() }
            conversation = null
            runCatching { engine?.close() }
            engine = null
            worker.shutdown()
        }
    }
}
