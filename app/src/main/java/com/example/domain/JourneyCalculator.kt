package com.example.domain

import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeEntity
import com.example.data.local.IconicSceneEntity
import com.example.data.local.IslandEntity
import com.example.data.local.LogClassification
import com.example.data.local.MovieCategory
import com.example.data.local.MovieEntity
import com.example.data.local.StoryArcEntity
import com.example.data.local.TechniqueEntity
import com.example.data.local.UserPreferences
import com.example.data.local.ViewingLogEntity
import com.example.data.local.WeaponEntity
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.toPersianDigits
import com.example.util.weekdayMaskContains

enum class PirateRank(
    val persianTitle: String,
    val englishTitle: String,
    val minBounty: Long
) {
    ROOKIE("دزد دریایی تازه‌کار", "Rookie Pirate", 0L),
    PIRATE("دزد دریایی", "Pirate", 30_000_000L),
    SUPER_ROOKIE("سوپر روکی", "Super Rookie", 100_000_000L),
    SUPERNOVA("سوپرنوا", "Supernova", 300_000_000L),
    YONKO_COMMANDER("فرمانده یونکو", "Yonko Commander", 1_000_000_000L),
    YONKO("یونکو (امپراتور دریا)", "Yonko", 3_000_000_000L)
}

data class ShipTier(
    val level: Int,
    val persianName: String,
    val subtitle: String,
    val minEpisodes: Int,
    val unlockedSections: List<String>
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val rewardBerries: Long,
    val isUnlocked: Boolean,
    val progressText: String
)

data class DailyBankEntry(
    val epochDay: Long,
    val jalaliDateStr: String,
    val episodesWatched: Int,
    val targetEpisodes: Int,
    val isBankRestDay: Boolean,
    val isRegularRestDay: Boolean,
    val bankDelta: Int,
    val cumulativeBankAfter: Int,
    val notes: String
)

data class EpisodeBankState(
    val currentBalance: Int,
    val totalExtraEarned: Int,
    val totalSavedUsed: Int,
    val currentDeficit: Int,
    val highestPositiveBank: Int,
    val daysAheadOrBehind: Float,
    val todayScheduledTarget: Int,
    val bankRestDayTakenToday: Boolean,
    val canTakeBankRestDay: Boolean,
    val bankRestDayRecommendation: String,
    val motivationalMessage: String,
    val achievedMilestones: List<Int>,
    val nextMilestoneTarget: Int,
    val entriesByEpochDay: Map<Long, DailyBankEntry>,
    val historySeries: List<DailyBankEntry>,
    val bankExceedsRemainingNote: String? = null
)

data class PeriodStatSummary(
    val periodKey: String,
    val label: String,
    val episodesWatched: Int,
    val confirmedDays: Int,
    val completedGoalDays: Int
)

data class JourneyStats(
    val totalReleasedEpisodes: Int,
    val watchedEpisodes: Int,
    val remainingEpisodes: Int,
    val completionPercent: Float,
    val currentEpisodeNumber: Int,
    val nextEpisodeNumber: Int,
    val totalTheatricalMovies: Int,
    val watchedTheatricalMovies: Int,
    val remainingTheatricalMovies: Int,
    val totalAllMovies: Int,
    val watchedAllMovies: Int,
    val currentArc: StoryArcEntity?,
    val completedArcsCount: Int,
    val currentIsland: IslandEntity?,
    val nextIsland: IslandEntity?,
    val episodesToNextIsland: Int,
    val logPoseProgress: Float,
    val dailyRoutineTarget: Int,
    val isTodayScheduled: Boolean,
    val todayTarget: Int,
    val todayWatched: Int,
    val dailyCompensationMessage: String,
    val episodeBank: EpisodeBankState,
    val extraEpisodesBank: Int,
    val missedEpisodesDebt: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val estimatedCompletionDate: JalaliDate?,
    val remainingDays: Int,
    val totalBerries: Long,
    val pirateRank: PirateRank,
    val nextRank: PirateRank?,
    val rankProgress: Float,
    val shipTier: ShipTier,
    val achievements: List<AchievementBadge>,
    val confirmedDaysCount: Int,
    val estimatedDaysCount: Int,
    val averageEpisodesPerDay: Float,
    val isAverageEstimated: Boolean,
    val bestViewingDay: ViewingLogEntity?,
    val mostActiveMonth: String,
    val monthlyStats: List<PeriodStatSummary>,
    val yearlyStats: List<PeriodStatSummary>,
    val discoveredCharacters: Int,
    val discoveredWeapons: Int,
    val discoveredTechniques: Int,
    val unlockedScenes: Int
)

object JourneyCalculator {

