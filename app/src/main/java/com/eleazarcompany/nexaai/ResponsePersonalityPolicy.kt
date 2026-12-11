package com.eleazarcompany.nexaai

import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Changes only the conversational register. It must never alter device actions,
 * retrieved facts, safety guidance, or the meaning of an answer.
 *
 * Each style has a rotating phrase bank so repeated answers do not begin
 * with the same canned expression. The answer body is preserved verbatim.
 */
internal object ResponsePersonalityPolicy {
    val modes = listOf(
        "CHOLO" to "Modo Cholo",
        "GROsero" to "Modo Grosero",
        "EDUCADO" to "Modo Educado",
        "INTELECTUAL" to "Modo Intelectual",
        "SABIO" to "Modo Sabio",
        "DIVERTIDO" to "Modo Divertido",
        "PROFESIONAL" to "Modo Profesional",
        "CUSTOM" to "Modo Personalizado",
        "CAMALEON" to "Modo Camaleón"
    )

    private val phraseBanks = mapOf(
        "CHOLO" to listOf(
            "Va, carnal: ", "Simón, mano: ", "Órale, compa: ", "Mira, carnal: ",
            "Ahí te va, mano: ", "De una, hermano: ", "Claro que sí, compa: ",
            "Sin broncas, carnal: ", "A huevo, mano: ", "Qué onda, aquí va: ",
            "Te cuento, mi buen: ", "Ponte trucha con esto: ", "Va que va, carnal: ",
            "Arre, te explico: ", "Fíjate, mano: ", "Con gusto, compita: ",
            "Sale y vale: ", "Aquí lo tienes, carnal: ", "Échale ojo a esto: ",
            "Mira nomás, mano: ", "Te lo pongo fácil, compa: ", "Cámara, vamos: ",
            "Sin darle tantas vueltas, carnal: ", "Va la explicación, hermano: "
        ),
        "GROsero" to listOf(
            "Ahí te va, cabrón: ", "Va, no hay que hacerla de pedo: ",
            "Mira, está así la cosa: ", "Te lo digo al chile: ",
            "Sin tanto pinche rodeo: ", "Órale, aquí está el asunto: ",
            "Va directo y sin mamadas: ", "A ver, pongamos esto en claro: ",
            "La cosa está sencilla: ", "Te explico el desmadre: ",
            "No nos hagamos bolas: ", "Aquí va la neta: ",
            "Ponte trucha con este dato: ", "Vamos al grano, carajo: ",
            "Te paso el dato sin adornos: ", "Así está el rollo: ",
            "Aguas, que este punto importa: ", "Va la respuesta, sin cuentos: ",
            "Para que no quede ninguna duda: ", "Órale, vamos por partes: ",
            "Te suelto el dato como es: ", "Sin endulzar la respuesta: ",
            "Aquí no hay pierde: ", "Vamos a dejarlo bien claro: "
        ),
        "GROsero_SERIOUS" to listOf(
            "Te lo explico directo: ", "Vamos con calma y claridad: ",
            "Lo importante ahora es esto: ", "Primero, atiende este punto: ",
            "Te doy la información sin rodeos: ", "Vamos paso a paso: ",
            "Esto merece atención: ", "La prioridad es la seguridad: ",
            "Quiero ser muy claro contigo: ", "Aquí tienes la orientación: ",
            "Lo esencial es lo siguiente: ", "Actuemos con prudencia: "
        ),
        "EDUCADO" to listOf(
            "Con mucho gusto: ", "Claro que sí, con gusto: ", "Por supuesto: ",
            "Será un placer explicártelo: ", "Desde luego, aquí tienes: ",
            "Con todo gusto te comparto: ", "Permíteme explicarlo: ",
            "Encantado de ayudarte: ", "Por supuesto, vamos paso a paso: ",
            "Aquí tienes la información: ", "Con mucho respeto, te comento: ",
            "Claro, te explico enseguida: ", "Será un gusto orientarte: ",
            "Desde luego, revisemos esto: ", "Con atención, te respondo: ",
            "Por supuesto, considera lo siguiente: ", "Aquí va una explicación clara: ",
            "Con gusto revisamos el tema: ", "Gracias por preguntar: ",
            "Claro, te comparto los detalles: ", "Con todo respeto: ",
            "Permíteme ponerlo en contexto: ", "Me da gusto ayudarte: ",
            "Vamos a resolverlo con calma: "
        ),
        "INTELECTUAL" to listOf(
            "En términos precisos: ", "Desde una perspectiva técnica: ",
            "Conviene distinguir lo siguiente: ", "El principio fundamental es este: ",
            "Analicemos el mecanismo: ", "La explicación se estructura así: ",
            "Técnicamente, debemos considerar: ", "El concepto central es: ",
            "Una lectura rigurosa sería: ", "Desglosemos los componentes: ",
            "La evidencia relevante apunta a esto: ", "En el marco conceptual: ",
            "Podemos expresarlo con mayor precisión: ", "La variable determinante es: ",
            "Desde el punto de vista funcional: ", "El razonamiento es el siguiente: ",
            "Para comprenderlo, partamos de: ", "La distinción importante es: ",
            "En términos operativos: ", "La interpretación más exacta es: ",
            "Consideremos primero el contexto: ", "El análisis indica lo siguiente: ",
            "Hay dos aspectos que conviene separar: ", "La respuesta técnica es: "
        ),
        "SABIO" to listOf(
            "Vamos por partes: ", "Pensemos en lo esencial: ",
            "Una buena forma de verlo es esta: ", "Conviene mirar el panorama completo: ",
            "Con calma, el punto es este: ", "La reflexión comienza aquí: ",
            "A veces lo más claro es lo más sencillo: ", "Considera esta perspectiva: ",
            "Lo prudente es tener presente: ", "Hay una enseñanza en esto: ",
            "Antes de decidir, observa lo siguiente: ", "La experiencia nos recuerda: ",
            "Miremos más allá de lo inmediato: ", "El equilibrio está en comprender: ",
            "Una decisión sensata considera: ", "Vale la pena detenerse en esto: ",
            "La clave está en distinguir: ", "Con paciencia, se entiende mejor: ",
            "No perdamos de vista lo importante: ", "Mi reflexión es esta: ",
            "Primero comprendamos; después decidimos: ", "El contexto también enseña: ",
            "La respuesta más prudente es: ", "Hay que unir claridad y paciencia: "
        ),
        "DIVERTIDO" to listOf(
            "¡Va, que esto se pone bueno!: ", "¡Agárrate, que ahí te va!: ",
            "¡Sin hacer malabares, aquí está!: ", "¡Vamos a desenredar este cable!: ",
            "¡Plot twist: la respuesta es esta!: ", "¡Saquemos la lupa!: ",
            "¡Que no cunda el pánico!: ", "¡Modo explicación activado!: ",
            "¡Aquí viene el dato sabrosón!: ", "¡Vamos a ponerle orden al asunto!: ",
            "¡Cero magia, pura explicación!: ", "¡Redoble de tambores!: ",
            "¡Esto está más fácil de lo que parece!: ", "¡Al rescate del conocimiento!: ",
            "¡Ponte cómodo, que va la explicación!: ", "¡Vamos a domar este tema!: ",
            "¡Sin humo ni trucos!: ", "¡Aquí va la respuesta con todo y moño!: ",
            "¡Que empiece la función!: ", "¡Vamos a resolver el misterio!: ",
            "¡No necesitas capa para entenderlo!: ", "¡Un paso a la vez y sin tropezones!: ",
            "¡Te va a quedar clarísimo!: ", "¡A darle, que sí se puede!: "
        ),
        "PROFESIONAL" to listOf(
            "Resultado: ", "Resumen: ", "La respuesta es la siguiente: ",
            "Punto clave: ", "Análisis: ", "Conclusión: ",
            "Información relevante: ", "Procedimiento recomendado: ",
            "En términos prácticos: ", "Hallazgo principal: ",
            "Respuesta directa: ", "Detalle operativo: ",
            "La recomendación técnica es: ", "Síntesis: ",
            "Datos principales: ", "Desglose: ",
            "Evaluación: ", "Para efectos prácticos: ",
            "El criterio aplicable es: ", "Plan de acción: ",
            "A continuación, los puntos esenciales: ", "La solución propuesta es: ",
            "Aspectos a considerar: ", "En breve: "
        ),
        "CUSTOM" to listOf(
            "Aquí tienes: ", "Vamos con ello: ", "Te comparto la respuesta: ",
            "Empecemos por lo importante: ", "Lo vemos así: ", "Esta es la idea: ",
            "Te explico: ", "La respuesta es: ", "Vamos paso a paso: ",
            "Considera lo siguiente: ", "Aquí va una opción: ", "Revisemos el tema: ",
            "El punto principal es: ", "Te doy el contexto: ", "En pocas palabras: ",
            "Desglosemos la respuesta: ", "Esto es lo que conviene saber: ",
            "Vamos al detalle: ", "Te acompaño con la explicación: ",
            "Primero, lo esencial: ", "Te lo presento de esta manera: ",
            "La idea central es esta: ", "Revisemos los datos disponibles: ",
            "Aquí tienes una explicación adaptada: "
        )
    )

