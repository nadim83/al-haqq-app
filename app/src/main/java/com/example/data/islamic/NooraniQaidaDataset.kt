package com.example.data.islamic

data class ArabicLetterItem(
    val order: Int,
    val arabic: String,
    val nameBn: String,
    val pronunciationBn: String,
    val makhrajNumber: Int,
    val makhrajZoneBn: String,
    val makhrajDetailBn: String,
    val isHeavy: Boolean = false,
    val isQalqalah: Boolean = false,
    val isThroat: Boolean = false,
    val formIsolated: String,
    val formInitial: String,
    val formMedial: String,
    val formFinal: String,
    val exampleArabic: String,
    val examplePronunciationBn: String,
    val exampleMeaningBn: String,
    val tipBn: String
)

data class MakhrajPointItem(
    val number: Int,
    val zoneTitleBn: String,
    val lettersArabic: String,
    val lettersNamesBn: String,
    val articulationBn: String,
    val practiceWordArabic: String,
    val practicePronunciationBn: String
)

data class TajweedRuleItem(
    val id: String,
    val categoryBn: String,
    val titleBn: String,
    val lettersBadge: String,
    val ruleSummaryBn: String,
    val exampleArabic: String,
    val examplePronunciationBn: String,
    val exampleNoteBn: String
)

data class QaidaQuizQuestion(
    val promptBn: String,
    val arabicDisplay: String,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationBn: String
)

object NooraniQaidaDataset {

