package com.example.data.hadith

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class HadithChapter(
    val id: String,
    val number: Int,
    val titleBn: String,
    val titleEn: String,
    val approxRangeNote: String
)

@Immutable
data class HadithBook(
    val id: String,
    val number: Int,
    val nameBn: String,
    val nameAr: String,
    val nameEn: String,
    val compilerBn: String,
    val compilerEra: String,
    val totalHadithCountBn: String,
    val isSihahSittah: Boolean,
    val authenticityNoteBn: String,
    val descriptionBn: String,
    val editionNoteBn: String,
    val chapters: List<HadithChapter>
)

@Immutable
data class LibraryHadithItem(
    val hadithNumber: String,
    val chapterTitleBn: String,
    val narratorBn: String,
    val arabicText: String,
    val banglaTranslation: String,
    val gradingBn: String,
    val shortExplanationBn: String
)

@Immutable
data class HadithChapterBatchResult(
    val summaryBn: String,
    val editionNoteBn: String,
    val hadiths: List<LibraryHadithItem>
)

object HadithJsonCodec {
    fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start in 0 until end) raw.substring(start, end + 1) else raw.trim()
    }

    fun parseChaptersJson(jsonStr: String): List<HadithChapter> {
        return try {
            val arr = JSONArray(jsonStr)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                HadithChapter(
                    id = obj.optString("id"),
                    number = obj.optInt("number", i + 1),
                    titleBn = obj.optString("titleBn"),
                    titleEn = obj.optString("titleEn"),
                    approxRangeNote = obj.optString("approxRangeNote")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseBatch(jsonStr: String): HadithChapterBatchResult {
        val obj = JSONObject(extractJsonObject(jsonStr))
        val arr = obj.optJSONArray("hadiths") ?: JSONArray()
        val list = (0 until arr.length()).mapNotNull { i ->
            val item = arr.optJSONObject(i) ?: return@mapNotNull null
            LibraryHadithItem(
                hadithNumber = item.optString("hadithNumber"),
                chapterTitleBn = item.optString("chapterTitleBn"),
                narratorBn = item.optString("narratorBn"),
                arabicText = item.optString("arabicText"),
                banglaTranslation = item.optString("banglaTranslation"),
                gradingBn = item.optString("gradingBn"),
                shortExplanationBn = item.optString("shortExplanationBn")
            )
        }
        return HadithChapterBatchResult(
            summaryBn = obj.optString("summaryBn"),
            editionNoteBn = obj.optString(
                "editionNoteBn",
                "হাদীস নম্বর প্রকাশনী ও সংস্করণভেদে (যেমন দারুসসালাম / ইসলামিক ফাউন্ডেশন বাংলাদেশ / আল-মায়মানিয়্যাহ) সামান্য ভিন্ন হতে পারে।"
            ),
            hadiths = list
        )
    }

    fun serializeBatch(
        summaryBn: String,
        editionNoteBn: String,
        hadiths: List<LibraryHadithItem>
    ): String {
        val arr = JSONArray()
        for (h in hadiths) {
            arr.put(
                JSONObject().apply {
                    put("hadithNumber", h.hadithNumber)
                    put("chapterTitleBn", h.chapterTitleBn)
                    put("narratorBn", h.narratorBn)
                    put("arabicText", h.arabicText)
                    put("banglaTranslation", h.banglaTranslation)
                    put("gradingBn", h.gradingBn)
                    put("shortExplanationBn", h.shortExplanationBn)
                }
            )
        }
        return JSONObject().apply {
            put("summaryBn", summaryBn)
            put("editionNoteBn", editionNoteBn)
            put("hadiths", arr)
        }.toString()
    }

    fun serializeSingleHadith(book: HadithBook, hadith: LibraryHadithItem): String {
        return serializeBatch(
            summaryBn = "${book.nameBn} — হাদীস নম্বর ${hadith.hadithNumber} অফলাইনে সংরক্ষিত আছে।",
            editionNoteBn = book.editionNoteBn,
            hadiths = listOf(hadith)
        )
    }
}

object HadithBooksCatalog {
    val books: List<HadithBook> = listOf(
        HadithBook(
            id = "bukhari",
            number = 1,
            nameBn = "সহীহ বুখারী",
            nameAr = "صحيح البخاري",
            nameEn = "Sahih al-Bukhari",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী (রহ.)",
            compilerEra = "১৯৪–২৫৬ হিজরী",
            totalHadithCountBn = "প্রায় ৭,৫৬৩টি (পুনরাবৃত্তিসহ)",
            isSihahSittah = true,
            authenticityNoteBn = "কুরআনের পর সবচেয়ে বিশুদ্ধতম গ্রন্থ",
            descriptionBn = "সিহাহ সিত্তাহ-এর প্রথম ও সর্বাধিক প্রামাণিক হাদীস গ্রন্থ। ফিকহী অধ্যায় অনুযায়ী ৯৭টি কিতাবে সাজানো।",
            editionNoteBn = "ফাতহুল বারী / ইসলামিক ফাউন্ডেশন বাংলাদেশ ও দারুসসালাম নম্বরের মধ্যে কিছু ক্ষেত্রে সামান্য পার্থক্য থাকে।",
            chapters = listOf(
                HadithChapter("bk_01", 1, "ওহীর সূচনা", "Revelation", "কিতাব ১"),
                HadithChapter("bk_02", 2, "ঈমান", "Belief (Iman)", "কিতাব ২"),
                HadithChapter("bk_03", 3, "ইলম (জ্ঞান)", "Knowledge", "কিতাব ৩"),
                HadithChapter("bk_04", 4, "ওযু ও পবিত্রতা", "Ablutions (Wudu)", "কিতাব ৪"),
                HadithChapter("bk_05", 5, "গোসল ও তায়াম্মুম", "Ghusl & Tayammum", "কিতাব ৫–৭"),
                HadithChapter("bk_06", 6, "সালাত (নামায)", "Prayers (Salah)", "কিতাব ৮"),
                HadithChapter("bk_07", 7, "সালাতের ওয়াক্ত ও আযান", "Times & Adhan", "কিতাব ৯–১০"),
                HadithChapter("bk_08", 8, "জুমআ ও ঈদ", "Friday & Eids", "কিতাব ১১–১৩"),
                HadithChapter("bk_09", 9, "জানাযা", "Funerals (Janaiz)", "কিতাব ২৩"),
                HadithChapter("bk_10", 10, "যাকাত ও সাদাকা", "Obligatory Charity (Zakah)", "কিতাব ২৪"),
                HadithChapter("bk_11", 11, "হজ্জ ও উমরাহ", "Hajj & Umrah", "কিতাব ২৫–২৬"),
                HadithChapter("bk_12", 12, "সওম (রোযা) ও ইতিকাফ", "Fasting & I'tikaf", "কিতাব ৩০–৩৩"),
                HadithChapter("bk_13", 13, "ক্রয়-বিক্রয় ও ব্যবসা", "Sales & Trade", "কিতাব ৩৪"),
                HadithChapter("bk_14", 14, "ঋণ, আমানত ও বণ্টন", "Debts & Trusteeship", "কিতাব ৪৩–৪৭"),
                HadithChapter("bk_15", 15, "যুলুম ও শপথ", "Oppressions & Oaths", "কিতাব ৪৬"),
                HadithChapter("bk_16", 16, "জিহাদ ও সিয়ার", "Fighting for Allah & Campaigns", "কিতাব ৫৬"),
                HadithChapter("bk_17", 17, "সৃষ্টির সূচনা ও ফেরেশতা", "Beginning of Creation", "কিতাব ৫৯"),
                HadithChapter("bk_18", 18, "নবী-রাসূলগণের কাহিনী", "Prophets", "কিতাব ৬০"),
                HadithChapter("bk_19", 19, "সাহাবীদের মর্যাদা ও মাগাযী", "Companions & Expeditions", "কিতাব ৬২–৬৪"),
                HadithChapter("bk_20", 20, "কুরআনের তাফসীর ও ফযীলত", "Tafsir & Virtues of Quran", "কিতাব ৬৫–৬৬"),
                HadithChapter("bk_21", 21, "বিবাহ, তালাক ও ভরণপোষণ", "Marriage & Divorce", "কিতাব ৬৭–৬৯"),
                HadithChapter("bk_22", 22, "খাদ্য, পানীয় ও চিকিৎসা", "Food, Drinks & Medicine", "কিতাব ৭০–৭৬"),
                HadithChapter("bk_23", 23, "আদব ও শিষ্টাচার", "Good Manners (Al-Adab)", "কিতাব ৭৮"),
                HadithChapter("bk_24", 24, "দোয়া ও তাওবা", "Invocations (Ad-Da'awat)", "কিতাব ৮০"),
                HadithChapter("bk_25", 25, "রিকাক (আত্মশুদ্ধি ও আখিরাত)", "To Make the Heart Tender", "কিতাব ৮১"),
                HadithChapter("bk_26", 26, "তাকদীর ও তাওহীদ", "Divine Will & Oneness (Tawhid)", "কিতাব ৮২ ও ৯৭")
            )
        ),
        HadithBook(
            id = "muslim",
            number = 2,
            nameBn = "সহীহ মুসলিম",
            nameAr = "صحيح مسلم",
            nameEn = "Sahih Muslim",
            compilerBn = "ইমাম মুসলিম ইবনে আল-হাজ্জাজ (রহ.)",
            compilerEra = "২০৪–২৬১ হিজরী",
            totalHadithCountBn = "প্রায় ৭,৫০০টি (পুনরাবৃত্তিসহ)",
            isSihahSittah = true,
            authenticityNoteBn = "সহীহ বুখারীর পর দ্বিতীয় বিশুদ্ধতম গ্রন্থ",
            descriptionBn = "সুবিন্যস্ত সনদ ও অধ্যায়-বিন্যাসের জন্য বিখ্যাত; প্রতিটি হাদীসের সব সনদ এক স্থানে সংকলিত।",
            editionNoteBn = "আব্দুল বাকী / দারুসসালাম ও ইসলামিক ফাউন্ডেশন বাংলাদেশ সংস্করণের নম্বর ক্রমে কিছুটা পার্থক্য থাকতে পারে।",
            chapters = listOf(
                HadithChapter("ms_01", 1, "ভূমিকা ও ঈমান", "Introduction & Faith (Iman)", "কিতাব ১"),
                HadithChapter("ms_02", 2, "পবিত্রতা (তাহারাত)", "Purification", "কিতাব ২"),
                HadithChapter("ms_03", 3, "সালাত ও মসজিদ", "Prayer & Mosques", "কিতাব ৪–৫"),
                HadithChapter("ms_04", 4, "জুমআ, ঈদ ও কুসূফ", "Friday, Eid & Eclipse", "কিতাব ৭–১০"),
                HadithChapter("ms_05", 5, "জানাযা", "Prayer at Funerals", "কিতাব ১১"),
                HadithChapter("ms_06", 6, "যাকাত", "Zakat", "কিতাব ১২"),
                HadithChapter("ms_07", 7, "সিয়াম (রোযা)", "Fasting", "কিতাব ১৩"),
                HadithChapter("ms_08", 8, "হজ্জ", "Pilgrimage (Hajj)", "কিতাব ১৫"),
                HadithChapter("ms_09", 9, "বিবাহ ও তালাক", "Marriage & Divorce", "কিতাব ১৬–১৮"),
                HadithChapter("ms_10", 10, "মীরাস ও ওয়াসিয়াত", "Inheritance & Wills", "কিতাব ২৩–২৫"),
                HadithChapter("ms_11", 11, "ব্যবসা-বাণিজ্য ও মুসাকাত", "Transactions", "কিতাব ২১–২২"),
                HadithChapter("ms_12", 12, "বিচার, শপথ ও জিহাদ", "Oaths, Judges & Jihad", "কিতাব ২৭–৩৩"),
                HadithChapter("ms_13", 13, "পানীয়, খাদ্য ও পোশাক", "Drinks, Food & Clothing", "কিতাব ৩৬–৩৭"),
                HadithChapter("ms_14", 14, "আদব ও সালাম", "Manners & Greetings", "কিতাব ৩৮–৩৯"),
                HadithChapter("ms_15", 15, "নবীজী ও সাহাবীদের ফযীলত", "Virtues & Companions", "কিতাব ৪৩–৪৪"),
                HadithChapter("ms_16", 16, "সদ্ব্যবহার ও আত্মীয়তার সম্পর্ক", "Virtue, Good Manners & Ties", "কিতাব ৪৫"),
                HadithChapter("ms_17", 17, "তাকদীর ও ইলম", "Destiny & Knowledge", "কিতাব ৪৬–৪৭"),
                HadithChapter("ms_18", 18, "যিকর, দোয়া ও তাওবা", "Remembrance & Repentance", "কিতাব ৪৮–৫০"),
                HadithChapter("ms_19", 19, "জান্নাত, জাহান্নাম ও ফিতনা", "Paradise, Hell & Tribulations", "কিতাব ৫১–৫৩"),
                HadithChapter("ms_20", 20, "যুহদ ও তাফসীর", "Heart-Softeners & Tafsir", "কিতাব ৫৫–৫৬")
            )
        ),
        HadithBook(
            id = "abudawud",
            number = 3,
            nameBn = "সুনানে আবু দাউদ",
            nameAr = "سنن أبي داود",
            nameEn = "Sunan Abi Dawud",
            compilerBn = "ইমাম আবু দাউদ সুলাইমান ইবনুল আশআস (রহ.)",
            compilerEra = "২০২–২৭৫ হিজরী",
            totalHadithCountBn = "প্রায় ৫,২৭৪টি হাদীস",
            isSihahSittah = true,
            authenticityNoteBn = "আহকাম ও ফিকহী হাদীসের অন্যতম প্রধান উৎস",
            descriptionBn = "দৈনন্দিন ফিকহী বিধান, ইবাদত, লেনদেন ও বিচারব্যবস্থার হাদীস সংগ্রহে ইমাম আবু দাউদের অনন্য সংকলন।",
            editionNoteBn = "মুহইয়ুদ্দীন আব্দুল হামীদ / দারুসসালাম ও ইসলামিক ফাউন্ডেশন নম্বরের মধ্যে সামান্য পার্থক্য হতে পারে।",
            chapters = listOf(
                HadithChapter("ad_01", 1, "পবিত্রতা (তাহারাত)", "Purification", "কিতাব ১"),
                HadithChapter("ad_02", 2, "সালাত", "Prayer (Salah)", "কিতাব ২"),
                HadithChapter("ad_03", 3, "যাকাত", "Zakat", "কিতাব ৯"),
                HadithChapter("ad_04", 4, "হজ্জের বিধি-বিধান", "Rites of Hajj", "কিতাব ১১"),
                HadithChapter("ad_05", 5, "বিবাহ ও তালাক", "Marriage & Divorce", "কিতাব ১২–১৩"),
                HadithChapter("ad_06", 6, "সিয়াম (রোযা)", "Fasting", "কিতাব ১৪"),
                HadithChapter("ad_07", 7, "জিহাদ ও সন্ধি", "Jihad", "কিতাব ১৫"),
                HadithChapter("ad_08", 8, "কুরবানী ও শিকার", "Sacrifice & Hunting", "কিতাব ১৬–১৭"),
                HadithChapter("ad_09", 9, "ওয়াসিয়াত ও মীরাস", "Wills & Inheritance", "কিতাব ১৮–১৯"),
                HadithChapter("ad_10", 10, "ব্যবসা, ইজারা ও বিচার", "Commercial Transactions & Judges", "কিতাব ২৩–২৫"),
                HadithChapter("ad_11", 11, "ইলম ও খাদ্য", "Knowledge & Foods", "কিতাব ২৬–২৮"),
                HadithChapter("ad_12", 12, "চিকিৎসা ও পোশাক", "Medicine & Clothing", "কিতাব ২৯–৩৪"),
                HadithChapter("ad_13", 13, "ফিতনা, দণ্ডবিধি ও সুন্নাহ", "Trials, Punishments & Sunnah", "কিতাব ৩৫–৪২"),
                HadithChapter("ad_14", 14, "সাধারণ আদব ও শিষ্টাচার", "General Behavior (Al-Adab)", "কিতাব ৪৩")
            )
        ),
        HadithBook(
            id = "tirmidhi",
            number = 4,
            nameBn = "জামে তিরমিযী",
            nameAr = "جامع الترمذي",
            nameEn = "Jami' at-Tirmidhi",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ঈসা আত-তিরমিযী (রহ.)",
            compilerEra = "২০৯–২৭৯ হিজরী",
            totalHadithCountBn = "প্রায় ৩,৯৫৬টি হাদীস",
            isSihahSittah = true,
            authenticityNoteBn = "প্রতিটি হাদীসের মান (সহীহ/হাসান/গরীব) ও ফকীহদের মতামতসহ",
            descriptionBn = "ফিকহী আলোচনা, হাদীসের তাহকীক এবং শামায়েল, তাফসীর ও আখলাকের সমন্বিত অমূল্য গ্রন্থ।",
            editionNoteBn = "তুহফাতুল আহওয়াযী / দারুসসালাম ও বাংলা অনুবাদ সংস্করণভেদে নম্বরে সামান্য পার্থক্য হয়।",
            chapters = listOf(
                HadithChapter("tr_01", 1, "পবিত্রতা ও সালাত", "Purification & Prayer", "কিতাব ১–৪"),
                HadithChapter("tr_02", 2, "যাকাত, রোযা ও হজ্জ", "Zakat, Fasting & Hajj", "কিতাব ৭–৯"),
                HadithChapter("tr_03", 3, "জানাযা ও বিবাহ", "Funerals & Marriage", "কিতাব ১০–১১"),
                HadithChapter("tr_04", 4, "ক্রয়-বিক্রয় ও বিচার", "Business & Judgements", "কিতাব ১৪–১৫"),
                HadithChapter("tr_05", 5, "খাদ্য, পানীয় ও পোশাক", "Food, Drinks & Clothing", "কিতাব ২৫–২৬"),
                HadithChapter("tr_06", 6, "পিতা-মাতা ও সদাচরণ", "Righteousness & Ties", "কিতাব ২৭"),
                HadithChapter("tr_07", 7, "ফিতনা ও তাকদীর", "Tribulations & Destiny", "কিতাব ৩২–৩৩"),
                HadithChapter("tr_08", 8, "যুহদ ও কিয়ামত", "Asceticism & Judgement", "কিতাব ৩৬–৩৭"),
                HadithChapter("tr_09", 9, "জান্নাত-জাহান্নামের বিবরণ", "Paradise & Hellfire", "কিতাব ৩৮–৩৯"),
                HadithChapter("tr_10", 10, "ঈমান ও ইলম", "Faith & Knowledge", "কিতাব ৪০–৪১"),
                HadithChapter("tr_11", 11, "আদব ও শিষ্টাচার", "Manners (Al-Adab)", "কিতাব ৪৩"),
                HadithChapter("tr_12", 12, "কুরআনের ফযীলত ও তাফসীর", "Virtues of Quran & Tafsir", "কিতাব ৪৫–৪৭"),
                HadithChapter("tr_13", 13, "দোয়া (দাওয়াত)", "Supplications", "কিতাব ৪৮"),
                HadithChapter("tr_14", 14, "মানাকিব ও মর্যাদা", "Virtues (Manaqib)", "কিতাব ৪৯")
            )
        ),
        HadithBook(
            id = "nasai",
            number = 5,
            nameBn = "সুনানে নাসাঈ",
            nameAr = "سنن النسائي",
            nameEn = "Sunan an-Nasa'i",
            compilerBn = "ইমাম আহমদ ইবনে শুআইব আন-নাসাঈ (রহ.)",
            compilerEra = "২১৫–৩০৩ হিজরী",
            totalHadithCountBn = "প্রায় ৫,৭৬১টি হাদীস",
            isSihahSittah = true,
            authenticityNoteBn = "রাবী যাচাইয়ে অত্যন্ত কঠোর মানদণ্ড অনুসরণকৃত",
            descriptionBn = "সূক্ষ্ম ফিকহী শিরোনাম ও সনদ যাচাইয়ের ক্ষেত্রে ইমাম নাসাঈ-এর প্রসিদ্ধ 'আস-সুনানুস সুগরা' সংকলন।",
            editionNoteBn = "দারুসসালাম ও ইসলামিক ফাউন্ডেশন বাংলাদেশ সংস্করণভেদে নম্বরে সামান্য পার্থক্য হতে পারে।",
            chapters = listOf(
                HadithChapter("ns_01", 1, "পবিত্রতা ও পানি", "Purification & Water", "কিতাব ১–২"),
                HadithChapter("ns_02", 2, "গোসল, তায়াম্মুম ও আযান", "Ghusl & Adhan", "কিতাব ৪–৭"),
                HadithChapter("ns_03", 3, "মসজিদ, কিবলা ও ইমামত", "Mosques, Qiblah & Leading Prayer", "কিতাব ৮–১০"),
                HadithChapter("ns_04", 4, "সালাতের পদ্ধতি ও জুমআ", "Prayer & Jumu'ah", "কিতাব ১১–১৪"),
                HadithChapter("ns_05", 5, "কিয়ামুল লাইল ও জানাযা", "Night Prayer & Funerals", "কিতাব ২০–২১"),
                HadithChapter("ns_06", 6, "সিয়াম (রোযা)", "Fasting", "কিতাব ২২"),
                HadithChapter("ns_07", 7, "যাকাত ও হজ্জ", "Zakah & Hajj", "কিতাব ২৩–২৪"),
                HadithChapter("ns_08", 8, "জিহাদ ও বিবাহ", "Jihad & Marriage", "কিতাব ২৫–২৬"),
                HadithChapter("ns_09", 9, "তালাক ও ওয়াকফ", "Divorce & Endowments", "কিতাব ২৭–৩০"),
                HadithChapter("ns_10", 10, "ব্যবসা-বাণিজ্য ও ন্যায়বিচার", "Transactions & Judges", "কিতাব ৪৪–৪৯"),
                HadithChapter("ns_11", 11, "ঈমান ও তার নিদর্শন", "Faith & Its Signs", "কিতাব ৪৭"),
                HadithChapter("ns_12", 12, "সাজসজ্জা, পানীয় ও দোয়া", "Adornment, Drinks & Seeking Refuge", "কিতাব ৪৮–৫১")
            )
        ),
        HadithBook(
            id = "ibnmajah",
            number = 6,
            nameBn = "সুনানে ইবনে মাজাহ",
            nameAr = "سنن ابن ماجه",
            nameEn = "Sunan Ibn Majah",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ইয়াযীদ ইবনে মাজাহ (রহ.)",
            compilerEra = "২০৯–২৭৩ হিজরী",
            totalHadithCountBn = "প্রায় ৪,৩৪১টি হাদীস",
            isSihahSittah = true,
            authenticityNoteBn = "সিহাহ সিত্তাহ-এর ষষ্ঠ গ্রন্থ (মান যাচাইসহ পঠনীয়)",
            descriptionBn = "সুবিন্যস্ত অধ্যায় ও অতিরিক্ত বহু বিরল (যাওয়াইদ) হাদীস সংরক্ষণের জন্য বিখ্যাত সংকলন।",
            editionNoteBn = "আব্দুল বাকী / দারুসসালাম সংস্করণের সাথে বাংলা অনুবাদের নম্বরে কিছু পার্থক্য থাকতে পারে।",
            chapters = listOf(
                HadithChapter("im_01", 1, "সুন্নাহর অনুসরণ ও ঈমান", "The Sunnah & Faith", "ভূমিকা অধ্যায়"),
                HadithChapter("im_02", 2, "পবিত্রতা ও সালাত", "Purification & Prayer", "কিতাব ১–৫"),
                HadithChapter("im_03", 3, "জানাযা ও সিয়াম", "Funerals & Fasting", "কিতাব ৬–৭"),
                HadithChapter("im_04", 4, "যাকাত, বিবাহ ও তালাক", "Zakah, Marriage & Divorce", "কিতাব ৮–১০"),
                HadithChapter("im_05", 5, "ব্যবসা-বাণিজ্য ও বিচার", "Business & Rulings", "কিতাব ১২–১৩"),
                HadithChapter("im_06", 6, "দান, মীরাস ও জিহাদ", "Charity, Inheritance & Jihad", "কিতাব ১৪–২৪"),
                HadithChapter("im_07", 7, "হজ্জ ও কুরবানী", "Hajj & Sacrifices", "কিতাব ২৫–২৬"),
                HadithChapter("im_08", 8, "খাদ্য, পানীয় ও চিকিৎসা", "Food, Drinks & Medicine", "কিতাব ২৯–৩১"),
                HadithChapter("im_09", 9, "আদব ও দোয়া", "Etiquette & Supplication", "কিতাব ৩৩–৩৪"),
                HadithChapter("im_10", 10, "স্বপ্নের ব্যাখ্যা ও ফিতনা", "Dreams & Tribulations", "কিতাব ৩৫–৩৬"),
                HadithChapter("im_11", 11, "যুহদ (আত্মশুদ্ধি ও আখিরাত)", "Asceticism (Zuhd)", "কিতাব ৩৭")
            )
        ),
        HadithBook(
            id = "musnad_ahmad",
            number = 7,
            nameBn = "মুসনাদ আহমদ",
            nameAr = "مسند الإمام أحمد بن حنبل",
            nameEn = "Musnad Ahmad ibn Hanbal",
            compilerBn = "ইমাম আহমদ ইবনে মুহাম্মদ ইবনে হাম্বল (রহ.)",
            compilerEra = "১৬৪–২৪১ হিজরী",
            totalHadithCountBn = "প্রায় ২৭,৬৪৭টি (রিসালাহ সংস্করণ ~২৮,০০০+)",
            isSihahSittah = false,
            authenticityNoteBn = "বৃহত্তম ও প্রাচীনতম মুসনাদ সংকলন (প্রতিটি হাদীসের সনদ/মানসহ)",
            descriptionBn = "সাহাবীদের নামানুসারে (মুসনাদ ক্রমে) সাজানো ইসলামী ইতিহাসের অন্যতম বৃহৎ ও প্রামাণিক হাদীস বিশ্বকোষ।",
            editionNoteBn = "আল-মায়মানিয়্যাহ (৬ খণ্ড), মুয়াসসাসাতুর রিসালাহ (শোয়াইব আরনাউত) ও আহমদ শাকির সংস্করণভেদে হাদীস নম্বর ভিন্ন হয়।",
            chapters = listOf(
                HadithChapter("ma_01", 1, "মুসনাদে আবু বকর সিদ্দীক (রা.)", "Musnad of Abu Bakr as-Siddiq", "আশারা মুবাশশারা"),
                HadithChapter("ma_02", 2, "মুসনাদে উমর ইবনুল খাত্তাব (রা.)", "Musnad of Umar ibn al-Khattab", "আশারা মুবাশশারা"),
                HadithChapter("ma_03", 3, "মুসনাদে উসমান ইবনে আফফান (রা.)", "Musnad of Uthman ibn Affan", "আশারা মুবাশশারা"),
                HadithChapter("ma_04", 4, "মুসনাদে আলী ইবনে আবী তালিব (রা.)", "Musnad of Ali ibn Abi Talib", "আশারা মুবাশশারা ও আহলে বাইত"),
                HadithChapter("ma_05", 5, "তালহা, যুবাইর ও সা'দ ইবনে আবী ওয়াক্কাস (রা.)", "Talhah, Zubair & Sa'd", "আশারা মুবাশশারা"),
                HadithChapter("ma_06", 6, "আব্দুর রহমান ইবনে আউফ, আবু উবাইদা ও সাঈদ (রা.)", "Abdur Rahman, Abu Ubaidah & Sa'id", "আশারা মুবাশশারা"),
                HadithChapter("ma_07", 7, "মুসনাদে আহলে বাইত (হাসান, হুসাইন ও ফাতিমা রা.)", "Musnad of Ahl al-Bayt", "আহলে বাইত"),
                HadithChapter("ma_08", 8, "মুসনাদে আব্দুল্লাহ ইবনে আব্বাস (রা.)", "Musnad of Abdullah ibn Abbas", "বনী হাশিম"),
                HadithChapter("ma_09", 9, "মুসনাদে আব্দুল্লাহ ইবনে মাসউদ (রা.)", "Musnad of Abdullah ibn Mas'ud", "মুকছিরীন"),
                HadithChapter("ma_10", 10, "মুসনাদে আব্দুল্লাহ ইবনে উমর (রা.)", "Musnad of Abdullah ibn Umar", "মুকছিরীন"),
                HadithChapter("ma_11", 11, "মুসনাদে আব্দুল্লাহ ইবনে আমর (রা.)", "Musnad of Abdullah ibn Amr", "মুকছিরীন"),
                HadithChapter("ma_12", 12, "মুসনাদে আবু হুরাইরা (রা.)", "Musnad of Abu Hurairah", "সর্বাধিক হাদীস বর্ণনাকারী"),
                HadithChapter("ma_13", 13, "মুসনাদে আনাস ইবনে মালিক (রা.)", "Musnad of Anas ibn Malik", "মুকছিরীন"),
                HadithChapter("ma_14", 14, "মুসনাদে জাবির ইবনে আব্দুল্লাহ (রা.)", "Musnad of Jabir ibn Abdullah", "মুকছিরীন"),
                HadithChapter("ma_15", 15, "মুসনাদে আবু সাঈদ খুদরী (রা.)", "Musnad of Abu Sa'id al-Khudri", "মুকছিরীন"),
                HadithChapter("ma_16", 16, "মুসনাদে মুআয ইবনে জাবাল ও আবু দারদা (রা.)", "Mu'adh ibn Jabal & Abu Darda", "শামী ও আনসারী"),
                HadithChapter("ma_17", 17, "মুসনাদে উম্মুল মুমিনীন আয়েশা (রা.)", "Musnad of Aishah bint Abi Bakr", "সিদ্দীকা"),
                HadithChapter("ma_18", 18, "মুসনাদে উম্মে সালামা ও অন্যান্য মহিলা সাহাবী (রা.)", "Umm Salamah & Female Companions", "উম্মাহাতুল মুমিনীন"),
                HadithChapter("ma_19", 19, "মক্কী, মাদানী ও আনসারী সাহাবীদের মুসনাদ", "Makkans, Madinans & Ansar", "আঞ্চলিক মুসনাদ"),
                HadithChapter("ma_20", 20, "কূফী, বসরী ও শামী সাহাবীদের মুসনাদ", "Kufans, Basrans & Levantines", "আঞ্চলিক মুসনাদ")
            )
        )
    )

    fun findById(id: String): HadithBook? = books.firstOrNull { it.id == id }
}
