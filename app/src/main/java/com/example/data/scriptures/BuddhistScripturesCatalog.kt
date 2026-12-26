package com.example.data.scriptures

private fun bCh(bookId: String, num: Int, titleBn: String, note: String) =
    ScriptureChapter(id = "${bookId}_c$num", number = num, titleBn = titleBn, refRangeNote = note)

private fun bSeq(bookId: String, count: Int, prefix: String, refPrefix: String) =
    (1..count).map { bCh(bookId, it, "$prefix $it", "$refPrefix $it") }

object BuddhistScripturesCatalog {

    // All 26 Dhammapada Vaggas with exact verse ranges for SuttaCentral API (dhp1-20, etc.)
    data class DhpVaggaMeta(val num: Int, val titleBn: String, val startVerse: Int, val endVerse: Int)

    val dhammapadaVaggas: List<DhpVaggaMeta> = listOf(
        DhpVaggaMeta(1, "যমক বর্গ", 1, 20),
        DhpVaggaMeta(2, "অপ্পমাদ বর্গ", 21, 32),
        DhpVaggaMeta(3, "চিত্ত বর্গ", 33, 43),
        DhpVaggaMeta(4, "পুপ্ফ বর্গ", 44, 59),
        DhpVaggaMeta(5, "বাল বর্গ", 60, 75),
        DhpVaggaMeta(6, "পণ্ডিত বর্গ", 76, 89),
        DhpVaggaMeta(7, "অরহন্ত বর্গ", 90, 99),
        DhpVaggaMeta(8, "সহস্স বর্গ", 100, 115),
        DhpVaggaMeta(9, "পাপ বর্গ", 116, 128),
        DhpVaggaMeta(10, "দণ্ড বর্গ", 129, 145),
        DhpVaggaMeta(11, "জরা বর্গ", 146, 156),
        DhpVaggaMeta(12, "অত্ত বর্গ", 157, 166),
        DhpVaggaMeta(13, "লোক বর্গ", 167, 178),
        DhpVaggaMeta(14, "বুদ্ধ বর্গ", 179, 196),
        DhpVaggaMeta(15, "সুখ বর্গ", 197, 208),
        DhpVaggaMeta(16, "পিয় বর্গ", 209, 220),
        DhpVaggaMeta(17, "ক্রোধ বর্গ", 221, 234),
        DhpVaggaMeta(18, "মল বর্গ", 235, 255),
        DhpVaggaMeta(19, "ধম্মট্ঠ বর্গ", 256, 272),
        DhpVaggaMeta(20, "মগ্গ বর্গ", 273, 289),
        DhpVaggaMeta(21, "পকিন্নক বর্গ", 290, 305),
        DhpVaggaMeta(22, "নিরয় বর্গ", 306, 319),
        DhpVaggaMeta(23, "নাগ বর্গ", 320, 333),
        DhpVaggaMeta(24, "তণ্হা বর্গ", 334, 359),
        DhpVaggaMeta(25, "ভিক্খু বর্গ", 360, 382),
        DhpVaggaMeta(26, "ব্রাহ্মণ বর্গ", 383, 423)
    )

