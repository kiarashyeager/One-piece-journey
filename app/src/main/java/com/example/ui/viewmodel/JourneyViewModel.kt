package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AiOperationLogEntity
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.IconicSceneEntity
import com.example.data.local.IslandEntity
import com.example.data.local.MovieEntity
import com.example.data.local.QuizEntity
import com.example.data.local.StoryArcEntity
import com.example.data.local.TechniqueEntity
import com.example.data.local.UserPreferences
import com.example.data.local.ViewingLogEntity
import com.example.data.local.WeaponEntity
import com.example.data.remote.EpisodeUpdateResult
import com.example.data.repository.JourneyRepository
import com.example.data.repository.OnboardingInput
import com.example.domain.ActionConfirmationStatus
import com.example.domain.AiAssistantEngine
import com.example.domain.AiChatMessage
import com.example.domain.AiPendingAction
import com.example.domain.AiVisualWidget
import com.example.domain.JourneyCalculator
import com.example.domain.JourneyStats
import com.example.notifications.ReminderScheduler
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppFlowStage {
    LOADING,
    CINEMATIC_INTRO,
    APP_TOUR,
    ONBOARDING_WIZARD,
    MAIN_APP
}

data class JourneyUiState(
    val isLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val episodes: List<EpisodeEntity> = emptyList(),
    val arcs: List<StoryArcEntity> = emptyList(),
    val movies: List<MovieEntity> = emptyList(),
    val characters: List<CharacterEntity> = emptyList(),
    val weapons: List<WeaponEntity> = emptyList(),
    val techniques: List<TechniqueEntity> = emptyList(),
    val scenes: List<IconicSceneEntity> = emptyList(),
    val islands: List<IslandEntity> = emptyList(),
    val viewingLogs: List<ViewingLogEntity> = emptyList(),
    val quizzes: List<QuizEntity> = emptyList(),
    val aiOperationLogs: List<AiOperationLogEntity> = emptyList(),
    val stats: JourneyStats? = null,
    val isReplayingIntro: Boolean = false,
    val isReplayingTour: Boolean = false,
    val isEditingOnboarding: Boolean = false
) {
    val flowStage: AppFlowStage
        get() = when {
            !isLoaded -> AppFlowStage.LOADING
            isReplayingIntro || !preferences.hasSeenCinematicIntro -> AppFlowStage.CINEMATIC_INTRO
            isReplayingTour || !preferences.hasCompletedTour -> AppFlowStage.APP_TOUR
            isEditingOnboarding || !preferences.hasCompletedOnboarding -> AppFlowStage.ONBOARDING_WIZARD
            else -> AppFlowStage.MAIN_APP
        }

    val effectiveSpoilerMaxEpisode: Int
        get() = if (!preferences.spoilerProtectionEnabled) {
            Int.MAX_VALUE
        } else {
            stats?.currentEpisodeNumber ?: 0
        }
}

private data class CoreFlowPack(
    val prefs: UserPreferences,
    val episodes: List<EpisodeEntity>,
    val arcs: List<StoryArcEntity>,
    val movies: List<MovieEntity>,
    val characters: List<CharacterEntity>
)

private data class EncyclopediaFlowPack(
    val weapons: List<WeaponEntity>,
    val techniques: List<TechniqueEntity>,
    val scenes: List<IconicSceneEntity>,
    val islands: List<IslandEntity>,
    val logs: List<ViewingLogEntity>
)

private data class ExtraFlowPack(
    val quizzes: List<QuizEntity>,
    val aiLogs: List<AiOperationLogEntity>,
    val flags: ReplayFlags
)

private data class ReplayFlags(
    val loaded: Boolean,
    val intro: Boolean,
    val tour: Boolean,
    val onboarding: Boolean
)

class JourneyViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = JourneyRepository(application.applicationContext)

    private val replayFlags = MutableStateFlow(ReplayFlags(loaded = false, intro = false, tour = false, onboarding = false))
    private val statusMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = statusMessage

    private val _pendingMilestoneCelebration = MutableStateFlow<Int?>(null)
    val pendingMilestoneCelebration: StateFlow<Int?> = _pendingMilestoneCelebration

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "ai_welcome",
                isUser = false,
                text = "سلام کاپیتان! من دستیار هوشمند وان‌پیس هستم و به تمام اطلاعات زنده سفر، قسمت‌های ذخیره، تقویم و فیلم‌های شما دسترسی دارم.\nمی‌توانی دستورهای زیر را مستقیماً امتحان کنی یا هر سؤالی بپرسی!",
                widget = AiVisualWidget.EPISODE_STATS,
                providerLabel = "موتور هوشمند داخلی"
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages

    private val _isAiBusy = MutableStateFlow(false)
    val isAiBusy: StateFlow<Boolean> = _isAiBusy

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            replayFlags.value = replayFlags.value.copy(loaded = true)
        }
    }

    private val coreFlow = combine(
        repo.preferencesFlow,
        repo.episodesFlow,
        repo.arcsFlow,
        repo.moviesFlow,
        repo.charactersFlow
    ) { prefs, eps, arcs, movies, chars ->
        CoreFlowPack(prefs, eps, arcs, movies, chars)
    }

    private val encycFlow = combine(
        repo.weaponsFlow,
        repo.techniquesFlow,
        repo.scenesFlow,
        repo.islandsFlow,
        repo.viewingLogsFlow
    ) { weapons, techs, scenes, islands, logs ->
        EncyclopediaFlowPack(weapons, techs, scenes, islands, logs)
    }

    private val extraFlow = combine(
        repo.quizzesFlow,
        repo.aiOpsFlow,
        replayFlags
    ) { quizzes, aiLogs, flags ->
        ExtraFlowPack(quizzes, aiLogs, flags)
    }

    val uiState: StateFlow<JourneyUiState> = combine(
        coreFlow,
        encycFlow,
        extraFlow
    ) { core, enc, extra ->
        val stats = if (extra.flags.loaded) {
            JourneyCalculator.computeStats(
                prefs = core.prefs,
                episodes = core.episodes,
                arcs = core.arcs,
                movies = core.movies,
                characters = core.characters,
                weapons = enc.weapons,
                techniques = enc.techniques,
                scenes = enc.scenes,
                islands = enc.islands,
                logs = enc.logs
            )
        } else null

        JourneyUiState(
            isLoaded = extra.flags.loaded,
            preferences = core.prefs,
            episodes = core.episodes,
            arcs = core.arcs,
            movies = core.movies,
            characters = core.characters,
            weapons = enc.weapons,
            techniques = enc.techniques,
            scenes = enc.scenes,
            islands = enc.islands,
            viewingLogs = enc.logs,
            quizzes = extra.quizzes,
            aiOperationLogs = extra.aiLogs,
            stats = stats,
            isReplayingIntro = extra.flags.intro,
            isReplayingTour = extra.flags.tour,
            isEditingOnboarding = extra.flags.onboarding
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JourneyUiState()
    )

    fun clearMessage() {
        statusMessage.value = null
    }

    fun dismissMilestoneCelebration() {
        _pendingMilestoneCelebration.value = null
    }

    fun finishIntro() {
        viewModelScope.launch {
            repo.prefsRepo.setHasSeenIntro(true)
            replayFlags.value = replayFlags.value.copy(intro = false)
        }
    }

    fun toggleIntroMute() {
        viewModelScope.launch {
            val current = uiState.value.preferences.isIntroMuted
            repo.prefsRepo.setIntroMuted(!current)
        }
    }

    fun finishTour() {
        viewModelScope.launch {
            repo.prefsRepo.setHasCompletedTour(true)
            replayFlags.value = replayFlags.value.copy(tour = false)
        }
    }

    fun completeOnboarding(context: Context, input: OnboardingInput) {
        viewModelScope.launch {
            repo.completeOnboarding(input)
            ReminderScheduler.scheduleDailyReminder(
                context = context,
                enabled = input.reminderEnabled,
                hour = input.reminderHour,
                minute = input.reminderMinute
            )
            replayFlags.value = replayFlags.value.copy(onboarding = false)
            statusMessage.value = "تقویم و نقشه سفر تو آماده شد کاپیتان!"
        }
    }

    fun replayIntro() {
        replayFlags.value = replayFlags.value.copy(intro = true)
    }

    fun replayTour() {
        replayFlags.value = replayFlags.value.copy(tour = true)
    }

    fun openOnboardingEditor() {
        replayFlags.value = replayFlags.value.copy(onboarding = true)
    }

    fun cancelOnboardingEditIfAlreadyCompleted() {
        if (uiState.value.preferences.hasCompletedOnboarding) {
            replayFlags.value = replayFlags.value.copy(onboarding = false)
        }
    }

    fun logTodayEpisodes(count: Int, notes: String = "") {
        viewModelScope.launch {
            val today = JalaliCalendar.todayEpochDay()
            val newMilestones = repo.logDailyEpisodes(today, count, notes, markNextEpisodes = true)
            if (newMilestones.isNotEmpty()) {
                val top = newMilestones.max()
                _pendingMilestoneCelebration.value = top
                statusMessage.value = "🎉 تبریک کاپیتان! به ذخیره +${toPersianDigits(top)} قسمت رسیدی!"
            } else {
                statusMessage.value = "گزارش امروز ثبت شد و قسمت‌های ذخیره به‌روزرسانی گردید."
            }
        }
    }

    fun upsertCalendarLog(epochDay: Long, count: Int, notes: String, asActual: Boolean = true, isBankRestDay: Boolean = false) {
        viewModelScope.launch {
            val newMilestones = repo.upsertHistoricalOrCalendarLog(
                epochDay = epochDay,
                episodesWatched = count,
                notes = notes,
                asActual = asActual,
                isBankRestDay = isBankRestDay
            )
            if (newMilestones.isNotEmpty()) {
                val top = newMilestones.max()
                _pendingMilestoneCelebration.value = top
                statusMessage.value = "🎉 نقطه عطف جدید! ذخیره به +${toPersianDigits(top)} قسمت رسید!"
            } else {
                statusMessage.value = "سابقه روز انتخاب‌شده با موفقیت ذخیره شد."
            }
        }
    }

    fun takeBankRestDay(epochDay: Long = JalaliCalendar.todayEpochDay()) {
        viewModelScope.launch {
            val ok = repo.takeBankRestDay(epochDay)
            statusMessage.value = if (ok) {
                "روز استراحت با استفاده از قسمت‌های ذخیره برای امروز ثبت شد؛ هیچ قسمت دیده‌نشده‌ای تیک نخورد."
            } else {
                "موجودی قسمت‌های ذخیره برای پوشش هدف روزانه کافی نیست."
            }
        }
    }

    fun deleteCalendarLog(epochDay: Long) {
        viewModelScope.launch {
            repo.deleteViewingLog(epochDay)
            statusMessage.value = "رکورد این تاریخ حذف و آمار بازمحاسبه شد."
        }
    }

    fun recalculateHistoricalEstimates() {
        viewModelScope.launch {
            repo.recalculateHistoricalEstimates()
            statusMessage.value = "تقویم، ذخیره قسمت‌ها و برآوردهای تاریخی بازمحاسبه شدند."
        }
    }

    fun toggleEpisodeWatched(number: Int, watched: Boolean) {
        viewModelScope.launch {
            repo.toggleEpisodeWatched(number, watched)
        }
    }

    fun markEpisodesUpTo(upToEpisode: Int) {
        viewModelScope.launch {
            repo.markEpisodesUpTo(upToEpisode)
            statusMessage.value = "قسمت‌ها تا قسمت ${toPersianDigits(upToEpisode)} تیک خوردند."
        }
    }

    fun markBatchEpisodesWatched(numbers: List<Int>) {
        viewModelScope.launch {
            repo.markBatchEpisodesWatched(numbers)
            statusMessage.value = "${toPersianDigits(numbers.size)} قسمت به عنوان تماشاشده ثبت شد."
        }
    }

    fun toggleEpisodeFavorite(number: Int, fav: Boolean) {
        viewModelScope.launch { repo.setEpisodeFavorite(number, fav) }
    }

    fun saveEpisodeNote(number: Int, note: String) {
        viewModelScope.launch {
            repo.setEpisodeNote(number, note)
            statusMessage.value = if (note.isBlank()) "یادداشت قسمت حذف شد." else "یادداشت شخصی قسمت ذخیره شد."
        }
    }

    fun deleteEpisodeNote(number: Int) {
        viewModelScope.launch {
            repo.setEpisodeNote(number, "")
            statusMessage.value = "یادداشت قسمت ${toPersianDigits(number)} حذف شد."
        }
    }

    fun updateEpisodeMetadata(number: Int, officialTitle: String, persianTitle: String, releaseDate: String, classification: String) {
        viewModelScope.launch {
            repo.updateEpisodeMetadata(number, officialTitle, persianTitle, releaseDate, classification)
            statusMessage.value = "اطلاعات قسمت به‌روزرسانی شد."
        }
    }

    fun toggleArcFavorite(id: String, fav: Boolean) {
        viewModelScope.launch { repo.setStoryArcFavorite(id, fav) }
    }

    fun setMovieWatched(id: String, watched: Boolean) {
        viewModelScope.launch { repo.setMovieWatched(id, watched) }
    }

    fun setMovieRating(id: String, rating: Int) {
        viewModelScope.launch { repo.setMovieRating(id, rating) }
    }

    fun saveMovieNote(id: String, note: String) {
        viewModelScope.launch {
            repo.setMovieNote(id, note)
            statusMessage.value = "یادداشت فیلم ذخیره شد."
        }
    }

    fun toggleMovieFavorite(id: String, fav: Boolean) {
        viewModelScope.launch { repo.setMovieFavorite(id, fav) }
    }

    fun toggleCharacterFavorite(id: String, fav: Boolean) {
        viewModelScope.launch { repo.setCharacterFavorite(id, fav) }
    }

    fun saveCharacterNote(id: String, note: String) {
        viewModelScope.launch {
            repo.setCharacterNote(id, note)
            statusMessage.value = "یادداشت شخصیت ذخیره شد."
        }
    }

    fun toggleWeaponFavorite(id: String, fav: Boolean) {
        viewModelScope.launch { repo.setWeaponFavorite(id, fav) }
    }

    fun saveWeaponNote(id: String, note: String) {
        viewModelScope.launch {
            repo.setWeaponNote(id, note)
            statusMessage.value = "یادداشت سلاح ذخیره شد."
        }
    }

    fun toggleTechniqueFavorite(id: String, fav: Boolean) {
        viewModelScope.launch { repo.setTechniqueFavorite(id, fav) }
    }

    fun saveTechniqueNote(id: String, note: String) {
        viewModelScope.launch {
            repo.setTechniqueNote(id, note)
            statusMessage.value = "یادداشت تکنیک ذخیره شد."
        }
    }

    fun toggleSceneFavorite(id: String, fav: Boolean) {
        viewModelScope.launch { repo.setSceneFavorite(id, fav) }
    }

    fun saveSceneNote(id: String, note: String) {
        viewModelScope.launch {
            repo.setSceneNote(id, note)
            statusMessage.value = "یادداشت صحنه ذخیره شد."
        }
    }

    fun addCustomScene(title: String, episodeNumber: Int, charactersText: String, description: String) {
        viewModelScope.launch {
            repo.addCustomScene(title, episodeNumber, charactersText, description)
            statusMessage.value = "صحنه ماندگار جدید به کلکسیون تو اضافه شد!"
        }
    }

    fun deleteCustomScene(id: String) {
        viewModelScope.launch { repo.deleteCustomScene(id) }
    }

    fun updateRoutine(target: Int, viewingDaysMask: Int) {
        viewModelScope.launch {
            repo.updateRoutine(target, viewingDaysMask)
            statusMessage.value = "روتین روزانه با موفقیت به‌روزرسانی شد (سابقه روزهای قبل حفظ شد)."
        }
    }

    fun setDarkMode(mode: Int) {
        viewModelScope.launch { repo.prefsRepo.setDarkModePreference(mode) }
    }

    fun setSpoilerProtection(enabled: Boolean) {
        viewModelScope.launch { repo.prefsRepo.setSpoilerProtection(enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefsRepo.setReducedMotionEnabled(enabled)
            statusMessage.value = if (enabled) "حالت کاهش انیمیشن فعال شد." else "انیمیشن‌های کامل برنامه فعال شدند."
        }
    }

    fun updateReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.prefsRepo.setReminder(enabled, hour, minute)
            ReminderScheduler.scheduleDailyReminder(context, enabled, hour, minute)
            statusMessage.value = if (enabled) "یادآور روزانه فعال شد." else "یادآور روزانه غیرفعال شد."
        }
    }

    fun applyMetadataUpdate(newReleasedCap: Int, jsonUpdates: String? = null) {
        viewModelScope.launch {
            val count = repo.applyMetadataUpdate(newReleasedCap, jsonUpdates)
            statusMessage.value = if (count > 0) {
                "پایگاه داده با ${toPersianDigits(count)} مورد بدون حذف یادداشت‌ها به‌روزرسانی شد."
            } else {
                "تعداد قسمت‌های منتشرشده به ${toPersianDigits(newReleasedCap)} به‌روزرسانی شد."
            }
        }
    }

    suspend fun generateBackupJson(): String = repo.exportBackupJson()

    fun restoreBackup(jsonString: String) {
        viewModelScope.launch {
            val ok = repo.restoreBackupJson(jsonString)
            statusMessage.value = if (ok) {
                "پشتیبان با موفقیت بازیابی شد!"
            } else {
                "خطا در خواندن فایل پشتیبان؛ لطفاً فایل معتبر JSON انتخاب کنید."
            }
        }
    }

    fun checkForEpisodeUpdates(context: Context) {
        if (_isCheckingUpdates.value) return
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            when (val res = repo.checkForEpisodeUpdates(context)) {
                is EpisodeUpdateResult.Success -> {
                    statusMessage.value = "پایگاه داده از ${res.sourceName} تا قسمت ${toPersianDigits(res.verifiedReleasedCount)} به‌روزرسانی شد."
                }
                is EpisodeUpdateResult.Failure -> {
                    statusMessage.value = res.errorMessagePersian
                }
            }
            _isCheckingUpdates.value = false
        }
    }

    fun saveQuizResult(quiz: QuizEntity) {
        viewModelScope.launch {
            val saved = repo.saveQuizResult(quiz)
            val currentScore = saved.score ?: 0
            val firstScore = saved.firstAttemptScore ?: currentScore
            val bestScore = saved.bestScore ?: currentScore
            statusMessage.value = if (saved.attemptsCount > 1) {
                "تلاش ${toPersianDigits(saved.attemptsCount)} ذخیره شد (${toPersianDigits(currentScore)}/${toPersianDigits(saved.totalQuestions)} • اولین تلاش: ${toPersianDigits(firstScore)} • بهترین: ${toPersianDigits(bestScore)})."
            } else {
                "نتیجه آزمون (${toPersianDigits(currentScore)} از ${toPersianDigits(saved.totalQuestions)}) ذخیره شد."
            }
        }
    }

    fun saveAiConfiguration(mode: String, apiKey: String, model: String) {
        viewModelScope.launch {
            repo.prefsRepo.setAiConfiguration(mode, apiKey, model)
            statusMessage.value = "تنظیمات دستیار هوشمند ذخیره شد."
        }
    }

    fun sendAiPrompt(context: Context, prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isAiBusy.value) return
        val userMsg = AiChatMessage(
            id = "user_${System.currentTimeMillis()}",
            isUser = true,
            text = clean
        )
        _aiMessages.value = _aiMessages.value + userMsg
        viewModelScope.launch {
            _isAiBusy.value = true
            val reply = AiAssistantEngine.processPrompt(clean, uiState.value, repo, context)
            _aiMessages.value = _aiMessages.value + reply
            _isAiBusy.value = false
        }
    }

    fun confirmAiAction(
        context: Context,
        messageId: String,
        action: AiPendingAction,
        onOpenQuizBlock: (Int, Int) -> Unit
    ) {
        _aiMessages.value = _aiMessages.value.map { msg ->
            if (msg.id == messageId && msg.pendingAction != null) {
                msg.copy(pendingAction = msg.pendingAction.copy(status = ActionConfirmationStatus.CONFIRMED))
            } else msg
        }
        viewModelScope.launch {
            _isAiBusy.value = true
            val resultMsg = AiAssistantEngine.executeConfirmedAction(action, context, repo, onOpenQuizBlock)
            _aiMessages.value = _aiMessages.value + resultMsg
            _isAiBusy.value = false
        }
    }

    fun cancelAiAction(messageId: String, action: AiPendingAction) {
        _aiMessages.value = _aiMessages.value.map { msg ->
            if (msg.id == messageId && msg.pendingAction != null) {
                msg.copy(pendingAction = msg.pendingAction.copy(status = ActionConfirmationStatus.CANCELLED))
            } else msg
        }
        viewModelScope.launch {
            repo.logAiOperation(action.toolName, "لغو عملیات: ${action.titlePersian}", "CANCELLED")
            _aiMessages.value = _aiMessages.value + AiChatMessage(
                id = "ai_cancel_${System.currentTimeMillis()}",
                isUser = false,
                text = "عملیات «${action.titlePersian}» به درخواست شما لغو شد و تغییری در پایگاه داده ایجاد نگردید.",
                providerLabel = "موتور هوشمند داخلی"
            )
        }
    }

    fun resetEverything(context: Context) {
        viewModelScope.launch {
            ReminderScheduler.scheduleDailyReminder(context, false, 20, 0)
            repo.resetAllApplicationData()
            replayFlags.value = ReplayFlags(loaded = true, intro = false, tour = false, onboarding = false)
        }
    }
}
