package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Converts natural Spanish app-opening phrases into a small, explicit allowlist. */
internal data class VoiceAppLaunch(val packageName: String? = null, val openSettings: Boolean = false)

internal enum class VolumeAction { UP, DOWN, MUTE, UNMUTE }
internal enum class DeviceInfoAction { BATTERY, TIME, DATE }
internal enum class DeviceSettingsTarget { WIFI, INTERNET, SOUND, BATTERY, NFC, BLUETOOTH, DISPLAY, LOCATION, STORAGE, APPLICATIONS, NOTIFICATIONS, ACCESSIBILITY, SECURITY }
internal enum class DeviceUtilityAction { CAMERA, CAMERA_VIDEO, CALCULATOR, CALENDAR, CLOCK, CONTACTS, PHONE, MESSAGES, FILES, RECORDER }

internal object VoiceAppCommandMatcher {
    fun resolveVolumeAction(command: String): VolumeAction? {
        val phrase = commandBody(command)
        return when (phrase) {
            "sube volumen", "sube el volumen", "aumenta volumen", "aumenta el volumen", "volumen arriba",
            "mas volumen", "mas alto", "sube el sonido", "sube el audio", "aumenta el audio", "mas fuerte", "sube el volumen multimedia", "aumenta el volumen multimedia" -> VolumeAction.UP
            "baja volumen", "baja el volumen", "disminuye volumen", "disminuye el volumen", "volumen abajo",
            "menos volumen", "mas bajo", "baja el sonido", "baja el audio", "disminuye el audio", "mas despacio", "baja el volumen multimedia", "disminuye el volumen multimedia" -> VolumeAction.DOWN
            "silencia", "silencia el telefono", "quita el sonido", "mutea", "pon en silencio", "activa silencio", "modo silencio" -> VolumeAction.MUTE
            "quita el silencio", "activa el sonido", "desilencia", "desmutea" -> VolumeAction.UNMUTE
            else -> null
        }
    }

    fun resolveDeviceInfoAction(command: String): DeviceInfoAction? {
        val phrase = commandBody(command)
        return when (phrase) {
            "cuanta bateria tengo", "cuanta bateria me queda", "nivel de bateria", "cuanto porcentaje de bateria tengo", "como anda mi bateria",
            "porcentaje de bateria", "estado de bateria", "como esta la bateria" -> DeviceInfoAction.BATTERY
            "que hora es", "dime la hora", "hora actual", "dime que hora es" -> DeviceInfoAction.TIME
            "que fecha es", "que dia es hoy", "dime la fecha", "fecha actual", "en que fecha estamos", "que dia tenemos hoy" -> DeviceInfoAction.DATE
            else -> null
        }
    }

    fun resolveDeviceSettings(command: String): DeviceSettingsTarget? {
        val phrase = commandBody(command)
        return when (phrase) {
            "abre wifi", "abre wi fi", "abre el wifi", "abre el wi fi",
            "ajustes de wifi", "ajustes de wi fi", "configuracion de wifi", "configuracion de wi fi",
            "abre ajustes de wifi", "abre ajustes de wi fi", "enciende ajustes wifi", "configura wifi",
            "abre la configuracion de wifi", "abre la configuracion de wi fi" -> DeviceSettingsTarget.WIFI
            "abre internet", "ajustes de internet", "configuracion de internet",
            "abre ajustes de internet" -> DeviceSettingsTarget.INTERNET
            "ajustes de sonido", "configuracion de sonido", "abre sonido",
            "abre ajustes de sonido", "abre el sonido" -> DeviceSettingsTarget.SOUND
            "ajustes de bateria", "configuracion de bateria", "abre bateria",
            "abre ahorro de bateria", "ahorro de bateria" -> DeviceSettingsTarget.BATTERY
            "ajustes de nfc", "abre nfc", "configuracion de nfc" -> DeviceSettingsTarget.NFC
            "ajustes de bluetooth", "abre bluetooth", "configuracion de bluetooth",
            "abre ajustes de bluetooth", "configura bluetooth" -> DeviceSettingsTarget.BLUETOOTH
            "ajustes de pantalla", "abre pantalla", "configuracion de pantalla" -> DeviceSettingsTarget.DISPLAY
            "ajustes de ubicacion", "abre ubicacion", "configuracion de ubicacion",
            "abre la ubicacion", "configura ubicacion" -> DeviceSettingsTarget.LOCATION
            "ajustes de almacenamiento", "abre almacenamiento", "configuracion de almacenamiento" -> DeviceSettingsTarget.STORAGE
            "ajustes de aplicaciones", "abre aplicaciones", "administrar aplicaciones", "apps instaladas" -> DeviceSettingsTarget.APPLICATIONS
            "ajustes de notificaciones", "abre notificaciones", "configuracion de notificaciones" -> DeviceSettingsTarget.NOTIFICATIONS
            "ajustes de accesibilidad", "abre accesibilidad", "configuracion de accesibilidad" -> DeviceSettingsTarget.ACCESSIBILITY
            "ajustes de seguridad", "abre seguridad", "configuracion de seguridad" -> DeviceSettingsTarget.SECURITY
            else -> null
        }
    }

