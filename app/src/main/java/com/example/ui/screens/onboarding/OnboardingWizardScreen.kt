package com.example.ui.screens.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.MovieCategory
import com.example.data.local.MovieEntity
import com.example.data.local.UserPreferences
import com.example.data.repository.HistoricalRecordInput
import com.example.data.repository.OnboardingInput
import com.example.domain.JourneyCalculator
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.TreasureGold
import com.example.util.ALL_WEEKDAYS_MASK
import com.example.util.JalaliCalendar
import com.example.util.formatWeekdaysMask
import com.example.util.toPersianDigits
import com.example.util.toggleWeekdayMask
import com.example.util.weekdayMaskContains

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialPrefs: UserPreferences,
    movies: List<MovieEntity> = emptyList(),
    isEditingExisting: Boolean,
    onCancelEdit: () -> Unit,
    onConfirmSetup: (OnboardingInput) -> Unit
) {
    // Steps 1..9 = Questions 1..9 (Step 9 = Watched Movies), Step 10 = Final Summary
    var currentStep by remember { mutableIntStateOf(1) }

    // Q1 state
    var episodeText by remember { mutableStateOf(initialPrefs.startingEpisode.toString()) }
    var fullyWatched by remember { mutableStateOf(initialPrefs.startingEpisodeFullyWatched) }

    // Q2 state
    var startDateEpochDay by remember { mutableLongStateOf(initialPrefs.startDateEpochDay) }
    var startDateEstimated by remember { mutableStateOf(initialPrefs.startDateEstimated) }
    var showStartDatePicker by remember { mutableStateOf(false) }

    // Q3 state (0 = variable, 1..10 = fixed, >10 = custom)
    var prevRoutine by remember { mutableIntStateOf(initialPrefs.previousRoutineEpisodes) }
    var customPrevRoutineText by remember { mutableStateOf("") }

    // Q4 state
    var prevDaysMask by remember { mutableIntStateOf(initialPrefs.previousViewingDaysMask) }

    // Q5 state (0 = all remembered, 1 = some, 2 = none)
    var memoryLevel by remember { mutableIntStateOf(initialPrefs.historyMemoryLevel) }
    val historicalRecords = remember { mutableStateListOf<HistoricalRecordInput>() }
    var showRecordDialog by remember { mutableStateOf(false) }
    var editingRecordIndex by remember { mutableIntStateOf(-1) }

    // Q6 state
    var futureDaysMask by remember { mutableIntStateOf(initialPrefs.futureViewingDaysMask) }

    // Q7 state
    var newDailyRoutine by remember { mutableIntStateOf(initialPrefs.dailyRoutineTarget.coerceIn(1, 10)) }

    // Q8 state
    var reminderEnabled by remember { mutableStateOf(initialPrefs.reminderEnabled) }
    var reminderHour by remember { mutableIntStateOf(initialPrefs.reminderHour) }
    var reminderMinute by remember { mutableIntStateOf(initialPrefs.reminderMinute) }

    // Q9 state (Watched Movies selection)
    val selectedMovieIds = remember(movies) {
        mutableStateListOf<String>().apply {
            addAll(movies.filter { it.isWatched }.map { it.id })
        }
    }
    var movieSelectionDeferred by remember { mutableStateOf(false) }
    var movieSearchQuery by remember { mutableStateOf("") }
    var selectedMovieTab by remember { mutableIntStateOf(0) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        reminderEnabled = granted
    }

    BackHandler(enabled = currentStep > 1 || isEditingExisting) {
        if (currentStep > 1) {
            currentStep--
        } else if (isEditingExisting) {
            onCancelEdit()
        }
    }

    val maxEp = initialPrefs.totalReleasedEpisodes
    val parsedEpisode = episodeText.toIntOrNull()?.coerceIn(0, maxEp) ?: 0
    val effectiveWatched = if (parsedEpisode <= 0) 0 else if (fullyWatched) parsedEpisode else (parsedEpisode - 1).coerceAtLeast(0)
    val remainingEpisodes = (maxEp - effectiveWatched).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        OceanBlue.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header + progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentStep <= 9) {
                        "پرسش ${toPersianDigits(currentStep)} از ${toPersianDigits(9)}"
                    } else {
                        "خلاصه نهایی ماجراجویی"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isEditingExisting) {
                    TextButton(onClick = onCancelEdit) {
                        Text("بازگشت به برنامه")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            AnimatedTreasureProgressBar(progress = currentStep / 10f, heightDp = 8)
            Spacer(Modifier.height(14.dp))

            // Scrollable Question Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (currentStep) {
                    1 -> {
                        GrandLineCard {
                            Text(
                                text = "تا الان وان‌پیس رو تا قسمت چند دیدی؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "می‌توانی عدد ۰ (شروع نکرده‌ام) تا ${toPersianDigits(maxEp)} (آخرین قسمت منتشرشده) را وارد کنی.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = episodeText,
                                onValueChange = { raw ->
                                    val digitsOnly = raw.filter { it.isDigit() }
                                    val num = digitsOnly.toIntOrNull()
                                    episodeText = if (num != null && num > maxEp) maxEp.toString() else digitsOnly
                                },
                                label = { Text("شماره قسمت") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_episode_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(onClick = { episodeText = "0" }, modifier = Modifier.weight(1f)) {
                                    Text("تازه شروع می‌کنم (۰)")
                                }
                                OutlinedButton(onClick = { episodeText = maxEp.toString() }, modifier = Modifier.weight(1f)) {
                                    Text("تا آخر (${toPersianDigits(maxEp)})")
                                }
                            }
                            if (parsedEpisode > 0) {
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { fullyWatched = !fullyWatched }
                                ) {
                                    Checkbox(
                                        checked = fullyWatched,
                                        onCheckedChange = { fullyWatched = it }
                                    )
                                    Text(
                                        text = "قسمت ${toPersianDigits(parsedEpisode)} را به‌طور کامل دیده‌ام",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        val jalaliStart = JalaliCalendar.fromEpochDay(startDateEpochDay)
                        GrandLineCard {
                            Text(
                                text = "از چه تاریخی تماشای وان‌پیس رو شروع کردی؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            GoldAccentCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (startDateEstimated) "تاریخ تقریبی انتخاب‌شده:" else "تاریخ شروع انتخاب‌شده:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = jalaliStart.formatFull(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Button(
                                        onClick = { showStartDatePicker = true },
                                        modifier = Modifier.testTag("wizard_open_jalali_picker")
                                    ) {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("تغییر تاریخ")
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { startDateEstimated = !startDateEstimated }
                            ) {
                                Checkbox(
                                    checked = startDateEstimated,
                                    onCheckedChange = { startDateEstimated = it }
                                )
                                Column {
                                    Text("تاریخ دقیق یادم نیست", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "در این حالت تاریخ بالا به عنوان تاریخ تقریبی در آمار ثبت می‌شود.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        GrandLineCard {
                            Text(
                                text = "قبلاً معمولاً روزی چند قسمت وان‌پیس می‌دیدی؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                (1..10).forEach { count ->
                                    FilterChip(
                                        selected = prevRoutine == count,
                                        onClick = {
                                            prevRoutine = count
                                            customPrevRoutineText = ""
                                        },
                                        label = { Text("${toPersianDigits(count)} قسمت") }
                                    )
                                }
                                FilterChip(
                                    selected = prevRoutine == 0,
                                    onClick = {
                                        prevRoutine = 0
                                        customPrevRoutineText = ""
                                    },
                                    label = { Text("متغیر / بدون روتین ثابت") }
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = customPrevRoutineText,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }
                                    customPrevRoutineText = digits
                                    digits.toIntOrNull()?.let { if (it > 0) prevRoutine = it.coerceAtMost(50) }
                                },
                                label = { Text("یا مقدار دلخواه روزانه (اختیاری)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    4 -> {
                        GrandLineCard {
                            Text(
                                text = "معمولاً چه روزهایی وان‌پیس می‌دیدی؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { prevDaysMask = ALL_WEEKDAYS_MASK },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("هر روز تماشا می‌کردم")
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                JalaliCalendar.weekdayNames.forEachIndexed { idx, name ->
                                    val selected = weekdayMaskContains(prevDaysMask, idx)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { prevDaysMask = toggleWeekdayMask(prevDaysMask, idx) },
                                        label = { Text(name) }
                                    )
                                }
                            }
                        }
                    }

                    5 -> {
                        GrandLineCard {
                            Text(
                                text = "آیا تعداد قسمت‌هایی که در روزهای گذشته دیدی رو به خاطر داری؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            val options = listOf(
                                0 to "بله، تقریباً همه روزها رو یادمه.",
                                1 to "بعضی روزها رو یادمه.",
                                2 to "نه، فقط می‌دونم تا چه قسمتی رسیدم."
                            )
                            options.forEach { (value, label) ->
                                val selected = memoryLevel == value
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { memoryLevel = value },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            if (memoryLevel == 0 || memoryLevel == 1) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "سوابق روزانه ثبت‌شده (${toPersianDigits(historicalRecords.size)})",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Button(
                                        onClick = {
                                            editingRecordIndex = -1
                                            showRecordDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("افزودن روز")
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                if (historicalRecords.isEmpty()) {
                                    Text(
                                        text = "هنوز روزی ثبت نکردی. می‌توانی تاریخ‌ها و تعداد قسمت‌هایش را اینجا اضافه کنی.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    historicalRecords.forEachIndexed { idx, rec ->
                                        val j = JalaliCalendar.fromEpochDay(rec.epochDay)
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${j.formatFull()} — ${toPersianDigits(rec.episodesWatched)} قسمت",
                                                        style = MaterialTheme.typography.titleSmall
                                                    )
                                                    if (rec.notes.isNotBlank()) {
                                                        Text(
                                                            text = rec.notes,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Row {
                                                    IconButton(onClick = {
                                                        editingRecordIndex = idx
                                                        showRecordDialog = true
                                                    }) {
                                                        Icon(Icons.Default.Edit, contentDescription = "ویرایش")
                                                    }
                                                    IconButton(onClick = { historicalRecords.removeAt(idx) }) {
                                                        Icon(Icons.Default.Delete, contentDescription = "حذف")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "خیالت راحت! بدون ساختن آمار جعلی، بر اساس تاریخ شروع و روال قبلی فقط برآورد تخمینی شفاف نمایش می‌دهیم.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    6 -> {
                        GrandLineCard {
                            Text(
                                text = "می‌خوای برنامه تماشای آینده‌ات چه روزهایی باشه؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { futureDaysMask = ALL_WEEKDAYS_MASK },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("هر روز هفته")
                                }
                                OutlinedButton(
                                    onClick = { futureDaysMask = 0b1000001 }, // شنبه و جمعه (مثال آخر هفته) یا انتخاب سفارشی
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("پایان هفته")
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                JalaliCalendar.weekdayNames.forEachIndexed { idx, name ->
                                    val selected = weekdayMaskContains(futureDaysMask, idx)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { futureDaysMask = toggleWeekdayMask(futureDaysMask, idx) },
                                        label = { Text(name) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "برنامه فعلی: ${formatWeekdaysMask(futureDaysMask)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    7 -> {
                        GrandLineCard {
                            Text(
                                text = "از این به بعد می‌خوای روزی چند قسمت ببینی؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..10).chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { count ->
                                            val selected = newDailyRoutine == count
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { newDailyRoutine = count },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                border = BorderStroke(
                                                    1.5.dp,
                                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "${toPersianDigits(count)} قسمت در روز",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                    if (selected) {
                                                        Icon(
                                                            Icons.Default.CheckCircle,
                                                            contentDescription = "انتخاب‌شده",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    8 -> {
                        GrandLineCard {
                            Text(
                                text = "دوست داری چه ساعتی برای تماشای وان‌پیس بهت یادآوری کنیم؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "یادآوری کاملاً اختیاری است و هر زمان در تنظیمات قابل تغییر است.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("فعال‌سازی یادآور روزانه", style = MaterialTheme.typography.titleMedium)
                                }
                                Switch(
                                    checked = reminderEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            reminderEnabled = wantEnable
                                        }
                                    }
                                )
                            }

                            if (reminderEnabled) {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = "ساعت یادآوری: ${toPersianDigits(reminderHour.toString().padStart(2, '0'))}:${toPersianDigits(reminderMinute.toString().padStart(2, '0'))}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(10 to 0, 14 to 0, 18 to 0, 20 to 0, 21 to 30, 22 to 30).forEach { (h, m) ->
                                        FilterChip(
                                            selected = reminderHour == h && reminderMinute == m,
                                            onClick = {
                                                reminderHour = h
                                                reminderMinute = m
                                            },
                                            label = {
                                                Text("${toPersianDigits(h.toString().padStart(2, '0'))}:${toPersianDigits(m.toString().padStart(2, '0'))}")
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    9 -> {
                        val movieCategories = listOf(MovieCategory.THEATRICAL, MovieCategory.TV_SPECIAL, MovieCategory.OVA)
                        val activeCat = movieCategories[selectedMovieTab]
                        val q = movieSearchQuery.trim()
                        val filteredMovies = movies.filter { m ->
                            m.category == activeCat.name && (
                                q.isEmpty() ||
                                    m.persianTitle.contains(q, true) ||
                                    m.officialTitle.contains(q, true) ||
                                    m.releaseYear.toString().contains(q)
                                )
                        }
                        GrandLineCard {
                            Text(
                                text = "کدام فیلم‌های وان‌پیس را تماشا کرده‌ای؟",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "فیلم‌های سینمایی، قسمت‌های ویژه تلویزیونی و OVAهای دیده‌شده را انتخاب کن (بعداً نیز در بخش سینمایی‌ها قابل تغییر است).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))

                            OutlinedTextField(
                                value = movieSearchQuery,
                                onValueChange = { movieSearchQuery = it },
                                placeholder = { Text("جست‌وجوی نام فیلم یا سال انتشار...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_movies_search")
                            )
                            Spacer(Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        selectedMovieIds.clear()
                                        selectedMovieIds.addAll(movies.map { it.id })
                                        movieSelectionDeferred = false
                                    },
                                    modifier = Modifier.testTag("wizard_movies_select_all")
                                ) {
                                    Text("همه را دیده‌ام")
                                }
                                OutlinedButton(
                                    onClick = {
                                        selectedMovieIds.clear()
                                        movieSelectionDeferred = false
                                    },
                                    modifier = Modifier.testTag("wizard_movies_select_none")
                                ) {
                                    Text("هیچ‌کدام را ندیده‌ام")
                                }
                                TextButton(
                                    onClick = {
                                        movieSelectionDeferred = true
                                        currentStep = 10
                                    },
                                    modifier = Modifier.testTag("wizard_movies_defer")
                                ) {
                                    Text("بعداً تکمیل می‌کنم")
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            TabRow(selectedTabIndex = selectedMovieTab) {
                                movieCategories.forEachIndexed { idx, cat ->
                                    Tab(
                                        selected = selectedMovieTab == idx,
                                        onClick = { selectedMovieTab = idx },
                                        text = { Text(cat.persianLabel, maxLines = 1) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "تعداد انتخاب‌شده تا الان: ${toPersianDigits(selectedMovieIds.size)} از ${toPersianDigits(movies.size)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                filteredMovies.forEach { movie ->
                                    val isChecked = movie.id in selectedMovieIds
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                movieSelectionDeferred = false
                                                if (isChecked) selectedMovieIds.remove(movie.id) else selectedMovieIds.add(movie.id)
                                            }
                                            .testTag("wizard_movie_item_${movie.id}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isChecked) EmeraldVictory.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isChecked) EmeraldVictory else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Stylized original illustrative movie poster badge
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 48.dp, height = 64.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(DeepNavy, OceanBlue, TreasureGold.copy(alpha = 0.85f))
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(
                                                        imageVector = Icons.Default.Movie,
                                                        contentDescription = null,
                                                        tint = BrightGold,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = toPersianDigits(movie.releaseYear),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ParchmentCream,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = movie.persianTitle,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${movie.officialTitle} (${toPersianDigits(movie.releaseYear)})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checked ->
                                                    movieSelectionDeferred = false
                                                    if (checked) {
                                                        if (movie.id !in selectedMovieIds) selectedMovieIds.add(movie.id)
                                                    } else {
                                                        selectedMovieIds.remove(movie.id)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    10 -> {
                        val jalaliStart = JalaliCalendar.fromEpochDay(startDateEpochDay)
                        val (estDate, remDays) = JourneyCalculator.estimateCompletionDate(
                            remainingEpisodes = remainingEpisodes,
                            dailyTarget = newDailyRoutine,
                            viewingDaysMask = futureDaysMask,
                            todayEpochDay = JalaliCalendar.todayEpochDay(),
                            todayWatched = 0,
                            todayTarget = newDailyRoutine
                        )

                        GoldAccentCard {
                            Text(
                                text = "خلاصه اطلاعات ماجراجویی تو",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(12.dp))
                            SummaryRow("آخرین قسمت دیده‌شده:", "${toPersianDigits(effectiveWatched)} (از ${toPersianDigits(maxEp)})")
                            SummaryRow("تاریخ شروع تماشا:", jalaliStart.formatFull() + if (startDateEstimated) " (تقریبی)" else "")
                            SummaryRow("روتین قبلی:", if (prevRoutine == 0) "متغیر" else "${toPersianDigits(prevRoutine)} قسمت در روز")
                            SummaryRow("روزهای تماشای قبلی:", formatWeekdaysMask(prevDaysMask))
                            SummaryRow("روتین جدید روزانه:", "${toPersianDigits(newDailyRoutine)} قسمت در روز")
                            SummaryRow("روزهای برنامه آینده:", formatWeekdaysMask(futureDaysMask))
                            SummaryRow("سوابق ثبت‌شده دقیق:", "${toPersianDigits(historicalRecords.size)} روز")
                            SummaryRow(
                                "فیلم‌ها و ویژه‌های تماشاشده:",
                                if (movieSelectionDeferred) "بعداً تکمیل می‌شود"
                                else "${toPersianDigits(selectedMovieIds.size)} از ${toPersianDigits(movies.size)} عنوان"
                            )
                            SummaryRow("قسمت‌های باقی‌مانده تخمینی:", "${toPersianDigits(remainingEpisodes)} قسمت")
                            SummaryRow(
                                "تاریخ تخمینی اتمام:",
                                if (remainingEpisodes == 0) "تمام قسمت‌های منتشرشده را دیده‌ای!"
                                else "${estDate?.formatFull() ?: "-"} (${toPersianDigits(remDays)} روز)"
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Footer action buttons
            if (currentStep <= 9) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("wizard_prev_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("قبلی")
                        }
                    }
                    Button(
                        onClick = {
                            if (currentStep == 4 && prevDaysMask == 0) prevDaysMask = ALL_WEEKDAYS_MASK
                            if (currentStep == 6 && futureDaysMask == 0) futureDaysMask = ALL_WEEKDAYS_MASK
                            currentStep++
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp)
                            .testTag("wizard_next_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Text(
                            text = if (currentStep == 9) "مشاهده خلاصه" else "ادامه",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onConfirmSetup(
                                OnboardingInput(
                                    startingEpisode = parsedEpisode,
                                    startingEpisodeFullyWatched = fullyWatched,
                                    startDateEpochDay = startDateEpochDay,
                                    startDateEstimated = startDateEstimated,
                                    previousRoutineEpisodes = prevRoutine,
                                    previousViewingDaysMask = if (prevDaysMask == 0) ALL_WEEKDAYS_MASK else prevDaysMask,
                                    historyMemoryLevel = memoryLevel,
                                    historicalRecords = historicalRecords.toList(),
                                    watchedMovieIds = if (movieSelectionDeferred) null else selectedMovieIds.toSet(),
                                    futureViewingDaysMask = if (futureDaysMask == 0) ALL_WEEKDAYS_MASK else futureDaysMask,
                                    dailyRoutineTarget = newDailyRoutine,
                                    reminderEnabled = reminderEnabled,
                                    reminderHour = reminderHour,
                                    reminderMinute = reminderMinute
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("wizard_confirm_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Icon(Icons.Default.Sailing, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تأیید و شروع ماجراجویی", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { currentStep = 1 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wizard_edit_button")
                    ) {
                        Text("ویرایش اطلاعات")
                    }
                }
            }
        }
    }

    if (showStartDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromEpochDay(startDateEpochDay),
            onDismiss = { showStartDatePicker = false },
            onDateSelected = { picked ->
                startDateEpochDay = picked.toEpochDay()
                showStartDatePicker = false
            }
        )
    }

    if (showRecordDialog) {
        HistoricalRecordEditorDialog(
            existing = if (editingRecordIndex in historicalRecords.indices) historicalRecords[editingRecordIndex] else null,
            onDismiss = { showRecordDialog = false },
            onSave = { rec ->
                if (editingRecordIndex in historicalRecords.indices) {
                    historicalRecords[editingRecordIndex] = rec
                } else {
                    historicalRecords.add(rec)
                }
                showRecordDialog = false
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
private fun HistoricalRecordEditorDialog(
    existing: HistoricalRecordInput?,
    onDismiss: () -> Unit,
    onSave: (HistoricalRecordInput) -> Unit
) {
    var epochDay by remember { mutableLongStateOf(existing?.epochDay ?: (JalaliCalendar.todayEpochDay() - 1L)) }
    var countText by remember { mutableStateOf((existing?.episodesWatched ?: 3).toString()) }
    var noteText by remember { mutableStateOf(existing?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "افزودن سابقه روزانه" else "ویرایش سابقه روزانه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(JalaliCalendar.fromEpochDay(epochDay).formatFull())
                }
                OutlinedTextField(
                    value = countText,
                    onValueChange = { countText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("تعداد قسمت دیده‌شده") },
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
                val count = (countText.toIntOrNull() ?: 1).coerceIn(1, 50)
                onSave(HistoricalRecordInput(epochDay, count, noteText.trim()))
            }) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("انصراف") }
        }
    )

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = JalaliCalendar.fromEpochDay(epochDay),
            onDismiss = { showDatePicker = false },
            onDateSelected = { picked ->
                epochDay = picked.toEpochDay()
                showDatePicker = false
            }
        )
    }
}
