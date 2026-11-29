package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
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

private data class Knowledge(val area: String, val title: String, val body: String, val keywords: List<String>)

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

private val starterKnowledge = listOf(
    Knowledge("Mundo DJ", "Qué son los BPM", "BPM significa beats por minuto: indica cuántos pulsos tiene una pieza musical en un minuto. Para mezclar dos temas, iguala gradualmente sus BPM y escucha que los golpes principales coincidan.", listOf("bpm", "beats", "tempo", "velocidad")),
    Knowledge("Mundo DJ", "Beatmatching básico", "El beatmatching consiste en sincronizar el tempo y los golpes de dos canciones. Ajusta el pitch para acercar los BPM y usa el jog wheel para corregir pequeños desfases; practica con frases musicales de 8 o 16 compases.", listOf("beatmatching", "sincronizar", "mezclar", "jog")),
    Knowledge("Mundo DJ", "Ecualización al mezclar", "La ecualización separa graves, medios y agudos. En una transición evita mantener dos líneas de bajo fuertes al mismo tiempo: intercambia los graves de forma gradual y escucha siempre la mezcla completa.", listOf("ecualizacion", "eq", "graves", "medios", "agudos")),
    Knowledge("Mundo DJ", "Mezcla armónica", "La mezcla armónica busca combinar canciones cuyas tonalidades sean compatibles. La rueda Camelot es una ayuda práctica, pero no sustituye al oído: prueba la transición y evita forzarla si las melodías chocan.", listOf("tonalidad", "armonica", "camelot", "key")),
    Knowledge("Sexualidad y salud sexual", "Consentimiento", "El consentimiento debe ser libre, informado, específico, entusiasta y reversible. Todas las personas pueden cambiar de opinión en cualquier momento. El silencio, la presión o estar incapacitado no equivalen a consentimiento.", listOf("consentimiento", "permiso", "limites", "presion")),
    Knowledge("Sexualidad y salud sexual", "Anticoncepción y prevención de ITS", "Hay distintos métodos anticonceptivos; el preservativo externo o interno ayuda a reducir el riesgo de muchas infecciones de transmisión sexual y también puede prevenir embarazos. La elección del método depende de cada persona y conviene recibir orientación sanitaria confidencial.", listOf("anticoncepcion", "condon", "preservativo", "its", "infecciones")),
    Knowledge("Sexualidad y salud sexual", "Respuesta sexual humana", "El deseo y la excitación varían mucho entre personas y situaciones. No existe una frecuencia universal correcta para el deseo ni para los orgasmos. La comunicación, la comodidad, el consentimiento y la ausencia de dolor son importantes.", listOf("deseo", "excitacion", "orgasmo", "placer", "sexual")),
    Knowledge("Ciencia y tecnología", "Cómo funciona una contraseña segura", "Usa contraseñas largas y únicas para cada servicio; un administrador de contraseñas ayuda a crearlas y guardarlas. Activa la autenticación en dos pasos y nunca compartas códigos de acceso.", listOf("contraseña", "seguridad", "cuenta", "privacidad"))
)

private fun normalize(value: String): String = value.lowercase()
    .replace("á", "a").replace("é", "e").replace("í", "i")
    .replace("ó", "o").replace("ú", "u").replace("ñ", "n")

