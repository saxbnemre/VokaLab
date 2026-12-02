package com.vokalab.app.util

import kotlin.math.abs
import kotlin.math.roundToInt

data class BpmSnapshot(
    val bpm: Int = 0,
    val averageIntervalMs: Long = 0L,
    val tapCount: Int = 0,
    val tempoLabel: String = "Hazır"
)

class BpmCalculator(
    private val maxWindowSize: Int = 8,
    private val resetThresholdMs: Long = 2_500L,
    private val minBpm: Int = 30,
    private val maxBpm: Int = 300
) {
    private val timestamps = mutableListOf<Long>()

    fun recordTap(nowMs: Long = System.currentTimeMillis()): BpmSnapshot {
        if (timestamps.isNotEmpty()) {
            val delta = nowMs - timestamps.last()
            if (delta <= 0L) {
                return currentSnapshot()
            }
            if (delta > resetThresholdMs) {
                timestamps.clear()
            }
        }

        timestamps.add(nowMs)
        while (timestamps.size > maxWindowSize + 1) {
            timestamps.removeAt(0)
        }

        return currentSnapshot()
    }

    fun reset(): BpmSnapshot {
        timestamps.clear()
        return BpmSnapshot()
    }

    fun currentSnapshot(): BpmSnapshot {
        if (timestamps.size < 2) {
            return BpmSnapshot(
                bpm = 0,
                averageIntervalMs = 0L,
                tapCount = timestamps.size,
                tempoLabel = if (timestamps.isEmpty()) "Hazır" else "Devam Et..."
            )
        }

        val intervals = buildList {
            for (i in 1 until timestamps.size) {
                val diff = timestamps[i] - timestamps[i - 1]
                if (diff > 0L) add(diff)
            }
        }

        if (intervals.isEmpty()) {
            return BpmSnapshot(tapCount = timestamps.size, tempoLabel = "Devam Et...")
        }

        val filtered = if (intervals.size >= 4) {
            val sorted = intervals.sorted()
            val median = sorted[sorted.size / 2].toDouble()
            val inliers = intervals.filter { abs(it - median) <= median * 0.35 }
            inliers.ifEmpty { intervals }
        } else {
            intervals
        }

        val avgInterval = filtered.average()
        val rawBpm = (60_000.0 / avgInterval).roundToInt().coerceIn(minBpm, maxBpm)

        return BpmSnapshot(
            bpm = rawBpm,
            averageIntervalMs = avgInterval.roundToInt().toLong(),
            tapCount = timestamps.size,
            tempoLabel = tempoClassification(rawBpm)
        )
    }

    companion object {
        fun tempoClassification(bpm: Int): String = when {
            bpm <= 0 -> "Hazır"
            bpm < 60 -> "Largo (Çok Yavaş)"
            bpm < 76 -> "Adagio (Yavaş)"
            bpm < 108 -> "Andante (Orta Yürüyüş)"
            bpm < 120 -> "Moderato (Orta)"
            bpm < 156 -> "Allegro (Canlı)"
            bpm < 176 -> "Vivace (Hızlı)"
            else -> "Presto (Çok Hızlı)"
        }
    }
}
