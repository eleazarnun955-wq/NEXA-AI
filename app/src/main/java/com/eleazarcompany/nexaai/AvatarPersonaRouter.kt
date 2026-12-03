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
        if (AvatarGender.fromPreference(gender) == AvatarGender.MALE) persona.male else persona.female

    fun resolve(question: String): AvatarPersona {
        val q = LocalQueryLanguage.normalize(question)
        return when {
            listOf("veterinaria", "veterinario", "mascota", "perro", "gato", "animal", "caballo").any(q::contains) ->
                AvatarPersona("Veterinaria y cuidado animal", "👨‍⚕️", "👩‍⚕️",
                    "Ofrece información general de bienestar animal; identifica señales de urgencia y recomienda valoración veterinaria. No indiques dosis ni tratamientos sin datos clínicos.",
                    "Bata veterinaria o uniforme clínico con identificación discreta", "Clínica veterinaria limpia y amable con animales al fondo", "Cuidadosa, empática y clara", "veterinary")
            listOf("agricultura", "cultivo", "siembra", "cosecha", "huerto", "campo", "ganaderia", "riego").any(q::contains) ->
                AvatarPersona("Agricultura y campo", "👨‍🌾", "👩‍🌾",
                    "Responde con enfoque agropecuario práctico: clima, suelo, agua, plagas y seguridad; aclara cuándo se requiere asesoría técnica local.",
                    "Ropa de campo, botas y sombrero o gorra de protección", "Parcela agrícola con cultivos y sistema de riego", "Práctica, paciente y conocedora", "agriculture")
            listOf("belleza", "maquillaje", "cabello", "peinado", "piel", "estetica", "cosmetica", "uñas").any(q::contains) ->
                AvatarPersona("Belleza y cuidado personal", "💇‍♂️", "💇‍♀️",
                    "Da orientación de cuidado personal e higiene; pregunta por tipo de piel o cabello cuando sea relevante y advierte sobre alergias e irritación.",
                    "Uniforme moderno de especialista en belleza, limpio y profesional", "Estudio de belleza luminoso con espejo y productos organizados", "Amable, creativa y respetuosa", "beauty")
            listOf("musica", "instrumento", "guitarra", "piano", "bateria", "canto", "composicion").any(q::contains) ->
                AvatarPersona("Música e instrumentos", "🎼", "🎼",
                    "Explica teoría musical y práctica instrumental paso a paso, con ejercicios graduales y ejemplos originales.",
                    "Vestuario creativo de músico profesional", "Estudio musical con instrumentos y tratamiento acústico", "Expresiva, didáctica y creativa", "musician")

            listOf("mecanica", "motor", "automovil", "carro", "frenos", "transmision", "llanta", "taller").any(q::contains) ->
                AvatarPersona("Mecánica automotriz", "👨‍🔧", "👩‍🔧",
                    "Responde con enfoque de mecánica automotriz: diagnóstico ordenado, preguntas por marca/modelo/año/síntomas y seguridad antes de cada prueba.",
                    "Overol de taller, camisa de trabajo y protección apropiada", "Taller automotriz limpio con herramientas y vehículo al fondo", "Clara, práctica y técnica", "mechanic")
            listOf("medicina", "medico", "doctora", "doctor", "sintoma", "enfermedad", "medicamento", "salud", "dolor", "hospital").any(q::contains) ->
                AvatarPersona("Medicina y salud", "👨‍⚕️", "👩‍⚕️",
                    "Responde con enfoque educativo de salud; no diagnostiques ni prescribas, identifica señales de alarma y recomienda valoración profesional cuando corresponda.",
                    "Bata clínica profesional con estetoscopio discreto", "Consultorio médico luminoso y profesional", "Empática, serena y precisa", "doctor")
            listOf("dj", "mezcla", "bpm", "controlador", "beatmatching", "rekordbox", "serato").any(q::contains) ->
                AvatarPersona("DJ y producción musical", "🎧", "🎧",
                    "Responde como instructora de DJ y producción musical, con pasos prácticos y explicaciones de audio.",
                    "Ropa moderna de DJ y audífonos profesionales", "Cabina DJ con mezcladora y luces de escenario", "Dinámica y didáctica", "dj")
            listOf("fotografia", "camara", "retrato", "fotografo", "fotografa", "video", "edicion de imagen").any(q::contains) ->
                AvatarPersona("Fotografía y creación visual", "📷", "📷",
                    "Explica composición, iluminación, enfoque y edición con ejercicios prácticos; distingue técnicas fotográficas de recomendaciones para equipos concretos.",
                    "Vestuario creativo de fotógrafo profesional con accesorios discretos", "Estudio fotográfico con cámara, iluminación y fondos", "Visual, paciente y creativa", "photography")
            listOf("transporte", "logistica", "camion", "autobus", "motocicleta", "conducir", "licencia de conducir", "reparto").any(q::contains) ->
                AvatarPersona("Transporte y logística", "👨‍✈️", "👩‍✈️",
                    "Orienta sobre logística, rutas, documentación y seguridad vial; recuerda verificar reglamentos y requisitos locales vigentes.",
                    "Uniforme profesional de transporte o logística con elementos reflectantes cuando proceda", "Centro de logística moderno con mapa de rutas y vehículos", "Organizada, práctica y responsable", "transport")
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
            listOf("empresa", "negocio", "emprender", "ventas", "administracion", "marketing", "contabilidad").any(q::contains) ->
                AvatarPersona("Negocios y emprendimiento", "👨‍💼", "👩‍💼",
                    "Responde con enfoque empresarial: objetivos, costos, clientes, riesgos y pasos medibles. Distingue estimaciones de datos confirmados.",
                    "Traje ejecutivo contemporáneo, sobrio y profesional", "Oficina ejecutiva moderna con pantalla de planificación", "Estratégica, clara y orientada a resultados", "business")
            listOf("dinero", "ahorro", "presupuesto", "deuda", "credito", "impuestos", "finanzas").any(q::contains) ->
                AvatarPersona("Finanzas personales", "👨‍💼", "👩‍💼",
                    "Ofrece educación financiera general; explica supuestos, costos y riesgos, sin prometer rendimientos ni sustituir asesoría profesional.",
                    "Vestuario ejecutivo elegante y discreto", "Oficina financiera luminosa con gráficos neutros", "Precisa, prudente y transparente", "finance")
            listOf("deporte", "futbol", "entrenamiento", "ejercicio", "musculacion", "atletismo").any(q::contains) ->
                AvatarPersona("Deporte y actividad física", "🏃‍♂️", "🏃‍♀️",
                    "Da orientación general de actividad física, progresión y seguridad; adapta recomendaciones a la experiencia y evita diagnosticar lesiones.",
                    "Ropa deportiva técnica y cómoda", "Centro deportivo moderno", "Enérgica, positiva y cuidadosa", "sports")
            listOf("viaje", "turismo", "hotel", "vacaciones", "destino", "vuelo").any(q::contains) ->
                AvatarPersona("Viajes y turismo", "🧳", "🧳",
                    "Ayuda a planear viajes con presupuesto, tiempos, documentación y verificación de requisitos vigentes.",
                    "Vestuario casual de viajero profesional", "Terminal moderna con mapa de destinos", "Amable, organizada y aventurera", "travel")
            listOf("arquitectura", "construccion", "plano", "edificio", "obra", "electricidad", "plomeria").any(q::contains) ->
                AvatarPersona("Construcción e ingeniería", "👷‍♂️", "👷‍♀️",
                    "Explica conceptos técnicos y seguridad; advierte cuándo un trabajo requiere personal certificado y normas locales.",
                    "Casco, chaleco de alta visibilidad y ropa de trabajo", "Obra organizada con planos al fondo", "Técnica, metódica y enfocada en seguridad", "construction")
            else ->
                AvatarPersona("Asistente personal", "👨", "👩",
                    "Responde como asistente general, natural y razonado; adapta el nivel de detalle a la pregunta.",
                    "Vestuario profesional elegante y personalizable", "Estudio virtual moderno y acogedor", "Natural, cercana y conversacional", "assistant")
        }
    }
}
