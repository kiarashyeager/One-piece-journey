package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.AiOperationLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.IconicSceneEntity
import com.example.data.local.IslandEntity
import com.example.data.local.LogClassification
import com.example.data.local.MovieEntity
import com.example.data.local.QuizEntity
import com.example.data.local.StoryArcEntity
import com.example.data.local.TechniqueEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.ViewingLogEntity
import com.example.data.local.WeaponEntity
import com.example.data.remote.EpisodeUpdateResult
import com.example.data.remote.EpisodeUpdateService
import com.example.data.seed.SeedEncyclopedia
import com.example.data.seed.SeedEpisodesAndArcs
import com.example.domain.JourneyCalculator
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import com.example.util.weekdayMaskContains
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class OnboardingInput(
    val startingEpisode: Int,
    val startingEpisodeFullyWatched: Boolean,
    val startDateEpochDay: Long,
    val startDateEstimated: Boolean,
    val previousRoutineEpisodes: Int,
    val previousViewingDaysMask: Int,
    val historyMemoryLevel: Int, // 0 = all, 1 = some, 2 = none
    val historicalRecords: List<HistoricalRecordInput>,
    val watchedMovieIds: Set<String>? = null, // null = skip/complete later without overwriting
    val futureViewingDaysMask: Int,
    val dailyRoutineTarget: Int,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int
)

data class HistoricalRecordInput(
    val epochDay: Long,
    val episodesWatched: Int,
    val notes: String
)