    fun resolveDeviceUtility(command: String): DeviceUtilityAction? {
        val phrase = commandBody(command)
            .removePrefix("por favor ").removeSuffix(" por favor").trim()
        return when (phrase) {
            "abre camara", "abre la camara", "abrir camara", "inicia la camara", "inicia camara", "quiero tomar una foto", "toma una foto", "quiero abrir la camara", "enciende la camara" -> DeviceUtilityAction.CAMERA
            "graba un video", "abre la camara de video", "inicia la grabacion de video", "quiero grabar un video", "abre video" -> DeviceUtilityAction.CAMERA_VIDEO
            "abre calculadora", "abre la calculadora", "abrir calculadora", "inicia calculadora", "haz una cuenta", "quiero usar la calculadora", "saca la calculadora", "abre mi calculadora" -> DeviceUtilityAction.CALCULATOR
            "abre calendario", "abre el calendario", "abrir calendario", "inicia calendario", "muestra mi calendario", "que tengo en mi calendario", "ensename el calendario" -> DeviceUtilityAction.CALENDAR
            "abre reloj", "abre el reloj", "abrir reloj", "inicia reloj", "muestra mis alarmas" -> DeviceUtilityAction.CLOCK
            "abre contactos", "abre los contactos", "abrir contactos", "inicia contactos", "busca un contacto", "quiero ver mis contactos" -> DeviceUtilityAction.CONTACTS
            "abre telefono", "abre el telefono", "abre marcador", "abre el marcador", "abre la aplicacion telefono", "marcar numero" -> DeviceUtilityAction.PHONE
            "abre mensajes", "abre los mensajes", "abre sms", "abrir mensajes", "abre la aplicacion mensajes" -> DeviceUtilityAction.MESSAGES
            "abre archivos", "abre mis archivos", "abre el administrador de archivos", "abrir archivos", "abre gestor de archivos", "muestra mis descargas", "abre descargas" -> DeviceUtilityAction.FILES
            "abre grabadora", "abre la grabadora", "graba una nota de voz", "quiero grabar audio", "inicia grabadora", "abre grabador de sonido" -> DeviceUtilityAction.RECORDER
            else -> null
        }
    }

    private val apps = mapOf(
        "whatsapp" to "com.whatsapp",
        "correo" to "com.google.android.gm",
        "navegador" to "com.android.chrome",
        "youtube" to "com.google.android.youtube",
        "maps" to "com.google.android.apps.maps",
        "google maps" to "com.google.android.apps.maps",
        "spotify" to "com.spotify.music",
        "chrome" to "com.android.chrome",
        "facebook" to "com.facebook.katana",
        "instagram" to "com.instagram.android",
        "tiktok" to "com.zhiliaoapp.musically",
        "gmail" to "com.google.android.gm",
        "telegram" to "org.telegram.messenger",
        "messenger" to "com.facebook.orca",
        "x" to "com.twitter.android",
        "twitter" to "com.twitter.android",
        "fotos" to "com.google.android.apps.photos",
        "google fotos" to "com.google.android.apps.photos",
        "galeria" to "com.google.android.apps.photos",
        "play store" to "com.android.vending",
        "netflix" to "com.netflix.mediaclient",
        "prime video" to "com.amazon.avod.thirdpartyclient",
        "amazon prime video" to "com.amazon.avod.thirdpartyclient",
        "disney plus" to "com.disney.disneyplus",
        "disney" to "com.disney.disneyplus",
        "max" to "com.hbo.hbonow",
        "hbo max" to "com.hbo.hbonow",
        "crunchyroll" to "com.crunchyroll.crunchyroid",
        "capcut" to "com.lemon.lvoverseas",
        "chatgpt" to "com.openai.chatgpt",
        "openai" to "com.openai.chatgpt",
        "google" to "com.google.android.googlequicksearchbox",
        "drive" to "com.google.android.apps.docs",
        "google drive" to "com.google.android.apps.docs",
        "meet" to "com.google.android.apps.meetings",
        "google meet" to "com.google.android.apps.meetings",
        "zoom" to "us.zoom.videomeetings"
    )

    fun resolve(command: String): VoiceAppLaunch? {
        var phrase = commandBody(command)
        phrase = phrase.removePrefix("por favor ").removeSuffix(" por favor").trim()
        val settingsPhrases = setOf(
            "ajustes", "configuracion", "configuraciones", "configuracion del telefono",
            "ajustes del telefono", "configuracion del sistema", "telefono", "del telefono"
        )
        if (phrase.startsWith("abre la configuracion") ||
            phrase.startsWith("abrir la configuracion") ||
            phrase.startsWith("abre configuracion") ||
            phrase.startsWith("abre los ajustes") ||
            phrase.startsWith("abrir los ajustes") ||
            phrase.startsWith("abre ajustes del telefono")
        ) return VoiceAppLaunch(openSettings = true)
        val openPrefixes = listOf(
            "quiero abrir ", "abre mi aplicacion de ", "abre mi aplicacion ",
            "abre mi app de ", "abre mi app ", "abre la aplicacion de ", "abre la aplicacion ",
            "abre la app de ", "abre la app ", "abrir la aplicacion de ",
            "abrir la aplicacion ", "abrir la app de ", "abrir la app ",
            "inicia ", "iniciar ", "abre el ", "abre la ", "abre mi ", "abre ", "abrir "
        )
        val target = openPrefixes.firstOrNull { phrase.startsWith(it) }
            ?.let { phrase.removePrefix(it).trim() }
            ?: return null
        if (target in settingsPhrases) return VoiceAppLaunch(openSettings = true)
        val packageName = apps[target] ?: return null
        return VoiceAppLaunch(packageName = packageName)
    }

    /** Normalize punctuation/accents and accept the assistant wake name before a command. */
    private fun commandBody(value: String): String {
        var phrase = normalize(value)
        // Courtesy words may appear before or after the wake name and command.
        phrase = phrase.removePrefix("por favor ").trim()
        phrase = phrase.removePrefix("nexa ").trim()
        phrase = phrase.removePrefix("por favor ").trim()
        phrase = phrase.removeSuffix(" por favor").trim()
        return phrase
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
