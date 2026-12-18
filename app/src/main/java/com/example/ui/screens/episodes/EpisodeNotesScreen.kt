package com.example.ui.screens.episodes

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.EpisodeEntity
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.EmptyPirateState
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.theme.AzureWave
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.TreasureGold
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits

enum class EpisodeNoteSortOrder(val label: String) {
    BY_LAST_EDITED("آخرین ویرایش"),
    BY_EPISODE_ASC("قسمت (صعودی)"),
    BY_EPISODE_DESC("قسمت (نزولی)")
}

@Composable
fun EpisodeNotesScreen(
    state: JourneyUiState,
    onOpenEpisode: (Int) -> Unit,
    onSaveEpisodeNote: (Int, String) -> Unit,
    onDeleteEpisodeNote: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedArcId by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(EpisodeNoteSortOrder.BY_LAST_EDITED) }
    var editingEpisode by remember { mutableStateOf<EpisodeEntity?>(null) }
    var confirmDeleteEpisode by remember { mutableStateOf<EpisodeEntity?>(null) }

    val arcMap = remember(state.arcs) { state.arcs.associateBy { it.id } }

    val notedEpisodes = remember(state.episodes, searchQuery, selectedArcId, sortOrder) {
        val q = searchQuery.trim()
        val list = state.episodes.filter { ep ->
            ep.personalNote.isNotBlank() &&
                (selectedArcId == null || ep.arcId == selectedArcId) &&
                (q.isEmpty() ||
                    ep.personalNote.contains(q, ignoreCase = true) ||
                    ep.persianTitle.contains(q, ignoreCase = true) ||
                    ep.officialTitle.contains(q, ignoreCase = true) ||
                    ep.episodeNumber.toString().contains(q) ||
                    toPersianDigits(ep.episodeNumber).contains(q))
        }
        when (sortOrder) {
            EpisodeNoteSortOrder.BY_LAST_EDITED -> list.sortedWith(
                compareByDescending<EpisodeEntity> { it.noteUpdatedAt }.thenByDescending { it.episodeNumber }
            )
            EpisodeNoteSortOrder.BY_EPISODE_ASC -> list.sortedBy { it.episodeNumber }
            EpisodeNoteSortOrder.BY_EPISODE_DESC -> list.sortedByDescending { it.episodeNumber }
        }
    }

    val totalNotedCount = remember(state.episodes) {
        state.episodes.count { it.personalNote.isNotBlank() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("episode_notes_screen")
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "یادداشت‌های قسمت‌ها",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "یادداشت‌های اختصاصی و ماندگار هر اپیزود (جدا از یادداشت‌های روزانه تقویم)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ClassificationBadge(
                        text = "${toPersianDigits(totalNotedCount)} یادداشت",
                        color = TreasureGold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جست‌وجو در متن یادداشت، شماره قسمت یا عنوان...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("episode_notes_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Sort chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EpisodeNoteSortOrder.entries) { order ->
                    FilterChip(
                        selected = sortOrder == order,
                        onClick = { sortOrder = order },
                        label = { Text(order.label) }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Arc filter chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedArcId == null,
                        onClick = { selectedArcId = null },
                        label = { Text("همه آرک‌ها") }
                    )
                }
                items(state.arcs, key = { it.id }) { arc ->
                    FilterChip(
                        selected = selectedArcId == arc.id,
                        onClick = { selectedArcId = if (selectedArcId == arc.id) null else arc.id },
                        label = { Text(arc.persianName) }
                    )
                }
            }
        }

        if (notedEpisodes.isEmpty()) {
            EmptyPirateState(
                icon = Icons.Default.NoteAlt,
                title = if (totalNotedCount == 0) "هنوز یادداشت قسمتی ننوشته‌ای" else "یادداشتی با این فیلتر پیدا نشد",
                tip = if (totalNotedCount == 0) {
                    "در صفحه «قسمت‌ها» روی آیکون یادداشت کنار هر قسمت بزن تا تئوری‌ها و نکات مهم همان قسمت ثبت شوند."
                } else {
                    "عبارت جست‌وجو یا فیلتر آرک را تغییر بده."
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notedEpisodes, key = { it.episodeNumber }) { ep ->
                    val arcName = arcMap[ep.arcId]?.persianName ?: ""
                    val editedDateStr = if (ep.noteUpdatedAt > 0L) {
                        JalaliCalendar.fromTimestampMillis(ep.noteUpdatedAt).formatFull()
                    } else {
                        "ثبت‌شده"
                    }

                    GrandLineCard(
                        modifier = Modifier
                            .clickable { editingEpisode = ep }
                            .testTag("episode_note_card_${ep.episodeNumber}"),
                        borderColor = TreasureGold.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "قسمت ${toPersianDigits(ep.episodeNumber)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (arcName.isNotBlank()) {
                                        ClassificationBadge(arcName, AzureWave)
                                    }
                                    if (ep.isWatched) {
                                        ClassificationBadge("دیده‌شده", EmeraldVictory)
                                    }
                                }
                                Text(
                                    text = ep.persianTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = { editingEpisode = ep },
                                    modifier = Modifier.testTag("episode_notes_edit_${ep.episodeNumber}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "ویرایش یادداشت")
                                }
                                IconButton(
                                    onClick = { confirmDeleteEpisode = ep },
                                    modifier = Modifier.testTag("episode_notes_delete_${ep.episodeNumber}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف یادداشت", tint = CrimsonPirate)
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = ep.personalNote,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "آخرین ویرایش: $editedDateStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { onOpenEpisode(ep.episodeNumber) },
                                modifier = Modifier.testTag("episode_notes_open_${ep.episodeNumber}")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("باز کردن قسمت")
                            }
                        }
                    }
                }
            }
        }
    }

    editingEpisode?.let { ep ->
        val latest = state.episodes.firstOrNull { it.episodeNumber == ep.episodeNumber } ?: ep
        EpisodeNoteEditorDialog(
            episode = latest,
            onSave = { updated ->
                onSaveEpisodeNote(latest.episodeNumber, updated)
                editingEpisode = null
            },
            onDelete = {
                onDeleteEpisodeNote(latest.episodeNumber)
                editingEpisode = null
            },
            onDismiss = { editingEpisode = null }
        )
    }

    confirmDeleteEpisode?.let { ep ->
        AlertDialog(
            onDismissRequest = { confirmDeleteEpisode = null },
            title = { Text("حذف یادداشت قسمت ${toPersianDigits(ep.episodeNumber)}") },
            text = { Text("آیا مطمئنی که می‌خواهی یادداشت شخصی این قسمت حذف شود؟ این عمل بر وضعیت تماشای قسمت و تقویم تأثیری ندارد.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEpisodeNote(ep.episodeNumber)
                        confirmDeleteEpisode = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPirate)
                ) {
                    Text("حذف یادداشت")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmDeleteEpisode = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EpisodeNoteEditorDialog(
    episode: EpisodeEntity,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var noteText by remember(episode.episodeNumber, episode.personalNote) {
        mutableStateOf(episode.personalNote)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, TreasureGold.copy(alpha = 0.65f)),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "یادداشت قسمت ${toPersianDigits(episode.episodeNumber)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = episode.persianTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (episode.noteUpdatedAt > 0L) {
                    Text(
                        text = "آخرین ویرایش: ${JalaliCalendar.fromTimestampMillis(episode.noteUpdatedAt).formatFull()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TreasureGold
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("متن یادداشت شخصی این قسمت") },
                    placeholder = { Text("برداشت‌ها، صحنه‌های به یادماندنی، تئوری‌ها و نکات مهم...") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("episode_note_editor_input")
                )

                if (episode.personalNote.isNotBlank()) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("episode_note_editor_delete")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = CrimsonPirate, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("حذف یادداشت", color = CrimsonPirate)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("بستن")
                    }
                    Button(
                        onClick = { onSave(noteText.trim()) },
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("episode_note_editor_save")
                    ) {
                        Text("ذخیره یادداشت")
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("تأیید حذف یادداشت") },
            text = { Text("یادداشت قسمت ${toPersianDigits(episode.episodeNumber)} برای همیشه پاک شود؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPirate)
                ) {
                    Text("بله، حذف شود")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}
