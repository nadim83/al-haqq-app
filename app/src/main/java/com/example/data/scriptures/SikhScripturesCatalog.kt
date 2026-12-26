package com.example.data.scriptures

private fun sCh(bookId: String, num: Int, titleBn: String, note: String) =
    ScriptureChapter(id = "${bookId}_c$num", number = num, titleBn = titleBn, refRangeNote = note)

object SikhScripturesCatalog {

    private data class RaagRange(val titleBn: String, val startAng: Int, val endAng: Int)

    private val sggsPart1Ragas = listOf(
        RaagRange("জপজী সাহিব ও সো দর (নিতনেম প্রারম্ভ)", 1, 13),
        RaagRange("রাগ সিরী", 14, 93),
        RaagRange("রাগ মাঝ", 94, 150),
        RaagRange("রাগ গৌড়ী", 151, 346),
        RaagRange("রাগ আসা", 347, 488),
        RaagRange("রাগ গুজরী", 489, 526),
        RaagRange("রাগ দেওগন্ধারী", 527, 536),
        RaagRange("রাগ বিহাগড়া", 537, 556),
        RaagRange("রাগ বডহংস", 557, 594),
        RaagRange("রাগ সোরঠ", 595, 659)
    )

    private val sggsPart2Ragas = listOf(
        RaagRange("রাগ ধনাসরী", 660, 695),
        RaagRange("রাগ জৈতস্রী", 696, 710),
        RaagRange("রাগ টোডী ও বৈরাড়ী", 711, 720),
        RaagRange("রাগ তিলঙ্গ", 721, 727),
        RaagRange("রাগ সূহী", 728, 794),
        RaagRange("রাগ বিলাবল", 795, 858),
        RaagRange("রাগ গোণ্ড", 859, 875),
        RaagRange("রাগ রামকলী (আনন্দ সাহিবসহ)", 876, 974),
        RaagRange("রাগ নট নারায়ণ ও মালী গৌড়া", 975, 988),
        RaagRange("রাগ মারু", 989, 1106)
    )

    private val sggsPart3Ragas = listOf(
        RaagRange("রাগ তুখারী ও কেদারা", 1107, 1124),
        RaagRange("রাগ ভৈরোঁ", 1125, 1167),
        RaagRange("রাগ বসন্ত", 1168, 1196),
        RaagRange("রাগ সারঙ্গ", 1197, 1253),
        RaagRange("রাগ মল্লার", 1254, 1293),
        RaagRange("রাগ কানড়া ও কল্যাণ", 1294, 1326),
        RaagRange("রাগ প্রভাতী ও জৈজাবন্তী", 1327, 1353),
        RaagRange("সলোক সহসকৃতি, গাথা ও সওয়াইয়া", 1353, 1409),
        RaagRange("ভক্ত কাবীর ও শেখ ফরিদের শ্লোক", 1364, 1384),
        RaagRange("সমাপনী সলোক, মুন্দাভণি ও রাগমালা", 1410, 1430)
    )

    private fun raagNameForAng(ang: Int): String {
        val list = sggsPart1Ragas + sggsPart2Ragas + sggsPart3Ragas
        return list.firstOrNull { ang in it.startAng..it.endAng }?.titleBn ?: "শ্রী গুরু গ্রন্থ সাহিব"
    }

