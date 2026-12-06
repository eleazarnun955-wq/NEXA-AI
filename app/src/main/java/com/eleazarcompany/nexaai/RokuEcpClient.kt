package com.eleazarcompany.nexaai

import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.net.URL
import java.net.HttpURLConnection
import java.util.Locale

internal data class RokuDevice(val host: String, val friendlyName: String, val modelName: String, val isTv: Boolean) {
    val displayName: String get() = friendlyName.ifBlank { modelName.ifBlank { "Roku (${host})" } }
}

/** Roku ECP client. Controls only devices discovered on the same local network via SSDP. */
internal object RokuEcpClient {
    private const val SSDP_ADDRESS = "239.255.255.250"
    private const val SSDP_PORT = 1900
    private const val ECP_PORT = 8060

    suspend fun discover(context: Context): List<RokuDevice> = withContext(Dispatchers.IO) {
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val lock = runCatching { wifi?.createMulticastLock("nexa-roku-ssdp")?.apply { setReferenceCounted(false); acquire() } }.getOrNull()
        try {
            val request = ("M-SEARCH * HTTP/1.1\r\nHOST: $SSDP_ADDRESS:$SSDP_PORT\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: roku:ecp\r\n\r\n").toByteArray(Charsets.US_ASCII)
            val found = linkedMapOf<String, RokuDevice>()
            DatagramSocket().use { socket ->
                socket.soTimeout = 350
                socket.send(DatagramPacket(request, request.size, InetAddress.getByName(SSDP_ADDRESS), SSDP_PORT))
                val until = System.currentTimeMillis() + 2_500L
                while (System.currentTimeMillis() < until) {
                    val buffer = ByteArray(4096)
                    val packet = DatagramPacket(buffer, buffer.size)
                    try {
                        socket.receive(packet)
                        val response = String(packet.data, packet.offset, packet.length, Charsets.UTF_8)
                        val location = response.lineSequence().firstOrNull { it.startsWith("LOCATION:", true) }?.substringAfter(':')?.trim()
                        val host = location?.let { runCatching { URI(it).host }.getOrNull() } ?: continue
                        val address = runCatching { InetAddress.getByName(host) }.getOrNull() ?: continue
                        if (!address.isSiteLocalAddress && !address.isLinkLocalAddress) continue
                        queryDeviceInfo(host)?.let { found[host] = it }
                    } catch (_: java.net.SocketTimeoutException) { }
                }
            }
            found.values.toList()
        } finally {
            runCatching { if (lock?.isHeld == true) lock.release() }
        }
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
        val key = when (action) {
            CasaTvAction.VOLUME_UP -> "VolumeUp"
            CasaTvAction.VOLUME_DOWN -> "VolumeDown"
            CasaTvAction.MUTE, CasaTvAction.UNMUTE -> "VolumeMute"
            CasaTvAction.PLAY -> "Play"
            CasaTvAction.PAUSE -> "Pause"
        }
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
