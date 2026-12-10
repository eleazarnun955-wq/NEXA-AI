package com.eleazarcompany.nexaai

/** Device categories discovered by NEXA CASA. */
internal enum class CasaDeviceType { TV, PHONE, TABLET, COMPUTER, LIGHT, PLUG, AIR_CONDITIONER, SPEAKER, UNKNOWN }
internal enum class CasaConnectionState { ONLINE, OFFLINE, UNKNOWN }
internal enum class CasaDiscoverySource { ROUTER, ROKU_ECP, SSDP, MDNS, MATTER, HOME_ASSISTANT, MANUAL }

internal data class CasaDevice(
    val id: String,
    val type: CasaDeviceType,
    val reportedName: String? = null,
    val userAlias: String? = null,
    val ipAddress: String? = null,
    val macAddress: String? = null,
    val manufacturer: String? = null,
    val connectionState: CasaConnectionState = CasaConnectionState.UNKNOWN,
    val discoverySource: CasaDiscoverySource,
    val capabilities: Set<String> = emptySet()
) {
    val displayName: String
        get() = userAlias?.takeIf { it.isNotBlank() }
            ?: reportedName?.takeIf { it.isNotBlank() }
            ?: manufacturer?.takeIf { it.isNotBlank() }
            ?: type.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() } + " sin nombre"
}

internal enum class CasaTvAction { VOLUME_UP, VOLUME_DOWN, MUTE, UNMUTE, PLAY, PAUSE }

internal data class CasaAccessBlockRequest(val deviceId: String, val durationMillis: Long? = null)

internal sealed interface CasaIntent {
    data object OpenRouterAdmin : CasaIntent
    data object ListDevices : CasaIntent
    data class OpenStreamingApp(val appName: String, val targetName: String? = null) : CasaIntent
    data class SearchAndPlay(val title: String, val appName: String = "Netflix", val targetName: String? = null) : CasaIntent
    data class SetDevicePower(val targetName: String, val enabled: Boolean) : CasaIntent
    data class ControlTv(val targetName: String, val action: CasaTvAction) : CasaIntent
    data class SetLightBrightness(val targetName: String?, val percent: Int) : CasaIntent
    data class SetSmartHomePower(val targetName: String, val domain: String, val enabled: Boolean) : CasaIntent
    data class SetClimateTemperature(val targetName: String?, val celsius: Double) : CasaIntent
    data class BlockInternet(val targetName: String, val durationMillis: Long?) : CasaIntent
    data class RestoreInternet(val targetName: String) : CasaIntent
    data class Unknown(val originalText: String) : CasaIntent
}

internal interface CasaDeviceDiscovery { suspend fun discover(): List<CasaDevice> }
internal interface CasaSmartHomeController {
    suspend fun execute(intent: CasaIntent, devices: List<CasaDevice>): CasaExecutionResult
}
internal interface CasaRouterAccessController {
    suspend fun blockInternet(request: CasaAccessBlockRequest): CasaExecutionResult
    suspend fun restoreInternet(deviceId: String): CasaExecutionResult
}
internal data class CasaExecutionResult(
    val success: Boolean,
    val message: String,
    val requiresOwnerConfirmation: Boolean = false
)