    val books: List<WorldScriptureBook> = listOf(
        // ==================== সুত্ত পিটক — খুদ্দক নিকায় ====================
        WorldScriptureBook(
            id = "dhammapada",
            religion = WorldReligion.BUDDHISM,
            nameBn = "ধম্মপদ (সকল ২৬ বর্গ • ৪২৩ গাথা)",
            originalName = "धम्मपद • Dhammapada",
            searchKeywords = "dhammapada buddha buddhist boddo pali tripitaka gatha vagga",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (২/১৫)",
            totalStructureBn = "২৬টি বর্গ • সম্পূর্ণ ৪২৩টি গাথা",
            summaryBn = "১ম যমক বর্গ থেকে ২৬তম ব্রাহ্মণ বর্গ পর্যন্ত ধম্মপদের সম্পূর্ণ ৪২৩টি গাথা কোনোটি বাদ না দিয়ে পড়ুন।",
            chapters = dhammapadaVaggas.map { v ->
                bCh("dhammapada", v.num, "${v.num}. ${v.titleBn}", "গাথা ${v.startVerse}–${v.endVerse}")
            }
        ),
        WorldScriptureBook(
            id = "khuddakapatha",
            religion = WorldReligion.BUDDHISM,
            nameBn = "খুদ্দকপাঠ (৯টি সূত্র)",
            originalName = "खुद्दकपाठ • Khuddakapatha",
            searchKeywords = "khuddakapatha mangala ratana metta sutta buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (১/১৫)",
            totalStructureBn = "৯টি মৌলিক পাঠ ও সূত্র",
            summaryBn = "ত্রিশরণ, দশশীল, মঙ্গল সূত্র, রতন সূত্র ও করণীয় মেত্ত সূত্রের প্রামাণিক সংকলন।",
            chapters = listOf(
                bCh("khuddakapatha", 1, "শরণত্তয় ও দশসিক্খাপদ (শরণ ও দশ শীল)", "খুদ্দকপাঠ ১–২"),
                bCh("khuddakapatha", 2, "দ্বত্তিংসাকার, কুমারপঞ্ঞ ও মঙ্গল সূত্র", "খুদ্দকপাঠ ৩–৫"),
                bCh("khuddakapatha", 3, "রতন, তিরোকুড্ড, নিধিকণ্ড ও করণীয় মেত্ত সূত্র", "খুদ্দকপাঠ ৬–৯")
            )
        ),
        WorldScriptureBook(
            id = "udana",
            religion = WorldReligion.BUDDHISM,
            nameBn = "উদান (সকল ৮ বর্গ • ৮০ সূত্র)",
            originalName = "उदान • Udana",
            searchKeywords = "udana khuddaka nikaya bodhi nirvana buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (৩/১৫)",
            totalStructureBn = "৮টি বর্গ • ৮০টি উদান",
            summaryBn = "বুদ্ধের অনুপ্রেরণাদায়ক বাণী ও অজাত-অভূত পরম সত্যের বর্ণনা (৮ বর্গে ৮০টি সূত্র)।",
            chapters = bSeq("udana", 8, "বর্গ", "উদান বর্গ")
        ),
        WorldScriptureBook(
            id = "itivuttaka",
            religion = WorldReligion.BUDDHISM,
            nameBn = "ইতিবুত্তক (সকল ৪ নিপাত • ১১২ সূত্র)",
            originalName = "इतिवुत्तक • Itivuttaka",
            searchKeywords = "itivuttaka nipata khuddaka buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (৪/১৫)",
            totalStructureBn = "৪টি নিপাত • ১১২টি সূত্র",
            summaryBn = "একক, দুক, তিক ও চতুক্ক নিপাতে ১১২টি ক্ষুদ্র ও সারগর্ভ বুদ্ধবাণী।",
            chapters = bSeq("itivuttaka", 4, "নিপাত", "ইতিবুত্তক নিপাত")
        ),
        WorldScriptureBook(
            id = "sutta_nipata",
            religion = WorldReligion.BUDDHISM,
            nameBn = "সুত্ত নিপাত (সকল ৫ বর্গ)",
            originalName = "सुत्तनिपात • Sutta Nipata",
            searchKeywords = "sutta nipata uraga cula maha atthaka parayana buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (৫/১৫)",
            totalStructureBn = "৫টি বর্গ • ৭২টি সূত্র",
            summaryBn = "পালি সাহিত্যের প্রাচীনতম অংশগুলোর অন্যতম—মঙ্গল, মেত্তা, ধনিয় ও খগ্গবিসাণ সূত্রসহ ৫ বর্গ।",
            chapters = listOf(
                bCh("sutta_nipata", 1, "১. উরগ বর্গ (১২ সূত্র)", "সুত্ত নিপাত ১.১–১২"),
                bCh("sutta_nipata", 2, "২. চূল বর্গ (১৪ সূত্র)", "সুত্ত নিপাত ২.১–১৪"),
                bCh("sutta_nipata", 3, "৩. মহা বর্গ (১২ সূত্র)", "সুত্ত নিপাত ৩.১–১২"),
                bCh("sutta_nipata", 4, "৪. অট্ঠক বর্গ (১৬ সূত্র)", "সুত্ত নিপাত ৪.১–১৬"),
                bCh("sutta_nipata", 5, "৫. পারায়ণ বর্গ (১৬ পারায়ণ সূত্র)", "সুত্ত নিপাত ৫.১–১৬")
            )
        ),
        WorldScriptureBook(
            id = "jataka_complete",
            religion = WorldReligion.BUDDHISM,
            nameBn = "জাতক (সকল ২২ নিপাত • ৫৪৭ কাহিনি)",
            originalName = "जातक • Jataka Stories",
            searchKeywords = "jataka 547 stories nipata bodhisattva buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (১০/১৫)",
            totalStructureBn = "২২টি নিপাত • ৫৪৭টি জাতক",
            summaryBn = "সততা, ত্যাগ, দান, প্রজ্ঞা ও ক্ষমার শিক্ষামূলক ৫৪৭টি জাতক কাহিনির সম্পূর্ণ ২২টি নিপাত।",
            chapters = bSeq("jataka_complete", 22, "নিপাত", "জাতক নিপাত")
        ),
        WorldScriptureBook(
            id = "khuddaka_others",
            religion = WorldReligion.BUDDHISM,
            nameBn = "বিমানবত্থু, পেতবত্থু, থের-থেরীগাথা ও অবশিষ্ট খুদ্দক",
            originalName = "विमानवत्थु, थेरगाथा, निद्देस, बुद्धवंस",
            searchKeywords = "vimanavatthu petavatthu theragatha therigatha niddesa patisambhidamagga apadana buddhavamsa cariyapitaka",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক • খুদ্দক নিকায় (৬–১৫/১৫)",
            totalStructureBn = "খুদ্দক নিকায়ের অবশিষ্ট ৯টি গ্রন্থ",
            summaryBn = "বিমানবত্থু, পেতবত্থু, থেরগাথা, থেরীগাথা, নিদ্দেস, পটিসম্ভিদামগ্গ, অপদান, বুদ্ধবংস ও চরিয়াপিটক।",
            chapters = listOf(
                bCh("khuddaka_others", 1, "বিমানবত্থু ও পেতবত্থু (কর্মফলের বিবরণ)", "খুদ্দক ৬–৭"),
                bCh("khuddaka_others", 2, "থেরগাথা ও থেরীগাথা (স্থবির-স্থবিরাদের গাথা)", "খুদ্দক ৮–৯"),
                bCh("khuddaka_others", 3, "মহানিদ্দেস, চূলনিদ্দেস ও পটিসম্ভিদামগ্গ", "খুদ্দক ১১–১২"),
                bCh("khuddaka_others", 4, "অপদান, বুদ্ধবংস ও চরিয়াপিটক", "খুদ্দক ১৩–১৫")
            )
        ),

        // ==================== সুত্ত পিটক — ৪ প্রধান নিকায় ====================
        WorldScriptureBook(
            id = "digha_nikaya",
            religion = WorldReligion.BUDDHISM,
            nameBn = "দীঘ নিকায় (সকল ৩ বর্গ • ৩৪ সূত্র)",
            originalName = "दीघनिकाय • Digha Nikaya",
            searchKeywords = "digha nikaya brahmajala samannaphala mahaparinibbana cakkavatti buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক (দীর্ঘ সূত্র)",
            totalStructureBn = "৩টি বর্গ • ৩৪টি দীর্ঘ সূত্র",
            summaryBn = "শীলক্খন্ধবগ্গ, মহাবগ্গ ও পাথিকবগ্গ—৩৪টি দীর্ঘ সূত্রের সম্পূর্ণ সংকলন (ভবিষ্যৎ বুদ্ধ মৈত্রেয় প্রসঙ্গসহ)।",
            chapters = listOf(
                bCh("digha_nikaya", 1, "১. শীলক্খন্ধবগ্গ (সূত্র ১–১৩)", "দীঘ নিকায় ১–১৩"),
                bCh("digha_nikaya", 2, "২. মহাবগ্গ (মহাপরিনিব্বান সূত্রসহ ১৪–২৩)", "দীঘ নিকায় ১৪–২৩"),
                bCh("digha_nikaya", 3, "৩. পাথিকবগ্গ (চক্কবত্তি ও সিগালবাদসহ ২৪–৩৪)", "দীঘ নিকায় ২৪–৩৪")
            )
        ),
        WorldScriptureBook(
            id = "majjhima_nikaya",
            religion = WorldReligion.BUDDHISM,
            nameBn = "মজ্ঝিম নিকায় (সকল ১৫ বর্গ • ১৫২ সূত্র)",
            originalName = "मज्झिमनिकाय • Majjhima Nikaya",
            searchKeywords = "majjhima nikaya satipatthana ariyapariyesana pannasaka buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক (মধ্যম সূত্র)",
            totalStructureBn = "৩ পণ্ণাসক • ১৫টি বর্গ • ১৫২টি সূত্র",
            summaryBn = "মধ্যম দৈর্ঘ্যের ১৫২টি গুরুত্বপূর্ণ সূত্র—সতিপট্ঠান, অরিয়পরিয়েসনা ও আনন্দ-বুদ্ধ সংলাপ।",
            chapters = bSeq("majjhima_nikaya", 15, "বর্গ", "মজ্ঝিম নিকায় বর্গ")
        ),
        WorldScriptureBook(
            id = "samyutta_nikaya",
            religion = WorldReligion.BUDDHISM,
            nameBn = "সংযুক্ত নিকায় (সকল ৫ বর্গ • ৫৬ সংযুক্ত)",
            originalName = "संयुत्तनिकाय • Samyutta Nikaya",
            searchKeywords = "samyutta nikaya dhammacakkappavattana vagga buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক (বিষয়ভিত্তিক সূত্র)",
            totalStructureBn = "৫টি বর্গ • ৫৬টি সংযুক্ত • ২,৮৮৯টি সূত্র",
            summaryBn = "ধর্মচক্র প্রবর্তন সূত্র, প্রতীত্যসমুৎপাদ, পঞ্চস্কন্ধ ও চতুরার্য সত্যের সম্পূর্ণ ৫ বর্গ।",
            chapters = listOf(
                bCh("samyutta_nikaya", 1, "১. সগাথাবগ্গ (সংযুক্ত ১–১১)", "সংযুক্ত ১–১১"),
                bCh("samyutta_nikaya", 2, "২. নিদানবগ্গ (সংযুক্ত ১২–২১)", "সংযুক্ত ১২–২১"),
                bCh("samyutta_nikaya", 3, "৩. খন্ধবগ্গ (সংযুক্ত ২২–৩৪)", "সংযুক্ত ২২–৩৪"),
                bCh("samyutta_nikaya", 4, "৪. সলায়তনবগ্গ (সংযুক্ত ৩৫–৪৪)", "সংযুক্ত ৩৫–৪৪"),
                bCh("samyutta_nikaya", 5, "৫. মহাবগ্গ (অষ্টাঙ্গিক মার্গ ও সত্য ৫৬)", "সংযুক্ত ৪৫–৫৬")
            )
        ),
        WorldScriptureBook(
            id = "anguttara_nikaya",
            religion = WorldReligion.BUDDHISM,
            nameBn = "অঙ্গুত্তর নিকায় (সকল ১১ নিপাত)",
            originalName = "अङ्गुत्तरनिकाय • Anguttara Nikaya",
            searchKeywords = "anguttara nikaya kalama sutta nipata buddhist",
            languageBn = "পালি",
            categoryBn = "সুত্ত পিটক (সংখ্যাভিত্তিক সূত্র)",
            totalStructureBn = "১১টি নিপাত (একক থেকে একাদশ)",
            summaryBn = "সংখ্যা অনুযায়ী সাজানো কালাম সূত্রসহ ১১টি সম্পূর্ণ নিপাত।",
            chapters = bSeq("anguttara_nikaya", 11, "নিপাত", "অঙ্গুত্তর নিপাত")
        ),

        // ==================== বিনয় ও অভিধম্ম পিটক ====================
        WorldScriptureBook(
            id = "vinaya_pitaka_complete",
            religion = WorldReligion.BUDDHISM,
            nameBn = "বিনয় পিটক (সকল ৫টি গ্রন্থ)",
            originalName = "विनयपिटक • Complete Vinaya Pitaka",
            searchKeywords = "vinaya pitaka parajika pacittiya mahavagga cullavagga parivara buddhist",
            languageBn = "পালি",
            categoryBn = "ত্রিপিটক • বিনয় পিটক",
            totalStructureBn = "৫টি গ্রন্থ (সুত্তবিভঙ্গ, মহাবগ্গ, চুল্লবগ্গ, পরিবার)",
            summaryBn = "ভিক্ষু-ভিক্ষুণী শৃঙ্খলা, পাতিমোক্ষ, মহাবগ্গের ১০ খন্ধক, চুল্লবগ্গের ১২ খন্ধক ও পরিবার।",
            chapters = listOf(
                bCh("vinaya_pitaka_complete", 1, "১. পারাজিক পালি (ভিক্ষু শৃঙ্খলা)", "বিনয় ১"),
                bCh("vinaya_pitaka_complete", 2, "২. পাচিত্তিয় ও ভিক্ষুণী বিভঙ্গ", "বিনয় ২"),
                bCh("vinaya_pitaka_complete", 3, "৩. মহাবগ্গ (সকল ১০ খন্ধক)", "বিনয় ৩"),
                bCh("vinaya_pitaka_complete", 4, "৪. চুল্লবগ্গ (সকল ১২ খন্ধক)", "বিনয় ৪"),
                bCh("vinaya_pitaka_complete", 5, "৫. পরিবার (১৯ অধ্যায় সংক্ষিপ্তসার)", "বিনয় ৫")
            )
        ),
        WorldScriptureBook(
            id = "abhidhamma_pitaka_complete",
            religion = WorldReligion.BUDDHISM,
            nameBn = "অভিধম্ম পিটক (সকল ৭টি গ্রন্থ)",
            originalName = "अभिधम्मपिटक • Complete Abhidhamma Pitaka",
            searchKeywords = "abhidhamma dhammasangani vibhanga dhatukatha puggalapannatti kathavatthu yamaka patthana",
            languageBn = "পালি",
            categoryBn = "ত্রিপিটক • অভিধম্ম পিটক",
            totalStructureBn = "সম্পূর্ণ ৭টি গ্রন্থ",
            summaryBn = "ধম্মসঙ্গনী থেকে মহাপট্ঠান পর্যন্ত অভিধম্ম পিটকের সকল ৭টি দার্শনিক গ্রন্থ।",
            chapters = listOf(
                bCh("abhidhamma_pitaka_complete", 1, "১. ধম্মসঙ্গনী (চিত্ত ও চৈতসিকের সংকলন)", "অভিধম্ম ১"),
                bCh("abhidhamma_pitaka_complete", 2, "২. বিভঙ্গ (১৮টি বিশ্লেষণ)", "অভিধম্ম ২"),
                bCh("abhidhamma_pitaka_complete", 3, "৩. ধাতুকথা ও ৪. পুগ্গলপঞ্ঞত্তি", "অভিধম্ম ৩–৪"),
                bCh("abhidhamma_pitaka_complete", 4, "৫. কথাবত্থু (২৩টি বিতর্ক বর্গ)", "অভিধম্ম ৫"),
                bCh("abhidhamma_pitaka_complete", 5, "৬. যমক (১০টি যমক বিশ্লেষণ)", "অভিধম্ম ৬"),
                bCh("abhidhamma_pitaka_complete", 6, "৭. পট্ঠান (২৪টি প্রত্যয় ও মহাপ্রকরণ)", "অভিধম্ম ৭")
            )
        ),
        WorldScriptureBook(
            id = "mahayana_sutras",
            religion = WorldReligion.BUDDHISM,
            nameBn = "মহাযান মূল সূত্র (প্রজ্ঞাপারমিতা ও সদ্ধর্মপুণ্ডরীক)",
            originalName = "महायान सूत्र • Core Mahayana Sutras",
            searchKeywords = "mahayana heart sutra diamond sutra lotus sutra buddhist",
            languageBn = "সংস্কৃত / তিব্বতি",
            categoryBn = "মহাযান বৌদ্ধ গ্রন্থ",
            totalStructureBn = "হৃদয় সূত্র, বজ্রচ্ছেদিকা ও সদ্ধর্মপুণ্ডরীক সূত্র",
            summaryBn = "মহাযান বৌদ্ধ ঐতিহ্যের সর্বাধিক পঠিত তিনটি মৌলিক সূত্র ও তার বাংলা তাৎপর্য।",
            chapters = listOf(
                bCh("mahayana_sutras", 1, "প্রজ্ঞাপারমিতা হৃদয় সূত্র (হার্ট সূত্র)", "হৃদয় সূত্র"),
                bCh("mahayana_sutras", 2, "বজ্রচ্ছেদিকা প্রজ্ঞাপারমিতা (ডায়মন্ড সূত্র)", "বজ্রচ্ছেদিকা"),
                bCh("mahayana_sutras", 3, "সদ্ধর্মপুণ্ডরীক সূত্র (লোটাস সূত্র — ২৮ অধ্যায়)", "লোটাস সূত্র")
            )
        )
    )
}