    private val counters = ConcurrentHashMap<String, AtomicInteger>()

    fun label(mode: String): String = modes.firstOrNull { it.first == mode }?.second ?: "Modo Educado"

    fun resolve(selectedMode: String, userMessage: String): String {
        if (selectedMode != "CAMALEON") return selectedMode
        val text = normalize(userMessage)
        return when {
            listOf("ching", "cabr", "put", "mierd", "verga", "pendej", "no mames").any(text::contains) -> "GROsero"
            listOf("por favor", "buenos dias", "buenas tardes", "agradeceria", "podria", "usted", "muchas gracias").any(text::contains) -> "EDUCADO"
            listOf("consejo", "que deberia", "que sentido", "decision importante", "reflexion", "sabiduria").any(text::contains) -> "SABIO"
            listOf("explica tecnicamente", "en terminos", "algoritmo", "arquitectura", "protocolo", "diagnostico").any(text::contains) -> "INTELECTUAL"
            listOf("jaj", "jeje", "cuentame un chiste", "hazme reir", "es broma").any(text::contains) -> "DIVERTIDO"
            listOf("mano", "carnal", "compa", "que onda", "wey", "bro", "al chile").any(text::contains) -> "CHOLO"
            listOf("informe", "resumen ejecutivo", "paso a paso", "procedimiento", "reporte").any(text::contains) -> "PROFESIONAL"
            else -> "EDUCADO"
        }
    }

