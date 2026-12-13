package com.clora.rpc

import com.clora.rpc.domain.*
import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    private val ok = PresenceActivity(name = "Coding")

    @Test fun validActivityHasNoErrors() = assertTrue(Rules.validate(ok).isEmpty())

    @Test fun blankNameIsRejected() =
        assertEquals(listOf(ValidationError.NAME_REQUIRED), Rules.validate(ok.copy(name = "  ")))

    @Test fun oneCharacterDetailsIsRejected() =
        assertEquals(listOf(ValidationError.DETAILS_LENGTH), Rules.validate(ok.copy(details = "a")))

    @Test fun plainHttpImageIsRejected() =
        assertEquals(listOf(ValidationError.IMAGE_NOT_HTTPS), Rules.validate(ok.copy(largeImage = "http://x.y/a.png")))

    @Test fun countdownNeedsSaneDuration() = assertEquals(
        listOf(ValidationError.MINUTES_RANGE),
        Rules.validate(ok.copy(timerMode = TimerMode.REMAINING, minutes = 0)),
    )

    @Test fun applicationIdFormat() {
        assertTrue(Rules.isValidApplicationId("123456789012345678"))
        assertFalse(Rules.isValidApplicationId("abc"))
        assertFalse(Rules.isValidApplicationId("99999999999999999999"))
    }

    @Test fun upsertEditsInPlace() {
        val list = listOf(Preset("1", "a", ok), Preset("2", "b", ok))
        val result = Rules.upsert(list, Preset("2", "new", ok))
        assertEquals(listOf("a", "new"), result.map { it.title })
    }

    @Test fun historyIsCappedAndDeduplicated() {
        var h = emptyList<HistoryEntry>()
        repeat(60) { h = Rules.addHistory(h, HistoryEntry(it.toLong(), false, ok.copy(name = "n$it"))) }
        assertEquals(Rules.HISTORY_LIMIT, h.size)
        h = Rules.addHistory(h, HistoryEntry(99, true, h.first().activity))
        assertEquals(Rules.HISTORY_LIMIT, h.size)
        assertEquals(99L, h.first().timeMillis)
    }

    @Test fun durations() {
        assertEquals("01:05", Rules.formatDuration(65))
        assertEquals("1:00:00", Rules.formatDuration(3600))
        assertEquals("00:00", Rules.formatDuration(-5))
    }
}
