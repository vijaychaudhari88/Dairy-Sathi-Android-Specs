package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.Paise
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object IndianLocaleFormatter {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)

    fun formatPaise(paise: Paise): String {
        val negative = paise.value < 0L
        val wholeRupees = abs(paise.value) / 100L
        val formatted = formatIndianInteger(wholeRupees)
        return if (negative) "-₹$formatted" else "₹$formatted"
    }

    private fun formatIndianInteger(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val grouped = StringBuilder()
        var count = 0
        for (i in rest.length - 1 downTo 0) {
            grouped.append(rest[i])
            count++
            if (count == 2 && i > 0) {
                grouped.append(',')
                count = 0
            }
        }
        return grouped.reverse().append(',').append(lastThree).toString()
    }

    fun formatEpochDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(dateFormatter)

    fun formatLiters(liters: Double): String =
        String.format(Locale.ENGLISH, "%.1f L", liters)

    fun formatKg(kg: Double): String =
        String.format(Locale.ENGLISH, "%.1f kg", kg)
}
