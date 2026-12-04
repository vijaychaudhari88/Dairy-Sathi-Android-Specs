package com.vghost.dairysathiapp.domain.rules

import kotlin.math.abs
import kotlin.math.min

interface PhoneticSearchMatcher {
    fun buildPhoneticTokens(name: String, tagNumber: String?, previousTags: List<String>, breed: String): String
    fun transliterateLatinToIndicKeys(latinQuery: String): List<String>
    fun boundedLevenshteinDistance(a: String, b: String, maxDistance: Int): Int?
}

class DefaultPhoneticSearchMatcher : PhoneticSearchMatcher {
    private val indicToLatinMap = mapOf(
        // Gujarati consonants & vowels
        'ક' to "k", 'ખ' to "kh", 'ગ' to "g", 'ઘ' to "gh", 'ચ' to "ch", 'છ' to "chh",
        'જ' to "j", 'ઝ' to "jh", 'ટ' to "t", 'ઠ' to "th", 'ડ' to "d", 'ઢ' to "dh",
        'ણ' to "n", 'ત' to "t", 'થ' to "th", 'દ' to "d", 'ધ' to "dh", 'ન' to "n",
        'પ' to "p", 'ફ' to "ph", 'બ' to "b", 'ભ' to "bh", 'મ' to "m", 'ય' to "y",
        'ર' to "r", 'લ' to "l", 'વ' to "v", 'શ' to "sh", 'ષ' to "sh", 'સ' to "s", 'હ' to "h",
        'અ' to "a", 'આ' to "a", 'ઇ' to "i", 'ઈ' to "i", 'ઉ' to "u", 'ઊ' to "u",
        'એ' to "e", 'ઐ' to "ai", 'ઓ' to "o", 'ઔ' to "au",
        'ા' to "a", 'િ' to "i", 'ી' to "i", 'ુ' to "u", 'ૂ' to "u",
        'ે' to "e", 'ૈ' to "ai", 'ો' to "o", 'ૌ' to "au", 'ં' to "n",
        // Devanagari consonants & vowels
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'च' to "ch", 'छ' to "chh",
        'ज' to "j", 'झ' to "jh", 'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh",
        'ण' to "n", 'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
        'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m", 'य' to "y",
        'र' to "r", 'ल' to "l", 'व' to "v", 'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h",
        'अ' to "a", 'आ' to "a", 'इ' to "i", 'ई' to "i", 'उ' to "u", 'ऊ' to "u",
        'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
        'ा' to "a", 'ि' to "i", 'ी' to "i", 'ु' to "u", 'ू' to "u",
        'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au", 'ं' to "n"
    )

    private val latinToGu = mapOf(
        "k" to "ક", "g" to "ગ", "c" to "ચ", "j" to "જ", "t" to "ત", "d" to "દ",
        "n" to "ન", "p" to "પ", "b" to "બ", "m" to "મ", "y" to "ય", "r" to "ર",
        "l" to "લ", "v" to "વ", "s" to "સ", "h" to "હ", "a" to "અ"
    )

    private val latinToHi = mapOf(
        "k" to "क", "g" to "ग", "c" to "च", "j" to "ज", "t" to "त", "d" to "द",
        "n" to "न", "p" to "प", "b" to "ब", "m" to "म", "y" to "य", "r" to "र",
        "l" to "ल", "v" to "व", "s" to "स", "h" to "ह", "a" to "अ"
    )

    override fun buildPhoneticTokens(
        name: String,
        tagNumber: String?,
        previousTags: List<String>,
        breed: String
    ): String {
        val parts = buildList {
            add(name.trim().lowercase())
            add(toLatinSkeleton(name))
            tagNumber?.trim()?.lowercase()?.let { add(it) }
            previousTags.forEach { add(it.trim().lowercase()) }
            add(breed.trim().lowercase())
        }.filter { it.isNotEmpty() }.distinct()
        return parts.joinToString(" ")
    }

    private fun toLatinSkeleton(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text.lowercase()) {
            val mapped = indicToLatinMap[ch]
            when {
                mapped != null -> sb.append(mapped)
                ch.isLetterOrDigit() -> sb.append(ch)
                ch == ' ' || ch == '-' -> sb.append(' ')
            }
        }
        return sb.toString().trim()
    }

    override fun transliterateLatinToIndicKeys(latinQuery: String): List<String> {
        val clean = latinQuery.trim().lowercase()
        if (clean.isEmpty()) return emptyList()
        val gu = StringBuilder()
        val hi = StringBuilder()
        for (ch in clean) {
            val key = ch.toString()
            latinToGu[key]?.let { gu.append(it) }
            latinToHi[key]?.let { hi.append(it) }
        }
        return listOf(gu.toString(), hi.toString()).filter { it.isNotEmpty() }.distinct()
    }

    override fun boundedLevenshteinDistance(a: String, b: String, maxDistance: Int): Int? {
        if (abs(a.length - b.length) > maxDistance) return null
        if (a == b) return 0
        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            var rowMin = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                val d = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
                curr[j] = d
                if (d < rowMin) rowMin = d
            }
            if (rowMin > maxDistance) return null
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length].takeIf { it <= maxDistance }
    }
}
