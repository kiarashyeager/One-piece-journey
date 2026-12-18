package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.StrawHatSkullLogo
import com.example.ui.screens.adventure.LogPoseScreen
import com.example.ui.screens.adventure.PersonalShipScreen
import com.example.ui.screens.adventure.RoutinesScreen
import com.example.ui.screens.adventure.StoryArcsScreen
import com.example.ui.screens.ai.AiAssistantScreen
import com.example.ui.screens.bank.EpisodeBankScreen
import com.example.ui.screens.calendar.CalendarScreen
import com.example.ui.screens.encyclopedia.IconicScenesScreen
import com.example.ui.screens.encyclopedia.MoviesScreen
import com.example.ui.screens.encyclopedia.TechniquesScreen
import com.example.ui.screens.encyclopedia.WeaponsScreen
import com.example.ui.screens.episodes.EpisodeNotesScreen
import com.example.ui.screens.episodes.EpisodesScreen
import com.example.ui.screens.home.HomeDashboardScreen
import com.example.ui.screens.map.GrandLineMapScreen
import com.example.ui.screens.onboarding.CinematicIntroScreen
import com.example.ui.screens.onboarding.OnboardingWizardScreen
import com.example.ui.screens.onboarding.TourScreen
import com.example.ui.screens.profile.BountyAndStatsScreen
import com.example.ui.screens.profile.FavoritesScreen
import com.example.ui.screens.profile.NotesHubScreen
import com.example.ui.screens.profile.SettingsScreen
import com.example.ui.screens.quiz.OtakuQuizScreen
import com.example.ui.screens.wanted.WantedScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.OnePieceJourneyTheme
import com.example.ui.viewmodel.AppFlowStage
import com.example.ui.viewmodel.JourneyViewModel
import com.example.util.formatBerries
import kotlinx.coroutines.launch

