package com.vghost.dairysathiapp.core.i18n

import java.text.Normalizer
import java.util.Locale

/**
 * Primary script classification for multilingual Dairy Sathi labels.
 * [sortOrder] enforces `MOD-FIN-CAT-SELECT-032`: Gujarati → Devanagari → Latin → Other.
 */
enum class ScriptGroup(val sortOrder: Int) {
    GUJARATI(0),
    DEVANAGARI(1),
    LATIN(2),
    OTHER(3),
}

/**
 * NFC Unicode normalization, whitespace collapsing, ZWJ stripping, script detection,
 * and `MOD-FIN-CAT-SELECT-032` sorting per Step 017 (`PRD 2.5, 3.1, 9.5, 1.5, 7.3`).
 */
object UnicodeNormalizer {

    private const val ZERO_WIDTH_JOINER = '\u200D'
    private val WHITESPACE_REGEX = Regex("\\s+")

    /**
     * Strips zero-width joiners (`U+200D`), applies Unicode NFC normalization,
     * collapses consecutive whitespace to a single ASCII space, and trims edges.
     * Preserves ZWNJ (`U+200C`) because Indic scripts rely on it for ligature control.
     */
    fun normalize(input: String): String {
        if (input.isEmpty()) return ""
        val withoutZwj = if (input.indexOf(ZERO_WIDTH_JOINER) >= 0) {
            input.filter { it != ZERO_WIDTH_JOINER }
        } else {
            input
        }
        val nfc = Normalizer.normalize(withoutZwj, Normalizer.Form.NFC)
        return nfc.replace(WHITESPACE_REGEX, " ").trim()
    }

    /**
     * Detects the primary script group of [input] by inspecting the first character
     * belonging to Gujarati (`U+0A80..U+0AFF`), Devanagari (`U+0900..U+097F`), or Latin.
     * Returns [ScriptGroup.OTHER] if empty or containing only digits/punctuation/other scripts.
     */
    fun detectScript(input: String): ScriptGroup {
        val normalized = normalize(input)
        for (ch in normalized) {
            when {
                isGujarati(ch) -> return ScriptGroup.GUJARATI
                isDevanagari(ch) -> return ScriptGroup.DEVANAGARI
                isLatin(ch) -> return ScriptGroup.LATIN
            }
        }
        return ScriptGroup.OTHER
    }

    fun isGujarati(ch: Char): Boolean = ch in '\u0A80'..'\u0AFF'

    fun isDevanagari(ch: Char): Boolean = ch in '\u0900'..'\u097F'

    fun isLatin(ch: Char): Boolean =
        ch in 'A'..'Z' || ch in 'a'..'z' || ch in '\u00C0'..'\u024F'

    fun containsGujarati(input: String): Boolean = input.any(::isGujarati)

    fun containsDevanagari(input: String): Boolean = input.any(::isDevanagari)

    /**
     * Deterministic `MOD-FIN-CAT-SELECT-032` comparator:
     * **Gujarati → Devanagari → Latin → Other**, normalized to NFC with case-insensitive
     * tie-breaking for Latin and exact code-unit fallback for total ordering.
     */
    val categorySortComparator: Comparator<String> = Comparator { a, b ->
        val normA = normalize(a)
        val normB = normalize(b)
        val scriptCmp = detectScript(normA).sortOrder.compareTo(detectScript(normB).sortOrder)
        if (scriptCmp != 0) return@Comparator scriptCmp

        val lowerCmp = normA.lowercase(Locale.ROOT).compareTo(normB.lowercase(Locale.ROOT))
        if (lowerCmp != 0) lowerCmp else normA.compareTo(normB)
    }

    /** Returns a new list sorted using [categorySortComparator]. */
    fun sortCategories(items: Iterable<String>): List<String> =
        items.sortedWith(categorySortComparator)
}
