package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.data.AlHaqqDatabase
import com.example.data.NetworkMonitor
import com.example.data.firebase.FirestoreSyncRepository
import com.example.ui.AlHaqqViewModel
import com.example.ui.AppDestination
import com.example.ui.HubTool
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutFromGoogle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.ui.screens.AllReligionsSearchScreen
import com.example.ui.screens.ArRaheeqBookScreen
import com.example.ui.screens.AyahTafsirScreen
import com.example.data.islamic.CartoonSeries
import com.example.data.islamic.SeerahCartoonDataset
import com.example.ui.screens.SeerahCartoonScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.DialogueScreen
import com.example.ui.screens.DuaTasbeehScreen
import com.example.ui.screens.HadithBookDetailScreen
import com.example.ui.screens.HadithBooksScreen
import com.example.ui.screens.HadithDetailScreen
import com.example.ui.screens.HajjUmrahJanazahScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InitialOfflineSyncScreen
import com.example.ui.screens.IslamicQuizScreen
import com.example.ui.screens.MisconceptionsScreen
import com.example.ui.screens.NooraniQaidaScreen
import com.example.ui.screens.PrayerQiblaScreen
import com.example.ui.screens.PropheciesScreen
import com.example.ui.screens.QaScreen
import com.example.ui.screens.QuranScienceScreen
import com.example.ui.screens.QuranSurahListScreen
import com.example.ui.screens.QuranTopicsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SeerahHistoryScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.screens.TopicResearchDetailScreen
import com.example.ui.screens.UniversalSearchScreen
import com.example.ui.screens.WorldScriptureBookDetailScreen
import com.example.ui.screens.WorldScriptureVerseDetailScreen
import com.example.ui.screens.WorldScripturesScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.AlHaqqTheme
import com.example.ui.theme.AmiriArabicFamily

