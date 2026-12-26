package com.example.data

import androidx.compose.runtime.Immutable

enum class ScriptureTradition(val labelBn: String, val labelEn: String) {
    QURAN("আল-কুরআন", "Quran"),
    BIBLE("বাইবেল", "Bible"),
    VEDAS("বেদ ও উপনিষদ", "Vedas"),
    BUDDHISM("বৌদ্ধ ধর্মগ্রন্থ", "Buddhism")
}

enum class FaithCategory(val labelBn: String) {
    ALL("সব বিষয়"),
    TAWHEED("তাওহীদ"),
    PROPHECY("ভবিষ্যদ্বাণী"),
    SCIENCE("বিজ্ঞান"),
    ETHICS("নৈতিকতা"),
    HEREAFTER("আখিরাত")
}

@Immutable
data class ScriptureVerse(
    val tradition: ScriptureTradition,
    val reference: String,
    val originalText: String? = null,
    val bengaliTranslation: String,
    val note: String
)

@Immutable
data class ComparativeTopic(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val category: FaithCategory,
    val summaryBn: String,
    val verses: List<ScriptureVerse>,
    val synthesisBn: String
)

enum class DialogueAudience(
    val labelBn: String,
    val descriptionBn: String,
    val samplePrompts: List<String>
) {
    CHRISTIAN(
        labelBn = "খ্রিস্টান বন্ধু",
        descriptionBn = "বাইবেল ও কুরআনের মিল থেকে আলোচনা",
        samplePrompts = listOf(
            "বাইবেলে কি যীশু (ঈসা আ.) নিজেকে ঈশ্বর বলেছেন?",
            "ত্রিত্ববাদ (Trinity) এবং তাওহীদের মধ্যে পার্থক্য কী?",
            "যোহন ১৬:১২-১৪-এ কোন 'সহায়'-এর কথা বলা হয়েছে?"
        )
    ),
    HINDU(
        labelBn = "হিন্দু বন্ধু",
        descriptionBn = "বেদ, উপনিষদ ও গীতার আলোকে সংলাপ",
        samplePrompts = listOf(
            "বেদে এক ঈশ্বরের ধারণা কীভাবে বর্ণিত হয়েছে?",
            "ইসলামে মূর্তিপূজা নিষিদ্ধ কেন, অথচ কাবার দিকে ফিরে নামাজ পড়া হয়?",
            "কল্কি অবতার ও শেষ নবী (স.)-এর বর্ণনায় কী মিল রয়েছে?"
        )
    ),
    BUDDHIST(
        labelBn = "বৌদ্ধ বন্ধু",
        descriptionBn = "শান্তি, অহিংসা ও নৈতিকতার সংলাপ",
        samplePrompts = listOf(
            "অহিংসা ও মানবসেবায় ইসলাম ও বৌদ্ধ ধর্মের মিল কোথায়?",
            "স্রষ্টার অস্তিত্ব ও নৈতিকতার উৎস সম্পর্কে যুক্তি কী?",
            "মৈত্রেয় বুদ্ধের ভবিষ্যদ্বাণী নিয়ে তুলনামূলক আলোচনা কী?"
        )
    ),
    SKEPTIC(
        labelBn = "যুক্তিবাদী / অজ্ঞেয়বাদী",
        descriptionBn = "বিজ্ঞান ও দর্শনভিত্তিক সংলাপ",
        samplePrompts = listOf(
            "বিজ্ঞানের যুগে একজন স্রষ্টায় বিশ্বাস করার যৌক্তিকতা কী?",
            "কুরআন যে মানুষের রচনা নয়, তার ঐতিহাসিক ও বৈজ্ঞানিক প্রমাণ কী?",
            "পৃথিবীতে এত দুঃখকষ্ট থাকলে স্রষ্টা কি দয়ালু?"
        )
    ),
    SEEKER(
        labelBn = "সাধারণ জিজ্ঞাসু",
        descriptionBn = "সহজ ও হৃদয়গ্রাহী পরিচিতি",
        samplePrompts = listOf(
            "ইসলামের মূল বার্তা কী এক কথায় বোঝানো যায়?",
            "সব ধর্মই যদি ভালো কথা বলে, তবে ইসলামের বিশেষত্ব কী?",
            "কীভাবে একজন নতুন পাঠক কুরআন অধ্যয়ন শুরু করবেন?"
        )
    )
}

enum class DialogueTone(val labelBn: String) {
    GENTLE("বিনম্র ও বন্ধুত্বপূর্ণ"),
    ACADEMIC("একাডেমিক ও তথ্যনির্ভর"),
    SOCRATIC("যৌক্তিক ও প্রশ্নভিত্তিক")
}

@Immutable
data class DialogueResponse(
    val openingBridge: String,
    val scripturalReferences: List<String>,
    val logicalResponse: String,
    val followUpQuestion: String,
    val etiquetteTip: String
)

@Immutable
data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)
