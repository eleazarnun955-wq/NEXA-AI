package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Converts natural Spanish app-opening phrases into a small, explicit allowlist. */
internal data class VoiceAppLaunch(val packageName: String? = null, val openSettings: Boolean = false)

internal enum class VolumeAction { UP, DOWN, MUTE, UNMUTE }

internal object VoiceAppCommandMatcher {
    fun resolveVolumeAction(command: String): VolumeAction? {
        val phrase = normalize(command).removePrefix("nexa ").trim()
        return when (phrase) {
            "sube volumen", "sube el volumen", "aumenta volumen", "aumenta el volumen",
            "mas volumen", "mas alto", "sube el sonido" -> VolumeAction.UP
            "baja volumen", "baja el volumen", "disminuye volumen", "disminuye el volumen",
            "menos volumen", "mas bajo", "baja el sonido" -> VolumeAction.DOWN
            "silencia", "silencia el telefono", "quita el sonido", "mutea", "pon en silencio" -> VolumeAction.MUTE
            "quita el silencio", "activa el sonido", "desilencia", "desmutea" -> VolumeAction.UNMUTE
            else -> null
        }
    }

    private val apps = mapOf(
        "whatsapp" to "com.whatsapp",
        "youtube" to "com.google.android.youtube",
        "maps" to "com.google.android.apps.maps",
        "google maps" to "com.google.android.apps.maps",
        "spotify" to "com.spotify.music",
        "chrome" to "com.android.chrome",
        "facebook" to "com.facebook.katana",
        "instagram" to "com.instagram.android",
        "tiktok" to "com.zhiliaoapp.musically",
        "gmail" to "com.google.android.gm"
    )

    fun resolve(command: String): VoiceAppLaunch? {
        var phrase = normalize(command)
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
            "quiero abrir ", "abre la aplicacion de ", "abre la aplicacion ",
            "abre la app de ", "abre la app ", "abrir la aplicacion de ",
            "abrir la aplicacion ", "abrir la app de ", "abrir la app ",
            "inicia ", "iniciar ", "abre ", "abrir "
        )
        val target = openPrefixes.firstOrNull { phrase.startsWith(it) }
            ?.let { phrase.removePrefix(it).trim() }
            ?: return null
        if (target in settingsPhrases) return VoiceAppLaunch(openSettings = true)
        val packageName = apps[target] ?: return null
        return VoiceAppLaunch(packageName = packageName)
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}