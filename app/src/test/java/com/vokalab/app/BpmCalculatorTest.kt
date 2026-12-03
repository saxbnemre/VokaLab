package com.vokalab.app

import com.vokalab.app.util.BpmCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BpmCalculatorTest {

    @Test
    fun steadyTapsAt500msProduce120Bpm() {
        val calc = BpmCalculator()
        calc.recordTap(1_000L)
        calc.recordTap(1_500L)
        calc.recordTap(2_000L)
        val snapshot = calc.recordTap(2_500L)

        assertEquals(120, snapshot.bpm)
        assertEquals(500L, snapshot.averageIntervalMs)
        assertEquals(4, snapshot.tapCount)
        assertEquals("Allegro (Canlı)", snapshot.tempoLabel)
    }

    @Test
    fun steadyTapsAt1000msProduce60Bpm() {
        val calc = BpmCalculator()
        calc.recordTap(0L)
        calc.recordTap(1_000L)
        val snapshot = calc.recordTap(2_000L)

        assertEquals(60, snapshot.bpm)
        assertEquals("Adagio (Yavaş)", snapshot.tempoLabel)
    }

    @Test
    fun longPauseResetsMeasurementSeries() {
        val calc = BpmCalculator(resetThresholdMs = 2_500L)
        calc.recordTap(1_000L)
        calc.recordTap(1_500L)
        val afterPause = calc.recordTap(5_000L)

        assertEquals(0, afterPause.bpm)
        assertEquals(1, afterPause.tapCount)
        assertEquals("Devam Et...", afterPause.tempoLabel)
    }

    @Test
    fun outlierIntervalIsFilteredOut() {
        val calc = BpmCalculator()
        // 4 adet ~500 ms (120 BPM) aralığı + 1 adet aykırı 1000 ms aralığı
        calc.recordTap(0L)
        calc.recordTap(500L)
        calc.recordTap(1_000L)
        calc.recordTap(1_500L)
        calc.recordTap(2_500L) // aykırı aralık
        val snapshot = calc.recordTap(3_000L)

        assertEquals(120, snapshot.bpm)
    }

    @Test
    fun extremeFastTapsAreClampedToMaxBpm() {
        val calc = BpmCalculator(minBpm = 30, maxBpm = 300)
        calc.recordTap(1_000L)
        val snapshot = calc.recordTap(1_050L) // 1200 BPM ham değer

        assertEquals(300, snapshot.bpm)
        assertTrue(snapshot.tempoLabel.startsWith("Presto"))
    }

    @Test
    fun resetClearsStateCompletely() {
        val calc = BpmCalculator()
        calc.recordTap(100L)
        calc.recordTap(600L)
        val cleared = calc.reset()

        assertEquals(0, cleared.bpm)
        assertEquals(0, cleared.tapCount)
        assertEquals("Hazır", cleared.tempoLabel)
    }
}
