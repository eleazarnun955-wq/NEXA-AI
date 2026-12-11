package com.eleazarcompany.nexaai

/**
 * Identifies the subject of a question before retrieval and prompt construction.
 * It is a routing hint, not a diagnosis or a substitute for evidence.
 */
internal object DomainContextRouter {
    enum class Domain(val label: String, val guidance: String) {
        AUTOMOTIVE("mecánica automotriz",
            "CONTEXTO OBLIGATORIO: la pregunta es de MECÁNICA AUTOMOTRIZ. Responde como asistente técnico automotriz, no como médico. Interpreta acelerador, pedal, cuerpo de aceleración, motor, PCM/ECU, sensores y OBD como componentes del vehículo. Usa primero el manual del Dodge Nitro cuando haya coincidencia. No introduzcas enfermedades, glucosa, tratamientos ni consejos médicos salvo que el usuario pregunte expresamente por salud."),
        MEDICAL("medicina y salud",
            "CONTEXTO OBLIGATORIO: la pregunta es de MEDICINA Y SALUD. Mantén el tema clínico, diferencia información general de diagnóstico y prioriza seguridad. No la conviertas en una consulta mecánica."),
        DJ("audio y DJ",
            "CONTEXTO OBLIGATORIO: la pregunta es de audio, música o trabajo DJ. Responde con terminología de sonido y mezcla; no cambies a medicina ni mecánica."),
        TECHNOLOGY("tecnología e informática",
            "CONTEXTO OBLIGATORIO: la pregunta es de tecnología o informática. Mantén el análisis en software, hardware, redes o electrónica según corresponda."),
        ELECTRICAL("electricidad y electrónica",
            "CONTEXTO OBLIGATORIO: la pregunta es de electricidad/electrónica. Explica voltaje, corriente y circuitos según el caso e incluye precauciones de seguridad."),
        MATH("matemáticas",
            "CONTEXTO OBLIGATORIO: la pregunta es matemática. Resuelve el cálculo solicitado, muestra el procedimiento cuando ayude y comprueba el resultado."),
        GENERAL("conocimiento general",
            "CONTEXTO: pregunta general o conversación abierta. Contesta directamente en el tema que indique el usuario. No fuerces una especialidad ni inventes datos.")
    }

    fun classify(question: String): Domain {
        val q = LocalQueryLanguage.normalize(question)
        fun has(vararg terms: String) = terms.any { q.contains(it) }

        // Explicit vehicle/model and component language takes precedence over
        // incidental health vocabulary (for example, "respuesta" or "presión").
        if (has(
            "dodge nitro", "acelerador", "acelerar", "pedal", "cuerpo de aceleracion",
            "cuerpo de mariposa", "mariposa", "pcm", "ecu", "obd", "dtc", "check engine",
            "motor", "transmision", "caja de cambios", "embrague", "clutch", "frenos",
            "balatas", "bujia", "bujias", "alternador", "radiador", "refrigerante",
            "inyector", "inyeccion", "cigueñal", "ciguenal", "arbol de levas",
            "sensor maf", "sensor map", "sensor app", "sensor tps", "revoluciones",
            "no arranca", "no enciende", "no prende", "vehiculo", "camioneta", "carro",
            "automovil", "llanta", "neumatico", "direccion hidraulica"
        )) return Domain.AUTOMOTIVE

        if (has(
            "glucosa", "diabetes", "presion arterial", "sintoma", "dolor", "fiebre",
            "medicamento", "medicina", "enfermedad", "diagnostico medico", "sangrado",
            "embarazo", "corazon", "respirar", "insulina", "doctor", "medico", "salud",
            "sexual", "sexualidad", "sexo", "anticoncepcion", "vih", "its", "respuesta sexual"
        )) return Domain.MEDICAL

        if (has(
            "dj", "bpm", "mezcla", "mezclar", "beatmatching", "ecualizador", "ecualizacion",
            "reverb", "delay", "controladora", "mezcladora", "pista musical", "audifonos",
            "altavoces", "bocinas", "audio", "sonido", "frecuencia de muestreo"
        )) return Domain.DJ

        if (has(
            "programacion", "codigo", "aplicacion", "android", "windows", "software",
            "computadora", "computador", "laptop", "celular", "telefono", "wifi",
            "internet", "router", "base de datos", "servidor", "sistema operativo",
            "inteligencia artificial", "modelo local", "apk", "red domestica"
        )) return Domain.TECHNOLOGY

        if (has(
            "electricidad", "electrico", "electrica", "voltaje", "amperaje",
            "corriente electrica", "cortocircuito", "circuito", "resistencia electrica",
            "capacitor", "diodo", "transistor", "arduino", "microcontrolador"
        )) return Domain.ELECTRICAL

        if (has(
            "cuanto es", "calcula", "calcular", "multiplica", "multiplicacion",
            "divide", "division", "suma", "resta", "porcentaje", "ecuacion",
            "raiz cuadrada", "promedio", "fraccion"
        )) return Domain.MATH

        return Domain.GENERAL
    }

    fun promptSection(question: String): String {
        val domain = classify(question)
        return "Clasificación automática del tema: ${domain.label}. ${domain.guidance} " +
            "Si la clasificación no coincide con lo que el usuario quiso decir, sigue el contenido explícito de su pregunta."
    }

    fun isCompatible(domain: Domain, area: String): Boolean {
        val a = LocalQueryLanguage.normalize(area)
        return when (domain) {
            Domain.AUTOMOTIVE -> a.contains("mecanica") || a.contains("automotriz") ||
                a.contains("vehiculo") || a.contains("dodge") || a.contains("conocimiento general")
            Domain.MEDICAL -> a.contains("medicina") || a.contains("salud") ||
                a.contains("medico") || a.contains("sexualidad")
            Domain.DJ -> a.contains("dj") || a.contains("audio") || a.contains("musica")
            Domain.TECHNOLOGY -> a.contains("tecnologia") || a.contains("informatica") ||
                a.contains("computacion") || a.contains("conocimiento general")
            Domain.ELECTRICAL -> a.contains("electric") || a.contains("electron")
            Domain.MATH -> a.contains("matemat") || a.contains("conocimiento general")
            // General questions must not retrieve medical/sexual-health cards merely because
            // a common word overlaps. Health content is available only after explicit routing.
            Domain.GENERAL -> !listOf("medicina", "salud", "sexual", "clinica", "clinico", "health")
                .any(a::contains)
        }
    }
}