    val shipTiers: List<ShipTier> = listOf(
        ShipTier(1, "قایق چوبی کوچک", "شروع ماجراجویی از دهکده فوشا", 0, listOf("عرشه کوچک و بادبان ساده", "بشکه ذخیره آب")),
        ShipTier(2, "کاراول گوئینگ (الهام از مری)", "کشتی کلاسیک آبی شرقی", 50, listOf("دکل اصلی", "آشپزخانه کوچک", "تندیس دماغه")),
        ShipTier(3, "کشتی اقیانوس‌پیما", "آماده عبور از جزیره آسمان", 150, listOf("دکل دیده‌بانی", "اتاق نقشه‌کشی", "توپ‌های جانبی")),
        ShipTier(4, "کشتی کله‌شیر طلایی (الهام از سانی)", "ساخته‌شده از چوب گنج آدام", 325, listOf("باغ نارنگی", "کارگاه داک", "توپ گائون", "آکواریوم عظیم")),
        ShipTier(5, "ناو دنیای جدید", "پوشش روکش سابائودی برای اعماق", 517, listOf("پوشش حبابی زیرآبی", "کتابخانه باستانی", "باشگاه تمرین زورو")),
        ShipTier(6, "پرچم‌دار پادشاه دزدان دریایی", "ناوگان بزرگ گرند لاین", 892, listOf("پرچم طلایی یونکو", "سالن ضیافت ناوگان", "سکان تمام‌طلا"))
    )

