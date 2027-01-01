package com.vghost.dairysathiapp.core.i18n

import com.vghost.dairysathiapp.core.common.MISSING_NUMBER_PLACEHOLDER
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.Paise
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

/**
 * Deterministic Indian numbering currency formatter (`en-IN` lakh/crore grouping) and
 * insurance policy sum readback helper per Step 016, PRD 9.5, and PRD 5.6.
 *
 * Avoids `NumberFormat.getCurrencyInstance` ICU spacing/sign inconsistencies across Android builds.
 * For ledger values, prefer [formatPaise] over [format] (`Double`) to avoid floating-point drift.
 */
object IndianCurrencyFormatter {

    private val BIG_HUNDRED = BigInteger.valueOf(100L)
    private val BIG_THOUSAND = BigInteger.valueOf(1_000L)
    private val BIG_LAKH = BigInteger.valueOf(100_000L)
    private val BIG_CRORE = BigInteger.valueOf(10_000_000L)

    private val DEC_THOUSAND = BigDecimal("1000")
    private val DEC_LAKH = BigDecimal("100000")
    private val DEC_CRORE = BigDecimal("10000000")
    private val DEC_PROMOTE_BOUND = BigDecimal("100")

    private val ONES = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen",
    )
    private val TENS = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety",
    )

    /**
     * Formats rupee [amount] using Indian `3,2,2,...` grouping, omitting `.00` for whole rupees.
     * Returns [MISSING_NUMBER_PLACEHOLDER] (`"--"`) for `NaN`, `±Infinity`, or `Long` paise overflow.
     */
    fun format(amount: Double): String {
        if (!amount.isFinite()) return MISSING_NUMBER_PLACEHOLDER
        val paiseLong = try {
            BigDecimal.valueOf(amount)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
        } catch (_: ArithmeticException) {
            return MISSING_NUMBER_PLACEHOLDER
        }
        return formatPaise(Paise(paiseLong))
    }

    /**
     * Formats exact integer [paise] using Indian `3,2,2,...` grouping.
     * Safe for [Long.MIN_VALUE] via [BigInteger.abs]. Omits `.00` when fractional paise == 0.
     */
    fun formatPaise(paise: Paise): String {
        if (paise.value == 0L) return "₹0"
        val negative = paise.value < 0L
        val absPaise = BigInteger.valueOf(paise.value).abs()
        val wholeRupees = absPaise.divide(BIG_HUNDRED)
        val remPaise = absPaise.remainder(BIG_HUNDRED).toInt()
        val grouped = formatIndianInteger(wholeRupees.toString())
        val fraction = if (remPaise == 0) "" else ".${remPaise.toString().padStart(2, '0')}"
        return if (negative) "-₹$grouped$fraction" else "₹$grouped$fraction"
    }

    /**
     * Formats [amount] compactly with `K`/`L`/`Cr` suffixes (1 decimal max, strips `.0`) and
     * post-round unit promotion (`99_950.0` → `"₹1L"`, `9_995_000.0` → `"₹1Cr"`).
     */
    fun formatCompact(amount: Double): String {
        if (!amount.isFinite()) return MISSING_NUMBER_PLACEHOLDER
        val absVal = BigDecimal.valueOf(amount).abs()
        if (absVal < DEC_THOUSAND) return format(amount)

        val negative = amount < 0.0
        val (scaled, suffix) = when {
            absVal >= DEC_CRORE -> roundOneDecimal(absVal.divide(DEC_CRORE, 10, RoundingMode.HALF_UP)) to "Cr"
            absVal >= DEC_LAKH -> {
                val l = roundOneDecimal(absVal.divide(DEC_LAKH, 10, RoundingMode.HALF_UP))
                if (l >= DEC_PROMOTE_BOUND) {
                    roundOneDecimal(absVal.divide(DEC_CRORE, 10, RoundingMode.HALF_UP)) to "Cr"
                } else {
                    l to "L"
                }
            }
            else -> {
                val k = roundOneDecimal(absVal.divide(DEC_THOUSAND, 10, RoundingMode.HALF_UP))
                if (k >= DEC_PROMOTE_BOUND) {
                    val l = roundOneDecimal(absVal.divide(DEC_LAKH, 10, RoundingMode.HALF_UP))
                    if (l >= DEC_PROMOTE_BOUND) {
                        roundOneDecimal(absVal.divide(DEC_CRORE, 10, RoundingMode.HALF_UP)) to "Cr"
                    } else {
                        l to "L"
                    }
                } else {
                    k to "K"
                }
            }
        }

        val numberStr = scaled.stripTrailingZeros().toPlainString()
        return if (negative) "-₹$numberStr$suffix" else "₹$numberStr$suffix"
    }

    /**
     * Spells whole-rupee [amount] in Indian numbering scale (Crore/Lakh/Thousand) for Insurance
     * policy readback (PRD 5.6). Safe for [Long.MIN_VALUE] and recursive for `>= 100 Crore`.
     *
     * - [BarnLocale.EN]: full Indian English words (`"One Lakh Fifty Thousand Rupees Only"`).
     * - [BarnLocale.GU] / [BarnLocale.HI]: localized scale words with ASCII digits (`0..999` as digits).
     */
    fun amountInWords(amount: Long, locale: BarnLocale = BarnLocale.EN): String {
        if (amount == 0L) {
            return when (locale) {
                BarnLocale.EN -> "Zero Rupees Only"
                BarnLocale.GU -> "0 રૂપિયા"
                BarnLocale.HI -> "0 रुपये"
            }
        }

        val negative = amount < 0L
        val absAmount = BigInteger.valueOf(amount).abs()
        val isOne = absAmount == BigInteger.ONE

        return when (locale) {
            BarnLocale.EN -> {
                val prefix = if (negative) "Minus " else ""
                val unit = if (isOne) "Rupee" else "Rupees"
                "$prefix${englishIndianWords(absAmount)} $unit Only"
            }
            BarnLocale.GU -> {
                val prefix = if (negative) "માઈનસ " else ""
                "$prefix${localizedScaleWords(absAmount, crore = "કરોડ", lakh = "લાખ", thousand = "હજાર")} રૂપિયા"
            }
            BarnLocale.HI -> {
                // Uses "माइनस " rather than "ऋण ", which means "loan/debt" in financial contexts.
                val prefix = if (negative) "माइनस " else ""
                "$prefix${localizedScaleWords(absAmount, crore = "करोड़", lakh = "लाख", thousand = "हज़ार")} रुपये"
            }
        }
    }

    private fun roundOneDecimal(value: BigDecimal): BigDecimal =
        value.setScale(1, RoundingMode.HALF_UP)

    private fun formatIndianInteger(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val grouped = StringBuilder(digits.length + digits.length / 2)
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

    private fun englishIndianWords(n: BigInteger): String {
        if (n == BigInteger.ZERO) return ""
        val parts = mutableListOf<String>()
        val crores = n.divide(BIG_CRORE)
        var rem = n.remainder(BIG_CRORE)
        if (crores > BigInteger.ZERO) {
            parts.add("${englishIndianWords(crores)} Crore")
        }
        val lakhs = rem.divide(BIG_LAKH).toInt()
        rem = rem.remainder(BIG_LAKH)
        if (lakhs > 0) {
            parts.add("${englishBelowThousand(lakhs)} Lakh")
        }
        val thousands = rem.divide(BIG_THOUSAND).toInt()
        rem = rem.remainder(BIG_THOUSAND)
        if (thousands > 0) {
            parts.add("${englishBelowThousand(thousands)} Thousand")
        }
        val rest = rem.toInt()
        if (rest > 0) {
            parts.add(englishBelowThousand(rest))
        }
        return parts.joinToString(" ")
    }

    private fun englishBelowThousand(n: Int): String {
        val parts = mutableListOf<String>()
        val hundreds = n / 100
        val rem = n % 100
        if (hundreds > 0) {
            parts.add("${ONES[hundreds]} Hundred")
        }
        if (rem in 1..19) {
            parts.add(ONES[rem])
        } else if (rem >= 20) {
            parts.add(TENS[rem / 10])
            val ones = rem % 10
            if (ones > 0) parts.add(ONES[ones])
        }
        return parts.joinToString(" ")
    }

    private fun localizedScaleWords(
        n: BigInteger,
        crore: String,
        lakh: String,
        thousand: String,
    ): String {
        if (n == BigInteger.ZERO) return ""
        val parts = mutableListOf<String>()
        val crores = n.divide(BIG_CRORE)
        var rem = n.remainder(BIG_CRORE)
        if (crores > BigInteger.ZERO) {
            parts.add("${localizedScaleWords(crores, crore, lakh, thousand)} $crore")
        }
        val lakhs = rem.divide(BIG_LAKH).toInt()
        rem = rem.remainder(BIG_LAKH)
        if (lakhs > 0) {
            parts.add("$lakhs $lakh")
        }
        val thousands = rem.divide(BIG_THOUSAND).toInt()
        rem = rem.remainder(BIG_THOUSAND)
        if (thousands > 0) {
            parts.add("$thousands $thousand")
        }
        val rest = rem.toInt()
        if (rest > 0) {
            parts.add(rest.toString())
        }
        return parts.joinToString(" ")
    }
}
