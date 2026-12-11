package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale

/** Local deterministic parser. It creates intents only; it never performs network actions. */
internal object CasaCommandParser {
    fun parse(input: String): CasaIntent {
        val q = normalize(input)
        if (q.isBlank()) return CasaIntent.Unknown(input)
        if (listOf("abre la configuracion del modem", "abre configuracion del modem", "abre el panel del modem", "abre el modem", "entra al router", "abre el router", "configuracion del router", "panel del router", "administrar mi wifi").any(q::contains)) return CasaIntent.OpenRouterAdmin
        if (listOf("muestra los dispositivos", "muestrame los dispositivos", "que dispositivos estan conectados",
                "cuales dispositivos estan conectados", "muestra los celulares conectados", "muestra celulares conectados",
                "muestrame los celulares conectados", "lista los dispositivos conectados",
                "que aparatos estan conectados", "que esta conectado a mi wifi", "que esta conectado a mi wi fi", "que esta conectado a mi wi-fi", "que esta conectado en mi wifi", "que esta conectado en mi wi fi", "muestra que esta conectado", "muestrame que esta conectado", "muestra dispositivos wifi", "muestrame dispositivos wifi", "que equipos hay en la red", "lista equipos wifi", "escanea mi wifi", "escanea mi wi fi", "escanea mi wi-fi", "escanea la red", "busca equipos en mi red", "busca dispositivos en mi wifi").any(q::contains)
        ) return CasaIntent.ListDevices

        val temperature = Regex("(?:pon|ajusta|configura|establece)\\s+(?:el\\s+)?(?:aire|clima|temperatura)(?:\\s+de\\s+[^0-9]+)?\\s+(?:a\\s+)?(\\d{2}(?:[.,]\\d)?)\\s*(?:grados?|°?c)?").find(q)?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()
        if (temperature != null && listOf("aire", "clima", "temperatura", "ac").any(q::contains)) {
            val target = Regex("(?:de|del)\\s+(?:la\\s+)?(.+?)\\s+(?:a\\s+)?\\d").find(q)?.groupValues?.get(1)
            return CasaIntent.SetClimateTemperature(target, temperature.coerceIn(16.0, 30.0))
        }
        val powerVerb = when {
            listOf("apaga", "apagar", "desactiva", "desactivar").any { containsPhrase(q, it) } -> false
            listOf("enciende", "prende", "activa", "encender", "prender").any { containsPhrase(q, it) } -> true
            else -> null
        }
        if (powerVerb != null) {
            val domain = when {
                listOf("luz", "luces", "foco", "focos", "lampara", "lamparas").any(q::contains) -> "light"
                listOf("enchufe", "enchufes", "contacto inteligente", "contactos inteligentes").any(q::contains) -> "switch"
                listOf("aire", "aire acondicionado", "clima", "mini split", "minisplit").any(q::contains) -> "climate"
                else -> null
            }
            if (domain != null) {
                val target = extractSmartTarget(q, domain)
                return CasaIntent.SetSmartHomePower(target, domain, powerVerb)
            }
        }
        val temperatureOnly = Regex("(?:temperatura|aire|clima).{0,20}?(\\d{2}(?:[.,]\\d)?)\\s*(?:grados?|°?c)").find(q)?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()
        if (temperatureOnly != null) {
            return CasaIntent.SetClimateTemperature(null, temperatureOnly.coerceIn(16.0, 30.0))
        }

        val app = when {
            "netflix" in q -> "Netflix"
            "youtube" in q -> "YouTube"
            "prime video" in q -> "Prime Video"
            "disney plus" in q || "disney+" in q -> "Disney+"
            containsPhrase(q, "max") -> "Max"
            else -> null
        }
        val target = extractTarget(q, listOf(" en la tv", " en la television", " en el televisor", " en roku"))
        if (app != null && listOf("abre", "abri", "pon", "inicia", "reproduce").any { containsPhrase(q, it) }) {
            val title = extractTitle(q, app)
            return if (title != null) CasaIntent.SearchAndPlay(title, app, target ?: "television")
            else CasaIntent.OpenStreamingApp(app, target ?: "television")
        }

        if (listOf("desconecta", "bloquea", "corta internet", "quita internet", "desactiva wifi", "quita wifi").any { containsPhrase(q, it) }) {
            val name = extractNamedDevice(q, listOf("desconecta", "bloquea", "corta internet", "quita internet", "desactiva wifi", "quita wifi"))
                ?: return CasaIntent.Unknown(input)
            return CasaIntent.BlockInternet(name, parseDurationMillis(q))
        }
        if (listOf("conecta", "reconecta", "desbloquea", "restaura internet").any { containsPhrase(q, it) } && !containsPhrase(q, "desconecta")) {
            val name = extractNamedDevice(q, listOf("conecta", "reconecta", "desbloquea", "restaura internet"))
                ?: return CasaIntent.Unknown(input)
            return CasaIntent.RestoreInternet(name)
        }

        val tvTarget = listOf(" tv", "tv ", "television", "televisor", "roku", "hisense").any { q.contains(it) }
        if (tvTarget) {
            val tvAction = when {
                listOf("sube volumen", "sube el volumen", "aumenta volumen", "aumenta el volumen").any(q::contains) -> CasaTvAction.VOLUME_UP
                listOf("baja volumen", "baja el volumen", "disminuye volumen", "disminuye el volumen").any(q::contains) -> CasaTvAction.VOLUME_DOWN
                listOf("silencia", "quita el sonido", "mutea").any(q::contains) -> CasaTvAction.MUTE
                listOf("quita silencio", "activa el sonido", "desilencia").any(q::contains) -> CasaTvAction.UNMUTE
                listOf("continua viendo", "continua la reproduccion", "reanuda la reproduccion").any(q::contains) -> CasaTvAction.PLAY
                listOf("pausa la reproduccion", "pausa el video").any(q::contains) -> CasaTvAction.PAUSE
                else -> null
            }
            if (tvAction != null) return CasaIntent.ControlTv("television", tvAction)
        }

        if (listOf("apaga", "enciende", "prende").any(q::contains) &&
            listOf("luz", "luces", "foco", "focos", "lampara", "lamparas", "television", "televisor", "tv").any(q::contains)
        ) {
            val enabled = !listOf("apaga", "apagar").any(q::contains)
            val name = extractTarget(q, listOf(" de la sala", " del cuarto", " de la cocina"))
            return CasaIntent.SetDevicePower(name ?: "todos", enabled)
        }

        val brightness = Regex("(\\d{1,3})\\s*(?:por ciento|%)").find(q)?.groupValues?.get(1)?.toIntOrNull()
        if (brightness != null && listOf("luz", "luces", "foco", "focos", "intensidad").any(q::contains)) {
            val target = extractSmartTarget(q, "light").takeUnless { it in setOf("todos", "todas") }
            return CasaIntent.SetLightBrightness(target, brightness.coerceIn(0, 100))
        }
        return CasaIntent.Unknown(input)
    }

