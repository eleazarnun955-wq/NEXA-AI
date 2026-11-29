package com.eleazarcompany.nexaai

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import org.json.JSONObject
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
    Knowledge("Sexualidad y salud sexual", "Respuesta sexual humana", "El deseo y la excitación varían mucho entre personas y situaciones. No existe una frecuencia universal correcta para el deseo ni para los orgasmos. La comunicación, la comodidad, el consentimiento y la ausencia de dolor son importantes.", listOf("deseo", "excitacion", "orgasmo", "placer")),
    Knowledge("Ciencia y tecnología", "Cómo funciona una contraseña segura", "Usa contraseñas largas y únicas para cada servicio; un administrador de contraseñas ayuda a crearlas y guardarlas. Activa la autenticación en dos pasos y nunca compartas códigos de acceso.", listOf("contraseña", "seguridad", "cuenta", "privacidad")),
    Knowledge("Mundo DJ", "Estructura musical y frases", "Muchas canciones de música electrónica se organizan en frases de 8, 16 o 32 compases. Cuenta las frases y prepara la entrada o salida de una pista en un punto musical lógico, como el inicio de una nueva frase.", listOf("frases", "compases", "estructura", "intro", "outro")),
    Knowledge("Mundo DJ", "Ganancia y niveles", "Ajusta la ganancia de cada canal para mantener niveles saludables y evitar que el medidor llegue constantemente a rojo. Deja margen antes del limitador y revisa el nivel de salida principal.", listOf("ganancia", "gain", "volumen", "clip", "rojo", "niveles")),
    Knowledge("Mundo DJ", "Uso de filtros", "Un filtro pasa-altos reduce progresivamente las frecuencias graves y un pasa-bajos reduce las agudas. Úsalos con moderación durante transiciones; los movimientos extremos pueden quitar energía o producir mezclas débiles.", listOf("filtro", "pasa altos", "pasa bajos", "filter")),
    Knowledge("Mundo DJ", "Preparar una transición", "Escucha la frase de la pista que está sonando, elige un punto de entrada musical en la siguiente y revisa que sus tonalidades y energía funcionen juntas. Introduce la nueva pista gradualmente y controla los graves con el ecualizador.", listOf("transicion", "entrada", "salida", "mezcla")),
    Knowledge("Mundo DJ", "Reverb y delay", "La reverb crea una sensación de espacio y el delay repite el sonido. En una mezcla, automatiza o reduce el efecto al terminar la frase para evitar que las repeticiones se acumulen y enturbien el siguiente tema.", listOf("reverb", "reverberacion", "delay", "eco", "efectos")),
    Knowledge("Mundo DJ", "Preparar una biblioteca musical", "Organiza la música con etiquetas de género, BPM, tonalidad y energía. Usa archivos de audio obtenidos legalmente y conserva copias de seguridad de tus listas y puntos de referencia.", listOf("biblioteca musical", "organizar musica", "etiquetas", "playlists", "listas")),
    Knowledge("Mundo DJ", "Cuidado auditivo del DJ", "La exposición prolongada a música alta puede dañar la audición. Usa protección auditiva adecuada, toma descansos en lugares tranquilos y evita subir el volumen para compensar un monitoreo deficiente.", listOf("oidos", "audicion", "proteccion auditiva", "volumen alto")),
    Knowledge("Sexualidad y salud sexual", "Anatomía sexual básica", "Los cuerpos presentan variaciones naturales. La vulva incluye estructuras externas como labios y clítoris; la vagina es el canal interno. El pene, los testículos y otras estructuras también varían en tamaño y apariencia. La anatomía por sí sola no determina el placer ni la identidad.", listOf("anatomia", "vulva", "vagina", "clitoris", "pene", "testiculos")),
    Knowledge("Sexualidad y salud sexual", "Comunicación y placer", "Hablar con la pareja sobre preferencias, límites y comodidad ayuda a construir experiencias íntimas respetuosas. No hay una técnica universal: cada persona puede expresar lo que le agrada o no, y cualquiera puede detenerse en cualquier momento.", listOf("comunicacion", "pareja", "intimidad", "preferencias", "placer")),
    Knowledge("Sexualidad y salud sexual", "Lubricación y comodidad", "La lubricación puede variar por excitación, hormonas, medicamentos, estrés y etapa de vida. Un lubricante compatible con el preservativo puede reducir fricción. Si hay dolor persistente, irritación o sangrado, conviene consultar a un profesional de salud.", listOf("lubricacion", "lubricante", "sequedad", "dolor", "friccion")),
    Knowledge("Sexualidad y salud sexual", "Anticoncepción de emergencia", "La anticoncepción de emergencia puede reducir la posibilidad de embarazo después de una relación sin protección o un fallo del método. Las opciones y el tiempo de uso varían; busca orientación farmacéutica o sanitaria cuanto antes. No protege contra infecciones de transmisión sexual.", listOf("emergencia", "pastilla del dia siguiente", "anticoncepcion de emergencia")),
    Knowledge("Sexualidad y salud sexual", "Pruebas de infecciones de transmisión sexual", "Muchas ITS pueden no causar síntomas. Las pruebas adecuadas dependen del tipo de contacto y del tiempo transcurrido. Si hubo una posible exposición, solicita orientación clínica sobre qué pruebas realizar y cuándo repetirlas; evita automedicarte.", listOf("prueba", "pruebas", "its", "vih", "clamidia", "gonorrea")),
    Knowledge("Sexualidad y salud sexual", "Deseo sexual y diferencias individuales", "El deseo sexual puede cambiar con la edad, el estrés, la salud, los medicamentos y la relación. Tener poco deseo o mucho deseo no es automáticamente un problema. Si un cambio preocupa o causa malestar, puede hablarse con un profesional sin vergüenza.", listOf("libido", "deseo sexual", "poco deseo", "mucho deseo")),
    Knowledge("Sexualidad y salud sexual", "Orgasmo: variaciones normales", "No todas las personas experimentan el orgasmo de la misma manera ni en cada encuentro. No alcanzar el orgasmo no significa necesariamente que algo esté mal. La presión por lograrlo puede dificultar el disfrute; la comunicación y la comodidad importan más que cumplir una expectativa.", listOf("orgasmo", "eyaculacion", "climax", "no puedo llegar")),
    Knowledge("Sexualidad y salud sexual", "Preservativos: uso correcto", "Revisa la fecha y el empaque, abre sin objetos cortantes, coloca el preservativo antes del contacto genital y usa uno nuevo en cada práctica. No reutilices preservativos ni uses lubricantes aceitosos con látex; sigue las instrucciones del fabricante.", listOf("preservativo", "condon", "latex", "proteccion")),
    Knowledge("Educación e idiomas", "Aprender con práctica espaciada", "Divide el tema en sesiones breves, intenta recordar la información sin mirar tus notas y repasa después de intervalos crecientes. La práctica de recuperación y el repaso espaciado suelen ayudar más que releer muchas veces seguidas.", listOf("estudiar", "memoria", "aprendizaje", "repasar", "estudio")),
    Knowledge("Vida cotidiana", "Primeros pasos ante una quemadura leve", "Enfría la quemadura con agua corriente fresca durante 20 minutos. No apliques hielo, mantequilla ni remedios caseros. Busca atención urgente si es extensa, profunda, química o eléctrica, afecta cara, manos, genitales o articulaciones, o aparecen signos preocupantes.", listOf("quemadura", "primeros auxilios", "agua fria", "hielo")),
    Knowledge("Salud y bienestar", "Cuándo pedir ayuda urgente", "Ante dificultad para respirar, dolor intenso en el pecho, pérdida del conocimiento, signos de accidente cerebrovascular o hemorragia grave, llama al servicio de emergencias local. Esta biblioteca ofrece información educativa y no sustituye una valoración médica.", listOf("emergencia", "urgencias", "respirar", "dolor pecho", "desmayo"))
)

