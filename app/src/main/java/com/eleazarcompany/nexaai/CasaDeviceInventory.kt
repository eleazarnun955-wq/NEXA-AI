package com.eleazarcompany.nexaai

/** Merges independent local discovery sources without claiming a complete router inventory. */
internal data class CasaDetectedDevice(
    val name: String,
    val address: String?,
    val details: List<String>
)

internal object CasaDeviceInventory {
    fun combine(
        rokuDevices: List<RokuDevice>,
        services: List<CasaNetworkService>,
        hosts: List<CasaLanScanner.Host>
    ): List<CasaDetectedDevice> {
        val merged = linkedMapOf<String, MutableCasaDevice>()

        fun add(name: String, address: String?, detail: String) {
            val cleanAddress = address?.takeIf { it.isNotBlank() }
            val cleanName = name.ifBlank { "Equipo sin nombre" }
            val key = cleanAddress?.lowercase() ?: "name:${cleanName.lowercase()}"
            val item = merged.getOrPut(key) { MutableCasaDevice(cleanName, cleanAddress, linkedSetOf()) }
            if (item.name == "Equipo sin nombre" && cleanName != item.name) item.name = cleanName
            item.details += detail
        }

        rokuDevices.forEach { add(it.displayName, it.host, "Televisor Roku · ${it.modelName}") }
        services.forEach { service ->
            add(service.name, service.host, service.category + (service.port?.let { " · puerto $it" } ?: ""))
        }
        hosts.forEach { host ->
            add("Equipo sin nombre", host.address, "Respondió en puertos TCP: ${host.openPorts.joinToString(", ")}")
        }

        return merged.values.map { CasaDetectedDevice(it.name, it.address, it.details.toList()) }
            .sortedWith(compareBy<CasaDetectedDevice> { it.name.lowercase() }.thenBy { it.address.orEmpty() })
    }

    private data class MutableCasaDevice(
        var name: String,
        val address: String?,
        val details: LinkedHashSet<String>
    )
}
