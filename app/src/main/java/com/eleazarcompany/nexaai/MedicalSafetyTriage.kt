package com.eleazarcompany.nexaai

/**
 * Conservative urgent-symptom guard. It only activates on first-person or
 * explicit acute symptom combinations; it is not a diagnostic classifier.
 */
internal object MedicalSafetyTriage {
    fun reply(question: String): String? {
        val q = LocalQueryLanguage.normalize(question)
        val firstPerson = listOf("me ", "tengo ", "estoy ", "no puedo ", "mi familiar ", "mi papa ", "mi mama ", "mi hijo ", "mi hija ").any(q::contains)
        val chest = listOf("dolor de pecho", "opresion en el pecho", "presion en el pecho", "me aprieta el pecho").any(q::contains)
        val breathing = listOf("no puedo respirar", "me falta mucho el aire", "dificultad para respirar", "me ahogo").any(q::contains)
        val stroke = listOf("cara caida", "no puedo hablar", "habla rara", "debilidad repentina", "un brazo no responde").any(q::contains)
        val consciousness = listOf("perdi el conocimiento", "esta inconsciente", "no despierta", "no responde").any(q::contains)
        val severeBleeding = listOf("sangrado abundante", "no deja de sangrar", "perdi mucha sangre").any(q::contains)
        val anaphylaxis = listOf("se me hincha la garganta", "lengua hinchada", "no puedo tragar y respirar", "reaccion alergica y no puedo respirar").any(q::contains)
        val seizure = q.contains("convulsion") && listOf("lleva", "por mas de cinco minutos", "no se detiene", "no termina", "continua").any(q::contains)
        val poisoning = listOf("tome una sobredosis", "tome demasiado medicamento", "intoxicacion y esta inconsciente", "ingirio veneno").any(q::contains)
        val choking = listOf("me estoy ahogando con comida", "se esta atragantando", "no puede sacar el objeto de la garganta", "no puede toser ni respirar").any(q::contains)
        val pregnancyEmergency = listOf("embarazada y tengo sangrado abundante", "embarazo con dolor intenso", "embarazada y convulsiones").any(q::contains)
        val acute = (chest && (breathing || firstPerson)) || breathing || stroke || consciousness ||
            severeBleeding || anaphylaxis || seizure || poisoning || choking || pregnancyEmergency
        if (!acute) return null
        return "Esto puede ser una emergencia médica. Llama ahora al servicio local de emergencias (en México, 911). No esperes una respuesta de la aplicación ni conduzcas por tu cuenta. Si puedes, pide a alguien que permanezca contigo y sigue las instrucciones del operador. No tomes medicamentos ni comida por recomendación de esta app."
    }
}