class JourneyRepository(
    context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context),
    val prefsRepo: UserPreferencesRepository = UserPreferencesRepository(context)
) {
    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    val preferencesFlow: Flow<UserPreferences> = prefsRepo.preferencesFlow
    val episodesFlow: Flow<List<EpisodeEntity>> = db.episodeDao().observeAll()
    val arcsFlow: Flow<List<StoryArcEntity>> = db.storyArcDao().observeAll()
    val moviesFlow: Flow<List<MovieEntity>> = db.movieDao().observeAll()
    val charactersFlow: Flow<List<CharacterEntity>> = db.characterDao().observeAll()
    val weaponsFlow: Flow<List<WeaponEntity>> = db.weaponDao().observeAll()
    val techniquesFlow: Flow<List<TechniqueEntity>> = db.techniqueDao().observeAll()
    val scenesFlow: Flow<List<IconicSceneEntity>> = db.iconicSceneDao().observeAll()
    val islandsFlow: Flow<List<IslandEntity>> = db.islandDao().observeAll()
    val viewingLogsFlow: Flow<List<ViewingLogEntity>> = db.viewingLogDao().observeAll()
    val quizzesFlow: Flow<List<QuizEntity>> = db.quizDao().observeAll()
    val aiOpsFlow: Flow<List<AiOperationLogEntity>> = db.aiOperationLogDao().observeAll()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (seeded) return@withContext
        seedMutex.withLock {
            if (seeded) return@withLock
            val prefs = prefsRepo.getOnce()
            val effectiveCap = maxOf(prefs.totalReleasedEpisodes, SeedEpisodesAndArcs.DEFAULT_RELEASED_EPISODES)
            db.withTransaction {
                db.storyArcDao().insertIgnore(SeedEpisodesAndArcs.arcs)
                db.episodeDao().insertIgnore(SeedEpisodesAndArcs.buildAllEpisodes(effectiveCap))
                db.episodeDao().markReleasedUpTo(effectiveCap)
                db.episodeDao().updateArcForRange(64, 69, "whisky_peak")
                db.episodeDao().updateArcForRange(1086, 1155, "egghead")
                db.episodeDao().updateArcForRange(1156, 1180, "elbaph")
                db.movieDao().insertIgnore(SeedEncyclopedia.movies)
                db.characterDao().insertIgnore(SeedEncyclopedia.characters)
                db.weaponDao().insertIgnore(SeedEncyclopedia.weapons)
                db.techniqueDao().insertIgnore(SeedEncyclopedia.techniques)
                db.iconicSceneDao().insertIgnore(SeedEncyclopedia.iconicScenes)
                db.islandDao().insertIgnore(SeedEncyclopedia.islands)
            }
            seeded = true
        }
    }

    suspend fun completeOnboarding(input: OnboardingInput) = withContext(Dispatchers.IO) {
        ensureSeeded()
        val effectiveWatchedUpTo = if (input.startingEpisode <= 0) 0 else {
            if (input.startingEpisodeFullyWatched) input.startingEpisode else (input.startingEpisode - 1).coerceAtLeast(0)
        }

        prefsRepo.saveOnboardingAnswers(
            startingEpisode = input.startingEpisode,
            startingEpisodeFullyWatched = input.startingEpisodeFullyWatched,
            startDateEpochDay = input.startDateEpochDay,
            startDateEstimated = input.startDateEstimated,
            previousRoutineEpisodes = input.previousRoutineEpisodes,
            previousViewingDaysMask = input.previousViewingDaysMask,
            historyMemoryLevel = input.historyMemoryLevel,
            futureViewingDaysMask = input.futureViewingDaysMask,
            dailyRoutineTarget = input.dailyRoutineTarget,
            reminderEnabled = input.reminderEnabled,
            reminderHour = input.reminderHour,
            reminderMinute = input.reminderMinute
        )

        // Mark watched episodes safely
        db.episodeDao().markWatchedUpTo(SeedEpisodesAndArcs.FUTURE_SLOTS_UNTIL, false, null)
        if (effectiveWatchedUpTo > 0) {
            db.episodeDao().markWatchedUpTo(effectiveWatchedUpTo, true, input.startDateEpochDay)
        }

        // Initialize calendar logs cleanly
        db.viewingLogDao().deleteAll()
        val today = JalaliCalendar.todayEpochDay()

        val actualLogs = input.historicalRecords
            .filter { it.episodesWatched > 0 }
            .groupBy { it.epochDay }
            .map { (day, list) ->
                val jalali = JalaliCalendar.fromEpochDay(day)
                ViewingLogEntity(
                    epochDay = day,
                    jalaliDateStr = jalali.toIsoKey(),
                    episodesWatched = list.sumOf { it.episodesWatched },
                    targetEpisodes = if (input.previousRoutineEpisodes in 1..10) input.previousRoutineEpisodes else list.sumOf { it.episodesWatched },
                    classification = LogClassification.ACTUAL.name,
                    notes = list.mapNotNull { it.notes.takeIf(String::isNotBlank) }.joinToString(" | ")
                )
            }

        if (actualLogs.isNotEmpty()) {
            db.viewingLogDao().upsertAll(actualLogs)
        }

        // Only generate clearly labeled ESTIMATED historical logs if user does not remember all exact days
        if (input.historyMemoryLevel != 0 && effectiveWatchedUpTo > 0) {
            val estimated = JourneyCalculator.generateEstimatedHistoricalLogs(
                startEpochDay = input.startDateEpochDay,
                yesterdayEpochDay = today - 1L,
                startingEpisode = effectiveWatchedUpTo,
                previousRoutine = input.previousRoutineEpisodes,
                previousDaysMask = input.previousViewingDaysMask,
                existingActualLogs = actualLogs
            )
            if (estimated.isNotEmpty()) {
                db.viewingLogDao().upsertAll(estimated)
            }
        }

        // Apply initial watched movies selection without erasing ratings/notes if completed
        if (input.watchedMovieIds != null) {
            val allMovies = db.movieDao().getAllOnce()
            db.withTransaction {
                allMovies.forEach { movie ->
                    val shouldBeWatched = movie.id in input.watchedMovieIds
                    if (movie.isWatched != shouldBeWatched) {
                        db.movieDao().setWatched(movie.id, shouldBeWatched)
                    }
                }
            }
        }

        rebuildPlannedSchedule(today)
    }

    suspend fun rebuildPlannedSchedule(todayEpochDay: Long = JalaliCalendar.todayEpochDay()) = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getOnce()
        val allEpisodes = db.episodeDao().getAllOnce()
        val remaining = allEpisodes.count { it.isReleased && it.episodeNumber <= prefs.totalReleasedEpisodes && !it.isWatched }
        val existingActual = db.viewingLogDao().getAllOnce().filter { it.classification == LogClassification.ACTUAL.name }
        db.viewingLogDao().deleteByClassification(LogClassification.PLANNED.name)
        val planned = JourneyCalculator.generatePlannedFutureLogs(
            remainingEpisodes = remaining,
            dailyTarget = prefs.dailyRoutineTarget,
            futureDaysMask = prefs.futureViewingDaysMask,
            todayEpochDay = todayEpochDay,
            existingActualLogs = existingActual
        )
        if (planned.isNotEmpty()) {
            db.viewingLogDao().upsertAll(planned)
        }
    }

    /**
     * Logs episodes watched for today (or a specific date) and updates watched episode list,
     * smart compensation balance (extra bank / missed debt), and planned completion schedule.
     */
    suspend fun logDailyEpisodes(
        epochDay: Long,
        episodesWatchedToday: Int,
        notes: String = "",
        markNextEpisodes: Boolean = true
    ): List<Int> = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getOnce()
        val wd = JalaliCalendar.persianDayOfWeek(epochDay)
        val isScheduled = weekdayMaskContains(prefs.futureViewingDaysMask, wd)
        val target = if (isScheduled) prefs.dailyRoutineTarget else 0

        val existingLogs = db.viewingLogDao().getAllOnce()
        val previousSameDayActual = existingLogs.firstOrNull {
            it.epochDay == epochDay && it.classification == LogClassification.ACTUAL.name
        }
        val prevCount = previousSameDayActual?.episodesWatched ?: 0
        val deltaFromPreviousEntry = episodesWatchedToday - prevCount

        if (markNextEpisodes && deltaFromPreviousEntry > 0) {
            val allEps = db.episodeDao().getAllOnce()
            val toWatch = allEps.filter {
                it.isReleased && it.episodeNumber <= prefs.totalReleasedEpisodes && !it.isWatched
            }.take(deltaFromPreviousEntry).map { it.episodeNumber }
            if (toWatch.isNotEmpty()) {
                db.episodeDao().markEpisodesWatched(toWatch, epochDay)
            }
        }

        val jalali = JalaliCalendar.fromEpochDay(epochDay)
        db.viewingLogDao().upsert(
            ViewingLogEntity(
                epochDay = epochDay,
                jalaliDateStr = jalali.toIsoKey(),
                episodesWatched = episodesWatchedToday.coerceAtLeast(0),
                targetEpisodes = target,
                classification = LogClassification.ACTUAL.name,
                notes = notes,
                isBankRestDay = false
            )
        )

        val newMilestones = recalculateCompensationFromLogs(epochDay)
        rebuildPlannedSchedule()
        newMilestones
    }

    /**
     * Allows taking a bank-funded optional rest day ONLY when current Episode Bank balance
     * is >= scheduled daily target. Deducts dailyTarget from bank and does NOT mark unwatched episodes watched.
     */
    suspend fun takeBankRestDay(epochDay: Long = JalaliCalendar.todayEpochDay()): Boolean = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getOnce()
        val wd = JalaliCalendar.persianDayOfWeek(epochDay)
        val isScheduled = weekdayMaskContains(prefs.futureViewingDaysMask, wd)
        if (!isScheduled || prefs.dailyRoutineTarget <= 0) return@withContext false

        val allLogs = db.viewingLogDao().getAllOnce()
        val bankBefore = JourneyCalculator.computeEpisodeBankState(
            logs = allLogs.filter { it.epochDay != epochDay },
            dailyRoutineTarget = prefs.dailyRoutineTarget,
            futureViewingDaysMask = prefs.futureViewingDaysMask,
            todayEpochDay = epochDay
        ).currentBalance

        if (bankBefore < prefs.dailyRoutineTarget) return@withContext false

        val jalali = JalaliCalendar.fromEpochDay(epochDay)
        db.viewingLogDao().upsert(
            ViewingLogEntity(
                epochDay = epochDay,
                jalaliDateStr = jalali.toIsoKey(),
                episodesWatched = 0,
                targetEpisodes = prefs.dailyRoutineTarget,
                classification = LogClassification.ACTUAL.name,
                notes = "روز استراحت با استفاده از ذخیره (${toPersianDigits(prefs.dailyRoutineTarget)} قسمت از ذخیره کسر شد)",
                isBankRestDay = true
            )
        )

        recalculateCompensationFromLogs(epochDay)
        rebuildPlannedSchedule(epochDay)
        true
    }

    suspend fun upsertHistoricalOrCalendarLog(
        epochDay: Long,
        episodesWatched: Int,
        notes: String,
        asActual: Boolean = true,
        isBankRestDay: Boolean = false
    ): List<Int> = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getOnce()
        val existingLogs = db.viewingLogDao().getAllOnce()
        val existing = existingLogs.firstOrNull { it.epochDay == epochDay }
        val wd = JalaliCalendar.persianDayOfWeek(epochDay)
        val defaultTarget = if (weekdayMaskContains(prefs.futureViewingDaysMask, wd)) prefs.dailyRoutineTarget else 0
        // Preserve historical targetEpisodes if editing an existing ACTUAL record (Test I)
        val preservedTarget = if (existing != null && existing.classification == LogClassification.ACTUAL.name) {
            existing.targetEpisodes
        } else {
            defaultTarget
        }

        val jalali = JalaliCalendar.fromEpochDay(epochDay)
        db.viewingLogDao().upsert(
            ViewingLogEntity(
                epochDay = epochDay,
                jalaliDateStr = jalali.toIsoKey(),
                episodesWatched = if (isBankRestDay) 0 else episodesWatched.coerceAtLeast(0),
                targetEpisodes = preservedTarget,
                classification = if (asActual) LogClassification.ACTUAL.name else LogClassification.ESTIMATED.name,
                notes = notes,
                isBankRestDay = isBankRestDay
            )
        )
        val newMilestones = recalculateCompensationFromLogs()
        rebuildPlannedSchedule()
        newMilestones
    }

    suspend fun deleteViewingLog(epochDay: Long) = withContext(Dispatchers.IO) {
        db.viewingLogDao().deleteByEpochDay(epochDay)
        recalculateCompensationFromLogs()
        rebuildPlannedSchedule()
    }

    suspend fun recalculateHistoricalEstimates() = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getOnce()
        val today = JalaliCalendar.todayEpochDay()
        db.viewingLogDao().deleteByClassification(LogClassification.ESTIMATED.name)
        val actualLogs = db.viewingLogDao().getAllOnce().filter { it.classification == LogClassification.ACTUAL.name }
        val effectiveStartWatched = if (prefs.startingEpisodeFullyWatched) prefs.startingEpisode else (prefs.startingEpisode - 1).coerceAtLeast(0)
        if (prefs.historyMemoryLevel != 0 && effectiveStartWatched > 0) {
            val estimated = JourneyCalculator.generateEstimatedHistoricalLogs(
                startEpochDay = prefs.startDateEpochDay,
                yesterdayEpochDay = today - 1L,
                startingEpisode = effectiveStartWatched,
                previousRoutine = prefs.previousRoutineEpisodes,
                previousDaysMask = prefs.previousViewingDaysMask,
                existingActualLogs = actualLogs
            )
            if (estimated.isNotEmpty()) {
                db.viewingLogDao().upsertAll(estimated)
            }
        }
        recalculateCompensationFromLogs()
        rebuildPlannedSchedule(today)
    }

    private suspend fun recalculateCompensationFromLogs(
        todayEpochDay: Long = JalaliCalendar.todayEpochDay()
    ): List<Int> {
        val prefs = prefsRepo.getOnce()
        val logs = db.viewingLogDao().getAllOnce()
        val bankState = JourneyCalculator.computeEpisodeBankState(
            logs = logs,
            dailyRoutineTarget = prefs.dailyRoutineTarget,
            futureViewingDaysMask = prefs.futureViewingDaysMask,
            todayEpochDay = maxOf(todayEpochDay, JalaliCalendar.todayEpochDay())
        )
        prefsRepo.setCompensationState(
            extraBank = bankState.currentBalance.coerceAtLeast(0),
            missedDebt = bankState.currentDeficit
        )

        // Trigger each +10 milestone celebration strictly once
        val alreadyCelebrated = JourneyCalculator.parseCelebratedMilestones(prefs.celebratedBankMilestonesCsv)
        val currentReached = if (bankState.currentBalance >= 10) {
            (10..((bankState.currentBalance / 10) * 10) step 10).toSet()
        } else emptySet()
        val newlyUnlocked = (currentReached - alreadyCelebrated).sorted()
        if (newlyUnlocked.isNotEmpty()) {
            prefsRepo.setCelebratedBankMilestonesCsv(
                JourneyCalculator.formatCelebratedMilestonesCsv(alreadyCelebrated + newlyUnlocked)
            )
        }
        return newlyUnlocked
    }

    suspend fun toggleEpisodeWatched(episodeNumber: Int, watched: Boolean) = withContext(Dispatchers.IO) {
        val today = JalaliCalendar.todayEpochDay()
        db.episodeDao().setEpisodeWatched(episodeNumber, watched, if (watched) today else null)
        rebuildPlannedSchedule(today)
    }

    suspend fun markEpisodesUpTo(upToEpisode: Int) = withContext(Dispatchers.IO) {
        val today = JalaliCalendar.todayEpochDay()
        db.episodeDao().markWatchedUpTo(upToEpisode, true, today)
        rebuildPlannedSchedule(today)
    }

    suspend fun markBatchEpisodesWatched(numbers: List<Int>) = withContext(Dispatchers.IO) {
        val today = JalaliCalendar.todayEpochDay()
        db.episodeDao().markEpisodesWatched(numbers, today)
        rebuildPlannedSchedule(today)
    }

    suspend fun setEpisodeFavorite(number: Int, favorite: Boolean) = db.episodeDao().setFavorite(number, favorite)
    suspend fun setEpisodeNote(number: Int, note: String) {
        val clean = note.trim()
        val updatedAt = if (clean.isBlank()) 0L else System.currentTimeMillis()
        db.episodeDao().setNote(number, clean, updatedAt)
    }
    suspend fun updateEpisodeMetadata(number: Int, officialTitle: String, persianTitle: String, releaseDate: String, classification: String) {
        db.episodeDao().updateMetadata(number, officialTitle, persianTitle, releaseDate, classification)
    }

    suspend fun setStoryArcFavorite(id: String, favorite: Boolean) = db.storyArcDao().setFavorite(id, favorite)

    suspend fun setMovieWatched(id: String, watched: Boolean) = db.movieDao().setWatched(id, watched)
    suspend fun setMovieRating(id: String, rating: Int) = db.movieDao().setRating(id, rating.coerceIn(0, 5))
    suspend fun setMovieNote(id: String, note: String) = db.movieDao().setNote(id, note)
    suspend fun setMovieFavorite(id: String, favorite: Boolean) = db.movieDao().setFavorite(id, favorite)

    suspend fun setCharacterFavorite(id: String, favorite: Boolean) = db.characterDao().setFavorite(id, favorite)
    suspend fun setCharacterNote(id: String, note: String) = db.characterDao().setNote(id, note)

    suspend fun setWeaponFavorite(id: String, favorite: Boolean) = db.weaponDao().setFavorite(id, favorite)
    suspend fun setWeaponNote(id: String, note: String) = db.weaponDao().setNote(id, note)

    suspend fun setTechniqueFavorite(id: String, favorite: Boolean) = db.techniqueDao().setFavorite(id, favorite)
    suspend fun setTechniqueNote(id: String, note: String) = db.techniqueDao().setNote(id, note)

    suspend fun setSceneFavorite(id: String, favorite: Boolean) = db.iconicSceneDao().setFavorite(id, favorite)
    suspend fun setSceneNote(id: String, note: String) = db.iconicSceneDao().setNote(id, note)
    suspend fun addCustomScene(title: String, episodeNumber: Int, charactersText: String, description: String) {
        val arc = SeedEpisodesAndArcs.findArcForEpisode(episodeNumber)
        db.iconicSceneDao().upsert(
            IconicSceneEntity(
                id = "user_scene_${System.currentTimeMillis()}",
                title = title,
                episodeNumber = episodeNumber,
                arcId = arc.id,
                arcName = arc.persianName,
                characterIds = "",
                charactersText = charactersText,
                description = description,
                spoilerThresholdEpisode = episodeNumber,
                isUserCreated = true
            )
        )
    }

    suspend fun deleteCustomScene(id: String) = db.iconicSceneDao().deleteUserScene(id)

    suspend fun updateRoutine(dailyTarget: Int, futureDaysMask: Int) {
        prefsRepo.setDailyRoutine(dailyTarget, futureDaysMask)
        rebuildPlannedSchedule()
    }

    /**
     * Checks reliable online anime databases (Jikan/MAL & AniList fallback) for newly released
     * episodes and official metadata. Preserves all user watched statuses, notes, favorites, and logs.
     */
    suspend fun checkForEpisodeUpdates(context: Context): EpisodeUpdateResult = withContext(Dispatchers.IO) {
        ensureSeeded()
        val prefs = prefsRepo.getOnce()
        when (val result = EpisodeUpdateService.fetchUpdates(context, prefs.totalReleasedEpisodes)) {
            is EpisodeUpdateResult.Success -> {
                val newCap = maxOf(prefs.totalReleasedEpisodes, result.verifiedReleasedCount)
                db.withTransaction {
                    db.episodeDao().markReleasedUpTo(newCap)
                    for (patch in result.updatedEpisodes) {
                        val existing = db.episodeDao().getByNumber(patch.episodeNumber)
                        if (existing != null) {
                            db.episodeDao().update(
                                existing.copy(
                                    officialTitle = patch.officialTitle.ifBlank { existing.officialTitle },
                                    persianTitle = if (existing.persianTitle.contains("ثبت‌نشده") || existing.persianTitle.contains("هنوز منتشر نشده")) {
                                        "قسمت ${toPersianDigits(patch.episodeNumber)}: ${patch.officialTitle}"
                                    } else existing.persianTitle,
                                    releaseDate = if (patch.releaseDate != "ثبت‌نشده") patch.releaseDate else existing.releaseDate,
                                    classification = patch.classification,
                                    isMetadataVerified = true,
                                    isReleased = patch.episodeNumber <= newCap
                                )
                            )
                        } else {
                            val arc = SeedEpisodesAndArcs.findArcForEpisode(patch.episodeNumber)
                            db.episodeDao().upsertAll(
                                listOf(
                                    EpisodeEntity(
                                        episodeNumber = patch.episodeNumber,
                                        officialTitle = patch.officialTitle,
                                        persianTitle = "قسمت ${toPersianDigits(patch.episodeNumber)}: ${patch.officialTitle}",
                                        releaseDate = patch.releaseDate,
                                        arcId = arc.id,
                                        classification = patch.classification,
                                        isMetadataVerified = true,
                                        isReleased = patch.episodeNumber <= newCap
                                    )
                                )
                            )
                        }
                    }
                    // Ensure future buffer slots exist beyond newCap
                    val currentMax = db.episodeDao().getAllOnce().maxOfOrNull { it.episodeNumber } ?: 0
                    if (newCap + 20 > currentMax) {
                        val extraSlots = ((currentMax + 1)..(newCap + 20)).map { epNum ->
                            val arc = SeedEpisodesAndArcs.findArcForEpisode(epNum)
                            EpisodeEntity(
                                episodeNumber = epNum,
                                officialTitle = if (epNum <= newCap) "Episode $epNum" else "Future Episode #$epNum (Not Yet Released)",
                                persianTitle = if (epNum <= newCap) "قسمت ${toPersianDigits(epNum)} — ${arc.persianName}" else "قسمت ${toPersianDigits(epNum)} (هنوز منتشر نشده)",
                                releaseDate = if (epNum <= newCap) "ثبت‌نشده" else "آینده / نامشخص",
                                arcId = arc.id,
                                classification = "CANON",
                                isMetadataVerified = false,
                                isReleased = epNum <= newCap
                            )
                        }
                        db.episodeDao().insertIgnore(extraSlots)
                    }
                }
                val msg = "به‌روزرسانی موفق از ${result.sourceName}: مجموع ${toPersianDigits(newCap)} قسمت منتشرشده تأیید شد (${toPersianDigits(result.updatedEpisodes.size)} قسمت همگام‌سازی شد)."
                prefsRepo.setEpisodeUpdateStatus(
                    releasedCap = newCap,
                    epochMs = System.currentTimeMillis(),
                    message = msg,
                    failed = false
                )
                rebuildPlannedSchedule()
                result
            }

            is EpisodeUpdateResult.Failure -> {
                // Keep previous valid database & last successful update timestamp intact
                prefsRepo.setEpisodeUpdateStatus(
                    releasedCap = null,
                    epochMs = null,
                    message = result.errorMessagePersian,
                    failed = true
                )
                result
            }
        }
    }

    suspend fun saveQuizResult(quiz: QuizEntity): QuizEntity = withContext(Dispatchers.IO) {
        val existing = db.quizDao().getById(quiz.id)
        val newScore = quiz.score ?: 0
        val nowTs = quiz.completedAt ?: System.currentTimeMillis()
        val attemptDate = quiz.jalaliDateStr.ifBlank { JalaliCalendar.today().toIsoKey() }

        val updated = if (existing != null && existing.score != null) {
            val prevFirstScore = existing.firstAttemptScore ?: existing.score
            val prevFirstAt = existing.firstAttemptAt ?: existing.completedAt
            val nextCount = existing.attemptsCount + 1
            val nextBest = maxOf(existing.bestScore ?: existing.score, newScore)
            val historyArr = runCatching { JSONArray(existing.attemptsJson) }.getOrElse { JSONArray() }
            if (historyArr.length() == 0) {
                historyArr.put(
                    JSONObject().apply {
                        put("attempt", 1)
                        put("score", prevFirstScore)
                        put("date", existing.jalaliDateStr)
                        put("ts", prevFirstAt ?: existing.createdAt)
                    }
                )
            }
            historyArr.put(
                JSONObject().apply {
                    put("attempt", nextCount)
                    put("score", newScore)
                    put("date", attemptDate)
                    put("ts", nowTs)
                }
            )
            quiz.copy(
                createdAt = existing.createdAt,
                firstAttemptScore = prevFirstScore,
                firstAttemptAt = prevFirstAt,
                attemptsCount = nextCount,
                bestScore = nextBest,
                attemptsJson = historyArr.toString()
            )
        } else {
            val historyArr = JSONArray().apply {
                put(
                    JSONObject().apply {
                        put("attempt", 1)
                        put("score", newScore)
                        put("date", attemptDate)
                        put("ts", nowTs)
                    }
                )
            }
            quiz.copy(
                firstAttemptScore = newScore,
                firstAttemptAt = nowTs,
                attemptsCount = 1,
                bestScore = newScore,
                attemptsJson = historyArr.toString()
            )
        }
        db.quizDao().upsert(updated)
        updated
    }

    suspend fun logAiOperation(functionName: String, summaryPersian: String, status: String) = withContext(Dispatchers.IO) {
        val today = JalaliCalendar.today()
        db.aiOperationLogDao().insert(
            AiOperationLogEntity(
                functionName = functionName,
                summaryPersian = summaryPersian,
                status = status,
                timestamp = System.currentTimeMillis(),
                jalaliDateStr = today.toIsoKey()
            )
        )
    }

    suspend fun saveWatchedMoviesSelection(watchedMovieIds: Set<String>) = withContext(Dispatchers.IO) {
        val allMovies = db.movieDao().getAllOnce()
        db.withTransaction {
            allMovies.forEach { m ->
                db.movieDao().setWatched(m.id, m.id in watchedMovieIds)
            }
        }
    }

    /**
     * Updates released episode count or episode metadata JSON without ever erasing user notes,
     * watched status, favorites, or historical records.
     */
    suspend fun applyMetadataUpdate(newReleasedCap: Int, episodeUpdatesJson: String? = null): Int = withContext(Dispatchers.IO) {
        prefsRepo.setTotalReleasedEpisodes(newReleasedCap)
        db.episodeDao().markReleasedUpTo(newReleasedCap)
        var updatedCount = 0
        if (!episodeUpdatesJson.isNullOrBlank()) {
            val root = JSONObject(episodeUpdatesJson)
            val arr = root.optJSONArray("episodes") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val num = obj.optInt("episodeNumber", -1)
                if (num > 0) {
                    val official = obj.optString("officialTitle", "")
                    val persian = obj.optString("persianTitle", official)
                    val date = obj.optString("releaseDate", "ثبت‌نشده")
                    val cls = obj.optString("classification", "CANON")
                    val existing = db.episodeDao().getByNumber(num)
                    if (existing != null) {
                        db.episodeDao().update(
                            existing.copy(
                                officialTitle = official.ifBlank { existing.officialTitle },
                                persianTitle = persian.ifBlank { existing.persianTitle },
                                releaseDate = date.ifBlank { existing.releaseDate },
                                classification = cls,
                                isMetadataVerified = true,
                                isReleased = num <= newReleasedCap
                            )
                        )
                    } else {
                        val arc = SeedEpisodesAndArcs.findArcForEpisode(num)
                        db.episodeDao().upsertAll(
                            listOf(
                                EpisodeEntity(
                                    episodeNumber = num,
                                    officialTitle = official.ifBlank { "Episode $num" },
                                    persianTitle = persian.ifBlank { "قسمت $num" },
                                    releaseDate = date,
                                    arcId = arc.id,
                                    classification = cls,
                                    isMetadataVerified = official.isNotBlank(),
                                    isReleased = num <= newReleasedCap
                                )
                            )
                        )
                    }
                    updatedCount++
                }
            }
        }
        updatedCount
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        ensureSeeded()
        val prefs = prefsRepo.getOnce()
        val episodes = db.episodeDao().getAllOnce().filter { it.isWatched || it.isFavorite || it.personalNote.isNotBlank() }
        val arcs = db.storyArcDao().getAllOnce().filter { it.isFavorite }
        val movies = db.movieDao().getAllOnce().filter { it.isWatched || it.personalRating > 0 || it.personalNote.isNotBlank() || it.isFavorite }
        val chars = db.characterDao().getAllOnce().filter { it.isFavorite || it.personalNote.isNotBlank() }
        val weapons = db.weaponDao().getAllOnce().filter { it.isFavorite || it.personalNote.isNotBlank() }
        val techs = db.techniqueDao().getAllOnce().filter { it.isFavorite || it.personalNote.isNotBlank() }
        val scenes = db.iconicSceneDao().getAllOnce().filter { it.isUserCreated || it.isFavorite || it.personalNote.isNotBlank() }
        val logs = db.viewingLogDao().getAllOnce()
        val quizzes = db.quizDao().getAllOnce()
        val aiLogs = db.aiOperationLogDao().getAllOnce()

        JSONObject().apply {
            put("backupVersion", 3)
            put("exportedAt", System.currentTimeMillis())
            put("preferences", JSONObject().apply {
                put("hasSeenCinematicIntro", prefs.hasSeenCinematicIntro)
                put("isIntroMuted", prefs.isIntroMuted)
                put("hasCompletedTour", prefs.hasCompletedTour)
                put("hasCompletedOnboarding", prefs.hasCompletedOnboarding)
                put("startingEpisode", prefs.startingEpisode)
                put("startingEpisodeFullyWatched", prefs.startingEpisodeFullyWatched)
                put("startDateEpochDay", prefs.startDateEpochDay)
                put("startDateEstimated", prefs.startDateEstimated)
                put("previousRoutineEpisodes", prefs.previousRoutineEpisodes)
                put("previousViewingDaysMask", prefs.previousViewingDaysMask)
                put("historyMemoryLevel", prefs.historyMemoryLevel)
                put("futureViewingDaysMask", prefs.futureViewingDaysMask)
                put("dailyRoutineTarget", prefs.dailyRoutineTarget)
                put("reminderEnabled", prefs.reminderEnabled)
                put("reminderHour", prefs.reminderHour)
                put("reminderMinute", prefs.reminderMinute)
                put("darkModePreference", prefs.darkModePreference)
                put("spoilerProtectionEnabled", prefs.spoilerProtectionEnabled)
                put("extraEpisodesBank", prefs.extraEpisodesBank)
                put("missedEpisodesDebt", prefs.missedEpisodesDebt)
                put("totalReleasedEpisodes", prefs.totalReleasedEpisodes)
                put("celebratedBankMilestonesCsv", prefs.celebratedBankMilestonesCsv)
                put("reducedMotionEnabled", prefs.reducedMotionEnabled)
            })
            put("episodes", JSONArray().apply {
                episodes.forEach { ep ->
                    put(JSONObject().apply {
                        put("episodeNumber", ep.episodeNumber)
                        put("isWatched", ep.isWatched)
                        put("watchedEpochDay", ep.watchedEpochDay ?: JSONObject.NULL)
                        put("personalNote", ep.personalNote)
                        put("noteUpdatedAt", ep.noteUpdatedAt)
                        put("isFavorite", ep.isFavorite)
                    })
                }
            })
            put("favoriteArcIds", JSONArray().apply { arcs.forEach { put(it.id) } })
            put("movies", JSONArray().apply {
                movies.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("isWatched", m.isWatched)
                        put("personalRating", m.personalRating)
                        put("personalNote", m.personalNote)
                        put("isFavorite", m.isFavorite)
                    })
                }
            })
            put("characters", JSONArray().apply {
                chars.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("isFavorite", c.isFavorite)
                        put("personalNote", c.personalNote)
                    })
                }
            })
            put("weapons", JSONArray().apply {
                weapons.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.id)
                        put("isFavorite", w.isFavorite)
                        put("personalNote", w.personalNote)
                    })
                }
            })
            put("techniques", JSONArray().apply {
                techs.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("isFavorite", t.isFavorite)
                        put("personalNote", t.personalNote)
                    })
                }
            })
            put("scenes", JSONArray().apply {
                scenes.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("title", s.title)
                        put("episodeNumber", s.episodeNumber)
                        put("arcId", s.arcId)
                        put("arcName", s.arcName)
                        put("charactersText", s.charactersText)
                        put("description", s.description)
                        put("isUserCreated", s.isUserCreated)
                        put("isFavorite", s.isFavorite)
                        put("personalNote", s.personalNote)
                    })
                }
            })
            put("viewingLogs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("epochDay", l.epochDay)
                        put("jalaliDateStr", l.jalaliDateStr)
                        put("episodesWatched", l.episodesWatched)
                        put("targetEpisodes", l.targetEpisodes)
                        put("classification", l.classification)
                        put("notes", l.notes)
                        put("isBankRestDay", l.isBankRestDay)
                    })
                }
            })
            put("quizzes", JSONArray().apply {
                quizzes.forEach { q ->
                    put(JSONObject().apply {
                        put("id", q.id)
                        put("startEpisode", q.startEpisode)
                        put("endEpisode", q.endEpisode)
                        put("title", q.title)
                        put("createdAt", q.createdAt)
                        put("completedAt", q.completedAt ?: JSONObject.NULL)
                        put("score", q.score ?: JSONObject.NULL)
                        put("totalQuestions", q.totalQuestions)
                        put("answersJson", q.answersJson)
                        put("jalaliDateStr", q.jalaliDateStr)
                        put("firstAttemptScore", q.firstAttemptScore ?: JSONObject.NULL)
                        put("firstAttemptAt", q.firstAttemptAt ?: JSONObject.NULL)
                        put("attemptsCount", q.attemptsCount)
                        put("bestScore", q.bestScore ?: JSONObject.NULL)
                        put("attemptsJson", q.attemptsJson)
                    })
                }
            })
            put("aiOperationLogs", JSONArray().apply {
                aiLogs.forEach { a ->
                    put(JSONObject().apply {
                        put("functionName", a.functionName)
                        put("summaryPersian", a.summaryPersian)
                        put("status", a.status)
                        put("timestamp", a.timestamp)
                        put("jalaliDateStr", a.jalaliDateStr)
                    })
                }
            })
        }.toString(2)
    }

    suspend fun restoreBackupJson(jsonString: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            ensureSeeded()
            val root = JSONObject(jsonString)
            val pObj = root.getJSONObject("preferences")

            // Reset current user state cleanly before applying backup
            db.episodeDao().resetAllUserProgress()
            db.storyArcDao().resetUserProgress()
            db.movieDao().resetAllUserProgress()
            db.characterDao().resetAllUserProgress()
            db.weaponDao().resetAllUserProgress()
            db.techniqueDao().resetAllUserProgress()
            db.iconicSceneDao().deleteAllUserScenes()
            db.iconicSceneDao().resetSeededUserProgress()
            db.viewingLogDao().deleteAll()
            db.quizDao().deleteAll()
            db.aiOperationLogDao().deleteAll()

            prefsRepo.restoreFromPreferences(
                UserPreferences(
                    hasSeenCinematicIntro = pObj.optBoolean("hasSeenCinematicIntro", true),
                    isIntroMuted = pObj.optBoolean("isIntroMuted", false),
                    hasCompletedTour = pObj.optBoolean("hasCompletedTour", true),
                    hasCompletedOnboarding = pObj.optBoolean("hasCompletedOnboarding", true),
                    startingEpisode = pObj.optInt("startingEpisode", 0),
                    startingEpisodeFullyWatched = pObj.optBoolean("startingEpisodeFullyWatched", true),
                    startDateEpochDay = pObj.optLong("startDateEpochDay", JalaliCalendar.todayEpochDay()),
                    startDateEstimated = pObj.optBoolean("startDateEstimated", false),
                    previousRoutineEpisodes = pObj.optInt("previousRoutineEpisodes", 2),
                    previousViewingDaysMask = pObj.optInt("previousViewingDaysMask", 127),
                    historyMemoryLevel = pObj.optInt("historyMemoryLevel", 2),
                    futureViewingDaysMask = pObj.optInt("futureViewingDaysMask", 127),
                    dailyRoutineTarget = pObj.optInt("dailyRoutineTarget", 3),
                    reminderEnabled = pObj.optBoolean("reminderEnabled", false),
                    reminderHour = pObj.optInt("reminderHour", 20),
                    reminderMinute = pObj.optInt("reminderMinute", 0),
                    darkModePreference = pObj.optInt("darkModePreference", 1),
                    spoilerProtectionEnabled = pObj.optBoolean("spoilerProtectionEnabled", true),
                    extraEpisodesBank = pObj.optInt("extraEpisodesBank", 0),
                    missedEpisodesDebt = pObj.optInt("missedEpisodesDebt", 0),
                    totalReleasedEpisodes = pObj.optInt("totalReleasedEpisodes", 1180).coerceAtLeast(1180),
                    celebratedBankMilestonesCsv = pObj.optString("celebratedBankMilestonesCsv", ""),
                    reducedMotionEnabled = pObj.optBoolean("reducedMotionEnabled", false)
                )
            )

            val epArr = root.optJSONArray("episodes") ?: JSONArray()
            for (i in 0 until epArr.length()) {
                val obj = epArr.getJSONObject(i)
                val num = obj.getInt("episodeNumber")
                val watched = obj.optBoolean("isWatched", false)
                val day = if (obj.isNull("watchedEpochDay")) null else obj.optLong("watchedEpochDay")
                db.episodeDao().setEpisodeWatched(num, watched, day)
                db.episodeDao().setFavorite(num, obj.optBoolean("isFavorite", false))
                val restoredNote = obj.optString("personalNote", "")
                val restoredUpdatedAt = obj.optLong("noteUpdatedAt", if (restoredNote.isNotBlank()) System.currentTimeMillis() else 0L)
                db.episodeDao().setNote(num, restoredNote, restoredUpdatedAt)
            }

            val arcArr = root.optJSONArray("favoriteArcIds") ?: JSONArray()
            for (i in 0 until arcArr.length()) {
                db.storyArcDao().setFavorite(arcArr.getString(i), true)
            }

            val mArr = root.optJSONArray("movies") ?: JSONArray()
            for (i in 0 until mArr.length()) {
                val obj = mArr.getJSONObject(i)
                val id = obj.getString("id")
                db.movieDao().setWatched(id, obj.optBoolean("isWatched", false))
                db.movieDao().setRating(id, obj.optInt("personalRating", 0))
                db.movieDao().setNote(id, obj.optString("personalNote", ""))
                db.movieDao().setFavorite(id, obj.optBoolean("isFavorite", false))
            }

            val cArr = root.optJSONArray("characters") ?: JSONArray()
            for (i in 0 until cArr.length()) {
                val obj = cArr.getJSONObject(i)
                val id = obj.getString("id")
                db.characterDao().setFavorite(id, obj.optBoolean("isFavorite", false))
                db.characterDao().setNote(id, obj.optString("personalNote", ""))
            }

            val wArr = root.optJSONArray("weapons") ?: JSONArray()
            for (i in 0 until wArr.length()) {
                val obj = wArr.getJSONObject(i)
                val id = obj.getString("id")
                db.weaponDao().setFavorite(id, obj.optBoolean("isFavorite", false))
                db.weaponDao().setNote(id, obj.optString("personalNote", ""))
            }

            val tArr = root.optJSONArray("techniques") ?: JSONArray()
            for (i in 0 until tArr.length()) {
                val obj = tArr.getJSONObject(i)
                val id = obj.getString("id")
                db.techniqueDao().setFavorite(id, obj.optBoolean("isFavorite", false))
                db.techniqueDao().setNote(id, obj.optString("personalNote", ""))
            }

            val sArr = root.optJSONArray("scenes") ?: JSONArray()
            for (i in 0 until sArr.length()) {
                val obj = sArr.getJSONObject(i)
                val id = obj.getString("id")
                if (obj.optBoolean("isUserCreated", false)) {
                    db.iconicSceneDao().upsert(
                        IconicSceneEntity(
                            id = id,
                            title = obj.optString("title", ""),
                            episodeNumber = obj.optInt("episodeNumber", 1),
                            arcId = obj.optString("arcId", "romance_dawn"),
                            arcName = obj.optString("arcName", ""),
                            characterIds = "",
                            charactersText = obj.optString("charactersText", ""),
                            description = obj.optString("description", ""),
                            spoilerThresholdEpisode = obj.optInt("episodeNumber", 1),
                            isUserCreated = true,
                            personalNote = obj.optString("personalNote", ""),
                            isFavorite = obj.optBoolean("isFavorite", false)
                        )
                    )
                } else {
                    db.iconicSceneDao().setFavorite(id, obj.optBoolean("isFavorite", false))
                    db.iconicSceneDao().setNote(id, obj.optString("personalNote", ""))
                }
            }

            val lArr = root.optJSONArray("viewingLogs") ?: JSONArray()
            val logs = mutableListOf<ViewingLogEntity>()
            for (i in 0 until lArr.length()) {
                val obj = lArr.getJSONObject(i)
                val day = obj.getLong("epochDay")
                val canonicalStr = JalaliCalendar.fromEpochDay(day).toIsoKey()
                logs.add(
                    ViewingLogEntity(
                        epochDay = day,
                        jalaliDateStr = obj.optString("jalaliDateStr", "").ifBlank { canonicalStr },
                        episodesWatched = obj.optInt("episodesWatched", 0),
                        targetEpisodes = obj.optInt("targetEpisodes", 0),
                        classification = obj.optString("classification", LogClassification.ACTUAL.name),
                        notes = obj.optString("notes", ""),
                        isBankRestDay = obj.optBoolean("isBankRestDay", false)
                    )
                )
            }
            if (logs.isNotEmpty()) db.viewingLogDao().upsertAll(logs)

            val qArr = root.optJSONArray("quizzes") ?: JSONArray()
            for (i in 0 until qArr.length()) {
                val obj = qArr.getJSONObject(i)
                val restoredScore = if (obj.isNull("score")) null else obj.optInt("score")
                val restoredFirstScore = if (obj.isNull("firstAttemptScore")) restoredScore else obj.optInt("firstAttemptScore")
                val restoredCompletedAt = if (obj.isNull("completedAt")) null else obj.optLong("completedAt")
                val restoredFirstAt = if (obj.isNull("firstAttemptAt")) restoredCompletedAt else obj.optLong("firstAttemptAt")
                db.quizDao().upsert(
                    QuizEntity(
                        id = obj.getString("id"),
                        startEpisode = obj.getInt("startEpisode"),
                        endEpisode = obj.getInt("endEpisode"),
                        title = obj.optString("title", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        completedAt = restoredCompletedAt,
                        score = restoredScore,
                        totalQuestions = obj.optInt("totalQuestions", 10),
                        answersJson = obj.optString("answersJson", "{}"),
                        jalaliDateStr = obj.optString("jalaliDateStr", ""),
                        firstAttemptScore = restoredFirstScore,
                        firstAttemptAt = restoredFirstAt,
                        attemptsCount = obj.optInt("attemptsCount", 1).coerceAtLeast(1),
                        bestScore = if (obj.isNull("bestScore")) restoredScore else obj.optInt("bestScore"),
                        attemptsJson = obj.optString("attemptsJson", "[]")
                    )
                )
            }

            val aArr = root.optJSONArray("aiOperationLogs") ?: JSONArray()
            for (i in 0 until aArr.length()) {
                val obj = aArr.getJSONObject(i)
                db.aiOperationLogDao().insert(
                    AiOperationLogEntity(
                        functionName = obj.optString("functionName", ""),
                        summaryPersian = obj.optString("summaryPersian", ""),
                        status = obj.optString("status", "SUCCESS"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        jalaliDateStr = obj.optString("jalaliDateStr", "")
                    )
                )
            }
            true
        }.getOrDefault(false)
    }

    suspend fun resetAllApplicationData() = withContext(Dispatchers.IO) {
        db.episodeDao().resetAllUserProgress()
        db.storyArcDao().resetUserProgress()
        db.movieDao().resetAllUserProgress()
        db.characterDao().resetAllUserProgress()
        db.weaponDao().resetAllUserProgress()
        db.techniqueDao().resetAllUserProgress()
        db.iconicSceneDao().deleteAllUserScenes()
        db.iconicSceneDao().resetSeededUserProgress()
        db.viewingLogDao().deleteAll()
        db.quizDao().deleteAll()
        db.aiOperationLogDao().deleteAll()
        prefsRepo.resetAll()
    }
}
