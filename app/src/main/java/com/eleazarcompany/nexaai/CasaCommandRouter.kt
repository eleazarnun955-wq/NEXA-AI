package com.eleazarcompany.nexaai

/** Front door for CASA commands. Never reports hardware actions as successful without an adapter. */
internal object CasaCommandRouter {
    fun reply(command: String): String? = when (val intent = CasaCommandParser.parse(command)) {
        is CasaIntent.Unknown -> null
        CasaIntent.ListDevices ->
            "Entendí que quieres ver los dispositivos conectados. La detección de red local todavía no está activada; no voy a inventar una lista."
        is CasaIntent.OpenStreamingApp ->
            "Entendí que quieres abrir ${intent.appName} en ${intent.targetName ?: "tu TV"}. Falta enlazar el adaptador Roku/TV para enviar esa orden."
        is CasaIntent.SearchAndPlay ->
            "Entendí que quieres buscar «${intent.title}» en ${intent.appName} desde ${intent.targetName ?: "tu TV"}. La búsqueda y reproducción aún necesitan el adaptador de esa plataforma."
        is CasaIntent.SetDevicePower ->
            "Entendí que quieres ${if (intent.enabled) "encender" else "apagar"} ${intent.targetName}. Falta conectar el controlador compatible de ese dispositivo."
        is CasaIntent.SetLightBrightness ->
            "Entendí que quieres ajustar ${intent.targetName ?: "la luz"} al ${intent.percent}%. Falta enlazar el controlador de iluminación."
        is CasaIntent.BlockInternet ->
            "Entendí que quieres bloquear Internet para ${intent.targetName}${intent.durationMillis?.let { " durante ${formatDuration(it)}" } ?: ""}. Esto requiere integrar la administración de tu router; todavía no se ha aplicado ningún bloqueo."
        is CasaIntent.RestoreInternet ->
            "Entendí que quieres restaurar Internet para ${intent.targetName}. Todavía falta conectar la administración autorizada del router; no he cambiado la conexión."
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