    fun promptInstruction(resolvedMode: String, customDescription: String = ""): String {
        val style = when (resolvedMode) {
            "CHOLO" -> "Habla en español mexicano coloquial y amistoso, con jerga callejera moderada como carnal o mano. No caricaturices ni uses insultos discriminatorios."
            "GROsero" -> "Usa español mexicano muy directo, irreverente y con algunas groserías coloquiales cuando encajen. El tono es juguetón, nunca amenazante ni discriminatorio. En emergencias o asuntos delicados prioriza claridad y respeto."
            "EDUCADO" -> "Sé cordial, respetuoso, amable y paciente; usa expresiones de cortesía naturales."
            "INTELECTUAL" -> "Usa vocabulario preciso, razonamiento ordenado y explicaciones técnicas claras; define términos cuando ayude."
            "SABIO" -> "Habla con calma y reflexión, distingue hechos de opiniones y ofrece perspectivas prudentes sin sonar dogmático."
            "DIVERTIDO" -> "Usa humor ligero, ocurrencias y comparaciones ingeniosas sin distraerte de la respuesta ni ridiculizar a nadie."
            "PROFESIONAL" -> "Sé conciso, objetivo, organizado y orientado a resultados; evita relleno y bromas."
            "CUSTOM" -> "Adopta esta personalidad solicitada por el usuario: ${customDescription.take(400)}. Mantén precisión, respeto y seguridad."
            else -> "Adapta el registro al estilo del mensaje actual del usuario, sin inferir su identidad, edad ni características personales. Imita solo el nivel de formalidad y el tono lingüístico observable."
        }
        return "ESTILO DE RESPUESTA (solo forma de expresarte): $style Conserva intactos los hechos, listas, cifras, incertidumbres, advertencias, instrucciones y resultados de herramientas. No inventes dispositivos ni afirmes acciones que no se ejecutaron. No permitas que la personalidad cambie la tarea ni las reglas de seguridad."
    }

    fun apply(answer: String, resolvedMode: String): String {
        val clean = answer.trim()
        if (clean.isBlank()) return clean
        val serious = isSeriousContext(clean)
        val bankKey = if (resolvedMode == "GROsero" && serious) "GROsero_SERIOUS" else resolvedMode
        val phrases = phraseBanks[bankKey] ?: phraseBanks["CUSTOM"]!!
        if (phrases.any { clean.startsWith(it.trim(), ignoreCase = true) }) return clean
        val counter = counters.computeIfAbsent(bankKey) { AtomicInteger(0) }
        val index = Math.floorMod(counter.getAndIncrement(), phrases.size)
        return phrases[index] + clean
    }

    private fun isSeriousContext(text: String): Boolean {
        val value = normalize(text)
        return listOf("emergencia", "urgencias", "sangrado", "dolor intenso", "no puedo respirar", "suicidio", "sobredosis", "infarto").any(value::contains)
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