@Composable
fun NexaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexa_profile", Context.MODE_PRIVATE) }
    var screen by remember { mutableStateOf("Inicio") }
    var speechReady by remember { mutableStateOf(false) }
    val speech = remember(context) {
        TextToSpeech(context) { status ->
            speechReady = status == TextToSpeech.SUCCESS
        }
    }
    DisposableEffect(speech) { onDispose { speech.stop(); speech.shutdown() } }
    LaunchedEffect(speechReady) { if (speechReady) speech.language = Locale("es", "MX") }

    var gender by remember { mutableStateOf(prefs.getString("gender", "Mujer") ?: "Mujer") }
    var assistantName by remember { mutableStateOf(prefs.getString("assistantName", "NEXA") ?: "NEXA") }
    var nickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var userName by remember { mutableStateOf(prefs.getString("userName", "") ?: "") }
    var voiceEnabled by remember { mutableStateOf(prefs.getBoolean("voice", false)) }
    var prompt by remember { mutableStateOf("") }
    var libraryQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("Todas") }
    var messages by remember {
        mutableStateOf(runCatching {
            val array = JSONArray(prefs.getString("messages", "[]"))
            List(array.length()) { array.getString(it) }
        }.getOrDefault(listOf("NEXA: ¡Hola! Estoy preparando mi biblioteca local. El modelo conversacional todavía no está integrado.")))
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
        Scaffold(bottomBar = {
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
        }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
                Text("NEXA AI", style = MaterialTheme.typography.headlineLarge)
                Text("ELEAZAR COMPANY • Inteligencia sin fronteras. Un universo de conocimiento.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(18.dp))
                when (screen) {
                    "Inicio" -> {
                        Text("Tu universo de conocimiento", style = MaterialTheme.typography.titleLarge)
                        Text("Asistente personal • Biblioteca inicial local • Internet opcional")
                        Spacer(Modifier.height(12.dp))
                        ElevatedButton(onClick = { screen = "Chat" }, modifier = Modifier.fillMaxWidth()) {
                            Text("✦  Conversar con ${nickname.ifBlank { assistantName }}")
                        }
                        topics.forEach { (title, description) ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { selectedTopic = title; libraryQuery = ""; screen = "Biblioteca" }) {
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
                            Column(Modifier.weight(1f)) {
                                Text("Leer respuestas en voz alta")
                                Text(if (speechReady) "Voz en español del dispositivo" else "Motor de voz del dispositivo iniciando", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = voiceEnabled, onCheckedChange = { voiceEnabled = it; if (!it) speech.stop() })
                        }
                        Text("La apariencia hiperrealista y la selección de voces/personajes aún requieren integrar sus recursos.")
                    }
                    "Biblioteca" -> {
                        Text("Biblioteca NEXA", style = MaterialTheme.typography.titleLarge)
                        Text("Explora por tema o busca en todas las fichas")
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (listOf("Todas") + topics.map { it.first }).forEach { area ->
                                FilterChip(selected = selectedTopic == area, onClick = { selectedTopic = area }, label = { Text(area) })
                            }
                        }
                        OutlinedTextField(libraryQuery, { libraryQuery = it }, label = { Text("Buscar en la biblioteca inicial") }, modifier = Modifier.fillMaxWidth())
                        val query = normalize(libraryQuery.trim())
                        val results = starterKnowledge.filter {
                            (selectedTopic == "Todas" || it.area == selectedTopic || query.isNotBlank()) &&
                                (query.isBlank() || normalize(it.title + " " + it.body + " " + it.keywords.joinToString(" ")).contains(query))
                        }
                        if (results.isEmpty()) Text("No hay una ficha inicial que coincida. La biblioteca se ampliará con paquetes de conocimiento.")
                        results.forEach { entry ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(entry.area, style = MaterialTheme.typography.labelMedium)
                                    Text(entry.title, style = MaterialTheme.typography.titleMedium)
                                    Text(entry.body)
                                }
                            }
                        }
                        Text("Estas fichas son contenido inicial local; todavía no equivalen a una enciclopedia completa ni a un modelo de IA.")
                    }
                    else -> {
                        Text("Chat con ${nickname.ifBlank { assistantName }}", style = MaterialTheme.typography.titleLarge)
                        Text("Historial guardado en este dispositivo")
                        LazyColumn(Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 420.dp)) {
                            items(messages) { line -> Text(line, Modifier.fillMaxWidth().padding(vertical = 7.dp)) }
                        }
                        OutlinedTextField(prompt, { prompt = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Escribe tu mensaje") })
                        Button(onClick = {
                            val question = prompt.trim()
                            if (question.isNotEmpty()) {
                                val normalized = normalize(question)
                                val match = starterKnowledge.firstOrNull { entry ->
                                    entry.keywords.any { normalized.contains(normalize(it)) } ||
                                        normalized.contains(normalize(entry.title))
                                }
                                val answer = if (match != null) {
                                    "${match.title}: ${match.body}\n\nNota: esta respuesta procede de la biblioteca inicial; el modelo conversacional completo aún no está conectado."
                                } else {
                                    "Todavía no tengo una ficha local suficiente para responder eso. Puedo buscar en la biblioteca inicial, pero el modelo de IA local aún no está integrado y no quiero inventarte una respuesta."
                                }
                                val greeting = if (userName.isNotBlank()) " ${userName.trim()}," else ""\n                                messages = messages + "Tú: $question" + "${nickname.ifBlank { assistantName }}:$greeting $answer"
                                if (voiceEnabled && speechReady) speech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "nexa-answer")
                                prompt = ""
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Enviar") }
                        TextButton(onClick = { messages = emptyList(); speech.stop() }) { Text("Borrar historial") }
                    }
                }
            }
        }
    }
}
