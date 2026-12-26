package com.example.data.scriptures

private fun joCh(bookId: String, num: Int, titleBn: String, note: String) =
    ScriptureChapter(id = "${bookId}_c$num", number = num, titleBn = titleBn, refRangeNote = note)

private fun joChapters(bookId: String, count: Int, prefix: String = "অধ্যায়"): List<ScriptureChapter> =
    (1..count).map { num ->
        ScriptureChapter(
            id = "${bookId}_c$num",
            number = num,
            titleBn = "$prefix $num",
            refRangeNote = "$prefix $num"
        )
    }

object JudaismAndOtherScripturesCatalog {

    private data class TanakhMeta(
        val id: String,
        val sefariaName: String,
        val nameBn: String,
        val origName: String,
        val categoryBn: String,
        val chapters: Int,
        val summaryBn: String
    )

    private val tanakhMetaList: List<TanakhMeta> = listOf(
        // Torah (5)
        TanakhMeta("j_genesis", "Genesis", "বেরেশিত / আদিপুস্তক (তোরাহ ১)", "בראשית • Genesis", "তোরাহ (পঞ্চগ্রন্থ)", 50, "সৃষ্টিতত্ত্ব, আদম ও নূহ (আ.), ইব্রাহীম, ইসহাক, ইয়াকুব ও ইউসুফ (আ.)-এর বৃত্তান্ত।"),
        TanakhMeta("j_exodus", "Exodus", "শেমুত / যাত্রাপুস্তক (তোরাহ ২)", "שמות • Exodus", "তোরাহ (পঞ্চগ্রন্থ)", 40, "মূসা (আ.)-এর নবুওয়াত, ফেরাউন থেকে মুক্তি, দশ আজ্ঞা ও তাওরাতের বিধান।"),
        TanakhMeta("j_leviticus", "Leviticus", "ভয়িক্রা / লেবীয় পুস্তক (তোরাহ ৩)", "ויקרא • Leviticus", "তোরাহ (পঞ্চগ্রন্থ)", 27, "পবিত্রতা, হালাল-হারাম খাদ্যবিধি, দয়া ও ন্যায়বিচারের শরীয়ত।"),
        TanakhMeta("j_numbers", "Numbers", "বামিদবার / গণনা পুস্তক (তোরাহ ৪)", "במדבר • Numbers", "তোরাহ (পঞ্চগ্রন্থ)", 36, "মরুপ্রান্তরের ইতিহাস, শৃঙ্খলা ও নেতৃত্বের বিবরণ।"),
        TanakhMeta("j_deuteronomy", "Deuteronomy", "দেবারিম / দ্বিতীয় বিবরণ (তোরাহ ৫)", "דברים • Deuteronomy", "তোরাহ (পঞ্চগ্রন্থ)", 34, "শেমা ইস্রায়েল ('তোমার ঈশ্বর এক') ও মূসা (আ.)-এর শেষ ভাষণ।"),
        // Nevi'im (21)
        TanakhMeta("j_joshua", "Joshua", "যিহোশূয় (ইহুশূয়া)", "יהושע • Joshua", "নেভিইম (পূর্ব নবীগণ)", 24, "ইউশা ইবনে নূনের নেতৃত্বে প্রতিশ্রুত ভূমির ইতিহাস।"),
        TanakhMeta("j_judges", "Judges", "শফতিম / বিচারকর্তৃগণ", "שופטים • Judges", "নেভিইম (পূর্ব নবীগণ)", 21, "বিচারকগণের যুগ, ন্যায় ও একত্ববাদে প্রত্যাবর্তনের আহ্বান।"),
        TanakhMeta("j_1_samuel", "I_Samuel", "১ শমূয়েল", "שמואל א • 1 Samuel", "নেভিইম (পূর্ব নবীগণ)", 31, "শমূয়েল, তালুত (শৌল) ও তরুণ দাউদ (আ.)-এর ইতিহাস।"),
        TanakhMeta("j_2_samuel", "II_Samuel", "২ শমূয়েল", "שמואל ב • 2 Samuel", "নেভিইম (পূর্ব নবীগণ)", 24, "দাউদ (আ.)-এর শাসনামল, ন্যায়বিচার ও তাওবা।"),
        TanakhMeta("j_1_kings", "I_Kings", "১ রাজাবলি", "מלכים א • 1 Kings", "নেভিইম (পূর্ব নবীগণ)", 22, "সুলাইমান (আ.)-এর প্রজ্ঞা ও বাইতুল মাকদিস নির্মাণ।"),
        TanakhMeta("j_2_kings", "II_Kings", "২ রাজাবলি", "מלכים ב • 2 Kings", "নেভিইম (পূর্ব নবীগণ)", 25, "নবী ইলিয়াস ও আল-ইয়াসা (আ.) এবং বনি ইস্রায়েলের ইতিহাস।"),
        TanakhMeta("j_isaiah", "Isaiah", "ইয়েশায়াহু / যিশাইয়", "ישעיהו • Isaiah", "নেভিইম (উত্তর নবীগণ)", 66, "তাওহীদ, ন্যায়বিচার ও শেষ নবী সম্পর্কিত ভবিষ্যদ্বাণী (অধ্যায় ২৯, ৪২, ৫৪)।"),
        TanakhMeta("j_jeremiah", "Jeremiah", "ইয়ারমিইয়াহু / যিরমিয়", "ירמיהו • Jeremiah", "নেভিইম (উত্তর নবীগণ)", 52, "সততা, অন্তরের বিশুদ্ধতা ও নৈতিক সংশোধনের আহ্বান।"),
        TanakhMeta("j_ezekiel", "Ezekiel", "ইয়েহেজকেল / যিহিষ্কেল", "יחזקאל • Ezekiel", "নেভিইম (উত্তর নবীগণ)", 48, "ব্যক্তিগত দায়বদ্ধতা ও আত্মশুদ্ধির বার্তা।"),
        TanakhMeta("j_hosea", "Hosea", "হোশেয়", "הושע • Hosea", "নেভিইম (দ্বাদশ নবী)", 14, "আনুষ্ঠানিকতার চেয়ে দয়া ও আল্লাহ-ভীতি শ্রেষ্ঠ।"),
        TanakhMeta("j_joel", "Joel", "যোয়েল", "יואל • Joel", "নেভিইম (দ্বাদশ নবী)", 4, "আন্তরিক তাওবা ও প্রত্যাবর্তনের আহ্বান।"),
        TanakhMeta("j_amos", "Amos", "আমস", "עמוס • Amos", "নেভিইম (দ্বাদশ নবী)", 9, "দরিদ্রের অধিকার ও সামাজিক ন্যায়বিচার।"),
        TanakhMeta("j_obadiah", "Obadiah", "ওবদিয়", "עובדיה • Obadiah", "নেভিইম (দ্বাদশ নবী)", 1, "অহংকারের পতন ও ন্যায়ের বিজয়।"),
        TanakhMeta("j_jonah", "Jonah", "ইউনুস / যোনা", "יונה • Jonah", "নেভিইম (দ্বাদশ নবী)", 4, "ইউনুস (আ.)-এর কাহিনি ও স্রষ্টার ক্ষমাশীলতা।"),
        TanakhMeta("j_micah", "Micah", "মীখা", "מיכה • Micah", "নেভিইম (দ্বাদশ নবী)", 7, "ন্যায়, দয়া ও বিনয়ের সাথে স্রষ্টার পথে চলা।"),
        TanakhMeta("j_nahum", "Nahum", "নহূম", "נחום • Nahum", "নেভিইম (দ্বাদশ নবী)", 3, "জুলুমের অবসান ও আল্লাহর সার্বভৌমত্ব।"),
        TanakhMeta("j_habakkuk", "Habakkuk", "হবক্কূক", "חבקוק • Habakkuk", "নেভিইম (দ্বাদশ নবী)", 3, "ঈমানদারের ধৈর্য ও তাওয়াক্কুল।"),
        TanakhMeta("j_zephaniah", "Zephaniah", "সফনিয়", "צפניה • Zephaniah", "নেভিইম (দ্বাদশ নবী)", 3, "বিনয় ও সত্যের অন্বেষণ।"),
        TanakhMeta("j_haggai", "Haggai", "হগয়", "חגי • Haggai", "নেভিইম (দ্বাদশ নবী)", 2, "ইবাদতের গুরুত্ব ও পুনর্গঠন।"),
        TanakhMeta("j_zechariah", "Zechariah", "জাকারিয়া", "זכריה • Zechariah", "নেভিইম (দ্বাদশ নবী)", 14, "সত্যবাদিতা ও শান্তির বাণী।"),
        TanakhMeta("j_malachi", "Malachi", "মালাখি", "מלאכי • Malachi", "নেভিইম (দ্বাদশ নবী)", 3, "আমাদের সকলের একজন স্রষ্টা ও নৈতিক বিশুদ্ধতা।"),
        // Ketuvim (13)
        TanakhMeta("j_psalms", "Psalms", "তেহিল্লিম / জবুর শরীফ (গীতসংহিতা)", "תהילים • Psalms", "কেতুভিম (লিখনসমূহ)", 150, "দাউদ (আ.)-এর ১৫০টি প্রশংসা, মুনাজাত ও দোয়া (জবুর)।"),
        TanakhMeta("j_proverbs", "Proverbs", "মিশলেই / হিতোপদেশ", "משלי • Proverbs", "কেতুভিম (লিখনসমূহ)", 31, "প্রজ্ঞা, সততা, জ্ঞানার্জন ও সদাচারের ৩১ অধ্যায়।"),
        TanakhMeta("j_job", "Job", "ইয়োভ / আইয়ুব (আ.)", "איוב • Job", "কেতুভিম (লিখনসমূহ)", 42, "আইয়ুব (আ.)-এর চরম ধৈর্য ও পরীক্ষার বিবরণ।"),
        TanakhMeta("j_song", "Song_of_Songs", "শির হাশিরিম / পরমগীত", "שיר השירים • Song of Songs", "কেতুভিম (লিখনসমূহ)", 8, "রূপক কাব্যিক প্রশস্তি ও পবিত্র ভালোবাসা।"),
        TanakhMeta("j_ruth", "Ruth", "রূত", "רות • Ruth", "কেতুভিম (লিখনসমূহ)", 4, "সদাচার, বিশ্বস্ততা ও দরিদ্রের প্রতি মমতা।"),
        TanakhMeta("j_lamentations", "Lamentations", "এইখা / বিলাপ", "איכה • Lamentations", "কেতুভিম (লিখনসমূহ)", 5, "বিপদে ধৈর্য, আত্মসমালোচনা ও স্রষ্টার কাছে প্রত্যাবর্তন।"),
        TanakhMeta("j_ecclesiastes", "Ecclesiastes", "কোহেলেত / উপদেশক", "קהלת • Ecclesiastes", "কেতুভিম (লিখনসমূহ)", 12, "দুনিয়ার অস্থায়িত্ব ও আল্লাহ-ভীতির চূড়ান্ত সারকথা।"),
        TanakhMeta("j_esther", "Esther", "ইষ্টের", "אסתר • Esther", "কেতুভিম (লিখনসমূহ)", 10, "সংকটে সাহসিকতা ও অদৃশ্য ঐশী সাহায্য।"),
        TanakhMeta("j_daniel", "Daniel", "দানিয়েল", "דניאל • Daniel", "কেতুভিম (লিখনসমূহ)", 12, "ঈমানে অবিচলতা, দোয়া ও ভবিষ্যদ্বাণী।"),
        TanakhMeta("j_ezra", "Ezra", "ইষ্রা", "עזרא • Ezra", "কেতুভিম (লিখনসমূহ)", 10, "তাওরাত শিক্ষা ও পুনর্গঠন।"),
        TanakhMeta("j_nehemiah", "Nehemiah", "নহিমিয়", "נחמיה • Nehemiah", "কেতুভিম (লিখনসমূহ)", 13, "ন্যায়পরায়ণ নেতৃত্ব ও দরিদ্রের ঋণ মওকুফ।"),
        TanakhMeta("j_1_chronicles", "I_Chronicles", "১ বংশাবলি", "דברי הימים א • 1 Chronicles", "কেতুভিম (লিখনসমূহ)", 29, "বংশতালিকা ও দাউদ (আ.)-এর ইবাদতের শৃঙ্খলা।"),
        TanakhMeta("j_2_chronicles", "II_Chronicles", "২ বংশাবলি", "דברי הימים ב • 2 Chronicles", "কেতুভিম (লিখনসমূহ)", 36, "সুলাইমান (আ.) থেকে পরবর্তী রাজত্ব ও তাওবার ইতিহাস।"),
        // Mishnah Pirkei Avot
        TanakhMeta("j_pirkei_avot", "Pirkei_Avot", "পিরকেই আভত (মিশনা ও পূর্বপুরুষদের প্রজ্ঞা)", "פרקי אבות • Pirkei Avot", "তালমুদ / মিশনা", 6, "তালমুদ ও মিশনার সর্বাধিক পঠিত নৈতিক শিক্ষা—৬ অধ্যায়।")
    )

