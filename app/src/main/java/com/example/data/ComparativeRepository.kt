package com.example.data

object ComparativeRepository {
    val topics: List<ComparativeTopic> = listOf(
        ComparativeTopic(
            id = "tawheed_oneness",
            titleBn = "এক ও অদ্বিতীয় স্রষ্টা (তাওহীদ)",
            titleEn = "Absolute Oneness of God",
            category = FaithCategory.TAWHEED,
            summaryBn = "ইসলাম, খ্রিস্টধর্ম, হিন্দুধর্ম ও বৌদ্ধ ধর্মগ্রন্থের মূল দার্শনিক উৎসে এক, অদ্বিতীয় ও অবিভাজ্য পরম সত্যের ধারণা।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আল-ইখলাস ১১২:১-৪",
                    originalText = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
                    bengaliTranslation = "বলুন, তিনি আল্লাহ, এক ও অদ্বিতীয়। আল্লাহ অমুখাপেক্ষী। তিনি কাউকে জন্ম দেননি এবং তাঁকেও জন্ম দেওয়া হয়নি। এবং তাঁর সমতুল্য কেউ নেই।",
                    note = "এটি কুরআনে তাওহীদের সর্বোচ্চ ও সুস্পষ্ট মানদণ্ড (Litmus Test) হিসেবে পরিচিত।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "মার্ক ১২:২৯ ও দ্বিতীয় বিবরণ ৬:৪",
                    bengaliTranslation = "হে ইস্রায়েল, শোন! আমাদের ঈশ্বর সদাপ্রভুই একমাত্র সদাপ্রভু। (Hear, O Israel: The Lord our God, the Lord is one.)",
                    note = "যীশু (ঈসা আ.) নিজেই এই বাণীটিকে সর্বপ্রধান ও সর্বশ্রেষ্ঠ আজ্ঞা হিসেবে উল্লেখ করেছেন।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "ছান্দোগ্য উপনিষদ ৬.২.১ ও ঋগ্বেদ ১.১৬৪.৪৬",
                    originalText = "एकम् एव अद्वितीयम्",
                    bengaliTranslation = "একমেবাদ্বিতীয়ম্ — তিনি এক, দ্বিতীয় কেউ নেই। সত্য এক, জ্ঞানীরা তাঁকে নানা নামে ডাকেন।",
                    note = "বেদের মূল দর্শনে স্রষ্টার একত্ব ও অদ্বিতীয়তা অত্যন্ত স্পষ্টভাবে ঘোষিত হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "উদান ৮.৩ (তিপিটক)",
                    bengaliTranslation = "হে ভিক্ষুগণ, এমন এক অজাত, অভূত, অকৃত ও অসংস্কৃত পরম সত্তা রয়েছেন; তা না থাকলে জাত ও সংস্কৃত জগৎ থেকে মুক্তির পথ থাকত না।",
                    note = "আদি বৌদ্ধ গ্রন্থে এই অসৃষ্ট ও শাশ্বত পরম সত্তার ইঙ্গিত তাওহীদী দার্শনিক ধারণার সাথে সংগতিপূর্ণ।"
                )
            ),
            synthesisBn = "চারটি প্রধান ঐতিহ্যের প্রাচীনতম মূল গ্রন্থ অধ্যয়ন করলে দেখা যায় যে চূড়ান্ত সত্তা বা স্রষ্টার ধারণা কোনো সীমিত রূপে আবদ্ধ নয়; বরং তিনি এক, অজাত, অমুখাপেক্ষী ও তুলনাহীন।"
        ),
        ComparativeTopic(
            id = "no_idolatry",
            titleBn = "স্রষ্টার কোনো প্রতিমা বা সদৃশ নেই",
            titleEn = "Transcendence & Rejection of Idols",
            category = FaithCategory.TAWHEED,
            summaryBn = "অদৃশ্য ও অসীম স্রষ্টার কোনো মূর্তি, ছবি বা পার্থিব সদৃশ তৈরি করা যায় না—বিভিন্ন ধর্মগ্রন্থের অভিন্ন বক্তব্য।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আশ-শূরা ৪২:১১",
                    originalText = "لَيْسَ كَمِثْلِهِ شَيْءٌ ۖ وَهُوَ السَّمِيعُ الْبَصِيرُ",
                    bengaliTranslation = "তাঁর সদৃশ কিছুই নেই; আর তিনি সর্বশ্রোতা, সর্বদ্রষ্টা।",
                    note = "কোনো মানুষের কল্পনা বা শিল্পকর্ম অসীম স্রষ্টাকে ধারণ করতে পারে না।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "যাত্রাপুস্তক ২০:৩-৫",
                    bengaliTranslation = "আমার সামনে তোমার অন্য কোনো দেবতা থাকবে না। তুমি নিজের জন্য কোনো খোদিত মূর্তি বা কোনো আকৃতি নির্মাণ করবে না... সেগুলোর সামনে প্রণত হবে না বা উপাসনা করবে না।",
                    note = "দশ আজ্ঞার (Ten Commandments) প্রথম দুটি আজ্ঞাই মূর্তিপূজার বিরুদ্ধে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "যজুর্বেদ ৩২:৩ ও শ্বেতাশ্বতর উপনিষদ ৪:১৯",
                    originalText = "न तस्य प्रतिमा अस्ति",
                    bengaliTranslation = "ন তস্য প্রতিমা অস্তি — তাঁর কোনো প্রতিমা বা প্রতিকৃতি নেই; তাঁর নাম মহিমাময়।",
                    note = "যজুর্বেদের এই বিখ্যাত শ্লোকটি নিরাকার উপাসনার স্পষ্ট প্রমাণ বহন করে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "ধম্মপদ ১০৬ ও ১৬০",
                    bengaliTranslation = "বাহ্যিক আচার বা রূপের পূজার চেয়ে আত্মশুদ্ধি, সত্যনিষ্ঠা ও সৎপথে চলাই প্রকৃত কল্যাণ বয়ে আনে।",
                    note = "গৌতম বুদ্ধ নিজেও জীবদ্দশায় কোনো মূর্তি নির্মাণের নির্দেশ দেননি।"
                )
            ),
            synthesisBn = "যখনই কোনো মানুষ স্রষ্টার সীমিত প্রতিরূপ তৈরি করে, তখন সে স্রষ্টার অসীমতাকে সংকুচিত করে। কুরআন, বাইবেল ও বেদ—সবগুলোই এই একই মৌলিক সত্য স্মরণ করিয়ে দেয়।"
        ),
        ComparativeTopic(
            id = "final_prophet",
            titleBn = "সর্বশেষ নবী (স.)-এর ভবিষ্যদ্বাণী",
            titleEn = "Prophecies of the Final Messenger",
            category = FaithCategory.PROPHECY,
            summaryBn = "পূর্ববর্তী ধর্মগ্রন্থগুলোতে একজন শেষ বিশ্বনবী ও পথপ্রদর্শকের আগমন সম্পর্কিত আলোচিত তুলনামূলক উদ্ধৃতিসমূহ।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আল-আরাফ ৭:১৫৭ ও সূরা আস-সাফ ৬১:৬",
                    originalText = "وَإِذْ قَالَ عِيسَى ابْنُ مَرْيَمَ يَا بَنِي إِسْرَائِيلَ إِنِّي رَسُولُ اللَّهِ إِلَيْكُم ... وَمُبَشِّرًا بِرَسُولٍ يَأْتِي مِن بَعْدِي اسْمُهُ أَحْمَدُ",
                    bengaliTranslation = "এবং যখন মারইয়াম-পুত্র ঈসা বললেন, হে বনী ইস্রায়েল! আমি তোমাদের প্রতি আল্লাহর রাসূল... এবং এমন এক রাসূলের সুসংবাদদাতা যিনি আমার পরে আসবেন, তাঁর নাম আহমাদ।",
                    note = "কুরআন পূর্ববর্তী কিতাবগুলোতে নবী (স.)-এর বর্ণনা থাকার কথা ঘোষণা করেছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "যোহন ১৬:১২-১৪ ও দ্বিতীয় বিবরণ ১৮:১৮",
                    bengaliTranslation = "আমি তোমাদের কাছে আরও অনেক কথা বলার রাখি, কিন্তু এখন তোমরা তা সহ্য করতে পারবে না। কিন্তু যখন সেই সত্যের আত্মা আসবেন, তখন তিনি তোমাদের সমস্ত সত্যের পথে চালিত করবেন।",
                    note = "ড. জাকির নায়েকসহ বহু গবেষক গ্রিক 'পারাক্লিটস' ও দ্বিতীয় বিবরণের 'তোমার ভ্রাতৃগণের মধ্য থেকে নবী' বাণীটি বিশ্লেষণ করেন।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "ভবিষ্য পুরাণ ৩.৩.৩.৫-৮ ও অথর্ববেদ ২০.১২৭.১",
                    bengaliTranslation = "ভবিষ্য পুরাণে মরুভূমির দেশ থেকে আগত 'মহামদ' নামক এক আচার্যের উল্লেখ এবং অথর্ববেদে 'নরাশংস' (প্রশংসিত — 'মুহাম্মাদ'-এর শাব্দিক অর্থ)-এর স্তুতি।",
                    note = "অনেক তুলনামূলক ধর্মতত্ত্ববিদ 'নরাশংস' শব্দের ব্যুৎপত্তিগত অর্থ ও 'মুহাম্মাদ' শব্দের অর্থের সাদৃশ্য তুলে ধরেন।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "দিঘা নিকায় ২৬ (চক্কবত্তি-সীহনাদ সুত্ত)",
                    bengaliTranslation = "ভবিষ্যতে 'মৈত্রেয়' (করুণাময়) নামে এক সম্যক-সম্বুদ্ধ আগমন করবেন, যাঁর বাণী বিশ্বজুড়ে মানবতার কল্যাণ ও শান্তি প্রতিষ্ঠা করবে।",
                    note = "কুরআনে নবী মুহাম্মাদ (স.)-কে 'রাহমাতুল্লিল আলামীন' (বিশ্বজগতের জন্য করুণা) বলা হয়েছে।"
                )
            ),
            synthesisBn = "এই উদ্ধৃতিগুলো ঐতিহাসিক ও ভাষাগত প্রেক্ষাপটসহ অধ্যয়ন করা জরুরি। বিভিন্ন জাতি ও যুগে মানবজাতিকে একজন চূড়ান্ত বিশ্বপথপ্রদর্শকের অপেক্ষার বার্তা দেওয়া হয়েছে।"
        ),
        ComparativeTopic(
            id = "cosmology_creation",
            titleBn = "সৃষ্টিতত্ত্ব ও মহাবিশ্বের সূচনা",
            titleEn = "Origin of the Universe",
            category = FaithCategory.SCIENCE,
            summaryBn = "মহাবিশ্বের শূন্য থেকে সৃষ্টি ও সম্প্রসারণের আধুনিক বৈজ্ঞানিক ধারণার সাথে প্রাচীন ধর্মগ্রন্থের তুলনা।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আল-আম্বিয়া ২১:৩০ ও সূরা আয-যারিয়াত ৫১:৪৭",
                    originalText = "أَوَلَمْ يَرَ الَّذِينَ كَفَرُوا أَنَّ السَّمَاوَاتِ وَالْأَرْضَ كَانَتَا رَتْقًا فَفَتَقْنَاهُمَا",
                    bengaliTranslation = "কাফেররা কি দেখে না যে, আকাশমণ্ডলী ও পৃথিবী ওতপ্রোতভাবে মিশে ছিল, অতঃপর আমি উভয়কে পৃথক করে দিলাম এবং প্রাণবন্ত সবকিছু পানি থেকে সৃষ্টি করলাম?",
                    note = "আধুনিক বিগ ব্যাং (Big Bang) ও সম্প্রসারণশীল মহাবিশ্ব তত্ত্বের সাথে বিস্ময়করভাবে সামঞ্জস্যপূর্ণ।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "আদিপুস্তক ১:১-৩",
                    bengaliTranslation = "আদিতে ঈশ্বর আকাশমণ্ডল ও পৃথিবী সৃষ্টি করলেন। ... আর ঈশ্বর বললেন, আলো হোক; তাতে আলো হলো।",
                    note = "সৃষ্টির একটি স্পষ্ট সূচনা (Beginning) ও আলোর উৎপত্তির কথা বলা হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "ঋগ্বেদ ১০.১২৯ (নাসাদীয় সূক্ত)",
                    bengaliTranslation = "তখন অসৎও ছিল না, সৎও ছিল না; আকাশ বা তার ঊর্ধ্বেও কিছু ছিল না... কেবল সেই একমাত্ৰ সত্তা শ্বসনবিহীন অবস্থায় নিজ শক্তিতে অবস্থান করছিলেন।",
                    note = "প্রাচীন ভারতীয় দর্শনের অন্যতম গভীর সৃষ্টিতাত্ত্বিক স্তোত্র।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "অজ্ঞাঞ্ঞ সুত্ত (দিঘা নিকায়)",
                    bengaliTranslation = "দীর্ঘ কাল পর এই মহাজগৎ সংকুচিত হয় এবং আবার পুনরায় প্রসারিত হয়ে নতুন রূপ ধারণ করে।",
                    note = "মহাবিশ্বের সংকোচন ও প্রসারণের চক্রাকার ধারণার সাথে তুলনীয়।"
                )
            ),
            synthesisBn = "কুরআন কোনো বিজ্ঞানের পাঠ্যবই নয়, বরং 'আয়াত' বা নিদর্শনের কিতাব—যা আধুনিক বৈজ্ঞানিক আবিষ্কারের সাথে সাংঘর্ষিক না হয়ে মানুষকে গভীর চিন্তার দিকে আহ্বান জানায়।"
        ),
        ComparativeTopic(
            id = "truth_justice",
            titleBn = "সত্যবাদিতা ও ন্যায়বিচারের প্রতিষ্ঠা",
            titleEn = "Truthfulness & Universal Justice",
            category = FaithCategory.ETHICS,
            summaryBn = "ব্যক্তিগত স্বার্থের ঊর্ধ্বে উঠে সত্য ও ন্যায়ের পক্ষে দাঁড়ানো সব প্রধান ধর্মের কেন্দ্রীয় নৈতিক শিক্ষা।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আন-নিসা ৪:১৩৫",
                    originalText = "يَا أَيُّهَا الَّذِينَ آمَنُوا كُونُوا قَوَّامِينَ بِالْقِسْطِ شُهَدَاءَ لِلَّهِ وَلَوْ عَلَىٰ أَنفُسِكُمْ",
                    bengaliTranslation = "হে ঈমানদারগণ! তোমরা ন্যায়বিচারে দৃঢ়ভাবে প্রতিষ্ঠিত থাকো, আল্লাহর জন্য সাক্ষ্যদাতা হও, যদিও তা তোমাদের নিজেদের কিংবা পিতা-মাতা ও আত্মীয়-স্বজনের বিরুদ্ধে যায়।",
                    note = "ন্যায়বিচারের এই নিরপেক্ষ মানদণ্ড আইনের শাসনের সর্বোচ্চ ভিত্তি।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "হিতোপদেশ ১২:২২ ও মথি ৫:৬",
                    bengaliTranslation = "মিথ্যাবাদী ওষ্ঠ সদাপ্রভুর ঘৃণ্য, কিন্তু যারা সত্য পালন করে, তারা তাঁর সন্তোষভাজন। ধন্য তারা, যারা ধার্মিকতার জন্য ক্ষুধার্ত ও তৃষ্ণার্ত।",
                    note = "সত্য ও নৈতিক ধার্মিকতাকে স্রষ্টার সন্তুষ্টির মাধ্যম বলা হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "মুণ্ডক উপনিষদ ৩.১.৬",
                    originalText = "सत्यमेव जयते नानृतम्",
                    bengaliTranslation = "সত্যমেব জয়তে নানৃতম্ — সত্যেরই জয় হয়, মিথ্যার নয়। সত্যের মাধ্যমেই কল্যাণের পথ প্রশস্ত হয়।",
                    note = "সত্যকে সর্বোচ্চ ধর্ম ও জীবনাদর্শ হিসেবে স্বীকৃতি দেওয়া হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "ধম্মপদ ১৭৬ ও ২২৩",
                    bengaliTranslation = "যে ব্যক্তি সত্য ধর্ম লঙ্ঘন করে এবং মিথ্যা বলে, তার দ্বারা কোনো অসৎ কাজই অসম্ভব নয়। সত্য দ্বারা মিথ্যাকে জয় করো।",
                    note = "আর্য অষ্টাঙ্গিক মার্গের অন্যতম অঙ্গ হলো 'সম্যক বাক্য' বা সত্যবাদিতা।"
                )
            ),
            synthesisBn = "মানবসমাজে শান্তি ও আস্থা রক্ষার মূল ভিত্তি হলো নিরপেক্ষ ন্যায়বিচার ও সত্যবাদিতা, যেখানে প্রতিটি ধর্মগ্রন্থ একই সুরে কথা বলে।"
        ),
        ComparativeTopic(
            id = "sanctity_of_life",
            titleBn = "মানবজীবনের মর্যাদা ও অহিংসা",
            titleEn = "Sanctity of Human Life",
            category = FaithCategory.ETHICS,
            summaryBn = "একজন নিরপরাধ মানুষের জীবন রক্ষা মানে সমগ্র মানবজাতিকে রক্ষা করা—শান্তি ও মানবতার চিরন্তন বাণী।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আল-মায়িদা ৫:৩২",
                    originalText = "مَن قَتَلَ نَفْسًا بِغَيْرِ نَفْسٍ ... فَكَأَنَّمَا قَتَلَ النَّاسَ جَمِيعًا وَمَنْ أَحْيَاهَا فَكَأَنَّمَا أَحْيَا النَّاسَ جَمِيعًا",
                    bengaliTranslation = "যে কেউ অন্য কোনো প্রাণীর বিনিময় বা পৃথিবীতে অশান্তি সৃষ্টি ব্যতীত কাউকে হত্যা করল, সে যেন সমগ্র মানবজাতিকে হত্যা করল। আর যে কারও জীবন রক্ষা করল, সে যেন সমগ্র মানবজাতির জীবন রক্ষা করল।",
                    note = "ইসলামে সন্ত্রাসবাদ ও নিরপরাধ হত্যার বিরুদ্ধে এটি অন্যতম শক্তিশালী বিধান।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "যাত্রাপুস্তক ২০:১৩ ও মথি ৫:৯",
                    bengaliTranslation = "তুমি নরহত্যা করো না। ধন্য তারা, যারা শান্তি স্থাপন করে, কারণ তারা ঈশ্বরের সন্তান বলে গণ্য হবে।",
                    note = "শান্তি প্রতিষ্ঠাকারীদের সর্বোচ্চ মর্যাদা দেওয়া হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "মহাভারত (অনুশাসন পর্ব ১১৬.৩৭)",
                    originalText = "अहिंसा परमो धर्मः",
                    bengaliTranslation = "অহিংসা পরমো ধর্মঃ — অহিংসা হলো পরম ধর্ম; সত্যনিষ্ঠ ও নিরপরাধ প্রাণীর প্রতি দয়া প্রদর্শন করো।",
                    note = "যজুর্বেদেও সকল প্রাণীকে মিত্রের দৃষ্টিতে দেখার আহ্বান জানানো হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "ধম্মপদ ১২৯-১৩০",
                    bengaliTranslation = "সকলেই দণ্ড ও মৃত্যুকে ভয় পায়; সকলের কাছেই জীবন প্রিয়। নিজেকে অন্যের স্থানে রেখে বিচার করো—কাউকে আঘাত বা হত্যা করো না।",
                    note = "পঞ্চশীলের প্রথম শীলই হলো প্রাণীহত্যা থেকে বিরত থাকা।"
                )
            ),
            synthesisBn = "ধর্মীয় চরমপন্থা বা সহিংসতা কখনোই মূল ধর্মগ্রন্থের শিক্ষা নয়। প্রতিটি মহান ধর্মই নিরপরাধ মানুষের জীবনকে পবিত্র ও অমূল্য ঘোষণা করেছে।"
        ),
        ComparativeTopic(
            id = "honoring_parents",
            titleBn = "পিতা-মাতার প্রতি শ্রদ্ধা ও সদাচরণ",
            titleEn = "Honoring Parents",
            category = FaithCategory.ETHICS,
            summaryBn = "স্রষ্টার উপাসনার পরই পিতা-মাতার সেবা ও সম্মানকে সর্বোচ্চ পারিবারিক দায়িত্ব হিসেবে স্থান দেওয়া হয়েছে।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা বনী ইসরাঈল ১৭:২৩-২৪",
                    originalText = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا",
                    bengaliTranslation = "তোমার প্রতিপালক আদেশ দিয়েছেন যে, তোমরা তাঁকে ছাড়া অন্য কারও ইবাদত করো না এবং পিতা-মাতার সাথে সদ্ব্যবহার করো। তাঁদের সামনে 'উফ' শব্দটিও বলো না।",
                    note = "তাওহীদের ঠিক পরপরই পিতা-মাতার প্রতি সদাচরণের নির্দেশ এসেছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "যাত্রাপুস্তক ২০:১২ ও ইফিষীয় ৬:২",
                    bengaliTranslation = "তুমি তোমার পিতা ও মাতাকে সম্মান করো, যাতে তোমার ঈশ্বর সদাপ্রভু তোমাকে যে দেশ দিয়েছেন, তাতে তোমার দীর্ঘায়ু হয়।",
                    note = "পিতা-মাতার সম্মানকে প্রতিশ্রুতিসহ প্রথম আজ্ঞা বলা হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "তৈত্তিরীয় উপনিষদ ১.১১.২",
                    originalText = "मातृदेवो भव । पितृदेवो भव ।",
                    bengaliTranslation = "মাতৃদেবো ভব, পিতৃদেবো ভব — মাতা ও পিতাকে পরম শ্রদ্ধেয় জ্ঞান করো এবং তাঁদের সেবা করো।",
                    note = "গুরুর বিদায়কালীন উপদেশে মাতার স্থান সবার প্রথমে দেওয়া হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "মঙ্গল সুত্ত ও সিগালোভাদ সুত্ত",
                    bengaliTranslation = "মাতা ও পিতার ভরণপোষণ ও সেবা করা হলো সর্বোত্তম মঙ্গল। সন্তানের উচিত বৃদ্ধ বয়সে পিতা-মাতার দায়িত্ব পালন করা।",
                    note = "বৌদ্ধ পারিবারিক নীতিমালায় পিতা-মাতাকে 'পূর্বদিশা' বলে সম্মানিত করা হয়েছে।"
                )
            ),
            synthesisBn = "পিতা-মাতার প্রতি কৃতজ্ঞতা ও বার্ধক্যে তাঁদের সেবা করা সকল সভ্যতা ও ধর্মের অবিচ্ছেদ্য নৈতিক বন্ধন।"
        ),
        ComparativeTopic(
            id = "forgiveness_mercy",
            titleBn = "ক্ষমা, দয়া ও মন্দকে ভালো দিয়ে জয়",
            titleEn = "Forgiveness & Overcoming Evil with Good",
            category = FaithCategory.ETHICS,
            summaryBn = "প্রতিশোধের পরিবর্তে ক্ষমা ও সদাচরণের মাধ্যমে শত্রুকেও বন্ধুতে পরিণত করার আধ্যাত্মিক শিক্ষা।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা হামীম আস-সাজদাহ ৪১:৩৪",
                    originalText = "وَلَا تَسْتَوِي الْحَسَنَةُ وَلَا السَّيِّئَةُ ۚ ادْفَعْ بِالَّتِي هِيَ أَحْسَنُ",
                    bengaliTranslation = "ভালো ও মন্দ সমান হতে পারে না। মন্দকে প্রতিহত করো তা দিয়ে যা উৎকৃষ্টতম; তখন দেখবে তোমার ও যার মধ্যে শত্রুতা ছিল, সে যেন অন্তরঙ্গ বন্ধু হয়ে গেছে।",
                    note = "কুরআন ঘৃণার জবাবে ঘৃণা নয়, বরং উৎকৃষ্টতম আচরণ শেখায়।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "মথি ৬:১৪ ও রোমীয় ১২:২১",
                    bengaliTranslation = "তোমরা যদি মানুষের অপরাধ ক্ষমা করো, তবে তোমাদের স্বর্গীয় পিতাও তোমাদের ক্ষমা করবেন। মন্দের কাছে পরাজিত হয়ো না, বরং ভালো দিয়ে মন্দকে জয় করো।",
                    note = "কুরআন ৪১:৩৪ ও রোমীয় ১২:২১-এর মূল ভাব অসাধারণভাবে এক।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "মহাভারত (বনপর্ব) ও ভগবদ্গীতা ১৬:৩",
                    bengaliTranslation = "ক্ষমা হলো বলবানদের অলংকার; ক্ষমা, ধৈর্য, দয়া ও ক্রোধহীনতা হলো দৈব গুণাবলির অন্যতম।",
                    note = "অভ্যন্তরীণ প্রশান্তি অর্জনের জন্য ক্ষমাকে অপরিহার্য বলা হয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "ধম্মপদ ৫ ও ২২৩",
                    bengaliTranslation = "বৈরিতা দ্বারা কখনোই বৈরিতার অবসান হয় না; অবৈরিতা (ভালোবাসা ও ক্ষমা) দ্বারাই বৈরিতার অবসান ঘটে। এটি চিরন্তন ধর্ম।",
                    note = "ক্রোধকে অক্রোধ এবং অসাধুকে সাধুতা দ্বারা জয় করার শিক্ষা।"
                )
            ),
            synthesisBn = "মানবমনের সবচেয়ে কঠিন অথচ সবচেয়ে মহৎ গুণ হলো ক্ষমা—যা সকল ধর্মের অনুসারীদের জন্য একটি শক্তিশালী মিলনবিন্দু তৈরি করে।"
        ),
        ComparativeTopic(
            id = "hereafter_accountability",
            titleBn = "পরকাল, কর্মফল ও জবাবদিহিতা",
            titleEn = "Accountability & Life After Death",
            category = FaithCategory.HEREAFTER,
            summaryBn = "মানুষের প্রতিটি ভালো ও মন্দ কাজের চূড়ান্ত হিসাব এবং ন্যায়ভিত্তিক প্রতিদানের বিশ্বাস।",
            verses = listOf(
                ScriptureVerse(
                    tradition = ScriptureTradition.QURAN,
                    reference = "সূরা আয-যিলযাল ৯৯:৭-৮",
                    originalText = "فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ ۝ وَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ شَرًّا يَرَهُ",
                    bengaliTranslation = "সুতরাং কেউ অণু পরিমাণ সৎকাজ করলে তা সে দেখতে পাবে, এবং কেউ অণু পরিমাণ অসৎকাজ করলে তাও সে দেখতে পাবে।",
                    note = "এই জবাবদিহিতার চেতনা মানুষকে গোপনেও সৎ থাকার অনুপ্রেরণা দেয়।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BIBLE,
                    reference = "গালাতীয় ৬:৭ ও মথি ১৬:২৭",
                    bengaliTranslation = "মানুষ যা বপন করবে, তাই কাটবে। ঈশ্বরের পুত্র প্রতিটি মানুষকে তার কর্ম অনুসারে প্রতিফল দেবেন।",
                    note = "ন্যায্য প্রতিদান ও পরকালীন হিসাব খ্রিস্টধর্মের অন্যতম মূল স্তম্ভ।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.VEDAS,
                    reference = "ভগবদ্গীতা ২:২২ ও কঠ উপনিষদ",
                    bengaliTranslation = "মানুষ যেমন জীর্ণ বস্ত্র ত্যাগ করে নতুন বস্ত্র পরিধান করে, তেমনি আত্মাও দেহ ত্যাগ করে কর্মানুসারে পরবর্তী গন্তব্য লাভ করে।",
                    note = "মৃত্যু শেষ নয় বরং কর্মের ফলাফল ভোগের ধারাবাহিকতা—যদিও পুনর্জন্ম ও পুনরুত্থানের দার্শনিক পার্থক্য রয়েছে।"
                ),
                ScriptureVerse(
                    tradition = ScriptureTradition.BUDDHISM,
                    reference = "ধম্মপদ ১১৯-১২০",
                    bengaliTranslation = "পাপী ব্যক্তি পাপ যতক্ষণ না ফলে ততক্ষণ তা মধুর মনে করে; কিন্তু পাপ পক্ব হলে সে দুঃখ ভোগ করে। সৎকর্মের ফলও নিশ্চিতভাবে কল্যাণ বয়ে আনে।",
                    note = "কর্মের অনিবার্য ফলাফল ও নৈতিক দায়িত্ববোধকে গভীরভাবে গুরুত্ব দেওয়া হয়েছে।"
                )
            ),
            synthesisBn = "আখিরাতের পুনরুত্থান (ইসলাম ও খ্রিস্টধর্ম) ও কর্মবাদের (হিন্দু ও বৌদ্ধ) মধ্যে দার্শনিক পার্থক্য থাকলেও, প্রত্যেকেই শেখায় যে কোনো কর্মই বৃথা যায় না—প্রত্যেককে তার কাজের ফল পেতে হবে।"
        )
    )

    fun filterTopics(category: FaithCategory, query: String): List<ComparativeTopic> {
        val trimmed = query.trim().lowercase()
        return topics.filter { topic ->
            val matchesCategory = category == FaithCategory.ALL || topic.category == category
            val matchesQuery = trimmed.isEmpty() ||
                topic.titleBn.lowercase().contains(trimmed) ||
                topic.titleEn.lowercase().contains(trimmed) ||
                topic.summaryBn.lowercase().contains(trimmed) ||
                topic.verses.any {
                    it.bengaliTranslation.lowercase().contains(trimmed) ||
                        it.reference.lowercase().contains(trimmed) ||
                        it.tradition.labelBn.lowercase().contains(trimmed)
                }
            matchesCategory && matchesQuery
        }
    }
}