    val letters: List<ArabicLetterItem> = listOf(
        ArabicLetterItem(
            1, "ا", "আলিফ", "আ", 1, "আল-জাওফ (মুখের ফাঁকা অংশ)",
            "মুখ ও গলার ভেতরের শূন্য স্থান থেকে টেনে উচ্চারণ হয় (যখন হরকত থাকে তখন হামযাহ হিসেবে পড়তে হয়)।",
            formIsolated = "ا", formInitial = "ا", formMedial = "ـا", formFinal = "ـا",
            exampleArabic = "أَسَدٌ", examplePronunciationBn = "আসাদুন", exampleMeaningBn = "সিংহ",
            tipBn = "আলিফের ওপর হরকত থাকলে তা হামযাহ-র মতো পড়া হয়।"
        ),
        ArabicLetterItem(
            2, "ب", "বা", "বা", 16, "আশ-শাফাতান (দুই ঠোঁট)",
            "দুই ঠোঁটের ভেজা অংশ একসাথে মিলিয়ে উচ্চারণ করুন।",
            isQalqalah = true,
            formIsolated = "ب", formInitial = "بـ", formMedial = "ـبـ", formFinal = "ـب",
            exampleArabic = "بَيْتٌ", examplePronunciationBn = "বাইতুন", exampleMeaningBn = "ঘর",
            tipBn = "সুকূন অবস্থায় 'ব' কলকালাহ (হালকা প্রতিধ্বনি) করে পড়তে হয়।"
        ),
        ArabicLetterItem(
            3, "ت", "তা", "তা", 11, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা ওপরের সামনের দুই দাঁতের গোড়ার সাথে লাগিয়ে নরমভাবে উচ্চারণ করুন।",
            formIsolated = "ت", formInitial = "تـ", formMedial = "ـتـ", formFinal = "ـت",
            exampleArabic = "تَمْرٌ", examplePronunciationBn = "তামরুন", exampleMeaningBn = "খেজুর",
            tipBn = "বাংলার 'ত'-এর চেয়ে আরও একটু নরম ও পাতলা করে বলুন।"
        ),
        ArabicLetterItem(
            4, "ث", "ছা", "ছা (নরম)", 13, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা ওপরের সামনের দুই দাঁতের আগার সাথে আলতোভাবে লাগিয়ে উচ্চারণ করুন।",
            formIsolated = "ث", formInitial = "ثـ", formMedial = "ـثـ", formFinal = "ـث",
            exampleArabic = "ثَوْبٌ", examplePronunciationBn = "ছাওবুন", exampleMeaningBn = "পোশাক",
            tipBn = "বাতাস ছাড়বেন কিন্তু শিস শব্দ হবে না — ইংরেজি 'th' (think)-এর মতো।"
        ),
        ArabicLetterItem(
            5, "ج", "জীম", "জীম", 7, "আল-লিসান (জিহ্বা)",
            "জিহ্বার মধ্যভাগ ওপরের তালুর মধ্যভাগের সাথে মিলিয়ে স্পষ্টভাবে উচ্চারণ করুন।",
            isQalqalah = true,
            formIsolated = "ج", formInitial = "جـ", formMedial = "ـجـ", formFinal = "ـج",
            exampleArabic = "جَنَّةٌ", examplePronunciationBn = "জান্নাতুন", exampleMeaningBn = "বাগান / জান্নাত",
            tipBn = "সুকূন অবস্থায় কলকালাহ করে পড়ুন, যেমন: أَجْرٌ (আজ্‌রুন)।"
        ),
        ArabicLetterItem(
            6, "ح", "হা (হালক)", "হা (গভীর শ্বাস)", 3, "আল-হালক (গলা)",
            "গলার মধ্যভাগ থেকে পরিষ্কার শ্বাস ছেড়ে উচ্চারণ করুন।",
            isThroat = true,
            formIsolated = "ح", formInitial = "حـ", formMedial = "ـحـ", formFinal = "ـح",
            exampleArabic = "حَمْدٌ", examplePronunciationBn = "হামদুন", exampleMeaningBn = "প্রশংসা",
            tipBn = "সাধারণ 'হ'-এর চেয়ে বেশি গলার ভেতর থেকে পরিষ্কার বাতাস দিয়ে বলুন।"
        ),
        ArabicLetterItem(
            7, "خ", "খ", "খ (মোটা)", 4, "আল-হালক (গলা)",
            "গলার ওপরের অংশ (মুখের কাছের) থেকে একটু খসখসে মোটা আওয়াজে উচ্চারণ করুন।",
            isHeavy = true, isThroat = true,
            formIsolated = "خ", formInitial = "خـ", formMedial = "ـخـ", formFinal = "ـخ",
            exampleArabic = "خَيْرٌ", examplePronunciationBn = "খাইরুন", exampleMeaningBn = "কল্যাণ",
            tipBn = "মোটা (তাফখীম) হরফ — মুখ গোল না করে গলার ওপর থেকে ভারী আওয়াজে পড়ুন।"
        ),
        ArabicLetterItem(
            8, "د", "দাল", "দ", 11, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা ওপরের সামনের দুই দাঁতের গোড়ায় লাগিয়ে স্পষ্ট উচ্চারণ করুন।",
            isQalqalah = true,
            formIsolated = "د", formInitial = "د", formMedial = "ـد", formFinal = "ـد",
            exampleArabic = "دِينٌ", examplePronunciationBn = "দীনুন", exampleMeaningBn = "ধর্ম / জীবনব্যবস্থা",
            tipBn = "সুকূন অবস্থায় কলকালাহ হবে, যেমন: قَدْ (কদ্‌)।"
        ),
        ArabicLetterItem(
            9, "ذ", "যাল", "য (নরম)", 13, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা ওপরের সামনের দুই দাঁতের আগায় আলতোভাবে লাগিয়ে উচ্চারণ করুন।",
            formIsolated = "ذ", formInitial = "ذ", formMedial = "ـذ", formFinal = "ـذ",
            exampleArabic = "ذِكْرٌ", examplePronunciationBn = "যিকরুন", exampleMeaningBn = "স্মরণ",
            tipBn = "ইংরেজি 'this'-এর 'th'-এর মতো নরমভাবে বলুন, ভোঁতা বা শিস শব্দ নয়।"
        ),
        ArabicLetterItem(
            10, "ر", "র", "র", 10, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগার ওপরের পিঠ ওপরের দাঁতের গোড়ার মাড়িতে লাগিয়ে উচ্চারণ করুন।",
            isHeavy = true,
            formIsolated = "ر", formInitial = "ر", formMedial = "ـر", formFinal = "ـر",
            exampleArabic = "رَبٌّ", examplePronunciationBn = "রব্বুন", exampleMeaningBn = "প্রতিপালক",
            tipBn = "যবর বা পেশ হলে মোটা, যের হলে পাতলা করে পড়তে হয়।"
        ),
        ArabicLetterItem(
            11, "ز", "যা", "যা (শিস)", 12, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা নিচের সামনের দাঁতের ভেতরের দিকের সাথে রেখে হালকা শিসসহ উচ্চারণ করুন।",
            formIsolated = "ز", formInitial = "ز", formMedial = "ـز", formFinal = "ـز",
            exampleArabic = "زَكَاةٌ", examplePronunciationBn = "যাকাতুন", exampleMeaningBn = "যাকাত / পবিত্রতা",
            tipBn = "ইংরেজি 'Z' (Zoo)-এর মতো স্পষ্ট কাঁপন ও শিস আওয়াজ হবে।"
        ),
        ArabicLetterItem(
            12, "س", "সীন", "স (শিস)", 12, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা নিচের সামনের দুই দাঁতের পেছনে রেখে পরিষ্কার শিস আওয়াজে উচ্চারণ করুন।",
            formIsolated = "س", formInitial = "سـ", formMedial = "ـسـ", formFinal = "ـس",
            exampleArabic = "سَلَامٌ", examplePronunciationBn = "সালামুন", exampleMeaningBn = "শান্তি",
            tipBn = "পাতলা হরফ — শিস (সাফীর) স্পষ্ট থাকবে, তবে মোটা করবেন না।"
        ),
        ArabicLetterItem(
            13, "ش", "শীন", "শ", 7, "আল-লিসান (জিহ্বা)",
            "জিহ্বার মধ্যভাগ ওপরের তালুর কাছাকাছি এনে বাতাস ছড়িয়ে (তাফাশশী) উচ্চারণ করুন।",
            formIsolated = "ش", formInitial = "شـ", formMedial = "ـشـ", formFinal = "ـش",
            exampleArabic = "شَمْسٌ", examplePronunciationBn = "শামসুন", exampleMeaningBn = "সূর্য",
            tipBn = "মুখের ভেতরে বাতাস ছড়িয়ে যাওয়ার বিশেষ গুণ (তাফাশশী) বজায় রাখুন।"
        ),
        ArabicLetterItem(
            14, "ص", "সদ", "স (মোটা)", 12, "আল-লিসান (জিহ্বা)",
            "জিহ্বার গোড়া ওপরের দিকে উঁচু করে নিচের দাঁতের ভেতরে রেখে মোটা ও শিসসহ উচ্চারণ করুন।",
            isHeavy = true,
            formIsolated = "ص", formInitial = "صـ", formMedial = "ـصـ", formFinal = "ـص",
            exampleArabic = "صَبْرٌ", examplePronunciationBn = "সবরুন", exampleMeaningBn = "ধৈর্য",
            tipBn = "সর্বদা মোটা (তাফখীম) এবং শিসযুক্ত হরফ — 'স'-এর মতো পাতলা করবেন না।"
        ),
        ArabicLetterItem(
            15, "ض", "দদ", "দ (ভারী)", 8, "আল-লিসান (জিহ্বা)",
            "জিহ্বার এক বা দুই পাশ ওপরের মাড়ির দাঁতের গোড়ার সাথে লাগিয়ে মোটা ও ভারীভাবে উচ্চারণ করুন।",
            isHeavy = true,
            formIsolated = "ض", formInitial = "ضـ", formMedial = "ـضـ", formFinal = "ـض",
            exampleArabic = "ضَحِكَ", examplePronunciationBn = "দাহিকা", exampleMeaningBn = "সে হেসেছে",
            tipBn = "এটি আরবির সবচেয়ে অনন্য হরফ — জিহ্বার কিনারা ও চাপসহ ধীরে উচ্চারণ করুন।"
        ),
        ArabicLetterItem(
            16, "ط", "ত্ব", "ত্ব (মোটা)", 11, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা ওপরের দাঁতের গোড়ায় লাগিয়ে এবং জিহ্বার গোড়া উঁচু করে মোটা আওয়াজে উচ্চারণ করুন।",
            isHeavy = true, isQalqalah = true,
            formIsolated = "ط", formInitial = "طـ", formMedial = "ـطـ", formFinal = "ـط",
            exampleArabic = "طَاهِرٌ", examplePronunciationBn = "ত্বহিরুন", exampleMeaningBn = "পবিত্র",
            tipBn = "সবচেয়ে শক্তিশালী মোটা হরফ এবং সুকূন অবস্থায় মোটা কলকালাহ হয়।"
        ),
        ArabicLetterItem(
            17, "ظ", "য্ব", "য্ব (মোটা)", 13, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা ওপরের সামনের দুই দাঁতের আগায় রেখে জিহ্বার গোড়া উঁচু করে মোটাভাবে উচ্চারণ করুন।",
            isHeavy = true,
            formIsolated = "ظ", formInitial = "ظـ", formMedial = "ـظـ", formFinal = "ـظ",
            exampleArabic = "ظُلْمٌ", examplePronunciationBn = "যুলমুন", exampleMeaningBn = "অবিচার / জুলুম",
            tipBn = "'যাল'-এর মতোই দাঁতের আগা থেকে, তবে গলা-তালু ভরে মোটা করে বলুন।"
        ),
        ArabicLetterItem(
            18, "ع", "আইন", "আ' (গভীর)", 3, "আল-হালক (গলা)",
            "গলার মধ্যভাগ একটু চেপে ধরে স্পষ্ট কম্পনসহ উচ্চারণ করুন।",
            isThroat = true,
            formIsolated = "ع", formInitial = "عـ", formMedial = "ـعـ", formFinal = "ـع",
            exampleArabic = "عِلْمٌ", examplePronunciationBn = "ই'লমুন", exampleMeaningBn = "জ্ঞান",
            tipBn = "হামযাহ (আ) থেকে আলাদা — গলার মাঝখানে সামান্য চাপ অনুভব করুন।"
        ),
        ArabicLetterItem(
            19, "غ", "গইন", "গ (গলার ওপর)", 4, "আল-হালক (গলা)",
            "গলার ওপরের অংশ থেকে গড়গড় করার মতো হালকা কম্পনসহ মোটাভাবে উচ্চারণ করুন।",
            isHeavy = true, isThroat = true,
            formIsolated = "غ", formInitial = "غـ", formMedial = "ـغـ", formFinal = "ـغ",
            exampleArabic = "غَفُورٌ", examplePronunciationBn = "গাফূরুন", exampleMeaningBn = "ক্ষমাশীল",
            tipBn = "মুখের পানি দিয়ে কুলি করার সময় যে স্থানে আওয়াজ হয় সেখান থেকে বলুন।"
        ),
        ArabicLetterItem(
            20, "ف", "ফা", "ফা", 15, "আশ-শাফাতান (ঠোঁট ও দাঁত)",
            "ওপরের সামনের দুই দাঁতের আগা নিচের ঠোঁটের ভেতরের ভেজা অংশে লাগিয়ে বাতাসসহ উচ্চারণ করুন।",
            formIsolated = "ف", formInitial = "فـ", formMedial = "ـفـ", formFinal = "ـف",
            exampleArabic = "فَجْرٌ", examplePronunciationBn = "ফাজরুন", exampleMeaningBn = "ভোর / ফজর",
            tipBn = "ইংরেজি 'F'-এর মতো — দুই ঠোঁট মিলিয়ে 'ফ' বলবেন না।"
        ),
        ArabicLetterItem(
            21, "ق", "কফ", "ক্ব (গভীর মোটা)", 5, "আল-লিসান (জিহ্বা)",
            "জিহ্বার একেবারে গোড়া ওপরের নরম তালুতে লাগিয়ে মোটা ও গভীরভাবে উচ্চারণ করুন।",
            isHeavy = true, isQalqalah = true,
            formIsolated = "ق", formInitial = "قـ", formMedial = "ـقـ", formFinal = "ـق",
            exampleArabic = "قَلْبٌ", examplePronunciationBn = "ক্বালবুন", exampleMeaningBn = "হৃদয় / অন্তর",
            tipBn = "সুকূন অবস্থায় স্পষ্ট মোটা কলকালাহ হয়, যেমন: الْفَلَقِ / حَقْ।"
        ),
        ArabicLetterItem(
            22, "ك", "কাফ", "ক (পাতলা)", 6, "আল-লিসান (জিহ্বা)",
            "কফ-এর মাখরাজের সামান্য সামনে জিহ্বার গোড়া ওপরের শক্ত তালুতে লাগিয়ে পাতলাভাবে উচ্চারণ করুন।",
            formIsolated = "ك", formInitial = "كـ", formMedial = "ـكـ", formFinal = "ـك",
            exampleArabic = "كِتَابٌ", examplePronunciationBn = "কিতাবুন", exampleMeaningBn = "কিতাব / বই",
            tipBn = "হালকা বাতাস (হামস) থাকবে, তবে 'কফ'-এর মতো মোটা করবেন না।"
        ),
        ArabicLetterItem(
            23, "ل", "লাম", "লা", 9, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগার কিনারা ওপরের সামনের দাঁতের মাড়ির সাথে লাগিয়ে নরমভাবে উচ্চারণ করুন।",
            formIsolated = "ل", formInitial = "لـ", formMedial = "ـلـ", formFinal = "ـل",
            exampleArabic = "لَيْلٌ", examplePronunciationBn = "লাইলুন", exampleMeaningBn = "রাত",
            tipBn = "'আল্লাহ' শব্দের আগে যবর বা পেশ থাকলে লাম মোটা হয়।"
        ),
        ArabicLetterItem(
            24, "م", "মীম", "মা", 16, "আশ-শাফাতান (দুই ঠোঁট)",
            "দুই ঠোঁটের শুষ্ক অংশ আলতোভাবে মিলিয়ে নাকের সামান্য গুন্নাহসহ উচ্চারণ করুন।",
            formIsolated = "م", formInitial = "مـ", formMedial = "ـمـ", formFinal = "ـم",
            exampleArabic = "مَسْجِدٌ", examplePronunciationBn = "মাসজিদুন", exampleMeaningBn = "মসজিদ",
            tipBn = "তাশদীদ থাকলে (مّ) কমপক্ষে এক আলিফ পরিমাণ গুন্নাহ করুন।"
        ),
        ArabicLetterItem(
            25, "ن", "নূন", "না", 10, "আল-লিসান (জিহ্বা)",
            "জিহ্বার আগা লাম-এর মাখরাজের একটু নিচে ওপরের মাড়িতে লাগিয়ে নাকের হালকা আওয়াজসহ বলুন।",
            formIsolated = "ن", formInitial = "نـ", formMedial = "ـنـ", formFinal = "ـن",
            exampleArabic = "نُورٌ", examplePronunciationBn = "নূরুন", exampleMeaningBn = "আলো / নূর",
            tipBn = "তাশদীদযুক্ত নূন (نّ)-এ এক আলিফ গুন্নাহ করা ওয়াজিব।"
        ),
        ArabicLetterItem(
            26, "و", "ওয়াও", "ওয়া", 16, "আশ-শাফাতান (দুই ঠোঁট)",
            "দুই ঠোঁট গোল করে সামান্য এগিয়ে দিয়ে উচ্চারণ করুন (ঠোঁট একেবারে বন্ধ হবে না)।",
            formIsolated = "و", formInitial = "و", formMedial = "ـو", formFinal = "ـو",
            exampleArabic = "وَرْدٌ", examplePronunciationBn = "ওয়ারদুন", exampleMeaningBn = "গোলাপ ফুল",
            tipBn = "বাংলা 'ভ' বা 'ও' নয় — ইংরেজি 'W' (Water)-এর মতো ঠোঁট গোল করুন।"
        ),
        ArabicLetterItem(
            27, "ه", "হা (গোল হা)", "হা (হালকা)", 2, "আল-হালক (গলা)",
            "গলার একেবারে নিচের (বুকের কাছের) অংশ থেকে সহজ ও হালকাভাবে উচ্চারণ করুন।",
            isThroat = true,
            formIsolated = "ه", formInitial = "هـ", formMedial = "ـهـ", formFinal = "ـه",
            exampleArabic = "هِدَايَةٌ", examplePronunciationBn = "হিদায়াতুন", exampleMeaningBn = "সঠিক পথনির্দেশ",
            tipBn = "হামযাহ-র সাথেই গলার নিচ থেকে বের হয় — বাংলার সাধারণ 'হ'-এর কাছাকাছি।"
        ),
        ArabicLetterItem(
            28, "ء", "হামযাহ", "আ / ই / উ", 2, "আল-হালক (গলা)",
            "গলার একেবারে নিচের অংশ থেকে থেমে স্পষ্ট ঝাঁকুনি দিয়ে উচ্চারণ করুন।",
            isThroat = true,
            formIsolated = "ء", formInitial = "أ", formMedial = "ـئـ", formFinal = "ـأ",
            exampleArabic = "إِيمَانٌ", examplePronunciationBn = "ঈমানুন", exampleMeaningBn = "বিশ্বাস / ঈমান",
            tipBn = "আইন-এর মতো গলা চাপবেন না — স্পষ্ট ও সংক্ষিপ্তভাবে বলুন।"
        ),
        ArabicLetterItem(
            29, "ي", "ইয়া", "ইয়া", 7, "আল-লিসান (জিহ্বা)",
            "জিহ্বার মধ্যভাগ ওপরের তালুর মধ্যভাগের দিকে উঠিয়ে নরমভাবে উচ্চারণ করুন।",
            formIsolated = "ي", formInitial = "يـ", formMedial = "ـيـ", formFinal = "ـي",
            exampleArabic = "يَوْمٌ", examplePronunciationBn = "ইয়াওমুন", exampleMeaningBn = "দিন",
            tipBn = "যের-এর পর সুকূনযুক্ত ইয়া (ـِيْ) হলে এক আলিফ টেনে মাদ্দ হবে।"
        )
    )