private fun knowledgeArrayToJson(entries: List<Knowledge>): JSONArray = JSONArray().apply {
    entries.forEach { entry ->
        put(JSONObject().put("area", entry.area).put("title", entry.title).put("body", entry.body)
            .put("keywords", JSONArray(entry.keywords)))
    }
}

private fun parseKnowledgePack(raw: String): List<Knowledge> {
    require(raw.length <= 5_000_000) { "El paquete supera el límite de 5 MB" }
    val root = JSONObject(raw)
    require(root.optInt("formatVersion", 0) == 1) { "Versión de paquete no compatible" }
    val array = root.getJSONArray("items")
    require(array.length() in 1..5000) { "El paquete debe contener entre 1 y 5000 fichas" }
    return List(array.length()) { index ->
        val item = array.getJSONObject(index)
        val area = item.getString("area").trim()
        val title = item.getString("title").trim()
        val body = item.getString("body").trim()
        require(area.isNotBlank() && title.isNotBlank() && body.isNotBlank()) { "Hay una ficha incompleta" }
        val keywordsJson = item.optJSONArray("keywords") ?: JSONArray()
        val keywords = List(keywordsJson.length()) { keywordsJson.getString(it).take(80) }
        Knowledge(area.take(80), title.take(160), body.take(12000), keywords)
    }
}

private fun normalize(value: String): String = value.lowercase()
    .replace("á", "a").replace("é", "e").replace("í", "i")
    .replace("ó", "o").replace("ú", "u").replace("ñ", "n")

