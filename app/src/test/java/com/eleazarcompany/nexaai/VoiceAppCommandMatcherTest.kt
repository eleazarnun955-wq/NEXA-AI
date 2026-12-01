package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceAppCommandMatcherTest {
    @Test fun recognizesNaturalSpanishAppCommands() {
        assertEquals("com.whatsapp", VoiceAppCommandMatcher.resolve("Abre la app de WhatsApp")?.packageName)
        assertEquals("com.google.android.youtube", VoiceAppCommandMatcher.resolve("Quiero abrir YouTube por favor")?.packageName)
        assertEquals("com.instagram.android", VoiceAppCommandMatcher.resolve("inicia Instagram")?.packageName)
        assertEquals("com.google.android.gm", VoiceAppCommandMatcher.resolve("abrir la aplicación Gmail")?.packageName)
        assertEquals("org.telegram.messenger", VoiceAppCommandMatcher.resolve("abre Telegram")?.packageName)
        assertEquals("com.android.vending", VoiceAppCommandMatcher.resolve("abre Play Store")?.packageName)
    }

    @Test fun recognizesSettingsAndAccents() {
        assertEquals(true, VoiceAppCommandMatcher.resolve("Abre la configuración del teléfono")?.openSettings)
        assertEquals("com.google.android.apps.maps", VoiceAppCommandMatcher.resolve("abre Google Maps")?.packageName)
    }

    @Test fun recognizesVolumeControlsWithoutConfusingOrdinaryQuestions() {
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("NEXA, sube el volumen"))
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("volumen arriba"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("baja volumen"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("volumen abajo"))
        assertEquals(VolumeAction.MUTE, VoiceAppCommandMatcher.resolveVolumeAction("silencia el teléfono"))
        assertEquals(VolumeAction.UNMUTE, VoiceAppCommandMatcher.resolveVolumeAction("quita el silencio"))
        assertNull(VoiceAppCommandMatcher.resolveVolumeAction("qué es el volumen"))
    }

    @Test fun recognizesDeviceInformationRequests() {
        assertEquals(DeviceInfoAction.BATTERY, VoiceAppCommandMatcher.resolveDeviceInfoAction("¿Cuánta batería me queda?"))
        assertEquals(DeviceInfoAction.TIME, VoiceAppCommandMatcher.resolveDeviceInfoAction("NEXA, qué hora es"))
        assertEquals(DeviceInfoAction.TIME, VoiceAppCommandMatcher.resolveDeviceInfoAction("dime qué hora es"))
        assertEquals(DeviceInfoAction.DATE, VoiceAppCommandMatcher.resolveDeviceInfoAction("dime la fecha"))
        assertNull(VoiceAppCommandMatcher.resolveDeviceInfoAction("qué es una batería"))
    }

    @Test fun recognizesDeviceSettingsShortcuts() {
        assertEquals(DeviceSettingsTarget.WIFI, VoiceAppCommandMatcher.resolveDeviceSettings("abre ajustes de Wi-Fi"))
        assertEquals(DeviceSettingsTarget.SOUND, VoiceAppCommandMatcher.resolveDeviceSettings("abre ajustes de sonido"))
        assertEquals(DeviceSettingsTarget.BATTERY, VoiceAppCommandMatcher.resolveDeviceSettings("ahorro de batería"))
        assertEquals(DeviceSettingsTarget.BLUETOOTH, VoiceAppCommandMatcher.resolveDeviceSettings("abre ajustes de Bluetooth"))
        assertEquals(DeviceSettingsTarget.LOCATION, VoiceAppCommandMatcher.resolveDeviceSettings("abre ubicación"))
        assertEquals(DeviceSettingsTarget.DISPLAY, VoiceAppCommandMatcher.resolveDeviceSettings("ajustes de pantalla"))
        assertNull(VoiceAppCommandMatcher.resolveDeviceSettings("qué es el wifi"))
    }

    @Test fun recognizesBuiltInPhoneUtilities() {
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("abre la cámara"))
        assertEquals(DeviceUtilityAction.CALCULATOR, VoiceAppCommandMatcher.resolveDeviceUtility("NEXA abre calculadora"))
        assertEquals(DeviceUtilityAction.CALENDAR, VoiceAppCommandMatcher.resolveDeviceUtility("abre el calendario"))
        assertEquals(DeviceUtilityAction.CLOCK, VoiceAppCommandMatcher.resolveDeviceUtility("abre reloj"))
        assertEquals(DeviceUtilityAction.CONTACTS, VoiceAppCommandMatcher.resolveDeviceUtility("abre los contactos"))
        assertEquals(DeviceUtilityAction.PHONE, VoiceAppCommandMatcher.resolveDeviceUtility("abre el marcador"))
        assertEquals(DeviceUtilityAction.MESSAGES, VoiceAppCommandMatcher.resolveDeviceUtility("abre mensajes"))
        assertEquals(DeviceUtilityAction.FILES, VoiceAppCommandMatcher.resolveDeviceUtility("abre mis archivos"))
        assertNull(VoiceAppCommandMatcher.resolveDeviceUtility("qué es una cámara"))
    }

    @Test fun doesNotGuessUnknownAppsOrOrdinaryQuestions() {
        assertNull(VoiceAppCommandMatcher.resolve("abre una aplicación desconocida"))
        assertNull(VoiceAppCommandMatcher.resolve("que es WhatsApp"))
        assertNull(VoiceAppCommandMatcher.resolve("pon música"))
    }
}