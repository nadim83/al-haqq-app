package com.example.data.search

/**
 * Expands Bengali, English, Arabic, and Banglish/Avro phonetic queries into matching search terms
 * so users typing e.g. "namaz", "tawhid", "doya", "sabr", "roja", "jakat" get instant results.
 */
object BanglishSearchHelper {

    private val phoneticMap: List<Pair<List<String>, List<String>>> = listOf(
        listOf("namaz", "namaj", "salat", "salah", "prayer", "pray") to listOf("নামায", "নামাজ", "সালাত", "প্রার্থনা", "সিজদা"),
        listOf("roja", "roza", "siam", "siyam", "ramadan", "ramjan", "fast", "fasting") to listOf("রোযা", "রোজা", "সিয়াম", "রমযান", "রমজান"),
        listOf("zakat", "jakat", "sadaqah", "sadaka", "charity", "dan") to listOf("যাকাত", "জাকাত", "দান", "সাদাকাহ", "সদকা"),
        listOf("hajj", "hojj", "haj", "umrah", "omra", "kaba", "makkah") to listOf("হজ্ব", "হজ", "ওমরাহ", "কাবা", "মক্কা"),
        listOf("tawhid", "towhid", "ekotttobad", "ek Ishwar", "monotheism", "god", "allah", "ishwar", "bhagwan", "oneness") to listOf("তাওহীদ", "একত্ববাদ", "আল্লাহ", "স্রষ্টা", "ইলাহ", "ঈশ্বর"),
        listOf("shirk", "sherk", "murti", "idol", "prathom", "trinity", "trittobad") to listOf("শির্ক", "মূর্তিপূজা", "মূর্তি", "ত্রিত্ববাদ"),
        listOf("quran", "koran", "kuran", "ayat", "ayah", "surah", "sura") to listOf("কুরআন", "আয়াত", "সূরা"),
        listOf("hadis", "hadith", "sunnah", "sunnat", "bukhari", "bokhari", "muslim", "tirmizi", "tirmidhi", "abudawud", "nasai", "majah", "ahmad") to listOf("হাদীস", "সুন্নাহ", "বুখারী", "মুসলিম", "তিরমিযী", "আবু দাউদ", "নাসাঈ", "ইবনে মাজাহ", "মুসনাদ"),
        listOf("nabi", "nobi", "rasul", "rasool", "prophet", "muhammad", "mohammad", "ahmad", "seerah", "sirat") to listOf("নবী", "রাসূল", "মুহাম্মদ", "সীরাত", "আহমদ"),
        listOf("isa", "eisa", "jesus", "jishu", "christ", "christian", "bible", "baibel", "gospel") to listOf("ঈসা", "যিশু", "মসীহ", "খ্রিস্ট", "বাইবেল", "সুসমাচার"),
        listOf("musa", "moses", "tawrat", "torah", "jew", "ihudi") to listOf("মুসা", "তাওরাত", "ইহুদি", "মোশি"),
        listOf("ibrahim", "abraham", "ismail", "ishmael", "yusuf", "joseph", "yunus", "nuh", "adam", "dawud", "sulaiman") to listOf("ইবরাহীম", "ইসমাইল", "ইউসুফ", "ইউনুস", "নূহ", "আদম", "দাউদ", "সুলাইমান"),
        listOf("hindu", "bed", "veda", "upanishad", "gita", "puran", "kalki", "narashansa") to listOf("হিন্দু", "বেদ", "উপনিষদ", "গীতা", "পুরাণ", "নরাশংস"),
        listOf("buddha", "bouddho", "tripitak", "dhammapada", "maitreya") to listOf("বৌদ্ধ", "ত্রিপিটক", "মৈত্রেয়"),
        listOf("sikh", "shikh", "guru", "granth", "nanak") to listOf("শিখ", "গুরু গ্রন্থ", "ওঙ্কার"),
        listOf("doya", "dua", "doa", "zikr", "zikir", "dhikr", "tasbih", "tasbeeh", "istighfar") to listOf("দোয়া", "যিকর", "তাসবীহ", "ইস্তিগফার", "প্রার্থনা"),
        listOf("sabr", "sobor", "patience", "dhoirjo", "dhairya") to listOf("ধৈর্য", "সবর"),
        listOf("shanti", "peace", "salam", "jihad", "zihad", "war", "juddho", "sword", "tolowar") to listOf("শান্তি", "সালাম", "জিহাদ", "যুদ্ধ", "তলোয়ার"),
        listOf("nari", "woman", "women", "female", "meyeder", "parda", "hijab", "biye", "bibaho", "marriage", "polygyny", "talak", "divorce") to listOf("নারী", "পর্দা", "হিজাব", "বিবাহ", "বহুবিবাহ", "তালাক", "অধিকার"),
        listOf("ma", "baba", "pita", "mata", "parents", "mababa", "ma baba", "poribar", "family") to listOf("পিতা-মাতা", "মা", "বাবা", "পরিবার"),
        listOf("sotota", "sotto", "truth", "honesty", "mithya", "lie") to listOf("সত্য", "সততা", "সত্যবাদিতা", "মিথ্যা"),
        listOf("khoma", "forgiveness", "forgive", "maf", "tawba", "tauba", "gunah", "sin", "pap", "repent") to listOf("ক্ষমা", "মার্জনা", "তাওবা", "গুনাহ", "পাপ"),
        listOf("doya", "daya", "mercy", "rahmat", "compassion", "koruna", "karuna", "bhalobasha", "love") to listOf("দয়া", "রহমত", "করুণা", "ভালোবাসা", "প্রেম"),
        listOf("jannat", "behesht", "paradise", "heaven", "jahannam", "dozok", "hell", "akhirat", "afterlife", "qiyamat", "keyamat", "judgment") to listOf("জান্নাত", "জাহান্নাম", "আখিরাত", "কিয়ামত", "বিচার"),
        listOf("mrittu", "death", "moron", "kobor", "grave", "life", "jibon") to listOf("মৃত্যু", "কবর", "জীবন"),
        listOf("biggan", "science", "bigbang", "mohabishwo", "universe", "pani", "water", "somudro", "sea", "pahar", "mountain", "loha", "iron", "embryo", "bhrun") to listOf("বিজ্ঞান", "মহাবিশ্ব", "বিগ ব্যাং", "পানি", "সমুদ্র", "পর্বত", "লোহা", "ভ্রূণ"),
        listOf("ilm", "knowledge", "gyan", "geyan", "shikkha", "education", "study") to listOf("জ্ঞান", "ইলম", "শিক্ষা"),
        listOf("taqwa", "takwa", "takdir", "qadr", "fate", "bhaggo", "free will", "swadhin iccha") to listOf("তাকওয়া", "তাকদীর", "স্বাধীন ইচ্ছা", "পরীক্ষা"),
        listOf("halal", "haram", "mod", "alcohol", "wine", "beer", "strong drink", "shukor", "pork", "swine", "pig", "food", "khabar") to listOf("হালাল", "হারাম", "মদ", "নেশা", "শূকর", "খাদ্য"),
        listOf("sud", "shud", "riba", "interest", "usury", "lend", "loan", "debt", "rin", "creditor") to listOf("সুদ", "রিবা", "ঋণ", "দেনা", "মহাজন", "ধার"),
        listOf("churi", "theft", "steal", "rob", "thief") to listOf("চুরি", "ডাকাতি", "চোর"),
        listOf("hotya", "murder", "kill", "slay", "blood") to listOf("হত্যা", "নরহত্যা", "খুন"),
        listOf("zina", "jena", "adultery", "fornication") to listOf("ব্যভিচার", "যিনা", "অবৈধ"),
        listOf("nyay", "justice", "fair", "judge", "bichar", "oppression", "zulum") to listOf("ন্যায়", "ন্যায়", "বিচার", "ইনসাফ", "যুলুম", "জুলুম"),
        listOf("gorib", "poor", "needy", "orphan", "etim", "widow", "help", "serve") to listOf("গরিব", "দরিদ্র", "অসহায়", "এতিম", "বিধবা"),
        listOf("dharma", "dhormo", "religion", "faith", "bishwas", "iman", "belief") to listOf("ধর্ম", "ঈমান", "বিশ্বাস", "সত্যধর্ম"),
        listOf("dawat", "dawah", "tableegh", "dialogue", "songlap") to listOf("দাওয়াহ", "দাওয়াত", "সংলাপ"),
        listOf("das", "slave", "slavery", "dasprotha") to listOf("দাস", "দাসপ্রথা"),
        listOf("fatiha", "bakara", "baqarah", "imran", "nisa", "mayida", "maida", "kahf", "kahaf", "maryam", "mariam", "yasin", "yaseen", "rahman", "waqiah", "mulk", "ikhlas", "falaq", "nas") to
            listOf("ফাতিহা", "বাকারা", "ইমরান", "নিসা", "মায়িদাহ", "কাহফ", "মারইয়াম", "ইয়াসীন", "রহমান", "ওয়াকিয়াহ", "মুলক", "ইখলাস", "ফালাক", "নাস"),
        listOf("qibla", "kibla", "hijrat", "hijrah", "badar", "badr", "uhud", "khandak", "hudaybiya", "fath") to listOf("কিবলা", "হিজরত", "বদর", "উহুদ", "খন্দক", "হুদায়বিয়া"),
        listOf("rag", "krodh", "anger", "gussa", "hingsha", "jealousy", "hatred", "dushchinta", "tension", "worry", "prosanti") to listOf("ক্রোধ", "রাগ", "হিংসা", "দুশ্চিন্তা", "প্রশান্তি", "শত্রুতা")
    )

