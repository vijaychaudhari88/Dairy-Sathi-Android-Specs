package com.vghost.dairysathiapp.core.i18n

import com.vghost.dairysathiapp.core.common.MISSING_NUMBER_PLACEHOLDER
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.Paise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime

class IndianCurrencyAndDateFormatsTest {

    @Test
    fun format_doubleRupees_groupingDecimalsNegativeAndNonFinite() {
        assertEquals("₹10,00,000", IndianCurrencyFormatter.format(1_000_000.0))
        assertEquals("₹1,50,000", IndianCurrencyFormatter.format(150_000.0))
        assertEquals("₹1,23,456.50", IndianCurrencyFormatter.format(123_456.5))
        assertEquals("₹99,99,999", IndianCurrencyFormatter.format(9_999_999.0))
        assertEquals("-₹1,50,000", IndianCurrencyFormatter.format(-150_000.0))
        assertEquals("₹0", IndianCurrencyFormatter.format(-0.0))
        assertEquals("₹0", IndianCurrencyFormatter.format(-0.004))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, IndianCurrencyFormatter.format(Double.NaN))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, IndianCurrencyFormatter.format(Double.POSITIVE_INFINITY))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, IndianCurrencyFormatter.format(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun formatPaise_exactIntegerAndLongMinValueSafe() {
        assertEquals("₹1,23,456.50", IndianCurrencyFormatter.formatPaise(Paise(12_345_650L)))
        assertEquals("₹1,50,000", IndianCurrencyFormatter.formatPaise(Paise(15_000_000L)))
        assertEquals("₹0.05", IndianCurrencyFormatter.formatPaise(Paise(5L)))
        assertEquals("₹0", IndianCurrencyFormatter.formatPaise(Paise(0L)))
        assertEquals("-₹0.50", IndianCurrencyFormatter.formatPaise(Paise(-50L)))
        assertEquals("-₹92,23,37,20,36,85,47,758.08", IndianCurrencyFormatter.formatPaise(Paise(Long.MIN_VALUE)))
    }

    @Test
    fun formatCompact_thresholdsPromotionsNegativeAndNonFinite() {
        assertEquals("₹500", IndianCurrencyFormatter.formatCompact(500.0))
        assertEquals("₹1,000", IndianCurrencyFormatter.formatCompact(999.999))
        assertEquals("₹15.5K", IndianCurrencyFormatter.formatCompact(15_500.0))
        assertEquals("₹99.9K", IndianCurrencyFormatter.formatCompact(99_949.99))
        assertEquals("₹1L", IndianCurrencyFormatter.formatCompact(99_950.0))
        assertEquals("₹1L", IndianCurrencyFormatter.formatCompact(99_999.99))
        assertEquals("₹1.2L", IndianCurrencyFormatter.formatCompact(120_000.0))
        assertEquals("₹10L", IndianCurrencyFormatter.formatCompact(999_999.99))
        assertEquals("₹10L", IndianCurrencyFormatter.formatCompact(1_000_000.0))
        assertEquals("₹99.5L", IndianCurrencyFormatter.formatCompact(9_949_999.99))
        assertEquals("₹99.5L", IndianCurrencyFormatter.formatCompact(9_950_000.0))
        assertEquals("₹99.9L", IndianCurrencyFormatter.formatCompact(9_994_999.99))
        assertEquals("₹1Cr", IndianCurrencyFormatter.formatCompact(9_995_000.0))
        assertEquals("₹1Cr", IndianCurrencyFormatter.formatCompact(9_999_999.0))
        assertEquals("₹2.5Cr", IndianCurrencyFormatter.formatCompact(25_000_000.0))
        assertEquals("-₹1.2L", IndianCurrencyFormatter.formatCompact(-120_000.0))
        assertEquals("₹0", IndianCurrencyFormatter.formatCompact(-0.0))
        assertEquals(MISSING_NUMBER_PLACEHOLDER, IndianCurrencyFormatter.formatCompact(Double.NaN))
    }

    @Test
    fun amountInWords_enGuHiRecursiveAndLongMinValue() {
        assertEquals("Zero Rupees Only", IndianCurrencyFormatter.amountInWords(0L, BarnLocale.EN))
        assertEquals("One Rupee Only", IndianCurrencyFormatter.amountInWords(1L, BarnLocale.EN))
        assertEquals(
            "One Lakh Fifty Thousand Rupees Only",
            IndianCurrencyFormatter.amountInWords(150_000L, BarnLocale.EN),
        )
        assertEquals(
            "Ninety Nine Lakh Ninety Nine Thousand Nine Hundred Ninety Nine Rupees Only",
            IndianCurrencyFormatter.amountInWords(9_999_999L, BarnLocale.EN),
        )
        assertEquals(
            "One Crore Rupees Only",
            IndianCurrencyFormatter.amountInWords(10_000_000L, BarnLocale.EN),
        )
        assertEquals(
            "One Hundred Crore Rupees Only",
            IndianCurrencyFormatter.amountInWords(1_000_000_000L, BarnLocale.EN),
        )
        assertEquals(
            "Minus One Lakh Fifty Thousand Rupees Only",
            IndianCurrencyFormatter.amountInWords(-150_000L, BarnLocale.EN),
        )
        assertTrue(IndianCurrencyFormatter.amountInWords(Long.MIN_VALUE, BarnLocale.EN).startsWith("Minus "))

        // Gujarati
        assertEquals("0 રૂપિયા", IndianCurrencyFormatter.amountInWords(0L, BarnLocale.GU))
        assertEquals("105 રૂપિયા", IndianCurrencyFormatter.amountInWords(105L, BarnLocale.GU))
        assertEquals("1 લાખ 50 હજાર રૂપિયા", IndianCurrencyFormatter.amountInWords(150_000L, BarnLocale.GU))
        assertEquals("માઈનસ 500 રૂપિયા", IndianCurrencyFormatter.amountInWords(-500L, BarnLocale.GU))

        // Hindi (never "ऋण " which means loan/debt)
        assertEquals("0 रुपये", IndianCurrencyFormatter.amountInWords(0L, BarnLocale.HI))
        assertEquals("105 रुपये", IndianCurrencyFormatter.amountInWords(105L, BarnLocale.HI))
        assertEquals("1 लाख 50 हज़ार रुपये", IndianCurrencyFormatter.amountInWords(150_000L, BarnLocale.HI))
        assertEquals("माइनस 500 रुपये", IndianCurrencyFormatter.amountInWords(-500L, BarnLocale.HI))
    }

    @Test
    fun dateFormats_dateAndEpochDay() {
        assertEquals("23/12/2026", DateFormats.formatDate(LocalDate.of(2026, 12, 23)))
        assertEquals("01/01/1970", DateFormats.formatEpochDay(0L))
        assertEquals("31/12/1969", DateFormats.formatEpochDay(-1L))
        try {
            DateFormats.formatEpochDay(Long.MAX_VALUE)
            throw AssertionError("Expected DateTimeException for Long.MAX_VALUE")
        } catch (_: DateTimeException) {
            // expected
        }
    }

    @Test
    fun dateFormats_time12h_enAndFourPeriodGuHi() {
        assertEquals("12:00 AM", DateFormats.formatTime12h(LocalTime.of(0, 0), BarnLocale.EN))
        assertEquals("12:05 AM", DateFormats.formatTime12h(LocalTime.of(0, 5), BarnLocale.EN))
        assertEquals("06:15 AM", DateFormats.formatTime12h(LocalTime.of(6, 15), BarnLocale.EN))
        assertEquals("12:00 PM", DateFormats.formatTime12h(LocalTime.of(12, 0), BarnLocale.EN))
        assertEquals("12:30 PM", DateFormats.formatTime12h(LocalTime.of(12, 30), BarnLocale.EN))
        assertEquals("06:45 PM", DateFormats.formatTime12h(LocalTime.of(18, 45), BarnLocale.EN))
        assertEquals("11:59 PM", DateFormats.formatTime12h(LocalTime.of(23, 59), BarnLocale.EN))

        assertEquals("12:05 રાત", DateFormats.formatTime12h(LocalTime.of(0, 5), BarnLocale.GU))
        assertEquals("06:15 સવાર", DateFormats.formatTime12h(LocalTime.of(6, 15), BarnLocale.GU))
        assertEquals("12:30 બપોર", DateFormats.formatTime12h(LocalTime.of(12, 30), BarnLocale.GU))
        assertEquals("06:45 સાંજ", DateFormats.formatTime12h(LocalTime.of(18, 45), BarnLocale.GU))
        assertEquals("11:59 રાત", DateFormats.formatTime12h(LocalTime.of(23, 59), BarnLocale.GU))

        assertEquals("12:05 रात", DateFormats.formatTime12h(LocalTime.of(0, 5), BarnLocale.HI))
        assertEquals("06:15 सुबह", DateFormats.formatTime12h(LocalTime.of(6, 15), BarnLocale.HI))
        assertEquals("12:30 दोपहर", DateFormats.formatTime12h(LocalTime.of(12, 30), BarnLocale.HI))
        assertEquals("06:45 शाम", DateFormats.formatTime12h(LocalTime.of(18, 45), BarnLocale.HI))
        assertEquals("11:59 रात", DateFormats.formatTime12h(LocalTime.of(23, 59), BarnLocale.HI))
    }

    @Test
    fun dateFormats_financialYearAndBounds() {
        val mar31 = LocalDate.of(2026, 3, 31)
        assertEquals("FY 2025-26", DateFormats.financialYear(mar31))
        assertEquals(LocalDate.of(2025, 4, 1) to LocalDate.of(2026, 3, 31), DateFormats.financialYearBounds(mar31))

        val apr01 = LocalDate.of(2026, 4, 1)
        assertEquals("FY 2026-27", DateFormats.financialYear(apr01))
        assertEquals(LocalDate.of(2026, 4, 1) to LocalDate.of(2027, 3, 31), DateFormats.financialYearBounds(apr01))

        assertEquals("FY 1999-00", DateFormats.financialYear(LocalDate.of(2000, 3, 31)))
        assertEquals("FY 2000-01", DateFormats.financialYear(LocalDate.of(2000, 4, 1)))
        assertEquals("FY 2023-24", DateFormats.financialYear(LocalDate.of(2024, 2, 29)))
    }
}
