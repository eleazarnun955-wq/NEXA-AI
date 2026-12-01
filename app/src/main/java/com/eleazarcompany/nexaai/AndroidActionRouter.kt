package com.eleazarcompany.nexaai

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.KeyEvent

/**
 * Small, explicit Android action layer for voice commands.
 * It only launches user-facing apps/intents or sends standard media keys.
 * It never sends messages, places calls, or changes protected settings silently.
 */
internal object AndroidActionRouter {
    fun execute(context: Context, command: String): String? {
        val q = command.lowercase().trim()
        val packageName = when {
            q == "abre whatsapp" || q == "abrir whatsapp" || q == "inicia whatsapp" -> "com.whatsapp"
            q == "abre youtube" || q == "abrir youtube" -> "com.google.android.youtube"
            q == "abre google maps" || q == "abrir google maps" || q == "abre maps" -> "com.google.android.apps.maps"
            q == "abre spotify" || q == "abrir spotify" -> "com.spotify.music"
            q == "abre chrome" || q == "abrir chrome" -> "com.android.chrome"
            q == "abre ajustes" || q == "abrir ajustes" || q == "abre configuracion" -> null
            else -> return handleMedia(context, q)
        }

        val launch = if (packageName == null) {
            Intent(android.provider.Settings.ACTION_SETTINGS)
        } else {
            context.packageManager.getLaunchIntentForPackage(packageName)
                ?: return "No encontré esa aplicación instalada en este teléfono."
        }
        return runCatching {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
            "Abriendo la aplicación."
        }.getOrElse { "Android no permitió abrir esa aplicación: ${it.localizedMessage ?: "error del sistema"}" }
    }

    private fun handleMedia(context: Context, command: String): String? {
        val keyCode = when (command) {
            "reproduce mi musica", "reproduce la musica", "reanuda la musica", "continua la musica",
            "reproducir musica", "pon musica", "play" -> KeyEvent.KEYCODE_MEDIA_PLAY
            "pausa la musica", "pausa musica", "deten la musica", "apaga la musica",
            "para la musica", "pause" -> KeyEvent.KEYCODE_MEDIA_PAUSE
            "siguiente cancion", "siguiente pista" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "cancion anterior", "pista anterior" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> return null
        }
        return runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            audio.dispatchMediaKeyEvent(down)
            audio.dispatchMediaKeyEvent(up)
            when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY -> "Envié la orden de reproducir al reproductor disponible."
                KeyEvent.KEYCODE_MEDIA_PAUSE -> "Envié la orden de pausar al reproductor disponible."
                KeyEvent.KEYCODE_MEDIA_NEXT -> "Envié la orden de siguiente canción."
                else -> "Envié la orden de canción anterior."
            }
        }.getOrElse { "No pude controlar el reproductor: ${it.localizedMessage ?: "error del sistema"}" }
    }
}