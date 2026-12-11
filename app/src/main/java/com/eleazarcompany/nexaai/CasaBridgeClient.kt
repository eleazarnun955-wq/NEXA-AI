package com.eleazarcompany.nexaai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class CasaBridgeConfig(val baseUrl: String, val token: String)

/** Separate encrypted settings for the lightweight Windows NEXA CASA bridge. */
internal object CasaBridgeSettings {
    private const val ALIAS = "nexa_casa_windows_bridge_v1"
    private const val PREFS = "nexa_casa_bridge_secure"
    private const val VALUE = "encrypted_bridge_config"

    fun load(context: Context): CasaBridgeConfig? = runCatching {
        val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(VALUE, null) ?: return null
        val packed = Base64.decode(encoded, Base64.NO_WRAP)
        val ivSize = packed[0].toInt()
        require(ivSize in 12..16)
        val iv = packed.copyOfRange(1, 1 + ivSize)
        val cipherText = packed.copyOfRange(1 + ivSize, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(128, iv))
        val json = JSONObject(String(cipher.doFinal(cipherText), Charsets.UTF_8))
        CasaBridgeConfig(json.getString("url"), json.getString("token"))
    }.getOrNull()

    fun save(context: Context, baseUrl: String, token: String) {
        val normalized = normalizeBaseUrl(baseUrl)
        require(token.trim().length >= 24) { "El token de NEXA CASA debe tener al menos 24 caracteres." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val clear = JSONObject().put("url", normalized).put("token", token.trim())
            .toString().toByteArray(Charsets.UTF_8)
        val encrypted = cipher.doFinal(clear)
        val packed = byteArrayOf(cipher.iv.size.toByte()) + cipher.iv + encrypted
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(VALUE, Base64.encodeToString(packed, Base64.NO_WRAP)).apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(VALUE).apply()
    }

    internal fun normalizeBaseUrl(value: String): String {
        val trimmed = value.trim().trimEnd('/')
        val uri = java.net.URI(trimmed)
        require(uri.scheme == "http" && !uri.host.isNullOrBlank()) {
            "Usa la dirección local de la laptop, por ejemplo http://192.168.1.5:8766"
        }
        require(uri.userInfo == null && uri.query == null && uri.fragment == null && uri.port == 8766) {
            "La dirección debe usar el puerto 8766 y no incluir usuario, parámetros ni fragmentos."
        }
        return trimmed
    }

    private fun getKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }
}

internal data class CasaBridgeDevice(
    val ip: String,
    val type: String,
    val server: String
) {
    fun displayLine(): String = "Windows NEXA CASA · $type · $ip" +
        server.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
}

internal object CasaBridgeClient {
    suspend fun testConnection(context: Context): String = withContext(Dispatchers.IO) {
        val config = CasaBridgeSettings.load(context)
            ?: return@withContext "Configura primero la dirección y el token del puente Windows."
        val (code, body) = request(config, "/health", "GET")
        if (code in 200..299 && runCatching { JSONObject(body).optBoolean("ok") }.getOrDefault(false))
            "Puente NEXA CASA de Windows conectado correctamente."
        else "La laptop respondió HTTP $code. Revisa que el servicio NEXA CASA esté iniciado y que el token coincida."
    }

    suspend fun listDevices(context: Context): List<CasaBridgeDevice> = withContext(Dispatchers.IO) {
        val config = CasaBridgeSettings.load(context) ?: return@withContext emptyList()
        val (code, body) = request(config, "/devices", "GET")
        if (code !in 200..299) return@withContext emptyList()
        runCatching {
            val array = JSONArray(body)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val ip = item.optString("ip")
                    if (ip.isBlank()) continue
                    add(CasaBridgeDevice(ip, item.optString("type", "upnp"), item.optString("server")))
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun rokuKeypress(context: Context, ip: String, key: String): String =
        rokuAction(context, ip, "keypress", key, "Envié la orden al televisor Roku.")
    suspend fun rokuLaunch(context: Context, ip: String, app: String): String =
        rokuAction(context, ip, "launch", app, "Solicité abrir $app en el televisor Roku.")

    private suspend fun rokuAction(
        context: Context, ip: String, action: String, value: String, success: String
    ): String = withContext(Dispatchers.IO) {
        val config = CasaBridgeSettings.load(context)
            ?: return@withContext "Primero conecta el puente NEXA CASA de Windows."
        if (!ip.matches(Regex("""(?:\\d{1,3}\\.){3}\\d{1,3}""")))
            return@withContext "La dirección IP del televisor no es válida."
        if (value.any { !it.isLetterOrDigit() })
            return@withContext "La orden contiene caracteres no permitidos."
        val (code, _) = request(config, "/roku/$ip/$action/$value", "POST")
        if (code in 200..299) success
        else "El puente Windows respondió HTTP $code; no pude confirmar la orden."
    }

    private fun request(config: CasaBridgeConfig, path: String, method: String): Pair<Int, String> {
        val connection = (URL(config.baseUrl + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 3500
            readTimeout = 3500
            setRequestProperty("X-NEXA-TOKEN", config.token)
            setRequestProperty("Accept", "application/json")
            if (method == "POST") doOutput = true
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            code to body
        } finally {
            connection.disconnect()
        }
    }
}
