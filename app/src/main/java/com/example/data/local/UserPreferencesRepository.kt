package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.ALL_WEEKDAYS_MASK
import com.example.util.JalaliCalendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "one_piece_journey_prefs")

enum class AiProviderMode(val persianLabel: String) {
    LOCAL_OFFLINE("دستیار آفلاین داخلی (رایگان و بدون اینترنت)"),
    GEMINI_API("Google Gemini (نیازمند کلید API و اینترنت)"),
    OPENAI_COMPATIBLE("OpenAI / سازگار (نیازمند کلید API و اینترنت)")
}

data class UserPreferences(
    val hasSeenCinematicIntro: Boolean = false,
    val isIntroMuted: Boolean = false,
    val hasCompletedTour: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val startingEpisode: Int = 0,
    val startingEpisodeFullyWatched: Boolean = true,
    val startDateEpochDay: Long = JalaliCalendar.todayEpochDay(),
    val startDateEstimated: Boolean = false,
    val previousRoutineEpisodes: Int = 2,
    val previousViewingDaysMask: Int = ALL_WEEKDAYS_MASK,
    val historyMemoryLevel: Int = 2,
    val futureViewingDaysMask: Int = ALL_WEEKDAYS_MASK,
    val dailyRoutineTarget: Int = 3,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val darkModePreference: Int = 1,
    val spoilerProtectionEnabled: Boolean = true,
    val extraEpisodesBank: Int = 0,
    val missedEpisodesDebt: Int = 0,
    val totalReleasedEpisodes: Int = 1180,
    val lastEpisodeUpdateEpochMs: Long = 0L,
    val lastEpisodeUpdateMessage: String = "هنوز همگام‌سازی آنلاین انجام نشده است (داده پایه تا قسمت ۱۱۸۰)",
    val lastEpisodeUpdateFailed: Boolean = false,
    val aiProviderMode: String = AiProviderMode.LOCAL_OFFLINE.name,
    val aiApiKey: String = "",
    val aiModelName: String = "gemini-2.5-flash",
    val celebratedBankMilestonesCsv: String = "",
    val reducedMotionEnabled: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_intro")
        val IS_INTRO_MUTED = booleanPreferencesKey("is_intro_muted")
        val HAS_COMPLETED_TOUR = booleanPreferencesKey("has_completed_tour")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val STARTING_EPISODE = intPreferencesKey("starting_episode")
        val STARTING_EP_FULLY_WATCHED = booleanPreferencesKey("starting_ep_fully_watched")
        val START_DATE_EPOCH_DAY = longPreferencesKey("start_date_epoch_day")
        val START_DATE_ESTIMATED = booleanPreferencesKey("start_date_estimated")
        val PREV_ROUTINE = intPreferencesKey("prev_routine")
        val PREV_DAYS_MASK = intPreferencesKey("prev_days_mask")
        val HISTORY_MEMORY_LEVEL = intPreferencesKey("history_memory_level")
        val FUTURE_DAYS_MASK = intPreferencesKey("future_days_mask")
        val DAILY_ROUTINE_TARGET = intPreferencesKey("daily_routine_target")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val DARK_MODE_PREF = intPreferencesKey("dark_mode_pref")
        val SPOILER_PROTECTION = booleanPreferencesKey("spoiler_protection")
        val EXTRA_EPISODES_BANK = intPreferencesKey("extra_episodes_bank")
        val MISSED_EPISODES_DEBT = intPreferencesKey("missed_episodes_debt")
        val TOTAL_RELEASED_EPISODES = intPreferencesKey("total_released_episodes")
        val LAST_EP_UPDATE_MS = longPreferencesKey("last_ep_update_ms")
        val LAST_EP_UPDATE_MSG = stringPreferencesKey("last_ep_update_msg")
        val LAST_EP_UPDATE_FAILED = booleanPreferencesKey("last_ep_update_failed")
        val AI_PROVIDER_MODE = stringPreferencesKey("ai_provider_mode")
        val AI_API_KEY = stringPreferencesKey("ai_api_key")
        val AI_MODEL_NAME = stringPreferencesKey("ai_model_name")
        val CELEBRATED_BANK_MILESTONES = stringPreferencesKey("celebrated_bank_milestones")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            hasSeenCinematicIntro = prefs[Keys.HAS_SEEN_INTRO] ?: false,
            isIntroMuted = prefs[Keys.IS_INTRO_MUTED] ?: false,
            hasCompletedTour = prefs[Keys.HAS_COMPLETED_TOUR] ?: false,
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            startingEpisode = prefs[Keys.STARTING_EPISODE] ?: 0,
            startingEpisodeFullyWatched = prefs[Keys.STARTING_EP_FULLY_WATCHED] ?: true,
            startDateEpochDay = prefs[Keys.START_DATE_EPOCH_DAY] ?: JalaliCalendar.todayEpochDay(),
            startDateEstimated = prefs[Keys.START_DATE_ESTIMATED] ?: false,
            previousRoutineEpisodes = prefs[Keys.PREV_ROUTINE] ?: 2,
            previousViewingDaysMask = prefs[Keys.PREV_DAYS_MASK] ?: ALL_WEEKDAYS_MASK,
            historyMemoryLevel = prefs[Keys.HISTORY_MEMORY_LEVEL] ?: 2,
            futureViewingDaysMask = prefs[Keys.FUTURE_DAYS_MASK] ?: ALL_WEEKDAYS_MASK,
            dailyRoutineTarget = prefs[Keys.DAILY_ROUTINE_TARGET] ?: 3,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            darkModePreference = prefs[Keys.DARK_MODE_PREF] ?: 1,
            spoilerProtectionEnabled = prefs[Keys.SPOILER_PROTECTION] ?: true,
            extraEpisodesBank = prefs[Keys.EXTRA_EPISODES_BANK] ?: 0,
            missedEpisodesDebt = prefs[Keys.MISSED_EPISODES_DEBT] ?: 0,
            totalReleasedEpisodes = (prefs[Keys.TOTAL_RELEASED_EPISODES] ?: 1180).coerceAtLeast(1180),
            lastEpisodeUpdateEpochMs = prefs[Keys.LAST_EP_UPDATE_MS] ?: 0L,
            lastEpisodeUpdateMessage = prefs[Keys.LAST_EP_UPDATE_MSG] ?: "هنوز همگام‌سازی آنلاین انجام نشده است (داده پایه تا قسمت ۱۱۸۰)",
            lastEpisodeUpdateFailed = prefs[Keys.LAST_EP_UPDATE_FAILED] ?: false,
            aiProviderMode = prefs[Keys.AI_PROVIDER_MODE] ?: AiProviderMode.LOCAL_OFFLINE.name,
            aiApiKey = prefs[Keys.AI_API_KEY] ?: "",
            aiModelName = prefs[Keys.AI_MODEL_NAME] ?: "gemini-2.5-flash",
            celebratedBankMilestonesCsv = prefs[Keys.CELEBRATED_BANK_MILESTONES] ?: "",
            reducedMotionEnabled = prefs[Keys.REDUCED_MOTION] ?: false
        )
    }

    suspend fun getOnce(): UserPreferences = preferencesFlow.first()

    suspend fun setHasSeenIntro(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_INTRO] = seen }
    }

    suspend fun setIntroMuted(muted: Boolean) {
        context.dataStore.edit { it[Keys.IS_INTRO_MUTED] = muted }
    }

    suspend fun setHasCompletedTour(completed: Boolean) {
        context.dataStore.edit { it[Keys.HAS_COMPLETED_TOUR] = completed }
    }

    suspend fun saveOnboardingAnswers(
        startingEpisode: Int,
        startingEpisodeFullyWatched: Boolean,
        startDateEpochDay: Long,
        startDateEstimated: Boolean,
        previousRoutineEpisodes: Int,
        previousViewingDaysMask: Int,
        historyMemoryLevel: Int,
        futureViewingDaysMask: Int,
        dailyRoutineTarget: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = true
            prefs[Keys.STARTING_EPISODE] = startingEpisode
            prefs[Keys.STARTING_EP_FULLY_WATCHED] = startingEpisodeFullyWatched
            prefs[Keys.START_DATE_EPOCH_DAY] = startDateEpochDay
            prefs[Keys.START_DATE_ESTIMATED] = startDateEstimated
            prefs[Keys.PREV_ROUTINE] = previousRoutineEpisodes
            prefs[Keys.PREV_DAYS_MASK] = previousViewingDaysMask
            prefs[Keys.HISTORY_MEMORY_LEVEL] = historyMemoryLevel
            prefs[Keys.FUTURE_DAYS_MASK] = futureViewingDaysMask
            prefs[Keys.DAILY_ROUTINE_TARGET] = dailyRoutineTarget
            prefs[Keys.REMINDER_ENABLED] = reminderEnabled
            prefs[Keys.REMINDER_HOUR] = reminderHour
            prefs[Keys.REMINDER_MINUTE] = reminderMinute
        }
    }

    suspend fun setDailyRoutine(target: Int, viewingDaysMask: Int) {
        context.dataStore.edit {
            it[Keys.DAILY_ROUTINE_TARGET] = target.coerceIn(1, 10)
            it[Keys.FUTURE_DAYS_MASK] = viewingDaysMask
        }
    }

    suspend fun setCompensationState(extraBank: Int, missedDebt: Int) {
        context.dataStore.edit {
            it[Keys.EXTRA_EPISODES_BANK] = extraBank.coerceAtLeast(0)
            it[Keys.MISSED_EPISODES_DEBT] = missedDebt.coerceAtLeast(0)
        }
    }

    suspend fun setDarkModePreference(mode: Int) {
        context.dataStore.edit { it[Keys.DARK_MODE_PREF] = mode }
    }

    suspend fun setSpoilerProtection(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SPOILER_PROTECTION] = enabled }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setTotalReleasedEpisodes(cap: Int) {
        context.dataStore.edit { it[Keys.TOTAL_RELEASED_EPISODES] = cap.coerceAtLeast(1180) }
    }

    suspend fun setEpisodeUpdateStatus(
        releasedCap: Int?,
        epochMs: Long?,
        message: String,
        failed: Boolean
    ) {
        context.dataStore.edit { prefs ->
            if (releasedCap != null) prefs[Keys.TOTAL_RELEASED_EPISODES] = releasedCap.coerceAtLeast(1180)
            if (epochMs != null) prefs[Keys.LAST_EP_UPDATE_MS] = epochMs
            prefs[Keys.LAST_EP_UPDATE_MSG] = message
            prefs[Keys.LAST_EP_UPDATE_FAILED] = failed
        }
    }

    suspend fun setAiConfiguration(providerMode: String, apiKey: String, modelName: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_PROVIDER_MODE] = providerMode
            prefs[Keys.AI_API_KEY] = apiKey
            prefs[Keys.AI_MODEL_NAME] = modelName.ifBlank {
                if (providerMode == AiProviderMode.OPENAI_COMPATIBLE.name) "gpt-4o-mini" else "gemini-2.5-flash"
            }
        }
    }

    suspend fun setCelebratedBankMilestonesCsv(csv: String) {
        context.dataStore.edit { it[Keys.CELEBRATED_BANK_MILESTONES] = csv }
    }

    suspend fun setReducedMotionEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun restoreFromPreferences(prefsObj: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_INTRO] = prefsObj.hasSeenCinematicIntro
            prefs[Keys.IS_INTRO_MUTED] = prefsObj.isIntroMuted
            prefs[Keys.HAS_COMPLETED_TOUR] = prefsObj.hasCompletedTour
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = prefsObj.hasCompletedOnboarding
            prefs[Keys.STARTING_EPISODE] = prefsObj.startingEpisode
            prefs[Keys.STARTING_EP_FULLY_WATCHED] = prefsObj.startingEpisodeFullyWatched
            prefs[Keys.START_DATE_EPOCH_DAY] = prefsObj.startDateEpochDay
            prefs[Keys.START_DATE_ESTIMATED] = prefsObj.startDateEstimated
            prefs[Keys.PREV_ROUTINE] = prefsObj.previousRoutineEpisodes
            prefs[Keys.PREV_DAYS_MASK] = prefsObj.previousViewingDaysMask
            prefs[Keys.HISTORY_MEMORY_LEVEL] = prefsObj.historyMemoryLevel
            prefs[Keys.FUTURE_DAYS_MASK] = prefsObj.futureViewingDaysMask
            prefs[Keys.DAILY_ROUTINE_TARGET] = prefsObj.dailyRoutineTarget
            prefs[Keys.REMINDER_ENABLED] = prefsObj.reminderEnabled
            prefs[Keys.REMINDER_HOUR] = prefsObj.reminderHour
            prefs[Keys.REMINDER_MINUTE] = prefsObj.reminderMinute
            prefs[Keys.DARK_MODE_PREF] = prefsObj.darkModePreference
            prefs[Keys.SPOILER_PROTECTION] = prefsObj.spoilerProtectionEnabled
            prefs[Keys.EXTRA_EPISODES_BANK] = prefsObj.extraEpisodesBank
            prefs[Keys.MISSED_EPISODES_DEBT] = prefsObj.missedEpisodesDebt
            prefs[Keys.TOTAL_RELEASED_EPISODES] = prefsObj.totalReleasedEpisodes
            prefs[Keys.LAST_EP_UPDATE_MS] = prefsObj.lastEpisodeUpdateEpochMs
            prefs[Keys.LAST_EP_UPDATE_MSG] = prefsObj.lastEpisodeUpdateMessage
            prefs[Keys.LAST_EP_UPDATE_FAILED] = prefsObj.lastEpisodeUpdateFailed
            prefs[Keys.AI_PROVIDER_MODE] = prefsObj.aiProviderMode
            prefs[Keys.AI_API_KEY] = prefsObj.aiApiKey
            prefs[Keys.AI_MODEL_NAME] = prefsObj.aiModelName
            prefs[Keys.CELEBRATED_BANK_MILESTONES] = prefsObj.celebratedBankMilestonesCsv
            prefs[Keys.REDUCED_MOTION] = prefsObj.reducedMotionEnabled
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
