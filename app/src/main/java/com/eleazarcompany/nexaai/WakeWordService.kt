package com.eleazarcompany.nexaai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import java.text.Normalizer
import java.util.Locale

/**
 * Opt-in wake-word listener. It runs only after the user explicitly starts it
 * while NEXA is visible and RECORD_AUDIO has been granted.
 *
 * Android's speech recognition provider may use network services and may stop
 * listening under OEM battery policies. This is not yet an offline speaker
 * biometric system; that requires a separately bundled speaker model.
 */
class WakeWordService : Service(), RecognitionListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var listening = false
    private val handler = Handler(Looper.getMainLooper())
    private val prefs by lazy { getSharedPreferences("nexa_profile", MODE_PRIVATE) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("NEXA está escuchando")
            .setContentText("Escucha activada. Di el nombre que configuraste.")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID, notification,
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
        )
        tts = TextToSpeech(this) { status -> ttsReady = status == TextToSpeech.SUCCESS }
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { it.setRecognitionListener(this) }
            startListening()
        } else {
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun startListening() {
        if (listening || recognizer == null) return
        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }
        runCatching {
            listening = true
            recognizer?.startListening(request)
        }.onFailure {
            listening = false
            handler.postDelayed({ startListening() }, RETRY_MS)
        }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .trim()

    private fun wakeNames(): List<String> = listOf(
        prefs.getString("nickname", "").orEmpty(),
        prefs.getString("assistantName", "NEXA").orEmpty()
    ).map(::normalize).filter { it.length >= 2 }.distinct()

    private fun handleRecognized(text: String) {
        val spoken = normalize(text)
        val wakeName = wakeNames().firstOrNull { name -> spoken == name || spoken.startsWith("$name ") || spoken.contains(" $name ") }
        if (wakeName != null) {
            val reply = "Aquí estoy. Te escucho."
            if (ttsReady) {
                tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "nexa-wake")
            }
            val updated = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentTitle("NEXA te escuchó")
                .setContentText("Activación por voz detectada.")
                .setOngoing(true)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build()
            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, updated)
        }
        handler.postDelayed({ startListening() }, if (wakeName != null) 1800L else RETRY_MS)
    }

    override fun onReadyForSpeech(params: android.os.Bundle?) { listening = true }
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() { listening = false }
    override fun onError(error: Int) {
        listening = false
        handler.postDelayed({ startListening() }, RETRY_MS)
    }
    override fun onResults(results: android.os.Bundle?) {
        listening = false
        val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        if (!phrase.isNullOrBlank()) handleRecognized(phrase) else handler.postDelayed({ startListening() }, RETRY_MS)
    }
    override fun onPartialResults(partialResults: android.os.Bundle?) {}
    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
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
            val channel = NotificationChannel(CHANNEL_ID, "Escucha de NEXA", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_START = "com.eleazarcompany.nexaai.action.START_WAKE"
        const val ACTION_STOP = "com.eleazarcompany.nexaai.action.STOP_WAKE"
        private const val CHANNEL_ID = "nexa_wake_listener"
        private const val NOTIFICATION_ID = 3601
        private const val RETRY_MS = 1200L
    }
}