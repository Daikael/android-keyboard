package org.futo.inputmethod.latin.xlm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingLifecycleTest {
    private fun entry(index: Int) = HistoryLogForTraining(
        key = "ctx word$index",
        priorContext = "ctx",
        ngramContext = "ctx",
        misspelledWord = null,
        committedWord = "word$index",
        importance = 0,
        locale = "en",
        timeStamp = index.toLong()
    )

    @Test
    fun trimHistoryLogKeepsNewestEntries() {
        val log = (0 until 10).map { entry(it) }
        val trimmed = trimHistoryLog(log, maxEntries = 4)

        assertEquals(4, trimmed.size)
        assertEquals("word6", trimmed.first().committedWord)
        assertEquals("word9", trimmed.last().committedWord)
    }

    @Test
    fun trimHistoryLogLeavesShortLogsUnchanged() {
        val log = (0 until 3).map { entry(it) }
        assertEquals(log, trimHistoryLog(log, maxEntries = 4))
    }

    @Test
    fun trimHistoryLogHandlesEmptyAndNonPositiveCaps() {
        assertTrue(trimHistoryLog(emptyList(), maxEntries = 4).isEmpty())
        assertTrue(trimHistoryLog(listOf(entry(1)), maxEntries = 0).isEmpty())
    }

    @Test
    fun periodicAndManualWorkUseDistinctUniqueNames() {
        assertEquals("TRAINING_WORKER_PERIODIC", PERIODIC_TRAINING_WORK_NAME)
        assertEquals("TRAINING_WORKER_MANUAL", MANUAL_TRAINING_WORK_NAME)
        assertEquals("TRAINING_WORKER", LEGACY_TRAINING_WORKER_TAG)
        assertTrue(PERIODIC_TRAINING_WORK_NAME != MANUAL_TRAINING_WORK_NAME)
        assertTrue(PERIODIC_TRAINING_WORK_NAME != LEGACY_TRAINING_WORKER_TAG)
        assertTrue(MANUAL_TRAINING_WORK_NAME != LEGACY_TRAINING_WORKER_TAG)
    }
}
