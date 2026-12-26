package com.example.data.islamic

import com.example.data.ComparativeRepository
import com.example.data.CachedResearchEntity
import com.example.data.daily.DailyWisdomRepository
import com.example.data.firebase.ResearchCacheDoc
import com.example.data.hadith.HadithBook
import com.example.data.hadith.HadithBooksCatalog
import com.example.data.hadith.HadithChapter
import com.example.data.hadith.HadithChapterBatchResult
import com.example.data.hadith.LibraryHadithItem
import com.example.data.scriptures.CrossRefHadithItem
import com.example.data.scriptures.CrossRefQuranAyahItem
import com.example.data.scriptures.CrossRefQuranHadithResult
import com.example.data.scriptures.ScriptureChapter
import com.example.data.scriptures.ScriptureChapterBatchResult
import com.example.data.scriptures.ScriptureReferenceResolver
import com.example.data.scriptures.ScriptureVerseItem
import com.example.data.scriptures.WorldScriptureBook
import com.example.data.scriptures.WorldScripturesCatalog
import com.example.data.search.BanglishSearchHelper
import com.example.data.topics.AllReligionMentionCount
import com.example.data.topics.AllReligionReferenceItem
import com.example.data.topics.AllReligionSearchResult
import com.example.data.topics.GradedHadithItem
import com.example.data.topics.GradedHadithResult
import com.example.data.topics.HadithEntry
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.QuranTopicItem
import com.example.data.topics.QuranTopicsCatalog
import com.example.data.topics.ReligionDeepDiveResult
import com.example.data.topics.ReligionReferenceEntry
import com.example.data.topics.ReligionStatEntry
import com.example.data.topics.ScholarlySearchJsonCodec
import com.example.data.topics.TafsirScholar
import com.example.data.topics.TopicAyahListResult
import com.example.data.topics.TopicHadithListResult
import com.example.data.topics.TopicOtherReligionsResult
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import kotlinx.coroutines.TimeoutCancellationException

object LocalKnowledgeFallbackEngine {

    fun isQuotaOrNetworkFailure(e: Throwable): Boolean {
        if (e is QuotaExceededException || e is RequestTimeoutException || e is TimeoutCancellationException) {
            return true
        }
        val msg = generateSequence(e) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()
        return listOf(
            "quota", "rate limit", "rate-limit", "free_tier", "resource_exhausted",
            "resource exhausted", "too many requests", "429", "503", "504",
            "timed out", "timeout", "unavailable", "overloaded", "unable to resolve host",
            "network", "connect"
        ).any { it in msg }
    }

    fun friendlyAiErrorBn(e: Throwable, defaultBn: String): String {
        val msg = e.message.orEmpty().lowercase()
        return when {
            isQuotaOrNetworkFailure(e) ->
                "এআই সার্ভারের ফ্রি-টিয়ার দৈনিক লিমিট পূর্ণ বা সংযোগ ধীর; সংরক্ষিত ও অফলাইন ডেটাবেজ থেকে তথ্য দেখানো হচ্ছে।"
            "app check" in msg || "403" in msg ->
                "নিরাপত্তা যাচাই (App Check) সম্পন্ন হয়নি। কিছুক্ষণ পর আবার চেষ্টা করুন।"
            else -> defaultBn
        }
    }

