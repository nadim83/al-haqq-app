package com.example.data.topics

import androidx.compose.runtime.Immutable

enum class QuranTopicCategory(val labelBn: String, val iconKey: String) {
    ALL("সব বিষয় (৫০০)", "all"),
    AQEEDAH("আকীদা ও তাওহীদ", "star"),
    SALAH_WORSHIP("ইবাদত ও সালাত", "mosque"),
    PILLARS("যাকাত, রোযা ও হজ্জ", "volunteer"),
    QURAN_KNOWLEDGE("কুরআন, ওহী ও জ্ঞান", "book"),
    PROPHETS("নবী ও রাসূলগণ", "history"),
    HEREAFTER("আখিরাত ও জান্নাত-জাহান্নাম", "hourglass"),
    ETHICS("নৈতিকতা ও উত্তম চরিত্র", "heart"),
    FAMILY("পরিবার, পিতা-মাতা ও বিবাহ", "family"),
    SOCIETY("সমাজ ও ন্যায়বিচার", "balance"),
    ECONOMY("অর্থনীতি ও হালাল-হারাম", "wallet"),
    SCIENCE("বিজ্ঞান ও সৃষ্টিতত্ত্ব", "science"),
    HISTORY("ইতিহাস ও পূর্ববর্তী জাতি", "timeline"),
    GOVERNANCE("রাষ্ট্র, নেতৃত্ব ও আইন", "gavel"),
    PEACE_CONFLICT("শান্তি, চুক্তি ও নিরাপত্তা", "shield"),
    SPIRITUALITY("আত্মশুদ্ধি ও তাকওয়া", "spa"),
    DUA_TAWBAH("দোয়া, যিকর ও তাওবা", "hands"),
    DAWAH("দাওয়াহ ও আন্তঃধর্মীয় সংলাপ", "forum"),
    RIGHTS("নারী, শিশু ও মানবাধিকার", "people"),
    PATIENCE("পরীক্ষা, সবর ও শোকর", "sun"),
    LIFESTYLE("খাদ্য, স্বাস্থ্য ও শিষ্টাচার", "leaf")
}

@Immutable
data class QuranTopicItem(
    val id: String,
    val number: Int,
    val titleBn: String,
    val titleEn: String,
    val category: QuranTopicCategory,
    val keyRef: String
)

object QuranTopicsCatalog {
    val allTopics: List<QuranTopicItem> by lazy {
        topicsPart1 + topicsPart2 + topicsPart3 + topicsPart4
    }

    val totalCount: Int
        get() = allTopics.size

    fun filter(category: QuranTopicCategory, query: String): List<QuranTopicItem> {
        val q = query.trim().lowercase()
        return allTopics.filter { item ->
            val catOk = category == QuranTopicCategory.ALL || item.category == category
            val qOk = q.isEmpty() ||
                item.titleBn.lowercase().contains(q) ||
                item.titleEn.lowercase().contains(q) ||
                item.keyRef.lowercase().contains(q) ||
                item.number.toString() == q ||
                item.category.labelBn.lowercase().contains(q)
            catOk && qOk
        }
    }

    fun findById(id: String): QuranTopicItem? = allTopics.firstOrNull { it.id == id }
}
