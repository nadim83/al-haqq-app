package com.example.data.scriptures

private data class BibleBookSpec(
    val id: String,
    val apiName: String,
    val nameBn: String,
    val originalName: String,
    val searchKeywords: String,
    val isOldTestament: Boolean,
    val categoryBn: String,
    val chapterCount: Int,
    val summaryBn: String
)

private val BIBLE_SPECS: List<BibleBookSpec> = listOf(
    // ==================== OLD TESTAMENT (পুরাতন নিয়ম — ৩৯টি পুস্তক) ====================
    BibleBookSpec("bible_genesis", "Genesis", "আদিপুস্তক", "Genesis • বেরেসিত", "genesis adipustok bereshit torah creation adam abraham joseph", true, "তাওরাত (পঞ্চপুস্তক)", 50, "বিশ্বসৃষ্টি, আদম-হাওয়া, নূহ, ইব্রাহীম, ইসহাক, ইয়াকুব ও ইউসুফ (আ.)-এর বিবরণ।"),
    BibleBookSpec("bible_exodus", "Exodus", "যাত্রাপুস্তক", "Exodus • শেমোত", "exodus jatrapustok moses musa ten commandments sinai", true, "তাওরাত (পঞ্চপুস্তক)", 40, "মিসর থেকে বনি-ইসরায়েলের মুক্তি, মূসা (আ.)-এর নবুওয়াত ও সিনাই পর্বতে দশ আজ্ঞা।"),
    BibleBookSpec("bible_leviticus", "Leviticus", "লেবীয় পুস্তক", "Leviticus • ভয়িকরা", "leviticus lebiyo law purity sacrifice", true, "তাওরাত (পঞ্চপুস্তক)", 27, "পবিত্রতা, ইবাদত, নৈতিক বিধান ও ন্যায়-অন্যায় সংক্রান্ত শরীয়তি নিয়মাবলি।"),
    BibleBookSpec("bible_numbers", "Numbers", "গণনাপুস্তক", "Numbers • বামিদবার", "numbers gononapustok wilderness israel", true, "তাওরাত (পঞ্চপুস্তক)", 36, "মরুপ্রান্তরে চল্লিশ বছরের সফর, শৃঙ্খলা ও স্রষ্টার ওপর আস্থার পরীক্ষা।"),
    BibleBookSpec("bible_deuteronomy", "Deuteronomy", "দ্বিতীয় বিবরণ", "Deuteronomy • দেবারিম", "deuteronomy dwitiyo biboron shema prophecy 18 18", true, "তাওরাত (পঞ্চপুস্তক)", 34, "শেমা ইসরায়েল (৬:৪ একত্ববাদ), মূসা (আ.)-এর শেষ ভাষণ ও ভবিষ্যৎ নবীর সুসংবাদ (১৮:১৮)।"),
    BibleBookSpec("bible_joshua", "Joshua", "যিহোশূয়", "Joshua • ইয়েহোশুয়া", "joshua jihoshuyo yusha canaan", true, "ঐতিহাসিক পুস্তক", 24, "মূসা (আ.)-এর পর ইউশা ইবনে নূন (আ.)-এর নেতৃত্বে সত্য ও ন্যায় প্রতিষ্ঠার সংগ্রাম।"),
    BibleBookSpec("bible_judges", "Judges", "বিচারকর্তৃগণ", "Judges • শোফতিম", "judges bicharkortrigon gideon samson", true, "ঐতিহাসিক পুস্তক", 21, "বিভিন্ন বিচারকদের যুগ ও অন্যায় থেকে ফিরে তাওহীদে প্রত্যাবর্তনের শিক্ষা।"),
    BibleBookSpec("bible_ruth", "Ruth", "রূতের বিবরণ", "Ruth • রূত", "ruth rut loyalty kindness", true, "ঐতিহাসিক পুস্তক", 4, "বিশ্বস্ততা, পারিবারিক শ্রদ্ধা ও মানবিক দয়ার অনুপম কাহিনি।"),
    BibleBookSpec("bible_1samuel", "1 Samuel", "১ শমূয়েল", "1 Samuel • ১ শেমুয়েল", "1 samuel shomuyel david saul goliath", true, "ঐতিহাসিক পুস্তক", 31, "নবী শমূয়েল, তালুত (শৌল) ও তরুণ দাউদ (আ.)-এর জালুত বিজয়ের ইতিহাস।"),
    BibleBookSpec("bible_2samuel", "2 Samuel", "২ শমূয়েল", "2 Samuel • ২ শেমুয়েল", "2 samuel shomuyel david king", true, "ঐতিহাসিক পুস্তক", 24, "হযরত দাউদ (আ.)-এর শাসনামল, ন্যায়বিচার ও অনুশোচনার বিবরণ।"),
    BibleBookSpec("bible_1kings", "1 Kings", "১ রাজাবলি", "1 Kings • ১ মেলাখিম", "1 kings rajaboli solomon suleiman elijah", true, "ঐতিহাসিক পুস্তক", 22, "হযরত সুলাইমান (আ.)-এর প্রজ্ঞা, ইবাদতখানা নির্মাণ ও নবী ইলিয়াস (আ.)-এর দাওয়াত।"),
    BibleBookSpec("bible_2kings", "2 Kings", "২ রাজাবলি", "2 Kings • ২ মেলাখিম", "2 kings rajaboli elisha al yasa", true, "ঐতিহাসিক পুস্তক", 25, "আল-ইয়াসা (আ.) ও পরবর্তী নবীগণের উপদেশ এবং সৎপথে চলার সতর্কবার্তা।"),
    BibleBookSpec("bible_1chronicles", "1 Chronicles", "১ বংশাবলি", "1 Chronicles • ১ দিবরে হায়ামিম", "1 chronicles bongshaboli genealogy david", true, "ঐতিহাসিক পুস্তক", 29, "বংশতালিকা, দাউদ (আ.)-এর প্রশংসাগীতি ও ইবাদতের শৃঙ্খলা।"),
    BibleBookSpec("bible_2chronicles", "2 Chronicles", "২ বংশাবলি", "2 Chronicles • ২ দিবরে হায়ামিম", "2 chronicles bongshaboli solomon temple", true, "ঐতিহাসিক পুস্তক", 36, "সুলাইমান (আ.)-এর যুগ ও ধার্মিক শাসকদের সংস্কারমূলক ইতিহাস।"),
    BibleBookSpec("bible_ezra", "Ezra", "ইষ্রা", "Ezra • এজরা উযাইর", "ezra ishra uzair return jerusalem", true, "ঐতিহাসিক পুস্তক", 10, "নির্বাসন শেষে পুনর্গঠন ও ঐশী বিধানের প্রতি ফিরে আসার প্রচেষ্টা।"),
    BibleBookSpec("bible_nehemiah", "Nehemiah", "নহিমিয়", "Nehemiah • নেহেমিয়া", "nehemiah nohimiyo rebuild prayer", true, "ঐতিহাসিক পুস্তক", 13, "জেরুজালেম পুনর্নির্মাণ, সামাজিক ন্যায়বিচার ও ঐশী আইনের পাঠ।"),
    BibleBookSpec("bible_esther", "Esther", "ইষ্টের", "Esther • এস্তের", "esther ishter providence courage", true, "ঐতিহাসিক পুস্তক", 10, "সত্য ও জাতির রক্ষায় সাহসিকতা এবং স্রষ্টার গুপ্ত পরিকল্পনার বিবরণ।"),
    BibleBookSpec("bible_job", "Job", "ইয়োব", "Job • ইয়োব (আইয়ুব আ.)", "job iyob ayyub patience sabr", true, "প্রজ্ঞা ও কাব্য", 42, "হযরত আইয়ুব (আ.)-এর অসীম ধৈর্য (সবর), পরীক্ষা ও স্রষ্টার মহিমার সংলাপ।"),
    BibleBookSpec("bible_psalms", "Psalms", "গীতসংহিতা (যাবূর)", "Psalms • তেহিল্লিম", "psalms gitsonghita zabur david prayer praise", true, "যাবূর ও স্তোত্র", 150, "হযরত দাউদ (আ.)-এর ১৫০টি প্রশংসাগীতি, সিজদা, প্রার্থনা ও স্রষ্টার ওপর নির্ভরতার বাণী।"),
    BibleBookSpec("bible_proverbs", "Proverbs", "হিতোপদেশ", "Proverbs • মিশলেই", "proverbs hitopodesh wisdom solomon", true, "প্রজ্ঞা ও নীতি", 31, "প্রজ্ঞা, সততা, পিতা-মাতার সম্মান, বিনয় ও নৈতিক জীবনের ৩১ অধ্যায়ের উপদেশ।"),
    BibleBookSpec("bible_ecclesiastes", "Ecclesiastes", "উপদেশক", "Ecclesiastes • কোহেলেত", "ecclesiastes upodeshok vanity life meaning", true, "প্রজ্ঞা ও নীতি", 12, "পার্থিব জীবনের ক্ষণস্থায়িত্ব এবং স্রষ্টাকে ভয় ও তাঁর আদেশ পালনের চিরন্তন উপদেশ।"),
    BibleBookSpec("bible_songofsolomon", "Song of Solomon", "পরমগীত", "Song of Solomon • শির হাশিরিম", "song of solomon poromgit love allegory", true, "কাব্যগ্রন্থ", 8, "ভালোবাসা, বিশ্বস্ততা ও আধ্যাত্মিক অনুরাগের রূপক কাব্য।"),
    BibleBookSpec("bible_isaiah", "Isaiah", "যিশাইয়", "Isaiah • ইয়েশাইয়াহু", "isaiah jishaiyo tawhid monotheism prophecy 42 45", true, "বৃহৎ নবীগণ", 66, "একত্ববাদের বজ্রকণ্ঠ (৪৫:৫ আমিই একমাত্র ঈশ্বর), ন্যায়বিচার ও মনোনীত দাসের (৪২:১) ভবিষ্যদ্বাণী।"),
    BibleBookSpec("bible_jeremiah", "Jeremiah", "যিরমিয়", "Jeremiah • ইয়ারমিয়াহু", "jeremiah jirmiyo repentance covenant", true, "বৃহৎ নবীগণ", 52, "মূর্তিপূজার বিরুদ্ধে সতর্কতা, অন্তরের তাওবা ও আন্তরিক বিশ্বাসের আহ্বান।"),
    BibleBookSpec("bible_lamentations", "Lamentations", "বিলাপ", "Lamentations • এইখা", "lamentations bilap mercy faithfulness", true, "বৃহৎ নবীগণ", 5, "বিপদে ধৈর্য, আত্মসমালোচনা ও স্রষ্টার চিরন্তন করুণার ওপর ভরসা।"),
    BibleBookSpec("bible_ezekiel", "Ezekiel", "যিহিষ্কেল", "Ezekiel • ইয়েহেজকেল", "ezekiel jihiskel responsibility soul", true, "বৃহৎ নবীগণ", 48, "ব্যক্তিগত দায়বদ্ধতা (কেউ অন্যের পাপ বহন করবে না — ১৮:২০) ও আধ্যাত্মিক পুনর্জাগরণ।"),
    BibleBookSpec("bible_daniel", "Daniel", "দানিয়েল", "Daniel • দানিয়েল", "daniel daniyel prayer vision sovereignty", true, "বৃহৎ নবীগণ", 12, "হযরত দানিয়েল (আ.)-এর ঈমানি দৃঢ়তা, প্রার্থনা ও স্রষ্টার চিরস্থায়ী রাজত্বের দর্শন।"),
    BibleBookSpec("bible_hosea", "Hosea", "হোশেয়", "Hosea • হোশেয়া", "hosea hosheyo mercy love knowledge", true, "ক্ষুদ্র নবীগণ", 14, "অনুষ্ঠানসর্বস্বতার বদলে স্রষ্টা দয়া ও প্রকৃত জ্ঞান চান (৬:৬)।"),
    BibleBookSpec("bible_joel", "Joel", "যোয়েল", "Joel • ইয়োয়েল", "joel joyel repentance day of lord", true, "ক্ষুদ্র নবীগণ", 3, "আন্তরিক হৃদয়ে অনুতাপ ও ন্যায়ের পথে ফিরে আসার আহ্বান।"),
    BibleBookSpec("bible_amos", "Amos", "আমোষ", "Amos • আমোস", "amos amosh justice poor righteousness", true, "ক্ষুদ্র নবীগণ", 9, "দরিদ্র-অসহায়দের ওপর অবিচারের তীব্র প্রতিবাদ এবং ন্যায়বিচার প্রতিষ্ঠার ডাক।"),
    BibleBookSpec("bible_obadiah", "Obadiah", "ওবদিয়", "Obadiah • ওবাদিয়াহ", "obadiah obdiyo pride justice", true, "ক্ষুদ্র নবীগণ", 1, "অহংকারের পতন ও স্রষ্টার চূড়ান্ত ন্যায়বিচারের সংক্ষিপ্ত বার্তা।"),
    BibleBookSpec("bible_jonah", "Jonah", "যোনা (ইউনুস আ.)", "Jonah • ইয়োনাহ", "jonah jona yunus mercy repentance nineveh", true, "ক্ষুদ্র নবীগণ", 4, "হযরত ইউনুস (আ.)-এর ঘটনা এবং অনুতপ্ত জাতির প্রতি স্রষ্টার অসীম ক্ষমা।"),
    BibleBookSpec("bible_micah", "Micah", "মীখা", "Micah • মিখাহ", "micah mikha justice mercy humility 6 8", true, "ক্ষুদ্র নবীগণ", 7, "ন্যায় আচরণ, দয়া ভালোবাসা ও বিনম্রভাবে স্রষ্টার পথে চলার শিক্ষা (৬:৮)।"),
    BibleBookSpec("bible_nahum", "Nahum", "নহূম", "Nahum • নাহুম", "nahum nohum refuge justice", true, "ক্ষুদ্র নবীগণ", 3, "অত্যাচারীর পতন ও স্রষ্টাকে আশ্রয় গ্রহণকারীদের নিরাপত্তা।"),
    BibleBookSpec("bible_habakkuk", "Habakkuk", "হবক্কূক", "Habakkuk • হাবাক্কুক", "habakkuk hobokkuk faith patience", true, "ক্ষুদ্র নবীগণ", 3, "বিশ্বাসের দৃঢ়তা ও স্রষ্টার ন্যায়পরায়ণতার প্রতি অটল আস্থা।"),
    BibleBookSpec("bible_zephaniah", "Zephaniah", "সফনিয়", "Zephaniah • সেফানিয়াহ", "zephaniah sofoniyo humility pure speech", true, "ক্ষুদ্র নবীগণ", 3, "নম্রতা, ন্যায়নিষ্ঠা ও পবিত্র ভাষায় স্রষ্টার নাম স্মরণের অঙ্গীকার।"),
    BibleBookSpec("bible_haggai", "Haggai", "হগয়", "Haggai • হাগাই", "haggai hogoy temple priority", true, "ক্ষুদ্র নবীগণ", 2, "আত্মিক মূল্যবোধকে অগ্রাধিকার ও ইবাদতের গৃহ নির্মাণের আহ্বান।"),
    BibleBookSpec("bible_zechariah", "Zechariah", "সখরিয়", "Zechariah • জেখারিয়াহ", "zechariah sokhoriyo zakariya mercy truth", true, "ক্ষুদ্র নবীগণ", 14, "সত্যবাদিতা, শান্তি, এতিম-বিধবার প্রতি দয়া ও একত্ববাদের ঘোষণা (১৪:৯)।"),
    BibleBookSpec("bible_malachi", "Malachi", "মালাখি", "Malachi • মালাখি", "malachi malakhi purity justice", true, "ক্ষুদ্র নবীগণ", 4, "পুরাতন নিয়মের শেষ পুস্তক; স্রষ্টার একত্ব, সততা ও ন্যায়ের সতর্কবাণী।"),

    // ==================== NEW TESTAMENT (নতুন নিয়ম — ২৭টি পুস্তক) ====================
    BibleBookSpec("bible_matthew", "Matthew", "মথি", "Gospel of Matthew", "matthew mothi gospel injil sermon mount isa jesus", false, "সুসমাচার (ইঞ্জিল)", 28, "পর্বত-উপদেশ (৫–৭), প্রভুর প্রার্থনা, ক্ষমা ও গেথসেমানীতে সিজদা।"),
    BibleBookSpec("bible_mark", "Mark", "মার্ক", "Gospel of Mark", "mark mark gospel injil 12 29 one god", false, "সুসমাচার (ইঞ্জিল)", 16, "প্রথম ও প্রধান আজ্ঞা 'আমাদের ঈশ্বর প্রভু এক' (১২:২৯) এবং মানবসেবার শিক্ষা।"),
    BibleBookSpec("bible_luke", "Luke", "লূক", "Gospel of Luke", "luke luk gospel injil mary mercy parable", false, "সুসমাচার (ইঞ্জিল)", 24, "হযরত মারইয়াম ও ঈসা (আ.)-এর জন্ম, করুণা, ভালো সামারীয়ান ও অনুতপ্তের দৃষ্টান্ত।"),
    BibleBookSpec("bible_john", "John", "যোহন", "Gospel of John", "john johon gospel injil 17 3 paraclete truth", false, "সুসমাচার (ইঞ্জিল)", 21, "একমাত্র সত্য ঈশ্বরের ঘোষণা (১৭:৩), সত্যের অনুসন্ধান ও প্যারাক্লিট (১৪–১৬) প্রসঙ্গ।"),
    BibleBookSpec("bible_acts", "Acts", "প্রেরিতদের কার্যবিবরণী", "Acts of the Apostles", "acts prerit early church peter paul", false, "ইতিহাস (নতুন নিয়ম)", 28, "হযরত ঈসা (আ.)-এর পর শিষ্যদের দাওয়াহ, বিনয় ও প্রাথমিক খ্রিস্টীয় সমাজের বিবরণ।"),
    BibleBookSpec("bible_romans", "Romans", "রোমীয়", "Epistle to the Romans", "romans romiyo law conscience peace", false, "পত্রাবলি", 16, "বিবেক, নৈতিক দায়িত্ব, ধৈর্য ও পরস্পর শান্তিতে বসবাসের উপদেশ।"),
    BibleBookSpec("bible_1corinthians", "1 Corinthians", "১ করিন্থীয়", "1 Corinthians", "1 corinthians korinthiyo love charity 13", false, "পত্রাবলি", 16, "ভালোবাসার আদর্শ (অধ্যায় ১৩), একতা, শালীনতা ও নৈতিক পবিত্রতা।"),
    BibleBookSpec("bible_2corinthians", "2 Corinthians", "২ করিন্থীয়", "2 Corinthians", "2 corinthians korinthiyo comfort generosity", false, "পত্রাবলি", 13, "বিপদে সান্ত্বনা, উদার দানশীলতা (৯:৭) ও সরল আন্তরিকতা।"),
    BibleBookSpec("bible_galatians", "Galatians", "গালাতীয়", "Galatians", "galatians galatiyo fruit spirit kindness", false, "পত্রাবলি", 6, "প্রেম, আনন্দ, শান্তি, ধৈর্য, দয়া, মঙ্গলভাব, বিশ্বস্ততা, মৃদুতা ও আত্মসংযমের শিক্ষা।"),
    BibleBookSpec("bible_ephesians", "Ephesians", "ইফিষীয়", "Ephesians", "ephesians ifishiyo humility parents peace", false, "পত্রাবলি", 6, "বিনয়, ক্রোধ নিয়ন্ত্রণ, পিতা-মাতার প্রতি সম্মান ও সত্যের বর্ম।"),
    BibleBookSpec("bible_philippians", "Philippians", "ফিলিপীয়", "Philippians", "philippians filipiyo joy humility mind", false, "পত্রাবলি", 4, "কৃতজ্ঞতা, নম্রতা, প্রশান্তি এবং যা সত্য-মহৎ-পবিত্র তা চিন্তা করার উপদেশ (৪:৮)।"),
    BibleBookSpec("bible_colossians", "Colossians", "কলসীয়", "Colossians", "colossians kolosiyo compassion forgiveness", false, "পত্রাবলি", 4, "দয়া, নম্রতা, সহিষ্ণুতা, ক্ষমা ও কল্যাণময় কথাবার্তার শিক্ষা।"),
    BibleBookSpec("bible_1thessalonians", "1 Thessalonians", "১ থিষলনীকীয়", "1 Thessalonians", "1 thessalonians thisholonikiyo prayer thanks", false, "পত্রাবলি", 5, "নিরন্তর প্রার্থনা, সর্বক্ষেত্রে কৃতজ্ঞতা ও পবিত্র জীবনযাপন।"),
    BibleBookSpec("bible_2thessalonians", "2 Thessalonians", "২ থিষলনীকীয়", "2 Thessalonians", "2 thessalonians thisholonikiyo patience work", false, "পত্রাবলি", 3, "ধৈর্য, পরিশ্রম ও সৎকর্মে ক্লান্ত না হওয়ার উপদেশ।"),
    BibleBookSpec("bible_1timothy", "1 Timothy", "১ তীমথিয়", "1 Timothy", "1 timothy timothiyo 2 5 one god mediator", false, "পালকীয় পত্র", 6, "একমাত্র ঈশ্বর (২:৫), নম্রতা, অর্থলোভ থেকে সতর্কতা ও সৎকর্মের ধন।"),
    BibleBookSpec("bible_2timothy", "2 Timothy", "২ তীমথিয়", "2 Timothy", "2 timothy timothiyo endurance scripture", false, "পালকীয় পত্র", 4, "সত্যে অবিচল থাকা, অহেতুক তর্ক এড়িয়ে চলা ও মৃদুভাষী হওয়া।"),
    BibleBookSpec("bible_titus", "Titus", "তীত", "Titus", "titus tito integrity good works", false, "পালকীয় পত্র", 3, "সংযম, সততা, আতিথেয়তা ও সর্বদা ভালো কাজে দৃষ্টান্ত স্থাপন।"),
    BibleBookSpec("bible_philemon", "Philemon", "ফিলীমন", "Philemon", "philemon filimon brotherhood forgiveness", false, "পত্রাবলি", 1, "মানবিক মর্যাদা, ক্ষমা ও ভ্রাতৃত্ববোধের এক অধ্যায়ের পত্র।"),
    BibleBookSpec("bible_hebrews", "Hebrews", "ইব্রীয়", "Hebrews", "hebrews ibriyo faith hospitality perseverance", false, "সাধারণ পত্রাবলি", 13, "বিশ্বাস, ধৈর্য, শান্তির অন্বেষণ, অতিথিপরায়ণতা ও নৈতিক দৃঢ়তা।"),
    BibleBookSpec("bible_james", "James", "যাকোব", "James", "james jakob faith works tongue patience", false, "সাধারণ পত্রাবলি", 5, "কর্মহীন বিশ্বাস নিষ্প্রাণ (২:১৭), জিহ্বা সংযম, দরিদ্রের প্রতি ন্যায় ও ধৈর্য।"),
    BibleBookSpec("bible_1peter", "1 Peter", "১ পিতর", "1 Peter", "1 peter pitor humility peace gentleness", false, "সাধারণ পত্রাবলি", 5, "মন্দের প্রতিদান মন্দে নয় আশীর্বাদে, নম্রতা ও সচ্চরিত্র।"),
    BibleBookSpec("bible_2peter", "2 Peter", "২ পিতর", "2 Peter", "2 peter pitor knowledge self control", false, "সাধারণ পত্রাবলি", 3, "জ্ঞান, সংযম, ধৈর্য, ভক্তি ও সত্যের পথে অটল থাকা।"),
    BibleBookSpec("bible_1john", "1 John", "১ যোহন", "1 John", "1 john johon love truth mercy", false, "সাধারণ পত্রাবলি", 5, "সত্যবাদিতা, অন্যায়ের বর্জন ও কথা নয় বরং কর্মে দয়া ও ভালোবাসা।"),
    BibleBookSpec("bible_2john", "2 John", "২ যোহন", "2 John", "2 john johon truth walk", false, "সাধারণ পত্রাবলি", 1, "সত্য ও নৈতিকতার পথে অবিচল থাকার এক অধ্যায়ের উপদেশ।"),
    BibleBookSpec("bible_3john", "3 John", "৩ যোহন", "3 John", "3 john johon hospitality truth", false, "সাধারণ পত্রাবলি", 1, "সত্যের সাহায্যকারীদের প্রতি আতিথেয়তা ও কল্যাণ অনুসরণের আহ্বান।"),
    BibleBookSpec("bible_jude", "Jude", "যিহূদা", "Jude", "jude jihuda mercy faith", false, "সাধারণ পত্রাবলি", 1, "দয়া, শান্তি ও বিশ্বাসে স্থির থাকার সংক্ষিপ্ত উপদেশ।"),
    BibleBookSpec("bible_revelation", "Revelation", "প্রকাশিত বাক্য", "Revelation • Apocalypse", "revelation prokashito bakyo omega kingdom", false, "ভবিষ্যদ্বাণীমূলক", 22, "বাইবেলের ৬৬তম ও শেষ পুস্তক; স্রষ্টার চূড়ান্ত সার্বভৌমত্ব ও সত্য-মিথ্যার চূড়ান্ত পরিণতি।")
)

