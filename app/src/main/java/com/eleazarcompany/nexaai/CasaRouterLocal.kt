package com.eleazarcompany.nexaai

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket

/** Read-only discovery of the phone's default LAN gateway; never changes router settings. */
internal object CasaRouterLocal {
    data class GatewayInfo(val address: String, val adminUrl: String?, val checkedPorts: List<Int>)

    suspend fun inspect(context: Context): GatewayInfo? = withContext(Dispatchers.IO) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return@withContext null
        val network = cm.activeNetwork ?: return@withContext null
        val props = cm.getLinkProperties(network) ?: return@withContext null
        val gateway = props.routes.firstOrNull { it.isDefaultRoute && it.gateway is Inet4Address }?.gateway
            ?.hostAddress ?: return@withContext null
        val ports = listOf(80, 443, 8080, 8443)
        val open = ports.filter { port ->
            runCatching {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(gateway, port), 650)
                    true
                }
            }.getOrDefault(false)
        }
        val url = when {
            443 in open -> "https://$gateway"
            80 in open -> "http://$gateway"
            8080 in open -> "http://$gateway:8080"
            8443 in open -> "https://$gateway:8443"
            else -> null
        }
        GatewayInfo(gateway, url, open)
    }

    suspend fun openAdmin(context: Context): String {
        val info = inspect(context) ?: return "No pude detectar la puerta de enlace de tu Wi-Fi. Conecta el teléfono a la red de casa e inténtalo otra vez."
        val url = info.adminUrl ?: "http://" + info.address
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            if (info.adminUrl != null) "Abrí el panel local del módem en " + url + ". NEXA solo detectó la dirección; no inició sesión ni cambió ajustes."
            else "Abrí " + url + " como intento de acceso al módem. No encontré un puerto web habitual abierto; puede que el firmware use otra dirección o restrinja el panel."
        } catch (_: Exception) {
            "Detecté la puerta de enlace " + info.address + ", pero Android no pudo abrir el navegador."
        }
    }

    suspend fun status(context: Context): String {
        val info = inspect(context) ?: return "No pude detectar la puerta de enlace. Asegúrate de estar conectado al Wi-Fi de casa."
        return if (info.adminUrl != null) {
            "Puerta de enlace detectada: " + info.address + ". Interfaz web respondiendo en " + info.adminUrl + ". Esto no confirma todavía que el firmware permita listar o bloquear celulares."
        } else {
            "Puerta de enlace detectada: " + info.address + ", pero no respondió en los puertos web habituales (80, 443, 8080, 8443). No se modificó ninguna configuración."
        }
    }
}
