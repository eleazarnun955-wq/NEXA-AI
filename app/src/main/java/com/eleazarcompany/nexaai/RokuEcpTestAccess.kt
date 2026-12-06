package com.eleazarcompany.nexaai

internal object RokuEcpTestAccess {
    fun deviceName(xml: String): String = Regex("<friendly-device-name>(.*?)</friendly-device-name>", RegexOption.DOT_MATCHES_ALL)
        .find(xml)?.groupValues?.get(1).orEmpty()
    fun isTv(xml: String): Boolean = Regex("<is-tv>(.*?)</is-tv>").find(xml)?.groupValues?.get(1) == "true"
}
