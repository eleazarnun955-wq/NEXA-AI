package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RokuSsdpValidationTest {
    @Test fun acceptsRokuEcpResponseAndExtractsHost() {
        val response = """
            HTTP/1.1 200 OK
            CACHE-CONTROL: max-age=1800
            ST: roku:ecp
            LOCATION: http://192.168.1.11:8060/
            USN: uuid:roku-device
        """.trimIndent()

        assertEquals("192.168.1.11", RokuEcpClient.parseSsdpLocation(response))
    }

    @Test fun acceptsCaseInsensitiveHeaderNames() {
        val response = """
            HTTP/1.1 200 OK
            st: ROKU:ECP
            location: http://192.168.1.20:8060/
        """.trimIndent()

        assertEquals("192.168.1.20", RokuEcpClient.parseSsdpLocation(response))
    }

    @Test fun rejectsOtherSsdpServices() {
        val response = """
            HTTP/1.1 200 OK
            ST: upnp:rootdevice
            LOCATION: http://192.168.1.11:8060/
        """.trimIndent()

        assertNull(RokuEcpClient.parseSsdpLocation(response))
    }

    @Test fun rejectsFailedResponsesAndMissingLocation() {
        assertNull(RokuEcpClient.parseSsdpLocation("HTTP/1.1 404 Not Found\nST: roku:ecp\nLOCATION: http://192.168.1.11:8060/"))
        assertNull(RokuEcpClient.parseSsdpLocation("HTTP/1.1 200 OK\nST: roku:ecp"))
    }

    @Test fun rejectsHttpsAndUnexpectedPorts() {
        assertNull(RokuEcpClient.parseSsdpLocation("HTTP/1.1 200 OK\nST: roku:ecp\nLOCATION: https://192.168.1.11:8060/"))
        assertNull(RokuEcpClient.parseSsdpLocation("HTTP/1.1 200 OK\nST: roku:ecp\nLOCATION: http://192.168.1.11:8080/"))
    }
}
