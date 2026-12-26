package com.example.data.scriptures

private fun hCh(bookId: String, num: Int, titleBn: String, note: String) =
    ScriptureChapter(id = "${bookId}_c$num", number = num, titleBn = titleBn, refRangeNote = note)

private fun hSeqChapters(
    bookId: String,
    count: Int,
    titlePrefix: String,
    refPrefix: String
): List<ScriptureChapter> = (1..count).map { num ->
    ScriptureChapter(
        id = "${bookId}_c$num",
        number = num,
        titleBn = "$titlePrefix $num",
        refRangeNote = "$refPrefix $num"
    )
}

object HinduScripturesCatalog {

    val gitaChaptersMeta: List<Pair<String, Int>> = listOf(
        "অর্জুন বিষাদ যোগ" to 47,
        "সাংখ্য যোগ" to 72,
        "কর্ম যোগ" to 43,
        "জ্ঞান কর্ম সন্ন্যাস যোগ" to 42,
        "কর্ম সন্ন্যাস যোগ" to 29,
        "ধ্যান যোগ (আত্মসংযম)" to 47,
        "জ্ঞান বিজ্ঞান যোগ" to 30,
        "অক্ষর ব্রহ্ম যোগ" to 28,
        "রাজবিদ্যা রাজগুহ্য যোগ" to 34,
        "বিভূতি যোগ" to 42,
        "বিশ্বরূপ দর্শন যোগ" to 55,
        "ভক্তি যোগ" to 20,
        "ক্ষেত্র ক্ষেত্রজ্ঞ বিভাগ যোগ" to 35,
        "গুণত্রয় বিভাগ যোগ" to 27,
        "পুরুষোত্তম যোগ" to 20,
        "দৈবাসুর সম্পদ বিভাগ যোগ" to 24,
        "শ্রদ্ধাত্রয় বিভাগ যোগ" to 28,
        "মোক্ষ সন্ন্যাস যোগ" to 78
    )

    private val ramayanaKandas = listOf(
        "বালকাণ্ড (৭৭ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ১",
        "অযোধ্যাকাণ্ড (১১৯ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ২",
        "অরণ্যকাণ্ড (৭৫ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ৩",
        "কিষ্কিন্ধ্যাকাণ্ড (৬৭ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ৪",
        "সুন্দরকাণ্ড (৬৮ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ৫",
        "যুদ্ধকাণ্ড (১২৮ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ৬",
        "উত্তরকাণ্ড (১১১ সর্গ)" to "বাল্মীকি রামায়ণ — কাণ্ড ৭"
    )

    private val mahabharataParvas = listOf(
        "আদি পর্ব", "সভা পর্ব", "বন পর্ব (অরণ্যক)", "বিরাট পর্ব", "উদ্যোগ পর্ব", "ভীষ্ম পর্ব (গীতাসহ)",
        "দ্রোণ পর্ব", "কর্ণ পর্ব", "শল্য পর্ব", "সৌপ্তিক পর্ব", "স্ত্রী পর্ব", "শান্তি পর্ব",
        "অনুশাসন পর্ব", "আশ্বমেধিক পর্ব", "আশ্রমবাসিক পর্ব", "মৌসল পর্ব", "মহাপ্রস্থানিক পর্ব", "স্বর্গারোহণ পর্ব"
    )

