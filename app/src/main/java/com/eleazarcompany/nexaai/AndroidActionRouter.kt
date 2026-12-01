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
        VoiceAppCommandMatcher.resolveDeviceInfoAction(q)?.let { return deviceInfo(context, it) }
        VoiceAppCommandMatcher.resolveDeviceSettings(q)?.let { return openDeviceSettings(context, it) }
        VoiceAppCommandMatcher.resolveDeviceUtility(q)?.let { return openDeviceUtility(context, it) }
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

    private fun openDeviceUtility(context: Context, action: DeviceUtilityAction): String {
        val intent = when (action) {
            DeviceUtilityAction.CAMERA -> Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            DeviceUtilityAction.CALCULATOR -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR)
            DeviceUtilityAction.CALENDAR -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
            DeviceUtilityAction.CLOCK -> Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)
            DeviceUtilityAction.CONTACTS -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CONTACTS)
            DeviceUtilityAction.PHONE -> Intent(Intent.ACTION_DIAL)
            DeviceUtilityAction.MESSAGES -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)
            DeviceUtilityAction.FILES -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_FILES)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            when (action) {
                DeviceUtilityAction.CAMERA -> "Abriendo la cámara."
                DeviceUtilityAction.CALCULATOR -> "Abriendo la calculadora."
                DeviceUtilityAction.CALENDAR -> "Abriendo el calendario."
                DeviceUtilityAction.CLOCK -> "Abriendo el reloj."
                DeviceUtilityAction.CONTACTS -> "Abriendo los contactos."
                DeviceUtilityAction.PHONE -> "Abriendo el marcador. No iniciaré llamadas sin que tú las confirmes."
                DeviceUtilityAction.MESSAGES -> "Abriendo tus mensajes."
                DeviceUtilityAction.FILES -> "Abriendo tus archivos."
            }
        }.getOrElse {
            "No encontré una aplicación disponible para abrir esa herramienta."
        }
    }

    private fun deviceInfo(context: Context, action: DeviceInfoAction): String =
        runCatching {
            when (action) {
                DeviceInfoAction.BATTERY -> {
                    val battery = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                        ?: return "No pude consultar el estado de la batería."
                    val level = battery.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                    val scale = battery.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1)
                    if (level < 0 || scale <= 0) return "El teléfono no informó el nivel de batería."
                    val percent = (level * 100) / scale
                    val status = battery.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
                    val charging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == android.os.BatteryManager.BATTERY_STATUS_FULL
                    "Tu batería está al ${percent}%${if (charging) " y está conectada a la carga" else ""}."
                }
                DeviceInfoAction.TIME -> "Son las " + java.time.LocalTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale("es", "MX"))
                ) + "."
                DeviceInfoAction.DATE -> "Hoy es " + java.time.LocalDate.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", java.util.Locale("es", "MX"))
                ) + "."
            }
        }.getOrElse { "No pude consultar esa información del teléfono." }

    private fun openDeviceSettings(context: Context, target: DeviceSettingsTarget): String {
        val action = when (target) {
            DeviceSettingsTarget.WIFI -> android.provider.Settings.ACTION_WIFI_SETTINGS
            DeviceSettingsTarget.INTERNET -> android.provider.Settings.ACTION_WIRELESS_SETTINGS
            DeviceSettingsTarget.SOUND -> android.provider.Settings.ACTION_SOUND_SETTINGS
            DeviceSettingsTarget.BATTERY -> android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS
            DeviceSettingsTarget.NFC -> android.provider.Settings.ACTION_NFC_SETTINGS
            DeviceSettingsTarget.BLUETOOTH -> android.provider.Settings.ACTION_BLUETOOTH_SETTINGS
            DeviceSettingsTarget.DISPLAY -> android.provider.Settings.ACTION_DISPLAY_SETTINGS
            DeviceSettingsTarget.LOCATION -> android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS
            DeviceSettingsTarget.STORAGE -> android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS
            DeviceSettingsTarget.APPLICATIONS -> android.provider.Settings.ACTION_APPLICATION_SETTINGS
            DeviceSettingsTarget.NOTIFICATIONS -> android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
            DeviceSettingsTarget.ACCESSIBILITY -> android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
            DeviceSettingsTarget.SECURITY -> android.provider.Settings.ACTION_SECURITY_SETTINGS
        }
        return runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Abriendo los ajustes solicitados."
        }.getOrElse { "Este teléfono no ofrece esos ajustes mediante un acceso directo." }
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