package com.eleazarcompany.nexaai

import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.net.HttpURLConnection
import java.util.Locale

internal data class RokuDevice(val host: String, val friendlyName: String, val modelName: String, val isTv: Boolean) {
    val displayName: String get() = friendlyName.ifBlank { modelName.ifBlank { "Roku ($host)" } }
}

/** Roku ECP client. Controls only Roku devices discovered on the same local network via SSDP. */
internal object RokuEcpClient {
    private const val SSDP_ADDRESS = "239.255.255.250"
    private const val SSDP_PORT = 1900
    private const val ECP_PORT = 8060
    private const val DISCOVERY_WINDOW_MS = 3_000L
    private const val SEARCH_INTERVAL_MS = 800L

    suspend fun discover(context: Context): List<RokuDevice> = withContext(Dispatchers.IO) {
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val lock = runCatching {
            wifi?.createMulticastLock("nexa-roku-ssdp")?.apply {
                setReferenceCounted(false)
                acquire()
            }
        }.getOrNull()
        try {
            val request = ("M-SEARCH * HTTP/1.1\r\nHOST: $SSDP_ADDRESS:$SSDP_PORT\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: roku:ecp\r\n\r\n")
                .toByteArray(Charsets.US_ASCII)
            val candidateHosts = linkedSetOf<String>()
            DatagramSocket().use { socket ->
                socket.soTimeout = 250
                val destination = InetAddress.getByName(SSDP_ADDRESS)
                val until = System.currentTimeMillis() + DISCOVERY_WINDOW_MS
                var nextSearchAt = 0L
                while (System.currentTimeMillis() < until) {
                    val now = System.currentTimeMillis()
                    if (now >= nextSearchAt) {
                        socket.send(DatagramPacket(request, request.size, destination, SSDP_PORT))
                        nextSearchAt = now + SEARCH_INTERVAL_MS
                    }
                    val buffer = ByteArray(4096)
                    val packet = DatagramPacket(buffer, buffer.size)
                    try {
                        socket.receive(packet)
                        val response = String(packet.data, packet.offset, packet.length, Charsets.UTF_8)
                        val host = parseSsdpLocation(response) ?: continue
                        val address = runCatching { InetAddress.getByName(host) }.getOrNull() ?: continue
                        if (address.isSiteLocalAddress || address.isLinkLocalAddress) candidateHosts.add(host)
                    } catch (_: java.net.SocketTimeoutException) {
                        // Keep the discovery window alive so the next M-SEARCH can be sent.
                    }
                }
            }
            // Query each validated Roku once, after collecting announcements, so one slow
            // device cannot prevent other Roku responses from being received.
            candidateHosts.mapNotNull { host -> queryDeviceInfo(host) }
        } finally {
            runCatching { if (lock?.isHeld == true) lock.release() }
        }
    }

    /** Returns a host only for a successful SSDP response explicitly identifying Roku ECP. */
    internal fun parseSsdpLocation(response: String): String? {
        val lines = response.lineSequence().map(String::trim).filter(String::isNotEmpty).toList()
        if (lines.firstOrNull()?.startsWith("HTTP/1.1 200", ignoreCase = true) != true &&
            lines.firstOrNull()?.startsWith("HTTP/1.0 200", ignoreCase = true) != true
        ) return null
        val headers = lines.drop(1).mapNotNull { line ->
            val separator = line.indexOf(':')
            if (separator <= 0) null else line.substring(0, separator).trim().lowercase(Locale.ROOT) to
                line.substring(separator + 1).trim()
        }.toMap()
        if (!headers["st"].equals("roku:ecp", ignoreCase = true)) return null
        val location = headers["location"] ?: return null
        val uri = runCatching { URI(location) }.getOrNull() ?: return null
        if (!uri.scheme.equals("http", ignoreCase = true)) return null
        if (uri.port != -1 && uri.port != ECP_PORT) return null
        return uri.host?.takeIf { it.isNotBlank() }
    }

    suspend fun launchApp(device: RokuDevice, appName: String): String = withContext(Dispatchers.IO) {
        val apps = queryApps(device.host)
        val wanted = normalize(appName)
        val app = apps.entries.firstOrNull { normalize(it.value) == wanted }
            ?: apps.entries.firstOrNull { normalize(it.value).contains(wanted) || wanted.contains(normalize(it.value)) }
            ?: return@withContext "No encontré $appName entre las aplicaciones instaladas en ${device.displayName}."
        val code = request(device.host, "/launch/${app.key}", "POST")
        if (code in 200..299) "Abrí $appName en ${device.displayName}."
        else "El Roku respondió HTTP $code al intentar abrir $appName."
    }

