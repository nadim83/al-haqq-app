package com.example.data.scriptures

import com.example.data.search.BanglishSearchHelper
import com.example.data.search.NumberSearchHelper

data class ResolvedScriptureRef(
    val bookIds: List<String>,
    val displayBookBn: String,
    val religionBn: String,
    val chapter: Int,
    val verse: Int?
)

data class PreloadedScriptureEntry(
    val bookIds: List<String>,
    val religionBn: String,
    val scriptureNameBn: String,
    val chapter: Int,
    val verse: Int,
    val verseRefBn: String,
    val originalOrEnglish: String,
    val banglaTranslation: String,
    val explanationBn: String,
    val islamComparisonBn: String,
    val topicKeywords: String
)

object ScriptureReferenceResolver {

    // Complete 39-book sister mappings so downloading the 1-pass bulk Bible (66 books, 1,189 chapters)
    // automatically makes ALL 39 Jewish Tanakh books offline in Bengali + English instantly!
    private val otTanakhPairs: List<Pair<String, String>> = listOf(
        "bible_genesis" to "j_genesis",
        "bible_exodus" to "j_exodus",
        "bible_leviticus" to "j_leviticus",
        "bible_numbers" to "j_numbers",
        "bible_deuteronomy" to "j_deuteronomy",
        "bible_joshua" to "j_joshua",
        "bible_judges" to "j_judges",
        "bible_1samuel" to "j_1_samuel",
        "bible_2samuel" to "j_2_samuel",
        "bible_1kings" to "j_1_kings",
        "bible_2kings" to "j_2_kings",
        "bible_isaiah" to "j_isaiah",
        "bible_jeremiah" to "j_jeremiah",
        "bible_ezekiel" to "j_ezekiel",
        "bible_hosea" to "j_hosea",
        "bible_joel" to "j_joel",
        "bible_amos" to "j_amos",
        "bible_obadiah" to "j_obadiah",
        "bible_jonah" to "j_jonah",
        "bible_micah" to "j_micah",
        "bible_nahum" to "j_nahum",
        "bible_habakkuk" to "j_habakkuk",
        "bible_zephaniah" to "j_zephaniah",
        "bible_haggai" to "j_haggai",
        "bible_zechariah" to "j_zechariah",
        "bible_malachi" to "j_malachi",
        "bible_psalms" to "j_psalms",
        "bible_proverbs" to "j_proverbs",
        "bible_job" to "j_job",
        "bible_songofsolomon" to "j_song",
        "bible_ruth" to "j_ruth",
        "bible_lamentations" to "j_lamentations",
        "bible_ecclesiastes" to "j_ecclesiastes",
        "bible_esther" to "j_esther",
        "bible_daniel" to "j_daniel",
        "bible_ezra" to "j_ezra",
        "bible_nehemiah" to "j_nehemiah",
        "bible_1chronicles" to "j_1_chronicles",
        "bible_2chronicles" to "j_2_chronicles"
    )

    private val sisterBookMap: Map<String, List<String>> = buildMap {
        for ((bibleId, tanakhId) in otTanakhPairs) {
            put(bibleId, listOf(tanakhId))
            put(tanakhId, listOf(bibleId))
        }
    }

    fun bookIdsWithSisters(bookId: String): List<String> =
        listOf(bookId) + sisterBookMap[bookId].orEmpty()

    private data class BookAlias(
        val aliases: List<String>,
        val bookIds: List<String>,
        val displayBn: String,
        val religionBn: String
    )

