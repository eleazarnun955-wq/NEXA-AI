package com.eleazarcompany.nexaai

import android.content.Context

/** Hardware actions are confirmed only after a real Roku ECP response. */
internal object CasaCommandRouter {
    suspend fun reply(context: Context, command: String): String? {
        return when (val intent = CasaCommandParser.parse(command)) {
            is CasaIntent.Unknown -> null
            CasaIntent.ListDevices -> {
                val devices = runCatching { RokuCasaDeviceDiscovery(context).discover() }.getOrDefault(emptyList())
                if (devices.isEmpty()) {
                    "No encontré equipos Roku en la red Wi-Fi local. Comprueba que teléfono y Roku estén en la misma red y que el TV esté encendido. Esta búsqueda todavía no enumera todos los celulares del router."
                } else {
                    "Encontré estos equipos Roku en tu red local:\n" + devices.joinToString("\n") { "• ${it.displayName} (${it.ipAddress ?: "IP desconocida"})" } +
                        "\nLa detección automática actual cubre Roku; los celulares y demás equipos requieren el adaptador del router."
                }
            }
            is CasaIntent.OpenStreamingApp -> {
                val device = selectRoku(context, intent.targetName)
                    ?: return "No pude identificar un Roku único para esa orden. Si tienes varios, indica cuál televisor quieres controlar."
                RokuEcpClient.launchApp(device, intent.appName)
            }
            is CasaIntent.SearchAndPlay -> {
                val device = selectRoku(context, intent.targetName)
                    ?: return "No pude identificar un Roku único para esa orden. Indica cuál televisor quieres controlar."
                val opened = RokuEcpClient.launchApp(device, intent.appName)
                if (opened.startsWith("Abrí ")) "$opened Ahora busca «${intent.title}» dentro de la aplicación; la búsqueda y reproducción automáticas dependen de lo que permita esa app."
                else opened
            }
            is CasaIntent.SetDevicePower -> {
                val target = intent.targetName.lowercase()
                if (target !in listOf("roku", "hisense", "television", "tv", "televisor") &&
                    !target.contains("roku") && !target.contains("hisense") && !target.contains("television") && !target.contains("televisor")
                ) return "Por ahora el control de energía está disponible para televisores Roku compatibles; todavía no hay un adaptador para ese dispositivo."
                val device = selectRoku(context, intent.targetName)
                    ?: return "No pude identificar un televisor Roku único en la red."
                RokuEcpClient.setPower(device, intent.enabled)
            }
            is CasaIntent.ControlTv -> {
                val device = selectRoku(context, intent.targetName)
                    ?: return "No pude identificar un televisor Roku único para controlar."
                RokuEcpClient.controlTv(device, intent.action)
            }
            is CasaIntent.SetLightBrightness ->
                "Entendí que quieres ajustar ${intent.targetName ?: "la luz"} al ${intent.percent}%. Falta enlazar el controlador compatible de iluminación."
            is CasaIntent.BlockInternet ->
                "Entendí que quieres bloquear Internet para ${intent.targetName}${intent.durationMillis?.let { " durante ${formatDuration(it)}" } ?: ""}. Falta integrar la API de administración de tu router; no he aplicado ningún bloqueo."
            is CasaIntent.RestoreInternet ->
                "Entendí que quieres restaurar Internet para ${intent.targetName}. Falta integrar la API de administración de tu router; no he cambiado la conexión."
        }
    }

    private suspend fun selectRoku(context: Context, target: String?): RokuDevice? {
        val devices = runCatching { RokuEcpClient.discover(context) }.getOrDefault(emptyList())
        return selectUniqueRoku(devices, target)
    }

    internal fun selectUniqueRoku(devices: List<RokuDevice>, target: String?): RokuDevice? {
        if (devices.isEmpty()) return null
        val wanted = target?.trim()?.lowercase().orEmpty()
        val matches = if (wanted.isBlank() || wanted in listOf("television", "tv", "televisor", "roku")) devices
        else devices.filter { it.displayName.contains(wanted, true) || it.modelName.contains(wanted, true) || it.host.equals(wanted, true) }
        return matches.singleOrNull()
    }

    private fun formatDuration(milliseconds: Long): String {
        val minutes = milliseconds / 60_000L
        return when {
            minutes > 0 && minutes % 60L == 0L -> "${minutes / 60L} hora(s)"
            minutes > 0 -> "$minutes minuto(s)"
            else -> "${milliseconds / 1_000L} segundo(s)"
        }
    }
}
