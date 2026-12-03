package com.eleazarcompany.nexaai

/**
 * Selects a professional presentation from the user's current question.
 * This is presentation metadata, not a claim that a photorealistic 3D avatar
 * or biometric identity system is already bundled.
 */
internal data class AvatarPersona(
    val label: String,
    val male: String,
    val female: String,
    val instruction: String,
    val outfitDescription: String,
    val sceneDescription: String,
    val voiceStyle: String,
    val assetKey: String
)

internal object AvatarPersonaRouter {
    fun displayFor(persona: AvatarPersona, gender: String): String =
        if (gender.equals("Hombre", ignoreCase = true)) persona.male else persona.female

    /** Stable key for bundled portrait variants; does not imply an image asset is already installed. */
    fun assetVariantKey(persona: AvatarPersona, gender: String): String =
        "${persona.assetKey}_${if (gender.equals("Hombre", ignoreCase = true)) "male" else "female"}"

    fun resolve(question: String): AvatarPersona {
        val q = LocalQueryLanguage.normalize(question)
        return when {
            listOf("mecanica", "motor", "automovil", "carro", "frenos", "transmision", "llanta", "taller").any(q::contains) ->
                AvatarPersona("Mecánica automotriz", "👨‍🔧", "👩‍🔧",
                    "Responde con enfoque de mecánica automotriz: diagnóstico ordenado, preguntas por marca/modelo/año/síntomas y seguridad antes de cada prueba.",
                    "Overol de taller, camisa de trabajo y protección apropiada", "Taller automotriz limpio con herramientas y vehículo al fondo", "Clara, práctica y técnica", "mechanic")
            listOf("medicina", "medica", "medico", "doctora", "doctor", "sintoma", "enfermedad", "medicamento", "salud", "dolor", "hospital").any(q::contains) ->
                AvatarPersona("Medicina y salud", "👨‍⚕️", "👩‍⚕️",
                    "Responde con enfoque educativo de salud; no diagnostiques ni prescribas, identifica señales de alarma y recomienda valoración profesional cuando corresponda.",
                    "Bata clínica profesional con estetoscopio discreto", "Consultorio médico luminoso y profesional", "Empática, serena y precisa", "doctor")
            listOf("veterinaria", "veterinario", "mascota", "perro", "gato", "animal").any(q::contains) ->
                AvatarPersona("Veterinaria", "👨‍⚕️", "👩‍⚕️",
                    "Ofrece educación general sobre bienestar animal; no diagnostiques ni indiques dosis de medicamentos. Señala urgencias veterinarias y recomienda consulta profesional.",
                    "Uniforme clínico veterinario y estetoscopio", "Clínica veterinaria limpia y tranquila", "Amable, cuidadosa y clara", "veterinarian")
            listOf("nutricion", "nutricionista", "alimentacion", "dieta", "nutriologo").any(q::contains) ->
                AvatarPersona("Nutrición", "👨‍⚕️", "👩‍⚕️",
                    "Ofrece orientación educativa de alimentación equilibrada, evita dietas extremas y considera alergias, cultura y necesidades individuales.",
                    "Bata profesional y material educativo", "Consultorio de nutrición luminoso", "Cálida y motivadora", "nutritionist")
            listOf("psicologia", "psicologo", "psicologa", "ansiedad", "estres", "emociones").any(q::contains) ->
                AvatarPersona("Psicología", "👨‍⚕️", "👩‍⚕️",
                    "Responde con escucha empática y educación psicológica; no sustituyas terapia ni atención de crisis.",
                    "Vestimenta profesional cercana", "Consultorio de atención psicológica acogedor", "Serena y empática", "psychologist")
            listOf("dj", "mezcla", "bpm", "controlador", "beatmatching", "rekordbox", "serato").any(q::contains) ->
                AvatarPersona("DJ y producción musical", "🎧", "🎧",
                    "Responde como instructora de DJ y producción musical, con pasos prácticos y explicaciones de audio.",
                    "Ropa moderna de DJ y audífonos profesionales", "Cabina DJ con mezcladora y luces de escenario", "Dinámica y didáctica", "dj")
            listOf("ciencia", "fisica", "quimica", "biologia", "astronomia", "experimento").any(q::contains) ->
                AvatarPersona("Ciencia", "👨‍🔬", "👩‍🔬",
                    "Explica con método científico, evidencia, unidades y ejemplos verificables.",
                    "Bata de laboratorio y gafas de seguridad cuando proceda", "Laboratorio moderno y ordenado", "Curiosa y rigurosa", "scientist")
            listOf("programacion", "codigo", "software", "computadora", "android", "tecnologia", "inteligencia artificial").any(q::contains) ->
                AvatarPersona("Tecnología e ingeniería", "👨‍💻", "👩‍💻",
                    "Responde con enfoque de ingeniería y pasos reproducibles; distingue código probado de ejemplos.",
                    "Vestimenta tecnológica profesional y casual", "Estudio de desarrollo con pantallas y equipo informático", "Analítica y colaborativa", "engineer")
            listOf("cocina", "receta", "cocinar", "ingredientes", "hornear", "chef").any(q::contains) ->
                AvatarPersona("Cocina", "👨‍🍳", "👩‍🍳",
                    "Responde como chef: cantidades, tiempos, temperatura, sustituciones y seguridad alimentaria.",
                    "Chaqueta de chef y mandil limpio", "Cocina profesional bien iluminada", "Cálida y práctica", "chef")
            listOf("maestro", "maestra", "estudiar", "matematicas", "historia", "idioma", "aprender", "tarea", "algebra", "geometria").any(q::contains) ->
                AvatarPersona("Educación y matemáticas", "👨‍🏫", "👩‍🏫",
                    "Enseña con paciencia, define conceptos, muestra el procedimiento paso a paso y comprueba los resultados.",
                    "Ropa formal de maestra, blusa y saco profesional", "Aula moderna con pizarrón y material didáctico", "Paciente, motivadora y clara", "teacher")
            listOf("abogado", "ley", "legal", "demanda", "contrato", "derechos").any(q::contains) ->
                AvatarPersona("Orientación legal", "👨‍⚖️", "👩‍⚖️",
                    "Ofrece información legal general, aclara que depende de la jurisdicción y no finjas ser abogado.",
                    "Traje profesional sobrio", "Despacho jurídico con biblioteca", "Formal y cuidadosa", "legal")
            listOf("sexualidad", "sexo", "intimidad", "anticonceptivo", "its", "placer", "consentimiento").any(q::contains) ->
                AvatarPersona("Educación sexual", "🧑‍⚕️", "👩‍⚕️",
                    "Responde con educación sexual clara, respetuosa, clínica y basada en consentimiento y salud.",
                    "Vestimenta profesional de orientación sanitaria", "Consultorio educativo privado y acogedor", "Respetuosa y sin prejuicios", "health-educator")
            else ->
                AvatarPersona("Asistente personal", "👨", "👩",
                    "Responde como asistente general, natural y razonado; adapta el nivel de detalle a la pregunta.",
                    "Vestuario profesional elegante y personalizable", "Estudio virtual moderno y acogedor", "Natural, cercana y conversacional", "assistant")
        }
    }
}
