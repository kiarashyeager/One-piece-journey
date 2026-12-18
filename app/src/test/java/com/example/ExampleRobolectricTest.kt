package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.QuizEntity
import com.example.data.repository.JourneyRepository
import com.example.domain.AiAssistantEngine
import com.example.domain.AiVisualWidget
import com.example.domain.JourneyCalculator
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.ALL_WEEKDAYS_MASK
import com.example.util.JalaliCalendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("One Piece Journey", context.getString(R.string.app_name))
    }

    @Test
    fun `end to end first launch onboarding with wordmark bank notes ai quiz episodes and calendar`() {
        // 1. Cinematic Intro -> Tour
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("intro_skip_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("intro_skip_button").assertIsDisplayed().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("tour_next_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("خانه").assertIsDisplayed()
        composeRule.onNodeWithTag("tour_next_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("قسمت‌ها").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("قسمت‌ها").assertIsDisplayed()

        // Skip tour to enter Onboarding Wizard Step 1
        composeRule.onNodeWithTag("tour_skip_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("wizard_next_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("تا الان وان‌پیس رو تا قسمت چند دیدی؟").assertIsDisplayed()

        // Set episode 20 so Otaku Q&A blocks 1-10 and 11-20 are immediately unlocked
        composeRule.onNodeWithTag("wizard_episode_input").performTextInput("20")
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Step 2 -> Step 9 (Movies)
        composeRule.onNodeWithText("از چه تاریخی تماشای وان‌پیس رو شروع کردی؟").assertIsDisplayed()
        repeat(7) {
            composeRule.onNodeWithTag("wizard_next_button").performClick()
            composeRule.waitForIdle()
        }

        // Step 9: Watched Movies selection
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("کدام فیلم‌های وان‌پیس را تماشا کرده‌ای؟").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_movies_select_all").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Step 10 Summary -> Confirm setup -> Main Dashboard
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wizard_confirm_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_confirm_button").performClick()

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("home_dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify separated StrawHatSkullLogo + OnePieceWordmark + prominent Episode Bank card directly below
        composeRule.onNodeWithTag("straw_hat_skull_logo").assertIsDisplayed()
        composeRule.onNodeWithTag("one_piece_wordmark").assertIsDisplayed()
        composeRule.onNodeWithTag("home_episode_bank_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_episode_bank_balance", useUnmergedTree = true).assertIsDisplayed()

        // Scroll to Quick Next Episode button below hero banner
        composeRule.onNodeWithTag("home_dashboard_list").performScrollToNode(hasTestTag("home_next_episode_button"))
        composeRule.onNodeWithTag("home_next_episode_button").assertIsDisplayed()

        // Scroll back up to open Episode Bank screen from Home card
        composeRule.onNodeWithTag("home_dashboard_list").performScrollToNode(hasTestTag("home_episode_bank_card"))
        composeRule.onNodeWithTag("home_episode_bank_card").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("episode_bank_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("bank_balance_text").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_home").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("home_dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }

        // Scroll Home Dashboard LazyColumn and open AI Assistant card
        composeRule.onNodeWithTag("home_dashboard_list").performScrollToNode(hasTestTag("home_ai_assistant_button"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_ai_assistant_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("ai_prompt_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_prompt_input").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_history_button").assertIsDisplayed()

        // Open Otaku Quiz via TopAppBar icon
        composeRule.onNodeWithTag("topbar_quiz_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("quiz_start_quiz_1_10").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("quiz_start_quiz_1_10").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("quiz_next_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("quiz_option_0").assertIsDisplayed()

        // Open Calendar via Bottom Navigation and verify year navigation + Today button
        composeRule.onNodeWithTag("bottom_nav_calendar").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("calendar_month_title").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("calendar_prev_year").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("calendar_today_button").assertIsDisplayed().performClick()

        // Open Episodes screen, verify live update button AND dedicated episode note button & EpisodeNotesScreen
        composeRule.onNodeWithTag("bottom_nav_episodes").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("episodes_check_updates_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("episodes_check_updates_button").assertIsDisplayed()
        composeRule.onNodeWithTag("episode_note_button_1").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("episode_note_editor_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("episode_note_editor_input").performTextInput("آغاز ماجراجویی شگفت‌انگیز!")
        composeRule.onNodeWithTag("episode_note_editor_save").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("episode_note_editor_input").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithTag("episodes_open_notes_screen_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("episode_notes_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("episode_note_card_1").assertIsDisplayed()
    }

    @Test
    fun `repository persistence for episode bank milestones notes quiz retries and ai tools`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = JourneyRepository(context)
        repo.ensureSeeded()
        repo.updateRoutine(dailyTarget = 6, futureDaysMask = ALL_WEEKDAYS_MASK)

        val today = JalaliCalendar.todayEpochDay()
        // Bank rest day refused when bank is 0
        assertFalse(repo.takeBankRestDay(today))

        // Log +16 extra (watched 22 vs target 6) -> milestone 10 unlocked once
        val day1 = today - 2L
        val m1 = repo.logDailyEpisodes(day1, 22, notes = "روز پرانرژی", markNextEpisodes = false)
        assertTrue(10 in m1)
        // Re-logging without crossing 20 should NOT re-trigger milestone 10
        val m2 = repo.logDailyEpisodes(day1 - 1L, 7, notes = "", markNextEpisodes = false)
        assertFalse(10 in m2)

        // Now bank = +17 -> Bank rest day on today succeeds, deducts 6 -> bank = +11, unwatched episode 1 untouched
        assertTrue(repo.takeBankRestDay(today))
        val episodesAfterRest = repo.episodesFlow.first()
        assertFalse(episodesAfterRest.first { it.episodeNumber == 1 }.isWatched)

        // Change routine 6 -> 8; historical log keeps targetEpisodes = 6 and bank remains +11
        repo.updateRoutine(dailyTarget = 8, futureDaysMask = ALL_WEEKDAYS_MASK)
        val logsAfterRoutineChange = repo.viewingLogsFlow.first()
        assertEquals(6, logsAfterRoutineChange.first { it.epochDay == today }.targetEpisodes)

        // Personal Episode Notes Tests A-H: separate notes per episode + unaffected by calendar/routine
        repo.setEpisodeNote(24, "تئوری درباره میهوک و زورو")
        repo.setEpisodeNote(25, "نبرد دون کریگ")
        val epsWithNotes = repo.episodesFlow.first()
        val ep24 = epsWithNotes.first { it.episodeNumber == 24 }
        val ep25 = epsWithNotes.first { it.episodeNumber == 25 }
        assertEquals("تئوری درباره میهوک و زورو", ep24.personalNote)
        assertEquals("نبرد دون کریگ", ep25.personalNote)
        assertTrue(ep24.noteUpdatedAt > 0L)
        repo.setEpisodeNote(25, "")
        val afterDelete25 = repo.episodesFlow.first()
        assertEquals("", afterDelete25.first { it.episodeNumber == 25 }.personalNote)
        assertEquals("تئوری درباره میهوک و زورو", afterDelete25.first { it.episodeNumber == 24 }.personalNote)

        // Quiz retry preserves original firstAttemptScore & records multi-attempt history
        val q1 = repo.saveQuizResult(
            QuizEntity(
                id = "quiz_1_10",
                startEpisode = 1,
                endEpisode = 10,
                title = "بازه ۱ تا ۱۰",
                createdAt = 1000L,
                completedAt = 2000L,
                score = 6,
                totalQuestions = 10,
                answersJson = "{}",
                jalaliDateStr = "1404-06-01"
            )
        )
        assertEquals(6, q1.firstAttemptScore)
        assertEquals(1, q1.attemptsCount)

        val q2 = repo.saveQuizResult(
            QuizEntity(
                id = "quiz_1_10",
                startEpisode = 1,
                endEpisode = 10,
                title = "بازه ۱ تا ۱۰",
                createdAt = 1000L,
                completedAt = 3000L,
                score = 9,
                totalQuestions = 10,
                answersJson = "{}",
                jalaliDateStr = "1404-06-02"
            )
        )
        assertEquals(6, q2.firstAttemptScore)
        assertEquals(9, q2.score)
        assertEquals(9, q2.bestScore)
        assertEquals(2, q2.attemptsCount)
        assertEquals(2, JSONArray(q2.attemptsJson).length())

        // AI Assistant reads live Episode Bank & Episode Notes without hallucinating
        val prefs = repo.preferencesFlow.first()
        val stats = JourneyCalculator.computeStats(
            prefs = prefs,
            episodes = afterDelete25,
            arcs = repo.arcsFlow.first(),
            movies = repo.moviesFlow.first(),
            characters = repo.charactersFlow.first(),
            weapons = repo.weaponsFlow.first(),
            techniques = repo.techniquesFlow.first(),
            scenes = repo.scenesFlow.first(),
            islands = repo.islandsFlow.first(),
            logs = logsAfterRoutineChange,
            todayEpochDay = today
        )
        val liveState = JourneyUiState(
            isLoaded = true,
            preferences = prefs,
            episodes = afterDelete25,
            arcs = repo.arcsFlow.first(),
            movies = repo.moviesFlow.first(),
            characters = repo.charactersFlow.first(),
            weapons = repo.weaponsFlow.first(),
            techniques = repo.techniquesFlow.first(),
            scenes = repo.scenesFlow.first(),
            islands = repo.islandsFlow.first(),
            viewingLogs = logsAfterRoutineChange,
            quizzes = listOf(q2),
            stats = stats
        )
        val bankReply = AiAssistantEngine.processPrompt("قسمت‌های ذخیره من الان چقدره؟", liveState, repo, context)
        assertEquals(AiVisualWidget.EPISODE_BANK, bankReply.widget)
        assertTrue("getEpisodeBank" in bankReply.toolsUsed)

        val notesReply = AiAssistantEngine.processPrompt("یادداشت قسمت ۲۴ چیه؟", liveState, repo, context)
        assertTrue(notesReply.text.contains("تئوری درباره میهوک و زورو"))
    }
}
