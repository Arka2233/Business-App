package com.example.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyUtils {

    /**
     * Formats an amount into standard Indian Rupee notation (e.g., ₹ 1,25,450.00 or ₹ 86,450).
     * Follows the Indian numbering grouping (Lakhs, Crores).
     */
    fun formatInr(amount: Double, includeDecimals: Boolean = true): String {
        return try {
            val symbols = DecimalFormatSymbols(Locale("en", "IN"))
            val pattern = if (includeDecimals) "₹ ##,##,##,##0.00" else "₹ ##,##,##,##0"
            val formatter = DecimalFormat(pattern, symbols)
            formatter.format(amount)
        } catch (e: Exception) {
            "₹ ${String.format(Locale.getDefault(), if (includeDecimals) "%,.2f" else "%,.0f", amount)}"
        }
    }

    /**
     * Formats large amounts into compact Indian terms (e.g. ₹ 1.25 Cr, ₹ 45.8 L, ₹ 65.2 K).
     */
    fun formatCompactInr(amount: Double): String {
        return when {
            amount >= 10_000_000 -> String.format(Locale("en", "IN"), "₹ %.2f Cr", amount / 10_000_000.0)
            amount >= 100_000 -> String.format(Locale("en", "IN"), "₹ %.2f L", amount / 100_000.0)
            amount >= 1_000 -> String.format(Locale("en", "IN"), "₹ %.1f K", amount / 1_000.0)
            else -> formatInr(amount, includeDecimals = false)
        }
    }

    fun formatLakhs(amount: Double): String {
        return formatCompactInr(amount)
    }
}