    fun expandSearchTerms(rawQuery: String): List<String> {
        val cleaned = rawQuery.trim().lowercase()
        if (cleaned.isEmpty()) return emptyList()

        val result = linkedSetOf(cleaned)
        val tokens = cleaned.split(Regex("[\\s,;:]+")).filter { it.length >= 2 }
        result.addAll(tokens)

        for ((keys, bnValues) in phoneticMap) {
            val hitEn = keys.any { key ->
                cleaned == key || cleaned.contains(key) || tokens.any { it == key || (key.length >= 4 && it.length >= 3 && key.startsWith(it)) }
            }
            val hitBn = bnValues.any { bn ->
                val bnLow = bn.lowercase()
                cleaned == bnLow || cleaned.contains(bnLow) || tokens.any { it == bnLow }
            }
            if (hitEn || hitBn) {
                // Bidirectional: Bengali searches also match English scripture texts, and English/Banglish match Bengali!
                result.addAll(bnValues.map { it.lowercase() })
                result.addAll(keys.map { it.lowercase() })
            }
        }
        return result.toList()
    }

    fun matches(text: String, expandedTerms: List<String>): Boolean {
        if (expandedTerms.isEmpty()) return false
        val low = text.lowercase()
        return expandedTerms.any { term -> low.contains(term) }
    }

    /**
     * Best Bengali keyword suggestion for displaying or sending to AI research.
     */
    fun primaryDisplayTerm(rawQuery: String): String {
        val cleaned = rawQuery.trim().lowercase()
        for ((keys, bnValues) in phoneticMap) {
            if (keys.any { it == cleaned || cleaned.contains(it) }) {
                return bnValues.first()
            }
        }
        return rawQuery.trim()
    }
}
