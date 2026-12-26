package com.example.data.quran

object OfflineQuranFallbackCatalog {

    private val SURAH_ENGLISH_NAMES = listOf(
        "Al-Faatiha" to "The Opening",
        "Al-Baqara" to "The Cow",
        "Aal-i-Imraan" to "The Family of Imraan",
        "An-Nisaa" to "The Women",
        "Al-Maaida" to "The Table",
        "Al-An'aam" to "The Cattle",
        "Al-A'raaf" to "The Heights",
        "Al-Anfaal" to "The Spoils of War",
        "At-Tawba" to "The Repentance",
        "Yunus" to "Jonas",
        "Hud" to "Hud",
        "Yusuf" to "Joseph",
        "Ar-Ra'd" to "The Thunder",
        "Ibrahim" to "Abraham",
        "Al-Hijr" to "The Rock",
        "An-Nahl" to "The Bee",
        "Al-Israa" to "The Night Journey",
        "Al-Kahf" to "The Cave",
        "Maryam" to "Mary",
        "Taa-Haa" to "Taa-Haa",
        "Al-Anbiyaa" to "The Prophets",
        "Al-Hajj" to "The Pilgrimage",
        "Al-Muminoon" to "The Believers",
        "An-Noor" to "The Light",
        "Al-Furqaan" to "The Criterion",
        "Ash-Shu'araa" to "The Poets",
        "An-Naml" to "The Ant",
        "Al-Qasas" to "The Stories",
        "Al-Ankaboot" to "The Spider",
        "Ar-Room" to "The Romans",
        "Luqman" to "Luqman",
        "As-Sajda" to "The Prostration",
        "Al-Ahzaab" to "The Clans",
        "Saba" to "Sheba",
        "Faatir" to "The Originator",
        "Yaseen" to "Yaseen",
        "As-Saaffaat" to "Those drawn up in Ranks",
        "Saad" to "The letter Saad",
        "Az-Zumar" to "The Groups",
        "Ghafir" to "The Forgiver",
        "Fussilat" to "Explained in detail",
        "Ash-Shura" to "Consultation",
        "Az-Zukhruf" to "Ornaments of gold",
        "Ad-Dukhaan" to "The Smoke",
        "Al-Jaathiya" to "Crouching",
        "Al-Ahqaf" to "The Dunes",
        "Muhammad" to "Muhammad",
        "Al-Fath" to "The Victory",
        "Al-Hujuraat" to "The Inner Apartments",
        "Qaaf" to "The letter Qaaf",
        "Adh-Dhaariyat" to "The Winnowing Winds",
        "At-Tur" to "The Mount",
        "An-Najm" to "The Star",
        "Al-Qamar" to "The Moon",
        "Ar-Rahmaan" to "The Beneficent",
        "Al-Waaqia" to "The Inevitable",
        "Al-Hadid" to "The Iron",
        "Al-Mujaadila" to "The Pleading Woman",
        "Al-Hashr" to "The Exile",
        "Al-Mumtahana" to "She that is to be examined",
        "As-Saff" to "The Ranks",
        "Al-Jumu'a" to "Friday",
        "Al-Munaafiqoon" to "The Hypocrites",
        "At-Taghaabun" to "Mutual Disillusion",
        "At-Talaaq" to "Divorce",
        "At-Tahrim" to "The Prohibition",
        "Al-Mulk" to "The Sovereignty",
        "Al-Qalam" to "The Pen",
        "Al-Haaqqa" to "The Reality",
        "Al-Ma'aarij" to "The Ascending Stairways",
        "Nooh" to "Noah",
        "Al-Jinn" to "The Jinn",
        "Al-Muzzammil" to "The Enshrouded One",
        "Al-Muddaththir" to "The Cloaked One",
        "Al-Qiyaama" to "The Resurrection",
        "Al-Insaan" to "Man",
        "Al-Mursalaat" to "The Emissaries",
        "An-Naba" to "The Announcement",
        "An-Naazi'aat" to "Those who drag forth",
        "Abasa" to "He frowned",
        "At-Takwir" to "The Overthrowing",
        "Al-Infitaar" to "The Cleaving",
        "Al-Mutaffifin" to "Defrauding",
        "Al-Inshiqaaq" to "The Splitting Open",
        "Al-Burooj" to "The Constellations",
        "At-Taariq" to "The Morning Star",
        "Al-A'laa" to "The Most High",
        "Al-Ghaashiya" to "The Overwhelming",
        "Al-Fajr" to "The Dawn",
        "Al-Balad" to "The City",
        "Ash-Shams" to "The Sun",
        "Al-Lail" to "The Night",
        "Ad-Dhuhaa" to "The Morning Hours",
        "Ash-Sharh" to "The Consolation",
        "At-Tin" to "The Fig",
        "Al-Alaq" to "The Clot",
        "Al-Qadr" to "The Power, Fate",
        "Al-Bayyina" to "The Evidence",
        "Az-Zalzala" to "The Earthquake",
        "Al-Aadiyaat" to "The Chargers",
        "Al-Qaari'a" to "The Calamity",
        "At-Takaathur" to "Competition",
        "Al-Asr" to "The Declining Day",
        "Al-Humaza" to "The Traducer",
        "Al-Fil" to "The Elephant",
        "Quraish" to "Quraish",
        "Al-Maa'un" to "Almsgiving",
        "Al-Kawthar" to "Abundance",
        "Al-Kaafiroon" to "The Disbelievers",
        "An-Nasr" to "Divine Support",
        "Al-Masad" to "The Palm Fibre",
        "Al-Ikhlaas" to "Sincerity",
        "Al-Falaq" to "The Dawn",
        "An-Naas" to "Mankind"
    )