private fun findBestKnowledgeMatch(question: String, entries: List<Knowledge>): Knowledge? {
    val query = normalize(question)
    val words = query.split(Regex("[^a-z0-9]+")).filter { it.length >= 3 }.toSet()
    if (words.isEmpty()) return null

    val ranked = entries.map { entry ->
        val title = normalize(entry.title)
        val titleWords = title.split(Regex("[^a-z0-9]+")).filter { it.length >= 3 }.toSet()
        val keywords = entry.keywords.map(::normalize).filter { it.length >= 3 }
        val keywordHits = keywords.count { key ->
            if (key.contains(" ")) query.contains(key) else key in words
        }
        val titleHits = titleWords.count { it in words }
        val phraseBonus = if (query.contains(title)) 4 else 0
        val score = keywordHits * 3 + titleHits * 2 + phraseBonus
        entry to score
    }.sortedByDescending { it.second }

    val best = ranked.firstOrNull() ?: return null
    val second = ranked.getOrNull(1)?.second ?: 0
    return best.first.takeIf { best.second >= 3 && best.second > second }
}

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
    var knowledgeEntries by remember {
        mutableStateOf(runCatching {
            val saved = prefs.getString("knowledge_pack_items", null)
            if (saved.isNullOrBlank()) starterKnowledge
            else starterKnowledge + parseKnowledgePack(JSONObject().put("formatVersion", 1)
                .put("items", JSONArray(saved)).toString())
        }.getOrDefault(starterKnowledge))
    }
    var packStatus by remember { mutableStateOf("Puedes importar o exportar paquetes de conocimiento sin reinstalar la app.") }
    var pendingExport by remember { mutableStateOf("") }
    val importPackLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val result = runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("No se pudo abrir el archivo")
                val imported = parseKnowledgePack(raw)
                val existingKeys = knowledgeEntries.map { normalize(it.area + "|" + it.title) }.toMutableSet()
                val fresh = imported.filter { entry ->
                    existingKeys.add(normalize(entry.area + "|" + entry.title))
                }
                knowledgeEntries = knowledgeEntries + fresh
                packStatus = "Paquete importado: ${fresh.size} fichas nuevas; ${imported.size - fresh.size} repetidas."
            }
            if (result.isFailure) packStatus = "No se pudo importar: ${result.exceptionOrNull()?.message ?: "archivo no válido"}"
        }
    }
    val exportPackLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val result = runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(pendingExport) }
                    ?: error("No se pudo guardar el archivo")
            }
            packStatus = if (result.isSuccess) "Paquete guardado correctamente." else "No se pudo guardar el paquete."
        }
    }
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
    LaunchedEffect(knowledgeEntries) {
        val customEntries = knowledgeEntries.drop(starterKnowledge.size)
        prefs.edit().putString("knowledge_pack_items", knowledgeArrayToJson(customEntries).toString()).apply()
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
                            Card(onClick = { selectedTopic = title; libraryQuery = ""; screen = "Biblioteca" }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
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
                        OutlinedTextField(libraryQuery, { libraryQuery = it }, label = { Text("Buscar en toda la biblioteca") }, modifier = Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { importPackLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream")) }, modifier = Modifier.weight(1f)) {
                                Text("Importar paquete")
                            }
                            OutlinedButton(onClick = {
                                pendingExport = JSONObject().put("formatVersion", 1)
                                    .put("app", "NEXA AI").put("items", knowledgeArrayToJson(knowledgeEntries)).toString(2)
                                exportPackLauncher.launch("nexa-knowledge-pack.json")
                            }, modifier = Modifier.weight(1f)) {
                                Text("Exportar paquete")
                            }
                        }
                        Text(packStatus, style = MaterialTheme.typography.bodySmall)
                        Text("${knowledgeEntries.size} fichas disponibles en este dispositivo", style = MaterialTheme.typography.labelMedium)
                        val query = normalize(libraryQuery.trim())
                        val results = knowledgeEntries.filter {
                            (selectedTopic == "Todas" || it.area == selectedTopic) &&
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
                                val match = findBestKnowledgeMatch(question, knowledgeEntries)
                                val answer = if (match != null) {
                                    "${match.title}: ${match.body}\n\nNota: esta respuesta procede de la biblioteca inicial; el modelo conversacional completo aún no está conectado."
                                } else {
                                    "Todavía no tengo una ficha local suficiente para responder eso. Puedo buscar en la biblioteca inicial, pero el modelo de IA local aún no está integrado y no quiero inventarte una respuesta."
                                }
                                val greeting = if (userName.isNotBlank()) " ${userName.trim()}," else ""
                                messages = messages + "Tú: $question" + "${nickname.ifBlank { assistantName }}:$greeting $answer"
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