private data class NavTabItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTabItem(AppDestination.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTabItem(AppDestination.TOPICS, R.string.nav_topics, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_topics"),
    NavTabItem(AppDestination.COMPARE, R.string.nav_compare, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_compare"),
    NavTabItem(AppDestination.QA, R.string.nav_qa, Icons.Rounded.Psychology, Icons.Outlined.Psychology, "nav_qa"),
    NavTabItem(AppDestination.DIALOGUE, R.string.nav_dialogue, Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_dialogue")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    var isOfflineSession by remember { mutableStateOf(false) }

    val user = currentUser
    LaunchedEffect(user?.uid) {
        if (user != null) {
            isOfflineSession = false
        }
    }

    if (user == null && !isOfflineSession) {
        AlHaqqTheme(darkTheme = true) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AuthScreen(
                    onAuthSuccess = { isOfflineSession = false },
                    onContinueOffline = { isOfflineSession = true }
                )
            }
        }
    } else {
        val sessionKey = user?.uid ?: "offline_local"
        key(sessionKey) {
            val viewModel: AlHaqqViewModel = viewModel(
                key = sessionKey,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val firestoreRepo = if (user != null) {
                            val db = FirebaseFirestore.getInstance(
                                app.getString(R.string.firestore_database_id)
                            )
                            FirestoreSyncRepository(db, user.uid)
                        } else {
                            null
                        }
                        AlHaqqViewModel(
                            appContext = app.applicationContext,
                            dao = AlHaqqDatabase.getInstance(app).alHaqqDao(),
                            firestoreRepo = firestoreRepo,
                            currentUserId = sessionKey,
                            networkMonitor = NetworkMonitor(app)
                        )
                    }
                }
            )
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            AlHaqqTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AlHaqqApp(
                        viewModel = viewModel,
                        onRequestSignIn = { isOfflineSession = false }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlHaqqApp(
    viewModel: AlHaqqViewModel,
    onRequestSignIn: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val offlineCachedCount by viewModel.offlineCachedCount.collectAsStateWithLifecycle()
    val offlineWarmState by viewModel.offlineWarmState.collectAsStateWithLifecycle()
    val offlineSyncProgress by viewModel.offlineSyncProgress.collectAsStateWithLifecycle()
    val isFullOfflineReady by viewModel.isFullOfflineReady.collectAsStateWithLifecycle()
    val initialSetupDone by viewModel.initialSetupDone.collectAsStateWithLifecycle()
    val startupSyncState by viewModel.startupSyncState.collectAsStateWithLifecycle()
    val isHadithDownloading by viewModel.isHadithDownloading.collectAsStateWithLifecycle()
    val hadithDownloadProgress by viewModel.hadithDownloadProgress.collectAsStateWithLifecycle()
    val hadithDownloadStatus by viewModel.hadithDownloadStatus.collectAsStateWithLifecycle()
    val hadithDownloadedCount by viewModel.hadithDownloadedCount.collectAsStateWithLifecycle()
    val isScriptureDownloading by viewModel.isScriptureDownloading.collectAsStateWithLifecycle()
    val scriptureDownloadProgress by viewModel.scriptureDownloadProgress.collectAsStateWithLifecycle()
    val scriptureDownloadStatus by viewModel.scriptureDownloadStatus.collectAsStateWithLifecycle()
    val scriptureDownloadedCount by viewModel.scriptureDownloadedCount.collectAsStateWithLifecycle()
    val scriptureReligionStats by viewModel.scriptureReligionStats.collectAsStateWithLifecycle()
    val scriptureBookCounts by viewModel.scriptureBookCounts.collectAsStateWithLifecycle()
    val selectedBookDownloadedChapters by viewModel.selectedBookDownloadedChapters.collectAsStateWithLifecycle()
    val downloadingBookId by viewModel.downloadingBookId.collectAsStateWithLifecycle()
    val singleBookDownloadProgress by viewModel.singleBookDownloadProgress.collectAsStateWithLifecycle()
    val singleBookDownloadStatus by viewModel.singleBookDownloadStatus.collectAsStateWithLifecycle()
    var showOfflineDialog by remember { mutableStateOf(false) }
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val showSaved by viewModel.showSavedScreen.collectAsStateWithLifecycle()
    val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredTopics by viewModel.filteredTopics.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
    val savedQaItems by viewModel.savedQaItems.collectAsStateWithLifecycle()
    val topicAnalysisState by viewModel.topicAnalysisState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val qaInput by viewModel.qaInput.collectAsStateWithLifecycle()
    val isQaBusy by viewModel.isQaBusy.collectAsStateWithLifecycle()
    val selectedAudience by viewModel.selectedAudience.collectAsStateWithLifecycle()
    val selectedTone by viewModel.selectedTone.collectAsStateWithLifecycle()
    val dialogueInput by viewModel.dialogueInput.collectAsStateWithLifecycle()
    val dialogueState by viewModel.dialogueState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val topicsCategory by viewModel.topicsCategory.collectAsStateWithLifecycle()
    val topicsSearchQuery by viewModel.topicsSearchQuery.collectAsStateWithLifecycle()
    val filteredQuranTopics by viewModel.filteredQuranTopics.collectAsStateWithLifecycle()
    val selectedQuranTopic by viewModel.selectedQuranTopic.collectAsStateWithLifecycle()
    val selectedAyahForTafsir by viewModel.selectedAyahForTafsir.collectAsStateWithLifecycle()
    val ayahListState by viewModel.ayahListState.collectAsStateWithLifecycle()
    val otherReligionsState by viewModel.otherReligionsState.collectAsStateWithLifecycle()
    val hadithListState by viewModel.hadithListState.collectAsStateWithLifecycle()
    val tafsirState by viewModel.tafsirState.collectAsStateWithLifecycle()
    val tafsirFromCache by viewModel.tafsirFromCache.collectAsStateWithLifecycle()
    val selectedTafsirScholar by viewModel.selectedTafsirScholar.collectAsStateWithLifecycle()
    val gradedHadithState by viewModel.gradedHadithState.collectAsStateWithLifecycle()
    val ayahOtherReligionsState by viewModel.ayahOtherReligionsState.collectAsStateWithLifecycle()
    val ayahTafsirInitialTab by viewModel.ayahTafsirInitialTab.collectAsStateWithLifecycle()
    val allReligionsSearchState by viewModel.allReligionsSearchState.collectAsStateWithLifecycle()
    val religionDeepDiveState by viewModel.religionDeepDiveState.collectAsStateWithLifecycle()
    val allReligionsInitialQuery by viewModel.allReligionsInitialQuery.collectAsStateWithLifecycle()

    val selectedWorldBook by viewModel.selectedWorldBook.collectAsStateWithLifecycle()
    val selectedWorldChapter by viewModel.selectedWorldChapter.collectAsStateWithLifecycle()
    val worldSearchQuery by viewModel.worldSearchQuery.collectAsStateWithLifecycle()
    val isWorldSearchMode by viewModel.isWorldSearchMode.collectAsStateWithLifecycle()
    val worldBatchState by viewModel.worldBatchState.collectAsStateWithLifecycle()
    val isWorldLoadingMore by viewModel.isWorldLoadingMore.collectAsStateWithLifecycle()
    val selectedWorldVerse by viewModel.selectedWorldVerse.collectAsStateWithLifecycle()
    val worldVerseSharhState by viewModel.worldVerseSharhState.collectAsStateWithLifecycle()
    val worldVerseSharhFromCache by viewModel.worldVerseSharhFromCache.collectAsStateWithLifecycle()
    val crossRefState by viewModel.crossRefState.collectAsStateWithLifecycle()
    val selectedArRaheeqChapter by viewModel.selectedArRaheeqChapter.collectAsStateWithLifecycle()
    val arRaheeqState by viewModel.arRaheeqState.collectAsStateWithLifecycle()
    val isArRaheeqLoadingMore by viewModel.isArRaheeqLoadingMore.collectAsStateWithLifecycle()

    val showHadithBooks by viewModel.showHadithBooks.collectAsStateWithLifecycle()
    val selectedHadithBook by viewModel.selectedHadithBook.collectAsStateWithLifecycle()
    val selectedHadithChapter by viewModel.selectedHadithChapter.collectAsStateWithLifecycle()
    val hadithBookSearchQuery by viewModel.hadithBookSearchQuery.collectAsStateWithLifecycle()
    val isHadithSearchMode by viewModel.isHadithSearchMode.collectAsStateWithLifecycle()
    val hadithBatchState by viewModel.hadithBatchState.collectAsStateWithLifecycle()
    val isHadithLoadingMore by viewModel.isHadithLoadingMore.collectAsStateWithLifecycle()
    val selectedLibraryHadith by viewModel.selectedLibraryHadith.collectAsStateWithLifecycle()
    val hadithSharhState by viewModel.hadithSharhState.collectAsStateWithLifecycle()
    val hadithSharhFromCache by viewModel.hadithSharhFromCache.collectAsStateWithLifecycle()

    val bookmarkedTopics = remember(bookmarkedIds) {
        viewModel.allTopics.filter { bookmarkedIds.contains(it.id) }
    }
    val bookmarkedQuranTopics = remember(bookmarkedIds) {
        viewModel.allQuranTopics.filter { bookmarkedIds.contains(it.id) }
    }

    val activeHubTool by viewModel.activeHubTool.collectAsStateWithLifecycle()
    val selectedCartoonEpisodeIndex by viewModel.selectedCartoonEpisodeIndex.collectAsStateWithLifecycle()
    val selectedCartoonSeries by viewModel.selectedCartoonSeries.collectAsStateWithLifecycle()

    val isSecondaryScreen = showSaved || selectedTopic != null || selectedQuranTopic != null ||
        selectedAyahForTafsir != null || showHadithBooks || selectedHadithBook != null ||
        selectedLibraryHadith != null || activeHubTool != null

    Crossfade(targetState = initialSetupDone, label = "initial_offline_gate") { ready ->
        if (!ready) {
            InitialOfflineSyncScreen(
                syncState = startupSyncState,
                isOnline = isOnline,
                cachedCount = offlineCachedCount,
                onRetrySync = { viewModel.retryInitialOfflineSync() },
                onContinueOffline = { viewModel.bypassInitialGateOffline() }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!isSecondaryScreen) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(R.string.app_name_bn),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "الحق",
                                        fontFamily = AmiriArabicFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            actions = {
                                val isAutoSyncing = !offlineWarmState.isNullOrBlank()
                                val statusBg = if (isOnline) {
                                    Color(0xFF1B5E20).copy(alpha = 0.16f)
                                } else {
                                    Color(0xFFE65100).copy(alpha = 0.18f)
                                }
                                val statusFg = if (isOnline) Color(0xFF4CAF50) else Color(0xFFFF9800)
                                Surface(
                                    onClick = { showOfflineDialog = true },
                                    shape = RoundedCornerShape(50),
                                    color = statusBg,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_network_status_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                            contentDescription = if (isOnline) "অনলাইন" else "অফলাইন",
                                            tint = statusFg,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = when {
                                                !isOnline -> "অফলাইন"
                                                isAutoSyncing -> "অটো-সেভ"
                                                else -> "অনলাইন"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = statusFg,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            val totalSaved = bookmarkedIds.size + savedQaItems.size
                            IconButton(
                                onClick = { viewModel.openSavedScreen() },
                                modifier = Modifier.testTag("topbar_saved_button")
                            ) {
                                if (totalSaved > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ) {
                                                Text(totalSaved.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = stringResource(R.string.cd_bookmarks),
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = stringResource(R.string.cd_bookmarks),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.toggleTheme() },
                                modifier = Modifier.testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = stringResource(R.string.cd_theme_toggle),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (viewModel.isCloudSynced) {
                                        signOutFromGoogle(credentialManager, coroutineScope)
                                    } else {
                                        onRequestSignIn()
                                    }
                                },
                                modifier = Modifier.testTag("topbar_sign_out_button")
                            ) {
                                Icon(
                                    imageVector = if (viewModel.isCloudSynced) {
                                        Icons.AutoMirrored.Rounded.Logout
                                    } else {
                                        Icons.Rounded.Login
                                    },
                                    contentDescription = if (viewModel.isCloudSynced) "সাইন আউট" else "গুগল সাইন ইন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                        val syncProg = offlineSyncProgress
                        if (syncProg != null) {
                            LinearProgressIndicator(
                                progress = { syncProg.coerceIn(0.02f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail && !isSecondaryScreen) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            NavigationBar(
                                windowInsets = WindowInsets(0, 0, 0, 0),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 0.dp
                            ) {
                                navTabs.forEach { tab ->
                                    val selected = destination == tab.destination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                            Text(
                                text = "Developer by MD. NADIM",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.6f))
                                    .padding(vertical = 4.dp)
                                    .testTag("app_developer_footer")
                            )
                        }
                    }
                } else {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)) {
                        Text(
                            text = "Developer by MD. NADIM",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(vertical = 4.dp)
                                .testTag("app_developer_footer")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isSecondaryScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navTabs.forEach { tab ->
                            val selected = destination == tab.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val topic = selectedTopic
                    val qTopic = selectedQuranTopic
                    val ayah = selectedAyahForTafsir
                    val hBook = selectedHadithBook
                    val hItem = selectedLibraryHadith
                    when {
                        hItem != null && hBook != null -> {
                            HadithDetailScreen(
                                book = hBook,
                                hadith = hItem,
                                sharhState = hadithSharhState,
                                sharhFromCache = hadithSharhFromCache,
                                onBack = { viewModel.closeLibraryHadithDetail() },
                                onRefresh = { viewModel.openLibraryHadithDetail(hItem, forceRefresh = true) },
                                onSaveHadith = { sharhText ->
                                    viewModel.saveQaToLibrary(
                                        question = "${hBook.nameBn} • হাদীস ${hItem.hadithNumber}",
                                        answer = "${hItem.arabicText}\n\n${hItem.banglaTranslation}\n\n$sharhText",
                                        mode = "HADITH",
                                        subtitle = hItem.chapterTitleBn.ifBlank { hBook.nameBn }
                                    )
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }

                        hBook != null -> {
                            HadithBookDetailScreen(
                                book = hBook,
                                selectedChapter = selectedHadithChapter,
                                searchQuery = hadithBookSearchQuery,
                                isSearchMode = isHadithSearchMode,
                                batchState = hadithBatchState,
                                isLoadingMore = isHadithLoadingMore,
                                onBack = { viewModel.closeHadithBook() },
                                onSelectChapter = { viewModel.openHadithChapter(it) },
                                onClearChapterOrSearch = { viewModel.clearHadithChapterOrSearch() },
                                onSearchQueryChange = { viewModel.updateHadithBookSearchQuery(it) },
                                onRunSearch = { viewModel.searchInSelectedHadithBook() },
                                onRefreshCurrent = { viewModel.refreshCurrentHadithView() },
                                onLoadMoreInChapter = { viewModel.loadMoreHadithsInChapter() },
                                onShowAllLoaded = { viewModel.showAllLoadedHadiths() },
                                onOpenHadithDetail = { viewModel.openLibraryHadithDetail(it) },
                                onSaveHadith = { item ->
                                    viewModel.saveQaToLibrary(
                                        question = "${hBook.nameBn} • হাদীস ${item.hadithNumber}",
                                        answer = buildString {
                                            if (item.arabicText.isNotBlank()) appendLine(item.arabicText)
                                            appendLine()
                                            if (item.narratorBn.isNotBlank()) appendLine("রাবী: ${item.narratorBn}")
                                            appendLine(item.banglaTranslation)
                                            if (item.gradingBn.isNotBlank()) appendLine("মান: ${item.gradingBn}")
                                            if (item.shortExplanationBn.isNotBlank()) appendLine("\nব্যাখ্যা: ${item.shortExplanationBn}")
                                        }.trim(),
                                        mode = "HADITH",
                                        subtitle = item.chapterTitleBn.ifBlank { hBook.nameBn }
                                    )
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }

                        showHadithBooks -> {
                            HadithBooksScreen(
                                books = viewModel.hadithBooks,
                                isDownloading = isHadithDownloading,
                                downloadProgress = hadithDownloadProgress,
                                downloadStatus = hadithDownloadStatus,
                                downloadedCount = hadithDownloadedCount,
                                onBack = { viewModel.closeHadithBooksLibrary() },
                                onOpenBook = { viewModel.openHadithBook(it) },
                                onDownloadAllHadiths = { viewModel.downloadAllHadiths() }
                            )
                        }

                        ayah != null -> {
                            val tafsirTitle = qTopic?.titleBn ?: "সূরা ${ayah.surahNameBn}"
                            AyahTafsirScreen(
                                topicTitle = tafsirTitle,
                                ayah = ayah,
                                selectedScholar = selectedTafsirScholar,
                                tafsirState = tafsirState,
                                tafsirFromCache = tafsirFromCache,
                                gradedHadithState = gradedHadithState,
                                otherReligionsState = ayahOtherReligionsState,
                                deepDiveState = religionDeepDiveState,
                                crossRefState = crossRefState,
                                initialTab = ayahTafsirInitialTab,
                                onSelectScholar = { viewModel.selectTafsirScholar(it) },
                                onLoadGradedHadiths = { refresh -> viewModel.loadGradedHadithsForCurrentAyah(refresh) },
                                onLoadOtherReligions = { refresh -> viewModel.loadOtherReligionsForCurrentAyah(refresh) },
                                onOpenReligionDetail = { queryTerm, countItem, currentRes ->
                                    viewModel.openReligionDeepDive(queryTerm, countItem, currentRes)
                                },
                                onRefreshReligionDetail = {
                                    val active = religionDeepDiveState as? com.example.ui.ReligionDeepDiveUiState.Active
                                    val currentRes = (ayahOtherReligionsState as? com.example.ui.AllReligionsSearchUiState.Success)?.result
                                    if (active != null && active.countItem != null && currentRes != null) {
                                        viewModel.openReligionDeepDive(
                                            query = active.query,
                                            countItem = active.countItem,
                                            currentResult = currentRes,
                                            forceRefresh = true
                                        )
                                    }
                                },
                                onCloseReligionDetail = { viewModel.closeReligionDeepDive() },
                                onLoadCrossRef = { ref, force ->
                                    viewModel.loadCrossRefQuranHadith(
                                        sourceReligionBn = ref.religionBn,
                                        sourceBookBn = ref.scriptureNameBn,
                                        sourceRef = ref.chapterVerseShloka,
                                        sourceMeaningBn = ref.banglaMeaning.ifBlank { ref.originalOrTranslit },
                                        sourceOriginalText = ref.originalOrTranslit,
                                        forceRefresh = force
                                    )
                                },
                                onResetCrossRef = { viewModel.resetCrossRefState() },
                                onOpenFullTafsir = { viewModel.openAyahTafsir(it, initialTab = 0) },
                                onSaveHadith = { h, sub ->
                                    viewModel.saveQaToLibrary(
                                        question = "${h.bookNameBn} • হাদীস ${h.hadithNumber}",
                                        answer = buildString {
                                            if (h.chapterBn.isNotBlank()) appendLine("অধ্যায়: ${h.chapterBn}")
                                            appendLine("মান: ${h.gradeBadgeBn}")
                                            if (h.arabicText.isNotBlank()) appendLine("\n${h.arabicText}")
                                            appendLine("\n${h.banglaTranslation}")
                                            if (h.explanationBn.isNotBlank()) appendLine("\nব্যাখ্যা: ${h.explanationBn}")
                                        }.trim(),
                                        mode = "HADITH",
                                        subtitle = sub
                                    )
                                },
                                onAskAi = { viewModel.continueDialogueInQa(it) },
                                onBack = { viewModel.closeAyahTafsir() },
                                onRefresh = { viewModel.openAyahTafsir(ayah, forceRefresh = true, initialTab = 0) },
                                onSaveTafsir = { text ->
                                    viewModel.saveQaToLibrary(
                                        question = "সূরা ${ayah.surahNameBn} (${ayah.surahNumber}:${ayah.ayahNumber}) — তাফসীর ও তুলনা",
                                        answer = "${ayah.arabicText}\n\n${ayah.banglaTranslation}\n\n$text",
                                        mode = "TAFSIR",
                                        subtitle = tafsirTitle
                                    )
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }

                        activeHubTool != null -> {
                            when (activeHubTool) {
                                HubTool.UNIVERSAL_SEARCH -> UniversalSearchScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onOpenQuranTopic = { viewModel.openQuranTopic(it) },
                                    onOpenHubTool = { viewModel.openHubTool(it) },
                                    onOpenHadithBooks = { viewModel.openHadithBooksLibrary() },
                                    onOpenTafsir = { viewModel.openAyahTafsir(it) },
                                    onOpenAllReligionsSearch = { viewModel.openAllReligionsSearch(it) },
                                    onAskAi = { viewModel.continueDialogueInQa(it) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.ALL_RELIGIONS_SEARCH -> AllReligionsSearchScreen(
                                    initialQuery = allReligionsInitialQuery,
                                    searchState = allReligionsSearchState,
                                    deepDiveState = religionDeepDiveState,
                                    crossRefState = crossRefState,
                                    onSearch = { viewModel.searchAllReligions(it) },
                                    onRefresh = { viewModel.searchAllReligions(it, forceRefresh = true) },
                                    onOpenReligionDetail = { queryTerm, countItem, currentRes ->
                                        viewModel.openReligionDeepDive(queryTerm, countItem, currentRes)
                                    },
                                    onRefreshReligionDetail = {
                                        val active = religionDeepDiveState as? com.example.ui.ReligionDeepDiveUiState.Active
                                        val currentRes = (allReligionsSearchState as? com.example.ui.AllReligionsSearchUiState.Success)?.result
                                        if (active != null && active.countItem != null && currentRes != null) {
                                            viewModel.openReligionDeepDive(
                                                query = active.query,
                                                countItem = active.countItem,
                                                currentResult = currentRes,
                                                forceRefresh = true
                                            )
                                        }
                                    },
                                    onCloseReligionDetail = { viewModel.closeReligionDeepDive() },
                                    onLoadCrossRef = { ref, force ->
                                        viewModel.loadCrossRefQuranHadith(
                                            sourceReligionBn = ref.religionBn,
                                            sourceBookBn = ref.scriptureNameBn,
                                            sourceRef = ref.chapterVerseShloka,
                                            sourceMeaningBn = ref.banglaMeaning.ifBlank { ref.originalOrTranslit },
                                            sourceOriginalText = ref.originalOrTranslit,
                                            forceRefresh = force
                                        )
                                    },
                                    onResetCrossRef = { viewModel.resetCrossRefState() },
                                    onOpenFullTafsir = { viewModel.openAyahTafsir(it) },
                                    onSaveHadith = { h, sub ->
                                        viewModel.saveQaToLibrary(
                                            question = "${h.bookNameBn} • হাদীস ${h.hadithNumber}",
                                            answer = buildString {
                                                if (h.chapterBn.isNotBlank()) appendLine("অধ্যায়: ${h.chapterBn}")
                                                appendLine("মান: ${h.gradeBadgeBn}")
                                                if (h.arabicText.isNotBlank()) appendLine("\n${h.arabicText}")
                                                appendLine("\n${h.banglaTranslation}")
                                                if (h.explanationBn.isNotBlank()) appendLine("\nব্যাখ্যা: ${h.explanationBn}")
                                            }.trim(),
                                            mode = "HADITH",
                                            subtitle = sub
                                        )
                                    },
                                    onBack = { viewModel.closeHubTool() },
                                    onAskAi = { viewModel.continueDialogueInQa(it) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.WORLD_SCRIPTURES -> {
                                    val wBook = selectedWorldBook
                                    val wVerse = selectedWorldVerse
                                    when {
                                        wVerse != null && wBook != null -> WorldScriptureVerseDetailScreen(
                                            book = wBook,
                                            verse = wVerse,
                                            explanationState = worldVerseSharhState,
                                            fromCache = worldVerseSharhFromCache,
                                            crossRefState = crossRefState,
                                            onBack = { viewModel.closeWorldVerseDetail() },
                                            onRefresh = { viewModel.openWorldVerseDetail(wVerse, forceRefresh = true) },
                                            onLoadCrossRef = { force ->
                                                viewModel.loadCrossRefQuranHadith(
                                                    sourceReligionBn = wBook.religion.labelBn,
                                                    sourceBookBn = wBook.nameBn,
                                                    sourceRef = wVerse.verseRef,
                                                    sourceMeaningBn = wVerse.banglaTranslation.ifBlank { wVerse.originalOrTranslit },
                                                    sourceOriginalText = wVerse.originalOrTranslit,
                                                    forceRefresh = force
                                                )
                                            },
                                            onOpenFullTafsir = { viewModel.openAyahTafsir(it) },
                                            onSaveHadith = { h ->
                                                viewModel.saveQaToLibrary(
                                                    question = "${h.bookNameBn} • হাদীস ${h.hadithNumber}",
                                                    answer = buildString {
                                                        if (h.chapterBn.isNotBlank()) appendLine("অধ্যায়: ${h.chapterBn}")
                                                        appendLine("মান: ${h.gradeBadgeBn}")
                                                        if (h.arabicText.isNotBlank()) appendLine("\n${h.arabicText}")
                                                        appendLine("\n${h.banglaTranslation}")
                                                        if (h.explanationBn.isNotBlank()) appendLine("\nব্যাখ্যা: ${h.explanationBn}")
                                                    }.trim(),
                                                    mode = "HADITH",
                                                    subtitle = "${wBook.nameBn} • ${wVerse.verseRef}"
                                                )
                                            },
                                            onSaveVerse = { explanation ->
                                                viewModel.saveQaToLibrary(
                                                    question = "${wBook.nameBn} • ${wVerse.verseRef}",
                                                    answer = "${wVerse.originalOrTranslit}\n\n${wVerse.banglaTranslation}\n\n$explanation",
                                                    mode = "SCRIPTURE",
                                                    subtitle = wBook.religion.labelBn
                                                )
                                            },
                                            onToast = { viewModel.showToast(it) }
                                        )

                                        wBook != null -> WorldScriptureBookDetailScreen(
                                            book = wBook,
                                            selectedChapter = selectedWorldChapter,
                                            searchQuery = worldSearchQuery,
                                            isSearchMode = isWorldSearchMode,
                                            batchState = worldBatchState,
                                            isLoadingMore = isWorldLoadingMore,
                                            isOnline = isOnline,
                                            downloadedChapters = selectedBookDownloadedChapters,
                                            isBookDownloading = downloadingBookId == wBook.id,
                                            bookDownloadProgress = singleBookDownloadProgress,
                                            bookDownloadStatus = singleBookDownloadStatus,
                                            onDownloadEntireBook = { viewModel.downloadSingleScriptureBook(wBook) },
                                            onBack = { viewModel.closeWorldScriptureBook() },
                                            onSelectChapter = { viewModel.openWorldScriptureChapter(it) },
                                            onClearChapterOrSearch = { viewModel.clearWorldChapterOrSearch() },
                                            onSearchQueryChange = { viewModel.updateWorldSearchQuery(it) },
                                            onRunSearch = { viewModel.searchInWorldScriptureBook() },
                                            onRefreshCurrent = { viewModel.refreshCurrentWorldScriptureView() },
                                            onLoadMore = { viewModel.loadMoreWorldScriptureVerses() },
                                            onOpenVerseDetail = { viewModel.openWorldVerseDetail(it) },
                                            onSaveVerse = { item ->
                                                viewModel.saveQaToLibrary(
                                                    question = "${wBook.nameBn} • ${item.verseRef}",
                                                    answer = buildString {
                                                        if (item.originalOrTranslit.isNotBlank()) appendLine(item.originalOrTranslit)
                                                        appendLine()
                                                        appendLine(item.banglaTranslation)
                                                        if (item.shortExplanationBn.isNotBlank()) appendLine("\nব্যাখ্যা: ${item.shortExplanationBn}")
                                                        if (item.islamComparisonBn.isNotBlank()) appendLine("\nইসলামের সাথে তুলনা: ${item.islamComparisonBn}")
                                                    }.trim(),
                                                    mode = "SCRIPTURE",
                                                    subtitle = wBook.religion.labelBn
                                                )
                                            },
                                            onToast = { viewModel.showToast(it) }
                                        )

                                        else -> WorldScripturesScreen(
                                            books = viewModel.worldScriptureBooks,
                                            isDownloading = isScriptureDownloading,
                                            downloadProgress = scriptureDownloadProgress,
                                            downloadStatus = scriptureDownloadStatus,
                                            downloadedCount = scriptureDownloadedCount,
                                            religionStats = scriptureReligionStats,
                                            bookDownloadedCounts = scriptureBookCounts,
                                            onBack = { viewModel.closeHubTool() },
                                            onOpenBook = { viewModel.openWorldScriptureBook(it) },
                                            onDownloadAllScriptures = { viewModel.downloadAllWorldScriptures() }
                                        )
                                    }
                                }
                                HubTool.QURAN -> QuranSurahListScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onOpenTafsir = { viewModel.openAyahTafsir(it, initialTab = 0) },
                                    onOpenOtherReligions = { viewModel.openAyahTafsir(it, initialTab = 2) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.MISCONCEPTIONS -> MisconceptionsScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onAskAi = { viewModel.continueDialogueInQa(it) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.SCIENCE -> QuranScienceScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onAskAi = { viewModel.continueDialogueInQa(it) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.PROPHECIES -> PropheciesScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onAskAi = { viewModel.continueDialogueInQa(it) },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.PRAYER_QIBLA -> PrayerQiblaScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.SEERAH -> SeerahHistoryScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onAskAi = { viewModel.continueDialogueInQa(it) },
                                    onOpenArRaheeq = { viewModel.openHubTool(HubTool.AR_RAHEEQ) },
                                    onOpenCartoon = { viewModel.openHubTool(HubTool.SEERAH_CARTOON) }
                                )
                                HubTool.SEERAH_CARTOON -> SeerahCartoonScreen(
                                    initialSeries = selectedCartoonSeries,
                                    initialEpisodeIndex = selectedCartoonEpisodeIndex,
                                    onBack = { viewModel.closeHubTool() },
                                    onOpenArRaheeqChapter = { chapterNum ->
                                        viewModel.openArRaheeqChapterByNumber(chapterNum)
                                    },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.AR_RAHEEQ -> ArRaheeqBookScreen(
                                    selectedChapter = selectedArRaheeqChapter,
                                    chapterState = arRaheeqState,
                                    isLoadingMore = isArRaheeqLoadingMore,
                                    onBack = { viewModel.closeHubTool() },
                                    onSelectChapter = { viewModel.openArRaheeqChapter(it) },
                                    onCloseChapter = { viewModel.closeArRaheeqChapter() },
                                    onRefreshChapter = {
                                        selectedArRaheeqChapter?.let { viewModel.openArRaheeqChapter(it, forceRefresh = true) }
                                    },
                                    onLoadMoreSections = { viewModel.loadMoreArRaheeqSections() },
                                    onSaveChapter = { ch, fullText ->
                                        viewModel.saveQaToLibrary(
                                            question = "আর-রাহীকুল মাখতূম • অধ্যায় ${ch.number}: ${ch.titleBn}",
                                            answer = fullText,
                                            mode = "SEERAH",
                                            subtitle = ch.part.labelBn
                                        )
                                    },
                                    onWatchCartoon = { chapterNum ->
                                        val epIdx = SeerahCartoonDataset.scenes.indexOfFirst {
                                            chapterNum in it.arRaheeqChapterStart..it.arRaheeqChapterEnd
                                        }.coerceAtLeast(0)
                                        viewModel.openSeerahCartoon(epIdx, CartoonSeries.AR_RAHEEQ_FULL)
                                    },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.DUA_TASBEEH -> DuaTasbeehScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.NOORANI_QAIDA -> NooraniQaidaScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.HAJJ_UMRAH_JANAZAH -> HajjUmrahJanazahScreen(
                                    onBack = { viewModel.closeHubTool() },
                                    onToast = { viewModel.showToast(it) }
                                )
                                HubTool.ZAKAT -> ZakatCalculatorScreen(
                                    onBack = { viewModel.closeHubTool() }
                                )
                                HubTool.QUIZ -> IslamicQuizScreen(
                                    onBack = { viewModel.closeHubTool() }
                                )
                                null -> Unit
                            }
                        }

                        qTopic != null -> {
                            TopicResearchDetailScreen(
                                topic = qTopic,
                                isBookmarked = bookmarkedIds.contains(qTopic.id),
                                ayahState = ayahListState,
                                religionsState = otherReligionsState,
                                hadithState = hadithListState,
                                onBack = { viewModel.closeQuranTopic() },
                                onToggleBookmark = { viewModel.toggleBookmark(qTopic.id) },
                                onLoadTab = { idx, refresh -> viewModel.loadTopicResearchTab(idx, refresh) },
                                onOpenAyahTafsir = { viewModel.openAyahTafsir(it) },
                                onSaveHadith = { hadith ->
                                    viewModel.saveQaToLibrary(
                                        question = "${hadith.bookNameBn} • ${hadith.referenceNumber}",
                                        answer = buildString {
                                            if (hadith.arabicText.isNotBlank()) appendLine(hadith.arabicText)
                                            appendLine()
                                            if (hadith.narratorBn.isNotBlank()) appendLine("রাবী: ${hadith.narratorBn}")
                                            appendLine(hadith.banglaTranslation)
                                            if (hadith.gradingBn.isNotBlank()) appendLine("মান: ${hadith.gradingBn}")
                                        }.trim(),
                                        mode = "HADITH",
                                        subtitle = qTopic.titleBn
                                    )
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }

                        topic != null -> {
                            TopicDetailScreen(
                                topic = topic,
                                isBookmarked = bookmarkedIds.contains(topic.id),
                                analysisState = topicAnalysisState,
                                onBack = { viewModel.closeTopic() },
                                onToggleBookmark = { viewModel.toggleBookmark(topic.id) },
                                onAnalyzeWithAi = { viewModel.analyzeSelectedTopic() },
                                onSaveAnalysis = { text ->
                                    viewModel.saveQaToLibrary(
                                        question = topic.titleBn,
                                        answer = text,
                                        mode = "ANALYSIS",
                                        subtitle = "AI তুলনামূলক বিশ্লেষণ"
                                    )
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }

                        showSaved -> {
                            SavedScreen(
                                bookmarkedTopics = bookmarkedTopics,
                                bookmarkedQuranTopics = bookmarkedQuranTopics,
                                savedQaItems = savedQaItems,
                                onBack = { viewModel.closeSavedScreen() },
                                onOpenTopic = { viewModel.openTopic(it) },
                                onOpenQuranTopic = { viewModel.openQuranTopic(it) },
                                onRemoveBookmark = { viewModel.toggleBookmark(it) },
                                onDeleteSavedQa = { viewModel.deleteSavedQa(it) },
                                onToast = { viewModel.showToast(it) }
                            )
                        }

                        else -> {
                            Crossfade(targetState = destination, label = "screen_crossfade") { tab ->
                                when (tab) {
                                    AppDestination.HOME -> HomeScreen(
                                        featuredTopic = viewModel.allTopics.first(),
                                        isFeaturedBookmarked = bookmarkedIds.contains(viewModel.allTopics.first().id),
                                        bookmarkCount = bookmarkedIds.size,
                                        savedQaCount = savedQaItems.size,
                                        onNavigate = { viewModel.navigateTo(it) },
                                        onOpenTopic = { viewModel.openTopic(it) },
                                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                                        onOpenCategory = { viewModel.openCompareWithCategory(it) },
                                        onOpenSaved = { viewModel.openSavedScreen() },
                                        onOpenHadithBooks = { viewModel.openHadithBooksLibrary() },
                                        onOpenHubTool = { viewModel.openHubTool(it) },
                                        onOpenDailyTafsir = { viewModel.openAyahTafsir(it) },
                                        onAskDailyAi = { viewModel.continueDialogueInQa(it) },
                                        onOpenCartoon = { episodeIndex, series ->
                                            viewModel.openSeerahCartoon(episodeIndex, series)
                                        },
                                        onToast = { viewModel.showToast(it) }
                                    )

                                    AppDestination.TOPICS -> QuranTopicsScreen(
                                        topics = filteredQuranTopics,
                                        totalCatalogCount = viewModel.allQuranTopics.size,
                                        selectedCategory = topicsCategory,
                                        searchQuery = topicsSearchQuery,
                                        bookmarkedIds = bookmarkedIds,
                                        onSelectCategory = { viewModel.setTopicsCategory(it) },
                                        onSearchChange = { viewModel.setTopicsSearchQuery(it) },
                                        onOpenTopic = { viewModel.openQuranTopic(it) },
                                        onToggleBookmark = { viewModel.toggleBookmark(it) }
                                    )

                                    AppDestination.COMPARE -> CompareScreen(
                                        topics = filteredTopics,
                                        selectedCategory = selectedCategory,
                                        searchQuery = searchQuery,
                                        bookmarkedIds = bookmarkedIds,
                                        onSelectCategory = { viewModel.setCategory(it) },
                                        onSearchChange = { viewModel.setSearchQuery(it) },
                                        onOpenTopic = { viewModel.openTopic(it) },
                                        onToggleBookmark = { viewModel.toggleBookmark(it) }
                                    )

                                    AppDestination.QA -> QaScreen(
                                        messages = chatMessages,
                                        input = qaInput,
                                        isBusy = isQaBusy,
                                        onInputChange = { viewModel.updateQaInput(it) },
                                        onSend = { viewModel.askScholarlyQuestion(it) },
                                        onClearChat = { viewModel.clearChat() },
                                        onSaveAnswer = { q, a ->
                                            viewModel.saveQaToLibrary(
                                                question = q,
                                                answer = a,
                                                mode = "QA",
                                                subtitle = "স্কলারলি প্রশ্নোত্তর"
                                            )
                                        },
                                        onToast = { viewModel.showToast(it) }
                                    )

                                    AppDestination.DIALOGUE -> DialogueScreen(
                                        selectedAudience = selectedAudience,
                                        selectedTone = selectedTone,
                                        statementInput = dialogueInput,
                                        dialogueState = dialogueState,
                                        onSelectAudience = { viewModel.selectAudience(it) },
                                        onSelectTone = { viewModel.selectTone(it) },
                                        onInputChange = { viewModel.updateDialogueInput(it) },
                                        onGenerate = { viewModel.generateDialogue(it) },
                                        onSaveDialogue = { q, a, sub ->
                                            viewModel.saveQaToLibrary(
                                                question = q,
                                                answer = a,
                                                mode = "DIALOGUE",
                                                subtitle = sub
                                            )
                                        },
                                        onContinueInQa = { viewModel.continueDialogueInQa(it) },
                                        onToast = { viewModel.showToast(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
    }

    if (showOfflineDialog) {
        OfflineManagerDialog(
            isOnline = isOnline,
            isCloudSynced = viewModel.isCloudSynced,
            cachedCount = offlineCachedCount,
            warmProgress = offlineWarmState,
            syncProgress = offlineSyncProgress,
            isFullOfflineReady = isFullOfflineReady,
            onDownloadOfflinePack = { viewModel.downloadEssentialOfflineBundle() },
            onSignIn = {
                showOfflineDialog = false
                onRequestSignIn()
            },
            onDismiss = { showOfflineDialog = false }
        )
    }
}

@Composable
private fun OfflineManagerDialog(
    isOnline: Boolean,
    isCloudSynced: Boolean,
    cachedCount: Int,
    warmProgress: String?,
    syncProgress: Float?,
    isFullOfflineReady: Boolean,
    onDownloadOfflinePack: () -> Unit,
    onSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isOnline) Icons.Rounded.CloudDone else Icons.Rounded.OfflinePin,
                contentDescription = null,
                tint = if (isOnline) Color(0xFF4CAF50) else Color(0xFFFF9800),
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "অফলাইন ও অটো-সিঙ্ক স্ট্যাটাস",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isOnline) "সংযোগ: অনলাইন (ইন্টারনেট সক্রিয়)" else "সংযোগ: অফলাইন মোড (নেট ছাড়া চলমান)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isOnline) Color(0xFF4CAF50) else Color(0xFFFF9800)
                        )
                        Text(
                            text = if (isFullOfflineReady) {
                                "১০০% অফলাইন রেডি ✓ — ডিভাইসে $cachedCount টি সূরা, হাদীস ও গবেষণা অটো-সেভ রয়েছে (সকল বিল্ট-ইন কুরআন, সীরাত কার্টুন, ৫০+ তুলনা, দুআ, নামাজ, যাকাত ও কুইজসহ)।"
                            } else {
                                "ডিভাইসে সংরক্ষিত অধ্যায় ও বিষয়: $cachedCount টি (অনলাইনে থাকলেই বাকি সূরা, হাদীস, ধর্মগ্রন্থ ও কার্টুন ভয়েস স্বয়ংক্রিয়ভাবে সেভ হয়ে যাবে)।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!warmProgress.isNullOrBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (syncProgress != null) {
                            LinearProgressIndicator(
                                progress = { syncProgress.coerceIn(0.02f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        Text(
                            text = warmProgress,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Button(
                        onClick = onDownloadOfflinePack,
                        enabled = isOnline,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("download_offline_pack_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isFullOfflineReady) {
                                "সব অফলাইন প্যাক আপডেট চেক করুন"
                            } else {
                                "সম্পূর্ণ অফলাইন প্যাক এখনই সেভ করুন"
                            },
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (!isCloudSynced) {
                    OutlinedButton(
                        onClick = onSignIn,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dialog_google_signin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Login,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "গুগল সাইন ইন (ক্লাউড সিঙ্ক চালু করুন)",
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ঠিক আছে")
            }
        }
    )
}
