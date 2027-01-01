package com.vghost.dairysathiapp.core.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class UnicodeNormalizerTest {

    @Test
    fun sortCategories_mixedList_gujaratiThenDevanagariThenLatin() {
        val input = listOf("Feed", "ખાણ", "चारा", "Alpha")
        val sorted = UnicodeNormalizer.sortCategories(input)
        assertEquals(listOf("ખાણ", "चारा", "Alpha", "Feed"), sorted)
        sorted.forEach { item ->
            assertTrue("Expected NFC form for $item", Normalizer.isNormalized(item, Normalizer.Form.NFC))
        }
    }

    @Test
    fun normalize_nfcComposition_whitespaceCollapse_andZwjStripping() {
        // Decomposed Latin "e" + combining acute accent -> composed "é"
        val decomposed = "  Ca\u0065\u0301\u200D   fee\t\nname  "
        val normalized = UnicodeNormalizer.normalize(decomposed)
        assertEquals("Ca\u00E9 fee name", normalized)
        assertTrue(Normalizer.isNormalized(normalized, Normalizer.Form.NFC))
        assertFalse(normalized.contains('\u200D'))
    }

    @Test
    fun normalize_preservesZwnj_andHandlesEmpty() {
        assertEquals("", UnicodeNormalizer.normalize(""))
        assertEquals("", UnicodeNormalizer.normalize("   \t\u200D  "))
        val withZwnj = "ખા\u200Cણ"
        assertEquals(withZwnj, UnicodeNormalizer.normalize(withZwnj))
    }

    @Test
    fun normalize_stripsZwjBeforeNfcComposition() {
        val input = "e\u200D\u0301"
        assertEquals("\u00E9", UnicodeNormalizer.normalize(input))
    }

    @Test
    fun detectScript_identifiesPrimaryScriptsAndSkipsLeadingDigits() {
        assertEquals(ScriptGroup.GUJARATI, UnicodeNormalizer.detectScript("ખાણ"))
        assertEquals(ScriptGroup.GUJARATI, UnicodeNormalizer.detectScript("1. ખાણ"))
        assertEquals(ScriptGroup.DEVANAGARI, UnicodeNormalizer.detectScript("  चारा"))
        assertEquals(ScriptGroup.LATIN, UnicodeNormalizer.detectScript("Feed"))
        assertEquals(ScriptGroup.LATIN, UnicodeNormalizer.detectScript("Café"))
        assertEquals(ScriptGroup.OTHER, UnicodeNormalizer.detectScript("12345"))
        assertEquals(ScriptGroup.OTHER, UnicodeNormalizer.detectScript(""))
    }

    @Test
    fun containsHelpers_matchGujaratiAndDevanagariRanges() {
        assertTrue(UnicodeNormalizer.containsGujarati("Feed ખાણ"))
        assertFalse(UnicodeNormalizer.containsGujarati("Feed चारा"))
        assertTrue(UnicodeNormalizer.containsDevanagari("Feed चारा"))
        assertFalse(UnicodeNormalizer.containsDevanagari("Feed ખાણ"))
    }

    @Test
    fun sortCategories_caseInsensitiveLatinAndOtherLast() {
        val input = listOf("999", "banana", "Apple", "चारा", "ખાણ", "alpha")
        val sorted = UnicodeNormalizer.sortCategories(input)
        assertEquals(listOf("ખાણ", "चारा", "alpha", "Apple", "banana", "999"), sorted)
    }

    @Test
    fun sortCategories_normalizesDecomposedEntriesEquivalently() {
        val nfd = Normalizer.normalize("ખાણ", Normalizer.Form.NFD)
        val nfc = Normalizer.normalize("ખાણ", Normalizer.Form.NFC)
        assertEquals(0, UnicodeNormalizer.categorySortComparator.compare(nfd, nfc))
        assertEquals(0, UnicodeNormalizer.categorySortComparator.compare("  ખા\u200Dણ  ", nfc))
    }
}
