package com.example.domain

import android.content.Context
import com.example.data.local.AiProviderMode
import com.example.data.local.LogClassification
import com.example.data.local.MovieCategory
import com.example.data.remote.EpisodeUpdateResult
import com.example.data.remote.EpisodeUpdateService
import com.example.data.repository.JourneyRepository
import com.example.data.seed.SeedOtakuQuestions
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.JalaliCalendar
import com.example.util.formatBerries
import com.example.util.formatPercent
import com.example.util.formatSignedEpisodes
import com.example.util.formatWeekdaysMask
import com.example.util.toPersianDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

enum class AiVisualWidget {
    NONE,
    CALENDAR,
    PROGRESS_CHART,
    EPISODE_STATS,
    EPISODE_BANK,
    MOVIE_COLLECTION,
    QUIZ_SUMMARY,
    VIEWING_SCHEDULE
}

data class AiPendingAction(
    val toolName: String,
    val titlePersian: String,
    val descriptionPersian: String,
    val intArg1: Int = 0,
    val intArg2: Int = 0,
    val stringArg: String = "",
    val status: ActionConfirmationStatus = ActionConfirmationStatus.PENDING
)

enum class ActionConfirmationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val widget: AiVisualWidget = AiVisualWidget.NONE,
    val pendingAction: AiPendingAction? = null,
    val toolsUsed: List<String> = emptyList(),
    val providerLabel: String = ""
)

object AiAssistantEngine {

    /**
     * Builds a grounded, spoiler-safe snapshot of the live database for both the offline engine
     * and optional external AI models (never hardcoded).
     */
    fun buildLiveContextSnapshot(state: JourneyUiState): JSONObject {
        val stats = state.stats
        val bank = stats?.episodeBank
        val prefs = state.preferences
        val spoilerMax = state.effectiveSpoilerMaxEpisode
        val unlockedChars = state.characters.count { it.spoilerThresholdEpisode <= spoilerMax }
        val completedQuizzes = state.quizzes.count { it.score != null }
        val actualDays = state.viewingLogs.count { it.classification == LogClassification.ACTUAL.name }
        val estimatedDays = state.viewingLogs.count { it.classification == LogClassification.ESTIMATED.name }
        val plannedDays = state.viewingLogs.count { it.classification == LogClassification.PLANNED.name }

        return JSONObject().apply {
            put("totalReleasedEpisodes", stats?.totalReleasedEpisodes ?: prefs.totalReleasedEpisodes)
            put("watchedEpisodes", stats?.watchedEpisodes ?: 0)
            put("remainingEpisodes", stats?.remainingEpisodes ?: prefs.totalReleasedEpisodes)
            put("currentEpisode", stats?.currentEpisodeNumber ?: 0)
            put("nextEpisode", stats?.nextEpisodeNumber ?: 1)
            put("currentArc", stats?.currentArc?.persianName ?: "طلوع ماجراجویی")
            put("currentIsland", stats?.currentIsland?.persianName ?: "دهکده فوشا")
            put("dailyRoutineTarget", prefs.dailyRoutineTarget)
            put("todayWatched", stats?.todayWatched ?: 0)
            put("todayTarget", stats?.todayTarget ?: 0)
            put("currentStreak", stats?.currentStreak ?: 0)
            put("longestStreak", stats?.longestStreak ?: 0)
            put("estimatedCompletionDate", stats?.estimatedCompletionDate?.formatShort() ?: "-")
            put("remainingDays", stats?.remainingDays ?: 0)
            put("totalBerries", stats?.totalBerries ?: 0L)
            put("pirateRank", stats?.pirateRank?.persianTitle ?: "")
            put("watchedTheatricalMovies", stats?.watchedTheatricalMovies ?: 0)
            put("totalTheatricalMovies", stats?.totalTheatricalMovies ?: 15)
            put("watchedAllMovies", stats?.watchedAllMovies ?: 0)
            put("totalAllMovies", stats?.totalAllMovies ?: state.movies.size)
            put("actualCalendarDays", actualDays)
            put("estimatedCalendarDays", estimatedDays)
            put("plannedCalendarDays", plannedDays)
            put("completedQuizzes", completedQuizzes)
            put("unlockedCharactersCount", unlockedChars)
            put("episodeBankBalance", bank?.currentBalance ?: 0)
            put("totalExtraEarned", bank?.totalExtraEarned ?: 0)
            put("totalSavedUsed", bank?.totalSavedUsed ?: 0)
            put("highestPositiveBank", bank?.highestPositiveBank ?: 0)
            put("canTakeBankRestDay", bank?.canTakeBankRestDay ?: false)
            put("daysAheadOrBehind", bank?.daysAheadOrBehind ?: 0.0)
            put("spoilerProtectionEnabled", prefs.spoilerProtectionEnabled)
            put("spoilerMaxEpisode", if (prefs.spoilerProtectionEnabled) spoilerMax else Int.MAX_VALUE)
        }
    }

