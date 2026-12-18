package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.LogClassification
import com.example.data.local.QuizEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.JourneyRepository
import com.example.data.repository.OnboardingInput
import com.example.domain.AiAssistantEngine
import com.example.domain.AiVisualWidget
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.ALL_WEEKDAYS_MASK
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class JourneyPersistenceRobolectricTest {

    private lateinit var context: Context
    private lateinit var dbFile: File
    private lateinit var db: AppDatabase
    private lateinit var prefsRepo: UserPreferencesRepository
    private lateinit var repo: JourneyRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        dbFile = File(context.filesDir, "test_journey_${System.nanoTime()}.db")
        if (dbFile.exists()) dbFile.delete()
        prefsRepo = UserPreferencesRepository(context)
        runBlocking { prefsRepo.resetAll() }
        openFreshRepo()
    }

    @After
    fun teardown() {
        if (::db.isInitialized && db.isOpen) db.close()
        if (::dbFile.isInitialized && dbFile.exists()) dbFile.delete()
    }

    private fun openFreshRepo() {
        if (::db.isInitialized && db.isOpen) db.close()
        db = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        repo = JourneyRepository(context, db, prefsRepo)
    }

    @Test
    fun `onboarding with watched movies and calendar CRUD persist across app close and reopen`() = runBlocking {
        val targetDate = JalaliDate(1404, 6, 15).toEpochDay()
        repo.completeOnboarding(
            OnboardingInput(
                startingEpisode = 25,
                startingEpisodeFullyWatched = true,
                startDateEpochDay = targetDate - 10,
                startDateEstimated = false,
                previousRoutineEpisodes = 3,
                previousViewingDaysMask = ALL_WEEKDAYS_MASK,
                historyMemoryLevel = 2,
                historicalRecords = emptyList(),
                watchedMovieIds = setOf("m1", "m15"),
                futureViewingDaysMask = ALL_WEEKDAYS_MASK,
                dailyRoutineTarget = 4,
                reminderEnabled = false,
                reminderHour = 20,
                reminderMinute = 0
            )
        )

        // Add calendar log -> verify ACTUAL saved with exact Jalali ISO key
        repo.upsertHistoricalOrCalendarLog(targetDate, episodesWatched = 6, notes = "روز عالی", asActual = true)
        val initialLogs = repo.viewingLogsFlow.first()
        val added = initialLogs.firstOrNull { it.epochDay == targetDate }
        assertNotNull(added)
        assertEquals("1404-06-15", added!!.jalaliDateStr)
        assertEquals(6, added.episodesWatched)
        assertEquals(LogClassification.ACTUAL.name, added.classification)

        // Edit the same calendar record
        repo.upsertHistoricalOrCalendarLog(targetDate, episodesWatched = 2, notes = "ویرایش‌شده", asActual = true)
        val edited = repo.viewingLogsFlow.first().first { it.epochDay == targetDate }
        assertEquals(2, edited.episodesWatched)
        assertEquals("ویرایش‌شده", edited.notes)

        // Simulate closing and reopening the application (fresh Room DB & Repository instance)
        openFreshRepo()
        repo.ensureSeeded()

        val reopenedMovies = repo.moviesFlow.first()
        assertTrue(reopenedMovies.first { it.id == "m1" }.isWatched)
        assertTrue(reopenedMovies.first { it.id == "m15" }.isWatched)
        assertFalse(reopenedMovies.first { it.id == "m14" }.isWatched)

        val reopenedLogs = repo.viewingLogsFlow.first()
        val persistedLog = reopenedLogs.firstOrNull { it.epochDay == targetDate }
        assertNotNull(persistedLog)
        assertEquals(2, persistedLog!!.episodesWatched)
        assertEquals("ویرایش‌شده", persistedLog.notes)

        // Update routine target -> planned schedule rebuilds cleanly
        repo.updateRoutine(8, ALL_WEEKDAYS_MASK)
        assertEquals(8, repo.preferencesFlow.first().dailyRoutineTarget)
        val plannedLogs = repo.viewingLogsFlow.first().filter { it.classification == LogClassification.PLANNED.name }
        assertTrue(plannedLogs.isNotEmpty())
        assertTrue(plannedLogs.any { it.targetEpisodes == 8 })

        // Delete calendar record and verify persistence after reopen
        repo.deleteViewingLog(targetDate)
        openFreshRepo()
        val afterDelete = repo.viewingLogsFlow.first().firstOrNull { it.epochDay == targetDate }
        assertNull(afterDelete)
    }

    @Test
    fun `metadata update preserves watched statuses notes and favorites`() = runBlocking {
        repo.ensureSeeded()
        repo.toggleEpisodeWatched(12, true)
        repo.setEpisodeNote(12, "یادداشت شخصی مهم")
        repo.setEpisodeFavorite(12, true)

        val updateJson = """
            {
              "episodes": [
                {
                  "episodeNumber": 1181,
                  "officialTitle": "Return to Elbaph",
                  "persianTitle": "بازگشت به الباف",
                  "releaseDate": "2026-12-20",
                  "classification": "CANON"
                }
              ]
            }
        """.trimIndent()
        val updatedCount = repo.applyMetadataUpdate(1181, updateJson)
        assertEquals(1, updatedCount)

        val allEps = repo.episodesFlow.first().associateBy { it.episodeNumber }
        val ep12 = allEps[12]!!
        assertTrue(ep12.isWatched)
        assertTrue(ep12.isFavorite)
        assertEquals("یادداشت شخصی مهم", ep12.personalNote)

        val ep1181 = allEps[1181]!!
        assertTrue(ep1181.isReleased)
        assertEquals("Return to Elbaph", ep1181.officialTitle)
    }

    @Test
    fun `ai assistant executes confirmed tool mutations enforces spoiler protection and logs operations`() = runBlocking {
        repo.ensureSeeded()
        repo.markEpisodesUpTo(15)
        val prefs = repo.preferencesFlow.first().copy(spoilerProtectionEnabled = true)
        val episodes = repo.episodesFlow.first()
        val arcs = repo.arcsFlow.first()
        val movies = repo.moviesFlow.first()
        val chars = repo.charactersFlow.first()
        val weapons = repo.weaponsFlow.first()
        val techs = repo.techniquesFlow.first()
        val scenes = repo.scenesFlow.first()
        val islands = repo.islandsFlow.first()
        val logs = repo.viewingLogsFlow.first()

        val stats = com.example.domain.JourneyCalculator.computeStats(
            prefs = prefs,
            episodes = episodes,
            arcs = arcs,
            movies = movies,
            characters = chars,
            weapons = weapons,
            techniques = techs,
            scenes = scenes,
            islands = islands,
            logs = logs
        )

        val uiState = JourneyUiState(
            isLoaded = true,
            preferences = prefs,
            episodes = episodes,
            arcs = arcs,
            movies = movies,
            characters = chars,
            weapons = weapons,
            techniques = techs,
            scenes = scenes,
            islands = islands,
            viewingLogs = logs,
            stats = stats
        )

        // 1. Spoiler protection blocks late-game characters (e.g., Kaido) at episode 15
        val spoilerReply = AiAssistantEngine.evaluateOfflineIntentAndTools("درباره کایدو توضیح بده", uiState, repo)
        assertTrue(spoilerReply.text.contains("محافظت از اسپویل فعال است"))

        // 2. Stats prompt produces live stats + PROGRESS_CHART widget + logs read tool
        val statsReply = AiAssistantEngine.evaluateOfflineIntentAndTools("آمار پیشرفت من رو نشون بده", uiState, repo)
        assertEquals(AiVisualWidget.PROGRESS_CHART, statsReply.widget)
        assertTrue(statsReply.toolsUsed.contains("calculateViewingStatistics"))

        // 3. Routine change prompt generates a PENDING confirmation action
        val routinePrompt = AiAssistantEngine.evaluateOfflineIntentAndTools("روتین روزانه رو بکن ۷ قسمت", uiState, repo)
        val pending = routinePrompt.pendingAction
        assertNotNull(pending)
        assertEquals("updateViewingRoutine", pending!!.toolName)
        assertEquals(7, pending.intArg1)

        // Execute confirmed action -> updates real DataStore & Room ai_operation_logs
        val execReply = AiAssistantEngine.executeConfirmedAction(
            action = pending,
            context = context,
            repo = repo,
            onOpenQuizBlock = { _, _ -> }
        )
        assertEquals(AiVisualWidget.VIEWING_SCHEDULE, execReply.widget)
        assertEquals(7, repo.preferencesFlow.first().dailyRoutineTarget)

        val aiOps = repo.aiOpsFlow.first()
        assertTrue(aiOps.any { it.functionName == "updateViewingRoutine" && it.status == "SUCCESS" })

        // 4. Quiz history persists cleanly
        val quiz = QuizEntity(
            id = "quiz_1_10",
            startEpisode = 1,
            endEpisode = 10,
            title = "آزمون قسمت‌های 1 تا 10",
            createdAt = 1000L,
            completedAt = 2000L,
            score = 9,
            totalQuestions = 10,
            answersJson = "{\"q_1_10_1\":1}",
            jalaliDateStr = JalaliCalendar.today().toIsoKey()
        )
        repo.saveQuizResult(quiz)
        assertEquals(9, repo.quizzesFlow.first().first { it.id == "quiz_1_10" }.score)
    }
}
