package com.eleazarcompany.nexaai

/**
 * Stable presentation contract for NEXA's human avatar renderer.
 *
 * The avatar identity is independent from clothing and conversational state:
 * changing profession/outfit must never change the selected face.
 * Image files are intentionally resolved by stable keys so real approved
 * portrait assets can be added without changing routing or chat logic.
 */
internal enum class AvatarGender(val key: String) {
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromPreference(value: String): AvatarGender =
            if (value.equals("Hombre", ignoreCase = true) ||
                value.equals("Masculino", ignoreCase = true) ||
                value.equals("male", ignoreCase = true)
            ) MALE else FEMALE
    }
}

internal enum class AvatarMotionState {
    IDLE, LISTENING, THINKING, SPEAKING
}

internal data class AvatarVisualSpec(
    val identityKey: String,
    val gender: AvatarGender,
    val professionKey: String,
    val portraitAssetKey: String,
    val outfitAssetKey: String,
    val backgroundAssetKey: String,
    val motionState: AvatarMotionState,
    val preserveFaceIdentity: Boolean = true
) {
    /** Stable key used by the renderer to keep the same face across outfit changes. */
    val faceIdentityToken: String
        get() = "nexa-avatar:$identityKey:${gender.key}"

    /** Resource naming convention: avatar_<gender>_<key>. */
    val portraitResourceName: String
        get() = "avatar_${gender.key}_${portraitAssetKey}"

    val outfitResourceName: String
        get() = "outfit_${gender.key}_${outfitAssetKey}"

    val backgroundResourceName: String
        get() = "avatar_scene_${backgroundAssetKey}"
}

internal object AvatarVisualContract {
    fun create(
        persona: AvatarPersona,
        genderPreference: String,
        motionState: AvatarMotionState = AvatarMotionState.IDLE
    ): AvatarVisualSpec {
        val gender = AvatarGender.fromPreference(genderPreference)
        return AvatarVisualSpec(
            identityKey = "nexa-primary",
            gender = gender,
            professionKey = persona.assetKey,
            portraitAssetKey = "primary",
            outfitAssetKey = persona.assetKey,
            backgroundAssetKey = persona.assetKey,
            motionState = motionState
        )
    }

    /** Outfit and scene may change; the face identity token must remain stable. */
    fun changeProfession(
        current: AvatarVisualSpec,
        persona: AvatarPersona
    ): AvatarVisualSpec = current.copy(
        professionKey = persona.assetKey,
        outfitAssetKey = persona.assetKey,
        backgroundAssetKey = persona.assetKey
    )
}
