package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.components.OnePieceWordmark
import com.example.ui.components.SectionHeader
import com.example.ui.components.StrawHatSkullLogo
import com.example.ui.components.TreasureChestGraphic
import com.example.ui.screens.bank.formatSignedPersian
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.JalaliCalendar
import com.example.util.formatBerries
import com.example.util.formatPercent
import com.example.util.toPersianDigits

@Composable
fun HomeDashboardScreen(
    state: JourneyUiState,
    pendingMilestoneCelebration: Int? = null,
    onDismissMilestoneCelebration: () -> Unit = {},
    onLogToday: (Int) -> Unit,
    onTakeBankRestDay: () -> Unit = {},
    onOpenEpisode: (Int) -> Unit,
    onOpenEpisodeBank: () -> Unit = {},
    onOpenEpisodeNotes: () -> Unit = {},
    onOpenNotesHub: () -> Unit,
    onOpenRoutines: () -> Unit,
    onOpenLogPose: () -> Unit,
    onOpenShip: () -> Unit,
    onOpenBountyStats: () -> Unit,
    onOpenAiAssistant: () -> Unit = {},
    onOpenQuiz: () -> Unit = {}
) {
    val stats = state.stats ?: return
    val bank = stats.episodeBank
    var pendingTodayCount by remember(stats.todayWatched) {
        mutableIntStateOf(if (stats.todayWatched > 0) stats.todayWatched else stats.todayTarget.coerceAtLeast(1))
    }

    val motivationalMessages = listOf(
        "کاپیتان، ماجراجویی تو در گرند لاین ادامه دارد!",
        "هر قسمت یک قدم نزدیک‌تر به گنج افسانه‌ای وان‌پیس!",
        "رؤیاهای دزدان دریایی هیچ‌وقت پایان نمی‌یابند — بادبان‌ها را بکش!",
        "امروز هم مسیر لاگ‌پوز را به سمت جزیره بعدی دنبال کن!"
    )
    val todayMotivation = motivationalMessages[(JalaliCalendar.today().day) % motivationalMessages.size]
    val recentWatched = state.episodes.filter { it.isWatched }.sortedByDescending { it.episodeNumber }.take(6)
    val recentNotedEpisodes = remember(state.episodes) {
        state.episodes.filter { it.personalNote.isNotBlank() }
            .sortedWith(compareByDescending<com.example.data.local.EpisodeEntity> { it.noteUpdatedAt }.thenByDescending { it.episodeNumber })
            .take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Separated Brand Identity Header: Primary Straw Hat Skull Logo + Exact ONE PIECE Wordmark
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StrawHatSkullLogo(size = 58.dp)
                    Spacer(Modifier.width(12.dp))
                    OnePieceWordmark(
                        showSubtitle = true,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Prominent Signed Episode Bank Card IMMEDIATELY below the ONE PIECE Wordmark
                val bankColor = when {
                    bank.currentBalance > 0 -> EmeraldVictory
                    bank.currentBalance < 0 -> CrimsonPirate
                    else -> BrightGold
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEpisodeBank() }
                        .testTag("home_episode_bank_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = DeepNavy.copy(alpha = 0.92f),
                    border = BorderStroke(2.dp, bankColor.copy(alpha = 0.8f)),
                    shadowElevation = 6.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                TreasureChestGraphic(
                                    bankBalance = bank.currentBalance,
                                    reducedMotion = state.preferences.reducedMotionEnabled,
                                    size = 58.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "قسمت‌های ذخیره",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ParchmentCream,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "تراز تماشای اضافه یا عقب‌ماندگی برنامه",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ParchmentCream.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formatSignedPersian(bank.currentBalance),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = bankColor,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .widthIn(min = 36.dp)
                                        .testTag("home_episode_bank_balance")
                                )
                                Text(
                                    text = "قسمت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentCream.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = bank.motivationalMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentCream.copy(alpha = 0.92f)
                        )
                        if (bank.canTakeBankRestDay) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onTakeBankRestDay,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_take_bank_rest_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrightGold,
                                    contentColor = DeepNavy
                                )
                            ) {
                                Text(
                                    text = "استفاده از ۱ روز استراحت با ذخیره (-${toPersianDigits(bank.todayScheduledTarget)} قسمت)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // One-Time 10-Episode Milestone Celebration Card
        if (pendingMilestoneCelebration != null) {
            item {
                GoldAccentCard(borderColor = BrightGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BrightGold, modifier = Modifier.size(34.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🎉 تبریک کاپیتان! نقطه عطف +${toPersianDigits(pendingMilestoneCelebration)} قسمت ذخیره",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BrightGold
                            )
                            Text(
                                text = "صندوق گنجت به +${toPersianDigits(pendingMilestoneCelebration)} قسمت ذخیره رسید؛ حالا انعطاف فوق‌العاده‌ای در ادامه سفر داری!",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = onDismissMilestoneCelebration) {
                            Text("باشه")
                        }
                    }
                }
            }
        }

        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_pirate_ship),
                    contentDescription = "کشتی در گرند لاین",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepNavy.copy(alpha = 0.45f),
                                    DeepNavy.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = BrightGold.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, BrightGold)
                        ) {
                            Text(
                                text = stats.pirateRank.persianTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = formatBerries(stats.totalBerries),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFFE082)
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = todayMotivation,
                        style = MaterialTheme.typography.titleLarge,
                        color = ParchmentCream
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "موقعیت فعلی: ${stats.currentIsland?.persianName ?: "دهکده فوشا"} • آرک ${stats.currentArc?.persianName ?: "طلوع ماجراجویی"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentCream.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(12.dp))
                    AnimatedTreasureProgressBar(progress = stats.completionPercent / 100f, heightDp = 12)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${toPersianDigits(stats.watchedEpisodes)} از ${toPersianDigits(stats.totalReleasedEpisodes)} قسمت",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold
                        )
                        Text(
                            text = formatPercent(stats.completionPercent),
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentCream
                        )
                    }
                }
            }
        }

        // Quick Next Episode + Notes Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenEpisode(stats.nextEpisodeNumber) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("home_next_episode_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightGold,
                        contentColor = DeepNavy
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "قسمت بعدی (${toPersianDigits(stats.nextEpisodeNumber)})",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenEpisodeNotes,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("home_notes_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.NoteAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("یادداشت قسمت‌ها")
                }
            }
        }

        // Daily Viewing & Smart Compensation Card
        item {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ثبت تماشای امروز",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "هدف روتین: ${toPersianDigits(stats.dailyRoutineTarget)} قسمت در روز",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "امروز: ${toPersianDigits(stats.todayWatched)} / ${toPersianDigits(stats.todayTarget)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stats.dailyCompensationMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (stats.todayWatched >= stats.todayTarget) EmeraldVictory else WarmAmber,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (pendingTodayCount > 0) pendingTodayCount-- },
                            modifier = Modifier.testTag("home_daily_minus")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "کاهش")
                        }
                        Text(
                            text = "${toPersianDigits(pendingTodayCount)} قسمت",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        IconButton(
                            onClick = { if (pendingTodayCount < 30) pendingTodayCount++ },
                            modifier = Modifier.testTag("home_daily_plus")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "افزایش")
                        }
                    }

                    Button(
                        onClick = { onLogToday(pendingTodayCount) },
                        modifier = Modifier.testTag("home_log_today_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ثبت گزارش امروز")
                    }
                }

                if (stats.extraEpisodesBank > 0 || stats.missedEpisodesDebt > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ذخیره قسمت اضافه: ${toPersianDigits(stats.extraEpisodesBank)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldVictory
                        )
                        Text(
                            text = "عقب‌ماندگی جبرانی: ${toPersianDigits(stats.missedEpisodesDebt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmAmber
                        )
                    }
                }
            }
        }

        // Core Metrics Grid (2x3)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        title = "قسمت فعلی / دیده‌شده",
                        value = "${toPersianDigits(stats.currentEpisodeNumber)} / ${toPersianDigits(stats.watchedEpisodes)}",
                        subtitle = "باقی‌مانده: ${toPersianDigits(stats.remainingEpisodes)} قسمت",
                        icon = Icons.Default.Sailing,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "فیلم‌های سینمایی",
                        value = "${toPersianDigits(stats.watchedTheatricalMovies)} از ${toPersianDigits(stats.totalTheatricalMovies)}",
                        subtitle = "باقی‌مانده: ${toPersianDigits(stats.remainingTheatricalMovies)} فیلم",
                        icon = Icons.Default.Movie,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        title = "زنجیره پیوسته (استریک)",
                        value = "${toPersianDigits(stats.currentStreak)} روز",
                        subtitle = "بهترین رکورد: ${toPersianDigits(stats.longestStreak)} روز",
                        icon = Icons.Default.LocalFireDepartment,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "اتمام تخمینی",
                        value = if (stats.remainingEpisodes == 0) "تکمیل‌شده!" else "${toPersianDigits(stats.remainingDays)} روز دیگر",
                        subtitle = stats.estimatedCompletionDate?.formatShort() ?: "-",
                        icon = Icons.Default.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Module Shortcuts (Log Pose, Ship, Routines, Bounty)
        item {
            SectionHeader(title = "ابزارهای ناوبری کاپیتان", icon = Icons.Default.Explore)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickShortcutCard(
                    title = "لاگ‌پوز",
                    subtitle = stats.nextIsland?.persianName ?: "مقصد نهایی",
                    icon = Icons.Default.Explore,
                    onClick = onOpenLogPose,
                    modifier = Modifier.weight(1f)
                )
                QuickShortcutCard(
                    title = "کشتی شخصی",
                    subtitle = stats.shipTier.persianName,
                    icon = Icons.Default.Sailing,
                    onClick = onOpenShip,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickShortcutCard(
                    title = "روتین روزانه",
                    subtitle = "${toPersianDigits(stats.dailyRoutineTarget)} قسمت/روز",
                    icon = Icons.Default.Schedule,
                    onClick = onOpenRoutines,
                    modifier = Modifier.weight(1f)
                )
                QuickShortcutCard(
                    title = "جایزه و آمار",
                    subtitle = stats.pirateRank.persianTitle,
                    icon = Icons.Default.WorkspacePremium,
                    onClick = onOpenBountyStats,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickShortcutCard(
                    title = "قسمت‌های ذخیره",
                    subtitle = "${formatSignedPersian(bank.currentBalance)} قسمت • نمودار و دفترچه",
                    icon = Icons.Default.Savings,
                    onClick = onOpenEpisodeBank,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_bank_shortcut")
                )
                QuickShortcutCard(
                    title = "دفترچه یادداشت کل",
                    subtitle = "${toPersianDigits(recentNotedEpisodes.size)} یادداشت قسمت فعال",
                    icon = Icons.Default.Bookmark,
                    onClick = onOpenNotesHub,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickShortcutCard(
                    title = "دستیار هوشمند وان‌پیس",
                    subtitle = "تحلیل سفر و اجرای دستورات",
                    icon = Icons.Default.AutoAwesome,
                    onClick = onOpenAiAssistant,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_ai_assistant_button")
                )
                QuickShortcutCard(
                    title = "پرسش و پاسخ اوتاکو",
                    subtitle = "${toPersianDigits(state.quizzes.count { it.score != null })} آزمون تکمیل‌شده",
                    icon = Icons.Default.Quiz,
                    onClick = onOpenQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quiz_button")
                )
            }
        }

        // Recent Personal Episode Notes Preview
        if (recentNotedEpisodes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "آخرین یادداشت‌های قسمت‌ها",
                    subtitle = "ضربه‌زدن برای مشاهده یا ویرایش در قسمت مربوطه"
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentNotedEpisodes, key = { it.episodeNumber }) { ep ->
                        Surface(
                            modifier = Modifier
                                .width(210.dp)
                                .clickable { onOpenEpisode(ep.episodeNumber) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "قسمت ${toPersianDigits(ep.episodeNumber)}: ${ep.persianTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = ep.personalNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recently Watched Episodes
        item {
            SectionHeader(
                title = "قسمت‌های اخیراً تماشاشده",
                subtitle = if (recentWatched.isEmpty()) "هنوز قسمتی تیک نخورده است" else null
            )
            if (recentWatched.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentWatched, key = { it.episodeNumber }) { ep ->
                        Surface(
                            modifier = Modifier
                                .width(170.dp)
                                .clickable { onOpenEpisode(ep.episodeNumber) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "قسمت ${toPersianDigits(ep.episodeNumber)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = ep.persianTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    GrandLineCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = OceanBlue.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}
