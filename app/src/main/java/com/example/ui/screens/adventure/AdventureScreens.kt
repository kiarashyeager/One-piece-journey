package com.example.ui.screens.adventure

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.JourneyCalculator
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.components.SpoilerLockedCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SeafoamTeal
import com.example.ui.theme.TreasureGold
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.ALL_WEEKDAYS_MASK
import com.example.util.JalaliCalendar
import com.example.util.formatPercent
import com.example.util.formatWeekdaysMask
import com.example.util.toPersianDigits
import com.example.util.toggleWeekdayMask
import com.example.util.weekdayMaskContains

@Composable
fun StoryArcsScreen(
    state: JourneyUiState,
    onToggleArcFavorite: (String, Boolean) -> Unit,
    onOpenEpisode: (Int) -> Unit
) {
    val spoilerMax = state.effectiveSpoilerMaxEpisode
    val epMap = remember(state.episodes) { state.episodes.associateBy { it.episodeNumber } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("ردیاب آرک‌های داستانی", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("پیشرفت هر آرک به صورت خودکار با تماشای قسمت‌ها تکمیل می‌شود.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(state.arcs, key = { it.id }) { arc ->
            val unlocked = spoilerMax >= arc.unlockEpisode
            val arcEpisodes = (arc.startEpisode..arc.endEpisode).mapNotNull { epMap[it] }
            val watchedInArc = arcEpisodes.count { it.isWatched }
            val totalInArc = arcEpisodes.size.coerceAtLeast(arc.totalEpisodes)
            val completed = totalInArc > 0 && watchedInArc >= totalInArc
            val pct = if (totalInArc > 0) (watchedInArc * 100f) / totalInArc else 0f

            if (!unlocked) {
                SpoilerLockedCard(
                    title = "آرک داستانی قفل‌شده #${toPersianDigits(arc.orderIndex)}",
                    unlockEpisode = arc.unlockEpisode
                )
            } else {
                GrandLineCard(
                    modifier = Modifier.clickable { onOpenEpisode(arc.startEpisode) },
                    borderColor = if (completed) EmeraldVictory else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(arc.persianName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${arc.englishName} • ${arc.sagaName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (completed) {
                                ClassificationBadge("تکمیل‌شده", EmeraldVictory)
                            }
                            IconButton(onClick = { onToggleArcFavorite(arc.id, !arc.isFavorite) }) {
                                Icon(
                                    imageVector = if (arc.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "علاقه‌مندی",
                                    tint = if (arc.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(arc.summary, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    AnimatedTreasureProgressBar(progress = pct / 100f, heightDp = 10)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "قسمت‌های ${toPersianDigits(arc.startEpisode)} تا ${toPersianDigits(arc.endEpisode)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${toPersianDigits(watchedInArc)} / ${toPersianDigits(totalInArc)} (${formatPercent(pct)})",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutinesScreen(
    state: JourneyUiState,
    onSaveRoutine: (Int, Int) -> Unit
) {
    val prefs = state.preferences
    val stats = state.stats
    var selectedTarget by remember(prefs.dailyRoutineTarget) { mutableIntStateOf(prefs.dailyRoutineTarget) }
    var selectedMask by remember(prefs.futureViewingDaysMask) { mutableIntStateOf(prefs.futureViewingDaysMask) }

    val remaining = stats?.remainingEpisodes ?: 0
    val (estDate, remDays) = remember(remaining, selectedTarget, selectedMask, stats?.todayWatched) {
        JourneyCalculator.estimateCompletionDate(
            remainingEpisodes = remaining,
            dailyTarget = selectedTarget,
            viewingDaysMask = selectedMask,
            todayEpochDay = JalaliCalendar.todayEpochDay(),
            todayWatched = stats?.todayWatched ?: 0,
            todayTarget = selectedTarget
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("روتین‌های تماشای روزانه", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("از ۱ تا ۱۰ قسمت در روز انتخاب کن و روزهای استراحتت را مشخص کن.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            GoldAccentCard {
                Text("پیش‌نمایش برنامه انتخابی", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text("هدف روزانه: ${toPersianDigits(selectedTarget)} قسمت در روز", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text("قسمت‌های باقی‌مانده: ${toPersianDigits(remaining)} قسمت", style = MaterialTheme.typography.bodySmall)
                Text("روزهای تماشا: ${formatWeekdaysMask(selectedMask)}", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = if (remaining == 0) "تمام قسمت‌های منتشرشده را دیده‌ای!" else "زمان تخمینی اتمام: ${estDate?.formatFull() ?: "-"} (${toPersianDigits(remDays)} روز آینده)",
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldVictory
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveRoutine(selectedTarget, if (selectedMask == 0) ALL_WEEKDAYS_MASK else selectedMask)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ذخیره و به‌روزرسانی تقویم")
                }
            }
        }

        item {
            GrandLineCard {
                Text("روزهای تماشا و روزهای استراحت", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JalaliCalendar.weekdayNames.forEachIndexed { idx, name ->
                        FilterChip(
                            selected = weekdayMaskContains(selectedMask, idx),
                            onClick = { selectedMask = toggleWeekdayMask(selectedMask, idx) },
                            label = { Text(name) }
                        )
                    }
                }
            }
        }

        item {
            Text("انتخاب روتین روزانه (۱ تا ۱۰ قسمت)", style = MaterialTheme.typography.titleMedium)
        }

        items((1..10).toList()) { count ->
            val isSelected = selectedTarget == count
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTarget = count },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${toPersianDigits(count)} قسمت در روز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val desc = when (count) {
                            1 -> "ریتم آرام و پیوسته بدون فشار"
                            in 2..3 -> "تعادل عالی برای تماشای روزانه"
                            in 4..6 -> "پیشروی سریع در گرند لاین"
                            else -> "حالت ماراتن کاپیتان‌های حرفه‌ای!"
                        }
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "انتخاب‌شده", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun LogPoseScreen(state: JourneyUiState) {
    val stats = state.stats ?: return
    val needleAngle by animateFloatAsState(
        targetValue = 360f * stats.logPoseProgress,
        animationSpec = tween(durationMillis = 900),
        label = "logPoseNeedle"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("قطب‌نمای لاگ‌پوز", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("سوزن لاگ‌پوز همیشه قفل‌شده بر جزیره بعدی در مسیر ماجراجویی توست.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Animated Compass Visual
        item {
            GoldAccentCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2.2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(OceanBlue.copy(alpha = 0.35f), DeepNavy.copy(alpha = 0.9f))
                            ),
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = BrightGold,
                            radius = radius,
                            center = center,
                            style = Stroke(width = 8f)
                        )
                        drawCircle(
                            color = SeafoamTeal.copy(alpha = 0.5f),
                            radius = radius * 0.78f,
                            center = center,
                            style = Stroke(width = 2.5f)
                        )

                        // Progress arc
                        drawArc(
                            color = BrightGold,
                            startAngle = -90f,
                            sweepAngle = 360f * stats.logPoseProgress,
                            useCenter = false,
                            style = Stroke(width = 10f)
                        )

                        // Compass Needle
                        rotate(degrees = needleAngle, pivot = center) {
                            val northPath = Path().apply {
                                moveTo(center.x, center.y - radius * 0.72f)
                                lineTo(center.x - 14f, center.y)
                                lineTo(center.x + 14f, center.y)
                                close()
                            }
                            drawPath(northPath, color = CrimsonPirate)

                            val southPath = Path().apply {
                                moveTo(center.x, center.y + radius * 0.72f)
                                lineTo(center.x - 14f, center.y)
                                lineTo(center.x + 14f, center.y)
                                close()
                            }
                            drawPath(southPath, color = Color(0xFFE0E0E0))
                        }

                        drawCircle(color = BrightGold, radius = 12f, center = center)
                    }
                }

                Spacer(Modifier.height(8.dp))
                AnimatedTreasureProgressBar(progress = stats.logPoseProgress, heightDp = 12)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "پیشرفت به سوی جزیره بعدی: ${formatPercent(stats.logPoseProgress * 100f)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            GrandLineCard {
                Text("مختصات سفر کنونی", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("آرک فعلی: ${stats.currentArc?.persianName ?: "-"}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text("جزیره فعلی: ${stats.currentIsland?.persianName ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                if (stats.nextIsland != null) {
                    val spoilerSafeNextName = if (state.preferences.spoilerProtectionEnabled) {
                        "جزیره بعدی در مسیر (بازگشایی در قسمت ${toPersianDigits(stats.nextIsland.unlockEpisode)})"
                    } else {
                        stats.nextIsland.persianName
                    }
                    Text("مقصد بعدی: $spoilerSafeNextName", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                    Text(
                        text = "فاصله تا رسیدن به جزیره بعدی: ${toPersianDigits(stats.episodesToNextIsland)} قسمت",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text("به آخرین جزیره ثبت‌شده رسیده‌ای کاپیتان!", style = MaterialTheme.typography.titleSmall, color = EmeraldVictory)
                }
            }
        }
    }
}

@Composable
fun PersonalShipScreen(state: JourneyUiState) {
    val stats = state.stats ?: return
    val currentTier = stats.shipTier

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("کشتی شخصی کاپیتان", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("با تماشای قسمت‌ها، کشتی تو از قایق کوچک به پرچم‌دار گرند لاین ارتقا می‌یابد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            GoldAccentCard {
                Image(
                    painter = painterResource(id = R.drawable.img_pirate_ship),
                    contentDescription = currentTier.persianName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(currentTier.persianName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(currentTier.subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                    ClassificationBadge("سطح ${toPersianDigits(currentTier.level)}", BrightGold)
                }
                Spacer(Modifier.height(10.dp))
                Text("بخش‌های بازشده کشتی:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                currentTier.unlockedSections.forEach { sec ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldVictory, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(sec, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Text("مسیر ارتقای کشتی‌ها", style = MaterialTheme.typography.titleMedium)
        }

        items(JourneyCalculator.shipTiers, key = { it.level }) { tier ->
            val unlocked = stats.watchedEpisodes >= tier.minEpisodes
            GrandLineCard(
                borderColor = if (tier.level == currentTier.level) BrightGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) BrightGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Default.Sailing else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (unlocked) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("سطح ${toPersianDigits(tier.level)}: ${tier.persianName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("شرط بازگشایی: ${toPersianDigits(tier.minEpisodes)} قسمت تماشاشده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (tier.level == currentTier.level) {
                        ClassificationBadge("کشتی فعلی", EmeraldVictory)
                    }
                }
            }
        }
    }
}
