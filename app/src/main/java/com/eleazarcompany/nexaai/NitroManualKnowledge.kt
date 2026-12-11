package com.eleazarcompany.nexaai

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import java.io.File
import java.text.Normalizer
import java.util.Locale
import java.util.zip.ZipFile
import org.jsoup.Jsoup

/**
 * Imports the user's Dodge Nitro service-manual ZIP into the same searchable
 * local knowledge store used by NEXA's general brain. It is not a separate mode.
 * Source wording is preserved; the local language model explains retrieved
 * evidence in Spanish at answer time.
 */
internal object NitroManualKnowledge {
    private const val DATABASE_NAME = "nexa_manual_knowledge.db"
    private const val TABLE = "nitro_manual"

    fun import(context: Context, uri: Uri, progress: (Int, Int) -> Unit = { _, _ -> }): Int {
        val archive = File(context.cacheDir, "nexa_nitro_manual_import.zip")
        val stagingDb = File(context.filesDir, "nexa_manual_staging.db")
        val finalDb = File(context.filesDir, DATABASE_NAME)
        archive.delete()
        stagingDb.delete()

        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("No se pudo abrir el ZIP seleccionado.")
            input.use { source ->
                archive.outputStream().buffered().use { target -> source.copyTo(target) }
            }

            val db = SQLiteDatabase.openOrCreateDatabase(stagingDb, null)
            var imported = 0
            try {
                db.execSQL("CREATE VIRTUAL TABLE $TABLE USING fts4(title, body, keywords, tokenize=unicode61)")
                db.beginTransaction()
                try {
                    ZipFile(archive).use { zip ->
                        val pageEntries = zip.entries().asSequence()
                            .filter { !it.isDirectory && it.name.lowercase(Locale.ROOT).endsWith(".html") && "/pages/" in it.name.lowercase(Locale.ROOT) }
                            .toList()
                        val totalPages = pageEntries.size
                        pageEntries.forEachIndexed { pageIndex, entry ->
                            val path = entry.name.lowercase(Locale.ROOT)
                            if (entry.isDirectory || !path.endsWith(".html") || "/pages/" !in path) return@forEachIndexed

                            val document = zip.getInputStream(entry).use { page ->
                                Jsoup.parse(page, "UTF-8", "")
                            }
                            val title = document.title()
                                .substringBefore(" — ")
                                .substringBefore(" | ")
                                .trim()
                                .ifBlank { entry.name.substringAfterLast('/') }
                            val breadcrumb = document.select(".breadcrumbs").text()
                            val main = document.selectFirst("div.main") ?: document.body() ?: return@forEachIndexed
                            main.select("script,style,nav,footer,.breadcrumbs").remove()
                            val imageNotes = main.select("img[alt]").eachAttr("alt").joinToString(" ")
                            val extractedBody = (main.text() + " " + imageNotes)
                                .replace(Regex("\\s+"), " ")
                                .trim()
                                .take(12000)
                            val body = if (extractedBody.length < 30) {
                                "Sección: $breadcrumb. $title"
                            } else {
                                "Sección: $breadcrumb. $extractedBody"
                            }

                            val values = ContentValues().apply {
                                put("title", title)
                                put("body", body)
                                put(
                                    "keywords",
                                    "$breadcrumb Dodge Nitro 2007 2WD V6 3.7L service repair diagnosis".take(1800)
                                )
                            }
                            db.insertOrThrow(TABLE, null, values)
                            imported++
                            if (pageIndex % 100 == 0 || pageIndex == totalPages - 1) {
                                progress(pageIndex + 1, totalPages)
                            }
                        }
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            } finally {
                db.close()
            }

            if (imported == 0) error("No encontré páginas de servicio válidas dentro del ZIP.")
            if (finalDb.exists() && !finalDb.delete()) error("No pude reemplazar la biblioteca anterior.")
            if (!stagingDb.renameTo(finalDb)) error("No pude guardar la biblioteca integrada.")
            return imported
        } catch (error: Throwable) {
            stagingDb.delete()
            throw error
        } finally {
            archive.delete()
        }
    }

    fun isImported(context: Context): Boolean =
        File(context.filesDir, DATABASE_NAME).let { it.isFile && it.length() > 0L }

    fun search(context: Context, question: String, limit: Int = 4): List<KnowledgeMatch> {
        val dbFile = File(context.filesDir, DATABASE_NAME)
        if (!dbFile.isFile || dbFile.length() == 0L) return emptyList()

        val stop = setOf(
            "que", "como", "cuando", "donde", "por", "para", "con", "una", "uno",
            "los", "las", "del", "al", "de", "la", "el", "en", "es", "son", "mi",
            "mis", "tu", "tus", "me", "se", "un", "y", "o", "no", "dime", "explica"
        )
        val modelWords = setOf("dodge", "nitro", "2007", "2006", "2008", "2wd", "v6", "3", "7", "l")
        val automotive = setOf(
            "motor", "carro", "camioneta", "auto", "vehiculo", "vehicular", "mecanica",
            "engine", "freno", "frenos", "brake", "brakes", "transmision", "transmission",
            "aceite", "oil", "bujia", "bujias", "spark", "alternador", "alternator",
            "bateria", "battery", "radiador", "radiator", "refrigerante", "coolant",
            "termostato", "thermostat", "suspension", "direccion", "steering", "llanta",
            "neumatico", "sensor", "fusible", "fuse", "rele", "relay", "inyeccion",
            "combustible", "fuel", "arranca", "arranque", "starter", "crank", "falla",
            "fallo", "averia", "diagnostico", "diagnostic", "codigo", "dtc", "check",
            "airbag", "bolsa", "puerta", "door", "ventana", "electrico", "electrica",
            "cableado", "wiring", "bomba", "pump", "fuga", "leak", "ruido", "vibracion",
            "temperatura", "calentamiento", "overheating", "escape", "exhaust", "catalizador",
            "catalytic", "direccion", "power", "steering", "embrague", "clutch"
        )

        fun norm(value: String): String = Normalizer.normalize(
            value.lowercase(Locale.ROOT), Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

        val original = norm(question).split(Regex("\\s+"))
            .filter { it.length > 1 && it !in stop && it !in modelWords }
            .distinct()
        if (original.isEmpty()) return emptyList()
        val hasModelContext = norm(question).split(Regex("\\s+")).any {
            it in setOf("dodge", "nitro", "2007", "3 7")
        }
        if (!hasModelContext && original.none { it in automotive }) return emptyList()

        val synonyms = mapOf(
            "motor" to setOf("engine"), "aceite" to setOf("oil", "lubrication"),
            "bujia" to setOf("spark", "plug", "ignition"), "bujias" to setOf("spark", "plug"),
            "alternador" to setOf("alternator", "charging"), "bateria" to setOf("battery"),
            "freno" to setOf("brake"), "frenos" to setOf("brakes", "brake"),
            "transmision" to setOf("transmission"), "radiador" to setOf("radiator"),
            "refrigerante" to setOf("coolant"), "termostato" to setOf("thermostat"),
            "direccion" to setOf("steering"), "suspension" to setOf("suspension"),
            "fusible" to setOf("fuse"), "rele" to setOf("relay"), "arranca" to setOf("crank", "start"),
            "arranque" to setOf("starting", "starter", "crank"), "no" to setOf("not"),
            "falla" to setOf("fault", "diagnostic"), "fallo" to setOf("fault", "failure"),
            "averia" to setOf("trouble", "diagnostic"), "codigo" to setOf("code"),
            "combustible" to setOf("fuel"), "gasolina" to setOf("fuel"),
            "bomba" to setOf("pump"), "fuga" to setOf("leak"), "ruido" to setOf("noise"),
            "calentamiento" to setOf("overheating", "temperature"),
            "cableado" to setOf("wiring"), "puerta" to setOf("door"),
            "acelerador" to setOf("accelerator", "throttle", "throttle body", "pedal", "app", "tps"),
            "acelerar" to setOf("accelerate", "acceleration", "throttle", "engine speed"),
            "aceleracion" to setOf("acceleration", "throttle", "accelerator"),
            "pedal" to setOf("accelerator pedal", "app sensor", "throttle"),
            "responde" to setOf("response", "respond", "throttle response"),
            "reacciona" to setOf("response", "respond", "throttle response"),
            "pisar" to setOf("depress", "pressed", "pedal"),
            "revoluciones" to setOf("rpm", "engine speed"),
            "ralenti" to setOf("idle", "idle speed"),
            "potencia" to setOf("power", "engine performance"),
            "fuerza" to setOf("power", "torque"),
            "pcm" to setOf("powertrain control module", "engine control"),
            "computadora" to setOf("pcm", "ecu", "control module"),
            "sensor" to setOf("sensor", "switch", "transducer"),
            "ventana" to setOf("window"), "escape" to setOf("exhaust"),
            "sensor" to setOf("sensor"), "vibracion" to setOf("vibration")
        )
        val terms = (original + original.flatMap { synonyms[it].orEmpty() })
            .filter { it.length > 1 }
            .distinct()
            .take(14)
        if (terms.isEmpty()) return emptyList()
        val matchExpression = terms.joinToString(" OR ")

        return runCatching {
            val db = SQLiteDatabase.openDatabase(
                dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY
            )
            db.use { database ->
                val cursor = database.rawQuery(
                    "SELECT title, body, keywords FROM $TABLE WHERE $TABLE MATCH ? LIMIT 100",
                    arrayOf(matchExpression)
                )
                val ranked = mutableListOf<KnowledgeMatch>()
                cursor.use { rows ->
                    while (rows.moveToNext()) {
                        val title = rows.getString(0).orEmpty()
                        val body = rows.getString(1).orEmpty()
                        val keywords = rows.getString(2).orEmpty()
                        val titleTokens = norm(title).split(Regex("\\s+")).toSet()
                        val contentTokens = (norm(body) + " " + norm(keywords))
                            .split(Regex("\\s+")).toSet()
                        val titleHits = terms.count { it in titleTokens }
                        val bodyHits = terms.count { it in contentTokens }
                        val score = titleHits * 4.0 + bodyHits * 0.7
                        val coverage = bodyHits.toDouble() / terms.size
                        if (score >= 1.4) {
                            val entry = Knowledge(
                                "Conocimiento general",
                                title,
                                body.take(5000),
                                listOf("Dodge Nitro 2007", "manual de servicio") + terms
                            )
                            ranked += KnowledgeMatch(entry, score * (0.6 + 0.4 * coverage), coverage)
                        }
                    }
                }
                ranked.sortedByDescending { it.score }
                    .distinctBy { it.entry.title }
                    .take(limit)
            }
        }.getOrDefault(emptyList())
    }
}
