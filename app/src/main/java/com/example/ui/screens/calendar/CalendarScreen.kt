package com.example.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.LogClassification
import com.example.data.local.ViewingLogEntity
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.theme.AzureWave
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.SeafoamTeal
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.toPersianDigits

import com.example.ui.screens.bank.formatSignedPersian

@Composable
fun CalendarScreen(
    state: JourneyUiState,
    onSaveDayLog: (Long, Int, String) -> Unit,
    onTakeBankRestDay: (Long) -> Unit = {},
    onDeleteDayLog: (Long) -> Unit,
    onRecalculateEstimates: () -> Unit
) {
    val today = remember { JalaliCalendar.today() }
    val todayEpoch = remember { today.toEpochDay() }
    var displayedMonthStart by remember { mutableStateOf(JalaliDate(today.year, today.month, 1)) }
    var selectedEpochDay by remember { mutableLongStateOf(todayEpoch) }
    var showEditDialog by remember { mutableStateOf(false) }

    val logByDay = remember(state.viewingLogs) {
        state.viewingLogs.associateBy { it.epochDay }
    }
    val stats = state.stats

    val daysInMonth = JalaliCalendar.daysInMonth(displayedMonthStart.year, displayedMonthStart.month)
    val firstDayWeekday = displayedMonthStart.persianDayOfWeek() // 0 = Sat .. 6 = Fri

    val selectedLog = logByDay[selectedEpochDay]
    val selectedJalali = JalaliCalendar.fromEpochDay(selectedEpochDay)
    val confirmedTotalEpisodes = remember(state.viewingLogs) {
        state.viewingLogs.filter { it.classification == LogClassification.ACTUAL.name }.sumOf { it.episodesWatched }
    }
    val estimatedTotalEpisodes = remember(state.viewingLogs) {
        state.viewingLogs.filter { it.classification == LogClassification.ESTIMATED.name }.sumOf { it.episodesWatched }
    }
    val plannedTotalEpisodes = remember(state.viewingLogs) {
        state.viewingLogs.filter { it.classification == LogClassification.PLANNED.name }.sumOf { it.episodesWatched }
    }
    val completedTargetsCount = remember(state.viewingLogs) {
        state.viewingLogs.count {
            it.classification == LogClassification.ACTUAL.name &&
                it.targetEpisodes > 0 &&
                it.episodesWatched >= it.targetEpisodes
        }
    }
    val missedTargetsCount = remember(state.viewingLogs) {
        state.viewingLogs.count {
            it.classification == LogClassification.ACTUAL.name &&
                it.epochDay <= todayEpoch &&
                it.targetEpisodes > 0 &&
                it.episodesWatched < it.targetEpisodes
        }
    }
    val extraEpisodesCount = remember(state.viewingLogs) {
        state.viewingLogs
            .filter { it.classification == LogClassification.ACTUAL.name }
            .sumOf { (it.episodesWatched - it.targetEpisodes).coerceAtLeast(0) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header stats summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تقویم شمسی ماجراجویی",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (stats != null) {
                        val bankBalance = stats.episodeBank.currentBalance
                        Text(
                            text = "قطعی: ${toPersianDigits(stats.confirmedDaysCount)} روز (${toPersianDigits(confirmedTotalEpisodes)} قسمت) • تخمینی: ${toPersianDigits(stats.estimatedDaysCount)} روز (${toPersianDigits(estimatedTotalEpisodes)} ق)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "تراز ذخیره: ${formatSignedPersian(bankBalance)} قسمت • هدف: ${toPersianDigits(stats.dailyRoutineTarget)} ق • هدف کامل: ${toPersianDigits(completedTargetsCount)} • از دست رفته: ${toPersianDigits(missedTargetsCount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row {
                    OutlinedButton(
                        onClick = {
                            displayedMonthStart = JalaliDate(today.year, today.month, 1)
                            selectedEpochDay = todayEpoch
                        },
                        modifier = Modifier.testTag("calendar_today_button")
                    ) {
                        Text("امروز")
                    }
                    IconButton(onClick = onRecalculateEstimates) {
                        Icon(Icons.Default.Refresh, contentDescription = "بازمحاسبه تقویم")
                    }
                }
            }
        }

        // Year & Month Navigator + Calendar Grid
        item {
            GrandLineCard {
                // Year selector row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { displayedMonthStart = displayedMonthStart.plusYears(-1) },
                        modifier = Modifier.testTag("calendar_prev_year")
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "سال قبل")
                    }
                    Text(
                        text = "سال ${toPersianDigits(displayedMonthStart.year)}" +
                            if (JalaliCalendar.isJalaliLeapYear(displayedMonthStart.year)) " (کبیسه)" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = { displayedMonthStart = displayedMonthStart.plusYears(1) },
                        modifier = Modifier.testTag("calendar_next_year")
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "سال بعد")
                    }
                }

                // Month selector row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { displayedMonthStart = displayedMonthStart.plusMonths(-1) },
                        modifier = Modifier.testTag("calendar_prev_month")
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل")
                    }
                    Text(
                        text = "${displayedMonthStart.monthName()} ${toPersianDigits(displayedMonthStart.year)}",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.testTag("calendar_month_title")
                    )
                    IconButton(
                        onClick = { displayedMonthStart = displayedMonthStart.plusMonths(1) },
                        modifier = Modifier.testTag("calendar_next_month")
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد")
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    JalaliCalendar.weekdayShortNames.forEach { shortName ->
                        Text(
                            text = shortName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Calendar cells
                val totalCells = firstDayWeekday + daysInMonth
                val weeks = (0 until totalCells).chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { cellIndex ->
                                if (cellIndex < firstDayWeekday) {
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val dayNum = cellIndex - firstDayWeekday + 1
                                    val cellDate = JalaliDate(displayedMonthStart.year, displayedMonthStart.month, dayNum)
                                    val cellEpoch = cellDate.toEpochDay()
                                    val log = logByDay[cellEpoch]
                                    val isSelected = cellEpoch == selectedEpochDay
                                    val isToday = cellEpoch == todayEpoch

                                    val bankEntry = stats?.episodeBank?.entriesByEpochDay?.get(cellEpoch)
                                    val indicatorColor = when {
                                        log == null -> Color.Transparent
                                        log.classification == LogClassification.ESTIMATED.name -> SeafoamTeal
                                        log.classification == LogClassification.PLANNED.name -> AzureWave
                                        log.isBankRestDay -> AzureWave
                                        log.episodesWatched > log.targetEpisodes && log.episodesWatched > 0 -> BrightGold
                                        log.targetEpisodes > 0 && log.episodesWatched >= log.targetEpisodes -> EmeraldVictory
                                        log.targetEpisodes == 0 && log.episodesWatched == 0 -> EmeraldVictory
                                        log.episodesWatched > 0 -> WarmAmber
                                        else -> CrimsonPirate
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                                    log != null -> indicatorColor.copy(alpha = 0.14f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                                }
                                            )
                                            .border(
                                                width = if (isSelected || isToday) 1.5.dp else 0.5.dp,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> BrightGold
                                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { selectedEpochDay = cellEpoch }
                                            .testTag("calendar_cell_${cellDate.toIsoKey()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = toPersianDigits(dayNum),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (log != null) {
                                                val sub = when {
                                                    log.isBankRestDay -> "استراحت"
                                                    bankEntry != null && bankEntry.bankDelta != 0 ->
                                                        "${toPersianDigits(log.episodesWatched)} (${formatSignedPersian(bankEntry.bankDelta)})"
                                                    log.episodesWatched > 0 -> "${toPersianDigits(log.episodesWatched)}ق"
                                                    else -> "۰ق"
                                                }
                                                Text(
                                                    text = sub,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = indicatorColor,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            repeat(7 - week.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot("هدف کامل", EmeraldVictory)
                    LegendDot("قسمت اضافه", BrightGold)
                    LegendDot("ناقص", WarmAmber)
                    LegendDot("تخمینی", SeafoamTeal)
                    LegendDot("برنامه‌ریزی", AzureWave)
                }
            }
        }

        // Three-way separation transparency card
        item {
            GrandLineCard {
                Text("تفکیک داده‌های تقویم (منبع واحد حقیقت)", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• قطعی (تأییدشده توسط کاربر): ${toPersianDigits(confirmedTotalEpisodes)} قسمت\n" +
                        "• تخمینی (برآورد تاریخی و نه قطعی): ${toPersianDigits(estimatedTotalEpisodes)} قسمت\n" +
                        "• برنامه‌ریزی‌شده (روزهای آینده): ${toPersianDigits(plannedTotalEpisodes)} قسمت",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Selected Date Detail & Editor
        item {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedJalali.formatFull(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (selectedLog != null) {
                            val cls = runCatching { LogClassification.valueOf(selectedLog.classification) }
                                .getOrDefault(LogClassification.ACTUAL)
                            val badgeColor = when (cls) {
                                LogClassification.ACTUAL -> EmeraldVictory
                                LogClassification.ESTIMATED -> SeafoamTeal
                                LogClassification.PLANNED -> AzureWave
                            }
                            Spacer(Modifier.height(4.dp))
                            ClassificationBadge(text = cls.persianLabel, color = badgeColor)
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("calendar_edit_day_button")
                        ) {
                            Icon(
                                imageVector = if (selectedLog == null) Icons.Default.Add else Icons.Default.Edit,
                                contentDescription = "ثبت یا ویرایش روز"
                            )
                        }
                        if (selectedLog != null) {
                            IconButton(
                                onClick = { onDeleteDayLog(selectedEpochDay) },
                                modifier = Modifier.testTag("calendar_delete_day_button")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف رکورد")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (selectedLog == null) {
                    Text(
                        text = "برای این تاریخ هنوز گزارشی ثبت نشده است. با دکمه + می‌توانی تعداد قسمت‌های دیده‌شده را ثبت کنی.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val diff = selectedLog.episodesWatched - selectedLog.targetEpisodes
                    val bankEntry = stats?.episodeBank?.entriesByEpochDay?.get(selectedEpochDay)
                    Text(
                        text = "تعداد قسمت‌ها: ${toPersianDigits(selectedLog.episodesWatched)} (هدف روز: ${toPersianDigits(selectedLog.targetEpisodes)})",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (selectedLog.classification == LogClassification.ACTUAL.name) {
                        Spacer(Modifier.height(2.dp))
                        val statusText = when {
                            selectedLog.isBankRestDay ->
                                "روز استراحت با ذخیره • تغییر ذخیره: ${formatSignedPersian(diff)} قسمت"
                            selectedLog.targetEpisodes == 0 ->
                                if (diff > 0) "روز استراحت عادی • ${formatSignedPersian(diff)} قسمت به ذخیره اضافه شد"
                                else "روز استراحت عادی (بدون تغییر در ذخیره)"
                            diff > 0 ->
                                "هدف روزانه کامل شد + ${formatSignedPersian(diff)} قسمت به ذخیره اضافه شد"
                            diff == 0 ->
                                "هدف روزانه به طور کامل انجام شد (۰ تغییر ذخیره)"
                            else ->
                                "${toPersianDigits(-diff)} قسمت کمتر از هدف (${formatSignedPersian(diff)} تغییر ذخیره)"
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedLog.isBankRestDay) AzureWave else if (diff >= 0) EmeraldVictory else WarmAmber
                        )
                        if (bankEntry != null) {
                            Text(
                                text = "موجودی ذخیره پایان این روز: ${formatSignedPersian(bankEntry.cumulativeBankAfter)} قسمت",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (selectedLog.notes.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "یادداشت روزانه تقویم: ${selectedLog.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedLog.classification == LogClassification.ESTIMATED.name) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "توجه: این داده برآورد تخمینی از روال قبلی است و هرگز به عنوان تماشای قطعی نمایش داده نمی‌شود؛ با ویرایش می‌توانید آن را به رکورد قطعی تبدیل کنید.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeafoamTeal
                        )
                    } else if (selectedLog.classification == LogClassification.PLANNED.name) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "این روز در برنامه آینده شما قرار دارد. اگر تماشا کردید با ویرایش آن را ثبت قطعی کنید.",
                            style = MaterialTheme.typography.labelSmall,
                            color = AzureWave
                        )
                    }
                }
                if (selectedEpochDay == todayEpoch && stats?.episodeBank?.canTakeBankRestDay == true) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onTakeBankRestDay(todayEpoch) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("استفاده از روز استراحت با ذخیره برای امروز (-${toPersianDigits(stats.episodeBank.todayScheduledTarget)})")
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        DayLogEditorDialog(
            jalaliDate = selectedJalali,
            existing = selectedLog,
            onDismiss = { showEditDialog = false },
            onSave = { count, notes ->
                onSaveDayLog(selectedEpochDay, count, notes)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DayLogEditorDialog(
    jalaliDate: JalaliDate,
    existing: ViewingLogEntity?,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    var countText by remember { mutableStateOf((existing?.episodesWatched ?: 3).toString()) }
    var noteText by remember { mutableStateOf(if (existing?.classification == LogClassification.ACTUAL.name) existing.notes else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت تاریخچه — ${jalaliDate.formatShort()}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = countText,
                    onValueChange = { countText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("تعداد قسمت‌های تماشاشده (واقعی)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("یادداشت اختیاری") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val count = (countText.toIntOrNull() ?: 0).coerceIn(0, 50)
                onSave(count, noteText.trim())
            }) {
                Text("ذخیره به عنوان قطعی")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