object BibleBooksCatalog {
    private val apiNameByBookId: Map<String, String> = BIBLE_SPECS.associate { it.id to it.apiName }

    val books: List<WorldScriptureBook> = BIBLE_SPECS.map { spec ->
        val testamentBn = if (spec.isOldTestament) "পুরাতন নিয়ম" else "নতুন নিয়ম"
        val chapters = (1..spec.chapterCount).map { chNo ->
            ScriptureChapter(
                id = "${spec.id}_c$chNo",
                number = chNo,
                titleBn = "${spec.nameBn} — অধ্যায় $chNo",
                refRangeNote = "${spec.nameBn} $chNo:১–শেষ (সম্পূর্ণ শ্লোক)"
            )
        }
        WorldScriptureBook(
            id = spec.id,
            religion = WorldReligion.CHRISTIANITY,
            nameBn = spec.nameBn,
            originalName = spec.originalName,
            searchKeywords = "${spec.searchKeywords} bible christian old new testament",
            languageBn = if (spec.isOldTestament) "হিব্রু / বাংলা" else "গ্রিক / বাংলা",
            categoryBn = "$testamentBn • ${spec.categoryBn}",
            totalStructureBn = "${spec.chapterCount}টি অধ্যায়",
            summaryBn = spec.summaryBn,
            chapters = chapters
        )
    }

    fun isBibleBook(bookId: String): Boolean = apiNameByBookId.containsKey(bookId)

    fun apiNameFor(bookId: String): String? = apiNameByBookId[bookId]
}