    val makharijList: List<MakhrajPointItem> = listOf(
        MakhrajPointItem(1, "১. আল-জাওফ (মুখের শূন্যস্থান)", "ا و ي", "মাদ্দের আলিফ, ওয়াও, ইয়া", "মুখ ও গলার ভেতরের ফাঁকা জায়গা থেকে ৩টি মাদ্দের হরফ টেনে উচ্চারিত হয়।", "نُوحِيهَا", "নূ-হী-হা"),
        MakhrajPointItem(2, "২. আল-হালক (গলার নিচ)", "ء ه", "হামযাহ, গোল হা", "গলার একেবারে নিচের (বুকের দিকের) অংশ থেকে বের হয়।", "أَهْلٌ", "আহলুন"),
        MakhrajPointItem(3, "৩. আল-হালক (গলার মধ্যভাগ)", "ع ح", "আইন, হা (হালক)", "গলার ঠিক মাঝখানের অংশ থেকে পরিষ্কারভাবে উচ্চারিত হয়।", "عَلِيمٌ حَكِيمٌ", "আ'লীমুন হাকীমুন"),
        MakhrajPointItem(4, "৪. আল-হালক (গলার ওপর)", "غ خ", "গইন, খ", "মুখের কাছাকাছি গলার ওপরের অংশ থেকে মোটা আওয়াজে বের হয়।", "غَفُورٌ خَبِيرٌ", "গাফূরুন খাবীরুন"),
        MakhrajPointItem(5, "৫. আল-লিসান (জিহ্বার গোড়া)", "ق", "কফ", "জিহ্বার একেবারে গোড়া ও ওপরের নরম তালু।", "قُرْآنٌ", "ক্বুরআনুন"),
        MakhrajPointItem(6, "৬. আল-লিসান (গোড়ার সামান্য সামনে)", "ك", "কাফ", "কফ-এর একটু সামনে জিহ্বার গোড়া ও ওপরের শক্ত তালু।", "كَرِيمٌ", "কারীমুন"),
        MakhrajPointItem(7, "৭. আল-লিসান (জিহ্বার মধ্যভাগ)", "ج ش ي", "জীম, শীন, ইয়া", "জিহ্বার মধ্যভাগ ও বরাবর ওপরের তালু।", "جَشِي", "জা-শী"),
        MakhrajPointItem(8, "৮. আল-লিসান (জিহ্বার পাশ)", "ض", "দদ", "জিহ্বার পাশ ও ওপরের মাড়ির দাঁতের গোড়া।", "ضَالِّينَ", "দল্লীন"),
        MakhrajPointItem(9, "৯. আল-লিসান (আগার কিনারা)", "ل", "লাম", "জিহ্বার আগার কিনারা ও ওপরের সামনের দাঁতের মাড়ি।", "لَقَدْ", "লাক্বাদ"),
        MakhrajPointItem(10, "১০. আল-লিসান (জিহ্বার আগা)", "ن", "নূন", "লাম-এর একটু নিচে ওপরের মাড়ির সাথে জিহ্বার আগা।", "نَعْبُدُ", "না'বুদু"),
        MakhrajPointItem(11, "১১. আল-লিসান (আগার পিঠ)", "ر", "র", "নূন-এর একটু ভেতরে জিহ্বার আগার ওপরের পিঠ ও মাড়ি।", "رَحْمَةٌ", "রাহমাতুন"),
        MakhrajPointItem(12, "১২. আল-লিসান (আগা ও দাঁতের গোড়া)", "ط د ت", "ত্ব, দাল, তা", "জিহ্বার আগা ও ওপরের সামনের দুই দাঁতের গোড়া।", "تَبَّتْ يَدَ", "তাব্বাত ইয়াদা"),
        MakhrajPointItem(13, "১৩. আল-লিসান (শিস হরফ)", "ص ز س", "সদ, যা, সীন", "জিহ্বার আগা ও নিচের সামনের দাঁতের ভেতরের অংশ।", "صِرَاطَ", "সিরত্বা"),
        MakhrajPointItem(14, "১৪. আল-লিসান (নরম দাঁতের আগা)", "ظ ذ ث", "য্ব, যাল, ছা", "জিহ্বার আগা ও ওপরের সামনের দুই দাঁতের আগা।", "ذٰلِكَ", "যালিকা"),
        MakhrajPointItem(15, "১৫. আশ-শাফাতান (দাঁত ও ঠোঁট)", "ف", "ফা", "ওপরের সামনের দুই দাঁতের আগা ও নিচের ঠোঁটের ভেতরের ভেজা অংশ।", "فَصَلِّ", "ফাসাল্লি"),
        MakhrajPointItem(16, "১৬. আশ-শাফাতান (দুই ঠোঁট)", "ب م و", "বা, মীম, ওয়াও", "দুই ঠোঁট থেকে — ব (ভেজা), ম (শুষ্ক), ও (গোল করে)।", "بِسْمِ", "বিসমি"),
        MakhrajPointItem(17, "১৭. আল-খাইশূম (নাকের বাঁশি)", "غُنَّة", "গুন্নাহ (নাকের আওয়াজ)", "তাশদীদযুক্ত নূন, মীম ও ইখফা/ইদগামের সময় নাকের ছিদ্র থেকে গুন্নাহ বের হয়।", "إِنَّا", "ইন্না (১ আলিফ)")
    )

