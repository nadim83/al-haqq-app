package com.example.data.search

object NumberSearchHelper {
    private const val BENGALI_DIGITS = "০১২৩৪৫৬৭৮৯"

    fun toAscii(input: String): String =
        input.map { ch ->
            val idx = BENGALI_DIGITS.indexOf(ch)
            if (idx >= 0) ('0' + idx) else ch
        }.joinToString("")

    fun toBengali(value: Int): String {
        return value.toString().map { ch ->
            if (ch in '0'..'9') BENGALI_DIGITS[ch - '0'] else ch
        }.joinToString("")
    }

    fun toBengali(input: String): String {
        return input.map { ch ->
            if (ch in '0'..'9') BENGALI_DIGITS[ch - '0'] else ch
        }.joinToString("")
    }

    /**
     * Extracts an exact single number from queries like "১", "1", "হাদীস ১", "হাদিস নং ১০", "surah 2", "ayat 255"
     */
    fun extractSingleNumber(query: String): Int? {
        val ascii = toAscii(query)
        val match = Regex("\\d+").find(ascii) ?: return null
        return match.value.toIntOrNull()
    }

    /**
     * Extracts chapter and verse/shloka numbers if present
     * e.g. "২:২৫৫" -> Pair(2, 255), "4:7" -> Pair(4, 7), "অধ্যায় ২ শ্লোক ৪" -> Pair(2, 4), "যোহন ৩:১৬" -> Pair(3, 16)
     */
    fun extractChapterAndVerse(query: String): Pair<Int?, Int?> {
        val ascii = toAscii(query)
        // Check pattern like "2:255" or "4:7" or "2/255"
        val colonMatch = Regex("(\\d+)\\s*[:/.-]\\s*(\\d+)").find(ascii)
        if (colonMatch != null) {
            val ch = colonMatch.groupValues[1].toIntOrNull()
            val v = colonMatch.groupValues[2].toIntOrNull()
            return Pair(ch, v)
        }

        val chMatch = Regex("(?:অধ্যায়|অধ্যায়|chapter|ch|surah|সূরা|সুরা|পর্ব|কাণ্ড)\\s*(\\d+)", RegexOption.IGNORE_CASE).find(ascii)
        val vMatch = Regex("(?:আয়াত|আয়াত|শ্লোক|verse|ayah|নং|নম্বর|v|রূকূ|রুকু)\\s*(\\d+)", RegexOption.IGNORE_CASE).find(ascii)

        val ch = chMatch?.groupValues?.get(1)?.toIntOrNull()
        val v = vMatch?.groupValues?.get(1)?.toIntOrNull()

        if (ch != null || v != null) {
            return Pair(ch, v)
        }

        val single = extractSingleNumber(query)
        return Pair(single, null)
    }

    /**
     * Returns true if two reference strings or numbers match (comparing in normalized ASCII digits)
     */
    fun matchesNumber(source: String, targetNum: Int): Boolean {
        val asciiSource = toAscii(source)
        val targetStr = targetNum.toString()
        if (asciiSource == targetStr) return true
        val words = asciiSource.split(Regex("[^0-9]")).filter { it.isNotBlank() }
        return words.any { it == targetStr }
    }
}
