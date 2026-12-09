package com.eleazarcompany.nexaai

import java.util.Locale

/** TTS voice selection helpers. Android voice names are not required to expose gender. */
internal object AvatarVoicePolicy {
    fun matchesVoiceName(name: String, gender: AvatarGender): Boolean {
        val normalized = name.lowercase(Locale.ROOT)
        val femaleName = normalized.contains("female") || normalized.contains("woman") ||
            normalized.contains("feminine")
        val maleName = !femaleName && (normalized.contains("male") || normalized.contains("man") ||
            normalized.contains("masculine"))
        return if (gender == AvatarGender.FEMALE) femaleName else maleName
    }

    /** Used only when the installed Spanish TTS engine has no gender-labelled voice. */
    fun fallbackPitch(gender: AvatarGender): Float =
        if (gender == AvatarGender.MALE) 0.86f else 1.04f
}