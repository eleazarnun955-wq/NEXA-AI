package com.eleazarcompany.nexaai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal Roku External Control Protocol adapter. It only sends commands to
 * a Roku device already returned by local SSDP discovery.
 */
internal class CasaRokuEcpController : CasaSmartHomeController {
    override suspend fun execute(intent: CasaIntent, devices: List<CasaDevice>): CasaExecutionResult =
        withContext(Dispatchers.IO) {
            when (intent) {
                is CasaIntent.OpenStreamingApp -> {
                    val device = resolveRoku(intent.targetName, devices)
                        ?: return@withContext CasaExecutionResult(false, "No encontré un Roku disponible en la red local.")
                    val appId = appIdFor(intent.appName)
                        ?: return@withContext CasaExecutionResult(false, "La apertura directa de ${intent.appName} aún no está habilitada.")
                    send(device, "/launch/$appId")
                }
                is CasaIntent.SetDevicePower -> {
                    val device = resolveRoku(intent.targetName, devices)
                        ?: return@withContext CasaExecutionResult(false, "No encontré el Roku indicado.")
                    send(device, if (intent.enabled) "/keypress/PowerOn" else "/keypress/PowerOff")
                }
                is CasaIntent.SearchAndPlay -> CasaExecutionResult(
                    false,
                    "Puedo abrir Roku/Netflix, pero la búsqueda y reproducción de títulos dentro de Netflix no tiene una API pública fiable para controlarla directamente."
                )
                else -> CasaExecutionResult(false, "Esta orden no corresponde al control Roku disponible.")
            }
        }

    private fun resolveRoku(target: String?, devices: List<CasaDevice>): CasaDevice? {
        val candidates = devices.filter {
            it.discoverySource == CasaDiscoverySource.ROKU_ECP &&
                it.ipAddress != null && it.capabilities.contains("roku_ecp")
        }
        if (candidates.isEmpty()) return null
        if (target.isNullOrBlank() || target.equals("television", true) || target.equals("roku", true)) {
            return candidates.singleOrNull() ?: candidates.firstOrNull()
        }
        return candidates.firstOrNull {
            listOfNotNull(it.reportedName, it.userAlias, it.manufacturer).any { name ->
                name.contains(target, ignoreCase = true) || target.contains(name, ignoreCase = true)
            }
        } ?: candidates.singleOrNull()
    }

    private fun send(device: CasaDevice, path: String): CasaExecutionResult {
        val ip = device.ipAddress ?: return CasaExecutionResult(false, "El Roku no informó su dirección local.")
        val connection = runCatching {
            (URL("http://$ip:8060$path").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 2_000
                readTimeout = 2_000
                doOutput = true
                outputStream.use { }
            }
        }.getOrElse {
            return CasaExecutionResult(false, "No se pudo enviar la orden al Roku: ${it.message ?: "error de red"}.")
        }
        return try {
            val code = connection.responseCode
            if (code in 200..299) CasaExecutionResult(true, "Orden enviada al Roku.")
            else CasaExecutionResult(false, "Roku respondió HTTP $code; no confirmó la orden.")
        } catch (error: Exception) {
            CasaExecutionResult(false, "No se pudo confirmar la respuesta del Roku: ${error.message ?: "error de red"}.")
        } finally {
            connection.disconnect()
        }
    }

    internal companion object {
        fun appIdFor(appName: String): String? = when (appName.trim().lowercase()) {
            "netflix" -> "12"
            "youtube" -> "837"
            "prime video" -> "13"
            else -> null
        }
    }
}