    val tajweedRules: List<TajweedRuleItem> = listOf(
        TajweedRuleItem(
            "t_harakat", "মৌলিক হরকত", "যবর, যের ও পেশ (হরকত)", "ـَ  ـِ  ـُ",
            "যবর (ওপরের দাগ) 'আ', যের (নিচের দাগ) 'ই' এবং পেশ 'উ' ধ্বনি দেয়। হরকতযুক্ত হরফ তাড়াতাড়ি পড়ুন, অহেতুক টানবেন না।",
            "كَتَبَ • كُتِبَ", "কাতাবা • কুতিবা", "এক হরকতের সময় শুধু ১ আঙুল ভাঁজ বা সোজা করার সমান।"
        ),
        TajweedRuleItem(
            "t_tanveen", "মৌলিক হরকত", "তানভীন (দুই যবর, দুই যের, দুই পেশ)", "ـً  ـٍ  ـٌ",
            "দুই যবর, দুই যের বা দুই পেশ হলে শব্দের শেষে একটি অতিরিক্ত 'ন' (নূন সাকিন) উচ্চারিত হয়।",
            "كِتَابًا • كِتَابٍ • كِتَابٌ", "কিতাবান • কিতাবিন • কিতাবুন", "ওয়াক্ফ (থামা) করলে দুই যবর এক আলিফ মাদ্দে বদলে যায়।"
        ),
        TajweedRuleItem(
            "t_sukoon", "মৌলিক নিয়ম", "সুকূন / জযম ও তাশদীদ", "ـْ  ـّ",
            "জযম (ـْ) থাকলে আগের হরফের সাথে মিলিয়ে একবার পড়ুন। তাশদীদ (ـّ) থাকলে হরফটি দুইবার (একবার জযম, একবার হরকত) জোর দিয়ে পড়ুন।",
            "رَبِّ • أَكْبَرُ", "রব্বি • আকবারু", "তাশদীদযুক্ত নূন (نّ) ও মীম (مّ)-এ ১ আলিফ গুন্নাহ ওয়াজিব।"
        ),
        TajweedRuleItem(
            "t_qalqalah", "গুণাবলি (সিফাত)", "কলকালাহ (প্রতিধ্বনি)", "ق ط ب ج د",
            "মনে রাখার শব্দ: 'কুতুবু জাদ' (قُطْبُ جَدٍ)। এই ৫টি হরফে জযম (সুকূন) থাকলে বা থামলে হালকা ধাক্কা/প্রতিধ্বনি করে পড়তে হয়।",
            "أَحَدْ • لَمْ يَلِدْ", "আহাদ্‌ • লাম ইয়ালিদ‌্", "মাঝখানে হলে ছোট, আয়াতের শেষে থামলে বড় কলকালাহ হয়।"
        ),
        TajweedRuleItem(
            "t_izhar", "নূন সাকিন ও তানভীন", "১. ইযহার (স্পষ্ট পড়া)", "ء ه ع ح غ خ",
            "নূন সাকিন বা তানভীনের পর ৬টি গলার হরফ (হুরূফে হালকী) এলে কোনো গুন্নাহ ছাড়া স্পষ্টভাবে পড়ুন।",
            "مِنْ خَوْفٍ • عَلِيمٌ حَكِيمٌ", "মিন খওফিন • আ'লীমুন হাকীমুন", "নূনের আওয়াজ পরিষ্কার শোনা যাবে, টেনে গুন্নাহ করবেন না।"
        ),
        TajweedRuleItem(
            "t_idgham", "নূন সাকিন ও তানভীন", "২. ইদগাম (মিলিয়ে পড়া)", "ي ر م ل و ن",
            "মনে রাখার শব্দ: 'ইয়ারমালূন'। ي ن م و এলে গুন্নাহসহ (১ আলিফ) মিলিয়ে এবং ل ر এলে গুন্নাহ ছাড়া মিলিয়ে পড়ুন।",
            "مِنْ يَقُولُ • مِنْ رَبِّهِمْ", "মিঁই-ইয়াকূলু • মির-রব্বিহিম", "নূনের চিহ্ন মিলিয়ে পরের হরফের ওপর তাশদীদের মতো পড়বেন।"
        ),
        TajweedRuleItem(
            "t_iqlab", "নূন সাকিন ও তানভীন", "৩. ইকলাব (বদলে পড়া)", "ب",
            "নূন সাকিন বা তানভীনের পর 'বা' (ب) এলে নূনকে 'মীম'-এ বদলে ১ আলিফ গুন্নাহসহ পড়তে হয়।",
            "مِنْ بَعْدِ", "মিম্‌-বা'দি (গুন্নাহসহ)", "মীম বলার সময় দুই ঠোঁট আলতোভাবে লাগিয়ে রাখুন।"
        ),
        TajweedRuleItem(
            "t_ikhfa", "নূন সাকিন ও তানভীন", "৪. ইখফা (গোপন গুন্নাহ)", "বাকি ১৫ হরফ",
            "ইযহার, ইদগাম ও ইকলাবের হরফ বাদে বাকি ১৫টি হরফ এলে নূনের আওয়াজ নাকে লুকিয়ে ১ আলিফ গুন্নাহসহ পড়ুন।",
            "مِنْ قَبْلُ • كُنْتُمْ", "মিং-ক্বাবলু • কুংতুম", "পরবর্তী হরফটি মোটা হলে গুন্নাহও মোটা করে পড়ুন।"
        ),
        TajweedRuleItem(
            "t_meem_sakin", "মীম সাকিন", "মীম সাকিনের ৩টি নিয়ম", "م — ب",
            "মীম সাকিনের পর م এলে গুন্নাহসহ ইদগাম (মীম শাফাভী), ب এলে ইখফা শাফাভী, বাকি সব হরফে স্পষ্ট ইযহার শাফাভী হবে।",
            "تَرْمِيهِمْ بِحِجَارَةٍ", "তারমীহিম্‌-বিহিজারাতিন", "ইখফা শাফাভীতে ১ আলিফ নাকের গুন্নাহ বজায় রাখুন।"
        ),
        TajweedRuleItem(
            "t_madd", "মাদ্দ (টেনে পড়া)", "মাদ্দে আসলী ও ফরঈ", "ا و ي",
            "যবরের পর খালি আলিফ, যের-এর পর জযমযুক্ত ইয়া, পেশের পর জযমযুক্ত ওয়াও হলে ১ আলিফ (মাদ্দে আসলী)। হামযাহ বা তাশদীদ থাকলে ৩–৪ আলিফ টেনে পড়ুন।",
            "قَالَ • قِيلَ • جَاءَ", "ক্বা-লা (১) • জী-আ (৩–৪ আলিফ)", "টানার সময় শ্বাস স্থির রেখে সমান গতিতে পড়ুন।"
        ),
        TajweedRuleItem(
            "t_ra_allah", "বিশেষ নিয়ম", "র (ر) এবং 'আল্লাহ' শব্দের লাম", "ر  •  اللّٰه",
            "র-এ যবর/পেশ থাকলে মোটা, যের থাকলে পাতলা। 'আল্লাহ' শব্দের আগে যবর বা পেশ থাকলে লাম মোটা (আল্ল-হু), যের থাকলে পাতলা (লিল্লাহি)।",
            "بِسْمِ اللّٰهِ • قُلْ هُوَ اللّٰهُ", "বিসমিল্লা-হি (পাতলা) • কুল হুয়াল্ল-হু (মোটা)", "এই সূক্ষ্ম নিয়মটি মানলে তিলাওয়াত অত্যন্ত সুন্দর হয়।"
        )
    )

