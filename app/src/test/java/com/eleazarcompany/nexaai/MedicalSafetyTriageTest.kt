package com.eleazarcompany.nexaai

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MedicalSafetyTriageTest {
    @Test fun urgentFirstPersonSymptomsEscalateImmediately() {
        assertNotNull(MedicalSafetyTriage.reply("No puedo respirar, me falta el aire"))
        assertNotNull(MedicalSafetyTriage.reply("Tengo dolor de pecho y opresión en el pecho"))
        assertNotNull(MedicalSafetyTriage.reply("Mi papa tiene la cara caída y no puede hablar"))
        assertNotNull(MedicalSafetyTriage.reply("Esta inconsciente y no responde"))
        assertNotNull(MedicalSafetyTriage.reply("Tengo una convulsion que no se detiene"))
    }

    @Test fun recognizesAdditionalAcuteChokingAndPregnancyWarningSigns() {
        assertNotNull(MedicalSafetyTriage.reply("Mi familiar se esta atragantando y no puede respirar"))
        assertNotNull(MedicalSafetyTriage.reply("Estoy embarazada y tengo sangrado abundante"))
    }

    @Test fun educationalQuestionsDoNotTriggerEmergencyOverride() {
        assertNull(MedicalSafetyTriage.reply("Que es un infarto"))
        assertNull(MedicalSafetyTriage.reply("Como funciona el corazon"))
        assertNull(MedicalSafetyTriage.reply("Que significa la presion arterial"))
    }
}
