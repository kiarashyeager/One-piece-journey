package com.example.ui.screens.quiz

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizEntity
import com.example.data.seed.OtakuQuestion
import com.example.data.seed.QuizBlockSummary
import com.example.data.seed.SeedOtakuQuestions
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.EmptyPirateState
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
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import org.json.JSONObject

private enum class QuizViewMode {
    LIST,
    TAKING,
    REVIEW
}

@Composable
fun OtakuQuizScreen(
    state: JourneyUiState,
    initialBlockIdToOpen: String? = null,
    onConsumeInitialBlock: () -> Unit = {},
    onSaveQuizResult: (QuizEntity) -> Unit
) {
    val blocks = remember(state.episodes, state.quizzes, state.preferences.totalReleasedEpisodes) {
        SeedOtakuQuestions.buildQuizBlocks(
            episodes = state.episodes,
            savedQuizzes = state.quizzes,
            maxReleasedEpisodes = state.preferences.totalReleasedEpisodes
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var viewMode by remember { mutableStateOf(QuizViewMode.LIST) }
    var activeBlock by remember { mutableStateOf<QuizBlockSummary?>(null) }
    var currentQuestionIdx by remember { mutableIntStateOf(0) }
    val userAnswers = remember { mutableStateMapOf<String, Int>() }
    var reviewAnswersSnapshot by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var reviewScore by remember { mutableIntStateOf(0) }

    if (initialBlockIdToOpen != null) {
        val target = blocks.firstOrNull { it.blockId == initialBlockIdToOpen && it.isUnlocked && it.hasVerifiedQuestions }
        if (target != null && viewMode == QuizViewMode.LIST) {
            activeBlock = target
            currentQuestionIdx = 0
            userAnswers.clear()
            viewMode = QuizViewMode.TAKING
        }
        onConsumeInitialBlock()
    }

    BackHandler(enabled = viewMode != QuizViewMode.LIST) {
        viewMode = QuizViewMode.LIST
        activeBlock = null
    }

    when (viewMode) {
        QuizViewMode.TAKING -> {
            val block = activeBlock
            if (block == null || block.questions.isEmpty()) {
                viewMode = QuizViewMode.LIST
            } else {
                QuizTakingView(
                    block = block,
                    questionIndex = currentQuestionIdx,
                    selectedOption = userAnswers[block.questions[currentQuestionIdx].id],
                    onSelectOption = { optIdx ->
                        userAnswers[block.questions[currentQuestionIdx].id] = optIdx
                    },
                    onPrevious = {
                        if (currentQuestionIdx > 0) currentQuestionIdx--
                    },
                    onNextOrFinish = {
                        if (currentQuestionIdx < block.questions.lastIndex) {
                            currentQuestionIdx++
                        } else {
                            // Score quiz & persist
                            val score = block.questions.count { q -> userAnswers[q.id] == q.correctIndex }
                            val answersJsonObj = JSONObject()
                            block.questions.forEach { q ->
                                answersJsonObj.put(q.id, userAnswers[q.id] ?: -1)
                            }
                            val nowMs = System.currentTimeMillis()
                            val entity = QuizEntity(
                                id = block.blockId,
                                startEpisode = block.startEpisode,
                                endEpisode = block.endEpisode,
                                title = block.title,
                                createdAt = block.savedQuiz?.createdAt ?: nowMs,
                                completedAt = nowMs,
                                score = score,
                                totalQuestions = block.questions.size,
                                answersJson = answersJsonObj.toString(),
                                jalaliDateStr = JalaliCalendar.today().toIsoKey()
                            )
                            onSaveQuizResult(entity)
                            reviewAnswersSnapshot = userAnswers.toMap()
                            reviewScore = score
                            viewMode = QuizViewMode.REVIEW
                        }
                    },
                    onExit = {
                        viewMode = QuizViewMode.LIST
                        activeBlock = null
                    }
                )
            }
        }

        QuizViewMode.REVIEW -> {
            val block = activeBlock
            if (block == null) {
                viewMode = QuizViewMode.LIST
            } else {
                QuizReviewView(
                    block = block,
                    answers = reviewAnswersSnapshot,
                    score = reviewScore,
                    onRetake = {
                        currentQuestionIdx = 0
                        userAnswers.clear()
                        viewMode = QuizViewMode.TAKING
                    },
                    onBackToList = {
                        viewMode = QuizViewMode.LIST
                        activeBlock = null
                    }
                )
            }
        }

        QuizViewMode.LIST -> {
            Column(modifier = Modifier.fillMaxSize()) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("آزمون‌های ۱۰ قسمتی") },
                        icon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("تاریخچه و مرور (${toPersianDigits(state.quizzes.size)})") },
                        icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }

                if (selectedTab == 0) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            GoldAccentCard {
                                Text(
                                    text = "پرسش و پاسخ اوتاکو (بدون اسپویل)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "پس از تماشای کامل هر ۱۰ قسمت (مثلاً ۱ تا ۱۰، ۱۱ تا ۲۰...) یک آزمون ۱۰ سؤالی با درجه سختی ترکیبی برایت باز می‌شود. پاسخ صحیح تنها پس از ثبت نهایی نمایش داده می‌شود.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(blocks, key = { it.blockId }) { block ->
                            QuizBlockCard(
                                block = block,
                                onStartQuiz = {
                                    activeBlock = block
                                    currentQuestionIdx = 0
                                    userAnswers.clear()
                                    viewMode = QuizViewMode.TAKING
                                },
                                onReviewQuiz = {
                                    val saved = block.savedQuiz
                                    if (saved != null) {
                                        activeBlock = block
                                        reviewAnswersSnapshot = parseAnswersJson(saved.answersJson)
                                        reviewScore = saved.score ?: 0
                                        viewMode = QuizViewMode.REVIEW
                                    }
                                }
                            )
                        }
                    }
                } else {
                    val completedQuizzes = state.quizzes.sortedByDescending { it.completedAt ?: it.createdAt }
                    if (completedQuizzes.isEmpty()) {
                        EmptyPirateState(
                            icon = Icons.Default.History,
                            title = "هنوز آزمونی تکمیل نکرده‌ای",
                            tip = "از تب آزمون‌های ۱۰ قسمتی، یکی از آزمون‌های بازشده را شروع کن."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                val chartQuizzes = completedQuizzes.sortedBy { it.startEpisode }
                                GrandLineCard {
                                    Text("نمودار عملکرد آزمون‌های اوتاکو", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(8.dp))
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                    ) {
                                        val slot = size.width / chartQuizzes.size.coerceAtLeast(1)
                                        val barW = (slot * 0.55f).coerceAtMost(48f)
                                        chartQuizzes.forEachIndexed { idx, q ->
                                            val sc = (q.score ?: 0).coerceIn(0, q.totalQuestions.coerceAtLeast(1))
                                            val ratio = sc.toFloat() / q.totalQuestions.coerceAtLeast(1).toFloat()
                                            val barH = (size.height - 16f) * ratio
                                            val left = idx * slot + (slot - barW) / 2f
                                            drawRoundRect(
                                                color = if (sc >= 7) EmeraldVictory else if (sc >= 5) BrightGold else CrimsonPirate,
                                                topLeft = Offset(left, size.height - barH.coerceAtLeast(6f)),
                                                size = Size(barW, barH.coerceAtLeast(6f)),
                                                cornerRadius = CornerRadius(10f, 10f)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "تعداد آزمون‌ها: ${toPersianDigits(completedQuizzes.size)} • میانگین بهترین نمرات: ${toPersianDigits(String.format(java.util.Locale.US, "%.1f", completedQuizzes.mapNotNull { it.bestScore ?: it.score }.average()))} از ۱۰",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            items(completedQuizzes, key = { it.id }) { quiz ->
                                val scoreVal = quiz.score ?: 0
                                val firstScore = quiz.firstAttemptScore ?: scoreVal
                                val bestScore = quiz.bestScore ?: scoreVal
                                val block = blocks.firstOrNull { it.blockId == quiz.id }
                                GrandLineCard(
                                    borderColor = if (scoreVal >= 7) EmeraldVictory.copy(alpha = 0.6f) else TreasureGold.copy(alpha = 0.5f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(quiz.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "نمره فعلی: ${toPersianDigits(scoreVal)} از ${toPersianDigits(quiz.totalQuestions)} • تاریخ: ${toPersianDigits(quiz.jalaliDateStr.ifBlank { "-" })}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "اولین تلاش: ${toPersianDigits(firstScore)}/۱۰ • بهترین: ${toPersianDigits(bestScore)}/۱۰ • دفعات تلاش: ${toPersianDigits(quiz.attemptsCount)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (block != null && block.hasVerifiedQuestions) {
                                            OutlinedButton(
                                                onClick = {
                                                    activeBlock = block
                                                    reviewAnswersSnapshot = parseAnswersJson(quiz.answersJson)
                                                    reviewScore = scoreVal
                                                    viewMode = QuizViewMode.REVIEW
                                                },
                                                modifier = Modifier.testTag("quiz_history_review_${quiz.id}")
                                            ) {
                                                Text("مرور پاسخ‌ها")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizBlockCard(
    block: QuizBlockSummary,
    onStartQuiz: () -> Unit,
    onReviewQuiz: () -> Unit
) {
    val saved = block.savedQuiz
    GrandLineCard(
        borderColor = when {
            saved != null -> EmeraldVictory.copy(alpha = 0.65f)
            block.isUnlocked && block.hasVerifiedQuestions -> BrightGold.copy(alpha = 0.7f)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "تماشاشده در این بازه: ${toPersianDigits(block.watchedInBlock)} از ۱۰ قسمت",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (saved != null) {
                    val first = saved.firstAttemptScore ?: (saved.score ?: 0)
                    val best = saved.bestScore ?: (saved.score ?: 0)
                    Text(
                        text = "اولین تلاش: ${toPersianDigits(first)}/۱۰ • بهترین: ${toPersianDigits(best)}/۱۰ (${toPersianDigits(saved.attemptsCount)} تلاش)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (!block.isUnlocked) {
                ClassificationBadge("قفل (قسمت‌های دیده‌نشده)", WarmAmber)
            } else if (saved != null) {
                ClassificationBadge("نمره: ${toPersianDigits(saved.score ?: 0)}/۱۰", EmeraldVictory)
            } else if (block.hasVerifiedQuestions) {
                ClassificationBadge("آماده آزمون (۳ ساده • ۴ متوسط • ۳ سخت)", AzureWave)
            }
        }

        Spacer(Modifier.height(10.dp))

        when {
            !block.isUnlocked -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = WarmAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "برای جلوگیری از اسپویل، تمام قسمت‌های ${toPersianDigits(block.startEpisode)} تا ${toPersianDigits(block.endEpisode)} باید ابتدا تماشا شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            !block.hasVerifiedQuestions -> {
                Text(
                    text = "بانک ۱۰ سؤالی تأییدشده برای بازه ${toPersianDigits(block.startEpisode)} تا ${toPersianDigits(block.endEpisode)} هنوز در بسته آفلاین تکمیل نشده است و برای جلوگیری از طرح سؤال اشتباه یا جعلی، آزمون مصنوعی ساخته نمی‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmAmber
                )
            }

            else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onStartQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quiz_start_${block.blockId}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Text(
                            text = if (saved == null) "شروع آزمون ۱۰ سؤالی" else "آزمون مجدد",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (saved != null) {
                        OutlinedButton(
                            onClick = onReviewQuiz,
                            modifier = Modifier.testTag("quiz_review_${block.blockId}")
                        ) {
                            Text("مرور")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizTakingView(
    block: QuizBlockSummary,
    questionIndex: Int,
    selectedOption: Int?,
    onSelectOption: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNextOrFinish: () -> Unit,
    onExit: () -> Unit
) {
    val question: OtakuQuestion = block.questions[questionIndex]
    val isLast = questionIndex == block.questions.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "سؤال ${toPersianDigits(questionIndex + 1)} از ${toPersianDigits(block.questions.size)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("quiz_progress_label")
            )
            OutlinedButton(onClick = onExit) { Text("خروج") }
        }

        AnimatedTreasureProgressBar(
            progress = (questionIndex + 1).toFloat() / block.questions.size.toFloat(),
            heightDp = 8
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ClassificationBadge("سختی: ${question.difficulty}", TreasureGold)
            ClassificationBadge(question.category, AzureWave)
            ClassificationBadge("قسمت ${toPersianDigits(question.sourceEpisode)}", EmeraldVictory)
        }

        GoldAccentCard {
            Text(
                text = question.questionPersian,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            question.options.forEachIndexed { idx, optText ->
                val isSelected = selectedOption == idx
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectOption(idx) }
                        .testTag("quiz_option_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (questionIndex > 0) {
                OutlinedButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("سؤال قبلی")
                }
            }
            Button(
                onClick = onNextOrFinish,
                enabled = selectedOption != null,
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("quiz_next_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightGold,
                    contentColor = DeepNavy
                )
            ) {
                Text(
                    text = if (isLast) "ثبت نهایی و مشاهده کارنامه" else "ثبت و سؤال بعدی",
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (isLast) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizReviewView(
    block: QuizBlockSummary,
    answers: Map<String, Int>,
    score: Int,
    onRetake: () -> Unit,
    onBackToList: () -> Unit
) {
    val easyQuestions = block.questions.filter { it.difficulty == "ساده" }
    val medQuestions = block.questions.filter { it.difficulty == "متوسط" }
    val hardQuestions = block.questions.filter { it.difficulty == "سخت" }
    val easyCorrect = easyQuestions.count { answers[it.id] == it.correctIndex }
    val medCorrect = medQuestions.count { answers[it.id] == it.correctIndex }
    val hardCorrect = hardQuestions.count { answers[it.id] == it.correctIndex }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "کارنامه ${block.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "امتیاز نهایی: ${toPersianDigits(score)} از ${toPersianDigits(block.questions.size)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (score >= 7) EmeraldVictory else BrightGold,
                            modifier = Modifier.testTag("quiz_final_score")
                        )
                    }
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BrightGold, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClassificationBadge("ساده: ${toPersianDigits(easyCorrect)}/${toPersianDigits(easyQuestions.size)}", EmeraldVictory)
                    ClassificationBadge("متوسط: ${toPersianDigits(medCorrect)}/${toPersianDigits(medQuestions.size)}", AzureWave)
                    ClassificationBadge("سخت: ${toPersianDigits(hardCorrect)}/${toPersianDigits(hardQuestions.size)}", BrightGold)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onRetake, modifier = Modifier.weight(1f)) {
                        Text("تکرار آزمون")
                    }
                    OutlinedButton(onClick = onBackToList, modifier = Modifier.weight(1f)) {
                        Text("بازگشت به لیست")
                    }
                }
            }
        }

        items(block.questions.withIndex().toList(), key = { it.value.id }) { (idx, q) ->
            val userChoice = answers[q.id] ?: -1
            val isCorrect = userChoice == q.correctIndex
            GrandLineCard(
                borderColor = if (isCorrect) EmeraldVictory.copy(alpha = 0.65f) else CrimsonPirate.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "سؤال ${toPersianDigits(idx + 1)} (قسمت ${toPersianDigits(q.sourceEpisode)})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ClassificationBadge(
                        text = if (isCorrect) "صحیح" else "نادرست",
                        color = if (isCorrect) EmeraldVictory else CrimsonPirate
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(q.questionPersian, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                val userChoiceText = q.options.getOrNull(userChoice) ?: "بدون پاسخ"
                val correctText = q.options.getOrNull(q.correctIndex) ?: "-"
                if (!isCorrect) {
                    Text(
                        text = "پاسخ شما: $userChoiceText",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonPirate
                    )
                }
                Text(
                    text = "پاسخ صحیح: $correctText",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldVictory,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = q.explanationPersian,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun parseAnswersJson(json: String): Map<String, Int> {
    return runCatching {
        val obj = JSONObject(json)
        val map = mutableMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            map[k] = obj.optInt(k, -1)
        }
        map
    }.getOrDefault(emptyMap())
}