    private val bookAliases: List<BookAlias> = listOf(
        BookAlias(listOf("exodus", "exod", "exo", "shemot", "যাত্রাপুস্তক", "শেমুত", "শেমোত", "jatrapustok"), listOf("bible_exodus", "j_exodus"), "যাত্রাপুস্তক (Exodus)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("genesis", "gen", "bereishit", "আদিপুস্তক", "বারেশিত", "adipustok"), listOf("bible_genesis", "j_genesis"), "আদিপুস্তক (Genesis)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("leviticus", "lev", "vayikra", "লেবীয়", "লেবীয়", "ভাইক্রা"), listOf("bible_leviticus", "j_leviticus"), "লেবীয় পুস্তক (Leviticus)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("numbers", "num", "bamidbar", "গণনাপুস্তক", "বামিদবার"), listOf("bible_numbers", "j_numbers"), "গণনাপুস্তক (Numbers)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("deuteronomy", "deut", "deu", "devarim", "দ্বিতীয় বিবরণ", "দ্বিতীয় বিবরণ", "দেবারিম"), listOf("bible_deuteronomy", "j_deuteronomy"), "দ্বিতীয় বিবরণ (Deuteronomy)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("psalms", "psalm", "ps", "tehillim", "গীতসংহিতা", "যবুর", "জবুর"), listOf("bible_psalms", "j_psalms"), "গীতসংহিতা (Psalms)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("proverbs", "prov", "mishlei", "হিতোপদেশ"), listOf("bible_proverbs", "j_proverbs"), "হিতোপদেশ (Proverbs)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("isaiah", "isa", "yeshayahu", "যিশাইয়", "যিশাইয়"), listOf("bible_isaiah", "j_isaiah"), "যিশাইয় (Isaiah)", "খ্রিস্ট ও ইহুদিধর্ম"),
        BookAlias(listOf("matthew", "matt", "mat", "মথি"), listOf("bible_matthew"), "মথি (Matthew)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("mark", "mrk", "মার্ক"), listOf("bible_mark"), "মার্ক (Mark)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("luke", "luk", "লূক", "লুক"), listOf("bible_luke"), "লূক (Luke)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("john", "jhn", "যোহন"), listOf("bible_john"), "যোহন (John)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("acts", "প্রেরিত"), listOf("bible_acts"), "প্রেরিতদের কার্যবিবরণী (Acts)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("romans", "rom", "রোমীয়", "রোমীয়"), listOf("bible_romans"), "রোমীয় (Romans)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("1 corinthians", "1cor", "১ করিন্থীয়", "১ করিন্থীয়"), listOf("bible_1corinthians"), "১ করিন্থীয়", "খ্রিস্টধর্ম"),
        BookAlias(listOf("ephesians", "eph", "ইফিষীয়", "ইফিষীয়"), listOf("bible_ephesians"), "ইফিষীয় (Ephesians)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("james", "jas", "যাকোব"), listOf("bible_james"), "যাকোব (James)", "খ্রিস্টধর্ম"),
        BookAlias(listOf("bhagavad gita", "gita", "geeta", "bg", "গীতা", "ভগবদ্গীতা", "শ্রীমদ্ভগবদ্গীতা"), listOf("bhagavad_gita"), "শ্রীমদ্ভগবদ্গীতা", "হিন্দুধর্ম"),
        BookAlias(listOf("dhammapada", "dhp", "ধম্মপদ"), listOf("dhammapada"), "ধম্মপদ (Dhammapada)", "বৌদ্ধধর্ম")
    )

    fun resolveFromQuery(rawQuery: String): ResolvedScriptureRef? {
        val low = NumberSearchHelper.toAscii(rawQuery).trim().lowercase()
        if (low.isEmpty()) return null

        val matchedBook = bookAliases.firstOrNull { alias ->
            alias.aliases.any { a -> low.contains(a.lowercase()) }
        } ?: return null

        val (ch, v) = NumberSearchHelper.extractChapterAndVerse(rawQuery)
        if (ch == null) return null

        return ResolvedScriptureRef(
            bookIds = matchedBook.bookIds,
            displayBookBn = matchedBook.displayBn,
            religionBn = matchedBook.religionBn,
            chapter = ch,
            verse = v
        )
    }

    /**
     * Strict exact chapter+verse matcher that handles `:`, `.`, `-`, Bengali digits,
     * and avoids substring false positives (e.g., 22:25 will NOT match 22:250 or 122:25).
     */
    fun matchesExactChapterVerse(verseRef: String, chapter: Int, verse: Int): Boolean {
        val ascii = NumberSearchHelper.toAscii(verseRef)
        val pattern = Regex("(?<!\\d)$chapter\\s*[:.\\-]\\s*$verse(?!\\d)")
        return pattern.containsMatchIn(ascii)
    }

    fun matchesChapterOnly(verseRef: String, chapterTitleBn: String, chapter: Int): Boolean {
        val refAscii = NumberSearchHelper.toAscii(verseRef)
        val titleAscii = NumberSearchHelper.toAscii(chapterTitleBn)
        val pairPattern = Regex("(?<!\\d)$chapter\\s*[:.\\-]\\s*\\d+")
        if (pairPattern.containsMatchIn(refAscii)) return true
        return NumberSearchHelper.matchesNumber(titleAscii, chapter)
    }

    /**
     * High-demand authentic cross-religion verses bundled offline so reference & topic search
     * ALWAYS succeeds even before a specific chapter is downloaded from the API.
     */
    val preloadedKeyVerses: List<PreloadedScriptureEntry> = listOf(
        PreloadedScriptureEntry(
            bookIds = listOf("bible_exodus", "j_exodus"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "যাত্রাপুস্তক (Exodus) • তাওরাত/বাইবেল",
            chapter = 22,
            verse = 25,
            verseRefBn = "যাত্রাপুস্তক (Exodus) 22:25",
            originalOrEnglish = "If you lend money to any of my people with you who is poor, you shall not be to him as a creditor; neither shall you charge him interest.",
            banglaTranslation = "তুমি যদি আমার লোকদের মধ্যে কোনো দরিদ্রকে টাকা ধার দাও, তবে তার প্রতি মহাজনের (সুদখোরের) মতো আচরণ করবে না এবং তার কাছ থেকে কোনো সুদ (Interest/Usury) নেবে না।",
            explanationBn = "তাওরাত ও বাইবেলের এই সুস্পষ্ট বিধানে অসহায় ও দরিদ্র মানুষকে ঋণ দিয়ে সুদ আদায় করা কঠোরভাবে নিষিদ্ধ করা হয়েছে।",
            islamComparisonBn = "পবিত্র কুরআনেও সুদ (রিবা) সম্পূর্ণ হারাম করা হয়েছে (সূরা আল-বাকারা ২:২৭৫–২৭৯) এবং ঋণগ্রস্তকে অবকাশ ও ক্ষমার নির্দেশ দেওয়া হয়েছে (২:২৮০)।",
            topicKeywords = "sud riba interest usury loan lend debt poor সুদ ঋণ দরিদ্র গরিব মহাজন exodus 22:25"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_leviticus", "j_leviticus"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "লেবীয় পুস্তক (Leviticus) • তাওরাত/বাইবেল",
            chapter = 25,
            verse = 37,
            verseRefBn = "লেবীয় পুস্তক (Leviticus) 25:37",
            originalOrEnglish = "You shall not lend him your money at interest, nor lend him your food at a profit.",
            banglaTranslation = "তুমি তাকে সুদে টাকা ধার দেবে না এবং অতিরিক্ত লাভের আশায় খাদ্যও ধার দেবে না।",
            explanationBn = "বাইবেলের ওল্ড টেস্টামেন্টে আর্থিক ও খাদ্য ঋণে সুদ বা শোষণ সম্পূর্ণরূপে নিষিদ্ধ।",
            islamComparisonBn = "কুরআন (৩:১৩০ ও ২:২৭৫) এবং সহীহ হাদীসে সুদ গ্রহণ ও প্রদানকারী উভয়কেই নিষিদ্ধ করা হয়েছে।",
            topicKeywords = "sud riba interest usury loan food সুদ ঋণ খাদ্য leviticus 25:37"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_deuteronomy", "j_deuteronomy"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "দ্বিতীয় বিবরণ (Deuteronomy) • তাওরাত/বাইবেল",
            chapter = 23,
            verse = 19,
            verseRefBn = "দ্বিতীয় বিবরণ (Deuteronomy) 23:19",
            originalOrEnglish = "You shall not lend on interest to your brother; interest of money, interest of food, interest of anything that is lent on interest.",
            banglaTranslation = "তোমার ভাইকে সুদে ঋণ দেবে না—তা টাকার সুদ হোক, খাদ্যের সুদ হোক বা সুদে ধার দেওয়া যেকোনো জিনিসেরই সুদ হোক।",
            explanationBn = "অর্থ, খাদ্য বা যেকোনো সম্পদে সুদ নেওয়া তাওরাত অনুযায়ী স্পষ্ট নিষেধ।",
            islamComparisonBn = "ইসলামেও যেকোনো ধরনের রিবা (রিবা আল-ফাদল ও রিবা আন-নাসিয়াহ) সম্পূর্ণ হারাম।",
            topicKeywords = "sud riba interest usury loan সুদ ঋণ deuteronomy 23:19"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_deuteronomy", "j_deuteronomy"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "দ্বিতীয় বিবরণ (Deuteronomy) • তাওরাত/বাইবেল",
            chapter = 6,
            verse = 4,
            verseRefBn = "দ্বিতীয় বিবরণ (Deuteronomy) 6:4",
            originalOrEnglish = "שְׁמַע יִשְׂרָאֵל יְהוָה אֱלֹהֵינוּ יְהוָה אֶחָד — Hear, Israel: Yahweh is our God. Yahweh is one.",
            banglaTranslation = "হে ইসরায়েল, শোনো! আমাদের ঈশ্বর প্রভু এক ও অদ্বিতীয় প্রভু।",
            explanationBn = "ইহুদি ও খ্রিস্টীয় উভয় ধর্মেই স্রষ্টার চূড়ান্ত একত্ববাদের (শেমা) সবচেয়ে মৌলিক বাণী।",
            islamComparisonBn = "পবিত্র কুরআনের সূরা আল-ইখলাস (১১২:১)-এ একই চূড়ান্ত তাওহীদ ঘোষিত: 'কুল হুওয়াল্লাহু আহাদ'।",
            topicKeywords = "tawhid god one oneness monotheism তাওহীদ একত্ববাদ আল্লাহ ঈশ্বর deuteronomy 6:4"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_deuteronomy", "j_deuteronomy"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "দ্বিতীয় বিবরণ (Deuteronomy) • তাওরাত/বাইবেল",
            chapter = 18,
            verse = 18,
            verseRefBn = "দ্বিতীয় বিবরণ (Deuteronomy) 18:18",
            originalOrEnglish = "I will raise them up a prophet from among their brothers, like you. I will put my words in his mouth, and he shall speak to them all that I shall command him.",
            banglaTranslation = "আমি তাদের ভাইদের মধ্য থেকে তোমার (মূসার) মতো একজন নবী উত্থাপন করব; আমি তাঁর মুখে আমার বাণী দেব এবং আমি তাঁকে যা আদেশ করব তা-ই তিনি তাদের বলবেন।",
            explanationBn = "মূসা (আ.)-এর মতো একজন আগমনকারী নবীর প্রতিশ্রুতি, যিনি সরাসরি স্রষ্টার ওহী প্রচার করবেন।",
            islamComparisonBn = "ইসলামী গবেষকগণ এই ভবিষ্যদ্বাণীতে হযরত মুহাম্মদ (সা.)-এর সাথে বহু সাদৃশ্য উল্লেখ করেন (সূরা নাজম ৫৩:৩–৪)।",
            topicKeywords = "prophet muhammad moses musa prophecy নবী মুহাম্মদ মূসা ভবিষ্যদ্বাণী deuteronomy 18:18"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_leviticus", "j_leviticus"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "লেবীয় পুস্তক (Leviticus) • তাওরাত/বাইবেল",
            chapter = 11,
            verse = 7,
            verseRefBn = "লেবীয় পুস্তক (Leviticus) 11:7-8",
            originalOrEnglish = "The pig, because he has a split hoof, and is cloven-footed, but doesn’t chew the cud, he is unclean to you. You shall not eat of their meat.",
            banglaTranslation = "শূকর—কারণ তার খুর চেরা হলেও সে জাবর কাটে না; তা তোমাদের জন্য অশুচি। তোমরা এর মাংস খাবে না এবং এর মৃতদেহ স্পর্শ করবে না।",
            explanationBn = "বাইবেলের ওল্ড টেস্টামেন্টে শূকরের মাংস স্পষ্টভাবে নিষিদ্ধ (অপবিত্র) ঘোষিত।",
            islamComparisonBn = "পবিত্র কুরআনেও শূকরের মাংস হারাম করা হয়েছে (সূরা আল-বাকারা ২:১৭৩, আল-মায়িদাহ ৫:৩)।",
            topicKeywords = "pork pig swine halal haram food শূকর হারাম হালাল খাদ্য মাংস leviticus 11:7"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_exodus", "j_exodus"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "যাত্রাপুস্তক (Exodus) • দশ আজ্ঞা",
            chapter = 20,
            verse = 3,
            verseRefBn = "যাত্রাপুস্তক (Exodus) 20:3-5",
            originalOrEnglish = "You shall have no other gods before me. You shall not make for yourselves an idol... You shall not bow yourself down to them.",
            banglaTranslation = "আমার সামনে তোমার অন্য কোনো দেবতা থাকবে না। কোনো মূর্তি বা প্রতিমা তৈরি করবে না এবং তাদের সামনে নত বা উপাসনা করবে না।",
            explanationBn = "দশ আজ্ঞার প্রথম ও দ্বিতীয় আজ্ঞায় এক স্রষ্টার উপাসনা ও মূর্তিপূজা নিষিদ্ধ করা হয়েছে।",
            islamComparisonBn = "ইসলামের মূল ভিত্তিও তাওহীদ এবং শির্ক ও মূর্তিপূজার সম্পূর্ণ বর্জন (সূরা নিসা ৪:৪৮)।",
            topicKeywords = "shirk idol god tawhid monotheism শির্ক মূর্তি তাওহীদ দশ আজ্ঞা exodus 20:3"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_exodus", "j_exodus"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "যাত্রাপুস্তক (Exodus) • দশ আজ্ঞা",
            chapter = 20,
            verse = 12,
            verseRefBn = "যাত্রাপুস্তক (Exodus) 20:12",
            originalOrEnglish = "Honor your father and your mother, that your days may be long in the land which Yahweh your God gives you.",
            banglaTranslation = "তোমার পিতা ও মাতাকে সম্মান করো, যাতে তোমার ঈশ্বর প্রভু তোমাকে যে দেশ দিয়েছেন সেখানে তোমার আয়ু দীর্ঘ হয়।",
            explanationBn = "দশ আজ্ঞার পঞ্চম আজ্ঞায় পিতা-মাতার সম্মান ও সেবাকে প্রধান নৈতিক দায়িত্ব হিসেবে ঘোষণা করা হয়েছে।",
            islamComparisonBn = "কুরআন (১৭:২৩)-এ আল্লাহর ইবাদতের পরপরই পিতা-মাতার প্রতি সদাচরণের নির্দেশ এসেছে।",
            topicKeywords = "parents father mother পিতা-মাতা মা বাবা মা-বাবা সম্মান exodus 20:12"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_exodus", "j_exodus"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "যাত্রাপুস্তক (Exodus) • দশ আজ্ঞা",
            chapter = 20,
            verse = 13,
            verseRefBn = "যাত্রাপুস্তক (Exodus) 20:13",
            originalOrEnglish = "You shall not murder.",
            banglaTranslation = "তুমি নরহত্যা (অন্যায় হত্যা) করবে না।",
            explanationBn = "মানুষের জীবনের পবিত্রতা রক্ষার মৌলিক আইন।",
            islamComparisonBn = "কুরআন (৫:৩২): যে অন্যায়ভাবে একজন মানুষকে হত্যা করল, সে যেন সমস্ত মানবজাতিকে হত্যা করল।",
            topicKeywords = "murder kill life হত্যা জীবন শান্তি exodus 20:13"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_proverbs", "j_proverbs"),
            religionBn = "খ্রিস্ট ও ইহুদিধর্ম",
            scriptureNameBn = "হিতোপদেশ (Proverbs)",
            chapter = 20,
            verse = 1,
            verseRefBn = "হিতোপদেশ (Proverbs) 20:1",
            originalOrEnglish = "Wine is a mocker and beer is a brawler. Whoever is led astray by them is not wise.",
            banglaTranslation = "মদ উপহাসকারী এবং সুরা কলহকারী; যে এদের দ্বারা বিপথগামী হয় সে জ্ঞানী নয়।",
            explanationBn = "মাদক ও নেশাজাতীয় পানীয় মানুষের বিবেক ও সামাজিক শৃঙ্খলা নষ্ট করে।",
            islamComparisonBn = "কুরআনেও (৫:৯০) মদ ও নেশাকে শয়তানের কাজ ও বর্জনীয় ঘোষণা করা হয়েছে।",
            topicKeywords = "alcohol wine beer drink haram মদ নেশা হারাম proverbs 20:1"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_john"),
            religionBn = "খ্রিস্টধর্ম",
            scriptureNameBn = "যোহন (John) • বাইবেল",
            chapter = 14,
            verse = 16,
            verseRefBn = "যোহন (John) 14:16",
            originalOrEnglish = "I will pray to the Father, and he will give you another Counselor, that he may be with you forever.",
            banglaTranslation = "আমি পিতার নিকট প্রার্থনা করব, এবং তিনি তোমাদের আরেকজন সাহায্যকারী (প্যারাক্লিট / প্রশংসিত) দেবেন, যেন তিনি চিরকাল তোমাদের সাথে থাকেন।",
            explanationBn = "যীশু (ঈসা আ.) তাঁর পরে আরেকজন সাহায্যকারীর (সত্যের আত্মা) আগমনের সুসংবাদ দিয়েছেন।",
            islamComparisonBn = "সূরা আস-সাফ (৬১:৬)-এ ঈসা (আ.) কর্তৃক 'আহমদ' নামক রাসূলের সুসংবাদের সাথে ইসলামী স্কলাররা এটি তুলনা করেন।",
            topicKeywords = "jesus isa prophet muhammad ahmad counselor ঈসা যীশু নবী মুহাম্মদ john 14:16"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bible_matthew"),
            religionBn = "খ্রিস্টধর্ম",
            scriptureNameBn = "মথি (Matthew) • বাইবেল",
            chapter = 5,
            verse = 17,
            verseRefBn = "মথি (Matthew) 5:17",
            originalOrEnglish = "Don’t think that I came to destroy the law or the prophets. I didn’t come to destroy, but to fulfill.",
            banglaTranslation = "মনে কোরো না যে আমি ব্যবস্থা (তাওরাত) বা নবীদের বাণী ধ্বংস করতে এসেছি; আমি ধ্বংস করতে নয়, বরং তা পূর্ণ করতে এসেছি।",
            explanationBn = "ঈসা (আ.) পূর্ববর্তী নবীদের মূল আইন ও শিক্ষা বাতিল করেননি বরং পূর্ণতা দিয়েছেন।",
            islamComparisonBn = "কুরআন (৩:৫০ ও ৫:৪৬)-এ বলা হয়েছে ঈসা (আ.) তাওরাতের সত্যায়নকারী ছিলেন।",
            topicKeywords = "jesus isa law torah prophets ঈসা যীশু আইন তাওরাত matthew 5:17"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bhagavad_gita"),
            religionBn = "হিন্দুধর্ম",
            scriptureNameBn = "শ্রীমদ্ভগবদ্গীতা",
            chapter = 2,
            verse = 47,
            verseRefBn = "ভগবদ্গীতা 2:47",
            originalOrEnglish = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन — You have a right to perform your prescribed duty, but you are not entitled to the fruits of action.",
            banglaTranslation = "কর্মেই তোমার অধিকার, কর্মফলে কখনো নয়। কর্মফলের প্রতি আসক্ত না হয়ে কর্তব্য করে যাও।",
            explanationBn = "নিঃস্বার্থভাবে ও ফলের অহংকারমুক্ত হয়ে দায়িত্ব পালন করার শিক্ষা।",
            islamComparisonBn = "ইসলামেও খাঁটি নিয়তে ইবাদত ও দায়িত্ব পালন করে ফলাফল আল্লাহর ওপর ন্যস্ত করার (তাওয়াক্কুল) শিক্ষা রয়েছে।",
            topicKeywords = "karma duty work patience gita কর্ম কর্তব্য ধৈর্য ফলাফল gita 2:47"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("bhagavad_gita"),
            religionBn = "হিন্দুধর্ম",
            scriptureNameBn = "শ্রীমদ্ভগবদ্গীতা",
            chapter = 4,
            verse = 7,
            verseRefBn = "ভগবদ্গীতা 4:7",
            originalOrEnglish = "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत — Whenever righteousness declines and unrighteousness rises, O Bharata, I restore righteousness.",
            banglaTranslation = "হে ভারত, যখনই ধর্মের (ন্যায়ের) গ্লানি হয় এবং অধর্ম বৃদ্ধি পায়, তখন আমি ন্যায় প্রতিষ্ঠা করি।",
            explanationBn = "পৃথিবীতে অন্যায় বেড়ে গেলে ন্যায় ও সত্য পুনঃপ্রতিষ্ঠার ঐশ্বরিক প্রতিশ্রুতি।",
            islamComparisonBn = "কুরআন (১৬:৩৬): আল্লাহ প্রত্যেক জাতির কাছে ন্যায় ও তাওহীদ প্রতিষ্ঠার জন্য রাসূল প্রেরণ করেছেন।",
            topicKeywords = "dharma justice truth gita ধর্ম ন্যায় সত্য gita 4:7"
        ),
        PreloadedScriptureEntry(
            bookIds = listOf("dhammapada"),
            religionBn = "বৌদ্ধধর্ম",
            scriptureNameBn = "ধম্মপদ (Dhammapada)",
            chapter = 1,
            verse = 5,
            verseRefBn = "ধম্মপদ গাথা 5",
            originalOrEnglish = "Na hi verena verāni, sammantīdha kudācanaṁ — Hatred is never appeased by hatred in this world; by love alone is hatred appeased.",
            banglaTranslation = "এই জগতে শত্রুতা দ্বারা শত্রুতা কখনো প্রশমিত হয় না; বরং মৈত্রী ও ভালোবাসা দ্বারাই শত্রুতা শান্ত হয়।",
            explanationBn = "হিংসা ও প্রতিশোধের বদলে ক্ষমা, দয়া ও শান্তির চিরন্তন বাণী।",
            islamComparisonBn = "কুরআন (৪১:৩৪): মন্দকে উত্তম দ্বারা প্রতিহত করো, তবে তোমার ও যার মধ্যে শত্রুতা আছে সে অন্তরঙ্গ বন্ধুর মতো হয়ে যাবে।",
            topicKeywords = "peace love forgive mercy hatred শান্তি ক্ষমা দয়া ভালোবাসা dhammapada 5"
        )
    )

    fun findPreloadedVerse(bookId: String, chapter: Int, verse: Int?): List<PreloadedScriptureEntry> {
        val familyIds = bookIdsWithSisters(bookId).toSet()
        return preloadedKeyVerses.filter { entry ->
            entry.bookIds.any { it in familyIds } &&
                entry.chapter == chapter &&
                (verse == null || entry.verse == verse)
        }
    }

    fun findPreloadedByTopic(query: String): List<PreloadedScriptureEntry> {
        val terms = BanglishSearchHelper.expandSearchTerms(query)
        return preloadedKeyVerses.filter { entry ->
            BanglishSearchHelper.matches(
                "${entry.topicKeywords} ${entry.verseRefBn} ${entry.banglaTranslation} ${entry.originalOrEnglish} ${entry.explanationBn}",
                terms
            )
        }
    }
}