    fun parseCelebratedMilestones(csv: String): Set<Int> {
        return csv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it >= 10 && it % 10 == 0 }
            .toSet()
    }

    fun formatCelebratedMilestonesCsv(milestones: Set<Int>): String {
        return milestones.filter { it >= 10 && it % 10 == 0 }.sorted().joinToString(",")
    }

    /**
     * Exact integer-based cumulative Episode Bank engine.
     * Single source of truth used across Home, Episode Bank screen, Calendar, Statistics, and AI Assistant.
     *
     * Formula:
     *   EpisodeBank(n) = Sum of (ActualWatched(day) - DailyTarget(day)) over chronological confirmed days
     * - Regular scheduled day: delta = episodesWatched - targetEpisodes (uses historical saved targetEpisodes)
     * - Regular non-viewing rest day (targetEpisodes == 0): delta = episodesWatched (no deficit if 0 watched; +watched if watched)
     * - Bank-funded rest day (isBankRestDay == true): episodesWatched == 0, targetEpisodes = scheduled target -> delta = -targetEpisodes
     */
    fun computeEpisodeBankState(
        logs: List<ViewingLogEntity>,
        dailyRoutineTarget: Int,
        futureViewingDaysMask: Int,
        remainingEpisodes: Int = 0,
        todayEpochDay: Long = JalaliCalendar.todayEpochDay()
    ): EpisodeBankState {
        val actualLogs = logs
            .filter { it.classification == LogClassification.ACTUAL.name && it.epochDay <= todayEpochDay }
            .sortedBy { it.epochDay }

        var cumulative = 0
        var totalExtraEarned = 0
        var totalSavedUsed = 0
        var highestPositive = 0
        val entries = mutableListOf<DailyBankEntry>()
        val entriesByDay = LinkedHashMap<Long, DailyBankEntry>()

        for (log in actualLogs) {
            val delta = log.episodesWatched - log.targetEpisodes
            val before = cumulative
            cumulative += delta
            if (delta > 0) {
                totalExtraEarned += delta
            } else if (delta < 0 && before > 0) {
                totalSavedUsed += minOf(before, -delta)
            }
            if (cumulative > highestPositive) {
                highestPositive = cumulative
            }
            val entry = DailyBankEntry(
                epochDay = log.epochDay,
                jalaliDateStr = log.jalaliDateStr.ifBlank { JalaliCalendar.fromEpochDay(log.epochDay).toIsoKey() },
                episodesWatched = log.episodesWatched,
                targetEpisodes = log.targetEpisodes,
                isBankRestDay = log.isBankRestDay,
                isRegularRestDay = log.targetEpisodes == 0 && !log.isBankRestDay,
                bankDelta = delta,
                cumulativeBankAfter = cumulative,
                notes = log.notes
            )
            entries.add(entry)
            entriesByDay[log.epochDay] = entry
        }

        val todayWeekday = JalaliCalendar.persianDayOfWeek(todayEpochDay)
        val isTodayScheduled = weekdayMaskContains(futureViewingDaysMask, todayWeekday)
        val todayScheduledTarget = if (isTodayScheduled) dailyRoutineTarget.coerceIn(1, 10) else 0
        val todayEntry = entriesByDay[todayEpochDay]
        val bankRestTakenToday = todayEntry?.isBankRestDay == true
        val canTakeRestDay = isTodayScheduled && !bankRestTakenToday && todayScheduledTarget > 0 && cumulative >= todayScheduledTarget

        val restRecommendation = when {
            bankRestTakenToday ->
                "امروز از روز استراحت با ذخیره استفاده شده است (${toPersianDigits(todayScheduledTarget)} قسمت از ذخیره کسر شد)."
            !isTodayScheduled ->
                "امروز طبق برنامه هفتگی شما روز استراحت عادی است و هیچ قسمتی از ذخیره کم نمی‌شود."
            canTakeRestDay ->
                "پیشنهاد کاپیتان: موجودی ذخیره تو کافی است (${toPersianDigits(cumulative)} قسمت)! اگر امروز حوصله یا وقت تماشا نداری، می‌توانی ۱ روز استراحت کامل از ذخیره بگیری."
            cumulative > 0 ->
                "برای گرفتن یک روز استراحت کامل از ذخیره به ${toPersianDigits(todayScheduledTarget)} قسمت ذخیره نیاز داری (فعلاً ${toPersianDigits(cumulative)} قسمت داری)."
            else ->
                "برای باز کردن امکان «روز استراحت با ذخیره»، قسمت‌هایی بیشتر از هدف روزانه‌ات (${toPersianDigits(todayScheduledTarget)}) تماشا کن."
        }

        val motivationalMessage = when {
            cumulative < 0 ->
                "الان ${toPersianDigits(-cumulative)} قسمت از برنامه عقب هستی؛ نگران نباش کاپیتان، با چند قسمت اضافه دوباره اوج می‌گیری!"
            cumulative == 0 ->
                "دقیقاً روی برنامه و سر وقت هستی! با تماشای حتی ۱ قسمت اضافه می‌توانی گنجینه ذخیره را پر کنی."
            cumulative in 1..9 ->
                "عالیه! ${toPersianDigits(cumulative)} قسمت ذخیره جلوتر از برنامه هستی. کم‌کم به نقطه عطف ۱۰ قسمت می‌رسی!"
            cumulative in 10..19 ->
                "فوق‌العاده! صندوق گنج با ${toPersianDigits(cumulative)} قسمت ذخیره پر شده و از ریتم گرند لاین جلو افتادی!"
            else ->
                "تو مثل یک امپراتور دریا پیش می‌تازی! ${toPersianDigits(cumulative)} قسمت ذخیره یعنی انعطاف و نظم بی‌نظیر!"
        }

        val maxMilestone = (highestPositive / 10) * 10
        val achievedMilestones = if (maxMilestone >= 10) (10..maxMilestone step 10).toList() else emptyList()
        val nextMilestone = ((cumulative.coerceAtLeast(0) / 10) + 1) * 10

        val exceedsNote = if (remainingEpisodes > 0 && cumulative > remainingEpisodes) {
            "نکته شفافیت: ذخیره قسمت‌های شما (${toPersianDigits(cumulative)} قسمت) از قسمت‌های باقی‌مانده واقعی (${toPersianDigits(remainingEpisodes)} قسمت) بیشتر است؛ قسمت‌های دیده‌نشده هرگز خودکار تیک نمی‌خورند و برای پایان واقعی انیمه باید ${toPersianDigits(remainingEpisodes)} قسمت باقی‌مانده تماشا شوند."
        } else null

        val safeTarget = dailyRoutineTarget.coerceAtLeast(1)
        return EpisodeBankState(
            currentBalance = cumulative,
            totalExtraEarned = totalExtraEarned,
            totalSavedUsed = totalSavedUsed,
            currentDeficit = (-cumulative).coerceAtLeast(0),
            highestPositiveBank = highestPositive,
            daysAheadOrBehind = cumulative.toFloat() / safeTarget.toFloat(),
            todayScheduledTarget = todayScheduledTarget,
            bankRestDayTakenToday = bankRestTakenToday,
            canTakeBankRestDay = canTakeRestDay,
            bankRestDayRecommendation = restRecommendation,
            motivationalMessage = motivationalMessage,
            achievedMilestones = achievedMilestones,
            nextMilestoneTarget = nextMilestone,
            entriesByEpochDay = entriesByDay,
            historySeries = entries,
            bankExceedsRemainingNote = exceedsNote
        )
    }

    fun computeStats(
        prefs: UserPreferences,
        episodes: List<EpisodeEntity>,
        arcs: List<StoryArcEntity>,
        movies: List<MovieEntity>,
        characters: List<CharacterEntity>,
        weapons: List<WeaponEntity>,
        techniques: List<TechniqueEntity>,
        scenes: List<IconicSceneEntity>,
        islands: List<IslandEntity>,
        logs: List<ViewingLogEntity>,
        todayEpochDay: Long = JalaliCalendar.todayEpochDay()
    ): JourneyStats {
        val releasedEpisodes = episodes.filter { it.isReleased && it.episodeNumber <= prefs.totalReleasedEpisodes }
        val totalReleased = releasedEpisodes.size.coerceAtLeast(prefs.totalReleasedEpisodes)
        val watchedList = releasedEpisodes.filter { it.isWatched }
        val watchedCount = watchedList.size
        val remainingCount = (totalReleased - watchedCount).coerceAtLeast(0)
        val completionPct = if (totalReleased > 0) (watchedCount * 100f) / totalReleased else 0f

        val maxWatchedEp = watchedList.maxOfOrNull { it.episodeNumber } ?: 0
        val currentEp = maxWatchedEp
        val nextUnwatched = releasedEpisodes.firstOrNull { !it.isWatched }?.episodeNumber
            ?: (maxWatchedEp + 1).coerceAtMost(totalReleased)

        val theatricalMovies = movies.filter { it.category == MovieCategory.THEATRICAL.name }
        val watchedTheatrical = theatricalMovies.count { it.isWatched }
        val watchedAllMovies = movies.count { it.isWatched }

        val effectiveProgressEp = maxOf(currentEp, if (watchedCount > 0) currentEp else 0)
        val currentArc = arcs.firstOrNull { nextUnwatched in it.startEpisode..it.endEpisode }
            ?: arcs.lastOrNull()

        val epMap = releasedEpisodes.associateBy { it.episodeNumber }
        val completedArcsCount = arcs.count { arc ->
            val arcEps = (arc.startEpisode..arc.endEpisode).mapNotNull { epMap[it] }
            arcEps.isNotEmpty() && arcEps.all { it.isWatched }
        }

        val sortedIslands = islands.sortedBy { it.orderIndex }
        val unlockedIslands = sortedIslands.filter { effectiveProgressEp >= it.unlockEpisode }
        val currentIsland = unlockedIslands.lastOrNull() ?: sortedIslands.firstOrNull()
        val nextIsland = sortedIslands.firstOrNull { effectiveProgressEp < it.unlockEpisode }

        val episodesToNextIsland = if (nextIsland != null) {
            (nextIsland.unlockEpisode - effectiveProgressEp).coerceAtLeast(0)
        } else 0

        val logPoseProgress = if (nextIsland != null && currentIsland != null && nextIsland.unlockEpisode > currentIsland.unlockEpisode) {
            val span = (nextIsland.unlockEpisode - currentIsland.unlockEpisode).toFloat()
            ((effectiveProgressEp - currentIsland.unlockEpisode).toFloat() / span).coerceIn(0f, 1f)
        } else if (nextIsland == null) 1f else 0f

        val bankState = computeEpisodeBankState(
            logs = logs,
            dailyRoutineTarget = prefs.dailyRoutineTarget,
            futureViewingDaysMask = prefs.futureViewingDaysMask,
            remainingEpisodes = remainingCount,
            todayEpochDay = todayEpochDay
        )

        // Today schedule & compensation
        val todayDate = JalaliCalendar.fromEpochDay(todayEpochDay)
        val todayWeekday = todayDate.persianDayOfWeek()
        val isTodayScheduled = weekdayMaskContains(prefs.futureViewingDaysMask, todayWeekday)
        val todayLog = logs.firstOrNull { it.epochDay == todayEpochDay && it.classification == LogClassification.ACTUAL.name }
        val todayTarget = todayLog?.targetEpisodes ?: if (isTodayScheduled) prefs.dailyRoutineTarget else 0
        val todayWatched = todayLog?.episodesWatched ?: 0

        val compensationMsg = when {
            todayLog?.isBankRestDay == true ->
                "امروز روز استراحت با ذخیره است (${toPersianDigits(todayTarget)} قسمت از ذخیره استفاده شد)."
            !isTodayScheduled && todayWatched == 0 ->
                "امروز روز استراحت برنامه توست؛ بدون هیچ کسر ذخیره!"
            !isTodayScheduled && todayWatched > 0 ->
                "روز استراحت بود ولی ${toPersianDigits(todayWatched)} قسمت به ذخیره اضافه شد!"
            todayWatched < todayTarget ->
                "امروز ${toPersianDigits(todayTarget - todayWatched)} قسمت از برنامه عقب افتادی."
            todayWatched > todayTarget ->
                "عالیه! ${toPersianDigits(todayWatched - todayTarget)} قسمت جلوتر از برنامه هستی و به ذخیره اضافه شد."
            else ->
                "آفرین کاپیتان! دقیقاً به هدف امروزت (${toPersianDigits(todayTarget)} قسمت) رسیدی!"
        }

        val actualPastAndTodayLogs = logs.filter {
            it.classification == LogClassification.ACTUAL.name && it.epochDay <= todayEpochDay
        }.sortedBy { it.epochDay }

        val estimatedLogs = logs.filter {
            it.classification == LogClassification.ESTIMATED.name && it.epochDay < todayEpochDay
        }

        val (currentStreak, longestStreak) = calculateStreaks(
            actualLogs = actualPastAndTodayLogs,
            futureMask = prefs.futureViewingDaysMask,
            todayEpochDay = todayEpochDay
        )

        val completedGoalDays = actualPastAndTodayLogs.count { it.targetEpisodes > 0 && it.episodesWatched >= it.targetEpisodes }
        val notesCount = episodes.count { it.personalNote.isNotBlank() } +
            characters.count { it.personalNote.isNotBlank() } +
            weapons.count { it.personalNote.isNotBlank() } +
            techniques.count { it.personalNote.isNotBlank() } +
            scenes.count { it.personalNote.isNotBlank() } +
            movies.count { it.personalNote.isNotBlank() }

        val totalBerries = (watchedCount * 5_000_000L) +
            (watchedAllMovies * 25_000_000L) +
            (completedArcsCount * 50_000_000L) +
            (completedGoalDays * 10_000_000L) +
            (notesCount * 2_000_000L) +
            (longestStreak * 15_000_000L)

        val rank = PirateRank.entries.lastOrNull { totalBerries >= it.minBounty } ?: PirateRank.ROOKIE
        val nextRankIndex = PirateRank.entries.indexOf(rank) + 1
        val nextRank = PirateRank.entries.getOrNull(nextRankIndex)
        val rankProgress = if (nextRank != null) {
            val span = (nextRank.minBounty - rank.minBounty).coerceAtLeast(1L).toFloat()
            ((totalBerries - rank.minBounty).toFloat() / span).coerceIn(0f, 1f)
        } else 1f

        val shipTier = shipTiers.lastOrNull { watchedCount >= it.minEpisodes } ?: shipTiers.first()

        // Completion estimation (never negative remaining days, honors bank-funded rest day today)
        val effectiveTodayPlanTarget = if (todayLog?.isBankRestDay == true) 0 else todayTarget
        val (estDate, remDays) = estimateCompletionDate(
            remainingEpisodes = remainingCount,
            dailyTarget = prefs.dailyRoutineTarget,
            viewingDaysMask = prefs.futureViewingDaysMask,
            todayEpochDay = todayEpochDay,
            todayWatched = todayWatched,
            todayTarget = effectiveTodayPlanTarget
        )

        val confirmedDays = actualPastAndTodayLogs.count { it.episodesWatched > 0 }
        val estimatedDays = estimatedLogs.count { it.episodesWatched > 0 }
        val confirmedEpisodesTotal = actualPastAndTodayLogs.sumOf { it.episodesWatched }
        val (avgPerDay, isAvgEst) = when {
            confirmedDays > 0 -> (confirmedEpisodesTotal.toFloat() / confirmedDays.toFloat()) to false
            estimatedDays > 0 -> (estimatedLogs.sumOf { it.episodesWatched }.toFloat() / estimatedDays.toFloat()) to true
            else -> 0f to false
        }

        val bestDay = actualPastAndTodayLogs.filter { it.episodesWatched > 0 }.maxByOrNull { it.episodesWatched }

        val activeLogsForMonth = if (actualPastAndTodayLogs.isNotEmpty()) actualPastAndTodayLogs else estimatedLogs
        val mostActiveMonth = activeLogsForMonth
            .filter { it.episodesWatched > 0 }
            .groupBy {
                val j = JalaliCalendar.fromEpochDay(it.epochDay)
                "${j.monthName()} ${toPersianDigits(j.year)}"
            }
            .maxByOrNull { (_, list) -> list.sumOf { it.episodesWatched } }
            ?.key ?: "هنوز ثبت نشده"

        val monthlyStats = actualPastAndTodayLogs
            .groupBy {
                val j = JalaliCalendar.fromEpochDay(it.epochDay)
                String.format(java.util.Locale.US, "%04d-%02d", j.year, j.month)
            }
            .toSortedMap(compareByDescending { it })
            .entries
            .take(12)
            .map { (key, list) ->
                val sample = JalaliCalendar.fromEpochDay(list.first().epochDay)
                PeriodStatSummary(
                    periodKey = key,
                    label = "${sample.monthName()} ${toPersianDigits(sample.year)}",
                    episodesWatched = list.sumOf { it.episodesWatched },
                    confirmedDays = list.count { it.episodesWatched > 0 },
                    completedGoalDays = list.count { it.targetEpisodes > 0 && it.episodesWatched >= it.targetEpisodes }
                )
            }

        val yearlyStats = actualPastAndTodayLogs
            .groupBy { JalaliCalendar.fromEpochDay(it.epochDay).year }
            .toSortedMap(compareByDescending { it })
            .map { (year, list) ->
                PeriodStatSummary(
                    periodKey = year.toString(),
                    label = "سال ${toPersianDigits(year)}",
                    episodesWatched = list.sumOf { it.episodesWatched },
                    confirmedDays = list.count { it.episodesWatched > 0 },
                    completedGoalDays = list.count { it.targetEpisodes > 0 && it.episodesWatched >= it.targetEpisodes }
                )
            }

        val spoilerThreshold = if (prefs.spoilerProtectionEnabled) effectiveProgressEp else Int.MAX_VALUE
        val discoveredChars = characters.count { spoilerThreshold >= it.spoilerThresholdEpisode }
        val discoveredWeapons = weapons.count { spoilerThreshold >= it.spoilerThresholdEpisode }
        val discoveredTechs = techniques.count { spoilerThreshold >= it.spoilerThresholdEpisode }
        val unlockedScenes = scenes.count { it.isUserCreated || spoilerThreshold >= it.spoilerThresholdEpisode }

        val achievements = buildAchievements(
            watchedCount = watchedCount,
            completedArcsCount = completedArcsCount,
            watchedAllMovies = watchedAllMovies,
            longestStreak = longestStreak,
            notesCount = notesCount,
            totalBerries = totalBerries,
            totalReleased = totalReleased
        )

        return JourneyStats(
            totalReleasedEpisodes = totalReleased,
            watchedEpisodes = watchedCount,
            remainingEpisodes = remainingCount,
            completionPercent = completionPct,
            currentEpisodeNumber = currentEp,
            nextEpisodeNumber = nextUnwatched,
            totalTheatricalMovies = theatricalMovies.size,
            watchedTheatricalMovies = watchedTheatrical,
            remainingTheatricalMovies = (theatricalMovies.size - watchedTheatrical).coerceAtLeast(0),
            totalAllMovies = movies.size,
            watchedAllMovies = watchedAllMovies,
            currentArc = currentArc,
            completedArcsCount = completedArcsCount,
            currentIsland = currentIsland,
            nextIsland = nextIsland,
            episodesToNextIsland = episodesToNextIsland,
            logPoseProgress = logPoseProgress,
            dailyRoutineTarget = prefs.dailyRoutineTarget,
            isTodayScheduled = isTodayScheduled,
            todayTarget = todayTarget,
            todayWatched = todayWatched,
            dailyCompensationMessage = compensationMsg,
            episodeBank = bankState,
            extraEpisodesBank = bankState.currentBalance.coerceAtLeast(0),
            missedEpisodesDebt = bankState.currentDeficit,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            estimatedCompletionDate = estDate,
            remainingDays = remDays.coerceAtLeast(0),
            totalBerries = totalBerries,
            pirateRank = rank,
            nextRank = nextRank,
            rankProgress = rankProgress,
            shipTier = shipTier,
            achievements = achievements,
            confirmedDaysCount = confirmedDays,
            estimatedDaysCount = estimatedDays,
            averageEpisodesPerDay = avgPerDay,
            isAverageEstimated = isAvgEst,
            bestViewingDay = bestDay,
            mostActiveMonth = mostActiveMonth,
            monthlyStats = monthlyStats,
            yearlyStats = yearlyStats,
            discoveredCharacters = discoveredChars,
            discoveredWeapons = discoveredWeapons,
            discoveredTechniques = discoveredTechs,
            unlockedScenes = unlockedScenes
        )
    }

    fun calculateStreaks(
        actualLogs: List<ViewingLogEntity>,
        futureMask: Int,
        todayEpochDay: Long
    ): Pair<Int, Int> {
        // Both watched days AND bank-funded rest days keep streak alive; only positive watched days increment count
        val activeDaysMap = actualLogs.filter { it.episodesWatched > 0 || it.isBankRestDay }.associateBy { it.epochDay }
        val watchedDaysMap = actualLogs.filter { it.episodesWatched > 0 }.associateBy { it.epochDay }
        if (watchedDaysMap.isEmpty()) return 0 to 0

        val sortedDays = watchedDaysMap.keys.sorted()
        var longest = 0
        var run = 0
        var prevDay: Long? = null
        for (day in sortedDays) {
            if (prevDay == null || day == prevDay + 1L) {
                run++
            } else {
                var onlyAllowedRestBetween = true
                for (d in (prevDay + 1L) until day) {
                    val wd = JalaliCalendar.persianDayOfWeek(d)
                    val isBankRest = activeDaysMap[d]?.isBankRestDay == true
                    if (weekdayMaskContains(futureMask, wd) && !isBankRest) {
                        onlyAllowedRestBetween = false
                        break
                    }
                }
                run = if (onlyAllowedRestBetween) run + 1 else 1
            }
            if (run > longest) longest = run
            prevDay = day
        }

        var current = 0
        var cursor = todayEpochDay
        if (!watchedDaysMap.containsKey(cursor)) {
            cursor = todayEpochDay - 1L
        }
        var guard = 0
        while (guard < 4000) {
            if (watchedDaysMap.containsKey(cursor)) {
                current++
                cursor--
            } else {
                val wd = JalaliCalendar.persianDayOfWeek(cursor)
                val isBankRest = activeDaysMap[cursor]?.isBankRestDay == true
                if ((!weekdayMaskContains(futureMask, wd) || isBankRest) && current > 0) {
                    cursor--
                } else {
                    break
                }
            }
            guard++
        }

        return current to longest
    }

    fun estimateCompletionDate(
        remainingEpisodes: Int,
        dailyTarget: Int,
        viewingDaysMask: Int,
        todayEpochDay: Long,
        todayWatched: Int,
        todayTarget: Int
    ): Pair<JalaliDate?, Int> {
        if (remainingEpisodes <= 0) {
            return JalaliCalendar.fromEpochDay(todayEpochDay) to 0
        }
        val safeTarget = dailyTarget.coerceIn(1, 10)
        val effectiveMask = if (viewingDaysMask == 0) 0b1111111 else viewingDaysMask

        var remaining = remainingEpisodes
        var dayOffset = 0
        val todayRemainingPlan = (todayTarget - todayWatched).coerceAtLeast(0)
        if (todayRemainingPlan > 0) {
            remaining -= todayRemainingPlan
            if (remaining <= 0) {
                return JalaliCalendar.fromEpochDay(todayEpochDay) to 0
            }
        }

        var safety = 0
        while (remaining > 0 && safety < 5000) {
            dayOffset++
            safety++
            val epochDay = todayEpochDay + dayOffset
            val wd = JalaliCalendar.persianDayOfWeek(epochDay)
            if (weekdayMaskContains(effectiveMask, wd)) {
                remaining -= safeTarget
            }
        }
        return JalaliCalendar.fromEpochDay(todayEpochDay + dayOffset) to dayOffset.coerceAtLeast(0)
    }

    fun generateEstimatedHistoricalLogs(
        startEpochDay: Long,
        yesterdayEpochDay: Long,
        startingEpisode: Int,
        previousRoutine: Int,
        previousDaysMask: Int,
        existingActualLogs: List<ViewingLogEntity>
    ): List<ViewingLogEntity> {
        if (startingEpisode <= 0 || startEpochDay > yesterdayEpochDay) return emptyList()
        val actualByDay = existingActualLogs.associateBy { it.epochDay }
        val actualSum = existingActualLogs.sumOf { it.episodesWatched }
        val remainingToAttribute = (startingEpisode - actualSum).coerceAtLeast(0)
        if (remainingToAttribute == 0) return emptyList()

        val effectiveMask = if (previousDaysMask == 0) 0b1111111 else previousDaysMask
        val candidateDays = mutableListOf<Long>()
        var cursor = startEpochDay
        var guard = 0
        while (cursor <= yesterdayEpochDay && guard < 3650) {
            if (!actualByDay.containsKey(cursor)) {
                val wd = JalaliCalendar.persianDayOfWeek(cursor)
                if (weekdayMaskContains(effectiveMask, wd)) {
                    candidateDays.add(cursor)
                }
            }
            cursor++
            guard++
        }
        if (candidateDays.isEmpty()) return emptyList()

        val routineRate = if (previousRoutine in 1..10) previousRoutine else {
            (remainingToAttribute / candidateDays.size).coerceAtLeast(1)
        }

        val result = mutableListOf<ViewingLogEntity>()
        var left = remainingToAttribute
        val daysToUse = candidateDays.takeLast((remainingToAttribute + routineRate - 1) / routineRate.coerceAtLeast(1))
            .ifEmpty { candidateDays }
        val perDayBase = (remainingToAttribute / daysToUse.size).coerceAtLeast(1)
        for (day in daysToUse) {
            if (left <= 0) break
            val count = minOf(left, if (previousRoutine in 1..10) maxOf(perDayBase, previousRoutine) else perDayBase)
            val jalali = JalaliCalendar.fromEpochDay(day)
            result.add(
                ViewingLogEntity(
                    epochDay = day,
                    jalaliDateStr = jalali.toIsoKey(),
                    episodesWatched = count,
                    targetEpisodes = if (previousRoutine in 1..10) previousRoutine else count,
                    classification = LogClassification.ESTIMATED.name,
                    notes = "برآورد تخمینی بر اساس تاریخ شروع و روال قبلی (قابل ویرایش)"
                )
            )
            left -= count
        }
        return result
    }

    fun generatePlannedFutureLogs(
        remainingEpisodes: Int,
        dailyTarget: Int,
        futureDaysMask: Int,
        todayEpochDay: Long,
        existingActualLogs: List<ViewingLogEntity>
    ): List<ViewingLogEntity> {
        if (remainingEpisodes <= 0) return emptyList()
        val effectiveMask = if (futureDaysMask == 0) 0b1111111 else futureDaysMask
        val safeTarget = dailyTarget.coerceIn(1, 10)
        val actualMap = existingActualLogs.associateBy { it.epochDay }

        val planned = mutableListOf<ViewingLogEntity>()
        var left = remainingEpisodes

        val todayActual = actualMap[todayEpochDay]
        if (todayActual != null) {
            val todayEffectiveTarget = if (todayActual.isBankRestDay) 0 else safeTarget
            val todayRem = (todayEffectiveTarget - todayActual.episodesWatched).coerceAtLeast(0)
            left = (left - todayRem).coerceAtLeast(0)
        }

        var offset = if (todayActual == null) 0 else 1
        while (left > 0 && offset <= 365) {
            val day = todayEpochDay + offset
            if (!actualMap.containsKey(day)) {
                val wd = JalaliCalendar.persianDayOfWeek(day)
                if (weekdayMaskContains(effectiveMask, wd)) {
                    val planCount = minOf(left, safeTarget)
                    val jalali = JalaliCalendar.fromEpochDay(day)
                    planned.add(
                        ViewingLogEntity(
                            epochDay = day,
                            jalaliDateStr = jalali.toIsoKey(),
                            episodesWatched = planCount,
                            targetEpisodes = safeTarget,
                            classification = LogClassification.PLANNED.name,
                            notes = "برنامه پیشنهادی تماشا"
                        )
                    )
                    left -= planCount
                }
            }
            offset++
        }
        return planned
    }

    private fun buildAchievements(
        watchedCount: Int,
        completedArcsCount: Int,
        watchedAllMovies: Int,
        longestStreak: Int,
        notesCount: Int,
        totalBerries: Long,
        totalReleased: Int
    ): List<AchievementBadge> {
        return listOf(
            AchievementBadge("ach_first_sail", "شروع سفر در دریا", "تماشای اولین قسمت وان‌پیس", 5_000_000L, watchedCount >= 1, "${toPersianDigits(minOf(watchedCount, 1))}/۱"),
            AchievementBadge("ach_east_blue", "فاتح آبی شرقی", "گذر از ۶۱ قسمت ابتدایی", 30_000_000L, watchedCount >= 61, "${toPersianDigits(minOf(watchedCount, 61))}/۶۱"),
            AchievementBadge("ach_grand_line", "مسافر گرند لاین", "تماشای حداقل ۲۰۰ قسمت", 50_000_000L, watchedCount >= 200, "${toPersianDigits(minOf(watchedCount, 200))}/۲۰۰"),
            AchievementBadge("ach_new_world", "ورود به دنیای جدید", "رسیدن به قسمت ۵۱۷ به بعد", 100_000_000L, watchedCount >= 517, "${toPersianDigits(minOf(watchedCount, 517))}/۵۱۷"),
            AchievementBadge("ach_wano", "سامورایی وانو", "عبور از ۱۰۰۰ قسمت تماشاشده", 250_000_000L, watchedCount >= 1000, "${toPersianDigits(minOf(watchedCount, 1000))}/۱۰۰۰"),
            AchievementBadge("ach_all_caught_up", "همگام با گرند لاین", "تماشای تمام قسمت‌های منتشرشده", 500_000_000L, watchedCount >= totalReleased, "${toPersianDigits(watchedCount)}/${toPersianDigits(totalReleased)}"),
            AchievementBadge("ach_arc_5", "فتح ۵ آرک داستانی", "تکمیل کامل ۵ آرک داستانی", 50_000_000L, completedArcsCount >= 5, "${toPersianDigits(minOf(completedArcsCount, 5))}/۵"),
            AchievementBadge("ach_movie_buff", "تماشاگر سینما", "تماشای ۳ فیلم سینمایی یا ویژه", 25_000_000L, watchedAllMovies >= 3, "${toPersianDigits(minOf(watchedAllMovies, 3))}/۳"),
            AchievementBadge("ach_streak_7", "نظم کاپیتان (۷ روز)", "۷ روز پیوسته تماشای ثبت‌شده", 50_000_000L, longestStreak >= 7, "${toPersianDigits(minOf(longestStreak, 7))}/۷"),
            AchievementBadge("ach_streak_30", "ناخدای شکست‌ناپذیر (۳۰ روز)", "۳۰ روز پیوسته تماشا", 150_000_000L, longestStreak >= 30, "${toPersianDigits(minOf(longestStreak, 30))}/۳۰"),
            AchievementBadge("ach_chronicler", "وقایع‌نگار کشتی", "نوشتن ۵ یادداشت شخصی", 20_000_000L, notesCount >= 5, "${toPersianDigits(minOf(notesCount, 5))}/۵"),
            AchievementBadge("ach_billion", "دزد دریایی میلیاردی", "رسیدن به جایزه ۱ میلیارد بلی", 100_000_000L, totalBerries >= 1_000_000_000L, if (totalBerries >= 1_000_000_000L) "باز شد" else "در جریان")
        )
    }
}
