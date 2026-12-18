package com.example

import com.example.data.local.LogClassification
import com.example.data.local.UserPreferences
import com.example.data.local.ViewingLogEntity
import com.example.data.seed.SeedEncyclopedia
import com.example.data.seed.SeedEpisodesAndArcs
import com.example.data.seed.SeedOtakuQuestions
import com.example.domain.JourneyCalculator
import com.example.domain.PirateRank
import com.example.util.ALL_WEEKDAYS_MASK
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class ExampleUnitTest {

    @Test
    fun `jalali calendar roundtrip and leap year accuracy`() {
        // 1403-01-01 = 2024-03-20 (Wednesday = چهارشنبه = index 4 in Sat=0..Fri=6)
        val nowruz1403 = JalaliDate(1403, 1, 1)
        val epoch = nowruz1403.toEpochDay()
        val (gy, gm, gd) = JalaliCalendar.epochDayToGregorian(epoch)
        assertEquals(Triple(2024, 3, 20), Triple(gy, gm, gd))
        assertEquals(nowruz1403, JalaliCalendar.fromEpochDay(epoch))
        assertEquals(4, nowruz1403.persianDayOfWeek())

        // Leap years: 1399, 1403, 1408 have 30 Esfand; 1404, 1405 have 29 Esfand
        assertTrue(JalaliCalendar.isJalaliLeapYear(1399))
        assertTrue(JalaliCalendar.isJalaliLeapYear(1403))
        assertTrue(JalaliCalendar.isJalaliLeapYear(1408))
        assertEquals(30, JalaliCalendar.daysInMonth(1403, 12))

        assertFalse(JalaliCalendar.isJalaliLeapYear(1404))
        assertFalse(JalaliCalendar.isJalaliLeapYear(1405))
        assertEquals(29, JalaliCalendar.daysInMonth(1404, 12))
        assertEquals(29, JalaliCalendar.daysInMonth(1405, 12))

        // Leap day clamped cleanly when moving across years
        assertEquals(JalaliDate(1404, 12, 29), JalaliDate(1403, 12, 30).plusYears(1))
        assertEquals(JalaliDate(1403, 12, 29), JalaliDate(1404, 12, 29).plusYears(-1))
    }

    @Test
    fun `jalali month and year boundaries and weekday continuity`() {
        // End of 31-day first half month -> start of 30-day second half month
        assertEquals(JalaliDate(1404, 7, 1), JalaliDate(1404, 6, 31).plusDays(1))
        assertEquals(JalaliDate(1404, 12, 1), JalaliDate(1404, 11, 30).plusDays(1))

        // End of ordinary year 1404 -> Nowruz 1405
        val end1404 = JalaliDate(1404, 12, 29)
        val nowruz1405 = end1404.plusDays(1)
        assertEquals(JalaliDate(1405, 1, 1), nowruz1405)
        assertEquals(Triple(2026, 3, 21), JalaliCalendar.jalaliToGregorian(1405, 1, 1))

        // End of leap year 1403 -> Nowruz 1404
        val end1403 = JalaliDate(1403, 12, 30)
        val nowruz1404 = end1403.plusDays(1)
        assertEquals(JalaliDate(1404, 1, 1), nowruz1404)
        assertEquals(Triple(2025, 3, 21), JalaliCalendar.jalaliToGregorian(1404, 1, 1))

        // Full 400-day continuous weekday & Jalali <-> Gregorian round-trip check
        var cursorEpoch = JalaliDate(1403, 1, 1).toEpochDay()
        for (i in 0 until 400) {
            val j = JalaliCalendar.fromEpochDay(cursorEpoch)
            assertEquals(cursorEpoch, j.toEpochDay())
            val (gy, gm, gd) = JalaliCalendar.epochDayToGregorian(cursorEpoch)
            assertEquals(j, JalaliCalendar.gregorianToJalali(gy, gm, gd))
            val nextJ = JalaliCalendar.fromEpochDay(cursorEpoch + 1)
            assertEquals((j.persianDayOfWeek() + 1) % 7, nextJ.persianDayOfWeek())
            cursorEpoch++
        }
    }

    @Test
    fun `timezone changes never shift jalali dates or epochDay calculations`() {
        val prevDefault = TimeZone.getDefault()
        try {
            // 2025-03-21 00:30 UTC -> 1404-01-01 in UTC and Tehran (+03:30), 1403-12-30 in Los Angeles (-07:00)
            val utcNowruzMillis = 1742517000000L // 2025-03-21T00:30:00Z
            val dateInUtc = JalaliCalendar.fromTimestampMillis(utcNowruzMillis, TimeZone.getTimeZone("UTC"))
            val dateInTehran = JalaliCalendar.fromTimestampMillis(utcNowruzMillis, TimeZone.getTimeZone("Asia/Tehran"))
            val dateInLa = JalaliCalendar.fromTimestampMillis(utcNowruzMillis, TimeZone.getTimeZone("America/Los_Angeles"))
            assertEquals(JalaliDate(1404, 1, 1), dateInUtc)
            assertEquals(JalaliDate(1404, 1, 1), dateInTehran)
            assertEquals(JalaliDate(1403, 12, 30), dateInLa)

            // Logical JalaliDate -> epochDay -> ISO key must NEVER depend on JVM default timezone
            val fixedDate = JalaliDate(1404, 7, 15)
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            val laEpoch = fixedDate.toEpochDay()
            val laIso = JalaliCalendar.fromEpochDay(laEpoch).toIsoKey()

            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tehran"))
            val tehranEpoch = fixedDate.toEpochDay()
            val tehranIso = JalaliCalendar.fromEpochDay(tehranEpoch).toIsoKey()

            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            val utcEpoch = fixedDate.toEpochDay()
            val utcIso = JalaliCalendar.fromEpochDay(utcEpoch).toIsoKey()

            assertEquals(laEpoch, tehranEpoch)
            assertEquals(tehranEpoch, utcEpoch)
            assertEquals("1404-07-15", laIso)
            assertEquals("1404-07-15", tehranIso)
            assertEquals("1404-07-15", utcIso)
        } finally {
            TimeZone.setDefault(prevDefault)
        }
    }

    @Test
    fun `seed database covers 1 to 1180 released with egghead and elbaph and 1181 to 1200 upcoming`() {
        val allEps = SeedEpisodesAndArcs.buildAllEpisodes(1180)
        assertEquals(1200, allEps.size)
        assertEquals(1180, allEps.count { it.isReleased })
        assertEquals(20, allEps.count { !it.isReleased })
        assertTrue(allEps.any { !it.isReleased && it.episodeNumber == 1181 })

        // Verify key arc ranges including corrected Whisky Peak, Egghead (1086-1155), and Elbaph (1156-1180)
        val byNum = allEps.associateBy { it.episodeNumber }
        assertEquals("whisky_peak", byNum[64]?.arcId)
        assertEquals("whisky_peak", byNum[69]?.arcId)
        assertEquals("egghead", byNum[1086]?.arcId)
        assertEquals("egghead", byNum[1155]?.arcId)
        assertEquals("elbaph", byNum[1156]?.arcId)
        assertEquals("elbaph", byNum[1180]?.arcId)

        // Ensure complete contiguous arc coverage from 1 to 1180
        val coveredByArcs = SeedEpisodesAndArcs.arcs.flatMap { (it.startEpisode..it.endEpisode).toList() }.toSet()
        for (ep in 1..1180) {
            assertTrue("Episode $ep missing arc coverage", ep in coveredByArcs)
        }

        // Movies, Specials, OVAs all present
        assertEquals(15, SeedEncyclopedia.movies.count { it.category == "THEATRICAL" })
        assertTrue(SeedEncyclopedia.movies.any { it.category == "TV_SPECIAL" })
        assertTrue(SeedEncyclopedia.movies.any { it.category == "OVA" })
    }

    @Test
    fun `calendar stats separate actual vs estimated vs planned and update with routine`() {
        val day1 = JalaliDate(1404, 5, 10).toEpochDay()
        val day2 = JalaliDate(1404, 5, 11).toEpochDay()
        val today = JalaliDate(1404, 5, 12).toEpochDay()
        val tomorrow = JalaliDate(1404, 5, 13).toEpochDay()

        val prefs = UserPreferences(
            dailyRoutineTarget = 5,
            futureViewingDaysMask = ALL_WEEKDAYS_MASK,
            totalReleasedEpisodes = 1180
        )
        val episodes = SeedEpisodesAndArcs.buildAllEpisodes(1180).map {
            if (it.episodeNumber <= 100) it.copy(isWatched = true) else it
        }

        // Only ESTIMATED historical log + PLANNED future log -> confirmedDaysCount MUST stay 0 and isAverageEstimated = true
        val estimatedOnlyStats = JourneyCalculator.computeStats(
            prefs = prefs,
            episodes = episodes,
            arcs = SeedEpisodesAndArcs.arcs,
            movies = SeedEncyclopedia.movies,
            characters = SeedEncyclopedia.characters,
            weapons = SeedEncyclopedia.weapons,
            techniques = SeedEncyclopedia.techniques,
            scenes = SeedEncyclopedia.iconicScenes,
            islands = SeedEncyclopedia.islands,
            logs = listOf(
                ViewingLogEntity(day1, "1404-05-10", 4, 4, LogClassification.ESTIMATED.name),
                ViewingLogEntity(tomorrow, "1404-05-13", 5, 5, LogClassification.PLANNED.name)
            ),
            todayEpochDay = today
        )
        assertEquals(0, estimatedOnlyStats.confirmedDaysCount)
        assertEquals(1, estimatedOnlyStats.estimatedDaysCount)
        assertTrue(estimatedOnlyStats.isAverageEstimated)

        // Behind by 2 (target 5, watched 3) as ACTUAL
        val behindStats = JourneyCalculator.computeStats(
            prefs = prefs,
            episodes = episodes,
            arcs = SeedEpisodesAndArcs.arcs,
            movies = SeedEncyclopedia.movies,
            characters = SeedEncyclopedia.characters,
            weapons = SeedEncyclopedia.weapons,
            techniques = SeedEncyclopedia.techniques,
            scenes = SeedEncyclopedia.iconicScenes,
            islands = SeedEncyclopedia.islands,
            logs = listOf(
                ViewingLogEntity(day2, "1404-05-11", 4, 5, LogClassification.ESTIMATED.name),
                ViewingLogEntity(today, "1404-05-12", 3, 5, LogClassification.ACTUAL.name)
            ),
            todayEpochDay = today
        )
        assertEquals(1, behindStats.confirmedDaysCount)
        assertEquals(1, behindStats.estimatedDaysCount)
        assertFalse(behindStats.isAverageEstimated)
        assertTrue(behindStats.dailyCompensationMessage.contains("۲ قسمت از برنامه عقب افتادی"))
        assertEquals(100, behindStats.watchedEpisodes)
        assertEquals(1080, behindStats.remainingEpisodes)
        assertEquals(PirateRank.YONKO_COMMANDER, behindStats.pirateRank)

        // Faster routine reduces remaining days
        val slowerRemainingDays = behindStats.remainingDays
        val fasterStats = JourneyCalculator.computeStats(
            prefs = prefs.copy(dailyRoutineTarget = 10),
            episodes = episodes,
            arcs = SeedEpisodesAndArcs.arcs,
            movies = SeedEncyclopedia.movies,
            characters = SeedEncyclopedia.characters,
            weapons = SeedEncyclopedia.weapons,
            techniques = SeedEncyclopedia.techniques,
            scenes = SeedEncyclopedia.iconicScenes,
            islands = SeedEncyclopedia.islands,
            logs = emptyList(),
            todayEpochDay = today
        )
        assertTrue(fasterStats.remainingDays < slowerRemainingDays)
    }

    @Test
    fun `otaku quiz blocks lock until all 10 episodes watched and strictly follow 3 easy 4 medium 3 hard`() {
        val partialEpisodes = SeedEpisodesAndArcs.buildAllEpisodes(1180).map {
            if (it.episodeNumber <= 9) it.copy(isWatched = true) else it
        }
        val lockedBlocks = SeedOtakuQuestions.buildQuizBlocks(partialEpisodes, emptyList(), 1180)
        val firstBlockLocked = lockedBlocks.first { it.startEpisode == 1 && it.endEpisode == 10 }
        assertFalse(firstBlockLocked.isUnlocked)
        assertEquals(9, firstBlockLocked.watchedInBlock)

        val fullBlockEpisodes = SeedEpisodesAndArcs.buildAllEpisodes(1180).map {
            if (it.episodeNumber <= 60) it.copy(isWatched = true) else it
        }
        val unlockedBlocks = SeedOtakuQuestions.buildQuizBlocks(fullBlockEpisodes, emptyList(), 1180)
        val verifiedBlocks = unlockedBlocks.filter { it.hasVerifiedQuestions }
        assertEquals(6, verifiedBlocks.size) // 1-10 through 51-60
        verifiedBlocks.forEach { block ->
            assertTrue("Block ${block.blockId} should be unlocked", block.isUnlocked)
            assertEquals(10, block.questions.size)
            assertEquals(10, block.questions.map { it.id }.distinct().size)
            assertEquals("Block ${block.blockId} easy count", 3, block.questions.count { it.difficulty == "ساده" })
            assertEquals("Block ${block.blockId} medium count", 4, block.questions.count { it.difficulty == "متوسط" })
            assertEquals("Block ${block.blockId} hard count", 3, block.questions.count { it.difficulty == "سخت" })
            block.questions.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue(
                    "Question ${q.id} sourceEpisode ${q.sourceEpisode} exceeds block end ${block.endEpisode}",
                    q.sourceEpisode in block.startEpisode..block.endEpisode
                )
            }
        }
    }

    @Test
    fun `episode bank signed math milestones rest days debt and routine history preservation`() {
        val baseDay = JalaliDate(1404, 6, 1).toEpochDay() // Scheduled day
        // Target = 6; watched sequence: 9 -> 11 -> 5 -> 0 -> 7 => deltas: +3, +5, -1, -6, +1 => net +2
        val seqLogs = listOf(
            ViewingLogEntity(baseDay, JalaliCalendar.fromEpochDay(baseDay).toIsoKey(), 9, 6, LogClassification.ACTUAL.name),
            ViewingLogEntity(baseDay + 1, JalaliCalendar.fromEpochDay(baseDay + 1).toIsoKey(), 11, 6, LogClassification.ACTUAL.name),
            ViewingLogEntity(baseDay + 2, JalaliCalendar.fromEpochDay(baseDay + 2).toIsoKey(), 5, 6, LogClassification.ACTUAL.name),
            ViewingLogEntity(baseDay + 3, JalaliCalendar.fromEpochDay(baseDay + 3).toIsoKey(), 0, 6, LogClassification.ACTUAL.name),
            ViewingLogEntity(baseDay + 4, JalaliCalendar.fromEpochDay(baseDay + 4).toIsoKey(), 7, 6, LogClassification.ACTUAL.name)
        )
        val seqBank = JourneyCalculator.computeEpisodeBankState(
            logs = seqLogs,
            dailyRoutineTarget = 6,
            futureViewingDaysMask = ALL_WEEKDAYS_MASK,
            remainingEpisodes = 500,
            todayEpochDay = baseDay + 5
        )
        assertEquals(2, seqBank.currentBalance)
        assertEquals(9, seqBank.totalExtraEarned)
        assertEquals(7, seqBank.totalSavedUsed)
        assertEquals(0, seqBank.currentDeficit)
        assertEquals(8, seqBank.highestPositiveBank)
        assertFalse(seqBank.canTakeBankRestDay) // 2 < target 6

        // Regular rest day (target=0) with 0 watched => 0 delta; regular rest day with 3 watched => +3 delta
        val restLogs = listOf(
            ViewingLogEntity(baseDay, JalaliCalendar.fromEpochDay(baseDay).toIsoKey(), 0, 0, LogClassification.ACTUAL.name),
            ViewingLogEntity(baseDay + 1, JalaliCalendar.fromEpochDay(baseDay + 1).toIsoKey(), 3, 0, LogClassification.ACTUAL.name)
        )
        val restBank = JourneyCalculator.computeEpisodeBankState(
            logs = restLogs,
            dailyRoutineTarget = 6,
            futureViewingDaysMask = ALL_WEEKDAYS_MASK,
            todayEpochDay = baseDay + 2
        )
        assertEquals(3, restBank.currentBalance)

        // Reaching +16 unlocks milestone 10
        val milestoneLogs = listOf(
            ViewingLogEntity(baseDay, JalaliCalendar.fromEpochDay(baseDay).toIsoKey(), 22, 6, LogClassification.ACTUAL.name)
        )
        val milestoneBank = JourneyCalculator.computeEpisodeBankState(
            logs = milestoneLogs,
            dailyRoutineTarget = 6,
            futureViewingDaysMask = ALL_WEEKDAYS_MASK,
            remainingEpisodes = 10,
            todayEpochDay = baseDay + 1
        )
        assertEquals(16, milestoneBank.currentBalance)
        assertEquals(listOf(10), milestoneBank.achievedMilestones)
        assertEquals(20, milestoneBank.nextMilestoneTarget)
        assertTrue(milestoneBank.canTakeBankRestDay)
        // Bank exceeds remaining episodes transparency note is populated
        assertTrue(milestoneBank.bankExceedsRemainingNote != null)

        // Bank-funded rest day subtracts historical target 6
        val withBankRest = milestoneLogs + ViewingLogEntity(
            baseDay + 1,
            JalaliCalendar.fromEpochDay(baseDay + 1).toIsoKey(),
            0,
            6,
            LogClassification.ACTUAL.name,
            isBankRestDay = true
        )
        val afterRestBank = JourneyCalculator.computeEpisodeBankState(
            logs = withBankRest,
            dailyRoutineTarget = 8, // Routine later changed from 6 -> 8; past records keep target=6
            futureViewingDaysMask = ALL_WEEKDAYS_MASK,
            todayEpochDay = baseDay + 1
        )
        assertEquals(10, afterRestBank.currentBalance)
        assertTrue(afterRestBank.bankRestDayTakenToday)

        // Negative deficit works accurately
        val debtBank = JourneyCalculator.computeEpisodeBankState(
            logs = listOf(ViewingLogEntity(baseDay, JalaliCalendar.fromEpochDay(baseDay).toIsoKey(), 1, 6, LogClassification.ACTUAL.name)),
            dailyRoutineTarget = 6,
            futureViewingDaysMask = ALL_WEEKDAYS_MASK,
            todayEpochDay = baseDay + 1
        )
        assertEquals(-5, debtBank.currentBalance)
        assertEquals(5, debtBank.currentDeficit)
    }

    @Test
    fun `persian digits helper formats numbers accurately`() {
        assertEquals("۱۱۸۰", toPersianDigits(1180))
    }
}