enum class MainDestination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "خانه", Icons.Default.Home),
    EPISODES("episodes", "قسمت‌ها", Icons.Default.PlayCircle),
    MAP("map", "نقشه گرند لاین", Icons.Default.Map),
    WANTED("wanted", "صفحه وانتدها", Icons.Default.Badge),
    CALENDAR("calendar", "تقویم", Icons.Default.CalendarMonth),

    // Companion Modules & Drawer Items
    EPISODE_BANK("episode_bank", "قسمت‌های ذخیره", Icons.Default.Savings),
    EPISODE_NOTES("episode_notes", "یادداشت‌های قسمت‌ها", Icons.Default.EditNote),
    AI_ASSISTANT("ai_assistant", "دستیار هوشمند وان‌پیس", Icons.Default.SmartToy),
    OTAKU_QUIZ("otaku_quiz", "پرسش و پاسخ اوتاکو", Icons.Default.Quiz),
    MOVIES("movies", "سینمایی‌ها", Icons.Default.Movie),
    SCENES("scenes", "صحنه‌های ماندگار", Icons.Default.AutoAwesome),
    WEAPONS("weapons", "سلاح‌ها و تجهیزات", Icons.Default.Security),
    TECHNIQUES("techniques", "حرکت‌های خاص", Icons.Default.FlashOn),
    ARCS("arcs", "آرک‌ها", Icons.Default.Timeline),
    LOG_POSE("log_pose", "لاگ‌پوز", Icons.Default.Explore),
    SHIP("ship", "کشتی شخصی", Icons.Default.Sailing),
    ROUTINES("routines", "روتین روزانه", Icons.Default.Schedule),
    STATS("stats", "آمار و دستاوردها", Icons.Default.WorkspacePremium),
    FAVORITES("favorites", "علاقه‌مندی‌ها", Icons.Default.Bookmark),
    NOTES("notes", "دفترچه یادداشت‌ها", Icons.Default.NoteAlt),
    SETTINGS("settings", "تنظیمات", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: JourneyViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()
            val context = LocalContext.current

            OnePieceJourneyTheme(darkModePreference = state.preferences.darkModePreference) {
                when (state.flowStage) {
                    AppFlowStage.LOADING -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                StrawHatSkullLogo(size = 86.dp)
                                Spacer(Modifier.height(14.dp))
                                CircularProgressIndicator()
                            }
                        }
                    }

                    AppFlowStage.CINEMATIC_INTRO -> {
                        CinematicIntroScreen(
                            isMuted = state.preferences.isIntroMuted,
                            reducedMotion = state.preferences.reducedMotionEnabled,
                            onToggleMute = { viewModel.toggleIntroMute() },
                            onFinishIntro = { viewModel.finishIntro() }
                        )
                    }

                    AppFlowStage.APP_TOUR -> {
                        TourScreen(
                            isMuted = state.preferences.isIntroMuted,
                            onCompleteTour = { viewModel.finishTour() }
                        )
                    }

                    AppFlowStage.ONBOARDING_WIZARD -> {
                        OnboardingWizardScreen(
                            initialPrefs = state.preferences,
                            movies = state.movies,
                            isEditingExisting = state.isEditingOnboarding,
                            onCancelEdit = { viewModel.cancelOnboardingEditIfAlreadyCompleted() },
                            onConfirmSetup = { input -> viewModel.completeOnboarding(context, input) }
                        )
                    }

                    AppFlowStage.MAIN_APP -> {
                        MainAppShell(
                            viewModel = viewModel,
                            toastMessage = toastMsg
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAppShell(
    viewModel: JourneyViewModel,
    toastMessage: String?
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingMilestone by viewModel.pendingMilestoneCelebration.collectAsStateWithLifecycle()
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isAiBusy by viewModel.isAiBusy.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by remember { mutableStateOf(MainDestination.HOME) }
    var pendingEpisodeOpen by remember { mutableStateOf<Int?>(null) }
    var pendingCharacterOpen by remember { mutableStateOf<String?>(null) }
    var pendingQuizBlockOpen by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMessage)
            viewModel.clearMessage()
        }
    }

    val openEpisode: (Int) -> Unit = { epNum ->
        pendingEpisodeOpen = epNum
        currentDestination = MainDestination.EPISODES
    }
    val openCharacter: (String) -> Unit = { charId ->
        pendingCharacterOpen = charId
        currentDestination = MainDestination.WANTED
    }

    BackHandler(enabled = drawerState.isOpen || currentDestination != MainDestination.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            currentDestination = MainDestination.HOME
        }
    }

    val bottomItems = listOf(
        MainDestination.HOME,
        MainDestination.EPISODES,
        MainDestination.MAP,
        MainDestination.WANTED,
        MainDestination.CALENDAR
    )

    val drawerItems = listOf(
        MainDestination.EPISODE_BANK,
        MainDestination.EPISODE_NOTES,
        MainDestination.AI_ASSISTANT,
        MainDestination.OTAKU_QUIZ,
        MainDestination.MOVIES,
        MainDestination.SCENES,
        MainDestination.WEAPONS,
        MainDestination.TECHNIQUES,
        MainDestination.ARCS,
        MainDestination.LOG_POSE,
        MainDestination.SHIP,
        MainDestination.ROUTINES,
        MainDestination.STATS,
        MainDestination.FAVORITES,
        MainDestination.NOTES,
        MainDestination.SETTINGS
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                        Text(
                            text = "One Piece Journey",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ماجراجویی من در دنیای وان‌پیس",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.stats?.let { st ->
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${st.pirateRank.persianTitle} • ${formatBerries(st.totalBerries)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    drawerItems.forEach { dest ->
                        NavigationDrawerItem(
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) },
                            selected = currentDestination == dest,
                            onClick = {
                                currentDestination = dest
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_item_${dest.route}")
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = currentDestination.label,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("main_drawer_button")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "منوی ناوبری")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { currentDestination = MainDestination.OTAKU_QUIZ },
                            modifier = Modifier.testTag("topbar_quiz_button")
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = "پرسش و پاسخ اوتاکو")
                        }
                        IconButton(
                            onClick = { currentDestination = MainDestination.AI_ASSISTANT },
                            modifier = Modifier.testTag("topbar_ai_assistant_button")
                        ) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "دستیار هوشمند وان‌پیس",
                                tint = BrightGold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    bottomItems.forEach { dest ->
                        NavigationBarItem(
                            selected = currentDestination == dest,
                            onClick = { currentDestination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label, maxLines = 1) },
                            modifier = Modifier.testTag("bottom_nav_${dest.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentDestination) {
                    MainDestination.HOME -> HomeDashboardScreen(
                        state = state,
                        pendingMilestoneCelebration = pendingMilestone,
                        onDismissMilestoneCelebration = { viewModel.dismissMilestoneCelebration() },
                        onLogToday = { count -> viewModel.logTodayEpisodes(count) },
                        onTakeBankRestDay = { viewModel.takeBankRestDay() },
                        onOpenEpisode = openEpisode,
                        onOpenEpisodeBank = { currentDestination = MainDestination.EPISODE_BANK },
                        onOpenEpisodeNotes = { currentDestination = MainDestination.EPISODE_NOTES },
                        onOpenNotesHub = { currentDestination = MainDestination.NOTES },
                        onOpenRoutines = { currentDestination = MainDestination.ROUTINES },
                        onOpenLogPose = { currentDestination = MainDestination.LOG_POSE },
                        onOpenShip = { currentDestination = MainDestination.SHIP },
                        onOpenBountyStats = { currentDestination = MainDestination.STATS },
                        onOpenAiAssistant = { currentDestination = MainDestination.AI_ASSISTANT },
                        onOpenQuiz = { currentDestination = MainDestination.OTAKU_QUIZ }
                    )

                    MainDestination.EPISODES -> EpisodesScreen(
                        state = state,
                        initialEpisodeToOpen = pendingEpisodeOpen,
                        onConsumeInitialEpisode = { pendingEpisodeOpen = null },
                        isCheckingUpdates = isCheckingUpdates,
                        onCheckForUpdates = { viewModel.checkForEpisodeUpdates(context) },
                        onToggleWatched = { num, watched -> viewModel.toggleEpisodeWatched(num, watched) },
                        onMarkUpTo = { num -> viewModel.markEpisodesUpTo(num) },
                        onBatchMarkWatched = { nums -> viewModel.markBatchEpisodesWatched(nums) },
                        onToggleFavorite = { num, fav -> viewModel.toggleEpisodeFavorite(num, fav) },
                        onSaveNote = { num, note -> viewModel.saveEpisodeNote(num, note) },
                        onDeleteNote = { num -> viewModel.deleteEpisodeNote(num) },
                        onUpdateMetadata = { num, off, per, date, cls ->
                            viewModel.updateEpisodeMetadata(num, off, per, date, cls)
                        },
                        onOpenCharacter = openCharacter,
                        onOpenEpisodeNotes = { currentDestination = MainDestination.EPISODE_NOTES }
                    )

                    MainDestination.EPISODE_BANK -> EpisodeBankScreen(
                        state = state,
                        onTakeBankRestDay = { viewModel.takeBankRestDay() },
                        onOpenCalendar = { currentDestination = MainDestination.CALENDAR }
                    )

                    MainDestination.EPISODE_NOTES -> EpisodeNotesScreen(
                        state = state,
                        onOpenEpisode = openEpisode,
                        onSaveEpisodeNote = { num, note -> viewModel.saveEpisodeNote(num, note) },
                        onDeleteEpisodeNote = { num -> viewModel.deleteEpisodeNote(num) }
                    )

                    MainDestination.AI_ASSISTANT -> AiAssistantScreen(
                        state = state,
                        messages = aiMessages,
                        isBusy = isAiBusy,
                        onSendPrompt = { prompt -> viewModel.sendAiPrompt(context, prompt) },
                        onConfirmAction = { msgId, action ->
                            viewModel.confirmAiAction(context, msgId, action) { startEp, endEp ->
                                pendingQuizBlockOpen = "quiz_${startEp}_${endEp}"
                                currentDestination = MainDestination.OTAKU_QUIZ
                            }
                        },
                        onCancelAction = { msgId, action -> viewModel.cancelAiAction(msgId, action) },
                        onSaveAiConfig = { mode, key, model -> viewModel.saveAiConfiguration(mode, key, model) },
                        onOpenCalendar = { currentDestination = MainDestination.CALENDAR },
                        onOpenEpisodes = { currentDestination = MainDestination.EPISODES },
                        onOpenMovies = { currentDestination = MainDestination.MOVIES },
                        onOpenQuiz = { currentDestination = MainDestination.OTAKU_QUIZ }
                    )

                    MainDestination.OTAKU_QUIZ -> OtakuQuizScreen(
                        state = state,
                        initialBlockIdToOpen = pendingQuizBlockOpen,
                        onConsumeInitialBlock = { pendingQuizBlockOpen = null },
                        onSaveQuizResult = { quiz -> viewModel.saveQuizResult(quiz) }
                    )

                    MainDestination.MAP -> GrandLineMapScreen(
                        state = state,
                        onOpenArc = { arcId ->
                            val arc = state.arcs.firstOrNull { it.id == arcId }
                            if (arc != null) openEpisode(arc.startEpisode) else currentDestination = MainDestination.ARCS
                        }
                    )

                    MainDestination.WANTED -> WantedScreen(
                        state = state,
                        initialCharacterId = pendingCharacterOpen,
                        onConsumeInitialCharacter = { pendingCharacterOpen = null },
                        onToggleFavorite = { id, fav -> viewModel.toggleCharacterFavorite(id, fav) },
                        onSaveNote = { id, note -> viewModel.saveCharacterNote(id, note) },
                        onOpenEpisode = openEpisode
                    )

                    MainDestination.CALENDAR -> CalendarScreen(
                        state = state,
                        onSaveDayLog = { epochDay, count, notes -> viewModel.upsertCalendarLog(epochDay, count, notes, asActual = true) },
                        onTakeBankRestDay = { epochDay -> viewModel.takeBankRestDay(epochDay) },
                        onDeleteDayLog = { epochDay -> viewModel.deleteCalendarLog(epochDay) },
                        onRecalculateEstimates = { viewModel.recalculateHistoricalEstimates() }
                    )

                    MainDestination.MOVIES -> MoviesScreen(
                        state = state,
                        onToggleWatched = { id, w -> viewModel.setMovieWatched(id, w) },
                        onSetRating = { id, r -> viewModel.setMovieRating(id, r) },
                        onSaveNote = { id, n -> viewModel.saveMovieNote(id, n) },
                        onToggleFavorite = { id, f -> viewModel.toggleMovieFavorite(id, f) }
                    )

                    MainDestination.SCENES -> IconicScenesScreen(
                        state = state,
                        onToggleFavorite = { id, f -> viewModel.toggleSceneFavorite(id, f) },
                        onSaveNote = { id, n -> viewModel.saveSceneNote(id, n) },
                        onAddCustomScene = { title, ep, chars, desc -> viewModel.addCustomScene(title, ep, chars, desc) },
                        onDeleteCustomScene = { id -> viewModel.deleteCustomScene(id) },
                        onOpenEpisode = openEpisode
                    )

                    MainDestination.WEAPONS -> WeaponsScreen(
                        state = state,
                        onToggleFavorite = { id, f -> viewModel.toggleWeaponFavorite(id, f) },
                        onSaveNote = { id, n -> viewModel.saveWeaponNote(id, n) },
                        onOpenCharacter = openCharacter
                    )

                    MainDestination.TECHNIQUES -> TechniquesScreen(
                        state = state,
                        onToggleFavorite = { id, f -> viewModel.toggleTechniqueFavorite(id, f) },
                        onSaveNote = { id, n -> viewModel.saveTechniqueNote(id, n) },
                        onOpenCharacter = openCharacter,
                        onOpenEpisode = openEpisode
                    )

                    MainDestination.ARCS -> StoryArcsScreen(
                        state = state,
                        onToggleArcFavorite = { id, f -> viewModel.toggleArcFavorite(id, f) },
                        onOpenEpisode = openEpisode
                    )

                    MainDestination.LOG_POSE -> LogPoseScreen(state = state)

                    MainDestination.SHIP -> PersonalShipScreen(state = state)

                    MainDestination.ROUTINES -> RoutinesScreen(
                        state = state,
                        onSaveRoutine = { target, mask -> viewModel.updateRoutine(target, mask) }
                    )

                    MainDestination.STATS -> BountyAndStatsScreen(state = state)

                    MainDestination.FAVORITES -> FavoritesScreen(
                        state = state,
                        onOpenEpisode = openEpisode,
                        onOpenCharacter = openCharacter
                    )

                    MainDestination.NOTES -> NotesHubScreen(
                        state = state,
                        onOpenEpisode = openEpisode,
                        onOpenCharacter = openCharacter
                    )

                    MainDestination.SETTINGS -> SettingsScreen(
                        state = state,
                        isCheckingUpdates = isCheckingUpdates,
                        onCheckOnlineUpdates = { viewModel.checkForEpisodeUpdates(context) },
                        onOpenAiAssistant = { currentDestination = MainDestination.AI_ASSISTANT },
                        onSetDarkMode = { mode -> viewModel.setDarkMode(mode) },
                        onSetSpoilerProtection = { enabled -> viewModel.setSpoilerProtection(enabled) },
                        onSetReducedMotion = { enabled -> viewModel.setReducedMotion(enabled) },
                        onUpdateReminder = { en, h, m -> viewModel.updateReminder(context, en, h, m) },
                        onOpenRoutines = { currentDestination = MainDestination.ROUTINES },
                        onOpenCalendar = { currentDestination = MainDestination.CALENDAR },
                        onRecalculateCalendar = { viewModel.recalculateHistoricalEstimates() },
                        onReplayIntro = { viewModel.replayIntro() },
                        onReplayTour = { viewModel.replayTour() },
                        onEditOnboarding = { viewModel.openOnboardingEditor() },
                        onApplyMetadataUpdate = { cap, json -> viewModel.applyMetadataUpdate(cap, json) },
                        onGenerateBackupJson = { viewModel.generateBackupJson() },
                        onRestoreBackupJson = { json -> viewModel.restoreBackup(json) },
                        onResetApp = { viewModel.resetEverything(context) }
                    )
                }
            }
        }
    }
}