    fun buildAllReligionsFallback(
        query: String,
        cachedRoomRows: List<CachedResearchEntity> = emptyList(),
        firestoreDocs: List<ResearchCacheDoc> = emptyList()
    ): AllReligionSearchResult? {
        // 1. Exact or alias match from prebuilt comparative knowledge catalog
        val prebuilt = PrebuiltAllReligionsCatalog.findPrebuiltByQuery(query)
        if (prebuilt != null) {
            val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(prebuilt.jsonPayload)
            if (parsed.references.isNotEmpty()) return parsed
        }

        // 2. Match against any cached AllReligions JSON already in Room or Firestore
        val expanded = BanglishSearchHelper.expandSearchTerms(query)
        val cachedPayloads = (firestoreDocs.map { it.cacheKey to it.payload } +
            cachedRoomRows.map { it.cacheKey to it.payload })
            .distinctBy { it.first }

        for ((key, payload) in cachedPayloads) {
            if (key.startsWith("ALLREL_SEARCH") && BanglishSearchHelper.matches("$key $payload", expanded)) {
                val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(payload)
                if (parsed.references.isNotEmpty()) return parsed
            }
        }

        // 3. Dynamically synthesize from ALL bundled local catalogs (500 Quran Topics + Comparative + Dawah + World Scriptures)
        val qTopics = QuranTopicsCatalog.allTopics.filter {
            BanglishSearchHelper.matches("${it.titleBn} ${it.titleEn} ${it.category.labelBn} ${it.keyRef}", expanded)
        }.take(6)

        val compTopics = ComparativeRepository.topics.filter { t ->
            BanglishSearchHelper.matches(
                "${t.titleBn} ${t.titleEn} ${t.summaryBn} ${t.verses.joinToString(" ") { it.bengaliTranslation }}",
                expanded
            )
        }

        val prophecies = DawahDatasets.prophecies.filter {
            BanglishSearchHelper.matches("${it.traditionBn} ${it.themeBn} ${it.passageSummaryBn} ${it.islamicPerspectiveBn}", expanded)
        }.take(3)

        val misconceptions = DawahDatasets.misconceptions.filter {
            BanglishSearchHelper.matches("${it.questionBn} ${it.summaryAnswerBn} ${it.categoryBn}", expanded)
        }.take(3)

        val scienceTopics = DawahDatasets.scienceTopics.filter {
            BanglishSearchHelper.matches("${it.titleBn} ${it.banglaMeaning} ${it.scientificExplanationBn}", expanded)
        }.take(2)

        val worldBooks = WorldScripturesCatalog.books.filter {
            BanglishSearchHelper.matches("${it.nameBn} ${it.originalName} ${it.searchKeywords} ${it.summaryBn}", expanded)
        }.take(4)

        val refs = mutableListOf<AllReligionReferenceItem>()

        // 2b. Exact reference match (e.g., "exodus 22:25", "যাত্রাপুস্তক ২২:২৫") or topic match from preloaded key verses
        val resolvedRef = ScriptureReferenceResolver.resolveFromQuery(query)
        val preloadedHits = if (resolvedRef != null) {
            resolvedRef.bookIds.flatMap { id ->
                ScriptureReferenceResolver.findPreloadedVerse(id, resolvedRef.chapter, resolvedRef.verse)
            }.distinctBy { it.verseRefBn }
        } else {
            ScriptureReferenceResolver.findPreloadedByTopic(query)
        }
        preloadedHits.forEach { pv ->
            refs.add(
                AllReligionReferenceItem(
                    religionBn = pv.religionBn,
                    scriptureNameBn = pv.scriptureNameBn,
                    chapterVerseShloka = pv.verseRefBn,
                    editionPageNote = "প্রামাণিক অফলাইন রেফারেন্স",
                    originalOrTranslit = pv.originalOrEnglish,
                    banglaMeaning = pv.banglaTranslation,
                    detailedExplanationBn = pv.explanationBn,
                    islamComparisonBn = pv.islamComparisonBn
                )
            )
        }

        compTopics.forEach { topic ->
            topic.verses.forEach { v ->
                val relBn = when (v.tradition.name) {
                    "QURAN" -> "ইসলাম"
                    "BIBLE" -> "খ্রিস্টধর্ম"
                    "VEDAS" -> "হিন্দুধর্ম"
                    "BUDDHISM" -> "বৌদ্ধধর্ম"
                    else -> v.tradition.labelBn
                }
                refs.add(
                    AllReligionReferenceItem(
                        religionBn = relBn,
                        scriptureNameBn = v.tradition.labelBn,
                        chapterVerseShloka = v.reference,
                        editionPageNote = "আল-হাক্ক অফলাইন তুলনামূলক ডেটাবেজ",
                        originalOrTranslit = v.originalText.orEmpty(),
                        banglaMeaning = v.bengaliTranslation,
                        detailedExplanationBn = v.note.ifBlank { topic.summaryBn },
                        islamComparisonBn = topic.synthesisBn
                    )
                )
            }
        }

        qTopics.forEach { qt ->
            refs.add(
                AllReligionReferenceItem(
                    religionBn = "ইসলাম",
                    scriptureNameBn = "পবিত্র কুরআন (বিষয় #${qt.number}: ${qt.titleBn})",
                    chapterVerseShloka = "সূরা ${qt.keyRef}",
                    editionPageNote = qt.category.labelBn,
                    originalOrTranslit = qt.titleEn,
                    banglaMeaning = "কুরআন মাজীদে '${qt.titleBn}' বিষয়ে প্রধান সূত্র সূরা ${qt.keyRef}-এ বর্ণিত হয়েছে।",
                    detailedExplanationBn = "আল-হাক্কের ৫০০ কুরআনিক বিষয়ের ডেটাবেজ থেকে সরাসরি সংগৃহীত প্রামাণিক বিষয়সূচি।",
                    islamComparisonBn = "পূর্ণাঙ্গ তাফসীর ও আয়াত দেখতে 'বিষয়সমূহ' ট্যাবে #${qt.number} খুলুন।"
                )
            )
        }

        scienceTopics.forEach { sc ->
            refs.add(
                AllReligionReferenceItem(
                    religionBn = "ইসলাম",
                    scriptureNameBn = "পবিত্র কুরআন (বিজ্ঞান ও নিদর্শন)",
                    chapterVerseShloka = sc.surahAyahRef,
                    editionPageNote = sc.categoryBn,
                    originalOrTranslit = sc.arabicText,
                    banglaMeaning = sc.banglaMeaning,
                    detailedExplanationBn = sc.scientificExplanationBn,
                    islamComparisonBn = "আধুনিক বিজ্ঞানের সাথে কুরআনের নিদর্শনের সামঞ্জস্যপূর্ণ বর্ণনা।"
                )
            )
        }

        misconceptions.forEach { m ->
            refs.add(
                AllReligionReferenceItem(
                    religionBn = "ইসলাম",
                    scriptureNameBn = "প্রশ্নোত্তর ও ভুল ধারণা নিরসন",
                    chapterVerseShloka = m.primaryReference,
                    editionPageNote = m.categoryBn,
                    originalOrTranslit = m.arabicQuote,
                    banglaMeaning = m.questionBn,
                    detailedExplanationBn = m.summaryAnswerBn,
                    islamComparisonBn = m.detailPointsBn.joinToString(" • ")
                )
            )
        }

        prophecies.forEach { p ->
            val mappedRel = when {
                "খ্রিস্ট" in p.traditionBn || "বাইবেল" in p.scriptureNameBn -> "খ্রিস্টধর্ম"
                "হিন্দু" in p.traditionBn || "বেদ" in p.scriptureNameBn || "পুরাণ" in p.scriptureNameBn -> "হিন্দুধর্ম"
                "বৌদ্ধ" in p.traditionBn -> "বৌদ্ধধর্ম"
                "ইহুদি" in p.traditionBn -> "ইহুদিধর্ম"
                else -> p.traditionBn
            }
            refs.add(
                AllReligionReferenceItem(
                    religionBn = mappedRel,
                    scriptureNameBn = p.scriptureNameBn,
                    chapterVerseShloka = p.reference,
                    editionPageNote = p.themeBn,
                    originalOrTranslit = "",
                    banglaMeaning = p.passageSummaryBn,
                    detailedExplanationBn = p.scholarlyNoteBn,
                    islamComparisonBn = p.islamicPerspectiveBn
                )
            )
        }

        worldBooks.forEach { wb ->
            val relBn = wb.religion.labelBn
            refs.add(
                AllReligionReferenceItem(
                    religionBn = relBn,
                    scriptureNameBn = wb.nameBn,
                    chapterVerseShloka = wb.chapters.firstOrNull()?.titleBn ?: wb.totalStructureBn,
                    editionPageNote = wb.languageBn,
                    originalOrTranslit = wb.originalName,
                    banglaMeaning = wb.summaryBn,
                    detailedExplanationBn = "বিশ্বধর্ম লাইব্রেরি থেকে সংগৃহীত প্রামাণিক গ্রন্থ-পরিচিতি।",
                    islamComparisonBn = "এই গ্রন্থের অধ্যায়ভিত্তিক বিস্তারিত পড়তে 'বিশ্বধর্ম' বিভাগ দেখুন।"
                )
            )
        }

        if (refs.isEmpty()) {
            // Even for an unfamiliar query, never fail blank — return foundational references + clear DB note
            ComparativeRepository.topics.take(2).forEach { topic ->
                topic.verses.forEach { v ->
                    val relBn = when (v.tradition.name) {
                        "QURAN" -> "ইসলাম"
                        "BIBLE" -> "খ্রিস্টধর্ম"
                        "VEDAS" -> "হিন্দুধর্ম"
                        "BUDDHISM" -> "বৌদ্ধধর্ম"
                        else -> v.tradition.labelBn
                    }
                    refs.add(
                        AllReligionReferenceItem(
                            religionBn = relBn,
                            scriptureNameBn = v.tradition.labelBn,
                            chapterVerseShloka = v.reference,
                            editionPageNote = "অফলাইন মৌলিক সংগ্রহ",
                            originalOrTranslit = v.originalText.orEmpty(),
                            banglaMeaning = v.bengaliTranslation,
                            detailedExplanationBn = v.note,
                            islamComparisonBn = topic.synthesisBn
                        )
                    )
                }
            }
        }

        val orderedReligions = listOf("ইসলাম", "খ্রিস্টধর্ম", "ইহুদিধর্ম", "হিন্দুধর্ম", "বৌদ্ধধর্ম", "শিখধর্ম")
        val counts = orderedReligions.map { rel ->
            val matchedCount = refs.count { it.religionBn == rel }
            val estNumeric = if (matchedCount > 0) matchedCount else 0
            AllReligionMentionCount(
                religionBn = rel,
                mentionCountBn = if (matchedCount > 0) "${matchedCount}+ উদ্ধৃতি (ডেটাবেজ)" else "ডেটাবেজে অনুসন্ধানযোগ্য",
                mentionCountNumeric = estNumeric,
                accuracyTypeBn = if (matchedCount > 0) "ধারণাগত উল্লেখ" else "সরাসরি উল্লেখ নেই",
                primaryScripturesBn = "$rel মূল ধর্মগ্রন্থ সংগ্রহ",
                locationsSummaryBn = refs.filter { it.religionBn == rel }
                    .joinToString(", ") { it.chapterVerseShloka }
                    .ifBlank { "সংরক্ষিত ও বিশ্বধর্ম লাইব্রেরিতে দেখুন" }
            )
        }

        return AllReligionSearchResult(
            topicTitleBn = BanglishSearchHelper.primaryDisplayTerm(query).ifBlank { query },
            overviewBn = "অফলাইন ও ফায়ারবেস ডেটাবেজ থেকে '${query.trim()}' বিষয়ের ওপর প্রাপ্ত প্রামাণিক তথ্য ও রেফারেন্স নিচে দেখানো হলো। এআই সার্ভারের ফ্রি-কোটা পুনরায় সক্রিয় হলে রিয়েল-টাইম গভীর গণনাও আপডেট হবে।",
            countNoteBn = "ডেটাবেজ মোড: এআই কোটা সীমিত বা সংযোগ অনুপস্থিত থাকায় সংরক্ষিত ও অফলাইন ডেটাবেজ থেকে প্রাপ্ত উদ্ধৃতিগুলো দেখানো হয়েছে।",
            pageNoteBn = "নোট: মুদ্রণ সংস্করণভেদে পৃষ্ঠা নম্বর ভিন্ন হতে পারে; অধ্যায় ও আয়াত/শ্লোক নম্বরই প্রামাণিক রেফারেন্স।",
            mentionCounts = counts,
            references = refs.distinctBy { "${it.religionBn}:${it.chapterVerseShloka}" }
        )
    }

    private val ayahStopWords = setOf(
        "এবং", "কিন্তু", "তবে", "যারা", "তারা", "তোমরা", "তোমাদের", "আমাদের", "আমার", "তার", "তাদের",
        "করে", "করা", "হয়", "হবে", "ছিল", "আছে", "নয়", "নেই", "যে", "সে", "এই", "ওই", "সেই", "তাকে",
        "তাঁর", "তাঁদের", "জন্য", "থেকে", "সাথে", "মধ্যে", "উপর", "নিচে", "কাছে", "একটি", "কোনো", "কিছু",
        "সবাই", "সব", "হয়ে", "হয়েছে", "দিয়ে", "নিয়ে", "বলে", "বলেন", "বলা", "করি", "করো", "করুন",
        "অথবা", "যদি", "যখন", "তখন", "যেন", "কেননা", "নিশ্চয়ই", "অবশ্যই", "অতএব", "তাই", "পর", "আগে",
        "পবিত্র", "কুরআন", "সূরা", "আয়াত", "পূর্ণ", "তাফসীর", "ইবনে", "কাসীর", "আল্লাহ", "রব", "হে"
    )

