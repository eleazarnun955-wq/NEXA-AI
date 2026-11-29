package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexaApp() }
    }
}

private val topics = listOf(
    "Conocimiento general" to "Historia, geografía, cultura, matemáticas y ciencia.",
    "Mundo DJ" to "BPM, beatmatching, tonalidad, ecualización, efectos, transiciones, controladores y producción.",
    "Sexualidad y salud sexual" to "Anatomía, consentimiento, relaciones, placer, anticoncepción, ITS y bienestar sexual con respeto y sin juicios.",
    "Ciencia y tecnología" to "Física, química, biología, astronomía, informática, programación y electrónica.",
    "Educación e idiomas" to "Gramática, lectura, escritura, idiomas y aprendizaje paso a paso.",
    "Salud y bienestar" to "Información educativa, nutrición y primeros auxilios con orientación responsable.",
    "Vida cotidiana" to "Cocina, hogar, agricultura, reparaciones y herramientas.",
    "Creatividad" to "Ideas, escritura, diseño y creación musical original.",
    "Asistente personal" to "Organización, cálculos, notas y productividad."
)

@Composable
fun NexaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexa_profile", Context.MODE_PRIVATE) }
    var screen by remember { mutableStateOf("Inicio") }
    val speech = remember(context) {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Prefer Mexican Spanish; Android falls back if that locale is unavailable.
                // The selected voice is provided by the device TTS engine.
            }
        }
    }
    DisposableEffect(speech) { onDispose { speech.stop(); speech.shutdown() } }
    var gender by remember { mutableStateOf(prefs.getString("gender", "Mujer") ?: "Mujer") }
    var assistantName by remember { mutableStateOf(prefs.getString("assistantName", "NEXA") ?: "NEXA") }
    var nickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var userName by remember { mutableStateOf(prefs.getString("userName", "") ?: "") }
    var voiceEnabled by remember { mutableStateOf(prefs.getBoolean("voice", false)) }
    var prompt by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf(topics.first().first) }
    var messages by remember {
        mutableStateOf(runCatching {
            val array = JSONArray(prefs.getString("messages", "[]"))
            List(array.length()) { array.getString(it) }
        }.getOrDefault(listOf("NEXA: ¡Hola! Soy la interfaz de NEXA AI. El motor de inteligencia local todavía está en integración.")))
    }

    LaunchedEffect(gender, assistantName, nickname, userName, voiceEnabled) {
        prefs.edit().putString("gender", gender).putString("assistantName", assistantName)
            .putString("nickname", nickname).putString("userName", userName)
            .putBoolean("voice", voiceEnabled).apply()
    }
    LaunchedEffect(messages) {
        val array = JSONArray()
        messages.takeLast(150).forEach { array.put(it) }
        prefs.edit().putString("messages", array.toString()).apply()
    }

    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf("Inicio", "Chat", "Biblioteca", "Perfil").forEach { item ->
                        NavigationBarItem(
                            selected = screen == item,
                            onClick = { screen = item },
                            label = { Text(item) },
                            icon = { Text(when (item) { "Inicio" -> "⌂"; "Chat" -> "✦"; "Biblioteca" -> "▤"; else -> "☺" }) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
                Text("NEXA AI", style = MaterialTheme.typography.headlineLarge)
                Text("ELEAZAR COMPANY • Inteligencia sin fronteras. Un universo de conocimiento.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(18.dp))
                when (screen) {
                    "Inicio" -> {
                        Text("Tu universo de conocimiento", style = MaterialTheme.typography.titleLarge)
                        Text("Asistente personal • Privacidad local • Internet opcional")
                        Spacer(Modifier.height(12.dp))
                        ElevatedButton(onClick = { screen = "Chat" }, modifier = Modifier.fillMaxWidth()) { Text("✦  Conversar con ${nickname.ifBlank { assistantName }}") }
                        topics.forEach { (title, description) ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { selectedTopic = title; screen = "Biblioteca" }) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                    Text(description, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    "Perfil" -> {
                        Text("Personaliza tu asistente", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        Text("Presentación del asistente")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Hombre", "Mujer").forEach {
                                FilterChip(selected = gender == it, onClick = { gender = it }, label = { Text(if (it == "Hombre") "♂ Hombre" else "♀ Mujer") })
                            }
                        }
                        OutlinedTextField(assistantName, { assistantName = it }, label = { Text("Nombre del asistente") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(nickname, { nickname = it }, label = { Text("Apodo (opcional)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(userName, { userName = it }, label = { Text("Tu nombre (opcional)") }, modifier = Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Respuesta por voz (próximamente)")
                            Switch(checked = voiceEnabled, onCheckedChange = { voiceEnabled = it })
                        }
                        Text("Avatar hiperrealista y selección de voz están planificados; todavía no están conectados.")
                    }
                    "Biblioteca" -> {
                        Text("Biblioteca NEXA", style = MaterialTheme.typography.titleLarge)
                        Text("Área seleccionada: $selectedTopic")
                        topics.forEach { (title, description) ->
                            ListItem(headlineContent = { Text(title) }, supportingContent = { Text(description) }, modifier = Modifier.fillMaxWidth())
                        }
                        Text("Los paquetes descargables sin conexión se incorporarán después de integrar el índice y el gestor de contenidos.")
                    }
                    else -> {
                        Text("Chat con ${nickname.ifBlank { assistantName }}", style = MaterialTheme.typography.titleLarge)
                        Text("Historial guardado en este dispositivo")
                        LazyColumn(Modifier.weight(1f, fill = false).heightIn(min = 120.dp, max = 420.dp)) {
                            items(messages) { line -> Text(line, Modifier.fillMaxWidth().padding(vertical = 7.dp)) }
                        }
                        OutlinedTextField(prompt, { prompt = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Escribe tu mensaje") })
                        Button(
                            onClick = {
                                val question = prompt.trim()
                                if (question.isNotEmpty()) {
                                    val answer = "Esta versión guarda tu conversación, pero aún no tiene conectado el modelo de IA. La integración del cerebro local está pendiente."
                                    messages = messages + "Tú: $question" + "NEXA: $answer"
                                    if (voiceEnabled) {
                                        speech.language = Locale("es", "MX")
                                        speech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "nexa-answer")
                                    }
                                    prompt = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Enviar") }
                        TextButton(onClick = { messages = emptyList() }) { Text("Borrar historial") }
                    }
                }
            }
        }
    }
}
