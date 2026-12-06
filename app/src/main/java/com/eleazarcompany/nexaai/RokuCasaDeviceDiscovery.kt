package com.eleazarcompany.nexaai

import android.content.Context

/** Bridges Roku ECP discovery into the common NEXA CASA device model. */
internal class RokuCasaDeviceDiscovery(private val context: Context) : CasaDeviceDiscovery {
    override suspend fun discover(): List<CasaDevice> =
        RokuEcpClient.discover(context).map(RokuCasaDeviceMapper::toCasaDevice)
}

internal object RokuCasaDeviceMapper {
    fun toCasaDevice(device: RokuDevice): CasaDevice {
        val capabilities = buildSet {
            add("app_launch")
            if (device.isTv) {
                add("power")
                add("volume")
                add("mute")
                add("playback_keys")
            }
        }
        return CasaDevice(
            id = device.host,
            type = if (device.isTv) CasaDeviceType.TV else CasaDeviceType.UNKNOWN,
            reportedName = device.friendlyName.ifBlank { device.displayName },
            ipAddress = device.host,
            manufacturer = device.modelName,
            connectionState = CasaConnectionState.ONLINE,
            discoverySource = CasaDiscoverySource.ROKU_ECP,
            capabilities = capabilities
        )
    }
}