    suspend fun setPower(device: RokuDevice, enabled: Boolean): String = withContext(Dispatchers.IO) {
        if (!device.isTv) return@withContext "${device.displayName} es un reproductor Roku, no un televisor Roku; no envié una orden de energía."
        val key = if (enabled) "PowerOn" else "PowerOff"
        val code = request(device.host, "/keypress/$key", "POST")
        if (code in 200..299) {
            if (enabled) "Envié la orden de encendido a ${device.displayName}." else "Envié la orden de apagado a ${device.displayName}."
        } else "El televisor Roku respondió HTTP $code a la orden de energía."
    }

    suspend fun controlTv(device: RokuDevice, action: CasaTvAction): String = withContext(Dispatchers.IO) {
        if (!device.isTv) return@withContext "${device.displayName} no está identificado como televisor Roku; no envié esa orden."
        val key = keyForAction(action)
            ?: return@withContext "No envié la orden de silencio a ${device.displayName}: Roku ECP usa un botón que alterna entre silenciar y activar sonido, y no tengo una lectura fiable del estado actual para evitar cambiarlo al contrario."
        val code = request(device.host, "/keypress/$key", "POST")
        if (code !in 200..299) return@withContext "El Roku respondió HTTP $code al controlar el televisor."
        when (action) {
            CasaTvAction.VOLUME_UP -> "Subí el volumen de ${device.displayName}."
            CasaTvAction.VOLUME_DOWN -> "Bajé el volumen de ${device.displayName}."
            CasaTvAction.MUTE -> "Silencié ${device.displayName}."
            CasaTvAction.UNMUTE -> "Envié la orden para quitar el silencio a ${device.displayName}."
            CasaTvAction.PLAY -> "Envié reproducir a ${device.displayName}."
            CasaTvAction.PAUSE -> "Envié pausar a ${device.displayName}."
        }
    }

    /** Returns null for toggle-only mute commands because ECP cannot guarantee the requested final state. */
    internal fun keyForAction(action: CasaTvAction): String? = when (action) {
        CasaTvAction.VOLUME_UP -> "VolumeUp"
        CasaTvAction.VOLUME_DOWN -> "VolumeDown"
        CasaTvAction.PLAY -> "Play"
        CasaTvAction.PAUSE -> "Pause"
        CasaTvAction.MUTE, CasaTvAction.UNMUTE -> null
    }

    private fun queryDeviceInfo(host: String): RokuDevice? {
        val xml = requestBody(host, "/query/device-info", "GET") ?: return null
        return parseDeviceInfo(host, xml)
    }

    internal fun parseDeviceInfo(host: String, xml: String): RokuDevice {
        val isTv = tag(xml, "is-tv").equals("true", ignoreCase = true)
        val friendly = tag(xml, "friendly-device-name").orEmpty()
        val model = listOfNotNull(tag(xml, "vendor-name"), tag(xml, "model-name"), tag(xml, "model-number"))
            .filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Roku" }
        return RokuDevice(host, friendly, model, isTv)
    }

    private fun queryApps(host: String): Map<String, String> {
        val xml = requestBody(host, "/query/apps", "GET") ?: return emptyMap()
        return parseApps(xml)
    }

    internal fun parseApps(xml: String): Map<String, String> {
        val regex = Regex("""<app\b[^>]*id=["']([^"']+)["'][^>]*>(.*?)</app>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        return regex.findAll(xml).associate { match ->
            match.groupValues[1] to xmlUnescape(match.groupValues[2].trim())
        }
    }

    private fun requestBody(host: String, path: String, method: String): String? {
        val connection = openConnection(host, path, method) ?: return null
        return try {
            if (connection.responseCode !in 200..299) null else connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) { null } finally { connection.disconnect() }
    }

    private fun request(host: String, path: String, method: String): Int {
        val connection = openConnection(host, path, method) ?: return -1
        return try { connection.responseCode } catch (_: Exception) { -1 } finally { connection.disconnect() }
    }

    private fun openConnection(host: String, path: String, method: String): HttpURLConnection? = try {
        (URL("http://$host:$ECP_PORT$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 1_800
            readTimeout = 1_800
            useCaches = false
            if (method == "POST") doOutput = true
        }
    } catch (_: Exception) { null }

    private fun tag(xml: String, name: String): String? =
        Regex("<$name>(.*?)</$name>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(xml)?.groupValues?.get(1)?.let(::xmlUnescape)?.trim()

    private fun xmlUnescape(value: String): String = value.replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'")

    private fun normalize(value: String): String = value.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }
}
