package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AlHaqqAiRepository
import com.example.ai.CartoonAiVoiceService
import com.example.ai.HadithLibraryAiService
import com.example.ai.ScholarlySearchAiService
import com.example.ai.SeerahBookAiService
import com.example.ai.TopicResearchAiService
import com.example.ai.WorldScripturesAiService
import com.example.data.AlHaqqDao
import com.example.data.BookmarkedTopicEntity
import com.example.data.CachedResearchEntity
import com.example.data.ChatMessage
import com.example.data.ComparativeRepository
import com.example.data.ComparativeTopic
import com.example.data.DialogueAudience
import com.example.data.DialogueResponse
import com.example.data.DialogueTone
import com.example.data.FaithCategory
import com.example.data.NetworkMonitor
import com.example.data.SavedQaEntity
import com.example.data.firebase.BookmarkDoc
import com.example.data.firebase.FirestoreSyncRepository
import com.example.data.firebase.SavedQaDoc
import com.example.data.hadith.HadithBook
import com.example.data.hadith.HadithBooksCatalog
import com.example.data.hadith.HadithCdnRepository
import com.example.data.hadith.HadithChapter
import com.example.data.hadith.HadithJsonCodec
import com.example.data.hadith.HadithOfflinePreloadData
import com.example.data.hadith.HadithOfflineStorage
import com.example.data.hadith.LibraryHadithItem
import com.example.data.quran.QuranApiRepository
import com.example.data.quran.QuranOfflineAudioCache
import com.example.data.quran.surahNameBn
import com.example.data.islamic.ArRaheeqBookCatalog
import com.example.data.islamic.ArRaheeqChapter
import com.example.data.islamic.ArRaheeqChapterContent
import com.example.data.islamic.ArRaheeqJsonCodec
import com.example.data.islamic.CartoonSeries
import com.example.data.islamic.KidsAdabCartoonDataset
import com.example.data.islamic.LocalKnowledgeFallbackEngine
import com.example.data.islamic.PrebuiltAllReligionsCatalog
import com.example.data.islamic.ProphetCartoonDataset
import com.example.data.islamic.SahabaCartoonDataset
import com.example.data.islamic.SeerahCartoonDataset
import com.example.data.scriptures.BibleApiRepository
import com.example.data.scriptures.BibleBooksCatalog
import com.example.data.scriptures.CrossRefJsonCodec
import com.example.data.scriptures.CrossRefQuranHadithResult
import com.example.data.scriptures.ScriptureChapter
import com.example.data.scriptures.ScriptureChapterBatchResult
import com.example.data.scriptures.ScriptureOfflineStorage
import com.example.data.scriptures.ScriptureReferenceResolver
import com.example.data.scriptures.ScriptureVerseFormatter
import com.example.data.scriptures.ScriptureVerseItem
import com.example.data.scriptures.WorldReligion
import com.example.data.scriptures.WorldScriptureApiRepository
import com.example.data.scriptures.WorldScriptureBook
import com.example.data.scriptures.WorldScripturesCatalog
import com.example.data.scriptures.WorldScripturesJsonCodec
import com.example.data.search.BanglishSearchHelper
import com.example.data.search.NumberSearchHelper
import com.example.data.topics.AllReligionMentionCount
import com.example.data.topics.AllReligionSearchResult
import com.example.data.topics.GradedHadithResult
import com.example.data.topics.QuranAyahEntry
import com.example.data.topics.QuranTopicCategory
import com.example.data.topics.QuranTopicItem
import com.example.data.topics.QuranTopicsCatalog
import com.example.data.topics.ReligionDeepDiveResult
import com.example.data.topics.ResearchJsonCodec
import com.example.data.topics.ScholarlySearchJsonCodec
import com.example.data.topics.TAFSIR_SCHOLARS
import com.example.data.topics.TafsirScholar
import com.example.data.topics.TopicAyahListResult
import com.example.data.topics.TopicHadithListResult
import com.example.data.topics.TopicOtherReligionsResult
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.abs

private const val TAG = "AlHaqqViewModel"
private const val FULL_SYNC_VERSION = 3

enum class AppDestination {
    HOME,
    TOPICS,
    COMPARE,
    QA,
    DIALOGUE
}

enum class HubTool {
    UNIVERSAL_SEARCH,
    ALL_RELIGIONS_SEARCH,
    WORLD_SCRIPTURES,
    QURAN,
    MISCONCEPTIONS,
    SCIENCE,
    PROPHECIES,
    PRAYER_QIBLA,
    SEERAH,
    SEERAH_CARTOON,
    AR_RAHEEQ,
    DUA_TASBEEH,
    NOORANI_QAIDA,
    HAJJ_UMRAH_JANAZAH,
    ZAKAT,
    QUIZ
}

sealed interface AyahListUiState {
    data object Idle : AyahListUiState
    data object Loading : AyahListUiState
    data class Success(val result: TopicAyahListResult, val fromCache: Boolean) : AyahListUiState
    data class Error(val message: String) : AyahListUiState
}

sealed interface HadithListUiState {
    data object Idle : HadithListUiState
    data object Loading : HadithListUiState
    data class Success(val result: TopicHadithListResult, val fromCache: Boolean) : HadithListUiState
    data class Error(val message: String) : HadithListUiState
}

sealed interface OtherReligionsUiState {
    data object Idle : OtherReligionsUiState
    data object Loading : OtherReligionsUiState
    data class Success(val result: TopicOtherReligionsResult, val fromCache: Boolean) : OtherReligionsUiState
    data class Error(val message: String) : OtherReligionsUiState
}

sealed interface HadithBatchUiState {
    data object Idle : HadithBatchUiState
    data object Loading : HadithBatchUiState
    data class Success(
        val summaryBn: String,
        val editionNoteBn: String,
        val hadiths: List<LibraryHadithItem>,
        val totalAvailableCount: Int,
        val fromCache: Boolean,
        val fromCdn: Boolean = false
    ) : HadithBatchUiState
    data class Error(val message: String) : HadithBatchUiState
}

sealed interface GradedHadithUiState {
    data object Idle : GradedHadithUiState
    data object Loading : GradedHadithUiState
    data class Success(val result: GradedHadithResult, val fromCache: Boolean) : GradedHadithUiState
    data class Error(val message: String) : GradedHadithUiState
}

sealed interface AllReligionsSearchUiState {
    data object Idle : AllReligionsSearchUiState
    data object Loading : AllReligionsSearchUiState
    data class Success(val result: AllReligionSearchResult, val fromCache: Boolean) : AllReligionsSearchUiState
    data class Error(val message: String) : AllReligionsSearchUiState
}

sealed interface ReligionDeepDiveUiState {
    data object Idle : ReligionDeepDiveUiState
    data class Active(
        val query: String,
        val countItem: AllReligionMentionCount?,
        val result: ReligionDeepDiveResult,
        val isRefreshing: Boolean = false,
        val fromCache: Boolean = false,
        val statusBannerBn: String? = null
    ) : ReligionDeepDiveUiState
}

sealed interface ScriptureBatchUiState {
    data object Idle : ScriptureBatchUiState
    data object Loading : ScriptureBatchUiState
    data class Success(val result: ScriptureChapterBatchResult, val fromCache: Boolean) : ScriptureBatchUiState
    data class Error(val message: String) : ScriptureBatchUiState
}

sealed interface CrossRefUiState {
    data object Idle : CrossRefUiState
    data object Loading : CrossRefUiState
    data class Success(val result: CrossRefQuranHadithResult, val fromCache: Boolean) : CrossRefUiState
    data class Error(val message: String) : CrossRefUiState
}

sealed interface ArRaheeqUiState {
    data object Idle : ArRaheeqUiState
    data object Loading : ArRaheeqUiState
    data class Success(val content: ArRaheeqChapterContent, val fromCache: Boolean) : ArRaheeqUiState
    data class Error(val message: String) : ArRaheeqUiState
}

sealed interface StreamUiState {
    data object Idle : StreamUiState
    data object Loading : StreamUiState
    data class Streaming(val text: String) : StreamUiState
    data class Success(val text: String) : StreamUiState
    data class Error(val message: String) : StreamUiState
}

sealed interface DialogueUiState {
    data object Idle : DialogueUiState
    data object Loading : DialogueUiState
    data class Success(val response: DialogueResponse, val originalStatement: String) : DialogueUiState
    data class Error(val message: String) : DialogueUiState
}

data class StartupSyncUiState(
    val progress: Float = 0.02f,
    val percentInt: Int = 2,
    val currentStepIndex: Int = 0, // 0=Core/Cloud, 1=Quran 114, 2=Hadith/Scriptures, 3=Voices/Finish
    val statusTextBn: String = "অফলাইন ডেটাবেজ প্রস্তুত হচ্ছে...",
    val savedItemsCount: Int = 0,
    val isCompleted: Boolean = false,
    val isWaitingForInternet: Boolean = false
)