    val books: List<WorldScriptureBook> = listOf(
        // ==================== ৪টি বেদ ====================
        WorldScriptureBook(
            id = "rigveda",
            religion = WorldReligion.HINDUISM,
            nameBn = "ঋগ্বেদ (সম্পূর্ণ ১০ মণ্ডল)",
            originalName = "ऋग्वेद • Rigveda Samhita",
            searchKeywords = "rigveda veda rig bed hindu sanskrit mantra mandala sukta",
            languageBn = "বৈদিক সংস্কৃত",
            categoryBn = "শ্রুতি (বেদ ১/৪)",
            totalStructureBn = "১০টি মণ্ডল • ১,০২৮টি সূক্ত • ১০,৫৫২টি মন্ত্র",
            summaryBn = "সনাতন ধর্মের প্রাচীনতম বেদগ্রন্থের সম্পূর্ণ ১০টি মণ্ডল; এতে সৃষ্টিকর্তার একত্ববাদী স্তোত্র, নাসদীয় ও পুরুষ সূক্ত এবং ঋত-নীতিমালা বর্ণিত।",
            chapters = hSeqChapters("rigveda", 10, "মণ্ডল", "ঋগ্বেদ মণ্ডল")
        ),
        WorldScriptureBook(
            id = "yajurveda",
            religion = WorldReligion.HINDUISM,
            nameBn = "যজুর্বেদ (সম্পূর্ণ ৪০ অধ্যায়)",
            originalName = "यजुर्वेद • Yajurveda (Shukla & Krishna)",
            searchKeywords = "yajurveda yajur veda bed hindu shukla krishna adhyaya",
            languageBn = "বৈদিক সংস্কৃত",
            categoryBn = "শ্রুতি (বেদ ২/৪)",
            totalStructureBn = "শুক্ল ৪০ অধ্যায় + কৃষ্ণ যজুর্বেদ • ১,৯৭৫ মন্ত্র",
            summaryBn = "নিরাকার পরমেশ্বরের স্তুতি, উপাসনা, শান্তি প্রার্থনা এবং নৈতিক জীবনবিষয়ক সম্পূর্ণ ৪০টি অধ্যায় (৩২.৩ ন তস্য প্রতিমা অস্তি ও ৪০তম ঈশাবাস্য অধ্যায়সহ)।",
            chapters = hSeqChapters("yajurveda", 40, "অধ্যায়", "শুক্ল যজুর্বেদ অধ্যায়")
        ),
        WorldScriptureBook(
            id = "samaveda",
            religion = WorldReligion.HINDUISM,
            nameBn = "সামবেদ (সম্পূর্ণ ২১ অধ্যায়)",
            originalName = "सामवेद • Samaveda Samhita",
            searchKeywords = "samaveda sama veda bed hindu chant purvarchika uttararchika",
            languageBn = "বৈদিক সংস্কৃত",
            categoryBn = "শ্রুতি (বেদ ৩/৪)",
            totalStructureBn = "২১টি অধ্যায় (পূর্বার্চিক ও উত্তরার্চিক) • ১,৮৭৫ মন্ত্র",
            summaryBn = "সুর ও ছন্দে গীত স্তোত্রের সম্পূর্ণ সামবেদ সংহিতা; স্রষ্টার মহিমা, আত্মশুদ্ধি ও কল্যাণকামিতার বাণী সংকলিত।",
            chapters = hSeqChapters("samaveda", 21, "অধ্যায়", "সামবেদ প্রপাঠক/অধ্যায়")
        ),
        WorldScriptureBook(
            id = "atharvaveda",
            religion = WorldReligion.HINDUISM,
            nameBn = "অথর্ববেদ (সম্পূর্ণ ২০ কাণ্ড)",
            originalName = "अथर्ववेद • Atharvaveda Samhita",
            searchKeywords = "atharvaveda atharva veda bed hindu kanda kuntap",
            languageBn = "বৈদিক সংস্কৃত",
            categoryBn = "শ্রুতি (বেদ ৪/৪)",
            totalStructureBn = "২০টি কাণ্ড • ৭৩০টি সূক্ত • ৫,৯৭৭টি মন্ত্র",
            summaryBn = "জীবনদর্শন, শান্তি, ভ্রাতৃত্ব, সৃষ্টিতত্ত্ব, পৃথ্বী সূক্ত ও কুন্তাপ সূক্তসহ সম্পূর্ণ ২০টি কাণ্ডের অথর্ববেদ সংকলন।",
            chapters = hSeqChapters("atharvaveda", 20, "কাণ্ড", "অথর্ববেদ কাণ্ড")
        ),

        // ==================== ভগবদ্গীতা (১৮ অধ্যায়, ৭০০ শ্লোক) ====================
        WorldScriptureBook(
            id = "bhagavad_gita",
            religion = WorldReligion.HINDUISM,
            nameBn = "শ্রীমদ্ভগবদ্গীতা (সকল ১৮ অধ্যায়)",
            originalName = "श्रीमद्भगवद्गीता • Bhagavad Gita",
            searchKeywords = "gita bhagavad krishna arjuna hindu dharma karma adhyaya",
            languageBn = "সংস্কৃত",
            categoryBn = "স্মৃতি / প্রস্থানত্রয়ী",
            totalStructureBn = "১৮টি অধ্যায় • সম্পূর্ণ ৭০০টি শ্লোক",
            summaryBn = "১ম থেকে ১৮শ অধ্যায় পর্যন্ত প্রতিটি অধ্যায়ের সব শ্লোক ধারাবাহিকভাবে বাংলা অর্থ, ব্যাখ্যা ও ইসলামিক তুলনাসহ পড়ুন।",
            chapters = gitaChaptersMeta.mapIndexed { idx, (name, verses) ->
                hCh("bhagavad_gita", idx + 1, "অধ্যায় ${idx + 1}: $name", "গীতা ${idx + 1}.১–$verses ($verses শ্লোক)")
            }
        ),

        // ==================== প্রধান উপনিষদসমূহ (আলাদা গ্রন্থ হিসেবে) ====================
        WorldScriptureBook(
            id = "isha_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "ঈশোপনিষদ",
            originalName = "ईशोपनिषद् • Isha Upanishad",
            searchKeywords = "isha ishavasya upanishad vedanta hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (১/১৩)",
            totalStructureBn = "১৮টি মন্ত্র",
            summaryBn = "যজুর্বেদের ৪০তম অধ্যায়; এক ঈশ্বরের সর্বব্যাপিতা, কর্ম ও বৈরাগ্যের সমন্বয়ের বাণী।",
            chapters = listOf(hCh("isha_upanishad", 1, "সম্পূর্ণ ঈশোপনিষদ (মন্ত্র ১–১৮)", "ঈশ ১–১৮"))
        ),
        WorldScriptureBook(
            id = "kena_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "কেনোপনিষদ",
            originalName = "केनोपनिषद् • Kena Upanishad",
            searchKeywords = "kena upanishad samaveda vedanta hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (২/১৩)",
            totalStructureBn = "৪টি খণ্ড • ৩৫টি মন্ত্র",
            summaryBn = "ইন্দ্রিয় ও মনের পেছনের অসীম চেতনা ও ব্রহ্মের অচিন্তনীয় শক্তির আলোচনা।",
            chapters = hSeqChapters("kena_upanishad", 4, "খণ্ড", "কেন উপনিষদ খণ্ড")
        ),
        WorldScriptureBook(
            id = "katha_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "কঠোপনিষদ",
            originalName = "कठोपनिषद् • Katha Upanishad",
            searchKeywords = "katha nachiketa yama upanishad hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৩/১৩)",
            totalStructureBn = "২ অধ্যায় × ৩ বল্লী = ৬টি বল্লী",
            summaryBn = "নচিকেতা ও যমরাদের বিখ্যাত সংলাপ—মৃত্যুর পরের জীবন, আত্মা ও পরম সত্য।",
            chapters = hSeqChapters("katha_upanishad", 6, "বল্লী", "কঠ উপনিষদ বল্লী")
        ),
        WorldScriptureBook(
            id = "prashna_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "প্রশ্নোপনিষদ",
            originalName = "प्रश्नोपनिषद् • Prashna Upanishad",
            searchKeywords = "prashna upanishad atharvaveda hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৪/১৩)",
            totalStructureBn = "৬টি প্রশ্ন (অধ্যায়)",
            summaryBn = "সৃষ্টি, প্রাণ, মন, স্বপ্ন, ধ্যান ও পরমাত্মা বিষয়ে ৬টি মৌলিক প্রশ্ন ও উত্তর।",
            chapters = hSeqChapters("prashna_upanishad", 6, "প্রশ্ন", "প্রশ্নোপনিষদ প্রশ্ন")
        ),
        WorldScriptureBook(
            id = "mundaka_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "মুণ্ডকোপনিষদ",
            originalName = "मुण्डकोपनिषद् • Mundaka Upanishad",
            searchKeywords = "mundaka satyameva jayate upanishad hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৫/১৩)",
            totalStructureBn = "৩টি মুণ্ডক • ৬টি খণ্ড",
            summaryBn = "'সত্যমেব জয়তে' মন্ত্রে সমৃদ্ধ উপনিষদ; পরা ও অপরা বিদ্যার পার্থক্য বর্ণিত।",
            chapters = hSeqChapters("mundaka_upanishad", 6, "খণ্ড", "মুণ্ডক উপনিষদ খণ্ড")
        ),
        WorldScriptureBook(
            id = "mandukya_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "মাণ্ডূক্যোপনিষদ",
            originalName = "माण्डूक्योपनिषद् • Mandukya Upanishad",
            searchKeywords = "mandukya upanishad turiya hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৬/১৩)",
            totalStructureBn = "১২টি মন্ত্র",
            summaryBn = "জাগ্রত, স্বপ্ন, সুষুপ্তি ও তুরীয়—চেতনার চার স্তরের সংক্ষিপ্ত ও গভীর বিশ্লেষণ।",
            chapters = listOf(hCh("mandukya_upanishad", 1, "সম্পূর্ণ মাণ্ডূক্য উপনিষদ (মন্ত্র ১–১২)", "মাণ্ডূক্য ১–১২"))
        ),
        WorldScriptureBook(
            id = "taittiriya_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "তৈত্তিরীয় উপনিষদ",
            originalName = "तैत्तिरीयोपनिषद् • Taittiriya Upanishad",
            searchKeywords = "taittiriya upanishad shiksha ananda hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৭/১৩)",
            totalStructureBn = "৩টি বল্লী (শিক্ষা, ব্রহ্মানন্দ, ভৃগু)",
            summaryBn = "সত্য বলো, ধর্মাচরণ করো, পিতা-মাতাকে সম্মান করো—নৈতিক ও আধ্যাত্মিক উপদেশ।",
            chapters = listOf(
                hCh("taittiriya_upanishad", 1, "শিক্ষাবল্লী (১২ অনুবাক)", "তৈত্তিরীয় ১"),
                hCh("taittiriya_upanishad", 2, "ব্রহ্মানন্দবল্লী (৯ অনুবাক)", "তৈত্তিরীয় ২"),
                hCh("taittiriya_upanishad", 3, "ভৃগুবল্লী (১০ অনুবাক)", "তৈত্তিরীয় ৩")
            )
        ),
        WorldScriptureBook(
            id = "aitareya_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "ঐতরেয় উপনিষদ",
            originalName = "ऐतरेयोपनिषद् • Aitareya Upanishad",
            searchKeywords = "aitareya upanishad rigveda hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৮/১৩)",
            totalStructureBn = "৩টি অধ্যায়",
            summaryBn = "সৃষ্টিতত্ত্ব, ইন্দ্রিয়ের উৎপত্তি ও চেতনা (প্রজ্ঞানম্ ব্রহ্ম) বিষয়ক ঋগ্বেদীয় উপনিষদ।",
            chapters = hSeqChapters("aitareya_upanishad", 3, "অধ্যায়", "ঐতরেয় উপনিষদ অধ্যায়")
        ),
        WorldScriptureBook(
            id = "chandogya_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "ছান্দোগ্য উপনিষদ (৮ অধ্যায়)",
            originalName = "छान्दोग्योपनिषद् • Chandogya Upanishad",
            searchKeywords = "chandogya ekamevadvitiyam upanishad hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (৯/১৩)",
            totalStructureBn = "৮টি অধ্যায়",
            summaryBn = "একমেবাদ্বিতীয়ম্ (৬.২.১)—তিনি এক ও অদ্বিতীয়; স্রষ্টার একত্ববাদ ও সত্যবাদের মহাগ্রন্থ।",
            chapters = hSeqChapters("chandogya_upanishad", 8, "অধ্যায়", "ছান্দোগ্য অধ্যায়")
        ),
        WorldScriptureBook(
            id = "brihadaranyaka_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "বৃহদারণ্যক উপনিষদ (৬ অধ্যায়)",
            originalName = "बृहदारण्यकोपनिषद् • Brihadaranyaka Upanishad",
            searchKeywords = "brihadaranyaka yajnavalkya gargi maitreyi upanishad hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (১০/১৩)",
            totalStructureBn = "৬টি অধ্যায় (৩টি কাণ্ড)",
            summaryBn = "'অসতো মা সদ্গময়' (১.৩.২৮) ও যাজ্ঞবল্ক্য-গার্গী-মৈত্রেয়ী সংলাপসমৃদ্ধ বৃহত্তম উপনিষদ।",
            chapters = hSeqChapters("brihadaranyaka_upanishad", 6, "অধ্যায়", "বৃহদারণ্যক অধ্যায়")
        ),
        WorldScriptureBook(
            id = "shvetashvatara_upanishad",
            religion = WorldReligion.HINDUISM,
            nameBn = "শ্বেতাশ্বতর উপনিষদ (৬ অধ্যায়)",
            originalName = "श्वेताश्वतरोपनिषद् • Shvetashvatara Upanishad",
            searchKeywords = "shvetashvatara nirakar god upanishad hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মুখ্য উপনিষদ (১১/১৩)",
            totalStructureBn = "৬টি অধ্যায় • ১১৩টি মন্ত্র",
            summaryBn = "নিরাকার, সর্বশক্তিমান ও এক পরমেশ্বরের স্পষ্ট ঘোষণা (৪.১৯ ন তস্য প্রতিমা অস্তি, ৬.৯)।",
            chapters = hSeqChapters("shvetashvatara_upanishad", 6, "অধ্যায়", "শ্বেতাশ্বতর অধ্যায়")
        ),
        WorldScriptureBook(
            id = "other_108_upanishads",
            religion = WorldReligion.HINDUISM,
            nameBn = "কৌষীতকি, মৈত্রী ও অবশিষ্ট ১০৮ উপনিষদ",
            originalName = "कौषीतकि, मैत्रायणी एवं १०८ उपनिषद",
            searchKeywords = "kaushitaki maitri 108 upanishad mukhya hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "উপনিষদ সংকলন (১২–১০৮)",
            totalStructureBn = "কৌষীতকি, মৈত্রী ও মুক্তিকা ১০৮ উপনিষদ",
            summaryBn = "প্রধান ১১টির পর মুক্তিকা তালিকাভুক্ত কৌষীতকি, মৈত্রায়ণী, মহা, নির্বাণ ও অন্যান্য সকল উপনিষদ।",
            chapters = listOf(
                hCh("other_108_upanishads", 1, "কৌষীতকি উপনিষদ (৪ অধ্যায়)", "কৌষীতকি ১–৪"),
                hCh("other_108_upanishads", 2, "মৈত্রায়ণী উপনিষদ (৭ প্রপাঠক)", "মৈত্রী ১–৭"),
                hCh("other_108_upanishads", 3, "মহোপনিষদ ও বসুধৈব কুটুম্বকম্", "মহা উপনিষদ"),
                hCh("other_108_upanishads", 4, "সন্ন্যাস, যোগ ও সামান্য বেদান্ত উপনিষদসমূহ", "১০৮ উপনিষদ")
            )
        ),

        // ==================== মহাকাব্য ====================
        WorldScriptureBook(
            id = "ramayana_complete",
            religion = WorldReligion.HINDUISM,
            nameBn = "বাল্মীকি রামায়ণ (সকল ৭ কাণ্ড)",
            originalName = "वाल्मीकि रामायण • Valmiki Ramayana",
            searchKeywords = "ramayana valmiki rama sita kanda ayodhya sundara yuddha hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "ইতিহাস (মহাকাব্য ১/২)",
            totalStructureBn = "৭টি কাণ্ড • ৫০০+ সর্গ • ২৪,০০০ শ্লোক",
            summaryBn = "বালকাণ্ড থেকে উত্তরকাণ্ড পর্যন্ত সম্পূর্ণ ৭টি কাণ্ড; সত্যনিষ্ঠা, পিতৃভক্তি ও ন্যায়পরায়ণতার শিক্ষা।",
            chapters = ramayanaKandas.mapIndexed { i, (t, n) -> hCh("ramayana_complete", i + 1, t, n) }
        ),
        WorldScriptureBook(
            id = "mahabharata_complete",
            religion = WorldReligion.HINDUISM,
            nameBn = "মহাভারত (সকল ১৮ পর্ব)",
            originalName = "महाभारत • Mahabharata (Vyasa)",
            searchKeywords = "mahabharata vyasa parva bhishma shanti anushasana hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "ইতিহাস (মহাকাব্য ২/২)",
            totalStructureBn = "১৮টি পর্ব • ১,০০,০০০ শ্লোক",
            summaryBn = "আদি পর্ব থেকে স্বর্গারোহণ পর্ব পর্যন্ত মহাভারতের সম্পূর্ণ ১৮টি পর্ব।",
            chapters = mahabharataParvas.mapIndexed { i, name ->
                hCh("mahabharata_complete", i + 1, "পর্ব ${i + 1}: $name", "মহাভারত পর্ব ${i + 1}")
            }
        ),

        // ==================== অষ্টাদশ মহাপুরাণ (সকল ১৮টি) ====================
        WorldScriptureBook(
            id = "bhagavata_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "শ্রীমদ্ভাগবত মহাপুরাণ (১২ স্কন্ধ)",
            originalName = "श्रीमद्भागवत महापुराण • Bhagavata Purana",
            searchKeywords = "bhagavata purana skandha krishna hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (১/১৮)",
            totalStructureBn = "১২টি স্কন্ধ • ৩৩৫টি অধ্যায় • ১৮,০০০ শ্লোক",
            summaryBn = "১ম থেকে ১২শ স্কন্ধ পর্যন্ত সম্পূর্ণ ভাগবত মহাপুরাণ।",
            chapters = hSeqChapters("bhagavata_purana", 12, "স্কন্ধ", "ভাগবত স্কন্ধ")
        ),
        WorldScriptureBook(
            id = "vishnu_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "বিষ্ণু মহাপুরাণ (৬ অংশ)",
            originalName = "विष्णु महापुराण • Vishnu Purana",
            searchKeywords = "vishnu purana kalki amsha hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (২/১৮)",
            totalStructureBn = "৬টি অংশ • ২৩,০০০ শ্লোক",
            summaryBn = "সৃষ্টিতত্ত্ব, ন্যায়বিচার ও কল্কি প্রসঙ্গসহ সম্পূর্ণ ৬ অংশের বিষ্ণু পুরাণ।",
            chapters = hSeqChapters("vishnu_purana", 6, "অংশ", "বিষ্ণু পুরাণ অংশ")
        ),
        WorldScriptureBook(
            id = "bhavishya_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "ভবিষ্য মহাপুরাণ (৪ পর্ব)",
            originalName = "भविष्य महापुराण • Bhavishya Purana",
            searchKeywords = "bhavishya purana pratisarga kalki hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৩/১৮)",
            totalStructureBn = "৪টি পর্ব (ব্রাহ্ম, মধ্যম, প্রতিসর্গ, উত্তর)",
            summaryBn = "তুলনামূলক গবেষণায় বহুল আলোচিত প্রতিসর্গ পর্বসহ ভবিষ্য পুরাণের সকল ৪টি পর্ব।",
            chapters = listOf(
                hCh("bhavishya_purana", 1, "ব্রাহ্ম পর্ব", "ভবিষ্য পুরাণ ১"),
                hCh("bhavishya_purana", 2, "মধ্যম পর্ব", "ভবিষ্য পুরাণ ২"),
                hCh("bhavishya_purana", 3, "প্রতিসর্গ পর্ব (৩.৩.৩ সহ)", "ভবিষ্য পুরাণ ৩"),
                hCh("bhavishya_purana", 4, "উত্তর পর্ব", "ভবিষ্য পুরাণ ৪")
            )
        ),
        WorldScriptureBook(
            id = "shiva_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "শিব মহাপুরাণ (৭ সংহিতা)",
            originalName = "शिव महापुराण • Shiva Purana",
            searchKeywords = "shiva purana samhita hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৪/১৮)",
            totalStructureBn = "৭টি সংহিতা • ২৪,০০০ শ্লোক",
            summaryBn = "বিদ্যেশ্বর, রুদ্র, শতরুদ্র, কোটি-রুদ্র, উমা, কৈলাস ও বায়বীয়—৭ সংহিতার শিব পুরাণ।",
            chapters = hSeqChapters("shiva_purana", 7, "সংহিতা", "শিব পুরাণ সংহিতা")
        ),
        WorldScriptureBook(
            id = "markandeya_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "মার্কণ্ডেয় পুরাণ (চণ্ডীসহ)",
            originalName = "मार्कण्डेय पुराण • Markandeya Purana",
            searchKeywords = "markandeya purana chandi devi mahatmya hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৫/১৮)",
            totalStructureBn = "১৩৭টি অধ্যায় • ৯,০০০ শ্লোক",
            summaryBn = "নীতিবাক্য, সৃষ্টিবর্ণনা ও দেবীমাহাত্ম্যম্ (চণ্ডী) সংবলিত সম্পূর্ণ মার্কণ্ডেয় পুরাণ।",
            chapters = hSeqChapters("markandeya_purana", 10, "খণ্ড (অধ্যায় সংকলন)", "মার্কণ্ডেয় পুরাণ অংশ")
        ),
        WorldScriptureBook(
            id = "garuda_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "গরুড় মহাপুরাণ",
            originalName = "गरुड महापुराण • Garuda Purana",
            searchKeywords = "garuda purana afterlife ethics hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৬/১৮)",
            totalStructureBn = "আচার, প্রেত ও ব্রহ্ম কাণ্ড • ১৯,০০০ শ্লোক",
            summaryBn = "কর্মফল, মৃত্যু-পরবর্তী যাত্রা, নীতিশাস্ত্র ও সদাচার বিষয়ক সম্পূর্ণ গরুড় পুরাণ।",
            chapters = listOf(
                hCh("garuda_purana", 1, "আচার কাণ্ড (১ম অংশ — নীতি ও জ্ঞান)", "গরুড় আচার ১–১২৫"),
                hCh("garuda_purana", 2, "আচার কাণ্ড (২য় অংশ — সৃষ্টি ও ধর্ম)", "গরুড় আচার ১২৬–২৪০"),
                hCh("garuda_purana", 3, "প্রেত কাণ্ড / ধর্ম কাণ্ড (মৃত্যু ও পরকাল)", "গরুড় প্রেত কাণ্ড ১–৪৯"),
                hCh("garuda_purana", 4, "ব্রহ্ম কাণ্ড (তত্ত্বজ্ঞান ও মুক্তি)", "গরুড় ব্রহ্ম কাণ্ড ১–২৯")
            )
        ),
        WorldScriptureBook(
            id = "agni_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "অগ্নি মহাপুরাণ",
            originalName = "अग्नि महापुराण • Agni Purana",
            searchKeywords = "agni purana encyclopedia dharma hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৭/১৮)",
            totalStructureBn = "৩৮৩টি অধ্যায় • ১৫,৪০০ শ্লোক",
            summaryBn = "সৃষ্টি, নীতি, রাজধর্ম, আয়ুর্বেদ, যোগ ও ব্যাকরণসমৃদ্ধ বিশ্বকোষতুল্য মহাপুরাণ।",
            chapters = hSeqChapters("agni_purana", 8, "খণ্ড", "অগ্নি পুরাণ অংশ")
        ),
        WorldScriptureBook(
            id = "matsya_purana",
            religion = WorldReligion.HINDUISM,
            nameBn = "মৎস্য মহাপুরাণ",
            originalName = "मत्स्य महापुराण • Matsya Purana",
            searchKeywords = "matsya purana flood manu hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৮/১৮)",
            totalStructureBn = "২৯১টি অধ্যায় • ১৪,০০০ শ্লোক",
            summaryBn = "মনুর মহাপ্লাবনের বিবরণ (বাইবেল ও নূহ আ.-এর ঘটনার সাথে তুলনীয়) ও সৃষ্টিবৃত্তান্ত।",
            chapters = hSeqChapters("matsya_purana", 6, "খণ্ড", "মৎস্য পুরাণ অংশ")
        ),
        WorldScriptureBook(
            id = "remaining_mahapuranas_a",
            religion = WorldReligion.HINDUISM,
            nameBn = "ব্রহ্ম, পদ্ম, নারদ, কূর্ম ও লিঙ্গ পুরাণ",
            originalName = "ब्रह्म, पद्म, नारद, कूर्म व लिङ्ग पुराण",
            searchKeywords = "brahma padma narada kurma linga purana hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (৯–১৩/১৮)",
            totalStructureBn = "৫টি মহাপুরাণ সম্পূর্ণ অধ্যায়সমূহ",
            summaryBn = "ব্রহ্ম, পদ্ম (৬ খণ্ড), নারদ, কূর্ম ও লিঙ্গ—এই ৫টি মহাপুরাণের সকল অংশ।",
            chapters = listOf(
                hCh("remaining_mahapuranas_a", 1, "ব্রহ্ম পুরাণ (২৪৫ অধ্যায়)", "ব্রহ্ম পুরাণ"),
                hCh("remaining_mahapuranas_a", 2, "পদ্ম পুরাণ (সকল ৬ খণ্ড)", "পদ্ম পুরাণ ১–৬"),
                hCh("remaining_mahapuranas_a", 3, "নারদীয় মহাপুরাণ (পূর্ব ও উত্তর ভাগ)", "নারদ পুরাণ"),
                hCh("remaining_mahapuranas_a", 4, "কূর্ম পুরাণ (পূর্ব ও উত্তর ভাগ)", "কূর্ম পুরাণ"),
                hCh("remaining_mahapuranas_a", 5, "লিঙ্গ পুরাণ (পূর্ব ও উত্তর ভাগ)", "লিঙ্গ পুরাণ")
            )
        ),
        WorldScriptureBook(
            id = "remaining_mahapuranas_b",
            religion = WorldReligion.HINDUISM,
            nameBn = "বরাহ, স্কন্দ, বামন, ব্রহ্মবৈবর্ত ও ব্রহ্মাণ্ড পুরাণ",
            originalName = "वराह, स्कन्द, वामन, ब्रह्मवैवर्त व ब्रह्माण्ड पुराण",
            searchKeywords = "varaha skanda vamana brahmavaivarta brahmanda kalki purana hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "মহাপুরাণ (১৪–১৮/১৮)",
            totalStructureBn = "অবশিষ্ট ৫টি মহাপুরাণ (কল্কি উপপুরাণসহ)",
            summaryBn = "বরাহ, বৃহত্তম স্কন্দ পুরাণ (৭ খণ্ড), বামন, ব্রহ্মবৈবর্ত (৪ খণ্ড), ব্রহ্মাণ্ড ও কল্কি পুরাণ।",
            chapters = listOf(
                hCh("remaining_mahapuranas_b", 1, "বরাহ পুরাণ (২১৭ অধ্যায়)", "বরাহ পুরাণ"),
                hCh("remaining_mahapuranas_b", 2, "স্কন্দ পুরাণ (৭ খণ্ড — ৮১,০০০ শ্লোক)", "স্কন্দ ১–৭"),
                hCh("remaining_mahapuranas_b", 3, "বামন পুরাণ (৯৫ অধ্যায়)", "বামন পুরাণ"),
                hCh("remaining_mahapuranas_b", 4, "ব্রহ্মবৈবর্ত পুরাণ (৪ খণ্ড)", "ব্রহ্মবৈবর্ত ১–৪"),
                hCh("remaining_mahapuranas_b", 5, "ব্রহ্মাণ্ড পুরাণ ও কল্কি পুরাণ", "ব্রহ্মাণ্ড ও কল্কি")
            )
        ),

        // ==================== ধর্মশাস্ত্র ও ষড়দর্শন সূত্র ====================
        WorldScriptureBook(
            id = "manusmriti",
            religion = WorldReligion.HINDUISM,
            nameBn = "মনুস্মৃতি (সকল ১২ অধ্যায়)",
            originalName = "मनुस्मृति • Manusmriti",
            searchKeywords = "manusmriti manu dharma shastra hindu law ethics adhyaya",
            languageBn = "সংস্কৃত",
            categoryBn = "ধর্মশাস্ত্র",
            totalStructureBn = "১২টি অধ্যায় • ২,৬৮৪টি শ্লোক",
            summaryBn = "প্রাচীন ভারতীয় আইন, আচার ও নৈতিক বিধানের সম্পূর্ণ ১২টি অধ্যায়।",
            chapters = hSeqChapters("manusmriti", 12, "অধ্যায়", "মনুস্মৃতি অধ্যায়")
        ),
        WorldScriptureBook(
            id = "darshana_sutras",
            religion = WorldReligion.HINDUISM,
            nameBn = "ব্রহ্মসূত্র ও পতঞ্জলি যোগসূত্র",
            originalName = "ब्रह्मसूत्र एवं पातञ्जलयोगसूत्र",
            searchKeywords = "brahma sutra patanjali yoga sutra samadhi sadhana hindu",
            languageBn = "সংস্কৃত",
            categoryBn = "ষড়দর্শন ও প্রস্থানত্রয়ী",
            totalStructureBn = "ব্রহ্মসূত্র (৪ অধ্যায়) + যোগসূত্র (৪ পাদ • ১৯৫ সূত্র)",
            summaryBn = "হিন্দু দর্শনের মূল সূত্রগ্রন্থ—বেদব্যাসের ব্রহ্মসূত্র (৪ অধ্যায়) এবং পতঞ্জলির যোগসূত্র (৪ পাদ)।",
            chapters = listOf(
                hCh("darshana_sutras", 1, "ব্রহ্মসূত্র অধ্যায় ১ — সমন্বয় অধ্যায়", "ব্রহ্মসূত্র ১.১–৪"),
                hCh("darshana_sutras", 2, "ব্রহ্মসূত্র অধ্যায় ২ — অবিরোধ অধ্যায়", "ব্রহ্মসূত্র ২.১–৪"),
                hCh("darshana_sutras", 3, "ব্রহ্মসূত্র অধ্যায় ৩ ও ৪ — সাধনা ও ফল", "ব্রহ্মসূত্র ৩–৪"),
                hCh("darshana_sutras", 4, "যোগসূত্র পাদ ১ — সমাধি পাদ (৫১ সূত্র)", "যোগসূত্র ১.১–৫১"),
                hCh("darshana_sutras", 5, "যোগসূত্র পাদ ২ — সাধনা পাদ ও অষ্টাঙ্গ যোগ", "যোগসূত্র ২.১–৫৫"),
                hCh("darshana_sutras", 6, "যোগসূত্র পাদ ৩ ও ৪ — বিভূতি ও কৈবল্য পাদ", "যোগসূত্র ৩–৪")
            )
        )
    )
}
