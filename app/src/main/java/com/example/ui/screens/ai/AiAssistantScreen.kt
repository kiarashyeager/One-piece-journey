package com.example.ui.screens.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AiProviderMode
import com.example.data.local.LogClassification
import com.example.data.local.MovieCategory
import com.example.domain.ActionConfirmationStatus
import com.example.domain.AiChatMessage
import com.example.domain.AiPendingAction
import com.example.domain.AiVisualWidget
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.theme.AzureWave
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.formatPercent
import com.example.util.formatSignedEpisodes
import com.example.util.formatWeekdaysMask
import com.example.util.toPersianDigits

@Composable
fun AiAssistantScreen(
    state: JourneyUiState,
    messages: List<AiChatMessage>,
    isBusy: Boolean,
    onSendPrompt: (String) -> Unit,
    onConfirmAction: (String, AiPendingAction) -> Unit,
    onCancelAction: (String, AiPendingAction) -> Unit,
    onSaveAiConfig: (String, String, String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenEpisodes: () -> Unit,
    onOpenEpisodeBank: () -> Unit = {},
    onOpenMovies: () -> Unit,
    onOpenQuiz: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var showProviderDialog by remember { mutableStateOf(false) }
    var showOpHistoryDialog by remember { mutableStateOf(false) }

    val providerMode = runCatching { AiProviderMode.valueOf(state.preferences.aiProviderMode) }
        .getOrDefault(AiProviderMode.LOCAL_OFFLINE)

    val quickPrompts = listOf(
        "موجودی قسمت‌های ذخیره من رو نشون بده",
        "آمار تماشای من رو محاسبه کن و نمودار رو نشون بده",
        "تقویم این ماه من رو دوباره بساز",
        "تعداد قسمت‌های منتشرشده رو بررسی کن",
        "وضعیت فیلم‌های من چطوره؟",
        "آزمون اوتاکوی آماده دارم؟",
        "روتین روزانه‌ام رو بکن ۵ قسمت"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top AI Status & Provider Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BrightGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "دستیار هوشمند وان‌پیس",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = providerMode.persianLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(
                        onClick = { showOpHistoryDialog = true },
                        modifier = Modifier.testTag("ai_history_button")
                    ) {
                        Icon(Icons.Default.History, contentDescription = "تاریخچه عملیات هوشمند")
                    }
                    IconButton(
                        onClick = { showProviderDialog = true },
                        modifier = Modifier.testTag("ai_config_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "تنظیم ارائه‌دهنده هوش مصنوعی")
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = AzureWave, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (providerMode == AiProviderMode.LOCAL_OFFLINE) {
                            "آفلاین و رایگان: داده‌ها، آمار، ذخیره، تقویم و آزمون‌ها بدون اینترنت کار می‌کنند. برای گفتگوهای آزاد ابری می‌توانید کلید API اختیاری تنظیم کنید."
                        } else {
                            "حالت ابری فعال: پاسخ‌های آزاد نیازمند اینترنت و کلید API شخصی است؛ عملیات پایه همچنان آفلاین کار می‌کنند."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Quick Action Suggestion Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { if (!isBusy) onSendPrompt(prompt) },
                    label = { Text(prompt, maxLines = 1) }
                )
            }
        }

        // Chat Transcript
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                AiChatBubble(
                    msg = msg,
                    state = state,
                    onConfirmAction = { action -> onConfirmAction(msg.id, action) },
                    onCancelAction = { action -> onCancelAction(msg.id, action) },
                    onOpenCalendar = onOpenCalendar,
                    onOpenEpisodes = onOpenEpisodes,
                    onOpenEpisodeBank = onOpenEpisodeBank,
                    onOpenMovies = onOpenMovies,
                    onOpenQuiz = onOpenQuiz
                )
            }
            if (isBusy) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("در حال پردازش و اجرای ابزارهای پایگاه داده...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Chat Composer
        Surface(
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("سؤال یا دستوری به فارسی بنویس...") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                IconButton(
                    onClick = {
                        val trimmed = inputText.trim()
                        if (trimmed.isNotEmpty() && !isBusy) {
                            inputText = ""
                            onSendPrompt(trimmed)
                        }
                    },
                    enabled = inputText.trim().isNotEmpty() && !isBusy,
                    modifier = Modifier.testTag("ai_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "ارسال پیام",
                        tint = if (inputText.trim().isNotEmpty() && !isBusy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showProviderDialog) {
        AiProviderConfigDialog(
            currentMode = state.preferences.aiProviderMode,
            currentApiKey = state.preferences.aiApiKey,
            currentModel = state.preferences.aiModelName,
            onDismiss = { showProviderDialog = false },
            onSave = { mode, key, model ->
                onSaveAiConfig(mode, key, model)
                showProviderDialog = false
            }
        )
    }

    if (showOpHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showOpHistoryDialog = false },
            title = { Text("تاریخچه عملیات دستیار هوشمند") },
            text = {
                if (state.aiOperationLogs.isEmpty()) {
                    Text("هنوز عملیاتی در تاریخچه ثبت نشده است.")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.aiOperationLogs, key = { it.id }) { log ->
                            GrandLineCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(log.functionName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    ClassificationBadge(
                                        text = when (log.status) {
                                            "SUCCESS" -> "انجام شد"
                                            "CANCELLED" -> "لغو شد"
                                            else -> "ناموفق"
                                        },
                                        color = when (log.status) {
                                            "SUCCESS" -> EmeraldVictory
                                            "CANCELLED" -> WarmAmber
                                            else -> CrimsonPirate
                                        }
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(log.summaryPersian, style = MaterialTheme.typography.bodySmall)
                                if (log.jalaliDateStr.isNotBlank()) {
                                    Text(toPersianDigits(log.jalaliDateStr), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showOpHistoryDialog = false }) { Text("بستن") }
            }
        )
    }
}

@Composable
private fun AiChatBubble(
    msg: AiChatMessage,
    state: JourneyUiState,
    onConfirmAction: (AiPendingAction) -> Unit,
    onCancelAction: (AiPendingAction) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenEpisodes: () -> Unit,
    onOpenEpisodeBank: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenQuiz: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else TreasureGold.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth(if (msg.isUser) 0.88f else 0.98f)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!msg.isUser && msg.providerLabel.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg.providerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (msg.toolsUsed.isNotEmpty()) {
                            ClassificationBadge(msg.toolsUsed.joinToString(" • "), AzureWave)
                        }
                    }
                }

                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium
                )

                // Render rich inline Compose widget when requested by the AI tool response
                if (!msg.isUser && msg.widget != AiVisualWidget.NONE) {
                    InlineAiWidgetCard(
                        widget = msg.widget,
                        state = state,
                        onOpenCalendar = onOpenCalendar,
                        onOpenEpisodes = onOpenEpisodes,
                        onOpenEpisodeBank = onOpenEpisodeBank,
                        onOpenMovies = onOpenMovies,
                        onOpenQuiz = onOpenQuiz
                    )
                }

                // Inline confirmation box for mutating actions
                msg.pendingAction?.let { action ->
                    GoldAccentCard {
                        Text(action.titlePersian, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(action.descriptionPersian, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        when (action.status) {
                            ActionConfirmationStatus.PENDING -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onConfirmAction(action) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ai_action_confirm_${action.toolName}"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BrightGold,
                                            contentColor = DeepNavy
                                        )
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("تأیید و اجرا", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onCancelAction(action) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ai_action_cancel_${action.toolName}")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("لغو")
                                    }
                                }
                            }
                            ActionConfirmationStatus.CONFIRMED -> {
                                ClassificationBadge("تأیید و اجرا شد", EmeraldVictory)
                            }
                            ActionConfirmationStatus.CANCELLED -> {
                                ClassificationBadge("توسط کاربر لغو شد", WarmAmber)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineAiWidgetCard(
    widget: AiVisualWidget,
    state: JourneyUiState,
    onOpenCalendar: () -> Unit,
    onOpenEpisodes: () -> Unit,
    onOpenEpisodeBank: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenQuiz: () -> Unit
) {
    val stats = state.stats ?: return
    when (widget) {
        AiVisualWidget.CALENDAR -> {
            val actualCount = state.viewingLogs.count { it.classification == LogClassification.ACTUAL.name }
            val estCount = state.viewingLogs.count { it.classification == LogClassification.ESTIMATED.name }
            val plannedCount = state.viewingLogs.count { it.classification == LogClassification.PLANNED.name }
            GrandLineCard(borderColor = EmeraldVictory.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = EmeraldVictory)
                        Spacer(Modifier.width(6.dp))
                        Text("نمای زنده تقویم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onOpenCalendar) { Text("باز کردن تقویم") }
                }
                Text(
                    text = "امروز: ${toPersianDigits(stats.todayWatched)} از ${toPersianDigits(stats.todayTarget)} قسمت • استریک: ${toPersianDigits(stats.currentStreak)} روز",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "قطعی: ${toPersianDigits(actualCount)} روز • تخمینی: ${toPersianDigits(estCount)} روز • آینده: ${toPersianDigits(plannedCount)} روز",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AiVisualWidget.EPISODE_BANK -> {
            val bank = stats.episodeBank
            val bankColor = when {
                bank.currentBalance > 0 -> EmeraldVictory
                bank.currentBalance < 0 -> CrimsonPirate
                else -> AzureWave
            }
            GrandLineCard(borderColor = bankColor.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, tint = bankColor)
                        Spacer(Modifier.width(6.dp))
                        Text("قسمت‌های ذخیره زنده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onOpenEpisodeBank) { Text("صفحه ذخیره") }
                }
                Text(
                    text = "موجودی فعلی: ${formatSignedEpisodes(bank.currentBalance)} قسمت",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = bankColor
                )
                Text(
                    text = bank.motivationalMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "کسب‌شده: +${toPersianDigits(bank.totalExtraEarned)} • استفاده‌شده: ${toPersianDigits(bank.totalSavedUsed)} • بالاترین: ${formatSignedEpisodes(bank.highestPositiveBank)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AiVisualWidget.PROGRESS_CHART -> {
            GrandLineCard(borderColor = BrightGold.copy(alpha = 0.6f)) {
                Text("نمودار زنده پیشرفت ماجراجویی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                AnimatedTreasureProgressBar(progress = stats.completionPercent / 100f, heightDp = 12)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${toPersianDigits(stats.watchedEpisodes)} از ${toPersianDigits(stats.totalReleasedEpisodes)} قسمت", style = MaterialTheme.typography.labelMedium)
                    Text(formatPercent(stats.completionPercent), style = MaterialTheme.typography.labelMedium, color = BrightGold)
                }
            }
        }

        AiVisualWidget.EPISODE_STATS -> {
            GrandLineCard(borderColor = AzureWave.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, tint = AzureWave)
                        Spacer(Modifier.width(6.dp))
                        Text("وضعیت قسمت‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onOpenEpisodes) { Text("صفحه قسمت‌ها") }
                }
                Text(
                    text = "منتشرشده رسمی: ${toPersianDigits(stats.totalReleasedEpisodes)} قسمت • باقی‌مانده: ${toPersianDigits(stats.remainingEpisodes)} قسمت",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "آرک فعلی: ${stats.currentArc?.persianName ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AiVisualWidget.MOVIE_COLLECTION -> {
            val theatrical = state.movies.count { it.category == MovieCategory.THEATRICAL.name && it.isWatched }
            val totalT = state.movies.count { it.category == MovieCategory.THEATRICAL.name }
            GrandLineCard(borderColor = TreasureGold.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = TreasureGold)
                        Spacer(Modifier.width(6.dp))
                        Text("کلکسیون فیلم‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onOpenMovies) { Text("باز کردن فیلم‌ها") }
                }
                Text(
                    text = "سینمایی‌های دیده‌شده: ${toPersianDigits(theatrical)} از ${toPersianDigits(totalT)} • کل مجموعه: ${toPersianDigits(stats.watchedAllMovies)} از ${toPersianDigits(stats.totalAllMovies)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        AiVisualWidget.QUIZ_SUMMARY -> {
            GrandLineCard(borderColor = BrightGold.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(6.dp))
                        Text("پرسش و پاسخ اوتاکو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onOpenQuiz) { Text("رفتن به آزمون‌ها") }
                }
                Text(
                    text = "تعداد آزمون‌های تکمیل‌شده: ${toPersianDigits(state.quizzes.count { it.score != null })}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        AiVisualWidget.VIEWING_SCHEDULE -> {
            GrandLineCard(borderColor = AzureWave.copy(alpha = 0.6f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = AzureWave)
                    Spacer(Modifier.width(6.dp))
                    Text("برنامه و روتین تماشا", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "هدف روزانه: ${toPersianDigits(state.preferences.dailyRoutineTarget)} قسمت • روزها: ${formatWeekdaysMask(state.preferences.futureViewingDaysMask)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "اتمام تخمینی: ${stats.estimatedCompletionDate?.formatFull() ?: "-"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        AiVisualWidget.NONE -> Unit
    }
}

@Composable
private fun AiProviderConfigDialog(
    currentMode: String,
    currentApiKey: String,
    currentModel: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var mode by remember { mutableStateOf(currentMode) }
    var apiKey by remember { mutableStateOf(currentApiKey) }
    var model by remember { mutableStateOf(currentModel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پیکربندی ارائه‌دهنده هوش مصنوعی") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "حالت پیش‌فرض «دستیار آفلاین داخلی» رایگان و بدون نیاز به اینترنت است. برای پرسش‌های آزاد ابری می‌توانید کلید API شخصی (Gemini یا OpenAI) را با اتصال اینترنت استفاده کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiProviderMode.entries.forEach { option ->
                    FilterChip(
                        selected = mode == option.name,
                        onClick = {
                            mode = option.name
                            if (option == AiProviderMode.OPENAI_COMPATIBLE && model.contains("gemini")) {
                                model = "gpt-4o-mini"
                            } else if (option == AiProviderMode.GEMINI_API && model.contains("gpt")) {
                                model = "gemini-2.5-flash"
                            }
                        },
                        label = { Text(option.persianLabel) }
                    )
                }
                if (mode != AiProviderMode.LOCAL_OFFLINE.name) {
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("کلید API شخصی (محلی ذخیره می‌شود)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("نام مدل (مثلاً gemini-2.5-flash یا gpt-4o-mini)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(mode, apiKey.trim(), model.trim()) }) {
                Text("ذخیره تنظیمات")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