    val books: List<WorldScriptureBook> = listOf(
        WorldScriptureBook(
            id = "japji_sahib",
            religion = WorldReligion.SIKHISM,
            nameBn = "জপজী সাহিব (সম্পূর্ণ মূল মন্ত্র ও ৩৮ পৌড়ি)",
            originalName = "ਜਪੁਜੀ ਸਾਹਿਬ • Japji Sahib",
            searchKeywords = "japji sahib guru nanak ik onkar mool mantar pauri ang 1 sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি",
            categoryBn = "নিতনেম (গুরু গ্রন্থ সাহিব অঙ্গ ১–৮)",
            totalStructureBn = "মূল মন্ত্র + ৩৮টি পৌড়ি + শ্লোক (অঙ্গ ১–৮)",
            summaryBn = "অঙ্গ ১ থেকে অঙ্গ ৮ পর্যন্ত প্রতিটি অঙ্গ ও ৩৮টি পৌড়ি কোনো অংশ বাদ না দিয়ে পড়ুন।",
            chapters = (1..8).map { ang ->
                sCh("japji_sahib", ang, "অঙ্গ $ang — জপজী সাহিব", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "sukhmani_sahib",
            religion = WorldReligion.SIKHISM,
            nameBn = "সুখমনী সাহিব (সম্পূর্ণ অঙ্গ ২৬২–২৯৬)",
            originalName = "ਸੁਖਮਨੀ ਸਾਹਿਬ • Sukhmani Sahib",
            searchKeywords = "sukhmani sahib guru arjan ashtpadi peace sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি",
            categoryBn = "গুরু গ্রন্থ সাহিব (রাগ গৌড়ী • অঙ্গ ২৬২–২৯৬)",
            totalStructureBn = "২৪টি অষ্টপদী • সম্পূর্ণ ৩৫টি অঙ্গ (২৬২–২৯৬)",
            summaryBn = "অঙ্গ ২৬২ থেকে অঙ্গ ২৯৬ পর্যন্ত প্রতিটি পঙ্ক্তি — একটিও বাদ না দিয়ে সম্পূর্ণ সুখমনী সাহিব।",
            chapters = (262..296).mapIndexed { idx, ang ->
                sCh("sukhmani_sahib", idx + 1, "অঙ্গ $ang — সুখমনী সাহিব", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "anand_sahib",
            religion = WorldReligion.SIKHISM,
            nameBn = "আনন্দ সাহিব (সকল ৪০ পৌড়ি)",
            originalName = "ਅਨੰਦੁ ਸਾਹਿਬ • Anand Sahib",
            searchKeywords = "anand sahib guru amar das pauri ramkali sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি",
            categoryBn = "নিতনেম (অঙ্গ ৯১৭–৯২২)",
            totalStructureBn = "৪০টি পৌড়ি • ৬টি অঙ্গ (৯১৭–৯২২)",
            summaryBn = "গুরু অমর দাস রচিত প্রকৃত আনন্দ ও আত্মসংযমের ৪০টি পৌড়ির সম্পূর্ণ সংকলন।",
            chapters = (917..922).mapIndexed { idx, ang ->
                sCh("anand_sahib", idx + 1, "অঙ্গ $ang — আনন্দ সাহিব", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "rehras_sohila",
            religion = WorldReligion.SIKHISM,
            nameBn = "রেহরাস সাহিব ও কীর্তন সোহিলা",
            originalName = "ਰਹਿਰਾਸ ਸਾਹਿਬ • Rehras & Kirtan Sohila",
            searchKeywords = "rehras kirtan sohila nitnem evening sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি",
            categoryBn = "নিতনেম (অঙ্গ ৮–১৩)",
            totalStructureBn = "অঙ্গ ৮ থেকে অঙ্গ ১৩ (সম্পূর্ণ)",
            summaryBn = "সন্ধ্যা ও রাত্রিকালীন প্রার্থনা—কৃতজ্ঞতা ও এক স্রষ্টার ওপর নির্ভরতার বাণী।",
            chapters = (8..13).mapIndexed { idx, ang ->
                sCh("rehras_sohila", idx + 1, "অঙ্গ $ang — সান্ধ্য ও শয়ন বাণী", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "sggs_part1",
            religion = WorldReligion.SIKHISM,
            nameBn = "শ্রী গুরু গ্রন্থ সাহিব — ভাগ ১ (সম্পূর্ণ অঙ্গ ১–৬৫৯)",
            originalName = "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ (ਅੰਗ ੧–੬੫੯)",
            searchKeywords = "guru granth sahib siri majh gauri asa gujri sorath rag sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি",
            categoryBn = "পূর্ণ গ্রন্থ • রাগ ১–৯ (৬৫৯ অঙ্গ)",
            totalStructureBn = "অঙ্গ ১ থেকে অঙ্গ ৬৫৯ (একটিও বাদ নেই)",
            summaryBn = "জপজী থেকে রাগ সোরঠ পর্যন্ত প্রতিটি অঙ্গ (১–৬৫৯) BaniDB API থেকে সরাসরি পড়ুন ও ডাউনলোড করুন।",
            chapters = (1..659).map { ang ->
                sCh("sggs_part1", ang, "অঙ্গ $ang — ${raagNameForAng(ang)}", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "sggs_part2",
            religion = WorldReligion.SIKHISM,
            nameBn = "শ্রী গুরু গ্রন্থ সাহিব — ভাগ ২ (সম্পূর্ণ অঙ্গ ৬৬০–১১০৬)",
            originalName = "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ (ਅੰਗ ੬੬੦–੧੧੦੬)",
            searchKeywords = "guru granth sahib dhanasri suhi bilawal ramkali maru rag sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি",
            categoryBn = "পূর্ণ গ্রন্থ • রাগ ১০–২১ (৪৪৭ অঙ্গ)",
            totalStructureBn = "অঙ্গ ৬৬০ থেকে অঙ্গ ১১০৬ (একটিও বাদ নেই)",
            summaryBn = "রাগ ধনাসরী থেকে রাগ মারু পর্যন্ত প্রতিটি অঙ্গ (৬৬০–১১০৬) সরাসরি পড়ুন ও ডাউনলোড করুন।",
            chapters = (660..1106).map { ang ->
                sCh("sggs_part2", ang, "অঙ্গ $ang — ${raagNameForAng(ang)}", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "sggs_part3",
            religion = WorldReligion.SIKHISM,
            nameBn = "শ্রী গুরু গ্রন্থ সাহিব — ভাগ ৩ (সম্পূর্ণ অঙ্গ ১১০৭–১৪৩০)",
            originalName = "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ (ਅੰਗ ੧੧੦੭–੧੪੩੦)",
            searchKeywords = "guru granth sahib bhairon basant sarang prabhati farid kabir bhagat bani sikh",
            languageBn = "গুরুমুখী / পাঞ্জাবি / ফারসি",
            categoryBn = "পূর্ণ গ্রন্থ • রাগ ২২–৩১ ও সমাপনী (৩২৪ অঙ্গ)",
            totalStructureBn = "অঙ্গ ১১০৭ থেকে অঙ্গ ১৪৩০ (ভক্ত কাবীর ও শেখ ফরিদসহ)",
            summaryBn = "তুখারী থেকে রাগমালা পর্যন্ত প্রতিটি অঙ্গ (১১০৭–১৪৩০) সরাসরি পড়ুন ও ডাউনলোড করুন।",
            chapters = (1107..1430).map { ang ->
                sCh("sggs_part3", ang, "অঙ্গ $ang — ${raagNameForAng(ang)}", "অঙ্গ $ang")
            }
        ),
        WorldScriptureBook(
            id = "dasam_granth",
            religion = WorldReligion.SIKHISM,
            nameBn = "দশম গ্রন্থ (সম্পূর্ণ অংশসমূহ)",
            originalName = "ਦਸਮ ਗ੍ਰੰਥ • Sri Dasam Granth Sahib",
            searchKeywords = "dasam granth jaap sahib akal ustat zafarnama chaupai sikh",
            languageBn = "ব্রজ / পাঞ্জাবি / ফারসি",
            categoryBn = "ঐতিহাসিক ও আধ্যাত্মিক গ্রন্থ",
            totalStructureBn = "জাফ সাহিব, অকাল উস্তত, বচিত্তর নাটক, জফরনামাসহ",
            summaryBn = "দশম গুরু গোবিন্দ সিংহের সম্পূর্ণ রচনাসমূহ—জাফ সাহিব থেকে জফরনামা।",
            chapters = listOf(
                sCh("dasam_granth", 1, "১. জাফ সাহিব (১৯৯ ছন্দ — নিরাকার স্রষ্টার গুণ)", "দশম ১–১৯৯"),
                sCh("dasam_granth", 2, "২. অকাল উস্তত (২৭১ পদ — মানবজাতির একতা)", "দশম অকাল উস্তত"),
                sCh("dasam_granth", 3, "৩. বচিত্তর নাটক ও চণ্ডী চরিত্র", "দশম বচিত্তর নাটক"),
                sCh("dasam_granth", 4, "৪. তব-প্রসাদ সওয়াইয়া ও চৌপাই সাহিব", "নিতনেম বাণী"),
                sCh("dasam_granth", 5, "৫. জফরনামা (সত্য ও ন্যায়ের ১১১ শ্লোক)", "জফরনামা ১–১১১")
            )
        ),
        WorldScriptureBook(
            id = "bhai_gurdas_nandlal",
            religion = WorldReligion.SIKHISM,
            nameBn = "ভাই গুরদাস বারান (৪০ বার) ও ভাই নন্দ লাল বাণী",
            originalName = "ਭਾਈ ਗੁਰਦਾਸ ਦੀਆਂ ਵਾਰਾਂ • Vaaran & Ghazals",
            searchKeywords = "bhai gurdas vaaran bhai nand lal zindaginama sikh",
            languageBn = "পাঞ্জাবি / ফারসি",
            categoryBn = "প্রামাণিক ব্যাখ্যাগ্রন্থ",
            totalStructureBn = "৪০টি বার (পৌড়ি) • গজল ও জিন্দগীনামা",
            summaryBn = "গুরবাণীর প্রাচীনতম ও প্রামাণিক ব্যাখ্যা 'বারান ভাই গুরদাস' (৪০টি বার) এবং ভাই নন্দ লালের ফারসি-পাঞ্জাবি রচনা।",
            chapters = listOf(
                sCh("bhai_gurdas_nandlal", 1, "বার ১ — গুরু নানকের আবির্ভাব ও সত্য শিক্ষা", "বার ১"),
                sCh("bhai_gurdas_nandlal", 2, "বার ২–২০ — সততা, সেবা ও শিষ্টাচার", "বার ২–২০"),
                sCh("bhai_gurdas_nandlal", 3, "বার ২১–৪০ — একত্ববাদ ও ভ্রাতৃত্ব", "বার ২১–৪০"),
                sCh("bhai_gurdas_nandlal", 4, "ভাই নন্দ লাল জি — জিন্দগীনামা ও দীওয়ান-এ-গোইয়া", "নন্দ লাল বাণী")
            )
        )
    )
}
