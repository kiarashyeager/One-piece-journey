package com.example.ui.screens.bank

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DailyBankEntry
import com.example.domain.JourneyCalculator
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.EmptyPirateState
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.components.TreasureChestGraphic
import com.example.ui.theme.AzureWave
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.SeafoamTeal
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EpisodeBankScreen(
    state: JourneyUiState,
    onTakeBankRestDay: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val stats = state.stats ?: return
    val bank = stats.episodeBank

    val balanceColor = when {
        bank.currentBalance > 0 -> EmeraldVictory
        bank.currentBalance < 0 -> CrimsonPirate
        else -> BrightGold
    }
    val signedBalanceText = formatSignedPersian(bank.currentBalance)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("episode_bank_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "قسمت‌های ذخیره (صندوق گنج)",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Hero Chest + Large Bold Signed Balance Card
        item {
            GoldAccentCard(borderColor = balanceColor.copy(alpha = 0.7f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TreasureChestGraphic(
                        bankBalance = bank.currentBalance,
                        reducedMotion = state.preferences.reducedMotionEnabled,
                        size = 88.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "موجودی فعلی قسمت‌های ذخیره",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$signedBalanceText قسمت",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = balanceColor,
                            modifier = Modifier.testTag("bank_balance_text")
                        )
                        Text(
                            text = "قسمت‌های بیشتر از هدف روزانه به ذخیره اضافه و روزهای کمتر از ذخیره کم می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    color = balanceColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bank.motivationalMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (bank.bankExceedsRemainingNote != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = AzureWave.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AzureWave.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = AzureWave, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = bank.bankExceedsRemainingNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Bank-Funded Rest Day Card
        item {
            GrandLineCard(
                borderColor = if (bank.canTakeBankRestDay) EmeraldVictory.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Hotel, contentDescription = null, tint = BrightGold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "روز استراحت با ذخیره",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bank.bankRestDayRecommendation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTakeBankRestDay,
                        enabled = bank.canTakeBankRestDay,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("bank_rest_day_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Text(
                            text = if (bank.bankRestDayTakenToday) {
                                "امروز استراحت ذخیره ثبت شده"
                            } else {
                                "استراحت امروز با ذخیره (-${toPersianDigits(bank.todayScheduledTarget)})"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Text("تقویم")
                    }
                }
            }
        }

        // 6 Summary Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BankMetricTile(
                        title = "کل اضافه کسب‌شده",
                        value = "+${toPersianDigits(bank.totalExtraEarned)} قسمت",
                        color = EmeraldVictory,
                        modifier = Modifier.weight(1f)
                    )
                    BankMetricTile(
                        title = "ذخیره مصرف‌شده",
                        value = "${toPersianDigits(bank.totalSavedUsed)} قسمت",
                        color = AzureWave,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BankMetricTile(
                        title = "بدهی فعلی",
                        value = "${toPersianDigits(bank.currentDeficit)} قسمت",
                        color = if (bank.currentDeficit > 0) CrimsonPirate else EmeraldVictory,
                        modifier = Modifier.weight(1f)
                    )
                    BankMetricTile(
                        title = "اوج ذخیره مثبت",
                        value = "+${toPersianDigits(bank.highestPositiveBank)} قسمت",
                        color = BrightGold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val daysSigned = String.format(Locale.US, "%.1f", abs(bank.daysAheadOrBehind))
                    val daysLabel = when {
                        bank.currentBalance > 0 -> "${toPersianDigits(daysSigned)} روز جلوتر"
                        bank.currentBalance < 0 -> "${toPersianDigits(daysSigned)} روز عقب‌تر"
                        else -> "دقیقاً روی برنامه"
                    }
                    BankMetricTile(
                        title = "موقعیت زمانی برنامه",
                        value = daysLabel,
                        color = balanceColor,
                        modifier = Modifier.weight(1f)
                    )
                    BankMetricTile(
                        title = "نقطه عطف بعدی",
                        value = "+${toPersianDigits(bank.nextMilestoneTarget)} قسمت",
                        color = TreasureGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 10-Episode Milestone Progress & Badges
        item {
            val celebratedSet = JourneyCalculator.parseCelebratedMilestones(state.preferences.celebratedBankMilestonesCsv)
            val currentFloor = (bank.currentBalance.coerceAtLeast(0) / 10) * 10
            val progressIntoTier = ((bank.currentBalance.coerceAtLeast(0) - currentFloor) / 10f).coerceIn(0f, 1f)

            GrandLineCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BrightGold)
                    Spacer(Modifier.width(8.dp))
                    Text("نقاط عطف ۱۰ قسمتی ذخیره", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                AnimatedTreasureProgressBar(progress = progressIntoTier, heightDp = 10)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "هدف بعدی جشن: +${toPersianDigits(bank.nextMilestoneTarget)} قسمت (باقی‌مانده: ${toPersianDigits((bank.nextMilestoneTarget - bank.currentBalance.coerceAtLeast(0)).coerceAtLeast(0))} قسمت)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                val badgesToShow = ((bank.achievedMilestones + bank.nextMilestoneTarget).distinct().sorted()).ifEmpty { listOf(10, 20, 30) }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    badgesToShow.forEach { milestone ->
                        val reached = milestone in bank.achievedMilestones || milestone in celebratedSet
                        ClassificationBadge(
                            text = if (reached) "🏆 +${toPersianDigits(milestone)} فتح شد" else "🔒 +${toPersianDigits(milestone)}",
                            color = if (reached) BrightGold else SeafoamTeal
                        )
                    }
                }
            }
        }

        // Cumulative Bank Chart
        item {
            GrandLineCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("نمودار روند ذخیره قسمت‌ها", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))
                val chartEntries = bank.historySeries.takeLast(14)
                if (chartEntries.isEmpty()) {
                    Text(
                        text = "هنوز روز تأییدشده‌ای برای رسم نمودار ذخیره ثبت نشده است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val maxAbs = (chartEntries.maxOfOrNull { abs(it.cumulativeBankAfter) } ?: 1).coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val zeroY = size.height / 2f
                        drawLine(
                            color = TreasureGold.copy(alpha = 0.5f),
                            start = Offset(0f, zeroY),
                            end = Offset(size.width, zeroY),
                            strokeWidth = 2f
                        )
                        val slot = size.width / chartEntries.size
                        val barW = (slot * 0.56f).coerceAtMost(44f)
                        chartEntries.forEachIndexed { idx, entry ->
                            val value = entry.cumulativeBankAfter
                            val ratio = abs(value).toFloat() / maxAbs.toFloat()
                            val barH = ((size.height / 2f) - 12f) * ratio
                            val left = idx * slot + (slot - barW) / 2f
                            if (value >= 0) {
                                drawRoundRect(
                                    color = if (value >= 10) BrightGold else EmeraldVictory,
                                    topLeft = Offset(left, zeroY - barH.coerceAtLeast(5f)),
                                    size = Size(barW, barH.coerceAtLeast(5f)),
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                            } else {
                                drawRoundRect(
                                    color = CrimsonPirate,
                                    topLeft = Offset(left, zeroY),
                                    size = Size(barW, barH.coerceAtLeast(5f)),
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "ستون‌های بالا: ذخیره مثبت (سبز/طلایی) • ستون‌های پایین: بدهی منفی (قرمز)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Daily Bank Ledger Header
        item {
            Text(
                text = "دفترچه تغییرات روزانه ذخیره (${toPersianDigits(bank.historySeries.size)} روز)",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (bank.historySeries.isEmpty()) {
            item {
                EmptyPirateState(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    title = "هنوز تاریخچه ذخیره‌ای ثبت نشده",
                    tip = "وقتی تماشای روزانه را در خانه یا تقویم ثبت کنی، تغییرات دقیق ذخیره اینجا نمایش داده می‌شوند."
                )
            }
        } else {
            items(bank.historySeries.reversed(), key = { it.epochDay }) { entry ->
                DailyBankLedgerItem(entry)
            }
        }
    }
}

@Composable
private fun BankMetricTile(
    title: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    GrandLineCard(modifier = modifier, borderColor = color.copy(alpha = 0.45f)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun DailyBankLedgerItem(entry: DailyBankEntry) {
    val deltaColor = when {
        entry.bankDelta > 0 -> EmeraldVictory
        entry.bankDelta < 0 -> CrimsonPirate
        else -> BrightGold
    }
    val dateLabel = runCatching { JalaliCalendar.fromEpochDay(entry.epochDay).formatFull() }
        .getOrDefault(entry.jalaliDateStr)

    GrandLineCard(borderColor = deltaColor.copy(alpha = 0.35f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dateLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                val detail = when {
                    entry.isBankRestDay -> "روز استراحت با ذخیره • هدف ذخیره: ${toPersianDigits(entry.targetEpisodes)}"
                    entry.isRegularRestDay -> "روز استراحت عادی برنامه • تماشا: ${toPersianDigits(entry.episodesWatched)}"
                    else -> "تماشا: ${toPersianDigits(entry.episodesWatched)} • هدف روز: ${toPersianDigits(entry.targetEpisodes)}"
                }
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                ClassificationBadge(
                    text = "${formatSignedPersian(entry.bankDelta)} تغییر",
                    color = deltaColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "موجودی: ${formatSignedPersian(entry.cumulativeBankAfter)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (entry.cumulativeBankAfter >= 0) EmeraldVictory else CrimsonPirate
                )
            }
        }
    }
}

fun formatSignedPersian(value: Int): String {
    return when {
        value > 0 -> "+${toPersianDigits(value)}"
        value < 0 -> "-${toPersianDigits(-value)}"
        else -> "۰"
    }
}
