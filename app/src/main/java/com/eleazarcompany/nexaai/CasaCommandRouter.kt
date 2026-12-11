package com.eleazarcompany.nexaai

import android.content.Context

/** Hardware actions are confirmed only after a real Roku ECP response. */
internal object CasaCommandRouter {
    suspend fun reply(context: Context, command: String): String? {
        return when (val intent = CasaCommandParser.parse(command)) {
            CasaIntent.OpenRouterAdmin -> CasaRouterLocal.openAdmin(context)
            is CasaIntent.Unknown -> null
            CasaIntent.ListDevices -> {
                val devices = runCatching { RokuEcpClient.discover(context) }.getOrDefault(emptyList())
                val services = runCatching { CasaNetworkDiscovery.discover(context) }.getOrDefault(emptyList())
                val rokuLines = devices.map { "• Roku: ${it.displayName} (${it.host})" }
                val homeAssistantLines = runCatching { CasaHomeAssistantClient.listEntities(context) }.getOrDefault(emptyList())
                val windowsBridgeLines = runCatching { CasaBridgeClient.listDevices(context) }
                    .getOrDefault(emptyList()).map { it.displayLine() }
                val serviceLines = services.map { service ->
                    "• ${service.category}: ${service.name}" +
                        (service.host?.let { " ($it)" } ?: "") +
                        (service.port?.let { ":$it" } ?: "")
                }
                val gatewayInfo = runCatching { CasaRouterLocal.inspect(context) }.getOrNull()
                val lanHosts = runCatching { CasaLanScanner.scan(context) }.getOrDefault(emptyList())
                    .filter { it.address != gatewayInfo?.address }
                val lanLines = lanHosts.map { host ->
                    "• Equipo que respondió: ${host.address} (puertos TCP: ${host.openPorts.joinToString(", ")})"
                }
                val lines = rokuLines + windowsBridgeLines.map { "• $it" } + serviceLines + homeAssistantLines.map { "• Home Assistant: $it" } + lanLines
                val gatewayLine = gatewayInfo?.let {
                    "\nPuerta de enlace de tu Wi-Fi: ${it.address}" +
                        (it.adminUrl?.let { url -> "\nPanel web detectado: $url" } ?: "\nNo detecté una interfaz web en los puertos habituales.")
                }.orEmpty()
                val inventoryNote = "\nEl escaneo TCP es de solo lectura y muestra únicamente equipos que respondieron en puertos comunes; puede omitir celulares y otros aparatos. Para el inventario completo, revisa la lista de clientes DHCP/WLAN del módem."
                if (lines.isEmpty()) {
                    "No encontré dispositivos anunciados ni entidades integradas en esta búsqueda. Eso no significa que la red esté vacía.$gatewayLine$inventoryNote"
                } else {
                    "Esto es lo que NEXA detectó anunciándose en la red local:\n" + lines.joinToString("\n") +
                        gatewayLine + inventoryNote
                }
            }
            is CasaIntent.OpenStreamingApp -> {
                val device = selectRoku(context, intent.targetName)
                if (device != null) RokuEcpClient.launchApp(device, intent.appName)
                else {
                    val bridge = selectBridgeRoku(context, intent.targetName)
                        ?: return "No pude identificar un Roku único ni desde el teléfono ni desde la laptop."
                    val app = bridgeAppName(intent.appName)
                        ?: return "El puente Windows todavía no tiene un comando configurado para esa aplicación."
                    CasaBridgeClient.rokuLaunch(context, bridge.ip, app)
                }
            }
            is CasaIntent.SearchAndPlay -> {
                val device = selectRoku(context, intent.targetName)
                val opened = if (device != null) RokuEcpClient.launchApp(device, intent.appName)
                else {
                    val bridge = selectBridgeRoku(context, intent.targetName)
                        ?: return "No pude identificar un Roku único ni desde el teléfono ni desde la laptop."
                    val app = bridgeAppName(intent.appName)
                        ?: return "El puente Windows todavía no tiene un comando configurado para esa aplicación."
                    CasaBridgeClient.rokuLaunch(context, bridge.ip, app)
                }
                if (opened.startsWith("Abrí ") || opened.startsWith("Solicité abrir ")) "$opened Ahora busca «${intent.title}» dentro de la aplicación; la búsqueda y reproducción automáticas dependen de lo que permita esa app."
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
                if (device != null) RokuEcpClient.controlTv(device, intent.action)
                else {
                    val bridge = selectBridgeRoku(context, intent.targetName)
                        ?: return "No pude identificar un televisor Roku único ni desde el teléfono ni desde la laptop."
                    val key = when (intent.action) {
                        CasaTvAction.VOLUME_UP -> "VolumeUp"
                        CasaTvAction.VOLUME_DOWN -> "VolumeDown"
                        CasaTvAction.MUTE, CasaTvAction.UNMUTE -> "VolumeMute"
                        CasaTvAction.PLAY, CasaTvAction.PAUSE -> "Play"
                    }
                    CasaBridgeClient.rokuKeypress(context, bridge.ip, key)
                }
            }
            is CasaIntent.SetLightBrightness ->
                CasaHomeAssistantClient.setBrightness(context, intent.targetName, intent.percent)
            is CasaIntent.SetSmartHomePower ->
                CasaHomeAssistantClient.setPower(context, intent.domain, intent.targetName, intent.enabled)
            is CasaIntent.SetClimateTemperature ->
                CasaHomeAssistantClient.setTemperature(context, intent.targetName, intent.celsius)
            is CasaIntent.BlockInternet -> {
                val opened = CasaRouterLocal.openAdmin(context)
                "Solicitud de bloqueo para «${intent.targetName}»${intent.durationMillis?.let { " durante ${formatDuration(it)}" } ?: ""}. $opened\n\nEn el panel del ZTE ZXHN F679L, busca la sección WLAN / Control de acceso o Lista negra (el nombre puede variar según el firmware). Identifica el equipo por su dirección MAC y agrega únicamente ese equipo a la lista de bloqueo. No uses Lista blanca ni cambies el modo global.\n\nIMPORTANTE: no bloquees el celular desde el que estás administrando el módem; podrías perder el acceso. NEXA no ha aplicado el bloqueo automáticamente."
            }
            is CasaIntent.RestoreInternet -> {
                val opened = CasaRouterLocal.openAdmin(context)
                "Solicitud para desbloquear «${intent.targetName}». $opened\n\nEn el ZTE, entra a WLAN / Control de acceso o Lista negra, localiza la dirección MAC exacta del equipo y elimina solo esa regla de bloqueo. No cambies a Lista blanca ni borres reglas de otros dispositivos. NEXA no ha modificado la configuración automáticamente."
            }
        }
    }

    private suspend fun selectRoku(context: Context, target: String?): RokuDevice? {
        val devices = runCatching { RokuEcpClient.discover(context) }.getOrDefault(emptyList())
        return selectUniqueRoku(devices, target)
    }

    private suspend fun selectBridgeRoku(context: Context, target: String?): CasaBridgeDevice? {
        val devices = runCatching { CasaBridgeClient.listDevices(context) }
            .getOrDefault(emptyList()).filter { it.type.equals("roku", ignoreCase = true) }
        val requested = target?.trim()?.lowercase().orEmpty()
        val matches = if (requested.isBlank() || requested in listOf("roku", "tv", "television", "televisor", "hisense")) {
            devices
        } else {
            devices.filter { it.ip.contains(requested) || it.server.contains(requested, ignoreCase = true) }
        }
        return matches.singleOrNull()
    }

    private fun bridgeAppName(value: String): String? = when (
        value.lowercase().replace(" ", "").replace("+", "plus")
    ) {
        "netflix" -> "Netflix"
        "youtube" -> "YouTube"
        "primevideo" -> "PrimeVideo"
        "disneyplus" -> "DisneyPlus"
        "hulu" -> "Hulu"
        else -> null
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
