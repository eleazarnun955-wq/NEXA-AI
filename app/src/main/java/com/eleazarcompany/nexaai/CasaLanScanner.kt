package com.eleazarcompany.nexaai

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkAddress
import android.net.Network
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Bounded, read-only LAN probe. It only reports hosts that answer common TCP ports.
 * It cannot see clients that block probes or have no such service; router DHCP/WLAN
 * client tables remain the authoritative inventory.
 */
internal object CasaLanScanner {
    data class Host(val address: String, val openPorts: List<Int>)

    private val portsToCheck = listOf(80, 443, 554, 8060, 8080)
    private const val CONNECT_TIMEOUT_MS = 220
    private const val MAX_PARALLEL_HOSTS = 24
    private const val MAX_HOSTS = 254

    suspend fun scan(context: Context): List<Host> = withContext(Dispatchers.IO) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@withContext emptyList()
        val network: Network = cm.activeNetwork ?: return@withContext emptyList()
        val props = cm.getLinkProperties(network) ?: return@withContext emptyList()
        val local = props.linkAddresses.firstOrNull {
            it.address is Inet4Address && !it.address.isLoopbackAddress
        } ?: return@withContext emptyList()
        val addresses = candidateAddresses(local)
        if (addresses.isEmpty()) return@withContext emptyList()

        val gate = Semaphore(MAX_PARALLEL_HOSTS)
        coroutineScope {
            addresses.map { address ->
                async(Dispatchers.IO) {
                    gate.withPermit {
                        val open = portsToCheck.filter { port -> isOpen(address, port) }
                        if (open.isEmpty()) null else Host(address, open)
                    }
                }
            }.awaitAll().filterNotNull().sortedBy { ipv4ToLong(it.address) }
        }
    }

    internal fun candidateAddresses(linkAddress: LinkAddress): List<String> {
        val ip = linkAddress.address as? Inet4Address ?: return emptyList()
        val host = ipv4ToLong(ip.hostAddress ?: return emptyList())
        val prefix = linkAddress.prefixLength\n        if (prefix !in 1..30) return emptyList()
        val mask = (0xffffffffL shl (32 - prefix)) and 0xffffffffL
        val network = host and mask
        val broadcast = network or (mask xor 0xffffffffL)
        var first = network + 1
        var last = broadcast - 1

        // Keep scans bounded on large subnets by probing only the local /24 segment.
        if (last - first + 1 > MAX_HOSTS) {
            val local24 = host and 0xffffff00L
            first = maxOf(first, local24 + 1)
            last = minOf(last, local24 + 254)
        }
        if (last < first) return emptyList()
        return (first..last).filter { it != host }.take(MAX_HOSTS).map(::longToIpv4)
    }

    private fun isOpen(host: String, port: Int): Boolean = runCatching {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
            true
        }
    }.getOrDefault(false)

    private fun ipv4ToLong(address: String): Long =
        address.split('.').fold(0L) { result, part -> (result shl 8) or (part.toLong() and 0xff) }

    private fun longToIpv4(value: Long): String =
        listOf(24, 16, 8, 0).joinToString(".") { shift -> ((value shr shift) and 0xff).toString() }
}