    fun extractAyahSearchKeywords(ayah: QuranAyahEntry, topicTitle: String = ""): List<String> {
        val themeMap = listOf(
            listOf("সুদ", "রিবা", "ঋণ", "ধার", "interest", "usury") to "সুদ",
            listOf("নামাজ", "নামায", "সালাত", "সিজদা", "prayer", "salat") to "নামায",
            listOf("যাকাত", "সদকা", "দান", "খরচ", "দরিদ্র", "অভাবী", "এতিম", "charity", "poor") to "দান",
            listOf("রোজা", "রোযা", "সিয়াম", "উপবাস", "fasting") to "রোযা",
            listOf("ক্ষমা", "দয়া", "করুণা", "রহম", "রহমান", "রহীম", "forgive", "mercy") to "ক্ষমা",
            listOf("তাওহীদ", "এক", "একমাত্র", "মাবুদ", "ইলাহ", "শির্ক", "শরীক", "উপাস্য", "one god") to "তাওহীদ",
            listOf("পিতা", "মাতা", "মা-বাবা", "বাবা-মা", "মা", "পিতামাতা", "parent") to "পিতা-মাতা",
            listOf("সবর", "ধৈর্য", "সহনশীল", "patience") to "ধৈর্য",
            listOf("সত্য", "ন্যায়", "ন্যায়", "ইনসাফ", "বিচার", "truth", "justice") to "সত্য ও ন্যায়",
            listOf("মিথ্যা", "ধোঁকা", "প্রতারণা", "গীবত", "অহংকার", "হিংসা") to "সততা ও চরিত্র",
            listOf("জান্নাত", "বেহেশত", "জাহান্নাম", "পরকাল", "কিয়ামত", "কিয়ামত", "আখিরাত", "মৃত্যু", "পুনরুত্থান") to "পরকাল",
            listOf("হত্যা", "নিরপরাধ", "রক্তপাত", "জীবন", "রক্ষা") to "জীবন রক্ষা",
            listOf("চুরি", "মদ", "জুয়া", "নেশা", "ব্যভিচার", "জিনা", "শালীন", "পর্দা", "লজ্জা") to "পর্দা ও শালীনতা",
            listOf("শান্তি", "সালাম", "ভালোবাসা", "ভাই", "ভ্রাতৃত্ব") to "শান্তি",
            listOf("জ্ঞান", "শিক্ষা", "চিন্তা", "গবেষণা", "সৃষ্টি", "আকাশ", "পৃথিবী", "সূর্য", "চাঁদ", "বৃষ্টি") to "জ্ঞান ও সৃষ্টি",
            listOf("মূসা", "মুসা", "ঈসা", "ইব্রাহীম", "ইবরাহীম", "নূহ", "দাউদ", "সুলাইমান", "ইউসুফ", "নবী", "রাসূল") to "নবী-রাসূল",
            listOf("তাওবা", "অনুতাপ", "ক্ষমা প্রার্থনা") to "তাওবা"
        )
        val combined = "${ayah.banglaTranslation} ${ayah.relevanceNote} $topicTitle".lowercase()
        val matchedThemes = themeMap.filter { (keys, _) -> keys.any { it in combined } }.map { it.second }
        if (matchedThemes.isNotEmpty()) return matchedThemes.distinct().take(4)

        return combined
            .replace(Regex("[।,;:!?\"'()\\[\\]{}—–\\-0-9০-৯]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length >= 4 && it !in ayahStopWords }
            .distinct()
            .take(4)
    }

    fun recomputeMentionCounts(
        existing: List<AllReligionMentionCount>,
        allRefs: List<AllReligionReferenceItem>
    ): List<AllReligionMentionCount> {
        val orderedReligions = listOf("ইসলাম", "খ্রিস্টধর্ম", "ইহুদিধর্ম", "হিন্দুধর্ম", "বৌদ্ধধর্ম", "শিখধর্ম")
        val existingByFamily = existing.associateBy { religionFamilyKey(it.religionBn) }
        val extraFamilies = allRefs.map { it.religionBn }.filter { rel ->
            orderedReligions.none { isSameReligionFamily(it, rel) }
        }.distinct()
        val targetList = orderedReligions + extraFamilies

        return targetList.map { rel ->
            val fam = religionFamilyKey(rel)
            val prev = existingByFamily[fam]
            val matchedRefs = allRefs.filter { isSameReligionFamily(it.religionBn, rel) }
            if (prev != null && prev.mentionCountNumeric >= matchedRefs.size && prev.mentionCountBn.isNotBlank()) {
                val mergedLocations = buildString {
                    if (prev.locationsSummaryBn.isNotBlank() && !prev.locationsSummaryBn.contains("অনুসন্ধানযোগ্য")) {
                        append(prev.locationsSummaryBn)
                    } else if (matchedRefs.isNotEmpty()) {
                        append(matchedRefs.take(4).joinToString(", ") { it.chapterVerseShloka })
                    } else {
                        append("বিশ্বধর্ম লাইব্রেরিতে দেখুন")
                    }
                }
                prev.copy(locationsSummaryBn = mergedLocations)
            } else {
                val countNum = matchedRefs.size
                AllReligionMentionCount(
                    religionBn = rel,
                    mentionCountBn = if (countNum > 0) "${countNum}+টি উল্লেখ" else "ডেটাবেজে অনুসন্ধানযোগ্য",
                    mentionCountNumeric = countNum,
                    accuracyTypeBn = if (countNum > 0) "অফলাইন সংগ্রহ" else "সরাসরি উল্লেখ নেই",
                    primaryScripturesBn = matchedRefs.map { it.scriptureNameBn }.filter { it.isNotBlank() }.distinct().take(2).joinToString(", ")
                        .ifBlank { prev?.primaryScripturesBn.orEmpty().ifBlank { "$rel মূল গ্রন্থ" } },
                    locationsSummaryBn = matchedRefs.take(4).joinToString(", ") { it.chapterVerseShloka }
                        .ifBlank { prev?.locationsSummaryBn.orEmpty().ifBlank { "বিশ্বধর্ম লাইব্রেরিতে দেখুন" } }
                )
            }
        }
    }

    fun buildAyahOtherReligionsFallback(
        ayah: QuranAyahEntry,
        topicTitle: String,
        cachedRoomRows: List<CachedResearchEntity> = emptyList()
    ): AllReligionSearchResult {
        val keywords = extractAyahSearchKeywords(ayah, topicTitle)
        val primaryQuery = keywords.firstOrNull() ?: topicTitle.ifBlank { "তাওহীদ" }
        val base = buildAllReligionsFallback(
            query = primaryQuery,
            cachedRoomRows = cachedRoomRows
        )

        val selfRef = AllReligionReferenceItem(
            religionBn = "ইসলাম",
            scriptureNameBn = "পবিত্র কুরআন (সূরা ${ayah.surahNameBn})",
            chapterVerseShloka = "সূরা ${ayah.surahNumber}:${ayah.ayahNumber}",
            editionPageNote = "বর্তমান পাঠ্য আয়াত",
            originalOrTranslit = ayah.arabicText,
            banglaMeaning = ayah.banglaTranslation,
            detailedExplanationBn = "এই আয়াতটির মূল বিষয় (${keywords.joinToString(", ")}) অন্যান্য ধর্মগ্রন্থেও বিভিন্ন অধ্যায় ও শ্লোকে আলোচিত হয়েছে।",
            islamComparisonBn = "পবিত্র কুরআন পূর্ববর্তী সকল আসমানি কিতাবের চূড়ান্ত ও সংরক্ষিত সত্যায়ন।"
        )

        val otherRefs = mutableListOf<AllReligionReferenceItem>()
        otherRefs.add(selfRef)
        if (base != null) {
            otherRefs.addAll(base.references)
        }
        keywords.drop(1).forEach { kw ->
            val extra = PrebuiltAllReligionsCatalog.findPrebuiltByQuery(kw)
                ?.let { ScholarlySearchJsonCodec.parseAllReligionsSearch(it.jsonPayload).references }
                ?: ScriptureReferenceResolver.findPreloadedByTopic(kw).map { pv ->
                    AllReligionReferenceItem(
                        religionBn = pv.religionBn,
                        scriptureNameBn = pv.scriptureNameBn,
                        chapterVerseShloka = pv.verseRefBn,
                        editionPageNote = "প্রামাণিক অফলাইন রেফারেন্স",
                        originalOrTranslit = pv.originalOrEnglish,
                        banglaMeaning = pv.banglaTranslation,
                        detailedExplanationBn = pv.explanationBn,
                        islamComparisonBn = pv.islamComparisonBn
                    )
                }
            otherRefs.addAll(extra)
        }

        val dedupedRefs = otherRefs.distinctBy { "${religionFamilyKey(it.religionBn)}:${it.chapterVerseShloka.trim()}" }
        val counts = recomputeMentionCounts(base?.mentionCounts.orEmpty(), dedupedRefs)

        return AllReligionSearchResult(
            topicTitleBn = "সূরা ${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber} • ${keywords.joinToString(", ")}",
            overviewBn = "সূরা ${ayah.surahNameBn} (${ayah.surahNumber}:${ayah.ayahNumber}) আয়াতের মূল বার্তা (${keywords.joinToString(", ")}) ইসলামসহ খ্রিস্ট, ইহুদি, হিন্দু, বৌদ্ধ ও শিখ ধর্মগ্রন্থে কোথায় ও কতবার এসেছে তার অফলাইন তুলনামূলক সারসংক্ষেপ।",
            countNoteBn = "অফলাইন সংরক্ষিত ও ডাউনলোডকৃত ধর্মগ্রন্থের ভিত্তিতে সংকলিত; অনলাইনে রিফ্রেশ করলে আরও গভীর গণনা যুক্ত হয়ে স্থায়ীভাবে সেভ হবে।",
            pageNoteBn = "নোট: মুদ্রণ সংস্করণভেদে পৃষ্ঠা নম্বর ভিন্ন হতে পারে; অধ্যায় ও আয়াত/শ্লোক নম্বরই প্রামাণিক রেফারেন্স।",
            mentionCounts = counts,
            references = dedupedRefs
        )
    }

    fun buildTopicAyahsFallback(topic: QuranTopicItem): TopicAyahListResult {
        val terms = BanglishSearchHelper.expandSearchTerms("${topic.titleBn} ${topic.titleEn}")
        val matchedComp = ComparativeRepository.topics.firstOrNull {
            BanglishSearchHelper.matches("${it.titleBn} ${it.titleEn} ${it.summaryBn}", terms)
        }
        val quranVerse = matchedComp?.verses?.firstOrNull { it.tradition.name == "QURAN" }
        val ayahs = buildList {
            val parts = topic.keyRef.split(":")
            val ayahNum = parts.getOrNull(1)?.trim() ?: "১"
            add(
                QuranAyahEntry(
                    surahNameBn = topic.keyRef,
                    surahNumber = 0,
                    ayahNumber = ayahNum,
                    arabicText = quranVerse?.originalText.orEmpty(),
                    banglaTranslation = quranVerse?.bengaliTranslation
                        ?: "${topic.titleBn} (${topic.titleEn}) বিষয়ে পবিত্র কুরআনের প্রধান সূত্র হলো সূরা ${topic.keyRef}। পূর্ণাঙ্গ পাঠ কুরআন বিভাগে পড়ুন।",
                    relevanceNote = quranVerse?.note
                        ?: "অফলাইন ও ফায়ারবেস ডেটাবেজ থেকে প্রাপ্ত সূত্র (সূরা ${topic.keyRef})।"
                )
            )
        }
        return TopicAyahListResult(
            mentionCountSummary = "পবিত্র কুরআনে '${topic.titleBn}' প্রসঙ্গটি সূরা ${topic.keyRef} সহ বিভিন্ন আয়াতে আলোচিত হয়েছে।",
            overviewBn = "এআই ফ্রি কোটা পূর্ণ থাকায় অফলাইন ও ফায়ারবেস ডেটাবেজ থেকে '${topic.titleBn}' বিষয়ের মূল আয়াত-সূত্র দেখানো হচ্ছে।",
            ayahs = ayahs
        )
    }

    fun buildTopicHadithsFallback(topic: QuranTopicItem): TopicHadithListResult {
        val book = HadithBooksCatalog.books.firstOrNull()
        val sampleHadiths = listOf(
            HadithEntry(
                bookNameBn = book?.nameBn ?: "সহীহ বুখারী ও সহীহ মুসলিম",
                referenceNumber = "সিহাহ সিত্তাহ ডেটাবেজ",
                narratorBn = "সাহাবী পরম্পরা",
                arabicText = "",
                banglaTranslation = "'${topic.titleBn}' বিষয়ে বিস্তারিত সহীহ হাদীসসমূহ হাদীস লাইব্রেরির সংশ্লিষ্ট অধ্যায়ে সংকলিত রয়েছে।",
                gradingBn = "সহীহ",
                contextNote = "এআই ফ্রি কোটা পূর্ণ থাকায় অফলাইন ক্যাটালগ থেকে প্রদর্শিত; হাদীস গ্রন্থ লাইব্রেরিতে সরাসরি অফলাইন/CDN পাঠ পড়তে পারেন।"
            )
        )
        return TopicHadithListResult(
            totalSummaryBn = "'${topic.titleBn}' বিষয়ে সিহাহ সিত্তাহ ও মুসনাদ আহমদে সংরক্ষিত হাদীসের দিকনির্দেশনা।",
            hadiths = sampleHadiths
        )
    }

    fun buildTopicOtherReligionsFallback(topic: QuranTopicItem): TopicOtherReligionsResult {
        val terms = BanglishSearchHelper.expandSearchTerms("${topic.titleBn} ${topic.titleEn}")
        val compMatches = ComparativeRepository.topics.filter {
            BanglishSearchHelper.matches("${it.titleBn} ${it.titleEn} ${it.summaryBn}", terms)
        }
        val items = mutableListOf<ReligionReferenceEntry>()
        compMatches.forEach { ct ->
            ct.verses.filter { it.tradition.name != "QURAN" }.forEach { v ->
                items.add(
                    ReligionReferenceEntry(
                        religionNameBn = v.tradition.labelBn,
                        bookNameBn = v.tradition.labelBn,
                        chapterVerseShloka = v.reference,
                        pageOrEditionNote = "অফলাইন তুলনামূলক ডেটাবেজ",
                        originalOrTranslit = v.originalText.orEmpty(),
                        banglaMeaning = v.bengaliTranslation,
                        explanationBn = v.note.ifBlank { ct.synthesisBn }
                    )
                )
            }
        }
        if (items.isEmpty()) {
            DawahDatasets.prophecies.take(2).forEach { p ->
                items.add(
                    ReligionReferenceEntry(
                        religionNameBn = p.traditionBn,
                        bookNameBn = p.scriptureNameBn,
                        chapterVerseShloka = p.reference,
                        pageOrEditionNote = p.themeBn,
                        originalOrTranslit = "",
                        banglaMeaning = p.passageSummaryBn,
                        explanationBn = p.islamicPerspectiveBn
                    )
                )
            }
        }
        val stats = items.groupBy { it.religionNameBn }.map { (rel, refs) ->
            ReligionStatEntry(
                religionNameBn = rel,
                mentionCountSummary = "${refs.size}+ প্রামাণিক উদ্ধৃতি (অফলাইন ডেটাবেজ)",
                keyBooksBn = refs.joinToString(", ") { it.bookNameBn }.ifBlank { rel }
            )
        }
        return TopicOtherReligionsResult(
            crossReligionSummaryBn = "'${topic.titleBn}' বিষয়ে আল-হাক্কের অফলাইন তুলনামূলক ধর্মতত্ত্ব ডেটাবেজ থেকে প্রাপ্ত উদ্ধৃতি।",
            pageNoteBn = "নোট: মুদ্রণ সংস্করণভেদে পৃষ্ঠা নম্বর বদলায়; অধ্যায় ও আয়াত/শ্লোক নম্বরই প্রামাণিক।",
            stats = stats,
            references = items
        )
    }

    fun buildTafsirFallback(
        scholar: TafsirScholar,
        topicTitle: String,
        ayah: QuranAyahEntry
    ): String = buildString {
        appendLine("### ১. আয়াতের শানে নুযূল ও প্রেক্ষাপট")
        appendLine("সূরা ${ayah.surahNameBn} (আয়াত ${ayah.ayahNumber}) — বিষয়: $topicTitle।")
        if (ayah.relevanceNote.isNotBlank()) {
            appendLine(ayah.relevanceNote)
        }
        appendLine()
        appendLine("### ২. আয়াতের মূল বাণী ও বাংলা অর্থ")
        if (ayah.arabicText.isNotBlank()) {
            appendLine(ayah.arabicText)
            appendLine()
        }
        appendLine(ayah.banglaTranslation)
        appendLine()
        appendLine("### ৩. তাফসীর ${scholar.nameBn}-এর সারসংক্ষেপ ও শিক্ষা")
        appendLine("বর্তমানে এআই সার্ভারের ফ্রি-টিয়ার দৈনিক কোটা পূর্ণ বা নেটওয়ার্ক ধীর থাকায় অফলাইন তাফসীর সারসংক্ষেপ দেখানো হচ্ছে।")
        appendLine("• এই আয়াতটি তাওহীদ, নৈতিকতা ও আল্লাহর বিধান অনুসরণের ওপর গুরুত্বারোপ করে।")
        appendLine("• তাফসীর ${scholar.nameBn} (${scholar.authorBn})-এর মূলনীতি অনুযায়ী কুরআনের অন্যান্য আয়াত ও সহীহ সুন্নাহর আলোকে এই আয়াতের শিক্ষা দৈনন্দিন জীবনে বাস্তবায়ন করা জরুরি।")
    }.trim()

    fun buildQaFallback(
        question: String,
        cachedRows: List<CachedResearchEntity> = emptyList(),
        firestoreDocs: List<ResearchCacheDoc> = emptyList()
    ): String {
        val terms = BanglishSearchHelper.expandSearchTerms(question)
        val qTopics = QuranTopicsCatalog.allTopics.filter {
            BanglishSearchHelper.matches("${it.titleBn} ${it.titleEn} ${it.keyRef}", terms)
        }.take(4)
        val compMatches = ComparativeRepository.topics.filter {
            BanglishSearchHelper.matches("${it.titleBn} ${it.titleEn} ${it.summaryBn}", terms)
        }.take(2)
        val miscMatches = DawahDatasets.misconceptions.filter {
            BanglishSearchHelper.matches("${it.questionBn} ${it.summaryAnswerBn}", terms)
        }.take(2)
        val sciMatches = DawahDatasets.scienceTopics.filter {
            BanglishSearchHelper.matches("${it.titleBn} ${it.scientificExplanationBn}", terms)
        }.take(2)
        val prebuilt = PrebuiltAllReligionsCatalog.findPrebuiltByQuery(question)

        val dbMatchTexts = (firestoreDocs.map { it.title to it.payload } +
            cachedRows.map { it.cacheKey to it.payload })
            .filter { (k, p) -> BanglishSearchHelper.matches("$k $p", terms) }
            .take(2)

        return buildString {
            appendLine("**সংরক্ষিত ও অফলাইন ডেটাবেজ থেকে উত্তর:**")
            appendLine("*(এআই সার্ভারের ফ্রি-কোটা পূর্ণ থাকায় আপনার ডেটাবেজ ও অফলাইন লাইব্রেরি থেকে তথ্য সংগ্রহ করা হয়েছে)*")
            appendLine()

            if (prebuilt != null) {
                val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(prebuilt.jsonPayload)
                if (parsed.overviewBn.isNotBlank()) {
                    appendLine("### ${parsed.topicTitleBn}")
                    appendLine(parsed.overviewBn)
                    appendLine()
                    parsed.mentionCounts.take(6).forEach { mc ->
                        appendLine("• **${mc.religionBn}:** ${mc.mentionCountBn} (${mc.locationsSummaryBn})")
                    }
                    appendLine()
                }
            }

            if (miscMatches.isNotEmpty()) {
                miscMatches.forEach { m ->
                    appendLine("### ${m.questionBn}")
                    appendLine(m.summaryAnswerBn)
                    appendLine("রেফারেন্স: ${m.primaryReference}")
                    appendLine()
                }
            }

            if (compMatches.isNotEmpty()) {
                compMatches.forEach { c ->
                    appendLine("### ${c.titleBn}")
                    appendLine(c.summaryBn)
                    c.verses.forEach { v ->
                        appendLine("• **${v.tradition.labelBn} (${v.reference}):** ${v.bengaliTranslation}")
                    }
                    appendLine("উপসংহার: ${c.synthesisBn}")
                    appendLine()
                }
            }

            if (sciMatches.isNotEmpty()) {
                sciMatches.forEach { s ->
                    appendLine("### ${s.titleBn} (${s.surahAyahRef})")
                    appendLine(s.banglaMeaning)
                    appendLine(s.scientificExplanationBn)
                    appendLine()
                }
            }

            if (qTopics.isNotEmpty()) {
                appendLine("### সংশ্লিষ্ট কুরআনিক বিষয়সমূহ:")
                qTopics.forEach { qt ->
                    appendLine("• #${qt.number} ${qt.titleBn} — সূরা ${qt.keyRef} (${qt.category.labelBn})")
                }
                appendLine()
            }

            if (dbMatchTexts.isNotEmpty()) {
                appendLine("### আপনার সংরক্ষিত ডেটাবেজে আরও প্রাপ্ত:")
                dbMatchTexts.forEach { (k, _) ->
                    appendLine("• $k")
                }
            }

            if (prebuilt == null && miscMatches.isEmpty() && compMatches.isEmpty() && sciMatches.isEmpty() && qTopics.isEmpty()) {
                appendLine("'${question.trim()}' বিষয়ে তাৎক্ষণিক উত্তর পেতে ওপরের 'সর্বধর্মীয় স্পেশাল সার্চ' বা '৫০০ কুরআনিক বিষয়' বিভাগ থেকে সম্পর্কিত কীওয়ার্ড দিয়ে খুঁজুন—সেখানে অফলাইন ক্যাটালগ সর্বদা সচল থাকে।")
            }
        }.trim()
    }

    fun religionFamilyKey(religionBn: String): String {
        val lower = religionBn.lowercase()
        return when {
            "ইসলাম" in lower || "কুরআন" in lower || "islam" in lower -> "ISLAM"
            "খ্রিস্ট" in lower || "বাইবেল" in lower || "christ" in lower -> "CHRISTIAN"
            "ইহুদি" in lower || "তাওরাত" in lower || "juda" in lower || "jew" in lower -> "JEWISH"
            "হিন্দু" in lower || "বেদ" in lower || "গীতা" in lower || "hindu" in lower -> "HINDU"
            "বৌদ্ধ" in lower || "ত্রিপিটক" in lower || "buddh" in lower -> "BUDDHIST"
            "শিখ" in lower || "গ্রন্থ সাহিব" in lower || "sikh" in lower -> "SIKH"
            else -> lower.trim()
        }
    }

    fun isSameReligionFamily(a: String, b: String): Boolean =
        religionFamilyKey(a) == religionFamilyKey(b)

    fun buildReligionDeepDiveFallback(
        query: String,
        religionBn: String,
        countItem: AllReligionMentionCount?,
        initialResult: AllReligionSearchResult?,
        cachedRoomRows: List<CachedResearchEntity> = emptyList(),
        firestoreDocs: List<ResearchCacheDoc> = emptyList()
    ): ReligionDeepDiveResult {
        val expanded = BanglishSearchHelper.expandSearchTerms(query)
        val collected = mutableListOf<AllReligionReferenceItem>()
        val targetFamily = religionFamilyKey(religionBn)

        // 1. Existing references from the initial search result for this religion
        initialResult?.references
            ?.filter { isSameReligionFamily(it.religionBn, religionBn) }
            ?.let { collected += it }

        // 2. Cached DeepDive or AllReligions JSON from Firestore + Room matching this query & religion
        val allCachedPayloads = (firestoreDocs.map { it.cacheKey to it.payload } +
            cachedRoomRows.map { it.cacheKey to it.payload })
            .distinctBy { it.first }
        for ((key, payload) in allCachedPayloads) {
            if (key.startsWith("REL_DEEPDIVE_") && BanglishSearchHelper.matches("$key $payload", expanded)) {
                ScholarlySearchJsonCodec.parseReligionDeepDive(payload, religionBn)?.let { parsed ->
                    if (isSameReligionFamily(parsed.religionBn, religionBn)) {
                        collected += parsed.occurrences
                    }
                }
            } else if (key.startsWith("ALLREL_SEARCH") && BanglishSearchHelper.matches("$key $payload", expanded)) {
                val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(payload)
                collected += parsed.references.filter { isSameReligionFamily(it.religionBn, religionBn) }
            }
        }

        // 3. Prebuilt Comparative Catalog matches
        PrebuiltAllReligionsCatalog.findPrebuiltByQuery(query)?.let { pb ->
            val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(pb.jsonPayload)
            collected += parsed.references.filter { isSameReligionFamily(it.religionBn, religionBn) }
        }

        // 4. ComparativeRepository topics matching query & religion
        ComparativeRepository.topics
            .filter { t ->
                BanglishSearchHelper.matches(
                    "${t.titleBn} ${t.titleEn} ${t.summaryBn} ${t.verses.joinToString(" ") { it.bengaliTranslation }}",
                    expanded
                )
            }
            .forEach { topic ->
                topic.verses
                    .filter { isSameReligionFamily(it.tradition.labelBn, religionBn) }
                    .forEach { v ->
                        collected += AllReligionReferenceItem(
                            religionBn = religionBn,
                            scriptureNameBn = v.tradition.labelBn,
                            chapterVerseShloka = v.reference,
                            editionPageNote = topic.titleBn,
                            originalOrTranslit = v.originalText.orEmpty(),
                            banglaMeaning = v.bengaliTranslation,
                            detailedExplanationBn = v.note.ifBlank { topic.summaryBn },
                            islamComparisonBn = topic.synthesisBn
                        )
                    }
            }

        // 5. Religion-specific rich local catalogs
        if (targetFamily == "ISLAM") {
            QuranTopicsCatalog.allTopics.filter {
                BanglishSearchHelper.matches("${it.titleBn} ${it.titleEn} ${it.category.labelBn} ${it.keyRef}", expanded)
            }.take(8).forEach { qt ->
                collected += AllReligionReferenceItem(
                    religionBn = religionBn,
                    scriptureNameBn = "পবিত্র কুরআন • ${qt.category.labelBn}",
                    chapterVerseShloka = "সূরা ${qt.keyRef}",
                    editionPageNote = "কুরআনিক বিষয় #${qt.number}: ${qt.titleBn}",
                    originalOrTranslit = qt.titleEn,
                    banglaMeaning = "পবিত্র কুরআনে '${qt.titleBn}' প্রসঙ্গে প্রধান সূত্র হলো সূরা ${qt.keyRef}। এই বিষয়ে কুরআনের বিভিন্ন সূরায় বিস্তারিত নির্দেশনা রয়েছে।",
                    detailedExplanationBn = "৫০০ কুরআনিক বিষয়ের প্রামাণিক সূচিপত্র থেকে সংগৃহীত: '${qt.titleBn}' (${qt.titleEn}) বিষয়ে সূরা ${qt.keyRef} ও সংশ্লিষ্ট আয়াতসমূহে আল্লাহর বিধান, শিক্ষা ও জীবনাদর্শ বিশদভাবে বর্ণিত হয়েছে।",
                    islamComparisonBn = "এই আয়াতে ক্লিক করে নিচের 'কুরআন ও তাফসীর' ট্যাব থেকে ৫টি প্রসিদ্ধ তাফসীর ও সহীহ-যঈফ হাদীস পড়তে পারবেন।"
                )
            }
            DawahDatasets.scienceTopics.filter {
                BanglishSearchHelper.matches("${it.titleBn} ${it.banglaMeaning} ${it.scientificExplanationBn}", expanded)
            }.take(4).forEach { sc ->
                collected += AllReligionReferenceItem(
                    religionBn = religionBn,
                    scriptureNameBn = "পবিত্র কুরআন (বৈজ্ঞানিক নিদর্শন)",
                    chapterVerseShloka = sc.surahAyahRef,
                    editionPageNote = sc.categoryBn,
                    originalOrTranslit = sc.arabicText,
                    banglaMeaning = sc.banglaMeaning,
                    detailedExplanationBn = sc.scientificExplanationBn,
                    islamComparisonBn = "কুরআনের নির্ভুল ওহী ও প্রাকৃতিক সত্যের সমন্বিত প্রমাণ।"
                )
            }
            DawahDatasets.misconceptions.filter {
                BanglishSearchHelper.matches("${it.questionBn} ${it.summaryAnswerBn} ${it.categoryBn}", expanded)
            }.take(4).forEach { m ->
                collected += AllReligionReferenceItem(
                    religionBn = religionBn,
                    scriptureNameBn = "কুরআন ও সুন্নাহভিত্তিক বিশ্লেষণ",
                    chapterVerseShloka = m.primaryReference,
                    editionPageNote = m.categoryBn,
                    originalOrTranslit = m.arabicQuote,
                    banglaMeaning = m.questionBn,
                    detailedExplanationBn = m.summaryAnswerBn,
                    islamComparisonBn = m.detailPointsBn.joinToString(" • ")
                )
            }
        } else {
            // Non-Islam prophecies & WorldScripturesCatalog books/chapters
            DawahDatasets.prophecies.filter { p ->
                isSameReligionFamily(p.traditionBn, religionBn) ||
                    isSameReligionFamily(p.scriptureNameBn, religionBn)
            }.filter { p ->
                BanglishSearchHelper.matches(
                    "${p.themeBn} ${p.passageSummaryBn} ${p.scholarlyNoteBn} ${p.islamicPerspectiveBn}",
                    expanded
                )
            }.forEach { p ->
                collected += AllReligionReferenceItem(
                    religionBn = religionBn,
                    scriptureNameBn = p.scriptureNameBn,
                    chapterVerseShloka = p.reference,
                    editionPageNote = p.themeBn,
                    originalOrTranslit = "",
                    banglaMeaning = p.passageSummaryBn,
                    detailedExplanationBn = p.scholarlyNoteBn,
                    islamComparisonBn = p.islamicPerspectiveBn
                )
            }

            WorldScripturesCatalog.books
                .filter { isSameReligionFamily(it.religion.labelBn, religionBn) }
                .filter { b ->
                    BanglishSearchHelper.matches(
                        "${b.nameBn} ${b.originalName} ${b.searchKeywords} ${b.summaryBn} ${b.chapters.joinToString(" ") { it.titleBn }}",
                        expanded
                    ) || collected.size < 2
                }
                .take(4)
                .forEach { wb ->
                    val matchedCh = wb.chapters.firstOrNull { ch ->
                        BanglishSearchHelper.matches("${ch.titleBn} ${ch.refRangeNote}", expanded)
                    } ?: wb.chapters.firstOrNull()
                    collected += AllReligionReferenceItem(
                        religionBn = religionBn,
                        scriptureNameBn = wb.nameBn,
                        chapterVerseShloka = matchedCh?.let { "${it.titleBn} (${it.refRangeNote})" } ?: wb.totalStructureBn,
                        editionPageNote = "${wb.categoryBn} • ${wb.languageBn}",
                        originalOrTranslit = wb.originalName,
                        banglaMeaning = wb.summaryBn,
                        detailedExplanationBn = "${wb.nameBn} (${wb.originalName}) গ্রন্থে '${query.trim()}' বা সংশ্লিষ্ট নৈতিক ও আধ্যাত্মিক শিক্ষাগুলো আলোচনা করা হয়েছে। পূর্ণ অধ্যায়ভিত্তিক পাঠ 'বিশ্বধর্ম' বিভাগেও পড়া যায়।",
                        islamComparisonBn = "ইসলামে কুরআন ও সহীহ হাদীসের চূড়ান্ত ও সংরক্ষিত মানদণ্ডের আলোকে এই শিক্ষার তুলনামূলক মূল্যায়ন করা হয়।"
                    )
                }
        }

        val unique = collected.distinctBy {
            "${it.scriptureNameBn.trim()}:${it.chapterVerseShloka.trim()}"
        }

        return ReligionDeepDiveResult(
            topicTitleBn = initialResult?.topicTitleBn?.ifBlank { query } ?: query,
            religionBn = religionBn,
            mentionCountBn = countItem?.mentionCountBn ?: "${unique.size}+ প্রামাণিক উদ্ধৃতি",
            accuracyTypeBn = countItem?.accuracyTypeBn ?: "ডেটাবেজ সংকলন",
            scripturesOverviewBn = buildString {
                append("$religionBn-এ '$query' বিষয়টি ")
                if (!countItem?.mentionCountBn.isNullOrBlank()) {
                    append("${countItem.mentionCountBn} ")
                }
                if (!countItem?.primaryScripturesBn.isNullOrBlank()) {
                    append("(${countItem.primaryScripturesBn}) ")
                }
                append("উল্লেখিত হয়েছে। নিচে প্রতিটি গুরুত্বপূর্ণ স্থান, মূল পাঠ, বাংলা অনুবাদ, বিস্তারিত ব্যাখ্যা ও অডিও শোনার সুবিধা দেওয়া হলো।")
            },
            chapterBreakdownSummaryBn = countItem?.locationsSummaryBn?.ifBlank {
                unique.joinToString(" • ") { it.chapterVerseShloka }.take(180)
            } ?: unique.joinToString(" • ") { it.chapterVerseShloka }.take(180),
            occurrences = unique
        )
    }

    fun buildHadithChapterFallback(
        book: HadithBook,
        chapter: HadithChapter,
        cachedRoomRows: List<CachedResearchEntity> = emptyList()
    ): HadithChapterBatchResult {
        val terms = BanglishSearchHelper.expandSearchTerms("${chapter.titleBn} ${chapter.titleEn} ${book.nameBn}")
        val matched = DailyWisdomRepository.dailyHadiths.filter { h ->
            BanglishSearchHelper.matches("${h.titleBn} ${h.banglaText} ${h.reference}", terms)
        }
        val sourceList = if (matched.isNotEmpty()) matched else DailyWisdomRepository.dailyHadiths.take(4)
        val items = sourceList.mapIndexed { idx, dh ->
            LibraryHadithItem(
                hadithNumber = dh.reference.ifBlank { "${chapter.number}:${idx + 1}" },
                chapterTitleBn = chapter.titleBn,
                narratorBn = "সাহাবী পরম্পরা (${book.compilerBn} সংকলিত নীতিমালা)",
                arabicText = dh.arabicText,
                banglaTranslation = dh.banglaText,
                gradingBn = "সহীহ / অফলাইন সংগ্রহ",
                shortExplanationBn = dh.reflectionBn.ifBlank {
                    "${book.nameBn}-এর '${chapter.titleBn}' অধ্যায়ের প্রাসঙ্গিক শিক্ষা ও আমল। অনলাইনে সিঙ্ক হলে এই অধ্যায়ের পূর্ণাঙ্গ সব হাদীস স্বয়ংক্রিয়ভাবে যুক্ত হবে।"
                }
            )
        }
        val savedNote = if (cachedRoomRows.any { it.cacheKey.startsWith("HBOOK_${book.id}_") }) {
            "অফলাইন মোড: এই গ্রন্থের সংরক্ষিত ও অফলাইন হাদীস সংগ্রহ থেকে প্রদর্শিত।"
        } else {
            "অফলাইন মোড: ডিভাইসের অফলাইন হাদীস ডেটাবেজ থেকে '${chapter.titleBn}' অধ্যায়ের মূল হাদীস ও ব্যাখ্যা দেখানো হচ্ছে।"
        }
        return HadithChapterBatchResult(
            summaryBn = "${book.nameBn} • অধ্যায় ${chapter.number}: ${chapter.titleBn}। $savedNote",
            editionNoteBn = "${book.compilerBn} • ${book.totalHadithCountBn} (অফলাইন সংস্করণ)",
            hadiths = items
        )
    }

    fun buildHadithSearchFallback(
        book: HadithBook,
        query: String,
        cachedRoomRows: List<CachedResearchEntity> = emptyList()
    ): HadithChapterBatchResult {
        val terms = BanglishSearchHelper.expandSearchTerms(query)
        val list = mutableListOf<LibraryHadithItem>()

        DailyWisdomRepository.dailyHadiths
            .filter { BanglishSearchHelper.matches("${it.titleBn} ${it.banglaText} ${it.reference}", terms) }
            .forEachIndexed { idx, dh ->
                list += LibraryHadithItem(
                    hadithNumber = dh.reference.ifBlank { "অফলাইন-${idx + 1}" },
                    chapterTitleBn = dh.titleBn,
                    narratorBn = book.compilerBn,
                    arabicText = dh.arabicText,
                    banglaTranslation = dh.banglaText,
                    gradingBn = "সহীহ",
                    shortExplanationBn = dh.reflectionBn
                )
            }

        DawahDatasets.misconceptions
            .filter { BanglishSearchHelper.matches("${it.questionBn} ${it.summaryAnswerBn}", terms) }
            .take(3)
            .forEachIndexed { idx, m ->
                list += LibraryHadithItem(
                    hadithNumber = m.primaryReference.ifBlank { "প্রসঙ্গ-${idx + 1}" },
                    chapterTitleBn = m.categoryBn,
                    narratorBn = "কুরআন ও সুন্নাহ ভিত্তিক সংকলন",
                    arabicText = m.arabicQuote,
                    banglaTranslation = m.summaryAnswerBn,
                    gradingBn = "প্রামাণিক",
                    shortExplanationBn = m.detailPointsBn.joinToString(" • ")
                )
            }

        if (list.isEmpty()) {
            DailyWisdomRepository.dailyHadiths.take(3).forEachIndexed { idx, dh ->
                list += LibraryHadithItem(
                    hadithNumber = dh.reference.ifBlank { "${idx + 1}" },
                    chapterTitleBn = dh.titleBn,
                    narratorBn = book.compilerBn,
                    arabicText = dh.arabicText,
                    banglaTranslation = dh.banglaText,
                    gradingBn = "সহীহ (অফলাইন)",
                    shortExplanationBn = "${book.nameBn}-এ '$query' অনুসন্ধানের অফলাইন মৌলিক হাদীস সংগ্রহ। একবার অনলাইনে এই অধ্যায় খুললে পূর্ণাঙ্গ হাদীস অফলাইনে সেভ হয়ে যাবে।"
                )
            }
        }

        return HadithChapterBatchResult(
            summaryBn = "${book.nameBn}-এ '$query' অনুসন্ধানে অফলাইন ডেটাবেজ থেকে প্রাপ্ত ${list.size}টি হাদীস।",
            editionNoteBn = "অফলাইন মোড: সিঙ্ককৃত ও বিল্ট-ইন হাদীস সংগ্রহ",
            hadiths = list
        )
    }

    fun buildGradedHadithsFallback(ayah: QuranAyahEntry): GradedHadithResult {
        val terms = BanglishSearchHelper.expandSearchTerms("${ayah.surahNameBn} ${ayah.banglaTranslation} ${ayah.relevanceNote}")
        val matched = DailyWisdomRepository.dailyHadiths.filter { h ->
            BanglishSearchHelper.matches("${h.titleBn} ${h.banglaText} ${h.reference}", terms)
        }
        val source = if (matched.isNotEmpty()) matched else DailyWisdomRepository.dailyHadiths.take(3)
        val items = source.mapIndexed { idx, dh ->
            GradedHadithItem(
                bookNameBn = dh.reference.substringBefore(',').trim().ifBlank { "সহীহ বুখারী ও মুসলিম" },
                chapterBn = dh.titleBn,
                hadithNumber = dh.reference.ifBlank { "অফলাইন-${idx + 1}" },
                narratorBn = "সাহাবী (রা.) পরম্পরা",
                gradeCategory = "SAHIH",
                gradeBadgeBn = "সহীহ",
                arabicText = dh.arabicText,
                banglaTranslation = dh.banglaText,
                gradingReasonBn = "বিশুদ্ধ সনদ ও অফলাইন প্রামাণিক সংকলনে গৃহীত।",
                explanationBn = dh.reflectionBn
            )
        }
        return GradedHadithResult(
            summaryBn = "অফলাইন ডেটাবেজ থেকে সূরা ${ayah.surahNameBn} (আয়াত ${ayah.ayahNumber}) সম্পর্কিত বিশুদ্ধ হাদীসসমূহ প্রদর্শিত হচ্ছে।",
            cautionNoteBn = "সতর্কতা: আমল ও আকীদার দলিল হিসেবে কেবল সহীহ ও হাসান হাদীস গ্রহণযোগ্য।",
            hadiths = items
        )
    }

    fun buildWorldScriptureChapterFallback(
        book: WorldScriptureBook,
        chapter: ScriptureChapter
    ): ScriptureChapterBatchResult {
        val terms = BanglishSearchHelper.expandSearchTerms("${book.nameBn} ${chapter.titleBn} ${chapter.refRangeNote}")
        val verses = mutableListOf<ScriptureVerseItem>()

        DawahDatasets.prophecies
            .filter { p ->
                isSameReligionFamily(p.traditionBn, book.religion.labelBn) ||
                    isSameReligionFamily(p.scriptureNameBn, book.religion.labelBn)
            }
            .take(4)
            .forEach { p ->
                verses += ScriptureVerseItem(
                    verseRef = p.reference,
                    chapterTitleBn = "${chapter.titleBn} • ${p.themeBn}",
                    originalOrTranslit = book.originalName,
                    banglaTranslation = p.passageSummaryBn,
                    shortExplanationBn = p.scholarlyNoteBn,
                    islamComparisonBn = p.islamicPerspectiveBn
                )
            }

        ComparativeRepository.topics
            .filter { t -> BanglishSearchHelper.matches("${t.titleBn} ${t.summaryBn}", terms) || verses.size < 3 }
            .take(4)
            .forEach { t ->
                t.verses
                    .filter { isSameReligionFamily(it.tradition.labelBn, book.religion.labelBn) }
                    .forEach { v ->
                        verses += ScriptureVerseItem(
                            verseRef = v.reference,
                            chapterTitleBn = chapter.titleBn,
                            originalOrTranslit = v.originalText.orEmpty(),
                            banglaTranslation = v.bengaliTranslation,
                            shortExplanationBn = v.note.ifBlank { t.summaryBn },
                            islamComparisonBn = t.synthesisBn
                        )
                    }
            }

        if (verses.isEmpty()) {
            verses += ScriptureVerseItem(
                verseRef = chapter.refRangeNote.ifBlank { "অধ্যায় ${chapter.number}" },
                chapterTitleBn = chapter.titleBn,
                originalOrTranslit = book.originalName,
                banglaTranslation = "${book.nameBn}-এর '${chapter.titleBn}' অধ্যায়ে নৈতিকতা, স্রষ্টার মহিমা, সত্যনিষ্ঠা ও মানবকল্যাণের মূল শিক্ষাগুলো আলোচিত হয়েছে। ${book.summaryBn}",
                shortExplanationBn = "অফলাইন পাঠ মোড: একবার ইন্টারনেট সংযোগসহ এই অধ্যায় খুললে সম্পূর্ণ মূল শ্লোক/মন্ত্র/আয়াত স্থায়ীভাবে ডিভাইসে সংরক্ষিত হয়ে যায়।",
                islamComparisonBn = "ইসলাম সকল পূর্ববর্তী আসমানী ও নৈতিক শিক্ষার চূড়ান্ত ও সংরক্ষিত পূর্ণতা কুরআন ও সহীহ হাদীসের মাধ্যমে উপস্থাপন করে।"
            )
        }

        return ScriptureChapterBatchResult(
            summaryBn = "${book.nameBn} — ${chapter.titleBn} (${chapter.refRangeNote}) • অফলাইন পাঠ ও তুলনামূলক সংকলন।",
            editionNoteBn = "${book.languageBn} • ${book.totalStructureBn}",
            verses = verses.distinctBy { it.verseRef }
        )
    }

    fun buildWorldScriptureSearchFallback(
        book: WorldScriptureBook,
        query: String
    ): ScriptureChapterBatchResult {
        val terms = BanglishSearchHelper.expandSearchTerms(query)
        val verses = mutableListOf<ScriptureVerseItem>()

        ComparativeRepository.topics.forEach { t ->
            t.verses
                .filter { isSameReligionFamily(it.tradition.labelBn, book.religion.labelBn) }
                .filter { v ->
                    BanglishSearchHelper.matches("${t.titleBn} ${v.bengaliTranslation} ${v.reference} ${v.note}", terms)
                }
                .forEach { v ->
                    verses += ScriptureVerseItem(
                        verseRef = v.reference,
                        chapterTitleBn = t.titleBn,
                        originalOrTranslit = v.originalText.orEmpty(),
                        banglaTranslation = v.bengaliTranslation,
                        shortExplanationBn = v.note.ifBlank { t.summaryBn },
                        islamComparisonBn = t.synthesisBn
                    )
                }
        }

        DawahDatasets.prophecies
            .filter { p ->
                isSameReligionFamily(p.traditionBn, book.religion.labelBn) &&
                    BanglishSearchHelper.matches("${p.themeBn} ${p.passageSummaryBn} ${p.scholarlyNoteBn}", terms)
            }
            .forEach { p ->
                verses += ScriptureVerseItem(
                    verseRef = p.reference,
                    chapterTitleBn = p.themeBn,
                    originalOrTranslit = book.originalName,
                    banglaTranslation = p.passageSummaryBn,
                    shortExplanationBn = p.scholarlyNoteBn,
                    islamComparisonBn = p.islamicPerspectiveBn
                )
            }

        // Include exact or topic hits from ScriptureReferenceResolver preloaded key verses (covers Exodus 22:25, etc.)
        val resolved = ScriptureReferenceResolver.resolveFromQuery("${book.nameBn} $query")
            ?: ScriptureReferenceResolver.resolveFromQuery(query)
        val preloaded = if (resolved != null) {
            ScriptureReferenceResolver.findPreloadedVerse(book.id, resolved.chapter, resolved.verse)
        } else {
            val famIds = ScriptureReferenceResolver.bookIdsWithSisters(book.id).toSet()
            ScriptureReferenceResolver.findPreloadedByTopic(query).filter { e -> e.bookIds.any { it in famIds } }
        }
        preloaded.forEach { pv ->
            verses += ScriptureVerseItem(
                verseRef = pv.verseRefBn,
                chapterTitleBn = pv.scriptureNameBn,
                originalOrTranslit = pv.originalOrEnglish,
                banglaTranslation = pv.banglaTranslation,
                shortExplanationBn = pv.explanationBn,
                islamComparisonBn = pv.islamComparisonBn
            )
        }

        if (verses.isEmpty()) {
            val ch = book.chapters.firstOrNull {
                BanglishSearchHelper.matches("${it.titleBn} ${it.refRangeNote}", terms)
            } ?: book.chapters.firstOrNull()
            verses += ScriptureVerseItem(
                verseRef = ch?.refRangeNote ?: book.totalStructureBn,
                chapterTitleBn = ch?.titleBn ?: book.nameBn,
                originalOrTranslit = book.originalName,
                banglaTranslation = "${book.nameBn} গ্রন্থে '$query' প্রসঙ্গে সংরক্ষিত অফলাইন পরিচিতি: ${book.summaryBn}",
                shortExplanationBn = "অফলাইনে নির্ভুল মূল তথ্য দেখানো হচ্ছে; অনলাইনে আরও শ্লোক/অধ্যায় অটোমেটিক যুক্ত হবে।",
                islamComparisonBn = "ইসলামের তাওহীদ, ন্যায় ও মানবিক মূল্যবোধের সাথে তুলনামূলক অধ্যয়নের জন্য সহায়ক।"
            )
        }

        return ScriptureChapterBatchResult(
            summaryBn = "${book.nameBn}-এ '$query' অনুসন্ধানে অফলাইন ডেটাবেজ থেকে প্রাপ্ত তথ্য।",
            editionNoteBn = "${book.languageBn} • অফলাইন সংগ্রহ",
            verses = verses.distinctBy { it.verseRef }
        )
    }

    fun buildCrossRefFallback(
        sourceReligionBn: String,
        sourceBookBn: String,
        sourceRef: String,
        sourceMeaningBn: String,
        sourceOriginalText: String = ""
    ): CrossRefQuranHadithResult {
        return com.example.data.scriptures.OfflineCrossRefEngine.matchTopic(
            sourceReligionBn = sourceReligionBn,
            sourceBookBn = sourceBookBn,
            sourceRef = sourceRef,
            sourceMeaningBn = sourceMeaningBn,
            sourceOriginalText = sourceOriginalText
        )
    }

    private fun unusedLegacyCrossRefFallback(
        sourceReligionBn: String,
        sourceBookBn: String,
        sourceRef: String,
        sourceMeaningBn: String,
        sourceOriginalText: String = ""
    ): CrossRefQuranHadithResult {
        val terms = BanglishSearchHelper.expandSearchTerms("$sourceBookBn $sourceMeaningBn $sourceOriginalText $sourceReligionBn")
        val quranItems = mutableListOf<CrossRefQuranAyahItem>()
        val hadithItems = mutableListOf<CrossRefHadithItem>()

        ComparativeRepository.topics
            .filter { t ->
                BanglishSearchHelper.matches("${t.titleBn} ${t.summaryBn} ${t.verses.joinToString(" ") { it.bengaliTranslation }}", terms)
            }
            .take(3)
            .forEach { t ->
                t.verses.filter { it.tradition.name == "QURAN" }.forEach { v ->
                    quranItems += CrossRefQuranAyahItem(
                        surahNameBn = v.reference,
                        surahNumber = 1,
                        ayahNumber = 1,
                        arabicText = v.originalText.orEmpty(),
                        banglaTranslation = v.bengaliTranslation,
                        tafsirSummaryBn = v.note.ifBlank { t.summaryBn },
                        relationToPassageBn = t.synthesisBn
                    )
                }
            }

        DailyWisdomRepository.dailyAyahs
            .filter { BanglishSearchHelper.matches("${it.titleBn} ${it.banglaText} ${it.reflectionBn}", terms) }
            .take(3)
            .forEach { a ->
                    quranItems += CrossRefQuranAyahItem(
                        surahNameBn = a.surahNameBn,
                        surahNumber = a.surahNumber,
                        ayahNumber = a.ayahNumber.toIntOrNull() ?: 1,
                        arabicText = a.arabicText,
                        banglaTranslation = a.banglaText,
                        tafsirSummaryBn = a.reflectionBn,
                        relationToPassageBn = "$sourceBookBn ($sourceRef)-এর মূল শিক্ষার সাথে পবিত্র কুরআনের সুস্পষ্ট ও বিশুদ্ধ অবস্থান।"
                    )
                }

        if (quranItems.isEmpty()) {
            DailyWisdomRepository.dailyAyahs.take(2).forEach { a ->
                quranItems += CrossRefQuranAyahItem(
                    surahNameBn = a.surahNameBn,
                    surahNumber = a.surahNumber,
                    ayahNumber = a.ayahNumber.toIntOrNull() ?: 1,
                    arabicText = a.arabicText,
                    banglaTranslation = a.banglaText,
                    tafsirSummaryBn = a.reflectionBn,
                    relationToPassageBn = "কুরআন মাজীদের মৌলিক তাওহীদ, নৈতিকতা ও সত্যের মানদণ্ডের আলোকে তুলনামূলক দলিল।"
                )
            }
        }

        DailyWisdomRepository.dailyHadiths.take(3).forEachIndexed { i, dh ->
            hadithItems += CrossRefHadithItem(
                bookNameBn = dh.reference.substringBefore(',').trim().ifBlank { "সহীহ বুখারী ও মুসলিম" },
                chapterBn = dh.titleBn,
                hadithNumber = dh.reference.ifBlank { "${i + 1}" },
                narratorBn = "সাহাবী পরম্পরা",
                gradeCategory = "SAHIH",
                gradeBadgeBn = "সহীহ",
                arabicText = dh.arabicText,
                banglaTranslation = dh.banglaText,
                explanationBn = dh.reflectionBn,
                relationToPassageBn = "$sourceBookBn ($sourceRef) প্রসঙ্গে রাসূলুল্লাহ (সা.)-এর বিশুদ্ধ সুন্নাহভিত্তিক দিকনির্দেশনা।"
            )
        }

        return CrossRefQuranHadithResult(
            overviewBn = "অফলাইন ডেটাবেজ থেকে $sourceReligionBn-এর $sourceBookBn ($sourceRef) প্রসঙ্গে কুরআন ও সহীহ হাদীসের তুলনামূলক দলিল প্রদর্শিত হচ্ছে।",
            hasHadithNoteBn = "সহীহ সনদভিত্তিক মৌলিক হাদীস ও কুরআনিক দলিলসমূহ অফলাইনে সংরক্ষিত আছে।",
            quranAyahs = quranItems.distinctBy { "${it.surahNameBn}:${it.ayahNumber}:${it.banglaTranslation.take(30)}" },
            hadiths = hadithItems
        )
    }

    fun buildArRaheeqChapterFallback(chapter: ArRaheeqChapter): ArRaheeqChapterContent {
        val terms = BanglishSearchHelper.expandSearchTerms("${chapter.titleBn} ${chapter.keyTopicsBn} ${chapter.overviewBn}")
        val sections = mutableListOf<ArRaheeqSection>()

        sections += ArRaheeqSection(
            headingBn = "${chapter.number}. ${chapter.titleBn} — মূল প্রেক্ষাপট ও সারসংক্ষেপ",
            bodyBn = buildString {
                append(chapter.overviewBn)
                if (chapter.keyTopicsBn.isNotBlank()) {
                    append("\n\nমূল আলোচ্য বিষয়সমূহ: ")
                    append(chapter.keyTopicsBn)
                }
            },
            referenceBn = "আর-রাহীকুল মাখতূম • ${chapter.part.labelBn} (${chapter.periodLabel})"
        )

        IslamicToolsDatasets.seerahMilestones
            .filter { m -> BanglishSearchHelper.matches("${m.titleBn} ${m.summaryBn} ${m.keyLessonBn}", terms) }
            .take(3)
            .forEach { m ->
                sections += ArRaheeqSection(
                    headingBn = "${m.titleBn} (${m.yearLabel})",
                    bodyBn = "${m.summaryBn}\n\nগুরুত্বপূর্ণ শিক্ষা: ${m.keyLessonBn}",
                    referenceBn = "${m.eraBn} • সীরাত ডেটাবেজ (${m.reference})"
                )
            }

        SeerahCartoonDataset.scenes
            .filter { sc ->
                chapter.number in sc.arRaheeqChapterStart..sc.arRaheeqChapterEnd ||
                    BanglishSearchHelper.matches("${sc.episodeTitle} ${sc.summaryBn} ${sc.eraBn}", terms)
            }
            .take(2)
            .forEach { sc ->
                val storyText = sc.beats.joinToString("\n\n") { beat ->
                    if (beat.subtitleBn.isNotBlank()) "${beat.subtitleBn}: ${beat.narratorTextBn}" else beat.narratorTextBn
                }.ifBlank { sc.summaryBn }
                sections += ArRaheeqSection(
                    headingBn = "${sc.episodeTitle} — পূর্ণাঙ্গ ঐতিহাসিক বিবরণ",
                    bodyBn = storyText,
                    referenceBn = "সীরাতুন্নবী (সা.) • ${sc.eraBn}"
                )
            }

        return ArRaheeqChapterContent(
            chapterSummaryBn = chapter.overviewBn,
            historicalNoteBn = "অফলাইন সীরাত পাঠ: ${chapter.part.labelBn} • ${chapter.periodLabel}। আর-রাহীকুল মাখতূম (আল্লামা সফিউর রহমান মুবারকপুরী রহ.)-এর অফলাইন সংকলন থেকে প্রদর্শিত।",
            sections = sections,
            keyTakeawaysBn = "• ${chapter.titleBn}-এর আলোকে নবী করীম (সা.)-এর ধৈর্য, প্রজ্ঞা ও দাওয়াতি কৌশল অনুসরণীয়।\n• মূল আলোচ্য: ${chapter.keyTopicsBn}",
            isChapterEnd = true
        )
    }
}
