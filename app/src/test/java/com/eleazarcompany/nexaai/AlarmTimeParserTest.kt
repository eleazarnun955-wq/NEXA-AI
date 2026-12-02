package com.eleazarcompany.nexaai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlarmTimeParserTest {
    @Test fun acceptsTwentyFourHourClockTimes() {
        assertEquals(AlarmTime(18, 30), AlarmTimeParser.parse("ponme una alarma a las 18:30"))
        assertEquals(AlarmTime(0, 5), AlarmTimeParser.parse("programa una alarma para las 0:05"))
        assertEquals(AlarmTime(7, 0), AlarmTimeParser.parse("crea una alarma a las 7"))
    }

    @Test fun convertsTwelveHourTimesCorrectly() {
        assertEquals(AlarmTime(0, 15), AlarmTimeParser.parse("ponme una alarma a las 12:15 am"))
        assertEquals(AlarmTime(12, 0), AlarmTimeParser.parse("ponme una alarma a las 12 pm"))
        assertEquals(AlarmTime(19, 45), AlarmTimeParser.parse("establece una alarma para las 7:45 de la tarde"))
        assertEquals(AlarmTime(6, 0), AlarmTimeParser.parse("crea una alarma a las 6 de la manana"))\n        assertEquals(AlarmTime(6, 0), AlarmTimeParser.parse("crea una alarma a las 6 de la mañana"))
    }

    @Test fun rejectsInvalidTimesAndUnrelatedPhrases() {
        assertNull(AlarmTimeParser.parse("ponme una alarma a las 24:00"))
        assertNull(AlarmTimeParser.parse("ponme una alarma a las 7:60"))
        assertNull(AlarmTimeParser.parse("ponme una alarma a las 13 pm"))
        assertNull(AlarmTimeParser.parse("que hora es"))
    }
}
