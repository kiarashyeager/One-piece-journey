package com.example.ui.screens.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.LogClassification
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.EmptyPirateState
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.screens.bank.formatSignedPersian
import com.example.ui.theme.AzureWave
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.SeafoamTeal
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.JalaliCalendar
import com.example.util.formatBerries
import com.example.util.toPersianDigits
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

@Composable
fun BountyAndStatsScreen(state: JourneyUiState) {
    val stats = state.stats ?: return
    val recentActualLogs = remember(state.viewingLogs) {
        state.viewingLogs
            .filter { it.classification == LogClassification.ACTUAL.name }
            .sortedBy { it.epochDay }
            .takeLast(10)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("جایزه، آمار و دستاوردها", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }

        // Bounty & Pirate Rank Card
        item {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("رتبه دزدی دریایی تو", style = MaterialTheme.typography.labelMedium)
                        Text(stats.pirateRank.persianTitle, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        Text(stats.pirateRank.englishTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = BrightGold, modifier = Modifier.size(44.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = formatBerries(stats.totalBerries),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrightGold
                )
                if (stats.nextRank != null) {
                    Spacer(Modifier.height(8.dp))
                    AnimatedTreasureProgressBar(progress = stats.rankProgress, heightDp = 10)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "تا رتبه بعدی (${stats.nextRank.persianTitle}): ${formatBerries((stats.nextRank.minBounty - stats.totalBerries).coerceAtLeast(0L))}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Confirmed vs Estimated Analytics Card
        item {
            GrandLineCard {
                Text("آمار دقیق و تحلیلی سفر", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                StatLine("کل قسمت‌های تماشاشده", "${toPersianDigits(stats.watchedEpisodes)} قسمت")
                StatLine("روزهای تماشای قطعی (تأییدشده)", "${toPersianDigits(stats.confirmedDaysCount)} روز")
                StatLine("روزهای برآورد تخمینی", "${toPersianDigits(stats.estimatedDaysCount)} روز")
                val avgStr = String.format(Locale.US, "%.1f", stats.averageEpisodesPerDay)
                StatLine(
                    if (stats.isAverageEstimated) "میانگین روزانه (تخمینی)" else "میانگین روزانه (قطعی)",
                    "${toPersianDigits(avgStr)} قسمت"
                )
                StatLine(
                    "بهترین روز تماشا",
                    stats.bestViewingDay?.let {
                        "${JalaliCalendar.fromEpochDay(it.epochDay).formatShort()} (${toPersianDigits(it.episodesWatched)} قسمت)"
                    } ?: "هنوز ثبت نشده"
                )
                StatLine("فعال‌ترین ماه", stats.mostActiveMonth)
                StatLine("طولانی‌ترین استریک / فعلی", "${toPersianDigits(stats.longestStreak)} / ${toPersianDigits(stats.currentStreak)} روز")
                StatLine("تراز قسمت‌های ذخیره", "${formatSignedPersian(stats.episodeBank.currentBalance)} قسمت")
                StatLine("قسمت‌های دارای یادداشت", "${toPersianDigits(state.episodes.count { it.personalNote.isNotBlank() })} قسمت")
                StatLine("آرک‌های تکمیل‌شده", "${toPersianDigits(stats.completedArcsCount)} از ${toPersianDigits(state.arcs.size)}")
                StatLine("فیلم‌ها و ویژه‌های دیده‌شده", "${toPersianDigits(stats.watchedAllMovies)} از ${toPersianDigits(stats.totalAllMovies)}")
                StatLine("شخصیت‌های کشف‌شده", "${toPersianDigits(stats.discoveredCharacters)} از ${toPersianDigits(state.characters.size)}")
                StatLine("سلاح‌ها / تکنیک‌ها / صحنه‌ها", "${toPersianDigits(stats.discoveredWeapons)} / ${toPersianDigits(stats.discoveredTechniques)} / ${toPersianDigits(stats.unlockedScenes)}")
            }
        }

        // Visual Activity Chart
        item {
            GrandLineCard {
                Text("نمودار ۱۰ روز اخیر ثبت‌شده (قطعی)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                if (recentActualLogs.isEmpty()) {
                    Text(
                        text = "با ثبت گزارش تماشای روزانه در خانه یا تقویم، نمودار فعالیت تو اینجا رسم می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val maxVal = (recentActualLogs.maxOfOrNull { it.episodesWatched } ?: 1).coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val barCount = recentActualLogs.size
                        val slotWidth = size.width / barCount
                        val barWidth = (slotWidth * 0.55f).coerceAtMost(48f)
                        recentActualLogs.forEachIndexed { idx, log ->
                            val ratio = log.episodesWatched.toFloat() / maxVal.toFloat()
                            val barHeight = (size.height - 20f) * ratio
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val top = size.height - barHeight
                            drawRoundRect(
                                color = if (log.episodesWatched >= log.targetEpisodes && log.targetEpisodes > 0) EmeraldVictory else BrightGold,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight.coerceAtLeast(6f)),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                }
            }
        }

        // Episode Bank History Chart
        item {
            val bankEntries = stats.episodeBank.historySeries.takeLast(12)
            GrandLineCard {
                Text("نمودار روند قسمت‌های ذخیره", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (bankEntries.isEmpty()) {
                    Text(
                        text = "با ثبت تماشای روزانه، نمودار تراز ذخیره در این بخش رسم می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val maxAbs = (bankEntries.maxOfOrNull { abs(it.cumulativeBankAfter) } ?: 1).coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val zeroY = size.height / 2f
                        drawLine(
                            color = TreasureGold.copy(alpha = 0.5f),
                            start = Offset(0f, zeroY),
                            end = Offset(size.width, zeroY),
                            strokeWidth = 2f
                        )
                        val slot = size.width / bankEntries.size
                        val barW = (slot * 0.55f).coerceAtMost(42f)
                        bankEntries.forEachIndexed { idx, entry ->
                            val v = entry.cumulativeBankAfter
                            val barH = ((size.height / 2f) - 10f) * (abs(v).toFloat() / maxAbs.toFloat())
                            val left = idx * slot + (slot - barW) / 2f
                            if (v >= 0) {
                                drawRoundRect(
                                    color = if (v >= 10) BrightGold else EmeraldVictory,
                                    topLeft = Offset(left, zeroY - barH.coerceAtLeast(4f)),
                                    size = Size(barW, barH.coerceAtLeast(4f)),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            } else {
                                drawRoundRect(
                                    color = CrimsonPirate,
                                    topLeft = Offset(left, zeroY),
                                    size = Size(barW, barH.coerceAtLeast(4f)),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Monthly & Yearly Breakdown
        if (stats.monthlyStats.isNotEmpty() || stats.yearlyStats.isNotEmpty()) {
            item {
                GrandLineCard {
                    Text("آمار ماهانه و سالانه (تقویم شمسی)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    if (stats.yearlyStats.isNotEmpty()) {
                        Text("خلاصه سالانه:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        stats.yearlyStats.forEach { y ->
                            StatLine(
                                y.label,
                                "${toPersianDigits(y.episodesWatched)} قسمت (${toPersianDigits(y.confirmedDays)} روز)"
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    if (stats.monthlyStats.isNotEmpty()) {
                        Text("ماه‌های اخیر:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        stats.monthlyStats.take(6).forEach { m ->
                            StatLine(
                                m.label,
                                "${toPersianDigits(m.episodesWatched)} قسمت (${toPersianDigits(m.completedGoalDays)} هدف کامل)"
                            )
                        }
                    }
                }
            }
        }

        // Otaku Quiz Performance Graph
        item {
            val completedQuizzes = state.quizzes.filter { it.score != null }.sortedBy { it.startEpisode }
            GrandLineCard {
                Text("عملکرد آزمون‌های اوتاکو", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (completedQuizzes.isEmpty()) {
                    Text(
                        text = "پس از تکمیل اولین آزمون ۱۰ قسمتی، نمودار پیشرفت اوتاکو اینجا نمایش داده می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val slot = size.width / completedQuizzes.size
                        val barW = (slot * 0.55f).coerceAtMost(42f)
                        completedQuizzes.forEachIndexed { idx, q ->
                            val sc = (q.score ?: 0).coerceIn(0, q.totalQuestions.coerceAtLeast(1))
                            val ratio = sc.toFloat() / q.totalQuestions.coerceAtLeast(1).toFloat()
                            val barH = (size.height - 14f) * ratio
                            val left = idx * slot + (slot - barW) / 2f
                            drawRoundRect(
                                color = if (sc >= 7) EmeraldVictory else AzureWave,
                                topLeft = Offset(left, size.height - barH.coerceAtLeast(6f)),
                                size = Size(barW, barH.coerceAtLeast(6f)),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                }
            }
        }

        // Achievements List
        item {
            Text("نشان‌های دستاورد کاپیتان", style = MaterialTheme.typography.titleMedium)
        }

        items(stats.achievements, key = { it.id }) { ach ->
            GrandLineCard(
                borderColor = if (ach.isUnlocked) BrightGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (ach.isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (ach.isUnlocked) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(ach.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("پاداش: ${formatBerries(ach.rewardBerries)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    ClassificationBadge(
                        text = if (ach.isUnlocked) "کسب‌شده" else ach.progressText,
                        color = if (ach.isUnlocked) EmeraldVictory else SeafoamTeal
                    )
                }
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

enum class FavoriteCategoryTab(val label: String) {
    EPISODES("قسمت‌ها"),
    MOVIES("سینمایی‌ها"),
    CHARACTERS("شخصیت‌ها"),
    WEAPONS("سلاح‌ها"),
    TECHNIQUES("تکنیک‌ها"),
    ARCS("آرک‌ها"),
    SCENES("صحنه‌ها"),
    NOTES("یادداشت‌ها")
}

@Composable
fun FavoritesScreen(
    state: JourneyUiState,
    onOpenEpisode: (Int) -> Unit,
    onOpenCharacter: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(FavoriteCategoryTab.EPISODES) }
    var search by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("علاقه‌مندی‌های من", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("جست‌وجو در علاقه‌مندی‌ها...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FavoriteCategoryTab.entries) { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label) }
                    )
                }
            }
        }

        val q = search.trim()
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                FavoriteCategoryTab.EPISODES -> {
                    val list = state.episodes.filter { it.isFavorite && (q.isEmpty() || it.persianTitle.contains(q, true) || it.episodeNumber.toString().contains(q)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.PlayCircle, "قسمت محبوبی ثبت نشده", "در بخش قسمت‌ها قلب هر قسمت را لمس کن.") }
                    } else {
                        items(list, key = { it.episodeNumber }) { ep ->
                            GrandLineCard(modifier = Modifier.clickable { onOpenEpisode(ep.episodeNumber) }) {
                                Text("قسمت ${toPersianDigits(ep.episodeNumber)}: ${ep.persianTitle}", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                FavoriteCategoryTab.MOVIES -> {
                    val list = state.movies.filter { it.isFavorite && (q.isEmpty() || it.persianTitle.contains(q, true)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.PlayCircle, "فیلم محبوبی ثبت نشده", "از بخش سینمایی‌ها فیلم‌ها را نشانه‌گذاری کن.") }
                    } else {
                        items(list, key = { it.id }) { m ->
                            GrandLineCard { Text("${m.persianTitle} (${toPersianDigits(m.releaseYear)})", style = MaterialTheme.typography.titleSmall) }
                        }
                    }
                }
                FavoriteCategoryTab.CHARACTERS -> {
                    val list = state.characters.filter { it.isFavorite && (q.isEmpty() || it.persianName.contains(q, true)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.WorkspacePremium, "شخصیت محبوبی ثبت نشده", "در صفحه وانتدها شخصیت‌ها را لایک کن.") }
                    } else {
                        items(list, key = { it.id }) { c ->
                            GrandLineCard(modifier = Modifier.clickable { onOpenCharacter(c.id) }) {
                                Text("${c.persianName} — ${c.bountyDisplay}", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                FavoriteCategoryTab.WEAPONS -> {
                    val list = state.weapons.filter { it.isFavorite && (q.isEmpty() || it.persianName.contains(q, true)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.Shield, "سلاح محبوبی ثبت نشده", "در بخش سلاح‌ها موارد دلخواهت را انتخاب کن.") }
                    } else {
                        items(list, key = { it.id }) { w ->
                            GrandLineCard { Text("${w.persianName} (${w.ownerName})", style = MaterialTheme.typography.titleSmall) }
                        }
                    }
                }
                FavoriteCategoryTab.TECHNIQUES -> {
                    val list = state.techniques.filter { it.isFavorite && (q.isEmpty() || it.persianName.contains(q, true)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.EmojiEvents, "تکنیک محبوبی ثبت نشده", "از بخش حرکت‌های خاص تکنیک‌ها را نشان کن.") }
                    } else {
                        items(list, key = { it.id }) { t ->
                            GrandLineCard { Text("${t.persianName} — ${t.characterName}", style = MaterialTheme.typography.titleSmall) }
                        }
                    }
                }
                FavoriteCategoryTab.ARCS -> {
                    val list = state.arcs.filter { it.isFavorite && (q.isEmpty() || it.persianName.contains(q, true)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.CheckCircle, "آرک محبوبی ثبت نشده", "در صفحه آرک‌ها آرک‌های محبوبت را انتخاب کن.") }
                    } else {
                        items(list, key = { it.id }) { a ->
                            GrandLineCard(modifier = Modifier.clickable { onOpenEpisode(a.startEpisode) }) {
                                Text(a.persianName, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                FavoriteCategoryTab.SCENES -> {
                    val list = state.scenes.filter { it.isFavorite && (q.isEmpty() || it.title.contains(q, true)) }
                    if (list.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.NoteAlt, "صحنه محبوبی ثبت نشده", "در بخش صحنه‌های ماندگار نشانه‌گذاری کن.") }
                    } else {
                        items(list, key = { it.id }) { s ->
                            GrandLineCard(modifier = Modifier.clickable { onOpenEpisode(s.episodeNumber) }) {
                                Text("${s.title} (قسمت ${toPersianDigits(s.episodeNumber)})", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                FavoriteCategoryTab.NOTES -> {
                    val epNotes = state.episodes.filter { it.personalNote.isNotBlank() && (q.isEmpty() || it.personalNote.contains(q, true)) }
                    if (epNotes.isEmpty()) {
                        item { EmptyPirateState(Icons.Default.NoteAlt, "یادداشتی در قسمت‌ها ثبت نشده", "در صفحه هر قسمت می‌توانی یادداشت بنویسی.") }
                    } else {
                        items(epNotes, key = { it.episodeNumber }) { ep ->
                            GrandLineCard(modifier = Modifier.clickable { onOpenEpisode(ep.episodeNumber) }) {
                                Text("قسمت ${toPersianDigits(ep.episodeNumber)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(ep.personalNote, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class UnifiedNoteItem(
    val id: String,
    val sourceLabel: String,
    val title: String,
    val noteText: String,
    val episodeNumber: Int? = null,
    val characterId: String? = null
)

@Composable
fun NotesHubScreen(
    state: JourneyUiState,
    onOpenEpisode: (Int) -> Unit,
    onOpenCharacter: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }

    val allNotes = remember(state) {
        buildList {
            state.episodes.filter { it.personalNote.isNotBlank() }.forEach {
                add(UnifiedNoteItem("ep_${it.episodeNumber}", "قسمت", "قسمت ${toPersianDigits(it.episodeNumber)}: ${it.persianTitle}", it.personalNote, episodeNumber = it.episodeNumber))
            }
            state.characters.filter { it.personalNote.isNotBlank() }.forEach {
                add(UnifiedNoteItem("ch_${it.id}", "شخصیت", it.persianName, it.personalNote, characterId = it.id))
            }
            state.weapons.filter { it.personalNote.isNotBlank() }.forEach {
                add(UnifiedNoteItem("wp_${it.id}", "سلاح", it.persianName, it.personalNote))
            }
            state.techniques.filter { it.personalNote.isNotBlank() }.forEach {
                add(UnifiedNoteItem("tc_${it.id}", "تکنیک", it.persianName, it.personalNote))
            }
            state.scenes.filter { it.personalNote.isNotBlank() }.forEach {
                add(UnifiedNoteItem("sc_${it.id}", "صحنه ماندگار", it.title, it.personalNote, episodeNumber = it.episodeNumber))
            }
            state.movies.filter { it.personalNote.isNotBlank() }.forEach {
                add(UnifiedNoteItem("mv_${it.id}", "سینمایی", it.persianTitle, it.personalNote))
            }
        }
    }

    val filtered = remember(allNotes, search) {
        val q = search.trim()
        if (q.isEmpty()) allNotes else allNotes.filter {
            it.title.contains(q, true) || it.noteText.contains(q, true) || it.sourceLabel.contains(q, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("دفترچه یادداشت‌های کاپیتان", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("جست‌وجو در همه یادداشت‌ها و تئوری‌ها...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            EmptyPirateState(
                icon = Icons.Default.NoteAlt,
                title = "هنوز یادداشتی ثبت نشده است",
                tip = "در صفحه جزئیات قسمت‌ها، شخصیت‌ها، سلاح‌ها یا فیلم‌ها یادداشت شخصی بنویس تا اینجا جمع شوند."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    GrandLineCard(
                        modifier = Modifier.clickable {
                            when {
                                item.episodeNumber != null -> onOpenEpisode(item.episodeNumber)
                                item.characterId != null -> onOpenCharacter(item.characterId)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            ClassificationBadge(item.sourceLabel, TreasureGold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(item.noteText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: JourneyUiState,
    isCheckingUpdates: Boolean = false,
    onCheckOnlineUpdates: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    onSetDarkMode: (Int) -> Unit,
    onSetSpoilerProtection: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit = {},
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onOpenRoutines: () -> Unit,
    onOpenCalendar: () -> Unit,
    onRecalculateCalendar: () -> Unit,
    onReplayIntro: () -> Unit,
    onReplayTour: () -> Unit,
    onEditOnboarding: () -> Unit,
    onApplyMetadataUpdate: (Int, String?) -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onResetApp: () -> Unit
) {
    val prefs = state.preferences
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showSpoilerWarning by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showMetadataDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onUpdateReminder(granted, prefs.reminderHour, prefs.reminderMinute)
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onGenerateBackupJson()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val content = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (!content.isNullOrBlank()) {
                    pendingRestoreJson = content
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("تنظیمات و پشتیبان‌گیری", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }

        // Theme Settings
        item {
            GrandLineCard {
                Text("ظاهر و پوسته برنامه", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.darkModePreference == 1,
                        onClick = { onSetDarkMode(1) },
                        leadingIcon = { Icon(Icons.Default.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("حالت شب اقیانوس") }
                    )
                    FilterChip(
                        selected = prefs.darkModePreference == 2,
                        onClick = { onSetDarkMode(2) },
                        leadingIcon = { Icon(Icons.Default.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("حالت روز کاغذی") }
                    )
                    FilterChip(
                        selected = prefs.darkModePreference == 0,
                        onClick = { onSetDarkMode(0) },
                        label = { Text("هماهنگ با سیستم") }
                    )
                }
            }
        }

        // Spoiler Protection
        item {
            GrandLineCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("محافظت هوشمند از اسپویل", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "شخصیت‌ها، سلاح‌ها، تکنیک‌ها، جزایر و صحنه‌های فراتر از قسمت فعلی تو پنهان می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.spoilerProtectionEnabled,
                        onCheckedChange = { enable ->
                            if (!enable) showSpoilerWarning = true else onSetSpoilerProtection(true)
                        },
                        modifier = Modifier.testTag("settings_spoiler_switch")
                    )
                }
            }
        }

        // Reduced Motion Accessibility Switch
        item {
            GrandLineCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("کاهش انیمیشن‌ها و حرکت‌ها", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "با فعال‌کردن این گزینه، انیمیشن‌های پس‌زمینه، صندوق گنج و صحنه آغازین ساده‌تر و آرام‌تر می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.reducedMotionEnabled,
                        onCheckedChange = onSetReducedMotion,
                        modifier = Modifier.testTag("settings_reduced_motion_switch")
                    )
                }
            }
        }

        // Notifications & Daily Reminder
        item {
            GrandLineCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("یادآور روزانه تماشا", style = MaterialTheme.typography.titleMedium)
                    }
                    Switch(
                        checked = prefs.reminderEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateReminder(enable, prefs.reminderHour, prefs.reminderMinute)
                            }
                        }
                    )
                }
                if (prefs.reminderEnabled) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10 to 0, 14 to 0, 18 to 0, 20 to 0, 21 to 30, 22 to 30).forEach { (h, m) ->
                            FilterChip(
                                selected = prefs.reminderHour == h && prefs.reminderMinute == m,
                                onClick = { onUpdateReminder(true, h, m) },
                                label = { Text("${toPersianDigits(h.toString().padStart(2, '0'))}:${toPersianDigits(m.toString().padStart(2, '0'))}") }
                            )
                        }
                    }
                }
            }
        }

        // Routine & Jalali Calendar Settings
        item {
            GrandLineCard {
                Text("مدیریت روتین و تقویم شمسی", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenRoutines, modifier = Modifier.weight(1f)) {
                        Text("تنظیم روتین روزانه")
                    }
                    OutlinedButton(onClick = onOpenCalendar, modifier = Modifier.weight(1f)) {
                        Text("مشاهده تقویم شمسی")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onRecalculateCalendar, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بازمحاسبه آمار و برآوردهای تاریخی")
                }
            }
        }

        // Replay Tour / Intro & Edit Onboarding
        item {
            GrandLineCard {
                Text("معرفی و تاریخچه اولیه", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onReplayTour,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_replay_tour_button")
                ) {
                    Text("نمایش دوباره معرفی برنامه")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onReplayIntro, modifier = Modifier.fillMaxWidth()) {
                    Text("نمایش دوباره صحنه سینمایی آغازین")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onEditOnboarding, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ویرایش تاریخچه اولیه و پرسشنامه شروع")
                }
            }
        }

        // Metadata Updates (Online + Manual, without losing user data)
        item {
            GrandLineCard {
                Text("به‌روزرسانی داده‌های قسمت‌ها (بدون حذف اطلاعات)", style = MaterialTheme.typography.titleMedium)
                Text(
                    "تعداد قسمت‌های منتشرشده فعلی: ${toPersianDigits(prefs.totalReleasedEpisodes)} قسمت. هرگز یادداشت‌ها و پیشرفت تو پاک نمی‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = prefs.lastEpisodeUpdateMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (prefs.lastEpisodeUpdateFailed) CrimsonPirate else EmeraldVictory
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onCheckOnlineUpdates,
                    enabled = !isCheckingUpdates,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isCheckingUpdates) "در حال بررسی اینترنتی..." else "بررسی آنلاین قسمت‌های جدید")
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { showMetadataDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بروزرسانی دستی / وارد کردن JSON")
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onOpenAiAssistant, modifier = Modifier.fillMaxWidth()) {
                    Text("تنظیمات دستیار هوشمند وان‌پیس و کلید API")
                }
            }
        }

        // Offline vs Online/API Transparency Card
        item {
            GrandLineCard {
                Text("امکانات آفلاین در برابر اینترنت و API", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• کاملاً آفلاین و رایگان (بدون نیاز به اینترنت یا حساب کاربری): پیگیری قسمت‌ها، یادداشت‌های قسمت‌ها، سیستم قسمت‌های ذخیره، تقویم شمسی، نقشه گرند لاین، صفحه وانتدها، دانشنامه، آزمون اوتاکو و دستیار هوشمند داخلی.\n" +
                        "• نیازمند اینترنت: بررسی آنلاین قسمت‌های جدید منتشرشده.\n" +
                        "• نیازمند اینترنت + کلید شخصی API: اتصال به هوش مصنوعی خارجی Gemini (در صورت انتخاب حالت خارجی توسط شما).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Backup & Restore (JSON)
        item {
            GrandLineCard {
                Text("پشتیبان‌گیری و بازیابی (آفلاین JSON)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { exportBackupLauncher.launch("one_piece_journey_backup.json") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_backup_button")
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("خروجی پشتیبان")
                    }
                    OutlinedButton(
                        onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_restore_button")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("بازیابی فایل")
                    }
                }
            }
        }

        // About & Reset
        item {
            GrandLineCard {
                OutlinedButton(onClick = { showAboutDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("درباره برنامه")
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showResetConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPirate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بازنشانی کامل برنامه")
                }
            }
        }
    }

    if (showSpoilerWarning) {
        AlertDialog(
            onDismissRequest = { showSpoilerWarning = false },
            title = { Text("هشدار افشای داستان (اسپویل)") },
            text = { Text("با غیرفعال کردن محافظت از اسپویل، تمام شخصیت‌ها، جوایز، سلاح‌ها و صحنه‌های قسمت‌های آینده نمایش داده می‌شوند. مطمئنی؟") },
            confirmButton = {
                Button(onClick = {
                    onSetSpoilerProtection(false)
                    showSpoilerWarning = false
                }) { Text("بله، نمایش بده") }
            },
            dismissButton = { OutlinedButton(onClick = { showSpoilerWarning = false }) { Text("خیر، محفوظ بماند") } }
        )
    }

    if (pendingRestoreJson != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            title = { Text("تأیید بازیابی پشتیبان") },
            text = { Text("بازیابی فایل پشتیبان، پیشرفت فعلی و یادداشت‌ها را با داده‌های فایل جایگزین می‌کند. ادامه می‌دهی؟") },
            confirmButton = {
                Button(onClick = {
                    val data = pendingRestoreJson
                    pendingRestoreJson = null
                    if (data != null) onRestoreBackupJson(data)
                }) { Text("بله، بازیابی کن") }
            },
            dismissButton = { OutlinedButton(onClick = { pendingRestoreJson = null }) { Text("انصراف") } }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("بازنشانی کامل برنامه") },
            text = { Text("تمام سوابق تماشا، یادداشت‌ها، علاقه‌مندی‌ها و تقویم پاک می‌شوند و برنامه به حالت اولین اجرا برمی‌گردد. آیا مطمئن هستید؟") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPirate),
                    onClick = {
                        showResetConfirm = false
                        onResetApp()
                    }
                ) { Text("بله، پاک شود") }
            },
            dismissButton = { OutlinedButton(onClick = { showResetConfirm = false }) { Text("انصراف") } }
        )
    }

    if (showMetadataDialog) {
        var capText by remember { mutableStateOf(prefs.totalReleasedEpisodes.toString()) }
        var jsonText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMetadataDialog = false },
            title = { Text("به‌روزرسانی اطلاعات قسمت‌ها") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = capText,
                        onValueChange = { capText = it.filter { c -> c.isDigit() } },
                        label = { Text("تعداد کل قسمت‌های منتشرشده") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jsonText,
                        onValueChange = { jsonText = it },
                        label = { Text("JSON به‌روزرسانی قسمت‌ها (اختیاری)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cap = (capText.toIntOrNull() ?: prefs.totalReleasedEpisodes).coerceIn(1180, 2000)
                    onApplyMetadataUpdate(cap, jsonText.takeIf { it.isNotBlank() })
                    showMetadataDialog = false
                }) { Text("اعمال بدون حذف یادداشت‌ها") }
            },
            dismissButton = { OutlinedButton(onClick = { showMetadataDialog = false }) { Text("انصراف") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("One Piece Journey") },
            text = {
                Text(
                    "«ماجراجویی من در دنیای وان‌پیس»\n\nهمراه شخصی، تقویم شمسی هوشمند، ردیاب قسمت‌ها و فیلم‌ها، نقشه تعاملی گرند لاین و دانشنامه آفلاین بدون نیاز به اینترنت یا ثبت‌نام.\n\nنسخه ۱.۰"
                )
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("بستن") } }
        )
    }
}