    val quizQuestions: List<QaidaQuizQuestion> = listOf(
        QaidaQuizQuestion(
            "নিচের কোন হরফটি কলকালাহর (প্রতিধ্বনি) অন্তর্ভুক্ত?",
            "ق ط ب ج د",
            listOf("س (সীন)", "ق (কফ)", "م (মীম)", "ن (নূন)"),
            1,
            "কলকালাহর ৫টি হরফ হলো: ق ط ب ج د (কুতুবু জাদ)।"
        ),
        QaidaQuizQuestion(
            "এই হরফটির সঠিক মাখরাজ (উচ্চারণস্থল) কোনটি?",
            "ع",
            listOf("দুই ঠোঁট", "গলার নিচের অংশ", "গলার মধ্যভাগ", "জিহ্বার আগা"),
            2,
            "ع (আইন) ও ح (হা) গলার ঠিক মধ্যভাগ থেকে উচ্চারিত হয়।"
        ),
        QaidaQuizQuestion(
            "নূন সাকিন বা তানভীনের পর 'ب' (বা) এলে কী নিয়ম হয়?",
            "مِنْ بَعْدِ",
            listOf("ইযহার (স্পষ্ট)", "ইকলাব (মীম করে গুন্নাহ)", "কলকালাহ", "মাদ্দে আসলী"),
            1,
            "ইকলাবের হরফ মাত্র ১টি — 'ب'। নূন মীমে বদলে ১ আলিফ গুন্নাহসহ পড়তে হয়।"
        ),
        QaidaQuizQuestion(
            "নিচের কোন হরফটি ওপরের দাঁতের আগা ও নিচের ঠোঁটের ভেতরের অংশ থেকে বের হয়?",
            "ف",
            listOf("ب (বা)", "ف (ফা)", "و (ওয়াও)", "م (মীম)"),
            1,
            "ف (ফা) ওপরের সামনের দুই দাঁতের আগা ও নিচের ঠোঁটের ভেজা অংশ থেকে বের হয়।"
        ),
        QaidaQuizQuestion(
            "ইযহার (গলার হরফ) মোট কয়টি?",
            "ء ه ع ح غ خ",
            listOf("৪টি", "৫টি", "৬টি", "১৫টি"),
            2,
            "হুরূফে হালকী বা গলার হরফ মোট ৬টি: ء ه ع ح غ خ।"
        ),
        QaidaQuizQuestion(
            "এই শব্দে 'আল্লাহ' শব্দের লাম কীভাবে পড়তে হয়?",
            "بِسْمِ اللّٰهِ",
            listOf("মোটা (তাফখীম)", "পাতলা (তারকীক)", "গুন্নাহসহ", "কলকালাহসহ"),
            1,
            "'আল্লাহ' শব্দের আগে যের থাকলে লাম পাতলা করে পড়তে হয় (বিসমিল্লা-হি)।"
        ),
        QaidaQuizQuestion(
            "মাদ্দে আসলী (স্বাভাবিক মাদ্দ) কত আলিফ টেনে পড়তে হয়?",
            "قَالَ • قِيلَ",
            listOf("টানা যাবে না", "১ আলিফ (২ হরকত)", "৩ আলিফ", "৪ আলিফ"),
            1,
            "মাদ্দে আসলী ১ আলিফ পরিমাণ (২ হরকত সমান) টেনে পড়তে হয়।"
        ),
        QaidaQuizQuestion(
            "শিসযুক্ত (সাফীর) ৩টি হরফ কোনগুলো?",
            "ص ز س",
            listOf("ث ذ ظ", "ص ز س", "ب م و", "ط د ت"),
            1,
            "সদ (ص), যা (ز), এবং সীন (س) এই তিনটি হরফ শিস (সাফীর) আওয়াজসহ বের হয়।"
        )
    )
}
