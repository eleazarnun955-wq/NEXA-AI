package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RokuControlSafetyTest {
    @Test fun muteToggleIsNotSentWithoutKnownCurrentState() {
        assertNull(RokuEcpClient.keyForAction(CasaTvAction.MUTE))
        assertNull(RokuEcpClient.keyForAction(CasaTvAction.UNMUTE))
    }

    @Test fun directVolumeAndPlaybackActionsKeepTheirEcpKeys() {
        assertEquals("VolumeUp", RokuEcpClient.keyForAction(CasaTvAction.VOLUME_UP))
        assertEquals("VolumeDown", RokuEcpClient.keyForAction(CasaTvAction.VOLUME_DOWN))
        assertEquals("Play", RokuEcpClient.keyForAction(CasaTvAction.PLAY))
        assertEquals("Pause", RokuEcpClient.keyForAction(CasaTvAction.PAUSE))
    }
}
