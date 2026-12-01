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
        createAlarm(context, q)?.let { return it }
        VoiceAppCommandMatcher.resolveVolumeAction(q)?.let { action ->
            return adjustMusicVolume(context, action)
        }
        val appLaunch = VoiceAppCommandMatcher.resolve(q)
        if (appLaunch != null) {
            val launch = if (appLaunch.openSettings) {
                Intent(android.provider.Settings.ACTION_SETTINGS)
            } else {
                context.packageManager.getLaunchIntentForPackage(appLaunch.packageName!!)
                    ?: return "No encontré esa aplicación instalada en este teléfono."
            }
            return runCatching {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                "Abriendo la aplicación."
            }.getOrElse { "Android no permitió abrir esa aplicación: ${it.localizedMessage ?: "error del sistema"}" }
        }
        return handleMedia(context, q)
    }

    private fun adjustMusicVolume(context: Context, action: VolumeAction): String =
        runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            when (action) {
                VolumeAction.UP -> audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                VolumeAction.DOWN -> audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                VolumeAction.MUTE -> audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
                VolumeAction.UNMUTE -> audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, AudioManager.FLAG_SHOW_UI)
            }
            when (action) {
                VolumeAction.UP -> "Subí el volumen multimedia."
                VolumeAction.DOWN -> "Bajé el volumen multimedia."
                VolumeAction.MUTE -> "Silencié el volumen multimedia."
                VolumeAction.UNMUTE -> "Quité el silencio del volumen multimedia."
            }
        }.getOrElse { "Android no permitió cambiar el volumen multimedia." }

    private fun createAlarm(context: Context, command: String): String? {
        val match = Regex("""^(?:ponme|programa|crea|establece) una alarma (?:a las|para las) (\d{1,2})(?::(\d{2}))?\s*(am|pm|de la manana|de la tarde|de la noche)?$""").matchEntire(command)
            ?: return null
        var hour = match.groupValues[1].toIntOrNull() ?: return "No entendí la hora de la alarma."
        val minute = match.groupValues[2].ifBlank { "0" }.toIntOrNull() ?: 0
        val period = match.groupValues[3]
        if (hour !in 1..12 || minute !in 0..59) return "La hora indicada no es válida."
        if (period == "pm" || period == "de la tarde" || period == "de la noche") {
            if (hour < 12) hour += 12
        } else if (period == "am" || period == "de la manana") {
            if (hour == 12) hour = 0
        }
        val intent = Intent(android.provider.AlarmClock.ACTION_SET_ALARM)
            .putExtra(android.provider.AlarmClock.EXTRA_HOUR, hour)
            .putExtra(android.provider.AlarmClock.EXTRA_MINUTES, minute)
            .putExtra(android.provider.AlarmClock.EXTRA_MESSAGE, "Alarma de NEXA")
            .putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI, false)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            "Abrí el reloj con la alarma preparada. Confirma y guarda la alarma en tu aplicación de reloj."
        }.getOrElse { "No pude abrir la aplicación de alarmas de este teléfono." }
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