    private fun extractSmartTarget(q: String, domain: String): String {
        var value = q
        listOf("enciende", "prende", "activa", "encender", "prender", "apaga", "apagar", "desactiva", "desactivar",
            "baja", "sube", "ajusta", "ajustar", "pon", "ponme", "las", "los", "la", "el", "luz", "luces",
            "foco", "focos", "lampara", "lamparas", "enchufe", "enchufes", "contacto", "contactos",
            "inteligente", "inteligentes", "todas", "aire", "acondicionado", "clima", "mini", "split",
            "intensidad", "brillo", "porcentaje", "por", "ciento", "al", "de", "del", "nexa", "hey", "yiya", "favor"
        ).forEach { word -> value = value.replace(Regex("\\b" + Regex.escape(word) + "\\b"), " ") }
        value = value.replace(Regex("\\b\\d+(?:[.,]\\d+)?\\b"), " ")
            .replace(Regex("\\s+"), " ").trim()
        return value.ifBlank { "todos" }
    }
    private fun parseDurationMillis(q: String): Long? {
        val match = Regex("(\\d+)\\s*(segundos?|minutos?|horas?|dias?)").find(q) ?: return null
        val amount = match.groupValues[1].toLongOrNull() ?: return null
        val unit = match.groupValues[2]
        val multiplier = when {
            unit.startsWith("segundo") -> 1_000L
            unit.startsWith("minuto") -> 60_000L
            unit.startsWith("hora") -> 3_600_000L
            else -> 86_400_000L
        }
        return runCatching { Math.multiplyExact(amount, multiplier) }.getOrNull()
    }

    private fun extractNamedDevice(q: String, verbs: List<String>): String? {
        var result = q
        verbs.forEach { result = result.replace(Regex("\\b" + Regex.escape(it) + "\\b"), " ") }
        result = result.replace(Regex("(durante|por)\\s+\\d+\\s*(segundos?|minutos?|horas?|dias?)"), " ")
            .replace(Regex("\\b(el|la|los|las|del|de|celular|telefono|movil|dispositivo|equipo|wifi|wi fi|internet|durante|por|favor|nexa|hey|yiya)\\b"), " ")
            .trim()
        return result.takeIf { it.isNotBlank() }
    }

    private fun extractTarget(q: String, suffixes: List<String>): String? {
        var value = q
        suffixes.forEach { value = value.replace(it, " ") }
        return when {
            "roku" in value -> "Roku"
            "hisense" in value -> "Hisense"
            Regex("\\b(tv|television|televisor)\\b").containsMatchIn(value) -> "television"
            else -> null
        }
    }

    private fun extractTitle(q: String, app: String): String? {
        val marker = listOf("reproduce", "pon", "busca", "buscar", "quiero ver", "ponme")
            .firstOrNull(q::contains) ?: return null
        val start = q.indexOf(marker) + marker.length
        val tail = q.substring(start).replace(app.lowercase(Locale.ROOT), "").trim()
        return tail.takeIf { it.isNotBlank() && it !in setOf("en la tv", "en television", "en el televisor") }
            ?.replace(Regex("\\s+en la tv$"), "")?.replace(Regex("\\s+en$"), "")
            ?.replaceFirstChar { it.uppercase() }
    }

    private fun containsPhrase(text: String, phrase: String): Boolean =
        Regex("\\b" + Regex.escape(phrase) + "\\b").containsMatchIn(text)

    private fun normalize(value: String): String = Normalizer.normalize(
        value.lowercase(Locale.ROOT), Normalizer.Form.NFD
    ).replace(Regex("\\p{Mn}+"), "").replace(Regex("[¿?¡!,]"), " ")
        .replace(Regex("\\s+"), " ").trim()
}
