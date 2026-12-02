package com.vokalab.app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val trLocale = Locale("tr", "TR")

    fun formatTry(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(trLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "₺${formatter.format(amount)}"
    }

    fun formatCurrency(amount: Double, symbol: String, code: String): String {
        val decimals = if (code == "JPY") 0 else 2
        val formatter = NumberFormat.getNumberInstance(trLocale).apply {
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        return if (symbol.length <= 2) {
            "$symbol${formatter.format(amount)}"
        } else {
            "${formatter.format(amount)} $symbol"
        }
    }

    fun formatDateTime(epochMillis: Long): String {
        if (epochMillis <= 0L) return "-"
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", trLocale)
        return sdf.format(Date(epochMillis))
    }

    fun formatDurationMs(lengthMs: Long?): String {
        if (lengthMs == null || lengthMs <= 0L) return "--:--"
        val totalSeconds = lengthMs / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}
