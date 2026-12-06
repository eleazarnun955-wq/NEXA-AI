package com.eleazarcompany.nexaai

import android.content.Context

/**
 * Single entry point for CASA voice intents. Unsupported ecosystems return an
 * explicit explanation; no router or smart-home command is simulated.
 */
internal class CasaVoiceCommandRouter(context: Context) {
    private val discovery: CasaDeviceDiscovery = CasaSsdpDiscovery(context)
    private val rokuController = CasaRokuEcpController()

    suspend fun handle(command: String): String? {
        return when (val intent = CasaCommandParser.parse(command)) {
            CasaIntent.ListDevices -> {
                val devices = discovery.discover()
                if (devices.isEmpty()) {
                    "No encontré dispositivos que anuncien servicios SSDP en tu red. Esto no significa que no haya celulares conectados: para ver el inventario completo necesito integrar la API de administración de tu router."
                } else {
                    val lines = devices.joinToString("\n") { device ->
                        val type = device.type.name.lowercase().replace('_', ' ')
                        val maker = device.manufacturer?.let { " · fabricante: $it" }.orEmpty()
                        "• ${device.displayName} · $type · conectado$maker"
                    }
                    "Estos son los equipos que respondieron al descubrimiento local (no es todavía la lista completa del router):\n$lines"
                }
            }
            is CasaIntent.OpenStreamingApp,
            is CasaIntent.SearchAndPlay -> {
                val devices = discovery.discover()
                rokuController.execute(intent, devices).message
            }
            is CasaIntent.SetDevicePower -> {
                if (intent.targetName.equals("television", true) ||
                    intent.targetName.contains("roku", true) ||
                    intent.targetName.contains("hisense", true)
                ) {
                    val devices = discovery.discover()
                    rokuController.execute(intent, devices).message
                } else {
                    "Todavía no hay un controlador de focos o enchufes conectado. No cambié ningún aparato."
                }
            }
            is CasaIntent.BlockInternet ->
                "Reconocí que quieres bloquear a ${intent.targetName}, pero todavía no está integrada la API de administración de tu router. No bloqueé ningún dispositivo."
            is CasaIntent.RestoreInternet ->
                "Reconocí que quieres restaurar el acceso de ${intent.targetName}, pero todavía no está integrada la API de tu router. No cambié la red."
            is CasaIntent.SetLightBrightness ->
                "El control de brillo todavía necesita un puente compatible, como Matter o Home Assistant. No cambié ninguna luz."
            is CasaIntent.Unknown -> null
        }
    }
}
