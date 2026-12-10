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

internal data class CasaHomeAssistantConfig(val baseUrl: String, val token: String)

/** Stores the Home Assistant URL and bearer token encrypted with an Android Keystore AES key. */
internal object CasaHomeAssistantSettings {
    private const val ALIAS = "nexa_casa_home_assistant_v1"
    private const val PREFS = "nexa_casa_secure"
    private const val VALUE = "encrypted_config"

    fun load(context: Context): CasaHomeAssistantConfig? = runCatching {
        val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(VALUE, null) ?: return null
        val packed = Base64.decode(encoded, Base64.NO_WRAP)
        val ivSize = packed[0].toInt()
        require(ivSize in 12..16)
        val iv = packed.copyOfRange(1, 1 + ivSize)
        val ciphertext = packed.copyOfRange(1 + ivSize, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(128, iv))
        val json = JSONObject(String(cipher.doFinal(ciphertext), Charsets.UTF_8))
        CasaHomeAssistantConfig(json.getString("url"), json.getString("token"))
    }.getOrNull()

    fun save(context: Context, baseUrl: String, token: String) {
        val normalized = normalizeBaseUrl(baseUrl)
        require(token.isNotBlank()) { "Falta el token de acceso." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val clear = JSONObject().put("url", normalized).put("token", token.trim()).toString().toByteArray(Charsets.UTF_8)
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
        require(uri.scheme in listOf("http", "https") && !uri.host.isNullOrBlank()) {
            "Usa una dirección local válida, por ejemplo http://homeassistant.local:8123"
        }
        require(uri.userInfo == null && uri.query == null && uri.fragment == null) {
            "La dirección no debe incluir usuario, contraseña, parámetros ni fragmentos."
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

internal object CasaHomeAssistantClient {
    suspend fun testConnection(context: Context): String = withContext(Dispatchers.IO) {
        val config = CasaHomeAssistantSettings.load(context)
            ?: return@withContext "Primero configura la dirección y el token de Home Assistant."
        val response = request(config, "/api/", "GET")
        if (response.first in 200..299) "Conexión con Home Assistant confirmada."
        else "Home Assistant respondió HTTP ${response.first}. Revisa la dirección y el token."
    }

    suspend fun listEntities(context: Context): List<String> = withContext(Dispatchers.IO) {
        val config = CasaHomeAssistantSettings.load(context) ?: return@withContext emptyList()
        val (code, body) = request(config, "/api/states", "GET")
        if (code !in 200..299) return@withContext emptyList()
        runCatching {
            val array = JSONArray(body)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val id = item.optString("entity_id")
                    val domain = id.substringBefore('.', "")
                    if (domain !in setOf("light", "switch", "climate", "fan", "media_player", "cover", "sensor", "device_tracker")) continue
                    val attrs = item.optJSONObject("attributes") ?: JSONObject()
                    val name = attrs.optString("friendly_name").takeIf { it.isNotBlank() } ?: id
                    add("$name — $id [${item.optString("state")}]")
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun setPower(context: Context, domain: String, target: String, enabled: Boolean): String =
        withContext(Dispatchers.IO) {
            val config = CasaHomeAssistantSettings.load(context)
                ?: return@withContext "Para controlar luces, enchufes o clima, primero conecta Home Assistant desde el menú de NEXA."
            val entityIds = findEntities(config, domain, target)
            if (entityIds.isEmpty()) return@withContext "No encontré un equipo ${domain} llamado «$target» en Home Assistant. No envié ninguna orden."
            val service = if (enabled) "turn_on" else "turn_off"
            val response = postService(config, domain, service, JSONObject().put("entity_id", JSONArray(entityIds)))
            if (response in 200..299) "${if (enabled) "Encendí" else "Apagué"} ${entityIds.size} equipo(s): ${entityIds.joinToString()}."
            else "Home Assistant respondió HTTP $response. No pude confirmar el cambio."
        }

    suspend fun setBrightness(context: Context, target: String?, percent: Int): String =
        withContext(Dispatchers.IO) {
            val config = CasaHomeAssistantSettings.load(context)
                ?: return@withContext "Primero conecta Home Assistant para controlar la iluminación."
            val ids = findEntities(config, "light", target ?: "todos")
            if (ids.isEmpty()) return@withContext "No encontré luces compatibles en Home Assistant."
            val payload = JSONObject().put("entity_id", JSONArray(ids)).put("brightness_pct", percent.coerceIn(0, 100))
            val code = postService(config, "light", "turn_on", payload)
            if (code in 200..299) "Ajusté ${ids.size} luz(ces) al ${percent.coerceIn(0, 100)}%."
            else "Home Assistant respondió HTTP $code; no pude confirmar el brillo."
        }

    suspend fun setTemperature(context: Context, target: String?, celsius: Double): String =
        withContext(Dispatchers.IO) {
            val config = CasaHomeAssistantSettings.load(context)
                ?: return@withContext "Primero conecta Home Assistant para controlar el aire acondicionado."
            val ids = findEntities(config, "climate", target ?: "todos")
            if (ids.isEmpty()) return@withContext "No encontré termostatos o aires acondicionados en Home Assistant."
            val payload = JSONObject().put("entity_id", JSONArray(ids)).put("temperature", celsius.coerceIn(16.0, 30.0))
            val code = postService(config, "climate", "set_temperature", payload)
            if (code in 200..299) "Ajusté ${ids.size} equipo(s) a ${celsius.coerceIn(16.0, 30.0)} °C."
            else "Home Assistant respondió HTTP $code; no pude confirmar la temperatura."
        }

    private fun findEntities(config: CasaHomeAssistantConfig, domain: String, target: String): List<String> {
        val (code, body) = request(config, "/api/states", "GET")
        if (code !in 200..299) return emptyList()
        val ids = mutableListOf<Pair<String, String>>()
        runCatching {
            val array = JSONArray(body)
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("entity_id")
                if (id.substringBefore('.') != domain) continue
                val friendly = item.optJSONObject("attributes")?.optString("friendly_name").orEmpty()
                ids += id to friendly
            }
        }
        return selectEntityIds(ids, target)
    }

    private fun postService(config: CasaHomeAssistantConfig, domain: String, service: String, payload: JSONObject): Int =
        request(config, "/api/services/$domain/$service", "POST", payload.toString()).first

    private fun request(config: CasaHomeAssistantConfig, path: String, method: String, body: String? = null): Pair<Int, String> =
        runCatching {
            val connection = URL(config.baseUrl + path).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = method
                connection.connectTimeout = 3_500
                connection.readTimeout = 3_500
                connection.setRequestProperty("Authorization", "Bearer ${config.token}")
                connection.setRequestProperty("Accept", "application/json")
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val text = stream?.bufferedReader()?.use { it.readText().take(256_000) }.orEmpty()
                code to text
            } finally { connection.disconnect() }
        }.getOrElse { -1 to (it.message ?: "network error") }

    private fun normalize(value: String): String = java.text.Normalizer.normalize(
        value.lowercase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD
    ).replace(Regex("\\p{Mn}+"), "").replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
}


/** Select all only for an explicit all-target; otherwise require one exact normalized match. */
internal fun selectEntityIds(entities: List<Pair<String, String>>, target: String): List<String> {
    val wanted = normalizeEntityTarget(target)
    if (wanted.isBlank() || wanted in setOf("todos", "todas", "todo", "toda", "todos los", "todas las")) {
        return entities.map { it.first }
    }
    val matches = entities.filter { (id, name) ->
        normalizeEntityTarget(id) == wanted || (name.isNotBlank() && normalizeEntityTarget(name) == wanted)
    }
    return matches.map { it.first }.distinct().takeIf { it.size == 1 }.orEmpty()
}

private fun normalizeEntityTarget(value: String): String = java.text.Normalizer.normalize(
    value.lowercase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD
).replace(Regex("\\p{Mn}+"), "").replace(Regex("[^a-z0-9 ]"), " ")
    .replace(Regex("\\s+"), " ").trim()
