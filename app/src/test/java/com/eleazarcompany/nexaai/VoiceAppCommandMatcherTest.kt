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
        assertEquals("com.whatsapp", VoiceAppCommandMatcher.resolve("abre el WhatsApp")?.packageName)
        assertEquals("com.instagram.android", VoiceAppCommandMatcher.resolve("abre mi Instagram")?.packageName)
        assertEquals("com.netflix.mediaclient", VoiceAppCommandMatcher.resolve("abre mi app de Netflix")?.packageName)
        assertEquals("com.google.android.gm", VoiceAppCommandMatcher.resolve("abre el correo")?.packageName)
        assertEquals("com.android.chrome", VoiceAppCommandMatcher.resolve("abre mi navegador")?.packageName)
    }

    @Test fun recognizesExpandedEntertainmentAndProductivityApps() {
        assertEquals("com.netflix.mediaclient", VoiceAppCommandMatcher.resolve("abre Netflix")?.packageName)
        assertEquals("com.amazon.avod.thirdpartyclient", VoiceAppCommandMatcher.resolve("abre Prime Video")?.packageName)
        assertEquals("com.disney.disneyplus", VoiceAppCommandMatcher.resolve("abre Disney Plus")?.packageName)
        assertEquals("com.hbo.hbonow", VoiceAppCommandMatcher.resolve("abre HBO Max")?.packageName)
        assertEquals("com.crunchyroll.crunchyroid", VoiceAppCommandMatcher.resolve("abre Crunchyroll")?.packageName)
        assertEquals("com.lemon.lvoverseas", VoiceAppCommandMatcher.resolve("abre CapCut")?.packageName)
        assertEquals("com.openai.chatgpt", VoiceAppCommandMatcher.resolve("abre ChatGPT")?.packageName)
        assertEquals("com.google.android.apps.docs", VoiceAppCommandMatcher.resolve("abre Google Drive")?.packageName)
        assertEquals("us.zoom.videomeetings", VoiceAppCommandMatcher.resolve("abre Zoom")?.packageName)
    }

    @Test fun acceptsWakeNameBeforeAppAndDeviceCommands() {
        assertEquals("com.whatsapp", VoiceAppCommandMatcher.resolve("NEXA, abre WhatsApp")?.packageName)
        assertEquals("com.google.android.apps.photos", VoiceAppCommandMatcher.resolve("Nexa abre la galería")?.packageName)
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("NEXA, sube el volumen"))
        assertEquals(DeviceInfoAction.BATTERY, VoiceAppCommandMatcher.resolveDeviceInfoAction("NEXA, cuánta batería tengo"))
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("NEXA, abre la cámara"))
    }

    @Test fun acceptsCourtesyPhrasesAroundAppCommands() {
        assertEquals("com.google.android.youtube", VoiceAppCommandMatcher.resolve("por favor, abre YouTube")?.packageName)
        assertEquals("com.android.chrome", VoiceAppCommandMatcher.resolve("abre el navegador por favor")?.packageName)
    }

    @Test fun acceptsCourtesyWordsAroundWakeNameForDeviceControls() {
        assertEquals(DeviceSettingsTarget.WIFI, VoiceAppCommandMatcher.resolveDeviceSettings("Por favor, NEXA, abre ajustes de Wi-Fi"))
        assertEquals(DeviceSettingsTarget.BLUETOOTH, VoiceAppCommandMatcher.resolveDeviceSettings("NEXA, por favor abre Bluetooth"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("Por favor, NEXA, baja el volumen"))
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("NEXA, por favor abre la cámara"))
    }

    @Test fun recognizesMoreNaturalDeviceUtilityPhrases() {
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("NEXA, toma una foto"))
        assertEquals(DeviceUtilityAction.CALCULATOR, VoiceAppCommandMatcher.resolveDeviceUtility("saca la calculadora"))
        assertEquals(DeviceUtilityAction.CALENDAR, VoiceAppCommandMatcher.resolveDeviceUtility("que tengo en mi calendario"))
        assertEquals(DeviceUtilityAction.CONTACTS, VoiceAppCommandMatcher.resolveDeviceUtility("busca un contacto"))
        assertEquals(DeviceUtilityAction.FILES, VoiceAppCommandMatcher.resolveDeviceUtility("abre descargas"))
    }

    @Test fun recognizesVideoCameraCommandsWithoutConfusingPhotoCamera() {
        assertEquals(DeviceUtilityAction.CAMERA_VIDEO, VoiceAppCommandMatcher.resolveDeviceUtility("NEXA, graba un video"))
        assertEquals(DeviceUtilityAction.CAMERA_VIDEO, VoiceAppCommandMatcher.resolveDeviceUtility("abre la cámara de video"))
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("toma una foto"))
    }

    @Test fun recognizesSettingsAndAccents() {
        assertEquals(true, VoiceAppCommandMatcher.resolve("Abre la configuración del teléfono")?.openSettings)
        assertEquals("com.google.android.apps.maps", VoiceAppCommandMatcher.resolve("abre Google Maps")?.packageName)
    }

    @Test fun recognizesVolumeControlsWithoutConfusingOrdinaryQuestions() {
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("NEXA, sube el volumen"))
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("volumen arriba"))
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("sube el audio"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("baja volumen"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("volumen abajo"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("baja el audio"))
        assertEquals(VolumeAction.MUTE, VoiceAppCommandMatcher.resolveVolumeAction("silencia el teléfono"))
        assertEquals(VolumeAction.UNMUTE, VoiceAppCommandMatcher.resolveVolumeAction("quita el silencio"))
        assertNull(VoiceAppCommandMatcher.resolveVolumeAction("qué es el volumen"))
    }

    @Test fun recognizesDeviceInformationRequests() {
        assertEquals(DeviceInfoAction.BATTERY, VoiceAppCommandMatcher.resolveDeviceInfoAction("¿Cuánta batería me queda?"))
        assertEquals(DeviceInfoAction.TIME, VoiceAppCommandMatcher.resolveDeviceInfoAction("NEXA, qué hora es"))
        assertEquals(DeviceInfoAction.TIME, VoiceAppCommandMatcher.resolveDeviceInfoAction("dime qué hora es"))
        assertEquals(DeviceInfoAction.DATE, VoiceAppCommandMatcher.resolveDeviceInfoAction("dime la fecha"))
        assertEquals(DeviceInfoAction.DATE, VoiceAppCommandMatcher.resolveDeviceInfoAction("en qué fecha estamos"))
        assertNull(VoiceAppCommandMatcher.resolveDeviceInfoAction("qué es una batería"))
    }

    @Test fun recognizesDeviceSettingsShortcuts() {
        assertEquals(DeviceSettingsTarget.WIFI, VoiceAppCommandMatcher.resolveDeviceSettings("abre ajustes de Wi-Fi"))
        assertEquals(DeviceSettingsTarget.SOUND, VoiceAppCommandMatcher.resolveDeviceSettings("abre ajustes de sonido"))
        assertEquals(DeviceSettingsTarget.BATTERY, VoiceAppCommandMatcher.resolveDeviceSettings("ahorro de batería"))
        assertEquals(DeviceSettingsTarget.BLUETOOTH, VoiceAppCommandMatcher.resolveDeviceSettings("abre ajustes de Bluetooth"))
        assertEquals(DeviceSettingsTarget.LOCATION, VoiceAppCommandMatcher.resolveDeviceSettings("abre ubicación"))
        assertEquals(DeviceSettingsTarget.DISPLAY, VoiceAppCommandMatcher.resolveDeviceSettings("ajustes de pantalla"))
        assertEquals(DeviceSettingsTarget.APPLICATIONS, VoiceAppCommandMatcher.resolveDeviceSettings("abre aplicaciones"))
        assertEquals(DeviceSettingsTarget.NOTIFICATIONS, VoiceAppCommandMatcher.resolveDeviceSettings("ajustes de notificaciones"))
        assertEquals(DeviceSettingsTarget.ACCESSIBILITY, VoiceAppCommandMatcher.resolveDeviceSettings("abre accesibilidad"))
        assertEquals(DeviceSettingsTarget.SECURITY, VoiceAppCommandMatcher.resolveDeviceSettings("configuración de seguridad"))
        assertNull(VoiceAppCommandMatcher.resolveDeviceSettings("qué es el wifi"))
    }

    @Test fun recognizesBuiltInPhoneUtilities() {
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("abre la cámara"))
        assertEquals(DeviceUtilityAction.CAMERA, VoiceAppCommandMatcher.resolveDeviceUtility("quiero tomar una foto"))
        assertEquals(DeviceUtilityAction.CALCULATOR, VoiceAppCommandMatcher.resolveDeviceUtility("NEXA abre calculadora"))
        assertEquals(DeviceUtilityAction.CALCULATOR, VoiceAppCommandMatcher.resolveDeviceUtility("haz una cuenta"))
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

    @Test fun recognizesMultimediaVolumeAliases() {
        assertEquals(VolumeAction.UP, VoiceAppCommandMatcher.resolveVolumeAction("sube el volumen multimedia"))
        assertEquals(VolumeAction.DOWN, VoiceAppCommandMatcher.resolveVolumeAction("baja el volumen multimedia"))
    }

    @Test fun resolvesVoiceRecorderAliases() {
        for (phrase in listOf("abre grabadora", "abre la grabadora", "graba una nota de voz", "quiero grabar audio", "inicia grabadora")) {
            assertEquals(DeviceUtilityAction.RECORDER, VoiceAppCommandMatcher.resolveDeviceUtility(phrase))
        }
    }
}
