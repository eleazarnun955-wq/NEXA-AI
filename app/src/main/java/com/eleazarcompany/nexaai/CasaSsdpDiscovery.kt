package com.eleazarcompany.nexaai

import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URL
import java.net.URLConnection
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Local-network SSDP discovery. It only inspects devices that answer standard
 * multicast discovery; it does not sweep IP ranges or probe unrelated hosts.
 */
internal class CasaSsdpDiscovery(
    context: Context,
    private val responseWindowMillis: Long = 2_400L
) : CasaDeviceDiscovery {
    private val appContext = context.applicationContext

    override suspend fun discover(): List<CasaDevice> = withContext(Dispatchers.IO) {
        val wifi = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return@withContext emptyList()
        val lock = runCatching { wifi.createMulticastLock("nexa-casa-ssdp").apply { setReferenceCounted(false); acquire() } }
            .getOrNull()
        try {
            discoverSsdp()
        } finally {
            runCatching { lock?.release() }
        }
    }

    private fun discoverSsdp(): List<CasaDevice> {
        val found = linkedMapOf<String, CasaDevice>()
        DatagramSocket(null).use { socket ->
            socket.reuseAddress = true
            socket.bind(InetSocketAddress(0))
            socket.soTimeout = 250
            val multicast = InetAddress.getByName(SSDP_ADDRESS)
            SEARCH_TARGETS.forEach { target ->
                val request = (
                    "M-SEARCH * HTTP/1.1\r\n" +
                        "HOST: $SSDP_ADDRESS:$SSDP_PORT\r\n" +
                        "MAN: \"ssdp:discover\"\r\n" +
                        "MX: 1\r\n" +
                        "ST: $target\r\n\r\n"
                    ).toByteArray(Charsets.US_ASCII)
                socket.send(DatagramPacket(request, request.size, multicast, SSDP_PORT))
            }
            val deadline = System.nanoTime() + responseWindowMillis * 1_000_000L
            val buffer = ByteArray(8_192)
            while (System.nanoTime() < deadline) {
                val packet = DatagramPacket(buffer, buffer.size)
                try {
                    socket.receive(packet)
                } catch (_: java.net.SocketTimeoutException) {
                    continue
                } catch (_: Exception) {
                    break
                }
                val response = String(packet.data, packet.offset, packet.length, Charsets.ISO_8859_1)
                val location = HEADER_LOCATION.find(response)?.groupValues?.get(1)?.trim() ?: continue
                val server = HEADER_SERVER.find(response)?.groupValues?.get(1)?.trim()
                val st = HEADER_ST.find(response)?.groupValues?.get(1)?.trim()
                val device = readDescription(location, server, st) ?: continue
                found[device.id] = device
            }
        }
        return found.values.toList()
    }

    private fun readDescription(location: String, server: String?, st: String?): CasaDevice? {
        val url = runCatching { URL(location) }.getOrNull() ?: return null
        if (url.protocol != "http" || url.userInfo != null) return null
        val address = runCatching { InetAddress.getByName(url.host) }.getOrNull() ?: return null
        if (!(address.isSiteLocalAddress || address.isLinkLocalAddress || address.isLoopbackAddress)) return null

        val root = runCatching {
            val connection: URLConnection = url.openConnection()
            connection.connectTimeout = 1_200
            connection.readTimeout = 1_200
            connection.getInputStream().use { input ->
                val factory = DocumentBuilderFactory.newInstance().apply {
                    setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                    setFeature("http://xml.org/sax/features/external-general-entities", false)
                    setFeature("http://xml.org/sax/features/external-parameter-entities", false)
                    setExpandEntityReferences(false)
                }
                factory.newDocumentBuilder().parse(input).documentElement
            }
        }.getOrNull()

        val friendly = root?.textOf("friendlyName")
        val manufacturer = root?.textOf("manufacturer")
        val model = root?.textOf("modelName")
        val udn = root?.textOf("UDN")
        val serverText = server.orEmpty()
        val isRoku = listOf(location, st.orEmpty(), serverText, manufacturer.orEmpty(), model.orEmpty())
            .any { it.contains("roku", ignoreCase = true) }
        val id = udn?.takeIf { it.isNotBlank() } ?: st?.takeIf { it.isNotBlank() } ?: location
        return CasaDevice(
            id = id,
            type = if (isRoku) CasaDeviceType.TV else CasaDeviceType.UNKNOWN,
            reportedName = friendly,
            ipAddress = address.hostAddress,
            manufacturer = manufacturer ?: if (isRoku) "Roku" else null,
            connectionState = CasaConnectionState.ONLINE,
            discoverySource = if (isRoku) CasaDiscoverySource.ROKU_ECP else CasaDiscoverySource.SSDP,
            capabilities = if (isRoku) setOf("roku_ecp", "launch_app", "keypress") else emptySet()
        )
    }

    private fun Element.textOf(tag: String): String? =
        getElementsByTagName(tag).item(0)?.textContent?.trim()?.takeIf { it.isNotEmpty() }

    private companion object {
        const val SSDP_ADDRESS = "239.255.255.250"
        const val SSDP_PORT = 1900
        val SEARCH_TARGETS = listOf("ssdp:all", "upnp:rootdevice", "roku:ecp")
        val HEADER_LOCATION = Regex("(?im)^LOCATION\\s*:\\s*(https?://[^\\s]+)")
        val HEADER_SERVER = Regex("(?im)^SERVER\\s*:\\s*([^\\r\\n]+)")
        val HEADER_ST = Regex("(?im)^ST\\s*:\\s*([^\\r\\n]+)")
    }
}
