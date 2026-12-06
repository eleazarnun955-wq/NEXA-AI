package com.eleazarcompany.nexaai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Opt-in name listener. The user must start it while NEXA is visible and
 * RECORD_AUDIO has been granted. Android/provider and OEM battery policies
 * may interrupt recognition. This is not speaker-biometric authentication.
 */
class WakeWordService : Service(), RecognitionListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var listening = false
    private var pendingReply: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private val retryPolicy = VoiceRetryPolicy()
    private lateinit var localAi: LocalAiManager
    private var awaitingQuestion = false
    private var processingQuestion = false
    private var usingOnDeviceRecognition = false
    // Avoid processing the same utterance twice when a partial transcript wakes NEXA.
    private var wakeHandledThisUtterance = false
    private val prefs by lazy { getSharedPreferences("nexa_profile", MODE_PRIVATE) }
    private val casaScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        localAi = LocalAiManager.shared(this)
        localAi.retain()
        val notification: Notification = buildNotification(
            "${assistantDisplayName()} está escuchando",
            "Escucha activada. Di el nombre que configuraste."
        )
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID, notification,
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
        )
        prefs.edit().putBoolean("wakeListening", true).apply()
        sendStatus(true, "Escucha activa. Di el nombre que configuraste.")
        tts = TextToSpeech(this) { status ->
            val engine = tts
            ttsReady = status == TextToSpeech.SUCCESS && engine != null && configureSpanishVoice(engine)
            if (ttsReady) {
                sendStatus(true, "Voz en español preparada.")
                val reply = pendingReply
                if (reply != null) speakWakeReply(reply)
            } else {
                sendStatus(true, "El motor de voz en español no está disponible; revisa los datos de voz del teléfono.")
                if (pendingReply != null) {
                    pendingReply = null
                    scheduleRetry()
                }
            }
        }.also { engine ->
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    handler.postDelayed({ startListening() }, 350L)
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    scheduleRetry()
                }
            })
        }

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            if (!createRecognizer()) {
                sendStatus(false, "No se pudo preparar el reconocimiento de voz.")
                stopSelf()
            } else {
                val mode = if (usingOnDeviceRecognition) "Reconocimiento local seleccionado." else "Reconocimiento del sistema seleccionado; se solicita modo sin conexión si está disponible."
                sendStatus(true, mode)
                startListening()
            }
        } else {
            sendStatus(false, "Este teléfono no tiene un servicio de reconocimiento de voz disponible.")
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    /** Configure Spanish (Mexico) TTS, falling back to generic Spanish if needed. */
    private fun configureSpanishVoice(engine: TextToSpeech): Boolean {
        val mexicanSpanish = Locale("es", "MX")
        var languageStatus = engine.setLanguage(mexicanSpanish)
        if (languageStatus == TextToSpeech.LANG_MISSING_DATA ||
            languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
            languageStatus = engine.setLanguage(Locale("es"))
        }
        if (languageStatus == TextToSpeech.LANG_MISSING_DATA ||
            languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) return false

        engine.setSpeechRate(0.96f)
        engine.setPitch(1.0f)
        val wantedGender = prefs.getString("gender", "Mujer")
            .orEmpty().let { if (it.equals("Hombre", true)) "male" else "female" }
        val spanishVoice = engine.voices?.firstOrNull { voice ->
            voice.locale.language == "es" &&
                voice.features.any { it.contains("gender=$wantedGender", ignoreCase = true) }
        }
        if (spanishVoice != null) runCatching { engine.voice = spanishVoice }
        return true
    }

    private fun sendStatus(active: Boolean, message: String) {
        sendBroadcast(
            Intent(ACTION_STATUS).setPackage(packageName)
                .putExtra(EXTRA_ACTIVE, active)
                .putExtra(EXTRA_MESSAGE, message)
        )
    }

    private fun buildNotification(title: String, message: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0,
                    Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(title)
            .setContentText(message)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

    /**
     * Rebuild the Android speech provider after transient binder/client/server failures.
     * Some OEM recognition services leave a recognizer unusable after these errors.
     */
    private fun createRecognizer(): Boolean {
        return runCatching {
            runCatching { recognizer?.cancel(); recognizer?.destroy() }
            recognizer = null
            val onDeviceAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                runCatching { SpeechRecognizer.isOnDeviceRecognitionAvailable(this) }.getOrDefault(false)
            val localRecognizer = if (onDeviceAvailable) {
                runCatching { SpeechRecognizer.createOnDeviceSpeechRecognizer(this) }.getOrNull()
            } else null
            if (localRecognizer != null) {
                recognizer = localRecognizer
                usingOnDeviceRecognition = true
            } else {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                usingOnDeviceRecognition = false
            }
            recognizer?.setRecognitionListener(this)
            recognizer != null
        }.getOrElse {
            recognizer = null
            false
        }
    }

    private fun startListening() {
        if (listening || recognizer == null) return
        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1300L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 450L)
        }
        runCatching {
            listening = true
            recognizer?.startListening(request)
        }.onFailure {
            listening = false
            // A synchronous provider failure can leave a non-null but unusable
            // recognizer. Rebuild it before the bounded retry instead of looping
            // forever against the same broken client instance.
            val recovered = createRecognizer()
            if (!recovered) {
                sendStatus(true, "No pude recuperar el proveedor de voz; volveré a intentarlo.")
            }
            scheduleRetry()
        }
    }

    private fun assistantDisplayName(): String = prefs.getString("nickname", "").orEmpty().trim()
        .ifBlank { prefs.getString("assistantName", "NEXA").orEmpty().trim() }
        .ifBlank { "NEXA" }

    private fun normalize(value: String): String = WakePhraseMatcher.normalize(value)

    private fun wakeNames(): List<String> = listOf(
        prefs.getString("nickname", "").orEmpty(),
        prefs.getString("assistantName", "NEXA").orEmpty()
    ).map(::normalize).filter { it.length >= 2 }.distinct()

    private fun handleRecognized(text: String) {
        if (awaitingQuestion) {
            retryPolicy.reset()
            processQuestion(text)
            return
        }
        val match = WakePhraseMatcher.match(text, wakeNames())
        if (match != null) {
            retryPolicy.reset()
            val updated = buildNotification("${assistantDisplayName()} te escuchó", "Activación por voz detectada.")
            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, updated)
            // If the user says "NEXA, ¿qué hora es?" in one breath, keep the
            // command instead of throwing it away and asking them to repeat it.
            val command = match.command
            if (command.length >= 2) {
                processQuestion(command)
            } else {
                val reply = "Aquí estoy. Te escucho."
                if (ttsReady) speakWakeReply(reply) else pendingReply = reply
            }
        } else {
            scheduleRetry()
        }
    }

    /** Back off repeated provider errors/no-speech events to reduce battery use. */
    private fun scheduleRetry() {
        val delay = retryPolicy.nextDelayMs()
        handler.removeCallbacks(restartListening)
        handler.postDelayed(restartListening, delay)
    }

    private val restartListening = Runnable {
        // A failed provider rebuild must not leave the foreground service alive
        // with a null recognizer and no future retry path.
        if (recognizer == null && !createRecognizer()) {
            sendStatus(true, "El proveedor de voz aún no está disponible; volveré a intentarlo.")
            scheduleRetry()
        } else {
            startListening()
        }
    }

    private fun speakWakeReply(reply: String) {
        pendingReply = null
        awaitingQuestion = true
        val result = tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, WAKE_UTTERANCE)
        if (result == TextToSpeech.ERROR) {
            scheduleRetry()
        }
    }


    private fun quickVoiceGreeting(question: String): String? {
        val q = normalize(question)
            .replace(Regex("[¿?¡!,.;]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return when (q) {
            "hola", "holaa", "hey", "hello", "hi", "que onda" ->
                "¡Hola! 😊 Aquí estoy. ¿Qué te gustaría hacer hoy?"
            "buenos dias", "buen dia" ->
                "¡Muy buenos días! 😊 ¿Cómo amaneciste? Estoy aquí para ayudarte."
            "buenas tardes" ->
                "¡Muy buenas tardes! 😊 ¿Qué hacemos hoy?"
            "buenas noches" ->
                "¡Muy buenas noches! 😊 ¿En qué puedo ayudarte?"
            "que tal", "como estas", "como esta" ->
                "¡Muy bien y listo para conversar! 😊 ¿Cómo estás tú?"
            else -> null
        }
    }

    private fun processQuestion(question: String) {
        if (processingQuestion) return
        awaitingQuestion = false
        processingQuestion = true
        // Voice and text now share the same explicit memory and teaching stores.
        val learningReply = LocalLearningStore(prefs).handleTeachingCommand(question)
        val memoryReply = LocalMemoryStore(prefs).handleCommand(question)
        val memoryCommandReply = learningReply ?: memoryReply
        if (memoryCommandReply != null) {
            appendVoiceHistory("Tú: $question")
            processingQuestion = false
            speakResponse(memoryCommandReply)
            return
        }
        if (handleVoiceShortcut(question)) return
        // CASA commands share the existing wake-word conversation and voice output.
        if (CasaCommandParser.parse(question) !is CasaIntent.Unknown) {
            casaScope.launch {
                val reply = runCatching {
                    CasaVoiceCommandRouter(this@WakeWordService).handle(question)
                }.getOrElse { error ->
                    "No pude completar esa orden de CASA: ${error.message ?: "error de red"}."
                } ?: "No pude interpretar esa orden de CASA."
                appendVoiceHistory("Tú: $question")
                processingQuestion = false
                speakResponse(reply)
            }
            return
        }
        val history = runCatching {
            val array = org.json.JSONArray(prefs.getString("voice_messages", "[]"))
            (0 until array.length()).map { array.getString(it) }.takeLast(10)
        }.getOrDefault(emptyList())
        val conversationContext = history.joinToString("\n").takeLast(5000)
        val contextualQuestion = ConversationContextEngine.contextualize(question, history)
        // Use the same contextualized text for planning and retrieval so voice follow-ups
        // inherit the active topic instead of being treated as unrelated fragments.
        val questionPlan = LocalQuestionPlanner.create(contextualQuestion)
        val savedMemories = LocalMemoryStore(prefs).relevantMemories(contextualQuestion, limit = 4)
        val learnedFacts = LocalLearningStore(prefs)
            .relevantKnowledge(contextualQuestion, limit = 3)
            .map { it.title + ": " + it.body }
        val personalContext = buildString {
            if (savedMemories.isNotEmpty()) {
                append("Recuerdos explícitos del usuario (úsalos solo si son pertinentes):\n")
                append(savedMemories.joinToString("\n") { "• $it" })
            }
            if (learnedFacts.isNotEmpty()) {
                if (isNotEmpty()) append("\n")
                append("Conocimientos que el usuario enseñó explícitamente a NEXA:\n")
                append(learnedFacts.joinToString("\n") { "• $it" })
            }
        }
        appendVoiceHistory("Tú: $question")
        // Keep simple greetings off the local LLM path for near-instant replies; preserve v37 separately.
        quickVoiceGreeting(question)?.let { greeting ->
            processingQuestion = false
            speakResponse(greeting)
            return
        }
        val prompt = "Eres NEXA, asistente personal. Responde en español natural de México y de forma clara para decirla en voz alta. " +
            "Contesta primero lo que se pregunta; si hay varias partes, responde todas. No inventes datos ni repitas la pregunta. " +
            "${questionPlan.toPromptSection()} " +
            "Mantén el hilo de la conversación y usa el contexto solo cuando la pregunta sea un seguimiento. " +
            "Contexto reciente:\n$conversationContext\n$personalContext\nPregunta actual contextualizada: $contextualQuestion"
        val groundedFallback = learnedFacts.joinToString("\n") { it }
            .ifBlank { "No encontré suficiente información local para responder con seguridad. Reformula la pregunta o agrega información a la biblioteca." }
        localAi.initialize(
            ready = {
                localAi.send(
                    prompt,
                    update = {},
                    complete = { answer ->
                        processingQuestion = false
                        speakResponse(LocalAnswerSanitizer.answerOrFallback(answer, groundedFallback))
                    },
                    failed = { error ->
                        processingQuestion = false
                        speakResponse(LocalAnswerSanitizer.friendlyFailure(error))
                    }
                )
            },
            failed = { error ->
                processingQuestion = false
                speakResponse(LocalAnswerSanitizer.friendlyFailure(error))
            }
        )
    }

    /** Small safe arithmetic parser for offline spoken calculations. */
    private fun evaluateArithmetic(raw: String): Double? {
        val expression = raw.lowercase(Locale.ROOT)
            .replace("por", "*").replace("veces", "*")
            .replace("entre", "/").replace("dividido entre", "/")
            .replace("mas", "+").replace("más", "+")
            .replace("menos", "-").replace("x", "*")
            .replace(",", ".").replace(Regex("[^0-9+*/(). -]"), "")
            .replace(Regex("\\s+"), "")
        if (expression.isBlank() || expression.length > 64 ||
            !expression.any { it.isDigit() } ||
            expression.any { it !in "0123456789.+-*/()" }) return null
        class Parser(private val input: String) {
            private var pos = 0
            fun parse(): Double {
                val value = sum()
                if (pos != input.length || !value.isFinite()) throw IllegalArgumentException()
                return value
            }
            private fun sum(): Double {
                var value = product()
                while (pos < input.length && (input[pos] == '+' || input[pos] == '-')) {
                    val op = input[pos++]
                    val next = product()
                    value = if (op == '+') value + next else value - next
                }
                return value
            }
            private fun product(): Double {
                var value = atom()
                while (pos < input.length && (input[pos] == '*' || input[pos] == '/')) {
                    val op = input[pos++]
                    val next = atom()
                    if (op == '/' && next == 0.0) throw ArithmeticException("división entre cero")
                    value = if (op == '*') value * next else value / next
                }
                return value
            }
            private fun atom(): Double {
                if (pos >= input.length) throw IllegalArgumentException()
                if (input[pos] == '+' || input[pos] == '-') {
                    val sign = if (input[pos++] == '-') -1.0 else 1.0
                    return sign * atom()
                }
                if (input[pos] == '(') {
                    pos++
                    val value = sum()
                    if (pos >= input.length || input[pos++] != ')') throw IllegalArgumentException()
                    return value
                }
                val start = pos
                while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
                if (start == pos) throw IllegalArgumentException()
                return input.substring(start, pos).toDouble()
            }
        }
        return runCatching { Parser(expression).parse() }.getOrNull()
    }

    /** Local voice shortcuts that do not need to load or query the language model. */
    private fun handleVoiceShortcut(question: String): Boolean {
        val command = normalize(question)
        AndroidActionRouter.execute(this, command)?.let { result ->
            processingQuestion = false
            speakResponse(result)
            return true
        }
        val mathText = command
            .removePrefix("cuanto es ")
            .removePrefix("cuanto da ")
            .removePrefix("calcula ")
            .removePrefix("resuelve ")
        val looksLikeMath = mathText != command || command.matches(Regex(".*\\d.*[+*/-].*"))
        if (looksLikeMath) {
            val result = evaluateArithmetic(mathText)
            processingQuestion = false
            speakResponse(
                if (result == null) "No pude resolver esa operación. Dime números y operaciones básicas."
                else "El resultado es " + java.text.DecimalFormat("#,##0.####").format(result) + "."
            )
            return true
        }
        // Local reminders: approximate alarms avoid the special exact-alarm permission.
        val reminderMatch = Regex("^(recuerdame|avisame|recuerda)\\s+(.+?)\\s+en\\s+(\\d{1,4})\\s+(minuto|minutos|hora|horas)$").matchEntire(command)
        if (reminderMatch != null) {
            val label = reminderMatch.groupValues[2].trim()
            val amount = reminderMatch.groupValues[3].toIntOrNull() ?: 0
            val unit = reminderMatch.groupValues[4]
            val minutes = if (unit.startsWith("hora")) amount * 60 else amount
            val scheduled = label.isNotBlank() && minutes in 1..10080 && scheduleReminder(label, minutes)
            processingQuestion = false
            speakResponse(if (scheduled) "Listo. Programé tu recordatorio para dentro de " + minutes + " minutos aproximadamente."
                else "No pude programarlo. Dime, por ejemplo: recuérdame tomar agua en 20 minutos. El límite es de siete días.")
            return true
        }
        if (command in setOf("lee mis recordatorios", "leer mis recordatorios", "que recordatorios tengo", "mis recordatorios")) {
            val reminders = readScheduledReminders()
            val answer = if (reminders.isEmpty()) "No tienes recordatorios pendientes."
                else "Tienes " + reminders.size + " recordatorios. " + reminders.take(5).mapIndexed { index, item ->
                    (index + 1).toString() + ": " + item.second + ", " +
                        java.text.SimpleDateFormat("EEE d MMM, HH:mm", Locale("es", "MX")).format(java.util.Date(item.first))
                }.joinToString(". ")
            processingQuestion = false
            speakResponse(answer)
            return true
        }
        if (command in setOf("cuantos recordatorios tengo", "cuantos recordatorios hay")) {
            processingQuestion = false
            speakResponse("Tienes " + readScheduledReminders().size + " recordatorios pendientes.")
            return true
        }
        if (command in setOf("cancela mis recordatorios", "borra mis recordatorios", "elimina mis recordatorios")) {
            cancelAllReminders()
            processingQuestion = false
            speakResponse("Listo. Cancelé todos tus recordatorios pendientes.")
            return true
        }
        // Private on-device notes: these commands do not initialize or query the language model.
        val notePrefixes = listOf("anota ", "guarda nota ", "recuerda que ")
        val normalizedPrefix = notePrefixes.firstOrNull { command.startsWith(it) }
        if (normalizedPrefix != null) {
            val rawNote = question.trim().replace(
                Regex("(?i)^(anota|guarda\\s+nota|recuerda\\s+que)\\s*[:,]?\\s*"), ""
            ).trim()
            if (rawNote.isNotBlank()) {
                val saved = savePersonalNote(rawNote)
                processingQuestion = false
                speakResponse(if (saved) "Listo. Guardé tu nota en este teléfono." else "No pude guardar la nota. Inténtalo de nuevo.")
            } else {
                processingQuestion = false
                speakResponse("Dime qué quieres que anote después de la palabra anota.")
            }
            return true
        }
        if (command in setOf("lee mis notas", "leer mis notas", "que tengo anotado", "mis notas", "lee mis apuntes")) {
            val notes = readPersonalNotes()
            val answer = if (notes.isEmpty()) "Todavía no tienes notas guardadas." else
                "Estas son tus notas recientes: " + notes.takeLast(5).mapIndexed { index, note -> "${index + 1}: $note" }.joinToString(". ")
            processingQuestion = false
            speakResponse(answer)
            return true
        }
        if (command in setOf("cuantas notas tengo", "cuantas notas hay")) {
            processingQuestion = false
            speakResponse("Tienes ${readPersonalNotes().size} notas guardadas en este teléfono.")
            return true
        }
        if (command in setOf("borra mis notas", "borra todas mis notas", "elimina mis notas")) {
            prefs.edit().remove("personal_notes").apply()
            processingQuestion = false
            speakResponse("Listo. Borré tus notas personales de este teléfono.")
            return true
        }
        when (command) {
            "repite", "repite eso", "repite la respuesta", "puedes repetir" -> {
                val previousAnswer = runCatching {
                    val array = org.json.JSONArray(prefs.getString("voice_messages", "[]"))
                    (0 until array.length()).map { array.getString(it) }
                        .lastOrNull { it.startsWith("NEXA: ") }
                        ?.removePrefix("NEXA: ")
                }.getOrNull()
                processingQuestion = false
                speakResponse(previousAnswer ?: "Todavía no tengo una respuesta anterior para repetir.")
                return true
            }
            "borra historial de voz", "borra mi historial de voz",
            "limpia historial de voz", "limpia mi memoria de voz" -> {
                prefs.edit().putString("voice_messages", "[]").apply()
                processingQuestion = false
                speakResponse("Listo. He borrado el historial de voz guardado en este dispositivo.")
                return true
            }
            "detente", "deja de escuchar", "apaga la escucha",
            "detener escucha", "para de escuchar" -> {
                processingQuestion = false
                awaitingQuestion = false
                sendStatus(false, "Escucha detenida por comando de voz.")
                stopSelf()
                return true
            }
            "que hora es", "dime la hora", "hora actual" -> {
                val now = java.time.LocalTime.now()
                val answer = "Son las " + now.format(java.time.format.DateTimeFormatter.ofPattern("H:mm", Locale("es", "MX"))) + "."
                processingQuestion = false
                speakResponse(answer)
                return true
            }
            "que fecha es", "dime la fecha", "fecha de hoy", "que dia es hoy" -> {
                val today = java.time.LocalDate.now()
                val answer = "Hoy es " + today.format(java.time.format.DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", Locale("es", "MX"))) + "."
                processingQuestion = false
                speakResponse(answer)
                return true
            }
            "nivel de bateria", "cuanta bateria tengo", "como esta la bateria" -> {
                val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = battery?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = battery?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
                val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
                val answer = if (percent >= 0) "La batería está al $percent por ciento." else "No pude consultar el nivel de batería."
                processingQuestion = false
                speakResponse(answer)
                return true
            }
            "cuanto es", "calcula", "haz la cuenta" -> {
                processingQuestion = false
                speakResponse("Dime la operación completa, por ejemplo: cuánto es doce por ocho.")
                return true
            }
            "que puedes hacer", "que sabes hacer", "ayuda" -> {
                processingQuestion = false
                speakResponse("Puedo responder preguntas, guardar y leer notas, programar recordatorios por voz, consultar la hora y la batería, hacer cálculos, repetir mi última respuesta y detener la escucha.")
                return true
            }
        }
        return false
    }

    private fun scheduleReminder(label: String, minutes: Int): Boolean = runCatching {
        val triggerAt = System.currentTimeMillis() + minutes.toLong() * 60_000L
        val id = (System.currentTimeMillis() and 0x7fffffff).toInt().coerceAtLeast(1)
        val intent = Intent(this, ReminderReceiver::class.java)
            .putExtra(ReminderReceiver.EXTRA_ID, id)
            .putExtra(ReminderReceiver.EXTRA_TEXT, label.take(240))
        val pending = android.app.PendingIntent.getBroadcast(
            this, id, intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = getSystemService(android.app.AlarmManager::class.java)
        alarm.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerAt, pending)
        val array = org.json.JSONArray(prefs.getString("scheduled_reminders", "[]"))
        array.put(org.json.JSONObject().put("id", id).put("text", label.take(240)).put("at", triggerAt))
        prefs.edit().putString("scheduled_reminders", array.toString()).apply()
        true
    }.getOrDefault(false)

    private fun readScheduledReminders(): List<Pair<Long, String>> = runCatching {
        val array = org.json.JSONArray(prefs.getString("scheduled_reminders", "[]"))
        val now = System.currentTimeMillis()
        (0 until array.length()).mapNotNull { index ->
            val item = array.getJSONObject(index)
            val at = item.optLong("at", 0L)
            if (at > now) at to item.optString("text") else null
        }.sortedBy { it.first }
    }.getOrDefault(emptyList())

    private fun cancelAllReminders() {
        runCatching {
            val array = org.json.JSONArray(prefs.getString("scheduled_reminders", "[]"))
            val alarm = getSystemService(android.app.AlarmManager::class.java)
            for (index in 0 until array.length()) {
                val id = array.getJSONObject(index).optInt("id", 0)
                if (id == 0) continue
                val intent = Intent(this, ReminderReceiver::class.java)
                val pending = android.app.PendingIntent.getBroadcast(
                    this, id, intent,
                    android.app.PendingIntent.FLAG_NO_CREATE or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                if (pending != null) {
                    alarm.cancel(pending)
                    pending.cancel()
                }
            }
            prefs.edit().putString("scheduled_reminders", "[]").apply()
        }
    }

    private fun readPersonalNotes(): List<String> = runCatching {
        val array = org.json.JSONArray(prefs.getString("personal_notes", "[]"))
        (0 until array.length()).map { array.getString(it) }.takeLast(100)
    }.getOrDefault(emptyList())

    private fun savePersonalNote(note: String): Boolean = runCatching {
        val existing = readPersonalNotes()
        val updated = org.json.JSONArray()
        existing.takeLast(99).forEach { updated.put(it) }
        updated.put(note.trim().take(500))
        prefs.edit().putString("personal_notes", updated.toString()).apply()
        true
    }.getOrDefault(false)

    private fun appendVoiceHistory(line: String) {
        runCatching {
            val existing = org.json.JSONArray(prefs.getString("voice_messages", "[]"))
            val updated = org.json.JSONArray()
            val start = (existing.length() - 19).coerceAtLeast(0)
            for (index in start until existing.length()) updated.put(existing.getString(index))
            updated.put(line.take(2000))
            prefs.edit().putString("voice_messages", updated.toString()).apply()
        }
    }

    private fun speakResponse(answer: String) {
        appendVoiceHistory("NEXA: $answer")
        // Keep the conversation open after NEXA answers; stop listening from the app control.
        awaitingQuestion = true
        val result = tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, RESPONSE_UTTERANCE)
        if (result == TextToSpeech.ERROR) scheduleRetry()
    }

    override fun onReadyForSpeech(params: android.os.Bundle?) {
        wakeHandledThisUtterance = false
        listening = true
        val mode = if (usingOnDeviceRecognition) "local" else "del sistema"
        val nextStep = if (awaitingQuestion) "Puedes continuar hablando." else "Di el nombre configurado para activarla."
        sendStatus(true, "Reconocimiento $mode listo. $nextStep")
    }
    override fun onBeginningOfSpeech() {
        wakeHandledThisUtterance = false
        sendStatus(true, "Micrófono detectó tu voz; esperando el nombre configurado…")
    }
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {
        listening = false
        if (!awaitingQuestion && !wakeHandledThisUtterance) {
            sendStatus(true, "Te escuché; estoy comprobando si dijiste el nombre de NEXA…")
        }
    }
    override fun onError(error: Int) {
        listening = false
        if (wakeHandledThisUtterance) return
        if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
            sendStatus(true, if (error == SpeechRecognizer.ERROR_NO_MATCH)
                "Te escuché, pero no pude reconocer las palabras. Prueba decir tu nombre más despacio."
            else "No detecté voz. Revisa que el micrófono no esté silenciado y vuelve a intentarlo.")
            scheduleRetry()
            return
        }
        // Recreate only for provider failures that commonly leave the binder unusable.
        if (error == SpeechRecognizer.ERROR_CLIENT ||
            error == SpeechRecognizer.ERROR_SERVER ||
            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) {
            val recovered = createRecognizer()
            if (!recovered) {
                sendStatus(true, "El proveedor de voz no respondió; volveré a intentarlo.")
            }
        }
        sendStatus(true, "El servicio sigue activo, pero el proveedor de voz falló (código $error). Reintentando…")
        scheduleRetry()
    }
    override fun onResults(results: android.os.Bundle?) {
        listening = false
        if (wakeHandledThisUtterance) return
        val phrases = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            .orEmpty().filter { it.isNotBlank() }
        if (phrases.isEmpty()) {
            if (!awaitingQuestion) {
                sendStatus(true, "El micrófono terminó de escuchar, pero el reconocimiento no entregó palabras. Intenta acercarte y hablar más claro.")
            }
            scheduleRetry()
        } else if (awaitingQuestion) {
            // During an active conversation, use the recognizer's best transcription.
            handleRecognized(phrases.first())
        } else {
            // Check every hypothesis: Android may rank a near-match above the configured name.
            val wakePhrase = phrases.firstOrNull { WakePhraseMatcher.match(it, wakeNames()) != null }
            if (wakePhrase != null) {
                wakeHandledThisUtterance = true
                handleRecognized(wakePhrase)
            } else {
                // Distinguish "the microphone heard speech" from "the provider heard nothing".
                sendStatus(true, "Te escuché, pero no reconocí el nombre configurado. Revisa el apodo guardado y prueba decirlo claramente.")
                scheduleRetry()
            }
        }
    }
    override fun onPartialResults(partialResults: android.os.Bundle?) {
        if (awaitingQuestion || wakeHandledThisUtterance) return
        val phrases = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            .orEmpty()
        // A partial transcript can contain only "Hey Yiya" even when the user is
        // still saying "Hey Yiya, abre YouTube". Never cancel recognition here:
        // wait for onResults so the complete command is preserved.
        if (phrases.any { WakePhraseMatcher.match(it, wakeNames()) != null }) {
            sendStatus(true, "Detecté parcialmente tu nombre; espera un instante para escuchar la frase completa…")
        }
    }
    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}

    override fun onDestroy() {
        casaScope.cancel()
        handler.removeCallbacksAndMessages(null)
        prefs.edit().putBoolean("wakeListening", false).apply()
        sendStatus(false, "Escucha apagada.")
        if (::localAi.isInitialized) localAi.release()
        runCatching { recognizer?.cancel(); recognizer?.destroy() }
        recognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Escucha de NEXA", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_START = "com.eleazarcompany.nexaai.action.START_WAKE"
        const val ACTION_STOP = "com.eleazarcompany.nexaai.action.STOP_WAKE"
        const val ACTION_STATUS = "com.eleazarcompany.nexaai.action.WAKE_STATUS"
        const val EXTRA_ACTIVE = "active"
        const val EXTRA_MESSAGE = "message"
        private const val CHANNEL_ID = "nexa_wake_listener"
        private const val NOTIFICATION_ID = 3601
        private const val WAKE_UTTERANCE = "nexa-wake"
        private const val RESPONSE_UTTERANCE = "nexa-response"
    }
}