    private val AYAH_COUNTS = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
        123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
        112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
        34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
        54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
        60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
        14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
        28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
        15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
        11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
        5, 4, 5, 6
    )

    private val MEDINAN_SURAHS = setOf(
        2, 3, 4, 5, 8, 9, 13, 22, 24, 33, 47, 48, 49, 55, 57,
        58, 59, 60, 61, 62, 63, 64, 65, 66, 76, 98, 99, 110
    )

    val BUNDLED_114_SURAH_META: List<SurahMeta> by lazy {
        (1..114).map { num ->
            val (en, tr) = SURAH_ENGLISH_NAMES[num - 1]
            SurahMeta(
                number = num,
                nameArabic = "سورة ${surahNameBn(num)}",
                nameEnglish = en,
                meaningEnglish = tr,
                ayahCount = AYAH_COUNTS[num - 1],
                revelationType = if (num in MEDINAN_SURAHS) "Medinan" else "Meccan"
            )
        }
    }

    private fun ayah(
        surahNo: Int,
        numInSurah: Int,
        ar: String,
        bn: String
    ): QuranReaderAyah = QuranReaderAyah(
        numberInSurah = numInSurah,
        surahNumber = surahNo,
        surahNameBn = surahNameBn(surahNo),
        arabicText = ar,
        banglaText = bn,
        audioUrl = ""
    )

    fun hasBundledText(surahNumber: Int): Boolean =
        surahNumber in setOf(1, 103, 108, 109, 110, 111, 112, 113, 114)

    fun getBundledSurahAyahs(surahNumber: Int): List<QuranReaderAyah> = when (surahNumber) {
        1 -> listOf(
            ayah(1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।"),
            ayah(1, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "যাবতীয় প্রশংসা আল্লাহ তাআলার জন্য, যিনি সকল সৃষ্টি জগতের পালনকর্তা।"),
            ayah(1, 3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "যিনি পরম করুণাময়, অতি দয়ালু।"),
            ayah(1, 4, "مَٰلِكِ يَوْمِ ٱلدِّينِ", "যিনি বিচার দিনের মালিক।"),
            ayah(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "আমরা একমাত্র আপনারই ইবাদত করি এবং শুধুমাত্র আপনারই সাহায্য প্রার্থনা করি।"),
            ayah(1, 6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "আমাদেরকে সরল-সঠিক পথ প্রদর্শন করুন।"),
            ayah(1, 7, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "তাদের পথ, যাদের ওপর আপনি অনুগ্রহ করেছেন; তাদের পথ নয় যাদের ওপর গজব পতিত হয়েছে এবং যারা পথভ্রষ্ট হয়েছে।")
        )
        103 -> listOf(
            ayah(103, 1, "وَٱلْعَصْرِ", "কালের শপথ!"),
            ayah(103, 2, "إِنَّ ٱلْإِنسَٰنَ لَفِى خُسْرٍ", "নিশ্চয়ই সমস্ত মানুষ ক্ষতির মধ্যে নিপতিত রয়েছে।"),
            ayah(103, 3, "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّٰلِحَٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ", "তবে তারা ব্যতীত—যারা ঈমান এনেছে, সৎকর্ম করেছে এবং পরস্পরকে সত্যের ও ধৈর্যের উপদেশ দিয়েছে।")
        )
        108 -> listOf(
            ayah(108, 1, "إِنَّآ أَعْطَيْنَٰكَ ٱلْكَوْثَرَ", "নিশ্চয়ই আমি আপনাকে কাউসার দান করেছি।"),
            ayah(108, 2, "فَصَلِّ لِرَبِّكَ وَٱنْحَرْ", "অতএব আপনার প্রতিপালকের উদ্দেশ্যে নামায আদায় করুন এবং কুরবানী করুন।"),
            ayah(108, 3, "إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ", "নিশ্চয়ই আপনার প্রতি বিদ্বেষ পোষণকারীই নির্বংশ।")
        )
        109 -> listOf(
            ayah(109, 1, "قُلْ يَٰٓأَيُّهَا ٱلْكَٰفِرُونَ", "বলুন, হে কাফিরগণ!"),
            ayah(109, 2, "لَآ أَعْبُدُ مَا تَعْبُدُونَ", "তোমরা যার ইবাদত করো আমি তার ইবাদত করি না।"),
            ayah(109, 3, "وَلَآ أَنتُمْ عَٰبِدُونَ مَآ أَعْبُدُ", "এবং তোমরাও তাঁর ইবাদতকারী নও যাঁর ইবাদত আমি করি।"),
            ayah(109, 4, "وَلَآ أَنَا۠ عَابِدٌ مَّا عَبَدتُّمْ", "আর তোমরা যার ইবাদত করেছ আমি কখনো তার ইবাদতকারী নই।"),
            ayah(109, 5, "وَلَآ أَنتُمْ عَٰبِدُونَ مَآ أَعْبُدُ", "এবং তোমরাও তাঁর ইবাদতকারী নও যাঁর ইবাদত আমি করি।"),
            ayah(109, 6, "لَكُمْ دِينُكُمْ وَلِىَ دِينِ", "তোমাদের দীন তোমাদের জন্য এবং আমার দীন আমার জন্য।")
        )
        110 -> listOf(
            ayah(110, 1, "إِذَا جَآءَ نَصْرُ ٱللَّهِ وَٱلْفَتْحُ", "যখন আল্লাহর সাহায্য ও বিজয় আসবে,"),
            ayah(110, 2, "وَرَأَيْتَ ٱلنَّاسَ يَدْخُلُونَ فِى دِينِ ٱللَّهِ أَفْوَاجًا", "এবং আপনি মানুষদের দেখবেন দলে দলে আল্লাহর দীনে প্রবেশ করছে,"),
            ayah(110, 3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَٱسْتَغْفِرْهُ ۚ إِنَّهُۥ كَانَ تَوَّابًۢا", "তখন আপনার প্রতিপালকের প্রশংসাসহ পবিত্রতা ঘোষণা করুন এবং তাঁর কাছে ক্ষমা প্রার্থনা করুন; নিশ্চয়ই তিনি অত্যন্ত তওবা কবুলকারী।")
        )
        111 -> listOf(
            ayah(111, 1, "تَبَّتْ يَدَآ أَبِى لَهَبٍ وَتَبَّ", "ধ্বংস হোক আবু লাহাবের দুই হাত এবং সে নিজেও ধ্বংস হয়েছে।"),
            ayah(111, 2, "مَآ أَغْنَىٰ عَنْهُ مَالُهُۥ وَمَا كَسَبَ", "তার ধন-সম্পদ ও যা সে অর্জন করেছে তা তার কোনো কাজে আসেনি।"),
            ayah(111, 3, "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", "অচিরেই সে প্রবেশ করবে লেলিহান অগ্নিতে।"),
            ayah(111, 4, "وَٱمْرَأَتُهُۥ حَمَّالَةَ ٱلْحَطَبِ", "এবং তার স্ত্রীও—যে ইন্ধন বহনকারিণী;"),
            ayah(111, 5, "فِى جِيدِهَا حَبْلٌ مِّن مَّسَدٍۢ", "তার গলায় থাকবে পাকানো খেজুর পাতার রশি।")
        )
        112 -> listOf(
            ayah(112, 1, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "বলুন, তিনিই আল্লাহ—এক ও অদ্বিতীয়।"),
            ayah(112, 2, "ٱللَّهُ ٱلصَّمَدُ", "আল্লাহ অমুখাপেক্ষী (সকলে তাঁর ওপর নির্ভরশীল)।"),
            ayah(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "তিনি কাউকে জন্ম দেননি এবং কারো থেকে জন্মও নেননি।"),
            ayah(112, 4, "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ", "এবং তাঁর সমতুল্য আর কেউই নেই।")
        )
        113 -> listOf(
            ayah(113, 1, "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "বলুন, আমি আশ্রয় প্রার্থনা করছি ভোরের পালনকর্তার নিকট,"),
            ayah(113, 2, "مِن شَرِّ مَا خَلَقَ", "তিনি যা সৃষ্টি করেছেন তার অনিষ্ট হতে,"),
            ayah(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "এবং অন্ধকার রাতের অনিষ্ট হতে যখন তা গভীর হয়,"),
            ayah(113, 4, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ", "এবং গ্রন্থিতে ফুঁকদানকারী জাদুকরদের অনিষ্ট হতে,"),
            ayah(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "এবং হিংসুকের অনিষ্ট হতে যখন সে হিংসা করে।")
        )
        114 -> listOf(
            ayah(114, 1, "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "বলুন, আমি আশ্রয় প্রার্থনা করছি মানুষের প্রতিপালকের নিকট,"),
            ayah(114, 2, "مَلِكِ ٱلنَّاسِ", "মানুষের অধিপতির নিকট,"),
            ayah(114, 3, "إِلَٰهِ ٱلنَّاسِ", "মানুষের উপাস্যের নিকট,"),
            ayah(114, 4, "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "আত্মগোপনকারী কুমন্ত্রণাদাতার অনিষ্ট হতে,"),
            ayah(114, 5, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "যে মানুষের অন্তরে কুমন্ত্রণা দেয়,"),
            ayah(114, 6, "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "জ্বিনের মধ্য থেকে এবং মানুষের মধ্য থেকে।")
        )
        else -> emptyList()
    }
}