    suspend fun processPrompt(
        prompt: String,
        state: JourneyUiState,
        repo: JourneyRepository,
        context: Context
    ): AiChatMessage = withContext(Dispatchers.IO) {
        val clean = prompt.trim()
        val prefs = state.preferences
        val provider = runCatching { AiProviderMode.valueOf(prefs.aiProviderMode) }
            .getOrDefault(AiProviderMode.LOCAL_OFFLINE)

        val localResponse = evaluateOfflineIntentAndTools(clean, state, repo)

        if (provider != AiProviderMode.LOCAL_OFFLINE && prefs.aiApiKey.isNotBlank() && localResponse.toolsUsed.isEmpty()) {
            if (!EpisodeUpdateService.isNetworkAvailable(context)) {
                return@withContext localResponse.copy(
                    text = "${localResponse.text}\n\n(توجه: به دلیل نبود اتصال اینترنت، پاسخ با موتور آفلاین محلی تولید شد.)",
                    providerLabel = "آفلاین (جایگزین خودکار)"
                )
            }
            val cloudResult = runCatching {
                callExternalProvider(
                    provider = provider,
                    apiKey = prefs.aiApiKey.trim(),
                    modelName = prefs.aiModelName.trim(),
                    prompt = clean,
                    state = state
                )
            }
            return@withContext cloudResult.fold(
                onSuccess = { replyText ->
                    AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = replyText,
                        widget = localResponse.widget,
                        providerLabel = provider.persianLabel.substringBefore(" (")
                    )
                },
                onFailure = { err ->
                    AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "${localResponse.text}\n\n(خطا در ارتباط با سرویس ابری: ${err.message ?: "نامشخص"} — پاسخ بالا از موتور آفلاین محلی است.)",
                        widget = localResponse.widget,
                        providerLabel = "آفلاین (خطای کلید/سرور)"
                    )
                }
            )
        }

        localResponse
    }

    /**
     * Evaluates Persian user prompts directly against the live database, invoking read tools automatically
     * and proposing confirmed actions for mutating tools.
     */
    suspend fun evaluateOfflineIntentAndTools(
        prompt: String,
        state: JourneyUiState,
        repo: JourneyRepository
    ): AiChatMessage {
        val stats = state.stats
        val bank = stats?.episodeBank
        val prefs = state.preferences
        val p = prompt.lowercase(Locale.ROOT)
        val snapshot = buildLiveContextSnapshot(state)

        // 1. Episode Bank Rest Day intent
        if (containsAny(p, "استراحت با ذخیره", "روز استراحت", "استراحت کنم", "مرخصی ذخیره")) {
            repo.logAiOperation("getEpisodeBank", "بررسی موجودی قسمت‌های ذخیره برای روز استراحت", "SUCCESS")
            val balance = bank?.currentBalance ?: 0
            val todayTarget = stats?.todayTarget ?: prefs.dailyRoutineTarget
            return if (bank != null && bank.canTakeBankRestDay) {
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "موجودی فعلی قسمت‌های ذخیره تو ${formatSignedEpisodes(balance)} قسمت است و هدف امروز ${toPersianDigits(todayTarget)} قسمت می‌باشد.\n\n" +
                        "می‌توانی امروز را به عنوان «روز استراحت با ذخیره» ثبت کنی تا ${toPersianDigits(todayTarget)} قسمت از ذخیره کسر شود و بدون تیک خوردن هیچ قسمت جدیدی استراحت کنی!",
                    widget = AiVisualWidget.EPISODE_BANK,
                    pendingAction = AiPendingAction(
                        toolName = "takeBankRestDay",
                        titlePersian = "ثبت روز استراحت با ذخیره (کسر ${toPersianDigits(todayTarget)} قسمت)",
                        descriptionPersian = "امروز با ۰ قسمت تماشاشده و بدون آسیب به روند ثبت می‌شود و هیچ قسمتی خودکار تیک نمی‌خورد."
                    ),
                    toolsUsed = listOf("getEpisodeBank"),
                    providerLabel = "موتور هوشمند داخلی"
                )
            } else {
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "موجودی قسمت‌های ذخیره تو اکنون ${formatSignedEpisodes(balance)} قسمت است و برای پوشش کامل هدف امروز (${toPersianDigits(todayTarget)} قسمت) کافی نیست.",
                    widget = AiVisualWidget.EPISODE_BANK,
                    toolsUsed = listOf("getEpisodeBank"),
                    providerLabel = "موتور هوشمند داخلی"
                )
            }
        }

        // 2. Episode Bank Inquiry
        if (containsAny(p, "ذخیره", "قسمت ذخیره", "کمبود", "جلوترم", "عقبم", "بانک")) {
            repo.logAiOperation("getEpisodeBank", "گزارش زنده قسمت‌های ذخیره", "SUCCESS")
            val balance = bank?.currentBalance ?: 0
            val detailMsg = bank?.motivationalMessage ?: "دقیقاً روی برنامه هستی!"
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "گزارش زنده قسمت‌های ذخیره:\n" +
                    "• موجودی فعلی: ${formatSignedEpisodes(balance)} قسمت\n" +
                    "• کل ذخیره کسب‌شده: ${toPersianDigits(bank?.totalExtraEarned ?: 0)} • استفاده‌شده: ${toPersianDigits(bank?.totalSavedUsed ?: 0)}\n" +
                    "• بالاترین ذخیره ثبت‌شده: ${formatSignedEpisodes(bank?.highestPositiveBank ?: 0)}\n" +
                    detailMsg,
                widget = AiVisualWidget.EPISODE_BANK,
                toolsUsed = listOf("getEpisodeBank", "calculateViewingStatistics"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 2b. Personal Episode Notes search / read / edit / delete
        if (containsAny(p, "یادداشت")) {
            val targetEpNum = extractFirstNumber(prompt)
            val wantsDelete = containsAny(p, "حذف", "پاک کن")
            val wantsEditOrSave = containsAny(p, "ویرایش", "بنویس", "ذخیره", "اضافه کن", "تغییر بده")

            if (targetEpNum != null && wantsDelete) {
                val existing = state.episodes.firstOrNull { it.episodeNumber == targetEpNum }
                return if (existing == null || existing.personalNote.isBlank()) {
                    AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "برای قسمت ${toPersianDigits(targetEpNum)} یادداشتی جهت حذف پیدا نشد.",
                        toolsUsed = listOf("getEpisodeNotes"),
                        providerLabel = "موتور هوشمند داخلی"
                    )
                } else {
                    AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "یادداشت فعلی قسمت ${toPersianDigits(targetEpNum)}:\n«${existing.personalNote}»\n\nآیا مطمئن هستید که می‌خواهید این یادداشت را حذف کنم؟",
                        pendingAction = AiPendingAction(
                            toolName = "deleteEpisodeNote",
                            titlePersian = "حذف یادداشت قسمت ${toPersianDigits(targetEpNum)}",
                            descriptionPersian = "حذف دائمی یادداشت شخصی قسمت ${toPersianDigits(targetEpNum)} بدون تغییر در تقویم یا تیک تماشا.",
                            intArg1 = targetEpNum
                        ),
                        toolsUsed = listOf("getEpisodeNotes"),
                        providerLabel = "موتور هوشمند داخلی"
                    )
                }
            }

            if (targetEpNum != null && wantsEditOrSave) {
                val noteBody = prompt
                    .substringAfter(":", "")
                    .ifBlank { prompt.substringAfter("«", "").substringBefore("»", "") }
                    .trim()
                return if (noteBody.isNotBlank()) {
                    AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "آیا تأیید می‌کنید یادداشت زیر برای قسمت ${toPersianDigits(targetEpNum)} ذخیره/ویرایش شود؟\n\n«$noteBody»",
                        pendingAction = AiPendingAction(
                            toolName = "saveEpisodeNote",
                            titlePersian = "ذخیره یادداشت قسمت ${toPersianDigits(targetEpNum)}",
                            descriptionPersian = "ذخیره یادداشت در دفترچه اختصاصی قسمت ${toPersianDigits(targetEpNum)}.",
                            intArg1 = targetEpNum,
                            stringArg = noteBody
                        ),
                        toolsUsed = listOf("getEpisodeNotes"),
                        providerLabel = "موتور هوشمند داخلی"
                    )
                } else {
                    val existing = state.episodes.firstOrNull { it.episodeNumber == targetEpNum }
                    AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isUser = false,
                        text = if (existing != null && existing.personalNote.isNotBlank()) {
                            "یادداشت فعلی قسمت ${toPersianDigits(targetEpNum)}:\n«${existing.personalNote}»\n\nبرای ویرایش مستقیم، متن جدید را بعد از «:» بنویسید (مثلاً: یادداشت قسمت ${toPersianDigits(targetEpNum)} را ویرایش کن: متن جدید)."
                        } else {
                            "برای قسمت ${toPersianDigits(targetEpNum)} هنوز یادداشتی ثبت نشده است. برای افزودن بنویسید: «یادداشت قسمت ${toPersianDigits(targetEpNum)} را ذخیره کن: متن یادداشت»."
                        },
                        toolsUsed = listOf("getEpisodeNotes"),
                        providerLabel = "موتور هوشمند داخلی"
                    )
                }
            }

            if (targetEpNum != null) {
                repo.logAiOperation("getEpisodeNotes", "جست‌وجوی یادداشت قسمت $targetEpNum", "SUCCESS")
                val ep = state.episodes.firstOrNull { it.episodeNumber == targetEpNum }
                return AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = if (ep != null && ep.personalNote.isNotBlank()) {
                        "📝 یادداشت قسمت ${toPersianDigits(targetEpNum)} (${ep.persianTitle}):\n\n«${ep.personalNote}»"
                    } else {
                        "برای قسمت ${toPersianDigits(targetEpNum)} هنوز یادداشت شخصی ثبت نشده است."
                    },
                    widget = AiVisualWidget.EPISODE_STATS,
                    toolsUsed = listOf("getEpisodeNotes"),
                    providerLabel = "موتور هوشمند داخلی"
                )
            }

            // General search across all episode notes
            repo.logAiOperation("searchEpisodeNotes", "گزارش و جست‌وجوی یادداشت‌های قسمت‌ها", "SUCCESS")
            val notedEps = state.episodes.filter { it.personalNote.isNotBlank() }
            val queryWords = prompt.split(" ").map { it.trim() }.filter {
                it.length >= 3 && it !in listOf("یادداشت", "یادداشت‌های", "قسمت", "قسمت‌ها", "پیدا", "بگرد", "جستجو", "جست‌وجو", "نشان", "نشون")
            }
            val matched = if (queryWords.isNotEmpty()) {
                notedEps.filter { ep -> queryWords.any { w -> ep.personalNote.contains(w, ignoreCase = true) || ep.persianTitle.contains(w, ignoreCase = true) } }
            } else notedEps

            val summary = if (matched.isEmpty()) {
                "هیچ یادداشت قسمتی با این عبارت پیدا نشد (کل قسمت‌های دارای یادداشت: ${toPersianDigits(notedEps.size)})."
            } else {
                "یادداشت‌های پیداشده (${toPersianDigits(matched.size)} مورد):\n" +
                    matched.take(5).joinToString("\n") { "• قسمت ${toPersianDigits(it.episodeNumber)}: ${it.personalNote.take(80)}" }
            }
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = summary,
                widget = AiVisualWidget.EPISODE_STATS,
                toolsUsed = listOf("searchEpisodeNotes"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 3. Check episode updates from internet
        if (containsAny(p, "به‌روزرسانی", "بروزرسانی", "منتشرشده", "منتشر شده", "آپدیت قسمت", "قسمت جدید")) {
            val totalRel = snapshot.getInt("totalReleasedEpisodes")
            val msg = "در حال حاضر پایگاه داده شما تا قسمت ${toPersianDigits(totalRel)} منتشرشده را ثبت کرده است (${toPersianDigits(state.episodes.count { !it.isReleased || it.episodeNumber > totalRel })} اسلات آینده).\n\nآیا می‌خواهید هم‌اکنون سرورهای مرجع (Jikan / AniList) را برای یافتن قسمت‌های جدید بررسی کنم؟"
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = msg,
                widget = AiVisualWidget.EPISODE_STATS,
                pendingAction = AiPendingAction(
                    toolName = "checkEpisodeUpdates",
                    titlePersian = "بررسی آنلاین قسمت‌های منتشرشده",
                    descriptionPersian = "اتصال به Jikan/AniList و به‌روزرسانی ایمن اطلاعات بدون حذف یادداشت‌ها و تیک‌های تماشا."
                ),
                toolsUsed = listOf("getEpisodeDatabase"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 4. Rebuild / recalculate calendar
        if (containsAny(p, "دوباره بساز", "بازمحاسبه تقویم", "تقویم این ماه", "اصلاح تقویم", "برنامه تقویم")) {
            val actual = snapshot.getInt("actualCalendarDays")
            val est = snapshot.getInt("estimatedCalendarDays")
            val planned = snapshot.getInt("plannedCalendarDays")
            val msg = "وضعیت فعلی تقویم از پایگاه داده:\n" +
                "• روزهای قطعی: ${toPersianDigits(actual)} روز\n" +
                "• روزهای تخمینی: ${toPersianDigits(est)} روز\n" +
                "• روزهای برنامه‌ریزی‌شده آینده: ${toPersianDigits(planned)} روز\n\n" +
                "آیا تأیید می‌کنید تقویم و برنامه آینده بر اساس روتین (${toPersianDigits(prefs.dailyRoutineTarget)} قسمت در روز) و پیشرفت واقعی بازمحاسبه شوند؟"
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = msg,
                widget = AiVisualWidget.CALENDAR,
                pendingAction = AiPendingAction(
                    toolName = "recalculateCalendar",
                    titlePersian = "بازمحاسبه تقویم و برنامه آینده",
                    descriptionPersian = "رکوردهای قطعی حفظ می‌شوند و برآوردهای تاریخی و برنامه آینده با منبع واحد حقیقت بازسازی می‌شوند."
                ),
                toolsUsed = listOf("getCalendarData"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 5. Log watched episodes today via AI (e.g. "امروز ۴ قسمت دیدم")
        if (containsAny(p, "امروز", "ثبت تماشا", "دیدم") && extractFirstNumber(prompt) != null) {
            val num = extractFirstNumber(prompt)!!.coerceIn(1, 30)
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "متوجه شدم می‌خواهید تماشای ${toPersianDigits(num)} قسمت برای امروز (${JalaliCalendar.today().formatFull()}) در تقویم قطعی ثبت شود و قسمت‌های بعدی تیک بخورند. تأیید می‌کنید؟",
                widget = AiVisualWidget.CALENDAR,
                pendingAction = AiPendingAction(
                    toolName = "logWatchedEpisodesToCalendar",
                    titlePersian = "ثبت ${toPersianDigits(num)} قسمت برای امروز",
                    descriptionPersian = "ثبت رکورد قطعی در تقویم امروز، تیک زدن ${toPersianDigits(num)} قسمت بعدی و به‌روزرسانی استریک و ذخیره.",
                    intArg1 = num
                ),
                toolsUsed = listOf("getCalendarData", "getWatchedEpisodes"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 6. Update daily routine (e.g. "روتین روزانه رو بکن ۵")
        if (containsAny(p, "روتین", "هدف روزانه", "روزی چند") && extractFirstNumber(prompt) != null) {
            val target = extractFirstNumber(prompt)!!.coerceIn(1, 10)
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "آیا تأیید می‌کنید هدف روتین روزانه شما از ${toPersianDigits(prefs.dailyRoutineTarget)} قسمت به ${toPersianDigits(target)} قسمت تغییر یابد و زمان اتمام دوباره محاسبه شود؟",
                widget = AiVisualWidget.VIEWING_SCHEDULE,
                pendingAction = AiPendingAction(
                    toolName = "updateViewingRoutine",
                    titlePersian = "تغییر روتین روزانه به ${toPersianDigits(target)} قسمت",
                    descriptionPersian = "هدف روزانه به ${toPersianDigits(target)} قسمت تغییر کرده و سابقه روزهای گذشته بدون تغییر می‌ماند.",
                    intArg1 = target
                ),
                toolsUsed = listOf("calculateViewingStatistics"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 7. Movies collection query
        if (containsAny(p, "فیلم", "سینمایی", "ova", "ویژه")) {
            repo.logAiOperation("getWatchedMovies", "گزارش وضعیت فیلم‌ها و ویژه‌های وان‌پیس", "SUCCESS")
            val theatricalWatched = state.movies.count { it.category == MovieCategory.THEATRICAL.name && it.isWatched }
            val theatricalTotal = state.movies.count { it.category == MovieCategory.THEATRICAL.name }
            val specialWatched = state.movies.count { it.category == MovieCategory.TV_SPECIAL.name && it.isWatched }
            val ovaWatched = state.movies.count { it.category == MovieCategory.OVA.name && it.isWatched }
            val nextMovie = state.movies.firstOrNull { !it.isWatched && it.recommendedAfterEpisode <= (stats?.currentEpisodeNumber ?: 0) }
            val recText = if (nextMovie != null) {
                "\nپیشنهاد بدون اسپویل بعدی: «${nextMovie.persianTitle}» (${toPersianDigits(nextMovie.releaseYear)})."
            } else ""
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "وضعیت کلکسیون فیلم‌های شما از پایگاه داده:\n" +
                    "• فیلم‌های سینمایی: ${toPersianDigits(theatricalWatched)} از ${toPersianDigits(theatricalTotal)}\n" +
                    "• قسمت‌های ویژه تلویزیونی: ${toPersianDigits(specialWatched)}\n" +
                    "• OVAها: ${toPersianDigits(ovaWatched)}$recText",
                widget = AiVisualWidget.MOVIE_COLLECTION,
                toolsUsed = listOf("getWatchedMovies"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 8. Quiz / Otaku Q&A query
        if (containsAny(p, "آزمون", "کوئیز", "سوال", "سؤال", "اوتاکو")) {
            repo.logAiOperation("getQuizHistory", "بررسی تاریخچه و آزمون‌های بازشده اوتاکو", "SUCCESS")
            val blocks = SeedOtakuQuestions.buildQuizBlocks(state.episodes, state.quizzes, prefs.totalReleasedEpisodes)
            val unlockedCount = blocks.count { it.isUnlocked && it.hasVerifiedQuestions }
            val completedCount = state.quizzes.count { it.score != null }
            val avgScore = if (completedCount > 0) {
                state.quizzes.mapNotNull { it.score }.average()
            } else 0.0
            val nextQuiz = blocks.firstOrNull { it.isUnlocked && it.hasVerifiedQuestions && it.savedQuiz == null }
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "گزارش پرسش و پاسخ اوتاکو:\n" +
                    "• آزمون‌های بازشده آماده اجرا: ${toPersianDigits(unlockedCount)}\n" +
                    "• آزمون‌های تکمیل‌شده: ${toPersianDigits(completedCount)}" +
                    (if (completedCount > 0) " (میانگین ${toPersianDigits(String.format(Locale.US, "%.1f", avgScore))}/۱۰)" else "") +
                    if (nextQuiz != null) "\n• آزمون پیشنهادی آماده: ${nextQuiz.title}" else "",
                widget = AiVisualWidget.QUIZ_SUMMARY,
                pendingAction = nextQuiz?.let {
                    AiPendingAction(
                        toolName = "createEpisodeQuiz",
                        titlePersian = "شروع ${it.title}",
                        descriptionPersian = "باز کردن آزمون ۱۰ سؤالی بدون اسپویل بازه ${toPersianDigits(it.startEpisode)} تا ${toPersianDigits(it.endEpisode)}.",
                        intArg1 = it.startEpisode,
                        intArg2 = it.endEpisode
                    )
                },
                toolsUsed = listOf("getQuizHistory"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 9. Statistics / Progress / Chart
        if (containsAny(p, "آمار", "پیشرفت", "نمودار", "چقدر مونده", "کی تموم", "بانتی", "رتبه", "استریک")) {
            repo.logAiOperation("calculateViewingStatistics", "محاسبه آمار زنده تماشا و نمودار پیشرفت", "SUCCESS")
            val watched = stats?.watchedEpisodes ?: 0
            val total = stats?.totalReleasedEpisodes ?: prefs.totalReleasedEpisodes
            val rem = stats?.remainingEpisodes ?: total
            val pct = formatPercent(stats?.completionPercent ?: 0f)
            val estDate = stats?.estimatedCompletionDate?.formatFull() ?: "-"
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "آمار زنده ماجراجویی شما (مستقیم از پایگاه داده):\n" +
                    "• قسمت‌های تماشاشده: ${toPersianDigits(watched)} از ${toPersianDigits(total)} ($pct)\n" +
                    "• باقی‌مانده: ${toPersianDigits(rem)} قسمت\n" +
                    "• موجودی قسمت‌های ذخیره: ${formatSignedEpisodes(bank?.currentBalance ?: 0)}\n" +
                    "• جایگاه فعلی: آرک ${stats?.currentArc?.persianName ?: "-"} (جزیره ${stats?.currentIsland?.persianName ?: "-"})\n" +
                    "• استریک فعلی / بهترین: ${toPersianDigits(stats?.currentStreak ?: 0)} / ${toPersianDigits(stats?.longestStreak ?: 0)} روز\n" +
                    "• رتبه و جایزه: ${stats?.pirateRank?.persianTitle ?: "-"} (${formatBerries(stats?.totalBerries ?: 0L)})\n" +
                    "• تاریخ اتمام تخمینی با روتین ${toPersianDigits(prefs.dailyRoutineTarget)} ق/روز: $estDate",
                widget = AiVisualWidget.PROGRESS_CHART,
                toolsUsed = listOf("calculateViewingStatistics", "getEpisodeBank"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 10. Show calendar explicitly
        if (containsAny(p, "تقویم", "برنامه روزانه", "برنامه آینده", "امروز چند")) {
            repo.logAiOperation("getCalendarData", "نمایش کارت تقویم و برنامه امروز", "SUCCESS")
            return AiChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                isUser = false,
                text = "خلاصه تقویم شما:\n" +
                    "• هدف امروز: ${toPersianDigits(stats?.todayWatched ?: 0)} از ${toPersianDigits(stats?.todayTarget ?: 0)} قسمت\n" +
                    "• قسمت‌های ذخیره: ${formatSignedEpisodes(bank?.currentBalance ?: 0)}\n" +
                    "• روزهای برنامه: ${formatWeekdaysMask(prefs.futureViewingDaysMask)}\n" +
                    "• وضعیت جبران: ${stats?.dailyCompensationMessage ?: "-"}\n" +
                    "• رکوردهای قطعی: ${toPersianDigits(snapshot.getInt("actualCalendarDays"))} روز | تخمینی: ${toPersianDigits(snapshot.getInt("estimatedCalendarDays"))} روز | برنامه‌ریزی: ${toPersianDigits(snapshot.getInt("plannedCalendarDays"))} روز",
                widget = AiVisualWidget.CALENDAR,
                toolsUsed = listOf("getCalendarData"),
                providerLabel = "موتور هوشمند داخلی"
            )
        }

        // 11. Character / Lore / Spoiler-Protected Inquiry
        val matchedChar = state.characters.firstOrNull { ch ->
            val basePersian = ch.persianName.substringBefore("(").trim().lowercase(Locale.ROOT)
            val persianTokens = basePersian.split(" ", ".", "،").map { it.trim() }.filter { it.length >= 3 }
            val englishTokens = ch.originalName.lowercase(Locale.ROOT).split(" ", ".").map { it.trim() }.filter { it.length >= 4 }
            p.contains(basePersian) ||
                p.contains(ch.originalName.lowercase(Locale.ROOT)) ||
                p.contains(ch.id.lowercase(Locale.ROOT)) ||
                persianTokens.any { p.contains(it) } ||
                englishTokens.any { p.contains(it) }
        }
        if (matchedChar != null) {
            val maxAllowed = state.effectiveSpoilerMaxEpisode
            return if (prefs.spoilerProtectionEnabled && matchedChar.spoilerThresholdEpisode > maxAllowed) {
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "🔒 محافظت از اسپویل فعال است! اطلاعات مربوط به «${matchedChar.persianName}» در قسمت ${toPersianDigits(matchedChar.spoilerThresholdEpisode)} باز می‌شود و شما اکنون در قسمت ${toPersianDigits(stats?.currentEpisodeNumber ?: 0)} هستید. برای جلوگیری از لو رفتن داستان فعلاً جزئیات آن را پنهان نگه داشتم.",
                    providerLabel = "موتور هوشمند داخلی"
                )
            } else {
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "🏴‍☠️ ${matchedChar.persianName} (${matchedChar.originalName}):\n" +
                        "• وابستگی: ${matchedChar.affiliation}\n" +
                        "• جایزه (وانتد): ${matchedChar.bountyDisplay}\n" +
                        "• میوه شیطانی: ${matchedChar.devilFruit}\n" +
                        "• هاکی: ${matchedChar.hakiTypes}\n" +
                        "• معرفی کوتاه: ${matchedChar.biography}",
                    providerLabel = "موتور هوشمند داخلی"
                )
            }
        }

        // 12. Arc inquiry (spoiler-safe)
        val matchedArc = state.arcs.firstOrNull { arc ->
            val basePersianArc = arc.persianName.substringBefore("(").trim().lowercase(Locale.ROOT)
            p.contains(basePersianArc) ||
                p.contains(arc.persianName.lowercase(Locale.ROOT)) ||
                p.contains(arc.englishName.lowercase(Locale.ROOT))
        }
        if (matchedArc != null) {
            val maxAllowed = state.effectiveSpoilerMaxEpisode
            return if (prefs.spoilerProtectionEnabled && matchedArc.startEpisode > maxAllowed + 5) {
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "🔒 خلاصه آرک «${matchedArc.persianName}» از قسمت ${toPersianDigits(matchedArc.startEpisode)} آغاز می‌شود و با فعال بودن محافظ اسپویل فعلاً نمایش داده نمی‌شود تا تجربه تماشای شما خراب نشود.",
                    providerLabel = "موتور هوشمند داخلی"
                )
            } else {
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "🗺️ آرک ${matchedArc.persianName} (${matchedArc.englishName}):\n" +
                        "• بازه قسمت‌ها: ${toPersianDigits(matchedArc.startEpisode)} تا ${toPersianDigits(matchedArc.endEpisode)} (${toPersianDigits(matchedArc.totalEpisodes)} قسمت)\n" +
                        "• خلاصه: ${matchedArc.summary}",
                    widget = AiVisualWidget.EPISODE_STATS,
                    providerLabel = "موتور هوشمند داخلی"
                )
            }
        }

        // Default helpful response grounded in live DB
        val watched = snapshot.getInt("watchedEpisodes")
        val total = snapshot.getInt("totalReleasedEpisodes")
        return AiChatMessage(
            id = "ai_${System.currentTimeMillis()}",
            isUser = false,
            text = "من دستیار هوشمند وان‌پیس هستم و به اطلاعات زنده سفر شما دسترسی دارم! (پیشرفت فعلی: ${toPersianDigits(watched)} از ${toPersianDigits(total)} قسمت • ذخیره: ${formatSignedEpisodes(bank?.currentBalance ?: 0)}).\n\n" +
                "می‌توانید از من بخواهید:\n" +
                "• موجودی قسمت‌های ذخیره را نشان دهم یا روز استراحت با ذخیره ثبت کنم\n" +
                "• وضعیت قسمت‌های منتشرشده را از اینترنت بررسی کنم\n" +
                "• آمار تماشا، نمودار پیشرفت یا فیلم‌ها را نمایش دهم\n" +
                "• تقویم را بازمحاسبه یا روتین روزانه را تغییر دهم\n" +
                "• آزمون ۱۰ قسمتی اوتاکو بسازم یا بدون اسپویل درباره شخصیت‌ها و آرک‌ها توضیح دهم.",
            widget = AiVisualWidget.EPISODE_STATS,
            toolsUsed = listOf("getEpisodeDatabase", "getEpisodeBank"),
            providerLabel = "موتور هوشمند داخلی"
        )
    }

    /**
     * Executes a user-confirmed mutating or network tool action and logs the result into Room `ai_operation_logs`.
     */
    suspend fun executeConfirmedAction(
        action: AiPendingAction,
        context: Context,
        repo: JourneyRepository,
        onOpenQuizBlock: (Int, Int) -> Unit
    ): AiChatMessage = withContext(Dispatchers.IO) {
        when (action.toolName) {
            "takeBankRestDay" -> {
                val today = JalaliCalendar.todayEpochDay()
                val ok = repo.takeBankRestDay(today)
                if (ok) {
                    val summary = "روز استراحت با ذخیره برای امروز ثبت شد؛ بدون تیک خوردن قسمت‌های دیده‌نشده و بدون شکستن روند."
                    repo.logAiOperation("takeBankRestDay", summary, "SUCCESS")
                    AiChatMessage(
                        id = "ai_exec_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "✅ $summary",
                        widget = AiVisualWidget.EPISODE_BANK,
                        toolsUsed = listOf("takeBankRestDay"),
                        providerLabel = "ابزار واقعی برنامه"
                    )
                } else {
                    val summary = "موجودی قسمت‌های ذخیره برای ثبت روز استراحت کافی نیست."
                    repo.logAiOperation("takeBankRestDay", summary, "FAILED")
                    AiChatMessage(
                        id = "ai_exec_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "⚠️ $summary",
                        widget = AiVisualWidget.EPISODE_BANK,
                        toolsUsed = listOf("takeBankRestDay"),
                        providerLabel = "ابزار واقعی برنامه"
                    )
                }
            }

            "checkEpisodeUpdates" -> {
                when (val res = repo.checkForEpisodeUpdates(context)) {
                    is EpisodeUpdateResult.Success -> {
                        val summary = "بررسی آنلاین موفق از ${res.sourceName}: ${toPersianDigits(res.verifiedReleasedCount)} قسمت منتشرشده تأیید شد (${toPersianDigits(res.updatedEpisodes.size)} قسمت به‌روزرسانی)."
                        repo.logAiOperation("checkEpisodeUpdates", summary, "SUCCESS")
                        AiChatMessage(
                            id = "ai_exec_${System.currentTimeMillis()}",
                            isUser = false,
                            text = "✅ $summary\nتمام یادداشت‌ها، علاقه‌مندی‌ها و تیک‌های تماشای قبلی شما دست‌نخورده باقی ماندند.",
                            widget = AiVisualWidget.EPISODE_STATS,
                            toolsUsed = listOf("checkEpisodeUpdates"),
                            providerLabel = "ابزار واقعی برنامه"
                        )
                    }

                    is EpisodeUpdateResult.Failure -> {
                        repo.logAiOperation("checkEpisodeUpdates", res.errorMessagePersian, "FAILED")
                        AiChatMessage(
                            id = "ai_exec_${System.currentTimeMillis()}",
                            isUser = false,
                            text = "⚠️ ${res.errorMessagePersian}",
                            widget = AiVisualWidget.EPISODE_STATS,
                            toolsUsed = listOf("checkEpisodeUpdates"),
                            providerLabel = "ابزار واقعی برنامه"
                        )
                    }
                }
            }

            "recalculateCalendar" -> {
                repo.recalculateHistoricalEstimates()
                val summary = "تقویم شمسی، آمار، ذخیره قسمت‌ها و برنامه آینده با موفقیت بازمحاسبه شدند."
                repo.logAiOperation("recalculateCalendar", summary, "SUCCESS")
                AiChatMessage(
                    id = "ai_exec_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "✅ $summary",
                    widget = AiVisualWidget.CALENDAR,
                    toolsUsed = listOf("recalculateCalendar"),
                    providerLabel = "ابزار واقعی برنامه"
                )
            }

            "updateViewingRoutine" -> {
                val target = action.intArg1.coerceIn(1, 10)
                val currentMask = repo.prefsRepo.getOnce().futureViewingDaysMask
                repo.updateRoutine(target, currentMask)
                val summary = "روتین روزانه به ${toPersianDigits(target)} قسمت در روز تغییر یافت و برنامه آینده به‌روزرسانی شد."
                repo.logAiOperation("updateViewingRoutine", summary, "SUCCESS")
                AiChatMessage(
                    id = "ai_exec_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "✅ $summary",
                    widget = AiVisualWidget.VIEWING_SCHEDULE,
                    toolsUsed = listOf("updateViewingRoutine"),
                    providerLabel = "ابزار واقعی برنامه"
                )
            }

            "logWatchedEpisodesToCalendar" -> {
                val count = action.intArg1.coerceIn(1, 30)
                val today = JalaliCalendar.todayEpochDay()
                repo.logDailyEpisodes(today, count, notes = "ثبت‌شده از طریق دستیار هوشمند", markNextEpisodes = true)
                val summary = "${toPersianDigits(count)} قسمت در تقویم قطعی امروز ثبت شد و لیست قسمت‌ها به‌روزرسانی گردید."
                repo.logAiOperation("logWatchedEpisodesToCalendar", summary, "SUCCESS")
                AiChatMessage(
                    id = "ai_exec_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "✅ $summary",
                    widget = AiVisualWidget.CALENDAR,
                    toolsUsed = listOf("logWatchedEpisodesToCalendar"),
                    providerLabel = "ابزار واقعی برنامه"
                )
            }

            "createEpisodeQuiz" -> {
                val summary = "باز کردن آزمون اوتاکو برای قسمت‌های ${toPersianDigits(action.intArg1)} تا ${toPersianDigits(action.intArg2)}"
                repo.logAiOperation("createEpisodeQuiz", summary, "SUCCESS")
                withContext(Dispatchers.Main) {
                    onOpenQuizBlock(action.intArg1, action.intArg2)
                }
                AiChatMessage(
                    id = "ai_exec_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "✅ آزمون بازه ${toPersianDigits(action.intArg1)} تا ${toPersianDigits(action.intArg2)} باز شد!",
                    widget = AiVisualWidget.QUIZ_SUMMARY,
                    toolsUsed = listOf("createEpisodeQuiz"),
                    providerLabel = "ابزار واقعی برنامه"
                )
            }

            "saveEpisodeNote" -> {
                val epNum = action.intArg1
                val text = action.stringArg.trim()
                repo.setEpisodeNote(epNum, text)
                val summary = "یادداشت شخصی قسمت ${toPersianDigits(epNum)} ذخیره/ویرایش شد."
                repo.logAiOperation("saveEpisodeNote", summary, "SUCCESS")
                AiChatMessage(
                    id = "ai_exec_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "✅ $summary",
                    widget = AiVisualWidget.EPISODE_STATS,
                    toolsUsed = listOf("saveEpisodeNote", "updateEpisodeNote"),
                    providerLabel = "ابزار واقعی برنامه"
                )
            }

            "deleteEpisodeNote" -> {
                val epNum = action.intArg1
                repo.setEpisodeNote(epNum, "")
                val summary = "یادداشت شخصی قسمت ${toPersianDigits(epNum)} حذف شد."
                repo.logAiOperation("deleteEpisodeNote", summary, "SUCCESS")
                AiChatMessage(
                    id = "ai_exec_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "✅ $summary",
                    widget = AiVisualWidget.EPISODE_STATS,
                    toolsUsed = listOf("deleteEpisodeNote"),
                    providerLabel = "ابزار واقعی برنامه"
                )
            }

            else -> AiChatMessage(
                id = "ai_exec_${System.currentTimeMillis()}",
                isUser = false,
                text = "عملیات ناشناخته.",
                providerLabel = "ابزار واقعی برنامه"
            )
        }
    }

    private fun callExternalProvider(
        provider: AiProviderMode,
        apiKey: String,
        modelName: String,
        prompt: String,
        state: JourneyUiState
    ): String {
        val snapshot = buildLiveContextSnapshot(state)
        val systemPrompt = """
            تو دستیار هوشمند فارسی اپلیکیشن One Piece Journey هستی.
            فقط به زبان فارسی دقیق، محترمانه و مفید پاسخ بده.
            هرگز اعدادی غیر از داده‌های زنده کاربر نگو و اگر محافظ اسپویل فعال است (spoilerProtectionEnabled=true)، هیچ رویدادی فراتر از قسمت ${snapshot.getInt("spoilerMaxEpisode")} لو نده.
            داده‌های زنده کاربر (JSON): $snapshot
        """.trimIndent()

        return when (provider) {
            AiProviderMode.GEMINI_API -> {
                val safeModel = modelName.ifBlank { "gemini-2.5-flash" }
                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent?key=$apiKey"
                val body = JSONObject().apply {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply { put(JSONObject().put("text", systemPrompt)) })
                    })
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply { put(JSONObject().put("text", prompt)) })
                        })
                    })
                }.toString()
                val raw = postJson(endpoint, body, emptyMap())
                val root = JSONObject(raw)
                val candidates = root.optJSONArray("candidates") ?: throw IllegalStateException("پاسخ خالی از Gemini")
                val parts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
                parts.getJSONObject(0).getString("text").trim()
            }

            AiProviderMode.OPENAI_COMPATIBLE -> {
                val safeModel = modelName.ifBlank { "gpt-4o-mini" }
                val endpoint = "https://api.openai.com/v1/chat/completions"
                val body = JSONObject().apply {
                    put("model", safeModel)
                    put("messages", JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content", systemPrompt))
                        put(JSONObject().put("role", "user").put("content", prompt))
                    })
                }.toString()
                val raw = postJson(endpoint, body, mapOf("Authorization" to "Bearer $apiKey"))
                val root = JSONObject(raw)
                root.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim()
            }

            AiProviderMode.LOCAL_OFFLINE -> ""
        }
    }

    private fun postJson(urlStr: String, body: String, extraHeaders: Map<String, String>): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 10000
            readTimeout = 15000
            setRequestProperty("Content-Type", "application/json")
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun containsAny(text: String, vararg needles: String): Boolean =
        needles.any { text.contains(it) }

    private fun extractFirstNumber(text: String): Int? {
        val normalized = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                in '۰'..'۹' -> normalized.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> normalized.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> normalized.append(ch)
            }
        }
        val match = Regex("\\d+").find(normalized.toString()) ?: return null
        return match.value.toIntOrNull()
    }
}