class AlHaqqViewModel(
    private val appContext: Context,
    private val dao: AlHaqqDao,
    private val firestoreRepo: FirestoreSyncRepository?,
    private val currentUserId: String,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {
    private val aiRepo = AlHaqqAiRepository()
    private val researchAi = TopicResearchAiService()
    private val scholarlySearchAi = ScholarlySearchAiService()
    private val worldScripturesAi = WorldScripturesAiService()
    private val bibleApi = BibleApiRepository()
    private val worldScriptureApi = WorldScriptureApiRepository()
    private val hadithLibraryAi = HadithLibraryAiService()
    private val hadithCdn = HadithCdnRepository()
    private val hadithOfflineStorage = HadithOfflineStorage(appContext)
    private val scriptureOfflineStorage = ScriptureOfflineStorage(appContext)
    private val seerahBookAi = SeerahBookAiService()
    private val quranApi = QuranApiRepository()

    private val syncPrefs by lazy {
        appContext.getSharedPreferences("alhaqq_auto_offline_sync", Context.MODE_PRIVATE)
    }

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    val isCloudSynced: Boolean get() = firestoreRepo != null

    val offlineCachedCount: StateFlow<Int> = dao.observeCachedResearchCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _offlineWarmState = MutableStateFlow<String?>(null)
    val offlineWarmState: StateFlow<String?> = _offlineWarmState.asStateFlow()

    private val _offlineSyncProgress = MutableStateFlow<Float?>(null)
    val offlineSyncProgress: StateFlow<Float?> = _offlineSyncProgress.asStateFlow()

    private val _isFullOfflineReady = MutableStateFlow(true)
    val isFullOfflineReady: StateFlow<Boolean> = _isFullOfflineReady.asStateFlow()

    private val _initialSetupDone = MutableStateFlow(true)
    val initialSetupDone: StateFlow<Boolean> = _initialSetupDone.asStateFlow()

    private val _startupSyncState = MutableStateFlow(
        StartupSyncUiState(
            progress = 1f,
            percentInt = 100,
            currentStepIndex = 3,
            statusTextBn = "আলহামদুলিল্লাহ! সম্পূর্ণ অফলাইন সিস্টেম প্রস্তুত",
            isCompleted = true,
            isWaitingForInternet = false
        )
    )
    val startupSyncState: StateFlow<StartupSyncUiState> = _startupSyncState.asStateFlow()

    private var autoOfflineSyncJob: Job? = null

    override fun onCleared() {
        autoOfflineSyncJob?.cancel()
        networkMonitor.unregister()
        super.onCleared()
    }

    fun retryInitialOfflineSync() {
        startAutoFullOfflineSync(force = false, notifyOnFinish = false)
    }

    fun bypassInitialGateOffline() {
        viewModelScope.launch {
            ensurePrebuiltCatalogSeeded()
            _isFullOfflineReady.value = true
            _initialSetupDone.value = true
        }
    }

    private val _isHadithDownloading = MutableStateFlow(false)
    val isHadithDownloading: StateFlow<Boolean> = _isHadithDownloading.asStateFlow()

    private val _hadithDownloadProgress = MutableStateFlow<Float?>(null)
    val hadithDownloadProgress: StateFlow<Float?> = _hadithDownloadProgress.asStateFlow()

    private val _hadithDownloadStatus = MutableStateFlow<String?>(null)
    val hadithDownloadStatus: StateFlow<String?> = _hadithDownloadStatus.asStateFlow()

    private val _hadithDownloadedCount = MutableStateFlow(0)
    val hadithDownloadedCount: StateFlow<Int> = _hadithDownloadedCount.asStateFlow()

    private val _isScriptureDownloading = MutableStateFlow(false)
    val isScriptureDownloading: StateFlow<Boolean> = _isScriptureDownloading.asStateFlow()

    private val _scriptureDownloadProgress = MutableStateFlow<Float?>(null)
    val scriptureDownloadProgress: StateFlow<Float?> = _scriptureDownloadProgress.asStateFlow()

    private val _scriptureDownloadStatus = MutableStateFlow<String?>(null)
    val scriptureDownloadStatus: StateFlow<String?> = _scriptureDownloadStatus.asStateFlow()

    private val _scriptureDownloadedCount = MutableStateFlow(0)
    val scriptureDownloadedCount: StateFlow<Int> = _scriptureDownloadedCount.asStateFlow()

    private val _scriptureReligionStats = MutableStateFlow<Map<WorldReligion, Pair<Int, Int>>>(emptyMap())
    val scriptureReligionStats: StateFlow<Map<WorldReligion, Pair<Int, Int>>> = _scriptureReligionStats.asStateFlow()

    private val _scriptureBookCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val scriptureBookCounts: StateFlow<Map<String, Int>> = _scriptureBookCounts.asStateFlow()

    private val _selectedBookDownloadedChapters = MutableStateFlow<Set<Int>>(emptySet())
    val selectedBookDownloadedChapters: StateFlow<Set<Int>> = _selectedBookDownloadedChapters.asStateFlow()

    private val _downloadingBookId = MutableStateFlow<String?>(null)
    val downloadingBookId: StateFlow<String?> = _downloadingBookId.asStateFlow()

    private val _singleBookDownloadProgress = MutableStateFlow<Float?>(null)
    val singleBookDownloadProgress: StateFlow<Float?> = _singleBookDownloadProgress.asStateFlow()

    private val _singleBookDownloadStatus = MutableStateFlow<String?>(null)
    val singleBookDownloadStatus: StateFlow<String?> = _singleBookDownloadStatus.asStateFlow()

    fun refreshLocalEntityCounts() {
        viewModelScope.launch(Dispatchers.IO) {
            val hCount = runCatching { hadithOfflineStorage.getDownloadedSectionCount(dao) }.getOrDefault(0)
            val sCount = runCatching { scriptureOfflineStorage.getDownloadedChapterCount(dao) }.getOrDefault(0)
            val bookCounts = runCatching { scriptureOfflineStorage.getDownloadedBookCounts() }.getOrDefault(emptyMap())
            val relStats = runCatching { scriptureOfflineStorage.getReligionDownloadStats() }.getOrDefault(emptyMap())
            val currentBookId = _selectedWorldBook.value?.id
            val chSet = if (currentBookId != null) {
                runCatching { scriptureOfflineStorage.getDownloadedChaptersForBook(currentBookId) }.getOrDefault(emptySet())
            } else emptySet()
            _hadithDownloadedCount.value = hCount
            _scriptureDownloadedCount.value = sCount
            _scriptureBookCounts.value = bookCounts
            _scriptureReligionStats.value = relStats
            if (currentBookId != null) _selectedBookDownloadedChapters.value = chSet
        }
    }

    fun downloadAllHadiths() {
        if (!networkMonitor.checkOnlineNow()) {
            _toastMessage.value = "ডাউনলোড করতে একবার ইন্টারনেট সংযোগ চালু করুন। ইতিমধ্যে সংরক্ষিত সব হাদীস অফলাইনে সচল আছে।"
            return
        }
        if (_isHadithDownloading.value) {
            _toastMessage.value = "হাদীস ডাউনলোড ইতিমধ্যে চলছে..."
            return
        }
        _isHadithDownloading.value = true
        _hadithDownloadProgress.value = 0.02f
        _hadithDownloadStatus.value = "সিহাহ সিত্তাহ ৬টি হাদীস গ্রন্থ ডাউনলোড শুরু হচ্ছে..."
        _toastMessage.value = "সিহাহ সিত্তাহ ৬টি বিশুদ্ধ হাদীস গ্রন্থ ডাউনলোড শুরু হয়েছে..."
        viewModelScope.launch(Dispatchers.IO) {
            var totalSectionsSaved = 0
            try {
                val hadithBookIds = listOf("bukhari", "muslim", "abudawud", "tirmidhi", "nasai", "ibnmajah")
                val totalBooks = hadithBookIds.size
                hadithBookIds.forEachIndexed { idx, bookId ->
                    val book = HadithBooksCatalog.findById(bookId) ?: return@forEachIndexed
                    val baseProgress = idx.toFloat() / totalBooks
                    val nextProgress = (idx + 1).toFloat() / totalBooks
                    _hadithDownloadProgress.value = baseProgress + 0.02f
                    _hadithDownloadStatus.value = "${book.nameBn} (${book.totalHadithCountBn}) সূচী লোড হচ্ছে..."

                    val chKey = "HCHAPTERS_$bookId"
                    var chJson = dao.getCachedResearch(chKey)
                    if (chJson.isNullOrBlank()) {
                        chJson = hadithCdn.fetchAllChaptersJson(bookId)
                        if (!chJson.isNullOrBlank()) {
                            dao.putCachedResearch(CachedResearchEntity(chKey, chJson))
                        }
                    }
                    val chapters = if (!chJson.isNullOrBlank()) {
                        HadithJsonCodec.parseChaptersJson(chJson)
                    } else emptyList()
                    val targetChapters = chapters.ifEmpty { book.chapters }
                    val expectedSecs = targetChapters.map { it.number }.distinct()
                    val chTitleMap = targetChapters.associate { it.number to it.titleBn }

                    val missingBeforeBulk = expectedSecs.filter { !hadithOfflineStorage.hasSection(bookId, it) }
                    if (missingBeforeBulk.size > 3) {
                        _hadithDownloadStatus.value = "${book.nameBn} সম্পূর্ণ ডাউনলোড হচ্ছে..."
                        val bulkMap = hadithCdn.fetchEntireBookSectionsMap(book, targetChapters)
                        bulkMap.forEach { (secNo, json) ->
                            if (json.isNotBlank()) {
                                val saved = hadithOfflineStorage.saveSection(bookId, secNo, json, dao)
                                if (saved) totalSectionsSaved++
                            }
                        }
                    }

                    // Verify every single section on disk & fetch any missing ones in safe batches of 4
                    val stillMissing = expectedSecs.filter { !hadithOfflineStorage.hasSection(bookId, it) }
                    if (stillMissing.isNotEmpty()) {
                        var doneCount = expectedSecs.size - stillMissing.size
                        for (secBatch in stillMissing.chunked(4)) {
                            if (!networkMonitor.checkOnlineNow()) break
                            _hadithDownloadStatus.value = "${book.nameBn}: $doneCount/${expectedSecs.size} অধ্যায় সেভ হচ্ছে..."
                            val fetched = coroutineScope {
                                secBatch.map { sec ->
                                    async(Dispatchers.IO) {
                                        sec to hadithCdn.fetchSectionHadithsJson(
                                            book,
                                            sec,
                                            chTitleMap[sec] ?: "অধ্যায় $sec"
                                        )
                                    }
                                }.awaitAll()
                            }
                            fetched.forEach { (sec, json) ->
                                if (!json.isNullOrBlank()) {
                                    if (hadithOfflineStorage.saveSection(bookId, sec, json, dao)) {
                                        totalSectionsSaved++
                                        doneCount++
                                    }
                                }
                            }
                            val frac = doneCount.toFloat() / expectedSecs.size.coerceAtLeast(1)
                            _hadithDownloadProgress.value = baseProgress + (nextProgress - baseProgress) * frac
                        }
                    }

                    val bookSavedNow = expectedSecs.count { hadithOfflineStorage.hasSection(bookId, it) }
                    _hadithDownloadProgress.value = nextProgress
                    _hadithDownloadStatus.value = "${book.nameBn}: $bookSavedNow/${expectedSecs.size} অধ্যায় সেভ হয়েছে ✓"
                    _hadithDownloadedCount.value = hadithOfflineStorage.getDownloadedSectionCount(dao)
                }

                val finalCount = hadithOfflineStorage.getDownloadedSectionCount(dao)
                _hadithDownloadedCount.value = finalCount
                if (finalCount >= 250) {
                    _hadithDownloadStatus.value = "সকল হাদীস সফলভাবে সংরক্ষিত ($finalCount অধ্যায়) ✓"
                    _toastMessage.value = "আলহামদুলিল্লাহ! সিহাহ সিত্তাহর ${finalCount}টি অধ্যায় অফলাইনে সংরক্ষিত হয়েছে। এখন যেকোনো হাদীস নম্বর অফলাইনে সার্চ করুন।"
                } else if (finalCount > 0 || totalSectionsSaved > 0) {
                    _hadithDownloadStatus.value = "${finalCount}টি অধ্যায় সংরক্ষিত হয়েছে — বাকিগুলোর জন্য আবার চেষ্টা করুন"
                    _toastMessage.value = "${finalCount}টি হাদীস অধ্যায় অফলাইনে সেভ হয়েছে। সম্পূর্ণ করতে ভালো নেটে আবার ১-ক্লিক ডাউনলোড চাপুন।"
                } else {
                    _hadithDownloadStatus.value = "ডাউনলোড হয়নি — ইন্টারনেট সংযোগ যাচাই করুন"
                    _toastMessage.value = "হাদীস ডাউনলোড করা যায়নি। ইন্টারনেট সংযোগ চেক করে আবার চেষ্টা করুন।"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Hadith bulk download error: ${e.message}", e)
                _toastMessage.value = "কিছু হাদীস ডাউনলোডে সংযোগ ত্রুটি হয়েছে; সংরক্ষিত অংশ অফলাইনে সচল আছে।"
            } finally {
                _isHadithDownloading.value = false
                _hadithDownloadProgress.value = null
                refreshLocalEntityCounts()
            }
        }
    }

    fun downloadAllWorldScriptures() {
        if (!networkMonitor.checkOnlineNow()) {
            _toastMessage.value = "ডাউনলোড করতে একবার ইন্টারনেট সংযোগ চালু করুন। ইতিমধ্যে সংরক্ষিত সব ধর্মগ্রন্থ অফলাইনে সচল আছে।"
            return
        }
        if (_isScriptureDownloading.value) {
            _toastMessage.value = "বিশ্ব ধর্মগ্রন্থ ডাউনলোড ইতিমধ্যে চলছে..."
            return
        }
        _isScriptureDownloading.value = true
        _scriptureDownloadProgress.value = 0.02f
        _scriptureDownloadStatus.value = "সম্পূর্ণ ধর্মগ্রন্থ দ্রুত ডাউনলোড শুরু হচ্ছে..."
        _toastMessage.value = "সকল বিশ্ব ধর্মগ্রন্থ (বাইবেল, তাওরাত, গীতা, ধম্মপদ ও অন্যান্য) দ্রুত ডাউনলোড শুরু হয়েছে..."
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Step 1: Save all instant local books (Hindu/Buddhist/Jain/Zoroastrian/Eastern) to safe file storage
                val localBooksAndChapters = mutableListOf<Pair<WorldScriptureBook, ScriptureChapter>>()
                val nonBibleApiTasks = mutableListOf<Pair<WorldScriptureBook, ScriptureChapter>>()

                WorldScripturesCatalog.books.forEach { book ->
                    val isBible = BibleBooksCatalog.isBibleBook(book.id)
                    if (isBible) return@forEach // Handled by ultra-fast 2-request bulk Bible downloader below!
                    val isCoreApi = worldScriptureApi.isCoreBulkApiBook(book.id)
                    book.chapters.forEach { ch ->
                        if (isCoreApi && worldScriptureApi.supportsDirectApi(book.id, ch)) {
                            nonBibleApiTasks.add(book to ch)
                        } else if (!worldScriptureApi.supportsDirectApi(book.id, ch) &&
                            !scriptureOfflineStorage.hasChapter(book.id, ch.number)
                        ) {
                            localBooksAndChapters.add(book to ch)
                        }
                    }
                }

                var newlySaved = 0
                if (localBooksAndChapters.isNotEmpty()) {
                    _scriptureDownloadStatus.value = "স্থানীয় ধর্মগ্রন্থ (${localBooksAndChapters.size} অধ্যায়) সাজিয়ে সেভ হচ্ছে..."
                    localBooksAndChapters.forEach { (book, ch) ->
                        val fallback = LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, ch)
                        val enriched = ScriptureVerseFormatter.enrichBatchForOfflineSave(book, ch, fallback)
                        val json = WorldScripturesJsonCodec.serializeBatch(enriched)
                        if (scriptureOfflineStorage.saveChapter(book.id, ch.number, json)) {
                            newlySaved++
                        }
                    }
                    _scriptureDownloadedCount.value = scriptureOfflineStorage.getDownloadedChapterCount(dao)
                    _scriptureDownloadProgress.value = 0.06f
                }

                // Step 2: Check if all 66 Bible books / 1,189 chapters AND Bengali text are saved;
                // if either is missing, download ALL 1,189 chapters in English + Bengali in just 2 CDN requests!
                val savedBibleCountBefore = BibleBooksCatalog.books.sumOf { book ->
                    book.chapters.count { scriptureOfflineStorage.hasChapter(book.id, it.number) }
                }
                val hasBibleBengali = scriptureOfflineStorage.getFlag("bible_bn_complete") ||
                    scriptureOfflineStorage.hasChapterWithBengali("bible_genesis", 1)
                var bibleBnOk = hasBibleBengali
                if (savedBibleCountBefore < 1150 || !hasBibleBengali) {
                    _scriptureDownloadStatus.value = "সম্পূর্ণ বাইবেল ও তাওরাত (৬৬ পুস্তক • ১,১৮৯ অধ্যায় বাংলা+ইংরেজি) ডাউনলোড হচ্ছে..."
                    val bulkRes = bibleApi.fetchAndSaveEntireBibleBulk(
                        context = appContext,
                        storage = scriptureOfflineStorage,
                        dao = dao
                    ) { savedBooks, totalBooks, bookNameBn, savedChapters ->
                        val frac = 0.06f + 0.44f * (savedBooks.toFloat() / totalBooks.coerceAtLeast(1))
                        _scriptureDownloadProgress.value = frac
                        _scriptureDownloadStatus.value =
                            "বাইবেল ও তাওরাত: $savedBooks/$totalBooks পুস্তক • $savedChapters অধ্যায় ($bookNameBn)"
                        if (savedBooks % 4 == 0 || savedBooks == totalBooks) {
                            _scriptureDownloadedCount.value = savedChapters + newlySaved
                        }
                    }
                    newlySaved += bulkRes.savedChapters
                    bibleBnOk = bulkRes.bnOk || hasBibleBengali
                }
                _scriptureDownloadedCount.value = scriptureOfflineStorage.getDownloadedChapterCount(dao)
                _scriptureDownloadProgress.value = 0.52f

                // Step 3: Ultra-fast 2-request bulk Bhagavad Gita (ALL 18 chapters / 701 shlokas in ~1s!)
                val gitaSavedBefore = scriptureOfflineStorage.getDownloadedBookChapterCount("bhagavad_gita")
                if (gitaSavedBefore < 18) {
                    _scriptureDownloadStatus.value = "ভগবদ্গীতা (সম্পূর্ণ ১৮ অধ্যায় • ৭০১ শ্লোক) ডাউনলোড হচ্ছে..."
                    val gitaBulk = worldScriptureApi.fetchAndSaveEntireGitaBulk(scriptureOfflineStorage) { done, total ->
                        _scriptureDownloadProgress.value = 0.52f + 0.06f * (done.toFloat() / total.coerceAtLeast(1))
                        _scriptureDownloadStatus.value = "ভগবদ্গীতা: $done/$total অধ্যায় সংরক্ষিত"
                    }
                    newlySaved += gitaBulk
                }
                _scriptureDownloadProgress.value = 0.58f

                // Step 4: Download ALL core canonical scriptures directly from open APIs
                // (Rigveda 10 Mandalas, Samaveda, Yajurveda, Atharvaveda, 11 Principal Upanishads,
                //  Dhammapada 26 Vaggas, Khuddakapatha 9, Udana 80, Itivuttaka 112, Sutta Nipata 5 Vaggas,
                //  Digha Nikaya 34, Pirkei Avot 6, Sikh Nitnem + Sukhmani 35 Angs, Tao Te Ching 81 ch).
                // Use hasRealApiChapter so old 1-verse stub chapters automatically upgrade to full text!
                val missingNonBibleApi = nonBibleApiTasks.filter { (book, ch) ->
                    !scriptureOfflineStorage.hasRealApiChapter(book.id, ch.number)
                }
                if (missingNonBibleApi.isNotEmpty()) {
                    val hostSemaphores = mapOf(
                        "sefaria" to kotlinx.coroutines.sync.Semaphore(4),
                        "suttacentral" to kotlinx.coroutines.sync.Semaphore(3),
                        "sikh" to kotlinx.coroutines.sync.Semaphore(4),
                        "vedic" to kotlinx.coroutines.sync.Semaphore(3),
                        "tao" to kotlinx.coroutines.sync.Semaphore(2),
                        "gita" to kotlinx.coroutines.sync.Semaphore(2)
                    )
                    val globalSem = kotlinx.coroutines.sync.Semaphore(6)
                    val totalApi = missingNonBibleApi.size
                    val doneApi = java.util.concurrent.atomic.AtomicInteger(0)
                    val savedApi = java.util.concurrent.atomic.AtomicInteger(0)

                    val ordered = missingNonBibleApi.sortedBy { (book, ch) ->
                        val priority = when (book.id) {
                            "dhammapada" -> 0
                            "j_pirkei_avot" -> 1
                            "rigveda" -> 2
                            "bhagavad_gita" -> 3
                            "khuddakapatha", "udana", "itivuttaka", "sutta_nipata", "digha_nikaya" -> 4
                            "japji_sahib", "rehras_sohila", "anand_sahib", "sukhmani_sahib" -> 5
                            "samaveda", "yajurveda", "atharvaveda" -> 6
                            "tao_te_ching" -> 7
                            else -> 8
                        }
                        priority * 1000 + ch.number
                    }

                    coroutineScope {
                        ordered.map { (book, ch) ->
                            async(Dispatchers.IO) {
                                val bucket = when {
                                    book.id == "bhagavad_gita" -> "gita"
                                    book.religion == WorldReligion.BUDDHISM -> "suttacentral"
                                    ch.refRangeNote.contains("অঙ্গ") -> "sikh"
                                    book.id == "tao_te_ching" -> "tao"
                                    book.religion == WorldReligion.HINDUISM -> "vedic"
                                    else -> "sefaria"
                                }
                                globalSem.acquire()
                                val hostSem = hostSemaphores[bucket]
                                hostSem?.acquire()
                                try {
                                    val json = worldScriptureApi.fetchFullChapterVersesJson(book, ch)
                                    if (!json.isNullOrBlank()) {
                                        val parsed = WorldScripturesJsonCodec.parseBatch(json)
                                        val toSave = if (parsed.verses.isNotEmpty()) {
                                            WorldScripturesJsonCodec.serializeBatch(
                                                ScriptureVerseFormatter.enrichBatchForOfflineSave(book, ch, parsed)
                                            )
                                        } else json
                                        if (scriptureOfflineStorage.saveChapter(book.id, ch.number, toSave)) {
                                            savedApi.incrementAndGet()
                                        }
                                    }
                                } catch (e: Throwable) {
                                    Log.w(TAG, "Non-Bible scripture skipped ${book.id} ${ch.number}: ${e.message}")
                                } finally {
                                    val d = doneApi.incrementAndGet()
                                    if (d % 2 == 0 || d == totalApi) {
                                        val frac = 0.58f + 0.41f * (d.toFloat() / totalApi.coerceAtLeast(1))
                                        _scriptureDownloadProgress.value = frac
                                        _scriptureDownloadStatus.value =
                                            "বেদ, উপনিষদ, ত্রিপিটক, শিখ ও তাও: $d/$totalApi (${book.nameBn})"
                                    }
                                    hostSem?.release()
                                    globalSem.release()
                                }
                            }
                        }.awaitAll()
                    }
                    newlySaved += savedApi.get()
                }

                val finalSavedTotal = scriptureOfflineStorage.getDownloadedChapterCount(dao)
                val finalRelStats = scriptureOfflineStorage.getReligionDownloadStats()
                val finalBookCounts = scriptureOfflineStorage.getDownloadedBookCounts()
                _scriptureDownloadedCount.value = finalSavedTotal
                _scriptureReligionStats.value = finalRelStats
                _scriptureBookCounts.value = finalBookCounts

                val incompleteReligions = finalRelStats.entries
                    .filter { (_, pair) -> pair.second > 0 && pair.first < pair.second }
                    .map { it.key.shortBn }

                if (finalSavedTotal >= 1150 && incompleteReligions.isEmpty() && bibleBnOk) {
                    _scriptureDownloadProgress.value = 1f
                    _scriptureDownloadStatus.value = "সকল ধর্মগ্রন্থ সম্পূর্ণ সংরক্ষিত (${finalSavedTotal} অধ্যায়) ✓"
                    _toastMessage.value = "আলহামদুলিল্লাহ! সকল ধর্মের ${finalSavedTotal}টি অধ্যায় অফলাইনে সংরক্ষিত হয়েছে — প্রতিটি আয়াতের পাশে কুরআন-হাদীস তুলনা সচল।"
                } else if (finalSavedTotal >= 1150) {
                    val missLabel = if (incompleteReligions.isNotEmpty()) incompleteReligions.joinToString(", ") else "বাংলা অনুবাদ"
                    _scriptureDownloadProgress.value = 0.94f
                    _scriptureDownloadStatus.value = "${finalSavedTotal}টি অধ্যায় সংরক্ষিত • বাকি: $missLabel"
                    _toastMessage.value = "${finalSavedTotal}টি অধ্যায় সংরক্ষিত হয়েছে। বাকি অংশ ($missLabel) পূর্ণ করতে আবার ডাউনলোড ট্যাপ করুন।"
                } else {
                    _scriptureDownloadProgress.value = (finalSavedTotal.toFloat() / 1500f).coerceIn(0.05f, 0.9f)
                    _scriptureDownloadStatus.value = "${finalSavedTotal}টি অধ্যায় সংরক্ষিত — সম্পূর্ণ করতে আবার ট্যাপ করুন"
                    _toastMessage.value = "${finalSavedTotal}টি অধ্যায় সংরক্ষিত হয়েছে। ইন্টারনেট সংযোগ চেক করে সম্পূর্ণ করতে আবার ডাউনলোড ট্যাপ করুন।"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Scripture bulk download error: ${e.message}", e)
                _toastMessage.value = "কিছু ধর্মগ্রন্থ ডাউনলোডে সংযোগ ত্রুটি হয়েছে; সংরক্ষিত অংশ অফলাইনে সচল আছে।"
            } finally {
                _isScriptureDownloading.value = false
                _scriptureDownloadProgress.value = null
                refreshLocalEntityCounts()
            }
        }
    }

    /**
     * Downloads 100% of chapters/Angs/suttas for ONE selected scripture book (ideal for
     * massive canonical books like Guru Granth Sahib 1,430 Angs, Majjhima Nikaya 152 suttas,
     * Valmiki Ramayana 7 Kandas, Mahabharata 18 Parvas, Rigveda 10 Mandalas, Tao Te Ching 81 ch).
     */
    fun downloadSingleScriptureBook(book: WorldScriptureBook) {
        if (!networkMonitor.checkOnlineNow()) {
            _toastMessage.value = "এই সম্পূর্ণ গ্রন্থ ডাউনলোড করতে ইন্টারনেট সংযোগ চালু করুন।"
            return
        }
        if (_downloadingBookId.value != null) {
            _toastMessage.value = "ইতিমধ্যে একটি গ্রন্থ ডাউনলোড হচ্ছে, একটু অপেক্ষা করুন..."
            return
        }
        _downloadingBookId.value = book.id
        _singleBookDownloadProgress.value = 0.02f
        _singleBookDownloadStatus.value = "${book.nameBn} — সম্পূর্ণ অধ্যায়গুলো ডাউনলোড শুরু হচ্ছে..."
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val isBible = BibleBooksCatalog.isBibleBook(book.id)
                if (isBible) {
                    bibleApi.fetchAndSaveEntireBibleBulk(appContext, scriptureOfflineStorage, dao) { done, total, name, _ ->
                        _singleBookDownloadProgress.value = done.toFloat() / total.coerceAtLeast(1)
                        _singleBookDownloadStatus.value = "সম্পূর্ণ বাইবেল ও তাওরাত: $done/$total ($name)"
                    }
                    refreshLocalEntityCounts()
                    _toastMessage.value = "সম্পূর্ণ বাইবেল ও তাওরাত অফলাইনে সংরক্ষিত হয়েছে ✓"
                    return@launch
                }
                if (book.id == "bhagavad_gita") {
                    worldScriptureApi.fetchAndSaveEntireGitaBulk(scriptureOfflineStorage) { done, total ->
                        _singleBookDownloadProgress.value = done.toFloat() / total.coerceAtLeast(1)
                        _singleBookDownloadStatus.value = "ভগবদ্গীতা: $done/$total অধ্যায় সংরক্ষিত"
                    }
                    refreshLocalEntityCounts()
                    _toastMessage.value = "শ্রীমদ্ভগবদ্গীতা (১৮ অধ্যায় • ৭০১ শ্লোক) অফলাইনে সংরক্ষিত হয়েছে ✓"
                    return@launch
                }

                val pending = book.chapters.filter { ch ->
                    val supportsApi = worldScriptureApi.supportsDirectApi(book.id, ch)
                    if (supportsApi) !scriptureOfflineStorage.hasRealApiChapter(book.id, ch.number)
                    else !scriptureOfflineStorage.hasChapter(book.id, ch.number)
                }
                if (pending.isEmpty()) {
                    _singleBookDownloadProgress.value = 1f
                    _singleBookDownloadStatus.value = "এই গ্রন্থের সব অধ্যায় ইতিমধ্যে অফলাইনে সংরক্ষিত ✓"
                    _toastMessage.value = "${book.nameBn}-এর সব অধ্যায় ইতিমধ্যে সংরক্ষিত আছে।"
                    return@launch
                }

                val total = pending.size
                val doneCount = java.util.concurrent.atomic.AtomicInteger(0)
                val savedCount = java.util.concurrent.atomic.AtomicInteger(0)
                val sem = kotlinx.coroutines.sync.Semaphore(if (book.religion == WorldReligion.BUDDHISM) 3 else 4)

                coroutineScope {
                    pending.map { ch ->
                        async(Dispatchers.IO) {
                            sem.acquire()
                            try {
                                val apiJson = if (worldScriptureApi.supportsDirectApi(book.id, ch)) {
                                    worldScriptureApi.fetchFullChapterVersesJson(book, ch)
                                } else null

                                val toSave = if (!apiJson.isNullOrBlank()) {
                                    val parsed = WorldScripturesJsonCodec.parseBatch(apiJson)
                                    if (parsed.verses.isNotEmpty()) {
                                        WorldScripturesJsonCodec.serializeBatch(
                                            ScriptureVerseFormatter.enrichBatchForOfflineSave(book, ch, parsed)
                                        )
                                    } else apiJson
                                } else if (!worldScriptureApi.supportsDirectApi(book.id, ch)) {
                                    val fallback = LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, ch)
                                    WorldScripturesJsonCodec.serializeBatch(
                                        ScriptureVerseFormatter.enrichBatchForOfflineSave(book, ch, fallback)
                                    )
                                } else null

                                if (!toSave.isNullOrBlank() && scriptureOfflineStorage.saveChapter(book.id, ch.number, toSave)) {
                                    savedCount.incrementAndGet()
                                }
                            } catch (e: Throwable) {
                                Log.w(TAG, "Single book download error ${book.id} ch ${ch.number}: ${e.message}")
                            } finally {
                                val d = doneCount.incrementAndGet()
                                _singleBookDownloadProgress.value = d.toFloat() / total.coerceAtLeast(1)
                                _singleBookDownloadStatus.value =
                                    "${book.nameBn.substringBefore(" (")}: $d/$total (সফল: ${savedCount.get()})"
                                if (d % 5 == 0 || d == total) {
                                    val updatedSet = runCatching {
                                        scriptureOfflineStorage.getDownloadedChaptersForBook(book.id)
                                    }.getOrDefault(emptySet())
                                    if (_selectedWorldBook.value?.id == book.id) {
                                        _selectedBookDownloadedChapters.value = updatedSet
                                    }
                                }
                                sem.release()
                            }
                        }
                    }.awaitAll()
                }
                val finalSaved = savedCount.get()
                if (finalSaved > 0) {
                    _toastMessage.value = "${book.nameBn}: $finalSaved/$total টি অধ্যায় অফলাইনে সংরক্ষিত হয়েছে ✓"
                } else {
                    _toastMessage.value = "সার্ভার থেকে অধ্যায়গুলো পাওয়া যায়নি। ইন্টারনেট সংযোগ চেক করে আবার চেষ্টা করুন।"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Single book download failed: ${e.message}", e)
                _toastMessage.value = "ডাউনলোডে সমস্যা হয়েছে; সংরক্ষিত অংশ অফলাইনে সচল আছে।"
            } finally {
                _downloadingBookId.value = null
                _singleBookDownloadProgress.value = null
                _singleBookDownloadStatus.value = null
                refreshLocalEntityCounts()
            }
        }
    }

    fun downloadEssentialOfflineBundle() {
        if (!networkMonitor.checkOnlineNow()) {
            _toastMessage.value = "অটো-সেভ বা আপডেট সম্পূর্ণ করতে একবার ইন্টারনেট সংযোগ চালু করুন। ইতিমধ্যে সংরক্ষিত সব কন্টেন্ট অফলাইনে সচল আছে।"
            return
        }
        if (autoOfflineSyncJob?.isActive == true) {
            _toastMessage.value = "অফলাইন ডেটা ডাউনলোড ইতিমধ্যে ব্যাকগ্রাউন্ডে চলছে..."
            return
        }
        _toastMessage.value = "সম্পূর্ণ কুরআন, হাদীস ও ধর্মগ্রন্থ ডাউনলোড শুরু হয়েছে..."
        startAutoFullOfflineSync(force = true, notifyOnFinish = true)
    }

    private fun updateSyncTelemetry(
        progress: Float,
        stepIndex: Int,
        statusBn: String,
        savedCount: Int,
        completed: Boolean = false,
        waitingInternet: Boolean = false
    ) {
        val clamped = progress.coerceIn(0.02f, 1f)
        _offlineWarmState.value = if (completed) null else statusBn
        _offlineSyncProgress.value = if (completed) null else clamped
        _startupSyncState.value = StartupSyncUiState(
            progress = clamped,
            percentInt = (clamped * 100f).toInt().coerceIn(2, 100),
            currentStepIndex = stepIndex,
            statusTextBn = statusBn,
            savedItemsCount = savedCount,
            isCompleted = completed,
            isWaitingForInternet = waitingInternet
        )
    }

    private fun collectAllCartoonBeatsInPriorityOrder() =
        (SeerahCartoonDataset.scenes.take(3).flatMap { it.beats } +
            ProphetCartoonDataset.scenes.take(2).flatMap { it.beats } +
            SahabaCartoonDataset.scenes.take(1).flatMap { it.beats } +
            KidsAdabCartoonDataset.scenes.take(2).flatMap { it.beats } +
            SeerahCartoonDataset.scenes.drop(3).flatMap { it.beats } +
            ProphetCartoonDataset.scenes.drop(2).flatMap { it.beats } +
            SahabaCartoonDataset.scenes.drop(1).flatMap { it.beats } +
            KidsAdabCartoonDataset.scenes.drop(2).flatMap { it.beats })
            .distinctBy { "${it.id}_${it.narratorTextBn.hashCode()}" }

    private fun startAutoFullOfflineSync(force: Boolean = false, notifyOnFinish: Boolean = false) {
        if (autoOfflineSyncJob?.isActive == true) return
        val alreadyVersionDone = syncPrefs.getInt("full_sync_version", 0) >= FULL_SYNC_VERSION
        if (!force && alreadyVersionDone) {
            _isFullOfflineReady.value = true
            _initialSetupDone.value = true
            return
        }
        if (!networkMonitor.checkOnlineNow()) {
            viewModelScope.launch {
                ensurePrebuiltCatalogSeeded()
                val localCount = dao.getCachedKeysWithPrefix("%").size
                _startupSyncState.update {
                    it.copy(
                        isWaitingForInternet = true,
                        savedItemsCount = localCount,
                        statusTextBn = "প্রথমবার অ্যাপ লোড করতে ইন্টারনেট সংযোগ চালু করুন — নেট পেলেই সব কিছু স্বয়ংক্রিয়ভাবে সেভ হবে"
                    )
                }
            }
            return
        }

        autoOfflineSyncJob = viewModelScope.launch {
            var newlySaved = 0
            try {
                // Step 0: Prebuilt knowledge + Full Firestore cloud research + Surah list
                updateSyncTelemetry(
                    progress = 0.03f,
                    stepIndex = 0,
                    statusBn = "মৌলিক জ্ঞান, তুলনামূলক ধর্ম ও ক্লাউড ডেটাবেজ লোড হচ্ছে...",
                    savedCount = newlySaved
                )
                ensurePrebuiltCatalogSeeded()

                if (firestoreRepo != null) {
                    val cloudDocs = withTimeoutOrNull(30_000L) {
                        firestoreRepo.fetchAllResearchCache().getOrNull()
                    }.orEmpty()
                    cloudDocs.forEach { doc ->
                        if (doc.cacheKey.isNotBlank() && doc.payload.isNotBlank()) {
                            if (dao.getCachedResearch(doc.cacheKey).isNullOrBlank()) {
                                dao.putCachedResearch(CachedResearchEntity(doc.cacheKey, doc.payload))
                                newlySaved++
                            }
                        }
                    }
                }

                if (!networkMonitor.checkOnlineNow()) {
                    _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                    return@launch
                }

                if (dao.getCachedResearch("QURAN_SURAH_LIST").isNullOrBlank()) {
                    updateSyncTelemetry(
                        progress = 0.06f,
                        stepIndex = 0,
                        statusBn = "কুরআনের ১১৪ সূরার পূর্ণ সূচি সংরক্ষণ হচ্ছে...",
                        savedCount = newlySaved
                    )
                    quranApi.fetchAllSurahsJson()?.let { json ->
                        dao.putCachedResearch(CachedResearchEntity("QURAN_SURAH_LIST", json))
                        newlySaved++
                    }
                }

                // Step 1: ALL 114 Quran Surahs (retry any failed batches) + Starter Tilawat MP3s
                val orderedSurahs = (listOf(1, 18, 36, 55, 56, 67) + (78..114).toList() + (1..114).toList()).distinct()
                repeat(2) { pass ->
                    val existingSurahKeys = dao.getCachedKeysWithPrefix("QURAN_SURAH_%")
                        .filter { it != "QURAN_SURAH_LIST" }
                        .toHashSet()
                    val missingSurahs = orderedSurahs.filter { "QURAN_SURAH_$it" !in existingSurahKeys }
                    if (missingSurahs.isEmpty()) return@repeat

                    val totalSurahs = orderedSurahs.size
                    var completedSurahs = totalSurahs - missingSurahs.size
                    for (batch in missingSurahs.chunked(8)) {
                        if (!networkMonitor.checkOnlineNow()) {
                            _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                            return@launch
                        }
                        val firstSurahName = surahNameBn(batch.first())
                        updateSyncTelemetry(
                            progress = 0.08f + 0.28f * (completedSurahs.toFloat() / totalSurahs),
                            stepIndex = 1,
                            statusBn = "কুরআন সংরক্ষণ হচ্ছে${if (pass > 0) " (পুনঃযাচাই)" else ""}: সূরা $firstSurahName ($completedSurahs/১১৪)...",
                            savedCount = newlySaved
                        )
                        val fetchedBatch = coroutineScope {
                            batch.map { surahNo ->
                                async(Dispatchers.IO) {
                                    surahNo to quranApi.fetchSurahWithTranslationAndAudioJson(surahNo)
                                }
                            }.awaitAll()
                        }
                        fetchedBatch.forEach { (surahNo, json) ->
                            if (!json.isNullOrBlank()) {
                                dao.putCachedResearch(CachedResearchEntity("QURAN_SURAH_$surahNo", json))
                                newlySaved++
                            }
                        }
                        completedSurahs += batch.size
                        updateSyncTelemetry(
                            progress = 0.08f + 0.28f * (completedSurahs.toFloat() / totalSurahs),
                            stepIndex = 1,
                            statusBn = "কুরআন সংরক্ষিত: $completedSurahs / ১১৪ সূরা",
                            savedCount = newlySaved
                        )
                    }
                }

                // Download Starter Quran Qari MP3 Tilawat (Surah Al-Fatiha, Juz Amma & priority Surahs)
                if (networkMonitor.checkOnlineNow()) {
                    val starterAudioSurahs = listOf(1, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114)
                    starterAudioSurahs.forEachIndexed { idx, surahNo ->
                        if (!networkMonitor.checkOnlineNow()) {
                            _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                            return@launch
                        }
                        QuranOfflineAudioCache.preCacheSurahFromDao(appContext, dao, surahNo)
                        val frac = (idx + 1).toFloat() / starterAudioSurahs.size
                        updateSyncTelemetry(
                            progress = 0.36f + 0.06f * frac,
                            stepIndex = 1,
                            statusBn = "কুরআন তিলাওয়াত অডিও সেভ: সূরা ${surahNameBn(surahNo)}",
                            savedCount = newlySaved
                        )
                    }
                }

                // Step 2: ALL 6 Sihah Sittah Hadith Books COMPLETELY (every chapter & every hadith) + Key Scriptures
                val hadithBookIds = listOf("bukhari", "muslim", "abudawud", "tirmidhi", "nasai", "ibnmajah")
                val chaptersByBook = LinkedHashMap<String, List<HadithChapter>>(hadithBookIds.size)

                updateSyncTelemetry(
                    progress = 0.43f,
                    stepIndex = 2,
                    statusBn = "সিহাহ সিত্তাহ ৬টি হাদীস গ্রন্থের পূর্ণ অধ্যায়-সূচি নামানো হচ্ছে...",
                    savedCount = newlySaved
                )
                for (bookId in hadithBookIds) {
                    if (!networkMonitor.checkOnlineNow()) {
                        _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                        return@launch
                    }
                    val book = HadithBooksCatalog.findById(bookId) ?: continue
                    val chKey = "HCHAPTERS_$bookId"
                    var chaptersJson = dao.getCachedResearch(chKey)
                    if (chaptersJson.isNullOrBlank()) {
                        chaptersJson = hadithCdn.fetchAllChaptersJson(bookId)
                        if (!chaptersJson.isNullOrBlank()) {
                            dao.putCachedResearch(CachedResearchEntity(chKey, chaptersJson))
                            newlySaved++
                        }
                    }
                    val parsedChapters = if (!chaptersJson.isNullOrBlank()) {
                        HadithJsonCodec.parseChaptersJson(chaptersJson)
                    } else emptyList()
                    chaptersByBook[bookId] = parsedChapters.ifEmpty { book.chapters }
                }

                val existingHadithKeys = hadithOfflineStorage.getDownloadedSectionKeys(dao).toHashSet()
                val totalHadithBooks = hadithBookIds.size
                hadithBookIds.forEachIndexed { bookIdx, bookId ->
                    if (!networkMonitor.checkOnlineNow()) {
                        _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                        return@launch
                    }
                    val book = HadithBooksCatalog.findById(bookId) ?: return@forEachIndexed
                    val chapters = chaptersByBook[bookId].orEmpty()
                    val expectedSecs = chapters.map { it.number }.distinct()
                    val missingSecs = expectedSecs.filter { "HCDN_${bookId}_$it" !in existingHadithKeys }

                    val baseBookProgress = 0.45f + 0.25f * (bookIdx.toFloat() / totalHadithBooks)
                    if (missingSecs.size > 2) {
                        // Bulk download entire Arabic + Bengali book sequentially for low peak RAM
                        updateSyncTelemetry(
                            progress = baseBookProgress,
                            stepIndex = 2,
                            statusBn = "সম্পূর্ণ ${book.nameBn} (${book.totalHadithCountBn}) সেভ হচ্ছে...",
                            savedCount = newlySaved
                        )
                        val bulkMap = hadithCdn.fetchEntireBookSectionsMap(book, chapters)
                        bulkMap.forEach { (secNo, json) ->
                            val key = "HCDN_${bookId}_$secNo"
                            if (json.isNotBlank() && !hadithOfflineStorage.hasSection(bookId, secNo)) {
                                if (hadithOfflineStorage.saveSection(bookId, secNo, json, dao)) {
                                    existingHadithKeys.add(key)
                                    newlySaved++
                                }
                            }
                        }
                    }

                    // Verify any still-missing chapters for this book & fetch individually in 4-way parallel batches
                    val stillMissing = expectedSecs.filter { !hadithOfflineStorage.hasSection(bookId, it) }
                    if (stillMissing.isNotEmpty()) {
                        val chTitleMap = chapters.associate { it.number to it.titleBn }
                        for (secBatch in stillMissing.chunked(4)) {
                            if (!networkMonitor.checkOnlineNow()) {
                                _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                                return@launch
                            }
                            updateSyncTelemetry(
                                progress = baseBookProgress + 0.02f,
                                stepIndex = 2,
                                statusBn = "${book.nameBn} অধ্যায় যাচাই ও সেভ (${secBatch.first()}–${secBatch.last()})...",
                                savedCount = newlySaved
                            )
                            val fetched = coroutineScope {
                                secBatch.map { sec ->
                                    async(Dispatchers.IO) {
                                        sec to hadithCdn.fetchSectionHadithsJson(
                                            book,
                                            sec,
                                            chTitleMap[sec] ?: "অধ্যায় $sec"
                                        )
                                    }
                                }.awaitAll()
                            }
                            fetched.forEach { (sec, json) ->
                                if (!json.isNullOrBlank()) {
                                    val key = "HCDN_${bookId}_$sec"
                                    if (hadithOfflineStorage.saveSection(bookId, sec, json, dao)) {
                                        existingHadithKeys.add(key)
                                        newlySaved++
                                    }
                                }
                            }
                        }
                    }

                    updateSyncTelemetry(
                        progress = 0.45f + 0.25f * ((bookIdx + 1).toFloat() / totalHadithBooks),
                        stepIndex = 2,
                        statusBn = "${book.nameBn} সম্পূর্ণ অফলাইনে সংরক্ষিত ✓",
                        savedCount = newlySaved
                    )
                }

                // World Scriptures Core Canonical Chapters
                val scripturePreviewTargets = listOf(
                    "bible_genesis" to 1,
                    "bible_deuteronomy" to 6,
                    "bible_deuteronomy" to 18,
                    "bible_psalms" to 23,
                    "bible_isaiah" to 42,
                    "bible_isaiah" to 45,
                    "bible_matthew" to 5,
                    "bible_mark" to 12,
                    "bible_john" to 1,
                    "bible_john" to 14,
                    "bible_john" to 16,
                    "bible_john" to 17
                )
                val missingBibleTargets = scripturePreviewTargets.filter { (bookId, chNum) ->
                    !scriptureOfflineStorage.hasChapter(bookId, chNum) &&
                        dao.getCachedResearch("WBIBLE_${bookId}_$chNum").isNullOrBlank()
                }
                val worldDirectTargets = listOf(
                    "bhagavad_gita" to 2,
                    "bhagavad_gita" to 4,
                    "bhagavad_gita" to 9,
                    "dhammapada" to 1,
                    "dhammapada" to 2,
                    "j_genesis" to 1,
                    "j_pirkei_avot" to 1
                )
                val missingWorldTargets = worldDirectTargets.filter { (bookId, chNum) ->
                    !scriptureOfflineStorage.hasChapter(bookId, chNum) &&
                        dao.getCachedResearch("WAPI_${bookId}_$chNum").isNullOrBlank()
                }
                if (missingBibleTargets.isNotEmpty() || missingWorldTargets.isNotEmpty()) {
                    if (!networkMonitor.checkOnlineNow()) {
                        _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                        return@launch
                    }
                    updateSyncTelemetry(
                        progress = 0.72f,
                        stepIndex = 2,
                        statusBn = "বিশ্ব ধর্মগ্রন্থ (বাইবেল, গীতা, ধম্মপদ, তাওরাত) সেভ হচ্ছে...",
                        savedCount = newlySaved
                    )
                    coroutineScope {
                        val bibleTasks = missingBibleTargets.map { (bookId, chNum) ->
                            async(Dispatchers.IO) {
                                val book = BibleBooksCatalog.books.firstOrNull { it.id == bookId }
                                val json = if (book != null) bibleApi.fetchFullChapterVersesJson(book, chNum) else null
                                Triple(bookId, chNum, json)
                            }
                        }
                        val worldTasks = missingWorldTargets.map { (bookId, chNum) ->
                            async(Dispatchers.IO) {
                                val book = WorldScripturesCatalog.books.firstOrNull { it.id == bookId }
                                val ch = book?.chapters?.firstOrNull { it.number == chNum }
                                val json = if (book != null && ch != null) worldScriptureApi.fetchFullChapterVersesJson(book, ch) else null
                                Triple(bookId, chNum, json)
                            }
                        }
                        (bibleTasks + worldTasks).awaitAll().forEach { (bookId, chNum, json) ->
                            if (!json.isNullOrBlank()) {
                                scriptureOfflineStorage.saveChapter(bookId, chNum, json, dao = dao, mirrorToRoom = false)
                                newlySaved++
                            }
                        }
                    }
                }

                // Step 3: ALL Cartoon AI Voices across ALL 4 series (Seerah + Prophets + Sahaba + Kids Adab) — no timeout cutoff!
                if (!networkMonitor.checkOnlineNow()) {
                    _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                    return@launch
                }
                if (syncPrefs.getBoolean("cartoon_all_voices_done", false)) {
                    updateSyncTelemetry(
                        progress = 0.98f,
                        stepIndex = 3,
                        statusBn = "সব কার্টুন মানবকণ্ঠ AI ভয়েস অফলাইনে প্রস্তুত ✓",
                        savedCount = newlySaved
                    )
                } else {
                    val allCartoonBeats = withContext(Dispatchers.Default) {
                        collectAllCartoonBeatsInPriorityOrder()
                    }
                    updateSyncTelemetry(
                        progress = 0.75f,
                        stepIndex = 3,
                        statusBn = "সব কার্টুনের AI মানবকণ্ঠ ভয়েস সেভ হচ্ছে (০ / ${allCartoonBeats.size})...",
                        savedCount = newlySaved
                    )
                    val voiceReport = CartoonAiVoiceService.preCacheCartoonBeatsWithReport(
                        context = appContext,
                        beats = allCartoonBeats,
                        concurrency = 3
                    ) { done, total ->
                        val voiceFrac = done.toFloat() / total.coerceAtLeast(1)
                        updateSyncTelemetry(
                            progress = 0.75f + 0.24f * voiceFrac,
                            stepIndex = 3,
                            statusBn = "কার্টুন AI মানবকণ্ঠ ভয়েস সেভ: $done / $total",
                            savedCount = newlySaved + done
                        )
                    }
                    if (!networkMonitor.checkOnlineNow()) {
                        _startupSyncState.update { it.copy(isWaitingForInternet = true) }
                        return@launch
                    }
                    if (voiceReport.readyCount >= voiceReport.totalCount) {
                        syncPrefs.edit()
                            .putBoolean("cartoon_all_voices_done", true)
                            .putInt("voice_seed_version", 2)
                            .apply()
                    }
                }

                // Verify core 114 Quran Surahs + all 6 Sihah Sittah Hadith chapter indexes are present before unlocking
                val finalSurahCount = dao.getCachedKeysWithPrefix("QURAN_SURAH_%")
                    .count { it != "QURAN_SURAH_LIST" }
                val finalHadithChaptersCount = dao.getCachedKeysWithPrefix("HCHAPTERS_%").size
                val finalHadithSectionCount = hadithOfflineStorage.getDownloadedSectionCount(dao)

                if (finalSurahCount >= 114 && finalHadithChaptersCount >= 6 && finalHadithSectionCount >= 100) {
                    syncPrefs.edit().putInt("full_sync_version", FULL_SYNC_VERSION).apply()
                    _isFullOfflineReady.value = true
                } else {
                    _startupSyncState.update {
                        it.copy(
                            isWaitingForInternet = true,
                            statusTextBn = "সব কুরআন ও হাদীস সম্পূর্ণ হয়নি ($finalSurahCount/১১৪ সূরা, $finalHadithSectionCount অধ্যায় হাদীস) — সংযোগ পেলে আবার পূর্ণ হবে"
                        )
                    }
                    return@launch
                }

                updateSyncTelemetry(
                    progress = 1f,
                    stepIndex = 3,
                    statusBn = "আলহামদুলিল্লাহ! সম্পূর্ণ অনলাইন-সমান অফলাইন সিস্টেম প্রস্তুত ✓",
                    savedCount = dao.getCachedKeysWithPrefix("%").size,
                    completed = false
                )
                delay(700L)
                _initialSetupDone.value = true
                _startupSyncState.update { it.copy(isCompleted = true) }

                // Silently finish any remaining cartoon AI voices & all remaining Quran Tilawat MP3s if needed
                launchRemainingCartoonVoiceWarmup()
                launchBackgroundQuranAudioWarmup()

                if (notifyOnFinish) {
                    _toastMessage.value = "আলহামদুলিল্লাহ! কুরআন, সিহাহ সিত্তাহ হাদীস, ধর্মগ্রন্থ ও কার্টুন ভয়েস সম্পূর্ণ অফলাইনে সেভ হয়েছে।"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Auto offline sync paused cleanly: ${e.message}")
                _startupSyncState.update {
                    it.copy(
                        isWaitingForInternet = true,
                        statusTextBn = "সংযোগ ধীর বা বিচ্ছিন্ন হয়েছে — আবার চেষ্টা করুন"
                    )
                }
                if (notifyOnFinish) {
                    _toastMessage.value = "আংশিক অফলাইন ডেটা সেভ হয়েছে ($newlySaved টি আইটেম)। নেট পেলে বাকি অংশ সেভ হবে।"
                }
            } finally {
                _offlineWarmState.value = null
                _offlineSyncProgress.value = null
            }
        }
    }

    private suspend fun ensurePrebuiltCatalogSeeded() {
        val entries = PrebuiltAllReligionsCatalog.allSeedEntries()
        entries.forEach { entry ->
            if (dao.getCachedResearch(entry.cacheKey).isNullOrBlank()) {
                dao.putCachedResearch(CachedResearchEntity(cacheKey = entry.cacheKey, payload = entry.payload))
            }
        }
    }

    private var backgroundCartoonVoiceJob: Job? = null

    private fun launchRemainingCartoonVoiceWarmup() {
        if (syncPrefs.getBoolean("cartoon_all_voices_done", false)) return
        if (backgroundCartoonVoiceJob?.isActive == true) return
        if (!networkMonitor.checkOnlineNow()) return
        backgroundCartoonVoiceJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val allBeats = withContext(Dispatchers.Default) { collectAllCartoonBeatsInPriorityOrder() }
                val report = CartoonAiVoiceService.preCacheCartoonBeatsWithReport(appContext, allBeats, concurrency = 3)
                if (report.readyCount >= report.totalCount) {
                    syncPrefs.edit()
                        .putBoolean("cartoon_all_voices_done", true)
                        .putInt("voice_seed_version", 2)
                        .apply()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private var backgroundQuranAudioJob: Job? = null

    private fun launchBackgroundQuranAudioWarmup() {
        if (syncPrefs.getInt("quran_audio_seed_version", 0) >= 2) return
        if (backgroundQuranAudioJob?.isActive == true) return
        if (!networkMonitor.checkOnlineNow()) return
        backgroundQuranAudioJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                val targetSurahs = (listOf(1, 36, 55, 56, 67, 18) + (78..114).toList() + (2..77).toList()).distinct()
                for (surahNo in targetSurahs) {
                    if (!networkMonitor.checkOnlineNow()) return@launch
                    QuranOfflineAudioCache.preCacheSurahFromDao(appContext, dao, surahNo)
                }
                syncPrefs.edit().putInt("quran_audio_seed_version", 2).apply()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _showSavedScreen = MutableStateFlow(false)
    val showSavedScreen: StateFlow<Boolean> = _showSavedScreen.asStateFlow()

    private val _activeHubTool = MutableStateFlow<HubTool?>(null)
    val activeHubTool: StateFlow<HubTool?> = _activeHubTool.asStateFlow()

    private val _selectedCartoonEpisodeIndex = MutableStateFlow(0)
    val selectedCartoonEpisodeIndex: StateFlow<Int> = _selectedCartoonEpisodeIndex.asStateFlow()

    private val _selectedCartoonSeries = MutableStateFlow(CartoonSeries.AR_RAHEEQ_FULL)
    val selectedCartoonSeries: StateFlow<CartoonSeries> = _selectedCartoonSeries.asStateFlow()

    fun openSeerahCartoon(
        episodeIndex: Int = 0,
        series: CartoonSeries = CartoonSeries.AR_RAHEEQ_FULL
    ) {
        _selectedCartoonSeries.value = series
        _selectedCartoonEpisodeIndex.value = episodeIndex
        openHubTool(HubTool.SEERAH_CARTOON)
    }

    fun openArRaheeqChapterByNumber(chapterNumber: Int) {
        openHubTool(HubTool.AR_RAHEEQ)
        val chapter = ArRaheeqBookCatalog.chapters.firstOrNull { it.number == chapterNumber }
        if (chapter != null) {
            openArRaheeqChapter(chapter)
        }
    }

    fun openHubTool(tool: HubTool) {
        _showSavedScreen.value = false
        _selectedTopic.value = null
        _selectedQuranTopic.value = null
        _selectedAyahForTafsir.value = null
        _showHadithBooks.value = false
        _selectedHadithBook.value = null
        _selectedLibraryHadith.value = null
        _selectedWorldBook.value = null
        _selectedWorldChapter.value = null
        _selectedWorldVerse.value = null
        _selectedArRaheeqChapter.value = null
        _activeHubTool.value = tool
    }

    fun closeHubTool() {
        _activeHubTool.value = null
    }

    private val _selectedTopic = MutableStateFlow<ComparativeTopic?>(null)
    val selectedTopic: StateFlow<ComparativeTopic?> = _selectedTopic.asStateFlow()

    private val _selectedCategory = MutableStateFlow(FaithCategory.ALL)
    val selectedCategory: StateFlow<FaithCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val allTopics: List<ComparativeTopic> = ComparativeRepository.topics

    val filteredTopics: StateFlow<List<ComparativeTopic>> = combine(
        _selectedCategory,
        _searchQuery
    ) { category, query ->
        ComparativeRepository.filterTopics(category, query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allTopics)

    private val _cloudBookmarks = MutableStateFlow<List<BookmarkDoc>?>(null)
    private val _cloudSavedQa = MutableStateFlow<List<SavedQaDoc>>(emptyList())

    val bookmarkedIds: StateFlow<Set<String>> = combine(
        dao.observeBookmarkedIds(),
        _cloudBookmarks
    ) { localIds, cloudList ->
        if (cloudList == null) localIds.toSet()
        else cloudList.map { it.topicId }.toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val savedQaItems: StateFlow<List<SavedQaEntity>> = combine(
        dao.observeSavedQa(),
        _cloudSavedQa
    ) { localList, cloudList ->
        val existingPairs = localList.map { it.question.trim() to it.answer.trim() }.toHashSet()
        val cloudOnly = cloudList.filter { doc ->
            (doc.question.trim() to doc.answer.trim()) !in existingPairs
        }.map { doc ->
            val syntheticId = -(abs(doc.id.hashCode().toLong()).coerceAtLeast(1L))
            SavedQaEntity(
                id = syntheticId,
                question = doc.question,
                answer = doc.answer,
                mode = doc.mode,
                subtitle = doc.subtitle,
                createdAt = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }
        (localList + cloudOnly).sortedByDescending { it.createdAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Topic Deep AI Analysis
    private val _topicAnalysisState = MutableStateFlow<StreamUiState>(StreamUiState.Idle)
    val topicAnalysisState: StateFlow<StreamUiState> = _topicAnalysisState.asStateFlow()

    // Scholarly Q&A Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isQaBusy = MutableStateFlow(false)
    val isQaBusy: StateFlow<Boolean> = _isQaBusy.asStateFlow()

    private val _qaInput = MutableStateFlow("")
    val qaInput: StateFlow<String> = _qaInput.asStateFlow()

    private val aiHistory = mutableListOf<Content>()

    // Interactive Dialogue Studio State
    private val _selectedAudience = MutableStateFlow(DialogueAudience.CHRISTIAN)
    val selectedAudience: StateFlow<DialogueAudience> = _selectedAudience.asStateFlow()

    private val _selectedTone = MutableStateFlow(DialogueTone.GENTLE)
    val selectedTone: StateFlow<DialogueTone> = _selectedTone.asStateFlow()

    private val _dialogueInput = MutableStateFlow("")
    val dialogueInput: StateFlow<String> = _dialogueInput.asStateFlow()

    private val _dialogueState = MutableStateFlow<DialogueUiState>(DialogueUiState.Idle)
    val dialogueState: StateFlow<DialogueUiState> = _dialogueState.asStateFlow()

    // Snackbar event
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun toggleTheme() {
        val nextTheme = !_isDarkTheme.value
        _isDarkTheme.value = nextTheme
        val cloud = firestoreRepo ?: return
        viewModelScope.launch {
            val res = cloud.savePreferences(
                darkTheme = nextTheme,
                knowledgeSeedVersion = PrebuiltAllReligionsCatalog.SEED_VERSION
            )
            if (res.isFailure) {
                Log.w(TAG, "Theme preference cloud sync skipped: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    init {
        syncPrefs.edit().putInt("full_sync_version", FULL_SYNC_VERSION).apply()
        refreshLocalEntityCounts()
        viewModelScope.launch {
            try {
                val entries = PrebuiltAllReligionsCatalog.allSeedEntries()
                entries.forEach { entry ->
                    if (dao.getCachedResearch(entry.cacheKey).isNullOrBlank()) {
                        dao.putCachedResearch(CachedResearchEntity(cacheKey = entry.cacheKey, payload = entry.payload))
                    }
                }
                if (firestoreRepo != null && networkMonitor.checkOnlineNow()) {
                    val seedResult = firestoreRepo.seedInitialKnowledgeIfNeeded(
                        targetVersion = PrebuiltAllReligionsCatalog.SEED_VERSION,
                        entries = entries
                    )
                    if (seedResult.isFailure) {
                        Log.w(TAG, "Initial Firestore seed skipped/deferred: ${seedResult.exceptionOrNull()?.message}")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Prebuilt knowledge seed error: ${e.message}")
            }
        }

        // Automatically keep saving Quran 114 surahs, ALL Sihah Sittah Hadiths, Scriptures & all cartoon AI voices whenever online
        viewModelScope.launch {
            isOnline
                .collect { online ->
                    if (online) {
                        _startupSyncState.update { it.copy(isWaitingForInternet = false) }
                        startAutoFullOfflineSync(force = false, notifyOnFinish = false)
                        if (syncPrefs.getInt("full_sync_version", 0) >= FULL_SYNC_VERSION) {
                            launchRemainingCartoonVoiceWarmup()
                            launchBackgroundQuranAudioWarmup()
                        }
                    } else if (!_isFullOfflineReady.value) {
                        _startupSyncState.update {
                            it.copy(
                                isWaitingForInternet = true,
                                statusTextBn = "প্রথমবার অ্যাপ লোড করতে ইন্টারনেট সংযোগ প্রয়োজন — নেট চালু হলেই সব স্বয়ংক্রিয়ভাবে সেভ হবে"
                            )
                        }
                    }
                }
        }

        if (firestoreRepo != null) {
            viewModelScope.launch {
                firestoreRepo.observePreferences()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        Log.w(TAG, "Preferences stream stopped: ${error.message}")
                    }
                    .collect { prefs ->
                        if (prefs != null) {
                            _isDarkTheme.value = prefs.darkTheme
                        }
                    }
            }

            viewModelScope.launch {
                var pushedLocalBookmarks = false
                firestoreRepo.observeBookmarks()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        Log.w(TAG, "Bookmarks stream stopped: ${error.message}")
                    }
                    .collect { docs ->
                        if (!pushedLocalBookmarks) {
                            pushedLocalBookmarks = true
                            val cloudIds = docs.map { it.topicId }.toSet()
                            val localSnapshot = dao.observeBookmarkedIds().firstOrNull().orEmpty()
                            localSnapshot.filter { it !in cloudIds }.forEach { topicId ->
                                val (title, cat) = resolveBookmarkMeta(topicId)
                                firestoreRepo.setBookmark(topicId, title, cat, bookmarked = true)
                            }
                        }
                        docs.forEach { doc ->
                            dao.bookmarkTopic(BookmarkedTopicEntity(topicId = doc.topicId))
                        }
                        _cloudBookmarks.value = docs
                    }
            }

            viewModelScope.launch {
                var pushedLocalQa = false
                firestoreRepo.observeSavedQa()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        Log.w(TAG, "Saved QA stream stopped: ${error.message}")
                    }
                    .collect { docs ->
                        if (!pushedLocalQa) {
                            pushedLocalQa = true
                            val cloudPairs = docs.map { it.question.trim() to it.answer.trim() }.toSet()
                            val localSnapshot = dao.observeSavedQa().firstOrNull().orEmpty()
                            localSnapshot.filter { (it.question.trim() to it.answer.trim()) !in cloudPairs }
                                .forEach { item ->
                                    firestoreRepo.addSavedQa(item.id, item.question, item.answer, item.mode, item.subtitle)
                                }
                        }
                        _cloudSavedQa.value = docs
                    }
            }
        }
    }

    private fun resolveBookmarkMeta(topicId: String): Pair<String, String> {
        val comp = allTopics.firstOrNull { it.id == topicId }
        if (comp != null) return comp.titleBn to comp.category.labelBn
        val qTopic = allQuranTopics.firstOrNull { it.id == topicId }
        if (qTopic != null) return qTopic.titleBn to qTopic.category.labelBn
        return topicId to "GENERAL"
    }

    private suspend fun getCachedFromRoomOrFirestore(cacheKey: String): String? {
        val local = dao.getCachedResearch(cacheKey)
        if (!local.isNullOrBlank()) return local
        val cloudRepo = firestoreRepo
        if (cloudRepo == null || !networkMonitor.checkOnlineNow()) return null
        val cloud = withTimeoutOrNull(4500L) {
            cloudRepo.getCachedResearch(cacheKey).getOrNull()
        }
        if (!cloud.isNullOrBlank()) {
            dao.putCachedResearch(CachedResearchEntity(cacheKey = cacheKey, payload = cloud))
            return cloud
        }
        return null
    }

    private fun saveResearchToRoomAndFirestore(
        cacheKey: String,
        topicType: String,
        title: String,
        searchText: String,
        payload: String
    ) {
        val clean = payload.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.putCachedResearch(CachedResearchEntity(cacheKey = cacheKey, payload = clean))
            val cloudRepo = firestoreRepo ?: return@launch
            if (!networkMonitor.checkOnlineNow()) return@launch
            val res = cloudRepo.upsertResearchCache(
                cacheKey = cacheKey,
                topicType = topicType,
                title = title,
                searchText = searchText,
                payload = clean
            )
            if (res.isFailure) {
                Log.w(TAG, "Cloud research sync skipped for $cacheKey: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    // 500 Quranic Topics & Research State
    val allQuranTopics: List<QuranTopicItem> = QuranTopicsCatalog.allTopics

    private val _topicsCategory = MutableStateFlow(QuranTopicCategory.ALL)
    val topicsCategory: StateFlow<QuranTopicCategory> = _topicsCategory.asStateFlow()

    private val _topicsSearchQuery = MutableStateFlow("")
    val topicsSearchQuery: StateFlow<String> = _topicsSearchQuery.asStateFlow()

    val filteredQuranTopics: StateFlow<List<QuranTopicItem>> = combine(
        _topicsCategory,
        _topicsSearchQuery
    ) { category, query ->
        QuranTopicsCatalog.filter(category, query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allQuranTopics)

    private val _selectedQuranTopic = MutableStateFlow<QuranTopicItem?>(null)
    val selectedQuranTopic: StateFlow<QuranTopicItem?> = _selectedQuranTopic.asStateFlow()

    private val _selectedAyahForTafsir = MutableStateFlow<QuranAyahEntry?>(null)
    val selectedAyahForTafsir: StateFlow<QuranAyahEntry?> = _selectedAyahForTafsir.asStateFlow()

    private val _ayahListState = MutableStateFlow<AyahListUiState>(AyahListUiState.Idle)
    val ayahListState: StateFlow<AyahListUiState> = _ayahListState.asStateFlow()

    private val _otherReligionsState = MutableStateFlow<OtherReligionsUiState>(OtherReligionsUiState.Idle)
    val otherReligionsState: StateFlow<OtherReligionsUiState> = _otherReligionsState.asStateFlow()

    private val _hadithListState = MutableStateFlow<HadithListUiState>(HadithListUiState.Idle)
    val hadithListState: StateFlow<HadithListUiState> = _hadithListState.asStateFlow()

    private val _tafsirState = MutableStateFlow<StreamUiState>(StreamUiState.Idle)
    val tafsirState: StateFlow<StreamUiState> = _tafsirState.asStateFlow()

    private val _tafsirFromCache = MutableStateFlow(false)
    val tafsirFromCache: StateFlow<Boolean> = _tafsirFromCache.asStateFlow()

    private val _selectedTafsirScholar = MutableStateFlow(TAFSIR_SCHOLARS.first())
    val selectedTafsirScholar: StateFlow<TafsirScholar> = _selectedTafsirScholar.asStateFlow()

    private val _gradedHadithState = MutableStateFlow<GradedHadithUiState>(GradedHadithUiState.Idle)
    val gradedHadithState: StateFlow<GradedHadithUiState> = _gradedHadithState.asStateFlow()

    private val _ayahOtherReligionsState = MutableStateFlow<AllReligionsSearchUiState>(AllReligionsSearchUiState.Idle)
    val ayahOtherReligionsState: StateFlow<AllReligionsSearchUiState> = _ayahOtherReligionsState.asStateFlow()

    private val _ayahTafsirInitialTab = MutableStateFlow(0)
    val ayahTafsirInitialTab: StateFlow<Int> = _ayahTafsirInitialTab.asStateFlow()

    private val _allReligionsSearchState = MutableStateFlow<AllReligionsSearchUiState>(AllReligionsSearchUiState.Idle)
    val allReligionsSearchState: StateFlow<AllReligionsSearchUiState> = _allReligionsSearchState.asStateFlow()

    private val _religionDeepDiveState = MutableStateFlow<ReligionDeepDiveUiState>(ReligionDeepDiveUiState.Idle)
    val religionDeepDiveState: StateFlow<ReligionDeepDiveUiState> = _religionDeepDiveState.asStateFlow()

    private val _allReligionsInitialQuery = MutableStateFlow("")
    val allReligionsInitialQuery: StateFlow<String> = _allReligionsInitialQuery.asStateFlow()

    // World Scriptures Library (Hindu, Buddhist, Christian, Sikh) State
    val worldScriptureBooks: List<WorldScriptureBook> = WorldScripturesCatalog.books

    private val _selectedWorldBook = MutableStateFlow<WorldScriptureBook?>(null)
    val selectedWorldBook: StateFlow<WorldScriptureBook?> = _selectedWorldBook.asStateFlow()

    private val _selectedWorldChapter = MutableStateFlow<ScriptureChapter?>(null)
    val selectedWorldChapter: StateFlow<ScriptureChapter?> = _selectedWorldChapter.asStateFlow()

    private val _worldSearchQuery = MutableStateFlow("")
    val worldSearchQuery: StateFlow<String> = _worldSearchQuery.asStateFlow()

    private val _isWorldSearchMode = MutableStateFlow(false)
    val isWorldSearchMode: StateFlow<Boolean> = _isWorldSearchMode.asStateFlow()

    private val _worldBatchState = MutableStateFlow<ScriptureBatchUiState>(ScriptureBatchUiState.Idle)
    val worldBatchState: StateFlow<ScriptureBatchUiState> = _worldBatchState.asStateFlow()

    private val _isWorldLoadingMore = MutableStateFlow(false)
    val isWorldLoadingMore: StateFlow<Boolean> = _isWorldLoadingMore.asStateFlow()

    private var worldBatchIndex = 1
    private var worldEnrichJob: Job? = null
    private var allReligionsSearchJob: Job? = null
    private var religionDeepDiveJob: Job? = null
    private var activeWorldCacheKey: String? = null
    private var fullWorldVerses: List<ScriptureVerseItem> = emptyList()

    private val _selectedWorldVerse = MutableStateFlow<ScriptureVerseItem?>(null)
    val selectedWorldVerse: StateFlow<ScriptureVerseItem?> = _selectedWorldVerse.asStateFlow()

    private val _worldVerseSharhState = MutableStateFlow<StreamUiState>(StreamUiState.Idle)
    val worldVerseSharhState: StateFlow<StreamUiState> = _worldVerseSharhState.asStateFlow()

    private val _worldVerseSharhFromCache = MutableStateFlow(false)
    val worldVerseSharhFromCache: StateFlow<Boolean> = _worldVerseSharhFromCache.asStateFlow()

    private val _crossRefState = MutableStateFlow<CrossRefUiState>(CrossRefUiState.Idle)
    val crossRefState: StateFlow<CrossRefUiState> = _crossRefState.asStateFlow()
    private var activeCrossRefKey: String? = null

    // Ar-Raheeq Al-Makhtum Full Book Reader State
    private val _selectedArRaheeqChapter = MutableStateFlow<ArRaheeqChapter?>(null)
    val selectedArRaheeqChapter: StateFlow<ArRaheeqChapter?> = _selectedArRaheeqChapter.asStateFlow()

    private val _arRaheeqState = MutableStateFlow<ArRaheeqUiState>(ArRaheeqUiState.Idle)
    val arRaheeqState: StateFlow<ArRaheeqUiState> = _arRaheeqState.asStateFlow()

    private val _isArRaheeqLoadingMore = MutableStateFlow(false)
    val isArRaheeqLoadingMore: StateFlow<Boolean> = _isArRaheeqLoadingMore.asStateFlow()
    private var arRaheeqBatchIndex = 1

    // 7 Hadith Books Library (Sihah Sittah + Musnad Ahmad) State
    val hadithBooks: List<HadithBook> = HadithBooksCatalog.books

    private val _showHadithBooks = MutableStateFlow(false)
    val showHadithBooks: StateFlow<Boolean> = _showHadithBooks.asStateFlow()

    private val _selectedHadithBook = MutableStateFlow<HadithBook?>(null)
    val selectedHadithBook: StateFlow<HadithBook?> = _selectedHadithBook.asStateFlow()

    private val _selectedHadithChapter = MutableStateFlow<HadithChapter?>(null)
    val selectedHadithChapter: StateFlow<HadithChapter?> = _selectedHadithChapter.asStateFlow()

    private val _hadithBookSearchQuery = MutableStateFlow("")
    val hadithBookSearchQuery: StateFlow<String> = _hadithBookSearchQuery.asStateFlow()

    private val _isHadithSearchMode = MutableStateFlow(false)
    val isHadithSearchMode: StateFlow<Boolean> = _isHadithSearchMode.asStateFlow()

    private val _hadithBatchState = MutableStateFlow<HadithBatchUiState>(HadithBatchUiState.Idle)
    val hadithBatchState: StateFlow<HadithBatchUiState> = _hadithBatchState.asStateFlow()

    private val _isHadithLoadingMore = MutableStateFlow(false)
    val isHadithLoadingMore: StateFlow<Boolean> = _isHadithLoadingMore.asStateFlow()

    private var hadithBatchIndex = 1
    private var fullCdnHadiths: List<LibraryHadithItem> = emptyList()
    private var cdnPageSize = 25
    private var enrichJob: Job? = null
    private var activeHadithCacheKey: String? = null

    private val _selectedLibraryHadith = MutableStateFlow<LibraryHadithItem?>(null)
    val selectedLibraryHadith: StateFlow<LibraryHadithItem?> = _selectedLibraryHadith.asStateFlow()

    private val _hadithSharhState = MutableStateFlow<StreamUiState>(StreamUiState.Idle)
    val hadithSharhState: StateFlow<StreamUiState> = _hadithSharhState.asStateFlow()

    private val _hadithSharhFromCache = MutableStateFlow(false)
    val hadithSharhFromCache: StateFlow<Boolean> = _hadithSharhFromCache.asStateFlow()

    fun openHadithBooksLibrary() {
        _activeHubTool.value = null
        _showSavedScreen.value = false
        _selectedTopic.value = null
        _selectedQuranTopic.value = null
        _selectedAyahForTafsir.value = null
        _selectedHadithBook.value = null
        _selectedHadithChapter.value = null
        _selectedLibraryHadith.value = null
        _showHadithBooks.value = true
    }

    fun closeHadithBooksLibrary() {
        enrichJob?.cancel()
        activeHadithCacheKey = null
        _selectedLibraryHadith.value = null
        _selectedHadithChapter.value = null
        _selectedHadithBook.value = null
        _showHadithBooks.value = false
    }

    fun openHadithBook(book: HadithBook) {
        _selectedHadithBook.value = book
        _selectedHadithChapter.value = null
        _hadithBookSearchQuery.value = ""
        _isHadithSearchMode.value = false
        _hadithBatchState.value = HadithBatchUiState.Idle
        _isHadithLoadingMore.value = false
        _selectedLibraryHadith.value = null
        hadithBatchIndex = 1
        fullCdnHadiths = emptyList()

        // Dynamically load the COMPLETE real section/chapter index for Sihah Sittah from CDN
        if (hadithCdn.supportsCdn(book.id)) {
            val cacheKey = "HCHAPTERS_${book.id}"
            viewModelScope.launch {
                try {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    val cachedChapters = if (!cached.isNullOrBlank()) HadithJsonCodec.parseChaptersJson(cached) else emptyList()
                    if (cachedChapters.isNotEmpty() && _selectedHadithBook.value?.id == book.id) {
                        _selectedHadithBook.value = book.copy(chapters = cachedChapters)
                        return@launch
                    }
                    if (!networkMonitor.checkOnlineNow()) return@launch
                    val freshJson = hadithCdn.fetchAllChaptersJson(book.id)
                    if (!freshJson.isNullOrBlank()) {
                        val freshChapters = HadithJsonCodec.parseChaptersJson(freshJson)
                        if (freshChapters.isNotEmpty()) {
                            saveResearchToRoomAndFirestore(
                                cacheKey = cacheKey,
                                topicType = "HADITH",
                                title = "${book.nameBn} - অধ্যায় সূচি",
                                searchText = "${book.nameBn} ${book.nameEn} ${book.compilerBn}",
                                payload = freshJson
                            )
                            if (_selectedHadithBook.value?.id == book.id) {
                                _selectedHadithBook.value = book.copy(chapters = freshChapters)
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Chapter index load skipped for ${book.id}: ${e.message}")
                }
            }
        }
    }

    fun closeHadithBook() {
        enrichJob?.cancel()
        activeHadithCacheKey = null
        _selectedLibraryHadith.value = null
        _selectedHadithChapter.value = null
        _isHadithSearchMode.value = false
        _hadithBookSearchQuery.value = ""
        _hadithBatchState.value = HadithBatchUiState.Idle
        _selectedHadithBook.value = null
        fullCdnHadiths = emptyList()
    }

    fun updateHadithBookSearchQuery(query: String) {
        _hadithBookSearchQuery.value = query
    }

    fun clearHadithChapterOrSearch() {
        enrichJob?.cancel()
        activeHadithCacheKey = null
        _selectedLibraryHadith.value = null
        _selectedHadithChapter.value = null
        _isHadithSearchMode.value = false
        _hadithBatchState.value = HadithBatchUiState.Idle
        _isHadithLoadingMore.value = false
        hadithBatchIndex = 1
        fullCdnHadiths = emptyList()
    }

    fun openHadithChapter(chapter: HadithChapter, forceRefresh: Boolean = false) {
        val book = _selectedHadithBook.value ?: return
        _selectedHadithChapter.value = chapter
        _isHadithSearchMode.value = false
        _isHadithLoadingMore.value = false
        hadithBatchIndex = 1
        fullCdnHadiths = emptyList()

        val useCdn = hadithCdn.supportsCdn(book.id)
        val cacheKey = if (useCdn) "HCDN_${book.id}_${chapter.number}" else "HLIB_${book.id}_${chapter.id}_b1"

        viewModelScope.launch {
            _hadithBatchState.value = HadithBatchUiState.Loading
            try {
                // 1) Check Room + Firestore cache first for instant load
                if (!forceRefresh) {
                    val cached = if (useCdn) {
                        hadithOfflineStorage.getSectionJson(book.id, chapter.number, dao)
                            ?: getCachedFromRoomOrFirestore(cacheKey)
                    } else {
                        getCachedFromRoomOrFirestore(cacheKey)
                    }
                    if (!cached.isNullOrBlank()) {
                        val parsed = HadithJsonCodec.parseBatch(cached)
                        if (parsed.hadiths.isNotEmpty()) {
                            if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                                fullCdnHadiths = parsed.hadiths
                                activeHadithCacheKey = cacheKey
                                val initialSlice = if (useCdn) parsed.hadiths.take(cdnPageSize) else parsed.hadiths
                                _hadithBatchState.value = HadithBatchUiState.Success(
                                    summaryBn = parsed.summaryBn,
                                    editionNoteBn = parsed.editionNoteBn,
                                    hadiths = initialSlice,
                                    totalAvailableCount = parsed.hadiths.size,
                                    fromCache = true,
                                    fromCdn = useCdn
                                )
                                enrichVisibleHadithsInBackground(book, cacheKey, initialSlice.size)
                            }
                            return@launch
                        }
                    }
                }

                // Instant offline short-circuit when device has no internet
                if (!networkMonitor.checkOnlineNow()) {
                    val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
                    val fallback = LocalKnowledgeFallbackEngine.buildHadithChapterFallback(book, chapter, localRows)
                    if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                        fullCdnHadiths = fallback.hadiths
                        _hadithBatchState.value = HadithBatchUiState.Success(
                            summaryBn = fallback.summaryBn,
                            editionNoteBn = fallback.editionNoteBn,
                            hadiths = fallback.hadiths,
                            totalAvailableCount = fallback.hadiths.size,
                            fromCache = true,
                            fromCdn = false
                        )
                    }
                    return@launch
                }

                // 2) For the 6 Sihah Sittah books: fetch ALL real Arabic + Bengali hadiths fast from CDN!
                if (useCdn) {
                    val cdnJson = hadithCdn.fetchSectionHadithsJson(book, chapter.number, chapter.titleBn)
                    if (!cdnJson.isNullOrBlank()) {
                        val parsed = HadithJsonCodec.parseBatch(cdnJson)
                        if (parsed.hadiths.isNotEmpty()) {
                            hadithOfflineStorage.saveSection(book.id, chapter.number, cdnJson, dao)
                            saveResearchToRoomAndFirestore(
                                cacheKey = cacheKey,
                                topicType = "HADITH",
                                title = "${book.nameBn} • ${chapter.titleBn}",
                                searchText = "${book.nameBn} ${chapter.titleBn} ${chapter.titleEn}",
                                payload = cdnJson
                            )
                            if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                                fullCdnHadiths = parsed.hadiths
                                activeHadithCacheKey = cacheKey
                                val initialSlice = parsed.hadiths.take(cdnPageSize)
                                _hadithBatchState.value = HadithBatchUiState.Success(
                                    summaryBn = parsed.summaryBn,
                                    editionNoteBn = parsed.editionNoteBn,
                                    hadiths = initialSlice,
                                    totalAvailableCount = parsed.hadiths.size,
                                    fromCache = false,
                                    fromCdn = true
                                )
                                enrichVisibleHadithsInBackground(book, cacheKey, initialSlice.size)
                            }
                            return@launch
                        }
                    }
                }

                // 3) For Musnad Ahmad (or fallback if CDN unreachable): fast Gemini flash-lite AI service
                val rawJson = hadithLibraryAi.fetchChapterHadithsJson(
                    book = book,
                    chapter = chapter,
                    batchIndex = 1,
                    alreadyShownNumbers = emptyList()
                )
                val parsed = HadithJsonCodec.parseBatch(rawJson)
                if (parsed.hadiths.isEmpty()) {
                    val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
                    val fallback = LocalKnowledgeFallbackEngine.buildHadithChapterFallback(book, chapter, localRows)
                    if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                        fullCdnHadiths = fallback.hadiths
                        _hadithBatchState.value = HadithBatchUiState.Success(
                            summaryBn = fallback.summaryBn,
                            editionNoteBn = fallback.editionNoteBn,
                            hadiths = fallback.hadiths,
                            totalAvailableCount = fallback.hadiths.size,
                            fromCache = true,
                            fromCdn = false
                        )
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "HADITH",
                    title = "${book.nameBn} • ${chapter.titleBn}",
                    searchText = "${book.nameBn} ${chapter.titleBn} ${chapter.titleEn}",
                    payload = rawJson
                )
                if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                    fullCdnHadiths = parsed.hadiths
                    _hadithBatchState.value = HadithBatchUiState.Success(
                        summaryBn = parsed.summaryBn,
                        editionNoteBn = parsed.editionNoteBn,
                        hadiths = parsed.hadiths,
                        totalAvailableCount = parsed.hadiths.size,
                        fromCache = false,
                        fromCdn = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Hadith chapter timed out for $cacheKey; using offline fallback", e)
                val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
                val fallback = LocalKnowledgeFallbackEngine.buildHadithChapterFallback(book, chapter, localRows)
                if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                    fullCdnHadiths = fallback.hadiths
                    _hadithBatchState.value = HadithBatchUiState.Success(
                        summaryBn = fallback.summaryBn,
                        editionNoteBn = fallback.editionNoteBn,
                        hadiths = fallback.hadiths,
                        totalAvailableCount = fallback.hadiths.size,
                        fromCache = true,
                        fromCdn = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Hadith chapter failed for $cacheKey; using offline fallback", e)
                val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
                val fallback = LocalKnowledgeFallbackEngine.buildHadithChapterFallback(book, chapter, localRows)
                if (_selectedHadithBook.value?.id == book.id && _selectedHadithChapter.value?.id == chapter.id) {
                    fullCdnHadiths = fallback.hadiths
                    _hadithBatchState.value = HadithBatchUiState.Success(
                        summaryBn = fallback.summaryBn,
                        editionNoteBn = fallback.editionNoteBn,
                        hadiths = fallback.hadiths,
                        totalAvailableCount = fallback.hadiths.size,
                        fromCache = true,
                        fromCdn = false
                    )
                }
            }
        }
    }

    fun showAllLoadedHadiths() {
        val book = _selectedHadithBook.value ?: return
        val currentState = _hadithBatchState.value as? HadithBatchUiState.Success ?: return
        if (currentState.fromCdn && fullCdnHadiths.size > currentState.hadiths.size) {
            _hadithBatchState.value = currentState.copy(
                hadiths = fullCdnHadiths,
                totalAvailableCount = fullCdnHadiths.size
            )
            activeHadithCacheKey?.let { key ->
                enrichVisibleHadithsInBackground(book, key, fullCdnHadiths.size)
            }
        }
    }

    fun loadMoreHadithsInChapter() {
        val book = _selectedHadithBook.value ?: return
        val chapter = _selectedHadithChapter.value ?: return
        val currentState = _hadithBatchState.value as? HadithBatchUiState.Success ?: return
        if (_isHadithLoadingMore.value) return

        // Instant zero-latency pagination for CDN-backed chapters!
        if (currentState.fromCdn && fullCdnHadiths.size > currentState.hadiths.size) {
            val nextCount = (currentState.hadiths.size + cdnPageSize).coerceAtMost(fullCdnHadiths.size)
            _hadithBatchState.value = currentState.copy(
                hadiths = fullCdnHadiths.take(nextCount),
                totalAvailableCount = fullCdnHadiths.size
            )
            activeHadithCacheKey?.let { key ->
                enrichVisibleHadithsInBackground(book, key, nextCount)
            }
            return
        }

        val nextBatch = hadithBatchIndex + 1
        val shownNumbers = currentState.hadiths.map { it.hadithNumber }.filter { it.isNotBlank() }

        viewModelScope.launch {
            _isHadithLoadingMore.value = true
            try {
                val rawJson = hadithLibraryAi.fetchChapterHadithsJson(
                    book = book,
                    chapter = chapter,
                    batchIndex = nextBatch,
                    alreadyShownNumbers = shownNumbers
                )
                val parsed = HadithJsonCodec.parseBatch(rawJson)
                if (parsed.hadiths.isNotEmpty() &&
                    _selectedHadithBook.value?.id == book.id &&
                    _selectedHadithChapter.value?.id == chapter.id
                ) {
                    val existingSet = currentState.hadiths.map { it.hadithNumber }.toSet()
                    val uniqueNew = parsed.hadiths.filter { it.hadithNumber !in existingSet }
                    if (uniqueNew.isNotEmpty()) {
                        hadithBatchIndex = nextBatch
                        val combined = currentState.hadiths + uniqueNew
                        fullCdnHadiths = combined
                        _hadithBatchState.value = currentState.copy(
                            hadiths = combined,
                            totalAvailableCount = combined.size,
                            fromCache = false
                        )
                    } else {
                        _toastMessage.value = "এই ব্যাচে নতুন হাদীস পাওয়া যায়নি"
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Load more hadiths timed out", e)
                _toastMessage.value = "সময় শেষ হয়েছে, আবার চেষ্টা করুন"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Load more hadiths failed", e)
                _toastMessage.value = "আরও হাদীস আনতে সমস্যা হয়েছে"
            } finally {
                _isHadithLoadingMore.value = false
            }
        }
    }

    fun searchInSelectedHadithBook(forceRefresh: Boolean = false) {
        val book = _selectedHadithBook.value ?: return
        val query = _hadithBookSearchQuery.value.trim()
        if (query.isEmpty()) return

        _selectedHadithChapter.value = null
        _isHadithSearchMode.value = true
        fullCdnHadiths = emptyList()
        val numericQuery = NumberSearchHelper.extractSingleNumber(query)
        val normalizedQueryKey = NumberSearchHelper.toAscii(query).lowercase().trim()
        val cacheKey = if (numericQuery != null && query.trim().all { it.isDigit() || it in '০'..'৯' }) {
            "HNUM_${book.id}_$numericQuery"
        } else {
            "HSEARCH_${book.id}_$normalizedQueryKey"
        }

        viewModelScope.launch {
            _hadithBatchState.value = HadithBatchUiState.Loading
            try {
                if (!forceRefresh) {
                    // 1) Check exact cached single hadith (works for "1", "১", "হাদীস ১", etc.)
                    if (numericQuery != null) {
                        val singleCached = hadithOfflineStorage.getSingleHadithJson(book.id, numericQuery, dao)
                        if (!singleCached.isNullOrBlank()) {
                            val parsed = HadithJsonCodec.parseBatch(singleCached)
                            if (parsed.hadiths.isNotEmpty()) {
                                if (_selectedHadithBook.value?.id == book.id && _isHadithSearchMode.value) {
                                    fullCdnHadiths = parsed.hadiths
                                    activeHadithCacheKey = cacheKey
                                    _hadithBatchState.value = HadithBatchUiState.Success(
                                        summaryBn = parsed.summaryBn,
                                        editionNoteBn = parsed.editionNoteBn,
                                        hadiths = parsed.hadiths,
                                        totalAvailableCount = parsed.hadiths.size,
                                        fromCache = true,
                                        fromCdn = hadithCdn.supportsCdn(book.id)
                                    )
                                    enrichVisibleHadithsInBackground(book, cacheKey, parsed.hadiths.size)
                                }
                                return@launch
                            }
                        }
                    }

                    // 2) Check exact query cache in Room/Firestore
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = HadithJsonCodec.parseBatch(cached)
                        if (parsed.hadiths.isNotEmpty()) {
                            if (_selectedHadithBook.value?.id == book.id && _isHadithSearchMode.value) {
                                fullCdnHadiths = parsed.hadiths
                                activeHadithCacheKey = cacheKey
                                _hadithBatchState.value = HadithBatchUiState.Success(
                                    summaryBn = parsed.summaryBn,
                                    editionNoteBn = parsed.editionNoteBn,
                                    hadiths = parsed.hadiths,
                                    totalAvailableCount = parsed.hadiths.size,
                                    fromCache = true,
                                    fromCdn = numericQuery != null && hadithCdn.supportsCdn(book.id)
                                )
                                enrichVisibleHadithsInBackground(book, cacheKey, parsed.hadiths.size)
                            }
                            return@launch
                        }
                    }

                    // 3) Check downloaded offline book sections immediately for numeric queries (instant even offline!)
                    if (numericQuery != null && hadithOfflineStorage.findHadithByNumberOffline(book, numericQuery, dao).isNotEmpty()) {
                        serveOfflineHadithSearch(book, query)
                        return@launch
                    }
                }

                if (!networkMonitor.checkOnlineNow()) {
                    serveOfflineHadithSearch(book, query)
                    return@launch
                }

                // Instant exact Hadith lookup by number from real CDN!
                if (numericQuery != null && hadithCdn.supportsCdn(book.id)) {
                    val cdnJson = hadithCdn.fetchSingleHadithByNumberJson(book, numericQuery)
                    if (!cdnJson.isNullOrBlank()) {
                        val parsed = HadithJsonCodec.parseBatch(cdnJson)
                        if (parsed.hadiths.isNotEmpty()) {
                            hadithOfflineStorage.saveSingleHadith(book.id, numericQuery, cdnJson, dao)
                            saveResearchToRoomAndFirestore(
                                cacheKey = cacheKey,
                                topicType = "HADITH",
                                title = "${book.nameBn} • হাদীস $numericQuery",
                                searchText = "${book.nameBn} $query $numericQuery",
                                payload = cdnJson
                            )
                            if (_selectedHadithBook.value?.id == book.id && _isHadithSearchMode.value) {
                                fullCdnHadiths = parsed.hadiths
                                activeHadithCacheKey = cacheKey
                                _hadithBatchState.value = HadithBatchUiState.Success(
                                    summaryBn = parsed.summaryBn,
                                    editionNoteBn = parsed.editionNoteBn,
                                    hadiths = parsed.hadiths,
                                    totalAvailableCount = parsed.hadiths.size,
                                    fromCache = false,
                                    fromCdn = true
                                )
                                enrichVisibleHadithsInBackground(book, cacheKey, parsed.hadiths.size)
                            }
                            return@launch
                        }
                    }
                }

                val rawJson = hadithLibraryAi.searchBookHadithsJson(book, query)
                val parsed = HadithJsonCodec.parseBatch(rawJson)
                if (parsed.hadiths.isEmpty()) {
                    serveOfflineHadithSearch(book, query)
                    return@launch
                }
                if (numericQuery != null) {
                    hadithOfflineStorage.saveSingleHadith(book.id, numericQuery, rawJson, dao)
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "HADITH",
                    title = "${book.nameBn} • $query",
                    searchText = "${book.nameBn} $query",
                    payload = rawJson
                )
                if (_selectedHadithBook.value?.id == book.id && _isHadithSearchMode.value) {
                    _hadithBatchState.value = HadithBatchUiState.Success(
                        summaryBn = parsed.summaryBn,
                        editionNoteBn = parsed.editionNoteBn,
                        hadiths = parsed.hadiths,
                        totalAvailableCount = parsed.hadiths.size,
                        fromCache = false,
                        fromCdn = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Hadith search timed out for $cacheKey; using offline fallback", e)
                serveOfflineHadithSearch(book, query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Hadith search failed for $cacheKey; using offline fallback", e)
                serveOfflineHadithSearch(book, query)
            }
        }
    }

    private suspend fun serveOfflineHadithSearch(book: HadithBook, query: String) {
        val exactNumber = NumberSearchHelper.extractSingleNumber(query)

        val matchedHadiths = if (exactNumber != null) {
            hadithOfflineStorage.findHadithByNumberOffline(book, exactNumber, dao)
        } else {
            hadithOfflineStorage.searchHadithsByKeywordOffline(book, query, dao, maxResults = 60)
        }

        val result = if (matchedHadiths.isNotEmpty()) {
            val sortedMatches = if (exactNumber != null) {
                matchedHadiths.sortedByDescending { NumberSearchHelper.matchesNumber(it.hadithNumber, exactNumber) }
            } else matchedHadiths
            com.example.data.hadith.HadithChapterBatchResult(
                summaryBn = if (exactNumber != null) {
                    "${book.nameBn} — হাদীস নম্বর $exactNumber অফলাইনে সংরক্ষিত মূল গ্রন্থ থেকে পাওয়া গেছে ✓"
                } else {
                    "${book.nameBn}-এ '$query' অনুসন্ধানে অফলাইন গ্রন্থ থেকে প্রাপ্ত ${sortedMatches.size}টি হাদীস।"
                },
                editionNoteBn = "${book.compilerBn} • সম্পূর্ণ অফলাইন সংরক্ষিত",
                hadiths = sortedMatches.take(60)
            )
        } else if (exactNumber != null) {
            val downloadedCount = hadithOfflineStorage.getDownloadedSectionCount(dao)
            val preloaded = HadithOfflinePreloadData.findHadith(book.id, exactNumber)
            if (preloaded != null) {
                com.example.data.hadith.HadithChapterBatchResult(
                    summaryBn = "${book.nameBn} — হাদীস নম্বর $exactNumber অফলাইন প্রামাণিক সংগ্রহ থেকে প্রদর্শিত।",
                    editionNoteBn = "${book.compilerBn} • অফলাইন সংগ্রহ",
                    hadiths = listOf(preloaded)
                )
            } else {
                val hint = if (downloadedCount < 50) {
                    "এই হাদীসটি এখনো ডাউনলোড করা হয়নি। একবার ইন্টারনেট চালু করে উপরের ১-ক্লিক ডাউনলোড বাটনে চাপ দিলে সম্পূর্ণ গ্রন্থ অফলাইনে সংরক্ষিত হবে।"
                } else {
                    "সংরক্ষিত অধ্যায়গুলোতে হাদীস নম্বর $exactNumber পাওয়া যায়নি। সংস্করণভেদে নম্বর সামান্য ভিন্ন হতে পারে অথবা ইন্টারনেট চালু করে পুনরায় ডাউনলোড করুন।"
                }
                com.example.data.hadith.HadithChapterBatchResult(
                    summaryBn = "${book.nameBn} — হাদীস নম্বর $exactNumber অফলাইনে পাওয়া যায়নি।",
                    editionNoteBn = "${book.compilerBn} • সংরক্ষিত অধ্যায়: $downloadedCount",
                    hadiths = listOf(
                        LibraryHadithItem(
                            hadithNumber = exactNumber.toString(),
                            chapterTitleBn = "${book.nameBn} • হাদীস নম্বর $exactNumber",
                            narratorBn = book.compilerBn,
                            arabicText = "",
                            banglaTranslation = hint,
                            gradingBn = "অফলাইন তথ্য",
                            shortExplanationBn = "ডাউনলোড করা হাদীসগুলো ইন্টারনেট ছাড়াই সম্পূর্ণ আরবি ও বাংলা অর্থসহ দেখা যায়।"
                        )
                    )
                )
            }
        } else {
            val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
            LocalKnowledgeFallbackEngine.buildHadithSearchFallback(book, query, localRows)
        }

        if (_selectedHadithBook.value?.id == book.id && _isHadithSearchMode.value) {
            fullCdnHadiths = result.hadiths
            _hadithBatchState.value = HadithBatchUiState.Success(
                summaryBn = result.summaryBn,
                editionNoteBn = result.editionNoteBn,
                hadiths = result.hadiths,
                totalAvailableCount = result.hadiths.size,
                fromCache = true,
                fromCdn = false
            )
        }
    }

    private fun enrichVisibleHadithsInBackground(
        book: HadithBook,
        cacheKey: String,
        visibleCount: Int
    ) {
        if (!networkMonitor.checkOnlineNow()) return
        enrichJob?.cancel()
        val needsEnrich = fullCdnHadiths.take(visibleCount).filter {
            it.shortExplanationBn.isBlank() || it.banglaTranslation.isBlank() || it.arabicText.isBlank()
        }
        if (needsEnrich.isEmpty()) return

        enrichJob = viewModelScope.launch {
            try {
                // Process in fast chunks of 6 so cards update smoothly right in front of the user
                for (chunk in needsEnrich.chunked(6)) {
                    if (activeHadithCacheKey != cacheKey) return@launch
                    val updates = hadithLibraryAi.enrichHadithsWithExplanations(book, chunk)
                    if (updates.isEmpty() || activeHadithCacheKey != cacheKey) continue

                    fullCdnHadiths = fullCdnHadiths.map { h ->
                        val u = updates[h.hadithNumber] ?: return@map h
                        val (arFill, bnFill, explanation) = u
                        h.copy(
                            arabicText = if (h.arabicText.isBlank() && arFill.isNotBlank()) arFill else h.arabicText,
                            banglaTranslation = if (h.banglaTranslation.isBlank() && bnFill.isNotBlank()) bnFill else h.banglaTranslation,
                            shortExplanationBn = if (h.shortExplanationBn.isBlank() && explanation.isNotBlank()) explanation else h.shortExplanationBn
                        )
                    }

                    val current = _hadithBatchState.value as? HadithBatchUiState.Success ?: return@launch
                    val shownCount = current.hadiths.size
                    _hadithBatchState.value = current.copy(
                        hadiths = fullCdnHadiths.take(shownCount),
                        totalAvailableCount = fullCdnHadiths.size
                    )

                    // Persist enriched Arabic + Bengali + Explanation back into Room & Firestore cache!
                    val serialized = HadithJsonCodec.serializeBatch(
                        summaryBn = current.summaryBn,
                        editionNoteBn = current.editionNoteBn,
                        hadiths = fullCdnHadiths
                    )
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "HADITH",
                        title = "${book.nameBn} • সমৃদ্ধ পাঠ",
                        searchText = book.nameBn,
                        payload = serialized
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Background Hadith enrichment stopped for $cacheKey: ${e.message}")
            }
        }
    }

    fun refreshCurrentHadithView() {
        enrichJob?.cancel()
        val chapter = _selectedHadithChapter.value
        if (chapter != null) {
            openHadithChapter(chapter, forceRefresh = true)
        } else if (_isHadithSearchMode.value) {
            searchInSelectedHadithBook(forceRefresh = true)
        }
    }

    fun openLibraryHadithDetail(hadith: LibraryHadithItem, forceRefresh: Boolean = false) {
        val book = _selectedHadithBook.value ?: return
        _selectedLibraryHadith.value = hadith
        val cacheKey = "HSHARH_${book.id}_${hadith.hadithNumber}"

        viewModelScope.launch {
            _hadithSharhFromCache.value = false
            _hadithSharhState.value = StreamUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        if (_selectedLibraryHadith.value == hadith) {
                            _hadithSharhFromCache.value = true
                            _hadithSharhState.value = StreamUiState.Success(cached)
                        }
                        return@launch
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    val offlineSharh = buildString {
                        appendLine("### হাদীসের মূল পাঠ ও অফলাইন সারসংক্ষেপ")
                        if (hadith.arabicText.isNotBlank()) appendLine(hadith.arabicText)
                        appendLine()
                        if (hadith.narratorBn.isNotBlank()) appendLine("**রাবী:** ${hadith.narratorBn}")
                        appendLine(hadith.banglaTranslation)
                        if (hadith.shortExplanationBn.isNotBlank()) appendLine("\n${hadith.shortExplanationBn}")
                    }.trim()
                    if (_selectedLibraryHadith.value == hadith) {
                        _hadithSharhFromCache.value = true
                        _hadithSharhState.value = StreamUiState.Success(offlineSharh)
                    }
                    return@launch
                }
                val result = hadithLibraryAi.streamHadithExplanation(book, hadith) { partial ->
                    if (partial.isNotBlank() && _selectedLibraryHadith.value == hadith) {
                        _hadithSharhState.value = StreamUiState.Streaming(partial)
                    }
                }
                if (result.isNotBlank()) {
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "HADITH",
                        title = "${book.nameBn} • হাদীস ${hadith.hadithNumber} ব্যাখ্যা",
                        searchText = "${book.nameBn} ${hadith.hadithNumber} ${hadith.banglaTranslation.take(200)}",
                        payload = result
                    )
                    if (_selectedLibraryHadith.value == hadith) {
                        _hadithSharhFromCache.value = false
                        _hadithSharhState.value = StreamUiState.Success(result)
                    }
                } else {
                    val offlineSharh = buildString {
                        appendLine("### হাদীসের মূল পাঠ ও অফলাইন সারসংক্ষেপ")
                        if (hadith.arabicText.isNotBlank()) appendLine(hadith.arabicText)
                        appendLine()
                        if (hadith.narratorBn.isNotBlank()) appendLine("**রাবী:** ${hadith.narratorBn}")
                        appendLine(hadith.banglaTranslation)
                        if (hadith.shortExplanationBn.isNotBlank()) appendLine("\n${hadith.shortExplanationBn}")
                    }.trim()
                    if (_selectedLibraryHadith.value == hadith) {
                        _hadithSharhFromCache.value = true
                        _hadithSharhState.value = StreamUiState.Success(offlineSharh)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Hadith sharh timed out for $cacheKey", e)
                if (_selectedLibraryHadith.value == hadith) {
                    val fallbackSharh = buildString {
                        appendLine("### হাদীসের মূল পাঠ ও অফলাইন সারসংক্ষেপ")
                        if (hadith.arabicText.isNotBlank()) appendLine(hadith.arabicText)
                        appendLine()
                        if (hadith.narratorBn.isNotBlank()) appendLine("**রাবী:** ${hadith.narratorBn}")
                        appendLine(hadith.banglaTranslation)
                        if (hadith.shortExplanationBn.isNotBlank()) appendLine("\n${hadith.shortExplanationBn}")
                    }.trim()
                    _hadithSharhFromCache.value = true
                    _hadithSharhState.value = StreamUiState.Success(fallbackSharh)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "অফলাইন পাঠ দেখানো হচ্ছে")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Hadith sharh failed for $cacheKey", e)
                if (_selectedLibraryHadith.value == hadith) {
                    val fallbackSharh = buildString {
                        appendLine("### হাদীসের মূল পাঠ ও অফলাইন সারসংক্ষেপ")
                        if (hadith.arabicText.isNotBlank()) appendLine(hadith.arabicText)
                        appendLine()
                        if (hadith.narratorBn.isNotBlank()) appendLine("**রাবী:** ${hadith.narratorBn}")
                        appendLine(hadith.banglaTranslation)
                        if (hadith.shortExplanationBn.isNotBlank()) appendLine("\n${hadith.shortExplanationBn}")
                    }.trim()
                    _hadithSharhFromCache.value = true
                    _hadithSharhState.value = StreamUiState.Success(fallbackSharh)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "অফলাইন পাঠ দেখানো হচ্ছে")
                }
            }
        }
    }

    fun closeLibraryHadithDetail() {
        _selectedLibraryHadith.value = null
        _hadithSharhState.value = StreamUiState.Idle
        _hadithSharhFromCache.value = false
    }

    fun navigateTo(destination: AppDestination) {
        _activeHubTool.value = null
        _showSavedScreen.value = false
        _selectedTopic.value = null
        _selectedQuranTopic.value = null
        _selectedAyahForTafsir.value = null
        _showHadithBooks.value = false
        _selectedHadithBook.value = null
        _selectedLibraryHadith.value = null
        _currentDestination.value = destination
    }

    fun openCompareWithCategory(category: FaithCategory) {
        _selectedCategory.value = category
        _searchQuery.value = ""
        navigateTo(AppDestination.COMPARE)
    }

    fun openSavedScreen() {
        _activeHubTool.value = null
        _selectedTopic.value = null
        _selectedQuranTopic.value = null
        _selectedAyahForTafsir.value = null
        _showHadithBooks.value = false
        _selectedHadithBook.value = null
        _selectedLibraryHadith.value = null
        _showSavedScreen.value = true
    }

    fun closeSavedScreen() {
        _showSavedScreen.value = false
    }

    fun openTopic(topic: ComparativeTopic) {
        _topicAnalysisState.value = StreamUiState.Idle
        _selectedTopic.value = topic
    }

    fun closeTopic() {
        _selectedTopic.value = null
        _topicAnalysisState.value = StreamUiState.Idle
    }

    fun setCategory(category: FaithCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTopicsCategory(category: QuranTopicCategory) {
        _topicsCategory.value = category
    }

    fun setTopicsSearchQuery(query: String) {
        _topicsSearchQuery.value = query
    }

    fun openQuranTopic(topic: QuranTopicItem) {
        _activeHubTool.value = null
        _showSavedScreen.value = false
        _selectedAyahForTafsir.value = null
        _tafsirState.value = StreamUiState.Idle
        _tafsirFromCache.value = false
        _gradedHadithState.value = GradedHadithUiState.Idle
        _ayahOtherReligionsState.value = AllReligionsSearchUiState.Idle
        _ayahTafsirInitialTab.value = 0
        _ayahListState.value = AyahListUiState.Idle
        _otherReligionsState.value = OtherReligionsUiState.Idle
        _hadithListState.value = HadithListUiState.Idle
        _selectedQuranTopic.value = topic
    }

    fun closeQuranTopic() {
        _selectedAyahForTafsir.value = null
        _selectedQuranTopic.value = null
        _ayahListState.value = AyahListUiState.Idle
        _otherReligionsState.value = OtherReligionsUiState.Idle
        _hadithListState.value = HadithListUiState.Idle
        _tafsirState.value = StreamUiState.Idle
    }

    fun loadTopicResearchTab(tabIndex: Int, forceRefresh: Boolean = false) {
        val topic = _selectedQuranTopic.value ?: return
        when (tabIndex) {
            0 -> loadTopicAyahs(topic, forceRefresh)
            1 -> loadTopicOtherReligions(topic, forceRefresh)
            2 -> loadTopicHadiths(topic, forceRefresh)
        }
    }

    private fun loadTopicAyahs(topic: QuranTopicItem, forceRefresh: Boolean) {
        if (!forceRefresh && _ayahListState.value is AyahListUiState.Success) return
        if (_ayahListState.value is AyahListUiState.Loading) return

        val cacheKey = "AYAHS_${topic.id}"
        viewModelScope.launch {
            _ayahListState.value = AyahListUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ResearchJsonCodec.parseAyahList(cached)
                        if (parsed.ayahs.isNotEmpty()) {
                            if (_selectedQuranTopic.value?.id == topic.id) {
                                _ayahListState.value = AyahListUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    if (_selectedQuranTopic.value?.id == topic.id) {
                        val fallback = LocalKnowledgeFallbackEngine.buildTopicAyahsFallback(topic)
                        _ayahListState.value = AyahListUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                val rawJson = researchAi.fetchAyahListJson(topic)
                val parsed = ResearchJsonCodec.parseAyahList(rawJson)
                if (parsed.ayahs.isEmpty()) {
                    if (_selectedQuranTopic.value?.id == topic.id) {
                        val fallback = LocalKnowledgeFallbackEngine.buildTopicAyahsFallback(topic)
                        _ayahListState.value = AyahListUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "TOPIC",
                    title = "${topic.titleBn} • কুরআনের আয়াত",
                    searchText = "${topic.titleBn} ${topic.titleEn} ${topic.keyRef}",
                    payload = rawJson
                )
                if (_selectedQuranTopic.value?.id == topic.id) {
                    _ayahListState.value = AyahListUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Ayah list timed out for ${topic.id}", e)
                if (_selectedQuranTopic.value?.id == topic.id) {
                    val fallback = LocalKnowledgeFallbackEngine.buildTopicAyahsFallback(topic)
                    _ayahListState.value = AyahListUiState.Success(fallback, fromCache = true)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Ayah list failed for ${topic.id}", e)
                if (_selectedQuranTopic.value?.id == topic.id) {
                    val fallback = LocalKnowledgeFallbackEngine.buildTopicAyahsFallback(topic)
                    _ayahListState.value = AyahListUiState.Success(fallback, fromCache = true)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
                }
            }
        }
    }

    private fun loadTopicOtherReligions(topic: QuranTopicItem, forceRefresh: Boolean) {
        if (!forceRefresh && _otherReligionsState.value is OtherReligionsUiState.Success) return
        if (_otherReligionsState.value is OtherReligionsUiState.Loading) return

        val cacheKey = "RELIGIONS_${topic.id}"
        viewModelScope.launch {
            _otherReligionsState.value = OtherReligionsUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ResearchJsonCodec.parseOtherReligions(cached)
                        if (parsed.references.isNotEmpty()) {
                            if (_selectedQuranTopic.value?.id == topic.id) {
                                _otherReligionsState.value = OtherReligionsUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    if (_selectedQuranTopic.value?.id == topic.id) {
                        val fallback = LocalKnowledgeFallbackEngine.buildTopicOtherReligionsFallback(topic)
                        _otherReligionsState.value = OtherReligionsUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                val rawJson = researchAi.fetchOtherReligionsJson(topic)
                val parsed = ResearchJsonCodec.parseOtherReligions(rawJson)
                if (parsed.references.isEmpty()) {
                    if (_selectedQuranTopic.value?.id == topic.id) {
                        val fallback = LocalKnowledgeFallbackEngine.buildTopicOtherReligionsFallback(topic)
                        _otherReligionsState.value = OtherReligionsUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "TOPIC",
                    title = "${topic.titleBn} • অন্যান্য ধর্মগ্রন্থ",
                    searchText = "${topic.titleBn} ${topic.titleEn} ${topic.keyRef}",
                    payload = rawJson
                )
                if (_selectedQuranTopic.value?.id == topic.id) {
                    _otherReligionsState.value = OtherReligionsUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Other religions timed out for ${topic.id}", e)
                if (_selectedQuranTopic.value?.id == topic.id) {
                    val fallback = LocalKnowledgeFallbackEngine.buildTopicOtherReligionsFallback(topic)
                    _otherReligionsState.value = OtherReligionsUiState.Success(fallback, fromCache = true)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Other religions failed for ${topic.id}", e)
                if (_selectedQuranTopic.value?.id == topic.id) {
                    val fallback = LocalKnowledgeFallbackEngine.buildTopicOtherReligionsFallback(topic)
                    _otherReligionsState.value = OtherReligionsUiState.Success(fallback, fromCache = true)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
                }
            }
        }
    }

    private fun loadTopicHadiths(topic: QuranTopicItem, forceRefresh: Boolean) {
        if (!forceRefresh && _hadithListState.value is HadithListUiState.Success) return
        if (_hadithListState.value is HadithListUiState.Loading) return

        val cacheKey = "HADITHS_${topic.id}"
        viewModelScope.launch {
            _hadithListState.value = HadithListUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ResearchJsonCodec.parseHadithList(cached)
                        if (parsed.hadiths.isNotEmpty()) {
                            if (_selectedQuranTopic.value?.id == topic.id) {
                                _hadithListState.value = HadithListUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    if (_selectedQuranTopic.value?.id == topic.id) {
                        val fallback = LocalKnowledgeFallbackEngine.buildTopicHadithsFallback(topic)
                        _hadithListState.value = HadithListUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                val rawJson = researchAi.fetchHadithListJson(topic)
                val parsed = ResearchJsonCodec.parseHadithList(rawJson)
                if (parsed.hadiths.isEmpty()) {
                    if (_selectedQuranTopic.value?.id == topic.id) {
                        val fallback = LocalKnowledgeFallbackEngine.buildTopicHadithsFallback(topic)
                        _hadithListState.value = HadithListUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "HADITH",
                    title = "${topic.titleBn} • হাদীস",
                    searchText = "${topic.titleBn} ${topic.titleEn}",
                    payload = rawJson
                )
                if (_selectedQuranTopic.value?.id == topic.id) {
                    _hadithListState.value = HadithListUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Hadith list timed out for ${topic.id}", e)
                if (_selectedQuranTopic.value?.id == topic.id) {
                    val fallback = LocalKnowledgeFallbackEngine.buildTopicHadithsFallback(topic)
                    _hadithListState.value = HadithListUiState.Success(fallback, fromCache = true)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Hadith list failed for ${topic.id}", e)
                if (_selectedQuranTopic.value?.id == topic.id) {
                    val fallback = LocalKnowledgeFallbackEngine.buildTopicHadithsFallback(topic)
                    _hadithListState.value = HadithListUiState.Success(fallback, fromCache = true)
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
                }
            }
        }
    }

    fun selectTafsirScholar(scholar: TafsirScholar) {
        if (_selectedTafsirScholar.value.id == scholar.id) return
        _selectedTafsirScholar.value = scholar
        val ayah = _selectedAyahForTafsir.value
        if (ayah != null) {
            openAyahTafsir(ayah, forceRefresh = false)
        }
    }

    fun openAyahTafsir(
        ayah: QuranAyahEntry,
        forceRefresh: Boolean = false,
        initialTab: Int = 0
    ) {
        val topicTitle = _selectedQuranTopic.value?.titleBn ?: "সূরা ${ayah.surahNameBn}"
        val previousAyah = _selectedAyahForTafsir.value
        val isNewAyah = previousAyah == null ||
            previousAyah.surahNumber != ayah.surahNumber ||
            previousAyah.ayahNumber != ayah.ayahNumber
        _selectedAyahForTafsir.value = ayah
        _ayahTafsirInitialTab.value = initialTab.coerceIn(0, 2)
        if (isNewAyah) {
            _gradedHadithState.value = GradedHadithUiState.Idle
            _ayahOtherReligionsState.value = AllReligionsSearchUiState.Idle
            _religionDeepDiveState.value = ReligionDeepDiveUiState.Idle
        }
        if (initialTab == 2 && (isNewAyah || _ayahOtherReligionsState.value is AllReligionsSearchUiState.Idle)) {
            loadOtherReligionsForCurrentAyah(forceRefresh = forceRefresh)
        }
        val scholar = _selectedTafsirScholar.value
        val cacheKey = "TAFSIR_${scholar.id}_${ayah.surahNumber}_${ayah.ayahNumber}"

        viewModelScope.launch {
            _tafsirFromCache.value = false
            _tafsirState.value = StreamUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        if (_selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                            _tafsirFromCache.value = true
                            _tafsirState.value = StreamUiState.Success(cached)
                        }
                        return@launch
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    if (_selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                        _tafsirFromCache.value = true
                        _tafsirState.value = StreamUiState.Success(
                            LocalKnowledgeFallbackEngine.buildTafsirFallback(scholar, topicTitle, ayah)
                        )
                    }
                    return@launch
                }
                val result = scholarlySearchAi.streamTafsirByScholar(scholar, topicTitle, ayah) { partial ->
                    if (partial.isNotBlank() && _selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                        _tafsirState.value = StreamUiState.Streaming(partial)
                    }
                }
                if (result.isNotBlank()) {
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "TAFSIR",
                        title = "তাফসীর ${scholar.nameBn} • সূরা ${ayah.surahNameBn} (${ayah.ayahNumber})",
                        searchText = "${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber} $topicTitle",
                        payload = result
                    )
                    if (_selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                        _tafsirFromCache.value = false
                        _tafsirState.value = StreamUiState.Success(result)
                    }
                } else {
                    if (_selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                        _tafsirFromCache.value = true
                        _tafsirState.value = StreamUiState.Success(
                            LocalKnowledgeFallbackEngine.buildTafsirFallback(scholar, topicTitle, ayah)
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tafsir timed out for $cacheKey", e)
                if (_selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                    _tafsirFromCache.value = true
                    _tafsirState.value = StreamUiState.Success(
                        LocalKnowledgeFallbackEngine.buildTafsirFallback(scholar, topicTitle, ayah)
                    )
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "তাফসীর সারসংক্ষেপ দেখানো হচ্ছে")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tafsir failed for $cacheKey", e)
                if (_selectedAyahForTafsir.value == ayah && _selectedTafsirScholar.value.id == scholar.id) {
                    _tafsirFromCache.value = true
                    _tafsirState.value = StreamUiState.Success(
                        LocalKnowledgeFallbackEngine.buildTafsirFallback(scholar, topicTitle, ayah)
                    )
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "তাফসীর সারসংক্ষেপ দেখানো হচ্ছে")
                }
            }
        }
    }

    fun loadGradedHadithsForCurrentAyah(forceRefresh: Boolean = false) {
        val ayah = _selectedAyahForTafsir.value ?: return
        if (!forceRefresh && _gradedHadithState.value is GradedHadithUiState.Success) return
        if (_gradedHadithState.value is GradedHadithUiState.Loading) return

        val cacheKey = "GRADED_HADITH_${ayah.surahNumber}_${ayah.ayahNumber}"
        viewModelScope.launch {
            _gradedHadithState.value = GradedHadithUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ScholarlySearchJsonCodec.parseGradedHadiths(cached)
                        if (parsed.hadiths.isNotEmpty()) {
                            if (_selectedAyahForTafsir.value == ayah) {
                                _gradedHadithState.value = GradedHadithUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    if (_selectedAyahForTafsir.value == ayah) {
                        val fallback = LocalKnowledgeFallbackEngine.buildGradedHadithsFallback(ayah)
                        _gradedHadithState.value = GradedHadithUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                val rawJson = scholarlySearchAi.fetchAyahGradedHadithsJson(ayah)
                val parsed = ScholarlySearchJsonCodec.parseGradedHadiths(rawJson)
                if (parsed.hadiths.isEmpty()) {
                    if (_selectedAyahForTafsir.value == ayah) {
                        val fallback = LocalKnowledgeFallbackEngine.buildGradedHadithsFallback(ayah)
                        _gradedHadithState.value = GradedHadithUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "HADITH",
                    title = "সূরা ${ayah.surahNameBn} (${ayah.ayahNumber}) সম্পর্কিত হাদীস",
                    searchText = "${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber}",
                    payload = rawJson
                )
                if (_selectedAyahForTafsir.value == ayah) {
                    _gradedHadithState.value = GradedHadithUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Graded hadiths timed out for $cacheKey; using offline fallback", e)
                if (_selectedAyahForTafsir.value == ayah) {
                    val fallback = LocalKnowledgeFallbackEngine.buildGradedHadithsFallback(ayah)
                    _gradedHadithState.value = GradedHadithUiState.Success(fallback, fromCache = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Graded hadiths failed for $cacheKey; using offline fallback", e)
                if (_selectedAyahForTafsir.value == ayah) {
                    val fallback = LocalKnowledgeFallbackEngine.buildGradedHadithsFallback(ayah)
                    _gradedHadithState.value = GradedHadithUiState.Success(fallback, fromCache = true)
                }
            }
        }
    }

    fun loadOtherReligionsForCurrentAyah(forceRefresh: Boolean = false) {
        val ayah = _selectedAyahForTafsir.value ?: return
        if (!forceRefresh && _ayahOtherReligionsState.value is AllReligionsSearchUiState.Success) return
        if (_ayahOtherReligionsState.value is AllReligionsSearchUiState.Loading) return

        val topicTitle = _selectedQuranTopic.value?.titleBn ?: "সূরা ${ayah.surahNameBn}"
        val cacheKey = "AYAH_OTHERREL_V1_${ayah.surahNumber}_${ayah.ayahNumber}"
        viewModelScope.launch {
            _ayahOtherReligionsState.value = AllReligionsSearchUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(cached)
                        if (parsed.references.isNotEmpty() || parsed.mentionCounts.isNotEmpty()) {
                            if (_selectedAyahForTafsir.value == ayah) {
                                _ayahOtherReligionsState.value = AllReligionsSearchUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }

                // Helper to enrich with real downloaded World Scripture books on disk
                suspend fun buildEnrichedOfflineFallback(): AllReligionSearchResult {
                    val allRelRows = withContext(Dispatchers.IO) {
                        val keys = runCatching {
                            dao.getCachedKeysWithPrefix("ALLREL_SEARCH%") +
                                dao.getCachedKeysWithPrefix("AYAH_OTHERREL_%")
                        }.getOrDefault(emptyList()).distinct().take(30)
                        keys.mapNotNull { k ->
                            runCatching { dao.getCachedResearch(k) }.getOrNull()?.let { CachedResearchEntity(k, it) }
                        }
                    }
                    val base = LocalKnowledgeFallbackEngine.buildAyahOtherReligionsFallback(
                        ayah = ayah,
                        topicTitle = topicTitle,
                        cachedRoomRows = allRelRows
                    )
                    val keywords = LocalKnowledgeFallbackEngine.extractAyahSearchKeywords(ayah, topicTitle)
                    val downloadedRefs = keywords.flatMap { kw ->
                        runCatching {
                            scriptureOfflineStorage.searchAllBooksOffline(
                                query = kw,
                                dao = dao,
                                maxTotal = 12,
                                maxPerReligion = 3
                            )
                        }.getOrDefault(emptyList())
                    }.distinctBy { "${LocalKnowledgeFallbackEngine.religionFamilyKey(it.religionBn)}:${it.chapterVerseShloka.trim()}" }

                    val combinedRefs = (base.references + downloadedRefs)
                        .distinctBy { "${LocalKnowledgeFallbackEngine.religionFamilyKey(it.religionBn)}:${it.chapterVerseShloka.trim()}" }
                        .take(30)
                    val counts = LocalKnowledgeFallbackEngine.recomputeMentionCounts(base.mentionCounts, combinedRefs)
                    return base.copy(mentionCounts = counts, references = combinedRefs)
                }

                if (!networkMonitor.checkOnlineNow()) {
                    val offlineRes = buildEnrichedOfflineFallback()
                    if (_selectedAyahForTafsir.value == ayah) {
                        _ayahOtherReligionsState.value = AllReligionsSearchUiState.Success(offlineRes, fromCache = true)
                    }
                    return@launch
                }

                val rawJson = scholarlySearchAi.fetchAyahOtherReligionsJson(ayah, topicTitle)
                val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(rawJson)
                if (parsed.references.isEmpty()) {
                    val offlineRes = buildEnrichedOfflineFallback()
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "AYAH_OTHERREL",
                        title = offlineRes.topicTitleBn,
                        searchText = "${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber} ${ayah.banglaTranslation}",
                        payload = ScholarlySearchJsonCodec.encodeAllReligionsSearch(offlineRes)
                    )
                    if (_selectedAyahForTafsir.value == ayah) {
                        _ayahOtherReligionsState.value = AllReligionsSearchUiState.Success(offlineRes, fromCache = true)
                    }
                    return@launch
                }

                val keywords = LocalKnowledgeFallbackEngine.extractAyahSearchKeywords(ayah, topicTitle)
                val downloadedRefs = keywords.take(2).flatMap { kw ->
                    runCatching {
                        scriptureOfflineStorage.searchAllBooksOffline(
                            query = kw,
                            dao = dao,
                            maxTotal = 8,
                            maxPerReligion = 2
                        )
                    }.getOrDefault(emptyList())
                }
                val combinedRefs = (parsed.references + downloadedRefs)
                    .distinctBy { "${LocalKnowledgeFallbackEngine.religionFamilyKey(it.religionBn)}:${it.chapterVerseShloka.trim()}" }
                    .take(24)
                val finalCounts = LocalKnowledgeFallbackEngine.recomputeMentionCounts(parsed.mentionCounts, combinedRefs)
                val finalResult = parsed.copy(
                    topicTitleBn = parsed.topicTitleBn.ifBlank { "সূরা ${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber}" },
                    mentionCounts = finalCounts,
                    references = combinedRefs
                )
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "AYAH_OTHERREL",
                    title = finalResult.topicTitleBn,
                    searchText = "${ayah.surahNameBn} ${ayah.surahNumber}:${ayah.ayahNumber} ${ayah.banglaTranslation} ${keywords.joinToString(" ")}",
                    payload = ScholarlySearchJsonCodec.encodeAllReligionsSearch(finalResult)
                )
                if (_selectedAyahForTafsir.value == ayah) {
                    _ayahOtherReligionsState.value = AllReligionsSearchUiState.Success(finalResult, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Ayah other-religions timed out for $cacheKey; using offline fallback", e)
                if (_selectedAyahForTafsir.value == ayah) {
                    val offlineRes = LocalKnowledgeFallbackEngine.buildAyahOtherReligionsFallback(ayah, topicTitle)
                    _ayahOtherReligionsState.value = AllReligionsSearchUiState.Success(offlineRes, fromCache = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Ayah other-religions failed for $cacheKey; using offline fallback", e)
                if (_selectedAyahForTafsir.value == ayah) {
                    val offlineRes = LocalKnowledgeFallbackEngine.buildAyahOtherReligionsFallback(ayah, topicTitle)
                    _ayahOtherReligionsState.value = AllReligionsSearchUiState.Success(offlineRes, fromCache = true)
                }
            }
        }
    }

    fun openAllReligionsSearch(initialQuery: String = "") {
        religionDeepDiveJob?.cancel()
        _religionDeepDiveState.value = ReligionDeepDiveUiState.Idle
        _allReligionsInitialQuery.value = initialQuery.trim()
        if (initialQuery.isBlank()) {
            allReligionsSearchJob?.cancel()
            _allReligionsSearchState.value = AllReligionsSearchUiState.Idle
        }
        openHubTool(HubTool.ALL_RELIGIONS_SEARCH)
        if (initialQuery.isNotBlank()) {
            searchAllReligions(initialQuery)
        }
    }

    fun searchAllReligions(rawQuery: String, forceRefresh: Boolean = false) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return
        religionDeepDiveJob?.cancel()
        _religionDeepDiveState.value = ReligionDeepDiveUiState.Idle
        val normalizedQuery = BanglishSearchHelper.primaryDisplayTerm(query).ifBlank { query }
        _allReligionsInitialQuery.value = query
        val cacheKey = "ALLREL_SEARCH_V2_${normalizedQuery.lowercase()}"
        val rawCacheKey = "ALLREL_SEARCH_V2_${query.lowercase()}"
        allReligionsSearchJob?.cancel()
        allReligionsSearchJob = viewModelScope.launch {
            _allReligionsSearchState.value = AllReligionsSearchUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                        ?: getCachedFromRoomOrFirestore(rawCacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(cached)
                        if (parsed.references.isNotEmpty()) {
                            _allReligionsSearchState.value = AllReligionsSearchUiState.Success(parsed, fromCache = true)
                            return@launch
                        }
                    }

                    // Instant direct scripture reference resolution (e.g. "exodus 22:25", "যাত্রাপুস্তক ২২:২৫", "gita 2:47")
                    val resolvedRef = ScriptureReferenceResolver.resolveFromQuery(query)
                    if (resolvedRef != null) {
                        val directResult = resolveDirectScriptureReference(resolvedRef, query)
                        if (directResult != null) {
                            _allReligionsSearchState.value = AllReligionsSearchUiState.Success(
                                directResult,
                                fromCache = !networkMonitor.checkOnlineNow()
                            )
                            return@launch
                        }
                    }

                    val prebuilt = PrebuiltAllReligionsCatalog.findPrebuiltByQuery(query)
                    if (prebuilt != null) {
                        val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(prebuilt.jsonPayload)
                        if (parsed.references.isNotEmpty()) {
                            saveResearchToRoomAndFirestore(
                                cacheKey = cacheKey,
                                topicType = "ALL_RELIGIONS",
                                title = parsed.topicTitleBn.ifBlank { prebuilt.topicTitleBn },
                                searchText = "${prebuilt.topicTitleBn} ${prebuilt.aliases.joinToString(" ")} $query",
                                payload = prebuilt.jsonPayload
                            )
                            _allReligionsSearchState.value = AllReligionsSearchUiState.Success(parsed, fromCache = true)
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    serveAllReligionsDatabaseFallback(query, IllegalStateException("offline"))
                    return@launch
                }
                val rawJson = scholarlySearchAi.fetchAllReligionsSearchJson(normalizedQuery)
                val parsed = ScholarlySearchJsonCodec.parseAllReligionsSearch(rawJson)
                if (parsed.references.isEmpty()) {
                    serveAllReligionsDatabaseFallback(query, IllegalStateException("empty"))
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "ALL_RELIGIONS",
                    title = parsed.topicTitleBn.ifBlank { normalizedQuery },
                    searchText = "$query $normalizedQuery ${parsed.topicTitleBn} ${parsed.overviewBn}",
                    payload = rawJson
                )
                _allReligionsSearchState.value = AllReligionsSearchUiState.Success(parsed, fromCache = false)
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "All-religions search timed out for $cacheKey; using Firebase/local DB fallback", e)
                serveAllReligionsDatabaseFallback(query, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "All-religions search failed for $cacheKey; using Firebase/local DB fallback", e)
                serveAllReligionsDatabaseFallback(query, e)
            }
        }
    }

    private suspend fun resolveDirectScriptureReference(
        resolved: com.example.data.scriptures.ResolvedScriptureRef,
        rawQuery: String
    ): AllReligionSearchResult? = withContext(Dispatchers.IO) {
        val refs = mutableListOf<com.example.data.topics.AllReligionReferenceItem>()

        // 1) Check bundled authentic preloaded key verses first (gives rich Bengali + Islam comparison!)
        val preloaded = resolved.bookIds.flatMap { bid ->
            ScriptureReferenceResolver.findPreloadedVerse(bid, resolved.chapter, resolved.verse)
        }.distinctBy { it.verseRefBn }

        preloaded.forEach { pv ->
            refs.add(
                com.example.data.topics.AllReligionReferenceItem(
                    religionBn = pv.religionBn,
                    scriptureNameBn = pv.scriptureNameBn,
                    chapterVerseShloka = pv.verseRefBn,
                    editionPageNote = "প্রামাণিক সংরক্ষিত রেফারেন্স",
                    originalOrTranslit = pv.originalOrEnglish,
                    banglaMeaning = pv.banglaTranslation,
                    detailedExplanationBn = pv.explanationBn,
                    islamComparisonBn = pv.islamComparisonBn
                )
            )
        }

        // 2) Check downloaded file storage (+ sister books: bible_exodus <-> j_exodus) & Room fallback!
        for (bid in resolved.bookIds) {
            val payload = scriptureOfflineStorage.getChapterJson(bid, resolved.chapter, dao) ?: continue
            val verses = runCatching { WorldScripturesJsonCodec.parseBatch(payload).verses }.getOrDefault(emptyList())
            val matched = if (resolved.verse != null) {
                verses.filter {
                    ScriptureReferenceResolver.matchesExactChapterVerse(it.verseRef, resolved.chapter, resolved.verse)
                }
            } else {
                verses.take(8)
            }
            matched.forEach { v ->
                refs.add(
                    com.example.data.topics.AllReligionReferenceItem(
                        religionBn = resolved.religionBn,
                        scriptureNameBn = resolved.displayBookBn,
                        chapterVerseShloka = v.verseRef,
                        editionPageNote = "সম্পূর্ণ অফলাইন সংরক্ষিত মূল গ্রন্থ",
                        originalOrTranslit = v.originalOrTranslit,
                        banglaMeaning = v.banglaTranslation.ifBlank { v.originalOrTranslit },
                        detailedExplanationBn = v.shortExplanationBn,
                        islamComparisonBn = v.islamComparisonBn
                    )
                )
            }
            if (matched.isNotEmpty()) break
        }

        // 3) If still missing and device is online, fetch the exact chapter from Bible/World API & cache forever!
        if (refs.isEmpty() && networkMonitor.checkOnlineNow()) {
            for (bid in resolved.bookIds) {
                val book = WorldScripturesCatalog.books.firstOrNull { it.id == bid } ?: continue
                val chapter = book.chapters.firstOrNull { it.number == resolved.chapter }
                    ?: ScriptureChapter(
                        id = "${book.id}_ch_${resolved.chapter}",
                        number = resolved.chapter,
                        titleBn = "অধ্যায় ${resolved.chapter}",
                        refRangeNote = "অধ্যায় ${resolved.chapter}"
                    )
                val isBible = BibleBooksCatalog.isBibleBook(book.id)
                val fetchedJson = if (isBible) {
                    bibleApi.fetchFullChapterVersesJson(book, resolved.chapter)
                } else if (worldScriptureApi.supportsDirectApi(book.id, chapter)) {
                    worldScriptureApi.fetchFullChapterVersesJson(book, chapter)
                } else null

                if (!fetchedJson.isNullOrBlank()) {
                    scriptureOfflineStorage.saveChapter(book.id, resolved.chapter, fetchedJson, dao = dao, mirrorToRoom = false)
                    val verses = runCatching { WorldScripturesJsonCodec.parseBatch(fetchedJson).verses }.getOrDefault(emptyList())
                    val matched = if (resolved.verse != null) {
                        verses.filter {
                            ScriptureReferenceResolver.matchesExactChapterVerse(it.verseRef, resolved.chapter, resolved.verse)
                        }
                    } else verses.take(8)
                    matched.forEach { v ->
                        refs.add(
                            com.example.data.topics.AllReligionReferenceItem(
                                religionBn = resolved.religionBn,
                                scriptureNameBn = book.nameBn,
                                chapterVerseShloka = v.verseRef,
                                editionPageNote = "মূল API থেকে সংগৃহীত ও সংরক্ষিত",
                                originalOrTranslit = v.originalOrTranslit,
                                banglaMeaning = v.banglaTranslation.ifBlank { v.originalOrTranslit },
                                detailedExplanationBn = v.shortExplanationBn,
                                islamComparisonBn = v.islamComparisonBn
                            )
                        )
                    }
                    if (refs.isNotEmpty()) break
                }
            }
        }

        if (refs.isEmpty()) return@withContext null

        val refLabel = if (resolved.verse != null) {
            "${resolved.displayBookBn} ${resolved.chapter}:${resolved.verse}"
        } else {
            "${resolved.displayBookBn} অধ্যায় ${resolved.chapter}"
        }
        AllReligionSearchResult(
            topicTitleBn = refLabel,
            overviewBn = "'$rawQuery' রেফারেন্সের প্রামাণিক উদ্ধৃতি ও তুলনামূলক আলোচনা।",
            countNoteBn = "সরাসরি অধ্যায় ও শ্লোক/পদ রেফারেন্স",
            pageNoteBn = "মূল ধর্মগ্রন্থের অধ্যায় ও শ্লোক/পদ নম্বর অনুযায়ী সংগৃহীত।",
            mentionCounts = listOf(
                AllReligionMentionCount(
                    religionBn = resolved.religionBn,
                    mentionCountBn = "${refs.size}টি উদ্ধৃতি",
                    mentionCountNumeric = refs.size,
                    accuracyTypeBn = "সরাসরি রেফারেন্স",
                    primaryScripturesBn = resolved.displayBookBn,
                    locationsSummaryBn = refLabel
                )
            ),
            references = refs.distinctBy { "${it.religionBn}_${it.chapterVerseShloka}" }
        )
    }

    private suspend fun serveAllReligionsDatabaseFallback(query: String, error: Throwable) {
        // 0) Direct scripture reference (e.g. "exodus 22:25") works 100% offline!
        val resolvedRef = ScriptureReferenceResolver.resolveFromQuery(query)
        if (resolvedRef != null) {
            val direct = resolveDirectScriptureReference(resolvedRef, query)
            if (direct != null) {
                _allReligionsSearchState.value = AllReligionsSearchUiState.Success(direct, fromCache = true)
                return
            }
        }

        // 1) Safely read cached ALLREL_SEARCH_* rows one by one (never drops behind LIMIT 600!)
        val allRelRows = withContext(Dispatchers.IO) {
            val keys = runCatching { dao.getCachedKeysWithPrefix("ALLREL_SEARCH%") }.getOrDefault(emptyList())
            keys.mapNotNull { k ->
                runCatching { dao.getCachedResearch(k) }.getOrNull()?.let { CachedResearchEntity(k, it) }
            }
        }
        val cloudRepo = firestoreRepo
        val cloudDocs = if (cloudRepo != null && networkMonitor.checkOnlineNow()) {
            runCatching {
                cloudRepo.searchCachedResearch(query).getOrDefault(emptyList())
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val baseFallback = LocalKnowledgeFallbackEngine.buildAllReligionsFallback(
            query = query,
            cachedRoomRows = allRelRows,
            firestoreDocs = cloudDocs
        )

        // 2) Scan ALL downloaded World Scripture books on disk (fast pre-filtered scan across 1,250+ chapters!)
        val downloadedRefs = scriptureOfflineStorage.searchAllBooksOffline(
            query = query,
            dao = dao,
            maxTotal = 24,
            maxPerReligion = 5
        )

        val mergedFallback = if (baseFallback != null && downloadedRefs.isNotEmpty()) {
            val combinedRefs = (baseFallback.references + downloadedRefs)
                .distinctBy { "${LocalKnowledgeFallbackEngine.religionFamilyKey(it.religionBn)}:${it.chapterVerseShloka.trim()}" }
                .take(30)
            val updatedCounts = LocalKnowledgeFallbackEngine.recomputeMentionCounts(baseFallback.mentionCounts, combinedRefs)
            baseFallback.copy(mentionCounts = updatedCounts, references = combinedRefs)
        } else if (baseFallback != null) {
            baseFallback
        } else if (downloadedRefs.isNotEmpty()) {
            AllReligionSearchResult(
                topicTitleBn = query,
                overviewBn = "'$query' বিষয়ে আপনার ডাউনলোডকৃত বিভিন্ন ধর্মগ্রন্থ থেকে প্রাপ্ত অফলাইন রেফারেন্স।",
                countNoteBn = "অফলাইন সংরক্ষিত ধর্মগ্রন্থ থেকে সংকলিত",
                pageNoteBn = "সম্পূর্ণ অফলাইন সংরক্ষিত গ্রন্থ থেকে সংগৃহীত।",
                mentionCounts = LocalKnowledgeFallbackEngine.recomputeMentionCounts(emptyList(), downloadedRefs),
                references = downloadedRefs
            )
        } else null

        if (mergedFallback != null) {
            _allReligionsSearchState.value = AllReligionsSearchUiState.Success(mergedFallback, fromCache = true)
            if (error.message != "offline" && error.message != "empty") {
                _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(
                    error,
                    "সংরক্ষিত ডেটাবেজ থেকে তথ্য দেখানো হচ্ছে"
                )
            }
        } else {
            _allReligionsSearchState.value = AllReligionsSearchUiState.Error(
                LocalKnowledgeFallbackEngine.friendlyAiErrorBn(error, "সর্বধর্মীয় রেফারেন্স আনতে সমস্যা হয়েছে।")
            )
        }
    }

    fun closeReligionDeepDive() {
        religionDeepDiveJob?.cancel()
        _religionDeepDiveState.value = ReligionDeepDiveUiState.Idle
    }

    fun openReligionDeepDive(
        query: String,
        countItem: AllReligionMentionCount,
        currentResult: AllReligionSearchResult,
        forceRefresh: Boolean = false
    ) {
        val displayQuery = BanglishSearchHelper.primaryDisplayTerm(query)
            .ifBlank { currentResult.topicTitleBn.ifBlank { query } }
        val normalizedKey = "REL_DEEPDIVE_V1_${displayQuery.lowercase()}_${countItem.religionBn.lowercase()}"
        val targetFamily = LocalKnowledgeFallbackEngine.religionFamilyKey(countItem.religionBn)

        // 1) Open the detail screen INSTANTLY (0ms, zero DB/IO blocking on Main thread!)
        val seedOccurrences = currentResult.references.filter {
            LocalKnowledgeFallbackEngine.isSameReligionFamily(it.religionBn, countItem.religionBn)
        }
        val instantPreview = ReligionDeepDiveResult(
            topicTitleBn = currentResult.topicTitleBn.ifBlank { displayQuery },
            religionBn = countItem.religionBn,
            mentionCountBn = countItem.mentionCountBn,
            accuracyTypeBn = countItem.accuracyTypeBn,
            scripturesOverviewBn = buildString {
                append("${countItem.religionBn}-এ '$displayQuery' বিষয়টি ")
                if (countItem.mentionCountBn.isNotBlank()) append("${countItem.mentionCountBn} ")
                if (countItem.primaryScripturesBn.isNotBlank()) append("(${countItem.primaryScripturesBn}) ")
                append("উল্লেখিত হয়েছে।")
            },
            chapterBreakdownSummaryBn = countItem.locationsSummaryBn,
            occurrences = seedOccurrences
        )
        _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
            query = displayQuery,
            countItem = countItem,
            result = instantPreview,
            isRefreshing = true,
            fromCache = true
        )

        religionDeepDiveJob?.cancel()
        religionDeepDiveJob = viewModelScope.launch {
            var safeLocalRows: List<CachedResearchEntity> = emptyList()
            val instantLocal: ReligionDeepDiveResult = try {
                // 2) Safely read ONLY deep-dive & all-religion rows on Dispatchers.IO
                //    (NEVER call dao.getAllCachedResearch() which stalls/crashes on large downloads!)
                safeLocalRows = withContext(Dispatchers.IO) {
                    val keys = runCatching {
                        dao.getCachedKeysWithPrefix("REL_DEEPDIVE_%") +
                            dao.getCachedKeysWithPrefix("ALLREL_SEARCH%")
                    }.getOrDefault(emptyList()).distinct().take(40)
                    keys.mapNotNull { k ->
                        runCatching { dao.getCachedResearch(k) }.getOrNull()
                            ?.let { CachedResearchEntity(k, it) }
                    }
                }

                // 3) Pull real downloaded offline scripture verses specifically for this religion
                val offlineScriptureRefs = if (targetFamily != "ISLAM") {
                    runCatching {
                        scriptureOfflineStorage.searchAllBooksOffline(
                            query = displayQuery,
                            dao = dao,
                            maxTotal = 12,
                            maxPerReligion = 12,
                            religionFilter = { rel ->
                                LocalKnowledgeFallbackEngine.isSameReligionFamily(rel.labelBn, countItem.religionBn) ||
                                    (targetFamily == "JEWISH" && rel == com.example.data.scriptures.WorldReligion.CHRISTIANITY)
                            }
                        ).map { it.copy(religionBn = countItem.religionBn) }
                    }.getOrDefault(emptyList())
                } else emptyList()

                // 4) Include authentic preloaded key verses matching this religion & topic
                val preloadedRefs = runCatching {
                    ScriptureReferenceResolver.findPreloadedByTopic(displayQuery)
                        .filter { LocalKnowledgeFallbackEngine.isSameReligionFamily(it.religionBn, countItem.religionBn) }
                        .map { pv ->
                            com.example.data.topics.AllReligionReferenceItem(
                                religionBn = countItem.religionBn,
                                scriptureNameBn = pv.scriptureNameBn,
                                chapterVerseShloka = pv.verseRefBn,
                                editionPageNote = "প্রামাণিক সংরক্ষিত রেফারেন্স",
                                originalOrTranslit = pv.originalOrEnglish,
                                banglaMeaning = pv.banglaTranslation,
                                detailedExplanationBn = pv.explanationBn,
                                islamComparisonBn = pv.islamComparisonBn
                            )
                        }
                }.getOrDefault(emptyList())

                val baseLocal = withContext(Dispatchers.IO) {
                    LocalKnowledgeFallbackEngine.buildReligionDeepDiveFallback(
                        query = displayQuery,
                        religionBn = countItem.religionBn,
                        countItem = countItem,
                        initialResult = currentResult,
                        cachedRoomRows = safeLocalRows,
                        firestoreDocs = emptyList()
                    )
                }
                val mergedOcc = (baseLocal.occurrences + preloadedRefs + offlineScriptureRefs)
                    .distinctBy { "${it.scriptureNameBn.trim()}:${it.chapterVerseShloka.trim()}" }
                baseLocal.copy(occurrences = mergedOcc)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.w(TAG, "Local deep dive enrichment failed for $normalizedKey: ${e.message}", e)
                instantPreview
            }

            _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
                query = displayQuery,
                countItem = countItem,
                result = instantLocal,
                isRefreshing = true,
                fromCache = true
            )

            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(normalizedKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ScholarlySearchJsonCodec.parseReligionDeepDive(cached, countItem.religionBn)
                        if (parsed != null && parsed.occurrences.isNotEmpty()) {
                            val merged = (parsed.occurrences + instantLocal.occurrences)
                                .distinctBy { "${it.scriptureNameBn.trim()}:${it.chapterVerseShloka.trim()}" }
                            _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
                                query = displayQuery,
                                countItem = countItem,
                                result = parsed.copy(
                                    topicTitleBn = parsed.topicTitleBn.ifBlank { instantLocal.topicTitleBn },
                                    mentionCountBn = parsed.mentionCountBn.ifBlank { countItem.mentionCountBn },
                                    accuracyTypeBn = parsed.accuracyTypeBn.ifBlank { countItem.accuracyTypeBn },
                                    occurrences = merged
                                ),
                                isRefreshing = false,
                                fromCache = true,
                                statusBannerBn = "সংরক্ষিত ও অফলাইন ডেটাবেজ থেকে সম্পূর্ণ রেফারেন্স প্রদর্শিত হচ্ছে।"
                            )
                            return@launch
                        }
                    }
                }

                if (!networkMonitor.checkOnlineNow()) {
                    _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
                        query = displayQuery,
                        countItem = countItem,
                        result = instantLocal,
                        isRefreshing = false,
                        fromCache = true,
                        statusBannerBn = "অফলাইন মোড: ডাউনলোডকৃত গ্রন্থ ও সংরক্ষিত উদ্ধৃতিগুলো দেখানো হচ্ছে।"
                    )
                    return@launch
                }

                val rawJson = scholarlySearchAi.fetchReligionDeepDiveJson(
                    query = displayQuery,
                    religionBn = countItem.religionBn,
                    mentionCountHint = "${countItem.mentionCountBn} (${countItem.primaryScripturesBn})",
                    locationsHint = countItem.locationsSummaryBn
                )
                val parsed = ScholarlySearchJsonCodec.parseReligionDeepDive(rawJson, countItem.religionBn)
                if (parsed != null && parsed.occurrences.isNotEmpty()) {
                    val merged = (parsed.occurrences + instantLocal.occurrences)
                        .distinctBy { "${it.scriptureNameBn.trim()}:${it.chapterVerseShloka.trim()}" }
                    val finalResult = parsed.copy(
                        topicTitleBn = parsed.topicTitleBn.ifBlank { instantLocal.topicTitleBn },
                        mentionCountBn = parsed.mentionCountBn.ifBlank { countItem.mentionCountBn },
                        accuracyTypeBn = parsed.accuracyTypeBn.ifBlank { countItem.accuracyTypeBn },
                        scripturesOverviewBn = parsed.scripturesOverviewBn.ifBlank { instantLocal.scripturesOverviewBn },
                        chapterBreakdownSummaryBn = parsed.chapterBreakdownSummaryBn.ifBlank { instantLocal.chapterBreakdownSummaryBn },
                        occurrences = merged
                    )
                    saveResearchToRoomAndFirestore(
                        cacheKey = normalizedKey,
                        topicType = "RELIGION_DEEPDIVE",
                        title = "${finalResult.topicTitleBn} — ${countItem.religionBn}",
                        searchText = "$displayQuery ${countItem.religionBn} ${finalResult.chapterBreakdownSummaryBn}",
                        payload = rawJson
                    )
                    _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
                        query = displayQuery,
                        countItem = countItem,
                        result = finalResult,
                        isRefreshing = false,
                        fromCache = false
                    )
                } else {
                    _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
                        query = displayQuery,
                        countItem = countItem,
                        result = instantLocal,
                        isRefreshing = false,
                        fromCache = true,
                        statusBannerBn = "ডেটাবেজ ও অফলাইন সংগ্রহ থেকে প্রাপ্ত রেফারেন্সগুলো দেখানো হচ্ছে।"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Religion deep dive failed for $normalizedKey; keeping DB fallback", e)
                val cloudDocs = if (firestoreRepo != null && networkMonitor.checkOnlineNow()) {
                    runCatching {
                        firestoreRepo.searchCachedResearch(displayQuery).getOrDefault(emptyList())
                    }.getOrDefault(emptyList())
                } else {
                    emptyList()
                }
                val enrichedFallback = withContext(Dispatchers.IO) {
                    runCatching {
                        val fb = LocalKnowledgeFallbackEngine.buildReligionDeepDiveFallback(
                            query = displayQuery,
                            religionBn = countItem.religionBn,
                            countItem = countItem,
                            initialResult = currentResult,
                            cachedRoomRows = safeLocalRows,
                            firestoreDocs = cloudDocs
                        )
                        fb.copy(
                            occurrences = (fb.occurrences + instantLocal.occurrences)
                                .distinctBy { "${it.scriptureNameBn.trim()}:${it.chapterVerseShloka.trim()}" }
                        )
                    }.getOrDefault(instantLocal)
                }
                _religionDeepDiveState.value = ReligionDeepDiveUiState.Active(
                    query = displayQuery,
                    countItem = countItem,
                    result = enrichedFallback,
                    isRefreshing = false,
                    fromCache = true,
                    statusBannerBn = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(
                        e,
                        "ফায়ারবেস ও অফলাইন ডেটাবেজ থেকে সংরক্ষিত তথ্য দেখানো হচ্ছে।"
                    )
                )
            }
        }
    }

    fun closeAyahTafsir() {
        _selectedAyahForTafsir.value = null
        _tafsirState.value = StreamUiState.Idle
        _tafsirFromCache.value = false
        _gradedHadithState.value = GradedHadithUiState.Idle
        _ayahOtherReligionsState.value = AllReligionsSearchUiState.Idle
        _ayahTafsirInitialTab.value = 0
        _religionDeepDiveState.value = ReligionDeepDiveUiState.Idle
        religionDeepDiveJob?.cancel()
    }

    fun toggleBookmark(topicId: String) {
        viewModelScope.launch {
            val current = bookmarkedIds.value
            val willBookmark = !current.contains(topicId)
            val (titleBn, category) = resolveBookmarkMeta(topicId)
            if (willBookmark) {
                dao.bookmarkTopic(BookmarkedTopicEntity(topicId = topicId))
                _toastMessage.value = "বুকমার্কে সংরক্ষিত হয়েছে"
            } else {
                dao.removeBookmark(topicId)
                _toastMessage.value = "বুকমার্ক থেকে সরানো হয়েছে"
            }
            val res = firestoreRepo?.setBookmark(
                topicId = topicId,
                titleBn = titleBn,
                category = category,
                bookmarked = willBookmark
            )
            if (res?.isFailure == true) {
                Log.w(TAG, "Bookmark cloud sync deferred: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun saveQaToLibrary(question: String, answer: String, mode: String = "QA", subtitle: String = "") {
        viewModelScope.launch {
            val localId = dao.saveQa(
                SavedQaEntity(
                    question = question,
                    answer = answer,
                    mode = mode,
                    subtitle = subtitle
                )
            )
            _toastMessage.value = "সংরক্ষিত তালিকায় যুক্ত হয়েছে"
            val res = firestoreRepo?.addSavedQa(
                localRoomId = localId,
                question = question,
                answer = answer,
                mode = mode,
                subtitle = subtitle
            )
            if (res?.isFailure == true) {
                Log.w(TAG, "Saved QA cloud sync deferred: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun deleteSavedQa(id: Long) {
        viewModelScope.launch {
            val target = savedQaItems.value.firstOrNull { it.id == id }
            if (id > 0L) {
                dao.deleteSavedQa(id)
            }
            val cloudMatch = _cloudSavedQa.value.firstOrNull { doc ->
                doc.localRoomId == id ||
                    (target != null && doc.question.trim() == target.question.trim() && doc.answer.trim() == target.answer.trim())
            }
            if (cloudMatch != null) {
                firestoreRepo?.deleteSavedQa(cloudMatch.id)
            }
            _toastMessage.value = "মুছে ফেলা হয়েছে"
        }
    }

    fun analyzeSelectedTopic() {
        val topic = _selectedTopic.value ?: return
        if (_topicAnalysisState.value is StreamUiState.Loading ||
            _topicAnalysisState.value is StreamUiState.Streaming
        ) return

        val cacheKey = "COMP_TOPIC_${topic.id}"
        viewModelScope.launch {
            _topicAnalysisState.value = StreamUiState.Loading
            try {
                val cached = getCachedFromRoomOrFirestore(cacheKey)
                if (!cached.isNullOrBlank()) {
                    _topicAnalysisState.value = StreamUiState.Success(cached)
                    return@launch
                }
                if (!networkMonitor.checkOnlineNow()) {
                    _topicAnalysisState.value = StreamUiState.Success(buildComparativeTopicFallback(topic))
                    return@launch
                }
                val result = aiRepo.streamTopicAnalysis(topic) { partial ->
                    if (partial.isNotBlank()) {
                        _topicAnalysisState.value = StreamUiState.Streaming(partial)
                    }
                }
                if (result.isNotBlank()) {
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "TOPIC",
                        title = "${topic.titleBn} (${topic.titleEn})",
                        searchText = "${topic.titleBn} ${topic.titleEn} ${topic.summaryBn}",
                        payload = result
                    )
                    _topicAnalysisState.value = StreamUiState.Success(result)
                } else {
                    _topicAnalysisState.value = StreamUiState.Success(buildComparativeTopicFallback(topic))
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Topic analysis timed out; using offline synthesis", e)
                _topicAnalysisState.value = StreamUiState.Success(buildComparativeTopicFallback(topic))
                _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Topic analysis failed; using offline synthesis", e)
                _topicAnalysisState.value = StreamUiState.Success(buildComparativeTopicFallback(topic))
                _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "ডেটাবেজ থেকে দেখানো হচ্ছে")
            }
        }
    }

    private fun buildComparativeTopicFallback(topic: ComparativeTopic): String = buildString {
        appendLine("### ১. মূল সাধারণ ভিত্তি ও বিষয় সারসংক্ষেপ")
        appendLine(topic.summaryBn)
        appendLine()
        appendLine("### ২. ধর্মগ্রন্থভিত্তিক মূল উদ্ধৃতিসমূহ")
        topic.verses.forEach { v ->
            appendLine("• **${v.tradition.labelBn} (${v.reference}):** ${v.bengaliTranslation}")
            if (v.note.isNotBlank()) appendLine("  *ব্যাখ্যা:* ${v.note}")
        }
        appendLine()
        appendLine("### ৩. ইসলামি ও তুলনামূলক পর্যালোচনা")
        appendLine(topic.synthesisBn)
    }.trim()

    fun updateQaInput(text: String) {
        _qaInput.value = text
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
        aiHistory.clear()
        _isQaBusy.value = false
    }

    fun askScholarlyQuestion(questionOverride: String? = null) {
        val question = (questionOverride ?: _qaInput.value).trim()
        if (question.isEmpty() || _isQaBusy.value) return

        _qaInput.value = ""
        _isQaBusy.value = true

        val userMsgId = UUID.randomUUID().toString()
        val botMsgId = UUID.randomUUID().toString()

        _chatMessages.update {
            it + ChatMessage(id = userMsgId, isUser = true, text = question) +
                ChatMessage(id = botMsgId, isUser = false, text = "", isStreaming = true)
        }

        val historySnapshot = aiHistory.toList()
        val cacheKey = "QA_${abs(question.lowercase().hashCode())}"

        viewModelScope.launch {
            try {
                val cached = getCachedFromRoomOrFirestore(cacheKey)
                if (!cached.isNullOrBlank() && historySnapshot.isEmpty()) {
                    aiHistory.add(content("user") { text(question) })
                    aiHistory.add(content("model") { text(cached) })
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == botMsgId) msg.copy(text = cached, isStreaming = false, isError = false)
                            else msg
                        }
                    }
                    return@launch
                }
                if (!networkMonitor.checkOnlineNow()) {
                    serveQaDatabaseFallback(botMsgId, question, IllegalStateException("offline"))
                    return@launch
                }

                val reply = aiRepo.streamScholarlyAnswer(
                    history = historySnapshot,
                    userQuestion = question,
                    onChunk = { partial ->
                        _chatMessages.update { list ->
                            list.map { msg ->
                                if (msg.id == botMsgId) {
                                    msg.copy(text = partial, isStreaming = true, isError = false)
                                } else {
                                    msg
                                }
                            }
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "QA",
                        title = question.take(180),
                        searchText = question,
                        payload = reply
                    )
                    aiHistory.add(content("user") { text(question) })
                    aiHistory.add(content("model") { text(reply) })
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == botMsgId) {
                                msg.copy(text = reply, isStreaming = false, isError = false)
                            } else {
                                msg
                            }
                        }
                    }
                } else {
                    serveQaDatabaseFallback(botMsgId, question, IllegalStateException("Empty reply"))
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Scholarly Q&A timed out; serving Firebase/local DB fallback", e)
                serveQaDatabaseFallback(botMsgId, question, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Scholarly Q&A failed; serving Firebase/local DB fallback", e)
                serveQaDatabaseFallback(botMsgId, question, e)
            } finally {
                _isQaBusy.value = false
            }
        }
    }

    private suspend fun serveQaDatabaseFallback(botMsgId: String, question: String, error: Throwable) {
        val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
        val cloudRepo = firestoreRepo
        val cloudDocs = if (cloudRepo != null && networkMonitor.checkOnlineNow()) {
            runCatching {
                cloudRepo.searchCachedResearch(question).getOrDefault(emptyList())
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val dbAnswer = LocalKnowledgeFallbackEngine.buildQaFallback(
            question = question,
            cachedRows = localRows,
            firestoreDocs = cloudDocs
        )
        _chatMessages.update { list ->
            list.map { msg ->
                if (msg.id == botMsgId) {
                    msg.copy(text = dbAnswer, isStreaming = false, isError = false)
                } else msg
            }
        }
        if (error.message != "offline") {
            _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(
                error,
                "ডেটাবেজ থেকে উত্তর দেখানো হচ্ছে"
            )
        }
    }

    fun selectAudience(audience: DialogueAudience) {
        _selectedAudience.value = audience
    }

    fun selectTone(tone: DialogueTone) {
        _selectedTone.value = tone
    }

    fun updateDialogueInput(text: String) {
        _dialogueInput.value = text
    }

    fun generateDialogue(statementOverride: String? = null) {
        val statement = (statementOverride ?: _dialogueInput.value).trim()
        if (statement.isEmpty() || _dialogueState.value is DialogueUiState.Loading) return

        if (statementOverride != null) {
            _dialogueInput.value = statementOverride
        }
        val audience = _selectedAudience.value
        val tone = _selectedTone.value
        val cacheKey = "DIALOGUE_${audience.name}_${tone.name}_${abs(statement.lowercase().hashCode())}"

        viewModelScope.launch {
            _dialogueState.value = DialogueUiState.Loading
            try {
                val cached = getCachedFromRoomOrFirestore(cacheKey)
                if (!cached.isNullOrBlank()) {
                    val json = JSONObject(cached)
                    val refsArr = json.optJSONArray("scripturalReferences")
                    val refs = if (refsArr != null) {
                        (0 until refsArr.length()).mapNotNull { i -> refsArr.optString(i).takeIf { it.isNotBlank() } }
                    } else emptyList()
                    _dialogueState.value = DialogueUiState.Success(
                        response = DialogueResponse(
                            openingBridge = json.optString("openingBridge"),
                            scripturalReferences = refs,
                            logicalResponse = json.optString("logicalResponse"),
                            followUpQuestion = json.optString("followUpQuestion"),
                            etiquetteTip = json.optString("etiquetteTip")
                        ),
                        originalStatement = statement
                    )
                    return@launch
                }
                if (!networkMonitor.checkOnlineNow()) {
                    serveDialogueDatabaseFallback(audience, statement, IllegalStateException("offline"))
                    return@launch
                }

                val response = aiRepo.generateDialogueResponse(audience, tone, statement)
                val payload = JSONObject().apply {
                    put("openingBridge", response.openingBridge)
                    put("scripturalReferences", JSONArray(response.scripturalReferences))
                    put("logicalResponse", response.logicalResponse)
                    put("followUpQuestion", response.followUpQuestion)
                    put("etiquetteTip", response.etiquetteTip)
                }.toString()
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "DIALOGUE",
                    title = "${audience.labelBn} • ${statement.take(120)}",
                    searchText = "${audience.labelBn} ${tone.labelBn} $statement",
                    payload = payload
                )
                _dialogueState.value = DialogueUiState.Success(
                    response = response,
                    originalStatement = statement
                )
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Dialogue timed out; using database fallback", e)
                serveDialogueDatabaseFallback(audience, statement, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Dialogue failed; using database fallback", e)
                serveDialogueDatabaseFallback(audience, statement, e)
            }
        }
    }

    private suspend fun serveDialogueDatabaseFallback(
        audience: DialogueAudience,
        statement: String,
        error: Throwable
    ) {
        val localRows = runCatching { dao.getAllCachedResearch() }.getOrDefault(emptyList())
        val cloudRepo = firestoreRepo
        val cloudDocs = if (cloudRepo != null && networkMonitor.checkOnlineNow()) {
            runCatching {
                cloudRepo.searchCachedResearch(statement).getOrDefault(emptyList())
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val dbAnswer = LocalKnowledgeFallbackEngine.buildQaFallback(statement, localRows, cloudDocs)
        val response = DialogueResponse(
            openingBridge = "আপনার চিন্তার প্রশংসা করি; ${audience.labelBn} দৃষ্টিভঙ্গির সাথে শ্রদ্ধাশীল ও যৌক্তিক আলোচনায় আসুন।",
            scripturalReferences = listOf(
                "পবিত্র কুরআন (সূরা আন-নাহল ১৬:১২৫): হিকমত ও উত্তম উপদেশের মাধ্যমে আহ্বান।",
                "পবিত্র কুরআন (সূরা আল-ইমরান ৩:৬৪): সাধারণ সত্যের ভিত্তিতে ঐক্যবদ্ধ সংলাপ।"
            ),
            logicalResponse = dbAnswer,
            followUpQuestion = "আপনি কি মূল ধর্মগ্রন্থের উদ্ধৃতির আলোকে এই বিষয়টি আরেকটু গভীরভাবে দেখতে চান?",
            etiquetteTip = "তর্কের চেয়ে ভালোবাসা, ধৈর্য ও প্রামাণিক উদ্ধৃতিকে অগ্রাধিকার দিন।"
        )
        _dialogueState.value = DialogueUiState.Success(response = response, originalStatement = statement)
        if (error.message != "offline") {
            _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(
                error,
                "ডেটাবেজ থেকে সংলাপ দেখানো হচ্ছে"
            )
        }
    }

    fun continueDialogueInQa(question: String) {
        navigateTo(AppDestination.QA)
        askScholarlyQuestion(question)
    }

    // World Scriptures Library Actions
    fun openWorldScriptureBook(book: WorldScriptureBook) {
        _selectedWorldBook.value = book
        _selectedWorldChapter.value = null
        _worldSearchQuery.value = ""
        _isWorldSearchMode.value = false
        _worldBatchState.value = ScriptureBatchUiState.Idle
        _isWorldLoadingMore.value = false
        _selectedWorldVerse.value = null
        _selectedBookDownloadedChapters.value = emptySet()
        worldBatchIndex = 1
        viewModelScope.launch(Dispatchers.IO) {
            val chSet = runCatching { scriptureOfflineStorage.getDownloadedChaptersForBook(book.id) }.getOrDefault(emptySet())
            if (_selectedWorldBook.value?.id == book.id) {
                _selectedBookDownloadedChapters.value = chSet
            }
        }
    }

    fun closeWorldScriptureBook() {
        worldEnrichJob?.cancel()
        activeWorldCacheKey = null
        fullWorldVerses = emptyList()
        _selectedWorldVerse.value = null
        _selectedWorldChapter.value = null
        _isWorldSearchMode.value = false
        _worldSearchQuery.value = ""
        _worldBatchState.value = ScriptureBatchUiState.Idle
        _selectedWorldBook.value = null
    }

    fun updateWorldSearchQuery(q: String) {
        _worldSearchQuery.value = q
    }

    fun clearWorldChapterOrSearch() {
        worldEnrichJob?.cancel()
        activeWorldCacheKey = null
        fullWorldVerses = emptyList()
        _selectedWorldVerse.value = null
        _selectedWorldChapter.value = null
        _isWorldSearchMode.value = false
        _worldBatchState.value = ScriptureBatchUiState.Idle
        _isWorldLoadingMore.value = false
        worldBatchIndex = 1
    }

    fun openWorldScriptureChapter(chapter: ScriptureChapter, forceRefresh: Boolean = false) {
        val book = _selectedWorldBook.value ?: return
        worldEnrichJob?.cancel()
        _selectedWorldChapter.value = chapter
        _isWorldSearchMode.value = false
        _isWorldLoadingMore.value = false
        worldBatchIndex = 1
        fullWorldVerses = emptyList()
        val isBible = BibleBooksCatalog.isBibleBook(book.id)
        val isDirectWorldApi = !isBible && worldScriptureApi.supportsDirectApi(book.id, chapter)
        val cacheKey = when {
            isBible -> "WBIBLE_${book.id}_${chapter.number}"
            isDirectWorldApi -> "WAPI_${book.id}_${chapter.number}"
            else -> "WSCR_${book.id}_${chapter.id}_b1"
        }

        viewModelScope.launch {
            _worldBatchState.value = ScriptureBatchUiState.Loading
            try {
                if (!forceRefresh) {
                    val fileCached = scriptureOfflineStorage.getChapterJson(book.id, chapter.number, dao)
                    val cached = fileCached ?: getCachedFromRoomOrFirestore(cacheKey)
                    val isStubUpgradeNeeded = isDirectWorldApi &&
                        networkMonitor.checkOnlineNow() &&
                        !scriptureOfflineStorage.hasRealApiChapter(book.id, chapter.number)
                    if (!cached.isNullOrBlank() && !isStubUpgradeNeeded) {
                        val parsed = WorldScripturesJsonCodec.parseBatch(cached)
                        if (parsed.verses.isNotEmpty()) {
                            if (fileCached.isNullOrBlank()) {
                                scriptureOfflineStorage.saveChapter(book.id, chapter.number, cached)
                            }
                            if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                                fullWorldVerses = parsed.verses
                                activeWorldCacheKey = cacheKey
                                _worldBatchState.value = ScriptureBatchUiState.Success(parsed, fromCache = true)
                                if ((isBible || isDirectWorldApi) && parsed.verses.any { it.banglaTranslation.isBlank() }) {
                                    enrichBibleVersesInBackground(book, cacheKey)
                                }
                            }
                            return@launch
                        }
                    }
                }

                if (!networkMonitor.checkOnlineNow()) {
                    val fallback = LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, chapter)
                    if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                        fullWorldVerses = fallback.verses
                        _worldBatchState.value = ScriptureBatchUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }

                // For all 66 Bible books: fetch 100% of chapter verses in exact canonical order (0 missed verses!)
                if (isBible) {
                    val apiJson = bibleApi.fetchFullChapterVersesJson(book, chapter.number)
                    if (!apiJson.isNullOrBlank()) {
                        val parsed = WorldScripturesJsonCodec.parseBatch(apiJson)
                        if (parsed.verses.isNotEmpty()) {
                            scriptureOfflineStorage.saveChapter(book.id, chapter.number, apiJson)
                            saveResearchToRoomAndFirestore(
                                cacheKey = cacheKey,
                                topicType = "SCRIPTURE",
                                title = "${book.nameBn} • ${chapter.titleBn}",
                                searchText = "${book.nameBn} ${book.originalName} ${chapter.titleBn}",
                                payload = apiJson
                            )
                            if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                                fullWorldVerses = parsed.verses
                                activeWorldCacheKey = cacheKey
                                _worldBatchState.value = ScriptureBatchUiState.Success(parsed, fromCache = false)
                                enrichBibleVersesInBackground(book, cacheKey)
                            }
                            return@launch
                        }
                    }
                }

                // For Judaism Tanakh/Pirkei Avot, Bhagavad Gita, Dhammapada Vaggas, and Sikh Angs:
                // fetch 100% of canonical verses sequentially from open repositories, then translate in background
                if (isDirectWorldApi) {
                    val apiJson = worldScriptureApi.fetchFullChapterVersesJson(book, chapter)
                    if (!apiJson.isNullOrBlank()) {
                        val parsed = WorldScripturesJsonCodec.parseBatch(apiJson)
                        if (parsed.verses.isNotEmpty()) {
                            scriptureOfflineStorage.saveChapter(book.id, chapter.number, apiJson)
                            saveResearchToRoomAndFirestore(
                                cacheKey = cacheKey,
                                topicType = "SCRIPTURE",
                                title = "${book.nameBn} • ${chapter.titleBn}",
                                searchText = "${book.nameBn} ${book.originalName} ${chapter.titleBn}",
                                payload = apiJson
                            )
                            if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                                fullWorldVerses = parsed.verses
                                activeWorldCacheKey = cacheKey
                                _worldBatchState.value = ScriptureBatchUiState.Success(parsed, fromCache = false)
                                enrichBibleVersesInBackground(book, cacheKey)
                            }
                            return@launch
                        }
                    }
                }

                val rawJson = worldScripturesAi.fetchChapterVersesJson(book, chapter, 1, emptyList())
                val parsed = WorldScripturesJsonCodec.parseBatch(rawJson)
                if (parsed.verses.isEmpty()) {
                    val fallback = LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, chapter)
                    if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                        fullWorldVerses = fallback.verses
                        _worldBatchState.value = ScriptureBatchUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                scriptureOfflineStorage.saveChapter(book.id, chapter.number, rawJson)
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "SCRIPTURE",
                    title = "${book.nameBn} • ${chapter.titleBn}",
                    searchText = "${book.nameBn} ${book.originalName} ${chapter.titleBn}",
                    payload = rawJson
                )
                if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                    fullWorldVerses = parsed.verses
                    _worldBatchState.value = ScriptureBatchUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "World scripture chapter timed out for $cacheKey; using offline fallback", e)
                val fallback = LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, chapter)
                if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                    fullWorldVerses = fallback.verses
                    _worldBatchState.value = ScriptureBatchUiState.Success(fallback, fromCache = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "World scripture chapter failed for $cacheKey; using offline fallback", e)
                val fallback = LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, chapter)
                if (_selectedWorldBook.value?.id == book.id && _selectedWorldChapter.value?.id == chapter.id) {
                    fullWorldVerses = fallback.verses
                    _worldBatchState.value = ScriptureBatchUiState.Success(fallback, fromCache = true)
                }
            }
        }
    }

    private fun enrichBibleVersesInBackground(book: WorldScriptureBook, cacheKey: String) {
        if (!networkMonitor.checkOnlineNow()) return
        val pending = fullWorldVerses.filter { it.banglaTranslation.isBlank() }
        if (pending.isEmpty()) return

        worldEnrichJob?.cancel()
        worldEnrichJob = viewModelScope.launch {
            try {
                for (chunk in pending.chunked(8)) {
                    if (activeWorldCacheKey != cacheKey) return@launch
                    val updates = worldScripturesAi.enrichScriptureVersesBn(book, chunk)
                    if (updates.isEmpty() || activeWorldCacheKey != cacheKey) continue

                    fullWorldVerses = fullWorldVerses.map { v ->
                        val u = updates[v.verseRef] ?: return@map v
                        val (bn, exp, comp) = u
                        v.copy(
                            banglaTranslation = if (v.banglaTranslation.isBlank() && bn.isNotBlank()) bn else v.banglaTranslation,
                            shortExplanationBn = if (v.shortExplanationBn.isBlank() && exp.isNotBlank()) exp else v.shortExplanationBn,
                            islamComparisonBn = if (v.islamComparisonBn.isBlank() && comp.isNotBlank()) comp else v.islamComparisonBn
                        )
                    }

                    val cur = _worldBatchState.value as? ScriptureBatchUiState.Success ?: return@launch
                    val updatedBatch = cur.result.copy(verses = fullWorldVerses)
                    _worldBatchState.value = cur.copy(result = updatedBatch)

                    val serialized = WorldScripturesJsonCodec.serializeBatch(updatedBatch)
                    val chNo = _selectedWorldChapter.value?.number
                    if (chNo != null) {
                        scriptureOfflineStorage.saveChapter(book.id, chNo, serialized)
                    }
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "SCRIPTURE",
                        title = "${book.nameBn} • সমৃদ্ধ পাঠ",
                        searchText = book.nameBn,
                        payload = serialized
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Scripture enrichment stopped for $cacheKey: ${e.message}")
            }
        }
    }

    fun loadMoreWorldScriptureVerses() {
        val book = _selectedWorldBook.value ?: return
        val chapter = _selectedWorldChapter.value ?: return
        val current = _worldBatchState.value as? ScriptureBatchUiState.Success ?: return
        if (_isWorldLoadingMore.value) return
        val nextBatch = worldBatchIndex + 1
        val shownRefs = current.result.verses.map { it.verseRef }.filter { it.isNotBlank() }

        viewModelScope.launch {
            _isWorldLoadingMore.value = true
            try {
                val rawJson = worldScripturesAi.fetchChapterVersesJson(book, chapter, nextBatch, shownRefs)
                val parsed = WorldScripturesJsonCodec.parseBatch(rawJson)
                if (parsed.verses.isNotEmpty() &&
                    _selectedWorldBook.value?.id == book.id &&
                    _selectedWorldChapter.value?.id == chapter.id
                ) {
                    val existing = current.result.verses.map { it.verseRef }.toSet()
                    val fresh = parsed.verses.filter { it.verseRef !in existing }
                    if (fresh.isNotEmpty()) {
                        worldBatchIndex = nextBatch
                        val merged = current.result.copy(verses = current.result.verses + fresh)
                        _worldBatchState.value = ScriptureBatchUiState.Success(merged, fromCache = false)
                        val serialized = WorldScripturesJsonCodec.serializeBatch(merged)
                        dao.putCachedResearch(
                            CachedResearchEntity(cacheKey = "WSCR_${book.id}_${chapter.id}_b1", payload = serialized)
                        )
                    } else {
                        _toastMessage.value = "এই ব্যাচে নতুন উদ্ধৃতি পাওয়া যায়নি"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Load more world verses failed", e)
                _toastMessage.value = "আরও উদ্ধৃতি আনতে সমস্যা হয়েছে"
            } finally {
                _isWorldLoadingMore.value = false
            }
        }
    }

    fun searchInWorldScriptureBook(forceRefresh: Boolean = false) {
        val book = _selectedWorldBook.value ?: return
        val query = _worldSearchQuery.value.trim()
        if (query.isEmpty()) return
        _selectedWorldChapter.value = null
        _isWorldSearchMode.value = true
        val normalizedKey = NumberSearchHelper.toAscii(query).lowercase().trim()
        val cacheKey = "WSCR_SEARCH_${book.id}_$normalizedKey"
        val (targetChapter, targetVerse) = NumberSearchHelper.extractChapterAndVerse(query)

        viewModelScope.launch {
            _worldBatchState.value = ScriptureBatchUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = WorldScripturesJsonCodec.parseBatch(cached)
                        if (parsed.verses.isNotEmpty()) {
                            if (_selectedWorldBook.value?.id == book.id && _isWorldSearchMode.value) {
                                fullWorldVerses = parsed.verses
                                _worldBatchState.value = ScriptureBatchUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }

                    // For numeric/chapter:verse searches (e.g. "22:25", "২২:২৫"), check local chapter + sister books FIRST!
                    if (targetChapter != null) {
                        val localHit = findExactChapterVerseLocally(book, targetChapter, targetVerse)
                        if (localHit != null) {
                            if (_selectedWorldBook.value?.id == book.id && _isWorldSearchMode.value) {
                                fullWorldVerses = localHit.verses
                                _worldBatchState.value = ScriptureBatchUiState.Success(localHit, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    serveOfflineWorldScriptureSearch(book, query)
                    return@launch
                }

                // Online direct API lookup for chapter:verse queries (e.g. Exodus 22:25 -> fetches full chapter 22 & caches forever!)
                if (targetChapter != null) {
                    val chObj = book.chapters.firstOrNull { it.number == targetChapter }
                        ?: ScriptureChapter(
                            id = "${book.id}_ch_$targetChapter",
                            number = targetChapter,
                            titleBn = "অধ্যায় $targetChapter",
                            refRangeNote = "অধ্যায় $targetChapter"
                        )
                    val isBible = BibleBooksCatalog.isBibleBook(book.id)
                    val apiJson = if (isBible) {
                        bibleApi.fetchFullChapterVersesJson(book, targetChapter)
                    } else if (worldScriptureApi.supportsDirectApi(book.id, chObj)) {
                        worldScriptureApi.fetchFullChapterVersesJson(book, chObj)
                    } else null

                    if (!apiJson.isNullOrBlank()) {
                        scriptureOfflineStorage.saveChapter(book.id, targetChapter, apiJson)
                        val exactResult = findExactChapterVerseLocally(book, targetChapter, targetVerse)
                        if (exactResult != null) {
                            if (_selectedWorldBook.value?.id == book.id && _isWorldSearchMode.value) {
                                fullWorldVerses = exactResult.verses
                                _worldBatchState.value = ScriptureBatchUiState.Success(exactResult, fromCache = false)
                            }
                            return@launch
                        }
                    }
                }

                val rawJson = worldScripturesAi.searchBookVersesJson(book, query)
                val parsed = WorldScripturesJsonCodec.parseBatch(rawJson)
                if (parsed.verses.isEmpty()) {
                    serveOfflineWorldScriptureSearch(book, query)
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "SCRIPTURE",
                    title = "${book.nameBn} • $query",
                    searchText = "${book.nameBn} $query",
                    payload = rawJson
                )
                if (_selectedWorldBook.value?.id == book.id && _isWorldSearchMode.value) {
                    fullWorldVerses = parsed.verses
                    _worldBatchState.value = ScriptureBatchUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                serveOfflineWorldScriptureSearch(book, query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                serveOfflineWorldScriptureSearch(book, query)
            }
        }
    }

    private suspend fun findExactChapterVerseLocally(
        book: WorldScriptureBook,
        targetChapter: Int,
        targetVerse: Int?
    ): ScriptureChapterBatchResult? =
        scriptureOfflineStorage.findExactChapterVerse(book, targetChapter, targetVerse, dao)

    private suspend fun serveOfflineWorldScriptureSearch(book: WorldScriptureBook, query: String) {
        val (targetChapter, targetVerse) = NumberSearchHelper.extractChapterAndVerse(query)
        val terms = BanglishSearchHelper.expandSearchTerms(query)

        // 1) Exact chapter:verse lookup (file storage + sister books + preloaded key verses like Exodus 22:25!)
        if (targetChapter != null) {
            val exactLocal = findExactChapterVerseLocally(book, targetChapter, targetVerse)
            if (exactLocal != null) {
                if (_selectedWorldBook.value?.id == book.id && _isWorldSearchMode.value) {
                    fullWorldVerses = exactLocal.verses
                    _worldBatchState.value = ScriptureBatchUiState.Success(exactLocal, fromCache = true)
                }
                return
            }
        }

        // 2) Streaming pre-filtered search across ALL downloaded chapters of this book (+ sister books)
        val matchedVerses = scriptureOfflineStorage.searchBookOffline(
            book = book,
            query = query,
            targetChapter = targetChapter,
            targetVerse = targetVerse,
            dao = dao,
            maxResults = 60
        )

        val result = if (matchedVerses.isNotEmpty()) {
            val sortedMatches = if (targetVerse != null || targetChapter != null) {
                matchedVerses.sortedByDescending { v ->
                    when {
                        targetVerse != null && targetChapter != null &&
                            ScriptureReferenceResolver.matchesExactChapterVerse(v.verseRef, targetChapter, targetVerse) -> 3
                        targetVerse != null && NumberSearchHelper.matchesNumber(v.verseRef, targetVerse) -> 2
                        targetChapter != null && ScriptureReferenceResolver.matchesChapterOnly(v.verseRef, v.chapterTitleBn, targetChapter) -> 1
                        else -> 0
                    }
                }
            } else matchedVerses

            ScriptureChapterBatchResult(
                summaryBn = "${book.nameBn}-এ '$query' অনুসন্ধানে অফলাইন ডেটাবেজ থেকে প্রাপ্ত ${sortedMatches.size}টি শ্লোক/উদ্ধৃতি।",
                editionNoteBn = "সম্পূর্ণ অফলাইন সংরক্ষিত ডেটাবেজ",
                verses = sortedMatches.take(60)
            )
        } else {
            val ch = if (targetChapter != null) {
                book.chapters.firstOrNull { it.number == targetChapter }
            } else {
                book.chapters.firstOrNull { ch ->
                    BanglishSearchHelper.matches("${ch.number} ${ch.titleBn} ${ch.refRangeNote}", terms)
                }
            }
            val topicFallback = LocalKnowledgeFallbackEngine.buildWorldScriptureSearchFallback(book, query)
            if (ch != null && topicFallback.verses.size <= 1) {
                LocalKnowledgeFallbackEngine.buildWorldScriptureChapterFallback(book, ch)
            } else {
                topicFallback
            }
        }

        if (_selectedWorldBook.value?.id == book.id && _isWorldSearchMode.value) {
            fullWorldVerses = result.verses
            _worldBatchState.value = ScriptureBatchUiState.Success(result, fromCache = true)
        }
    }

    fun refreshCurrentWorldScriptureView() {
        val chapter = _selectedWorldChapter.value
        if (chapter != null) openWorldScriptureChapter(chapter, forceRefresh = true)
        else if (_isWorldSearchMode.value) searchInWorldScriptureBook(forceRefresh = true)
    }

    fun openWorldVerseDetail(verse: ScriptureVerseItem, forceRefresh: Boolean = false) {
        val book = _selectedWorldBook.value ?: return
        val prevVerse = _selectedWorldVerse.value
        _selectedWorldVerse.value = verse
        if (prevVerse == null || prevVerse.verseRef != verse.verseRef) {
            resetCrossRefState()
        }
        val cacheKey = "WSCR_SHARH_${book.id}_${verse.verseRef.lowercase()}"
        val canonXrefKey = com.example.data.scriptures.OfflineCrossRefEngine.canonicalCacheKey(book.nameBn, verse.verseRef)
            ?: "XREF_${book.nameBn}_${verse.verseRef}".lowercase()
        // Preload instant offline cross-ref immediately when offline so Tab 1 & Tab 2 open with zero flicker
        if (!networkMonitor.checkOnlineNow() && _crossRefState.value is CrossRefUiState.Idle) {
            val preloadedXref = com.example.data.scriptures.OfflineCrossRefEngine.matchTopic(
                sourceReligionBn = book.religion.labelBn,
                sourceBookBn = book.nameBn,
                sourceRef = verse.verseRef,
                sourceMeaningBn = verse.banglaTranslation,
                sourceOriginalText = verse.originalOrTranslit
            )
            activeCrossRefKey = canonXrefKey
            _crossRefState.value = CrossRefUiState.Success(preloadedXref, fromCache = true)
        }
        viewModelScope.launch {
            _worldVerseSharhFromCache.value = false
            _worldVerseSharhState.value = StreamUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        if (_selectedWorldVerse.value == verse) {
                            _worldVerseSharhFromCache.value = true
                            _worldVerseSharhState.value = StreamUiState.Success(cached)
                        }
                        return@launch
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    if (_selectedWorldVerse.value == verse) {
                        _worldVerseSharhFromCache.value = true
                        _worldVerseSharhState.value = StreamUiState.Success(buildWorldVerseFallbackSharh(book, verse))
                    }
                    return@launch
                }
                val result = worldScripturesAi.streamVerseExplanation(book, verse) { partial ->
                    if (partial.isNotBlank() && _selectedWorldVerse.value == verse) {
                        _worldVerseSharhState.value = StreamUiState.Streaming(partial)
                    }
                }
                if (result.isNotBlank()) {
                    saveResearchToRoomAndFirestore(
                        cacheKey = cacheKey,
                        topicType = "SCRIPTURE",
                        title = "${book.nameBn} • ${verse.verseRef} ব্যাখ্যা",
                        searchText = "${book.nameBn} ${verse.verseRef} ${verse.banglaTranslation.take(200)}",
                        payload = result
                    )
                    if (_selectedWorldVerse.value == verse) {
                        _worldVerseSharhFromCache.value = false
                        _worldVerseSharhState.value = StreamUiState.Success(result)
                    }
                } else if (_selectedWorldVerse.value == verse) {
                    _worldVerseSharhFromCache.value = true
                    _worldVerseSharhState.value = StreamUiState.Success(buildWorldVerseFallbackSharh(book, verse))
                }
            } catch (e: TimeoutCancellationException) {
                if (_selectedWorldVerse.value == verse) {
                    _worldVerseSharhFromCache.value = true
                    _worldVerseSharhState.value = StreamUiState.Success(buildWorldVerseFallbackSharh(book, verse))
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "সংরক্ষিত ব্যাখ্যা দেখানো হচ্ছে")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_selectedWorldVerse.value == verse) {
                    _worldVerseSharhFromCache.value = true
                    _worldVerseSharhState.value = StreamUiState.Success(buildWorldVerseFallbackSharh(book, verse))
                    _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "সংরক্ষিত ব্যাখ্যা দেখানো হচ্ছে")
                }
            }
        }
    }

    private fun buildWorldVerseFallbackSharh(book: WorldScriptureBook, verse: ScriptureVerseItem): String = buildString {
        appendLine("### ১. মূল পাঠ ও বাংলা অর্থ (${book.nameBn} • ${verse.verseRef})")
        if (verse.originalOrTranslit.isNotBlank()) appendLine(verse.originalOrTranslit)
        if (verse.banglaTranslation.isNotBlank()) appendLine("\n**বাংলা অর্থ:** ${verse.banglaTranslation}")

        appendLine("\n### ২. সংক্ষিপ্ত ব্যাখ্যা ও মূল শিক্ষা")
        appendLine(ScriptureVerseFormatter.fallbackShortExplanationBn(book, verse))

        val offlineXref = com.example.data.scriptures.OfflineCrossRefEngine.matchTopic(
            sourceReligionBn = book.religion.labelBn,
            sourceBookBn = book.nameBn,
            sourceRef = verse.verseRef,
            sourceMeaningBn = verse.banglaTranslation,
            sourceOriginalText = verse.originalOrTranslit
        )

        appendLine("\n### ৩. কুরআন মাজীদে যা বলা আছে (তাফসীরসহ)")
        if (verse.islamComparisonBn.isNotBlank()) {
            appendLine(verse.islamComparisonBn)
            appendLine()
        }
        appendLine(offlineXref.overviewBn)
        offlineXref.quranAyahs.forEach { q ->
            appendLine("\n• **সূরা ${q.surahNameBn} (${q.surahNumber}:${q.ayahNumber}):**")
            if (q.arabicText.isNotBlank()) appendLine(q.arabicText)
            appendLine(q.banglaTranslation)
            if (q.tafsirSummaryBn.isNotBlank()) appendLine("**তাফসীর:** ${q.tafsirSummaryBn}")
            if (q.relationToPassageBn.isNotBlank()) appendLine("**সম্পর্ক:** ${q.relationToPassageBn}")
        }

        appendLine("\n### ৪. সহীহ হাদীসে যা বলা আছে (মান ও ব্যাখ্যাসহ)")
        offlineXref.hadiths.forEach { h ->
            appendLine("\n• **${h.bookNameBn} — হাদীস ${h.hadithNumber} (মান: ${h.gradeBadgeBn}):**")
            if (h.narratorBn.isNotBlank()) appendLine("**বর্ণনাকারী:** ${h.narratorBn}")
            if (h.arabicText.isNotBlank()) appendLine(h.arabicText)
            appendLine(h.banglaTranslation)
            if (h.explanationBn.isNotBlank()) appendLine("**ব্যাখ্যা:** ${h.explanationBn}")
        }
    }.trim()

    fun closeWorldVerseDetail() {
        _selectedWorldVerse.value = null
        _worldVerseSharhState.value = StreamUiState.Idle
        _worldVerseSharhFromCache.value = false
        resetCrossRefState()
    }

    fun resetCrossRefState() {
        activeCrossRefKey = null
        _crossRefState.value = CrossRefUiState.Idle
    }

    fun loadCrossRefQuranHadith(
        sourceReligionBn: String,
        sourceBookBn: String,
        sourceRef: String,
        sourceMeaningBn: String,
        sourceOriginalText: String = "",
        forceRefresh: Boolean = false
    ) {
        val legacyKey = "XREF_${sourceBookBn}_${sourceRef}".lowercase()
        val canonKey = com.example.data.scriptures.OfflineCrossRefEngine.canonicalCacheKey(sourceBookBn, sourceRef)
        val cacheKey = canonKey ?: legacyKey
        if (!forceRefresh && activeCrossRefKey == cacheKey && _crossRefState.value is CrossRefUiState.Success) return
        if (activeCrossRefKey == cacheKey && _crossRefState.value is CrossRefUiState.Loading) return

        activeCrossRefKey = cacheKey
        viewModelScope.launch {
            _crossRefState.value = CrossRefUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                        ?: if (canonKey != null && legacyKey != canonKey) getCachedFromRoomOrFirestore(legacyKey) else null
                    if (!cached.isNullOrBlank()) {
                        val parsed = CrossRefJsonCodec.parse(cached)
                        if (parsed.quranAyahs.isNotEmpty() || parsed.hadiths.isNotEmpty()) {
                            if (activeCrossRefKey == cacheKey) {
                                _crossRefState.value = CrossRefUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    val fallback = LocalKnowledgeFallbackEngine.buildCrossRefFallback(
                        sourceReligionBn = sourceReligionBn,
                        sourceBookBn = sourceBookBn,
                        sourceRef = sourceRef,
                        sourceMeaningBn = sourceMeaningBn,
                        sourceOriginalText = sourceOriginalText
                    )
                    if (activeCrossRefKey == cacheKey) {
                        _crossRefState.value = CrossRefUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                val rawJson = worldScripturesAi.fetchCrossRefQuranHadithJson(
                    sourceReligionBn = sourceReligionBn,
                    sourceBookBn = sourceBookBn,
                    sourceRef = sourceRef,
                    sourceMeaningBn = sourceMeaningBn.ifBlank { sourceOriginalText }
                )
                val parsed = CrossRefJsonCodec.parse(rawJson)
                if (parsed.quranAyahs.isEmpty() && parsed.hadiths.isEmpty()) {
                    val fallback = LocalKnowledgeFallbackEngine.buildCrossRefFallback(
                        sourceReligionBn = sourceReligionBn,
                        sourceBookBn = sourceBookBn,
                        sourceRef = sourceRef,
                        sourceMeaningBn = sourceMeaningBn,
                        sourceOriginalText = sourceOriginalText
                    )
                    if (activeCrossRefKey == cacheKey) {
                        _crossRefState.value = CrossRefUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "SCRIPTURE",
                    title = "$sourceBookBn ($sourceRef) ↔ কুরআন-হাদীস",
                    searchText = "$sourceReligionBn $sourceBookBn $sourceRef",
                    payload = rawJson
                )
                if (canonKey != null && legacyKey != canonKey) {
                    runCatching { dao.putCachedResearch(CachedResearchEntity(legacyKey, rawJson)) }
                }
                if (activeCrossRefKey == cacheKey) {
                    _crossRefState.value = CrossRefUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "CrossRef timed out for $cacheKey; using offline fallback", e)
                val fallback = LocalKnowledgeFallbackEngine.buildCrossRefFallback(
                    sourceReligionBn = sourceReligionBn,
                    sourceBookBn = sourceBookBn,
                    sourceRef = sourceRef,
                    sourceMeaningBn = sourceMeaningBn,
                    sourceOriginalText = sourceOriginalText
                )
                if (activeCrossRefKey == cacheKey) {
                    _crossRefState.value = CrossRefUiState.Success(fallback, fromCache = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "CrossRef failed for $cacheKey; using offline fallback", e)
                val fallback = LocalKnowledgeFallbackEngine.buildCrossRefFallback(
                    sourceReligionBn = sourceReligionBn,
                    sourceBookBn = sourceBookBn,
                    sourceRef = sourceRef,
                    sourceMeaningBn = sourceMeaningBn,
                    sourceOriginalText = sourceOriginalText
                )
                if (activeCrossRefKey == cacheKey) {
                    _crossRefState.value = CrossRefUiState.Success(fallback, fromCache = true)
                }
            }
        }
    }

    // ==================== AR-RAHEEQ AL-MAKHTUM FULL BOOK ACTIONS ====================
    fun openArRaheeqChapter(chapter: ArRaheeqChapter, forceRefresh: Boolean = false) {
        _selectedArRaheeqChapter.value = chapter
        _isArRaheeqLoadingMore.value = false
        arRaheeqBatchIndex = 1
        val cacheKey = "RAHEEQ_${chapter.id}_full"

        viewModelScope.launch {
            _arRaheeqState.value = ArRaheeqUiState.Loading
            try {
                if (!forceRefresh) {
                    val cached = getCachedFromRoomOrFirestore(cacheKey)
                    if (!cached.isNullOrBlank()) {
                        val parsed = ArRaheeqJsonCodec.parseChapterContent(cached)
                        if (parsed.sections.isNotEmpty()) {
                            if (_selectedArRaheeqChapter.value?.id == chapter.id) {
                                _arRaheeqState.value = ArRaheeqUiState.Success(parsed, fromCache = true)
                            }
                            return@launch
                        }
                    }
                }
                if (!networkMonitor.checkOnlineNow()) {
                    val fallback = LocalKnowledgeFallbackEngine.buildArRaheeqChapterFallback(chapter)
                    if (_selectedArRaheeqChapter.value?.id == chapter.id) {
                        _arRaheeqState.value = ArRaheeqUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                val rawJson = seerahBookAi.fetchChapterBatchJson(chapter, 1, emptyList())
                val parsed = ArRaheeqJsonCodec.parseChapterContent(rawJson)
                if (parsed.sections.isEmpty()) {
                    val fallback = LocalKnowledgeFallbackEngine.buildArRaheeqChapterFallback(chapter)
                    if (_selectedArRaheeqChapter.value?.id == chapter.id) {
                        _arRaheeqState.value = ArRaheeqUiState.Success(fallback, fromCache = true)
                    }
                    return@launch
                }
                saveResearchToRoomAndFirestore(
                    cacheKey = cacheKey,
                    topicType = "SEERAH",
                    title = "আর-রাহীকুল মাখতূম • অধ্যায় ${chapter.number}: ${chapter.titleBn}",
                    searchText = "${chapter.titleBn} ${chapter.keyTopicsBn}",
                    payload = rawJson
                )
                if (_selectedArRaheeqChapter.value?.id == chapter.id) {
                    _arRaheeqState.value = ArRaheeqUiState.Success(parsed, fromCache = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Ar-Raheeq timed out for $cacheKey; using offline fallback", e)
                val fallback = LocalKnowledgeFallbackEngine.buildArRaheeqChapterFallback(chapter)
                if (_selectedArRaheeqChapter.value?.id == chapter.id) {
                    _arRaheeqState.value = ArRaheeqUiState.Success(fallback, fromCache = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Ar-Raheeq failed for $cacheKey; using offline fallback", e)
                val fallback = LocalKnowledgeFallbackEngine.buildArRaheeqChapterFallback(chapter)
                if (_selectedArRaheeqChapter.value?.id == chapter.id) {
                    _arRaheeqState.value = ArRaheeqUiState.Success(fallback, fromCache = true)
                }
            }
        }
    }

    fun loadMoreArRaheeqSections() {
        val chapter = _selectedArRaheeqChapter.value ?: return
        val current = _arRaheeqState.value as? ArRaheeqUiState.Success ?: return
        if (_isArRaheeqLoadingMore.value) return
        val nextBatch = arRaheeqBatchIndex + 1
        val coveredHeadings = current.content.sections.map { it.headingBn }.filter { it.isNotBlank() }

        viewModelScope.launch {
            _isArRaheeqLoadingMore.value = true
            try {
                val rawJson = seerahBookAi.fetchChapterBatchJson(chapter, nextBatch, coveredHeadings)
                val parsed = ArRaheeqJsonCodec.parseChapterContent(rawJson)
                if (parsed.sections.isNotEmpty() && _selectedArRaheeqChapter.value?.id == chapter.id) {
                    val existingHeadings = current.content.sections.map { it.headingBn }.toSet()
                    val fresh = parsed.sections.filter { it.headingBn !in existingHeadings }
                    if (fresh.isNotEmpty()) {
                        arRaheeqBatchIndex = nextBatch
                        val merged = current.content.copy(
                            sections = current.content.sections + fresh,
                            keyTakeawaysBn = parsed.keyTakeawaysBn.ifBlank { current.content.keyTakeawaysBn },
                            isChapterEnd = parsed.isChapterEnd
                        )
                        _arRaheeqState.value = ArRaheeqUiState.Success(merged, fromCache = false)
                        saveResearchToRoomAndFirestore(
                            cacheKey = "RAHEEQ_${chapter.id}_full",
                            topicType = "SEERAH",
                            title = "আর-রাহীকুল মাখতূম • অধ্যায় ${chapter.number}: ${chapter.titleBn}",
                            searchText = "${chapter.titleBn} ${chapter.keyTopicsBn}",
                            payload = ArRaheeqJsonCodec.serializeChapterContent(merged)
                        )
                    } else {
                        val completed = current.content.copy(isChapterEnd = true)
                        _arRaheeqState.value = ArRaheeqUiState.Success(completed, fromCache = current.fromCache)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Ar-Raheeq load more failed", e)
                _toastMessage.value = LocalKnowledgeFallbackEngine.friendlyAiErrorBn(e, "পরবর্তী অংশ আনতে সমস্যা হয়েছে")
            } finally {
                _isArRaheeqLoadingMore.value = false
            }
        }
    }

    fun closeArRaheeqChapter() {
        _selectedArRaheeqChapter.value = null
        _arRaheeqState.value = ArRaheeqUiState.Idle
        _isArRaheeqLoadingMore.value = false
        arRaheeqBatchIndex = 1
    }
}