    val judaismBookIdToSefaria: Map<String, String> = tanakhMetaList.associate { it.id to it.sefariaName }

    fun isSefariaBook(bookId: String): Boolean = judaismBookIdToSefaria.containsKey(bookId)

    val books: List<WorldScriptureBook> = tanakhMetaList.map { m ->
        WorldScriptureBook(
            id = m.id,
            religion = WorldReligion.JUDAISM,
            nameBn = m.nameBn,
            originalName = m.origName,
            searchKeywords = "${m.sefariaName} ${m.nameBn} torah tanakh talmud jewish judaism yahudi",
            languageBn = "হিব্রু ও আরামাইক",
            categoryBn = m.categoryBn,
            totalStructureBn = "${m.chapters}টি সম্পূর্ণ অধ্যায়",
            summaryBn = m.summaryBn,
            chapters = joChapters(m.id, m.chapters)
        )
    } + listOf(
        // ==================== জৈনধর্ম (JAINISM) ====================
        WorldScriptureBook(
            id = "jain_tattvartha",
            religion = WorldReligion.OTHERS,
            nameBn = "তত্ত্বার্থ সূত্র (জৈনধর্ম • সকল ১০ অধ্যায়)",
            originalName = "तत्त्वार्थसूत्र • Tattvartha Sutra",
            searchKeywords = "jain jainism tattvartha sutra umashvati ahimsa karma",
            languageBn = "সংস্কৃত",
            categoryBn = "জৈনধর্ম • মূল সর্বসম্মত শাস্ত্র",
            totalStructureBn = "১০টি অধ্যায় • ৩৫৭টি সূত্র",
            summaryBn = "জৈনধর্মের শ্বেতাম্বর ও দিগম্বর উভয় শাখার দ্বারা স্বীকৃত সম্পূর্ণ ১০ অধ্যায়ের মূল সূত্রগ্রন্থ।",
            chapters = joChapters("jain_tattvartha", 10)
        ),
        WorldScriptureBook(
            id = "jain_agamas",
            religion = WorldReligion.OTHERS,
            nameBn = "জৈন আগম: আচারঙ্গ, উত্তরধ্যায়ন (৩৬ অধ্যায়) ও কল্পসূত্র",
            originalName = "आचाराङ्ग व उत्तराध्ययन सूत्र • Jain Agamas",
            searchKeywords = "jain agama acharanga uttaradhyayana kalpasutra mahavira ahimsa",
            languageBn = "অর্ধমাগধী প্রাকৃত",
            categoryBn = "জৈনধর্ম • দ্বাদশাঙ্গ ও মূলসূত্র",
            totalStructureBn = "আচারঙ্গ, উত্তরধ্যায়ন ৩৬ অধ্যায়, সূত্রকৃতাঙ্গ ও কল্পসূত্র",
            summaryBn = "মহাবীরের অহিংসা, সত্য, অস্তেয়, ব্রহ্মচর্য ও অপরিগ্রহের মূল প্রাকৃত বাণী।",
            chapters = listOf(
                joCh("jain_agamas", 1, "আচারঙ্গ সূত্র — অহিংসা ও আত্মসংযম", "১ম অঙ্গ"),
                joCh("jain_agamas", 2, "উত্তরধ্যায়ন সূত্র (অধ্যায় ১–১৮)", "উত্তরধ্যায়ন ১–১৮"),
                joCh("jain_agamas", 3, "উত্তরধ্যায়ন সূত্র (অধ্যায় ১৯–৩৬)", "উত্তরধ্যায়ন ১৯–৩৬"),
                joCh("jain_agamas", 4, "সূত্রকৃতাঙ্গ, দশবৈকালিক ও কল্পসূত্র", "মূল ও ছেদসূত্র")
            )
        ),

        // ==================== জরথুস্ত্র / পারসিক ধর্ম (ZOROASTRIANISM) ====================
        WorldScriptureBook(
            id = "avesta_yasna",
            religion = WorldReligion.OTHERS,
            nameBn = "জেন্দ আবেস্তা: ইয়াসনা ও গাথা (সকল ৭২ হা)",
            originalName = "𐬀𐬬𐬌𐬯𐬙𐬀 • Yasna & Gathas (Zarathushtra)",
            searchKeywords = "avesta zend yasna gatha ahura mazda zoroastrian parsi",
            languageBn = "আবেস্তীয় (প্রাচীন ফারসি)",
            categoryBn = "জরথুস্ত্র ধর্ম • মূল গ্রন্থ (১/২)",
            totalStructureBn = "৭২টি হা (অধ্যায়) • ১৭টি পবিত্র গাথা (স্তোত্র)",
            summaryBn = "আহুরা মাজদা (সর্বজ্ঞ এক স্রষ্টা), সৎ চিন্তা-বাক্য-কর্ম ও জরথুস্ত্রের ১৭টি প্রাচীন গাথা।",
            chapters = listOf(
                joCh("avesta_yasna", 1, "ইয়াসনা ১–২৭ — আহুরা মাজদার প্রশস্তি ও পবিত্রতা", "ইয়াসনা ১–২৭"),
                joCh("avesta_yasna", 2, "গাথা ১: আহুনাভাইতি গাথা (ইয়াসনা ২৮–৩৪)", "ইয়াসনা ২৮–৩৪"),
                joCh("avesta_yasna", 3, "গাথা ২: উশতাভাইতি গাথা (ইয়াসনা ৪৩–৪৬)", "ইয়াসনা ৪৩–৪৬"),
                joCh("avesta_yasna", 4, "গাথা ৩–৫: স্পেন্তামাইনিউ, ভহুক্ষত্র ও বহিশ্তোইশতি গাথা (৪৭–৫৩)", "ইয়াসনা ৪৭–৫৩"),
                joCh("avesta_yasna", 5, "ইয়াসনা ৫৪–৭২ — প্রজ্ঞা, সত্য (আশা) ও ন্যায়", "ইয়াসনা ৫৪–৭২")
            )
        ),
        WorldScriptureBook(
            id = "avesta_vendidad_yasht",
            religion = WorldReligion.OTHERS,
            nameBn = "আবেস্তা: ভেন্দিদাদ (২২ অধ্যায়), ইয়াশত ও খোরদেহ আবেস্তা",
            originalName = "𐬬𐬍𐬛𐬀𐬉𐬬𐬀𐬛𐬀𐬙𐬀 • Vendidad, Yasht & Khordeh Avesta",
            searchKeywords = "vendidad yasht khordeh avesta zoroastrian",
            languageBn = "আবেস্তীয় / পাহলভি",
            categoryBn = "জরথুস্ত্র ধর্ম • মূল গ্রন্থ (২/২)",
            totalStructureBn = "ভেন্দিদাদ ২২ ফরগর্দ • ২১ ইয়াশত • খোরদেহ আবেস্তা",
            summaryBn = "পবিত্রতা, প্রকৃতি সংরক্ষণ, প্রার্থনা ও নৈতিক আইনের প্রাচীন জরথুস্ত্রীয় সংকলন।",
            chapters = listOf(
                joCh("avesta_vendidad_yasht", 1, "ভেন্দিদাদ ফরগর্দ ১–১১ (সৃষ্টি, কৃষি ও পবিত্রতা)", "ভেন্দিদাদ ১–১১"),
                joCh("avesta_vendidad_yasht", 2, "ভেন্দিদাদ ফরগর্দ ১২–২২ (আইন ও পরকাল)", "ভেন্দিদাদ ১২–২২"),
                joCh("avesta_vendidad_yasht", 3, "২১টি ইয়াশত ও খোরদেহ আবেস্তা (দৈনিক দোয়া)", "ইয়াশত ১–২১")
            )
        ),

        // ==================== তাওবাদ ও কনফুসীয় ও শিন্তো (EASTERN) ====================
        WorldScriptureBook(
            id = "tao_te_ching",
            religion = WorldReligion.OTHERS,
            nameBn = "তাও তে চিং (লাওৎসে • সকল ৮১ অধ্যায়)",
            originalName = "道德經 • Tao Te Ching",
            searchKeywords = "tao te ching laozi daoism taoism china",
            languageBn = "ধ্রুপদী চীনা",
            categoryBn = "তাওবাদ (Daoism)",
            totalStructureBn = "সকল ৮১টি অধ্যায় (তাও চিং ১–৩৭ + তে চিং ৩৮–৮১)",
            summaryBn = "লাওৎসের রচিত তাও তে চিং-এর প্রতিটি অধ্যায় (১ থেকে ৮১)—বিনয়, প্রজ্ঞা ও প্রকৃতির ভারসাম্য।",
            chapters = joChapters("tao_te_ching", 81)
        ),
        WorldScriptureBook(
            id = "confucius_analects",
            religion = WorldReligion.OTHERS,
            nameBn = "কনফুসিয়াসের অ্যানালেক্টস (সকল ২০ খণ্ড)",
            originalName = "論語 • Analects of Confucius",
            searchKeywords = "confucius analects lunyu ethics china",
            languageBn = "ধ্রুপদী চীনা",
            categoryBn = "কনফুসীয় দর্শন",
            totalStructureBn = "সকল ২০টি খণ্ড (৪৯৭টি অনুচ্ছেদ)",
            summaryBn = "সদাচার, পিতা-মাতার সেবা, প্রজ্ঞা, ন্যায়শাসন ও আত্মসমালোচনা বিষয়ে সম্পূর্ণ ২০ খণ্ড।",
            chapters = joChapters("confucius_analects", 20, "খণ্ড")
        ),
        WorldScriptureBook(
            id = "shinto_scriptures",
            religion = WorldReligion.OTHERS,
            nameBn = "কোজিকি ও নিহন শোকি (শিন্তো গ্রন্থ)",
            originalName = "古事記 • Kojiki & Nihon Shoki",
            searchKeywords = "shinto kojiki nihon shoki japan",
            languageBn = "প্রাচীন জাপানি",
            categoryBn = "শিন্তো ঐতিহ্য",
            totalStructureBn = "কোজিকি (৩ খণ্ড) ও নিহন শোকি",
            summaryBn = "জাপানের শিন্তো ঐতিহ্যের পবিত্রতা, কৃতজ্ঞতা ও প্রকৃতির সাথে সদ্ভাব বিষয়ক মূল গ্রন্থ।",
            chapters = listOf(
                joCh("shinto_scriptures", 1, "কোজিকি — কামিৎসুমাকি (১ম খণ্ড)", "কোজিকি ১"),
                joCh("shinto_scriptures", 2, "কোজিকি — নাকাৎসুমাকি ও শিমোৎসুমাকি (২য়–৩য় খণ্ড)", "কোজিকি ২–৩"),
                joCh("shinto_scriptures", 3, "নোরিতো (শিন্তো প্রার্থনাসমূহ) ও নিহন শোকি", "শিন্তো সংকলন")
            )
        )
    )
}
