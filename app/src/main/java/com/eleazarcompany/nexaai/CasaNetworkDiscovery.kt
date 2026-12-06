package com.eleazarcompany.nexaai

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

internal data class CasaNetworkService(
    val name: String,
    val serviceType: String,
    val host: String?,
    val port: Int?
) {
    val category: String get() = when (serviceType.lowercase()) {
        "_googlecast._tcp." -> "Google Cast"
        "_airplay._tcp." -> "AirPlay"
        "_ipp._tcp." -> "Impresora"
        "_hap._tcp." -> "Accesorio HomeKit"
        "_matter._tcp." -> "Matter"
        else -> "Servicio de red"
    }
}

/**
 * Discovers only services explicitly advertised through DNS-SD/mDNS.
 * This is not a complete Wi-Fi client inventory; use the router's client list for that.
 */
internal object CasaNetworkDiscovery {
    private val serviceTypes = listOf(
        "_googlecast._tcp.",
        "_airplay._tcp.",
        "_ipp._tcp.",
        "_hap._tcp.",
        "_matter._tcp."
    )

    suspend fun discover(context: Context): List<CasaNetworkService> = withContext(Dispatchers.IO) {
        val manager = context.applicationContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
            ?: return@withContext emptyList()
        val found = linkedMapOf<String, CasaNetworkService>()
        for (type in serviceTypes) {
            discoverType(manager, type, found)
        }
        found.values.toList()
    }

    private suspend fun discoverType(
        manager: NsdManager,
        type: String,
        found: MutableMap<String, CasaNetworkService>
    ) {
        var listener: NsdManager.DiscoveryListener? = null
        val started = AtomicBoolean(false)
        try {
            withTimeoutOrNull(1_700L) {
                suspendCancellableCoroutine<Unit> { continuation ->
                    val discovery = object : NsdManager.DiscoveryListener {
                        override fun onDiscoveryStarted(serviceType: String) { started.set(true) }
                        override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                            if (!serviceInfo.serviceType.equals(type, ignoreCase = true)) return
                            manager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                                override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
                                    synchronized(found) {
                                        val key = "${info.serviceName}|${info.serviceType}"
                                        found.putIfAbsent(key, CasaNetworkService(info.serviceName, type, null, null))
                                    }
                                }
                                override fun onServiceResolved(info: NsdServiceInfo) {
                                    synchronized(found) {
                                        val key = "${info.serviceName}|${info.serviceType}"
                                        found[key] = CasaNetworkService(
                                            info.serviceName,
                                            type,
                                            info.host?.hostAddress,
                                            info.port
                                        )
                                    }
                                }
                            })
                        }
                        override fun onServiceLost(serviceInfo: NsdServiceInfo) = Unit
                        override fun onDiscoveryStopped(serviceType: String) {
                            if (continuation.isActive) continuation.resume(Unit)
                        }
                        override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                            runCatching { manager.stopServiceDiscovery(this) }
                            if (continuation.isActive) continuation.resume(Unit)
                        }
                        override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                            runCatching { manager.stopServiceDiscovery(this) }
                        }
                    }
                    listener = discovery
                    try {
                        manager.discoverServices(type, NsdManager.PROTOCOL_DNS_SD, discovery)
                    } catch (_: Exception) {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
                    continuation.invokeOnCancellation {
                        if (started.get()) runCatching { manager.stopServiceDiscovery(discovery) }
                    }
                }
            }
        } finally {
            listener?.let { runCatching { manager.stopServiceDiscovery(it) } }
            // Give resolve callbacks a short opportunity to finish before moving to the next type.
            delay(120L)
        }
    }
}
