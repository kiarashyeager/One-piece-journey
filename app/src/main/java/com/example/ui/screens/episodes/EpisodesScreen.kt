package com.example.ui.screens.episodes

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CharacterEntity
import com.example.data.local.EpisodeClassification
import com.example.data.local.EpisodeEntity
import com.example.data.local.StoryArcEntity
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.EmptyPirateState
import com.example.ui.components.GrandLineCard
import com.example.ui.theme.AzureWave
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.MutedSepia
import com.example.ui.theme.TreasureGold
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.toPersianDigits

enum class EpisodeWatchFilter(val label: String) {
    ALL("همه"),
    UNWATCHED("دیده‌نشده"),
    WATCHED("دیده‌شده"),
    CANON("اصلی (کانن)"),
    FILLER("فیلر"),
    FUTURE("آینده (منتشرنشده)")
}

@Composable
fun EpisodesScreen(
    state: JourneyUiState,
    initialEpisodeToOpen: Int? = null,
    onConsumeInitialEpisode: () -> Unit = {},
    isCheckingUpdates: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    onToggleWatched: (Int, Boolean) -> Unit,
    onMarkUpTo: (Int) -> Unit,
    onBatchMarkWatched: (List<Int>) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (Int) -> Unit = { onSaveNote(it, "") },
    onUpdateMetadata: (Int, String, String, String, String) -> Unit,
    onOpenCharacter: (String) -> Unit,
    onOpenEpisodeNotes: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedArcId by remember { mutableStateOf<String?>(null) }
    var watchFilter by remember { mutableStateOf(EpisodeWatchFilter.ALL) }
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedNumbers = remember { mutableStateListOf<Int>() }

    var activeEpisodeNumber by remember(initialEpisodeToOpen) {
        mutableStateOf(initialEpisodeToOpen)
    }
    var noteEditorEpisodeNumber by remember { mutableStateOf<Int?>(null) }
    if (initialEpisodeToOpen != null) {
        onConsumeInitialEpisode()
    }

    val arcMap = remember(state.arcs) { state.arcs.associateBy { it.id } }

    val filtered = remember(state.episodes, searchQuery, selectedArcId, watchFilter, state.preferences.totalReleasedEpisodes) {
        state.episodes.filter { ep ->
            val released = ep.isReleased && ep.episodeNumber <= state.preferences.totalReleasedEpisodes
            val matchesFilter = when (watchFilter) {
                EpisodeWatchFilter.ALL -> released
                EpisodeWatchFilter.UNWATCHED -> released && !ep.isWatched
                EpisodeWatchFilter.WATCHED -> released && ep.isWatched
                EpisodeWatchFilter.CANON -> released && ep.classification == EpisodeClassification.CANON.name
                EpisodeWatchFilter.FILLER -> released && (ep.classification == EpisodeClassification.FILLER.name || ep.classification == EpisodeClassification.RECAP.name)
                EpisodeWatchFilter.FUTURE -> !released
            }
            val matchesArc = selectedArcId == null || ep.arcId == selectedArcId
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                ep.episodeNumber.toString().contains(q) ||
                toPersianDigits(ep.episodeNumber).contains(q) ||
                ep.persianTitle.contains(q, ignoreCase = true) ||
                ep.officialTitle.contains(q, ignoreCase = true) ||
                ep.personalNote.contains(q, ignoreCase = true)

            matchesFilter && matchesArc && matchesSearch
        }
    }

    val releasedCount = remember(state.episodes, state.preferences.totalReleasedEpisodes) {
        state.episodes.count { it.isReleased && it.episodeNumber <= state.preferences.totalReleasedEpisodes }
    }
    val upcomingCount = (state.episodes.size - releasedCount).coerceAtLeast(0)
    val lastSyncLabel = remember(state.preferences.lastEpisodeUpdateEpochMs) {
        if (state.preferences.lastEpisodeUpdateEpochMs > 0L) {
            val j = com.example.util.JalaliCalendar.fromTimestampMillis(state.preferences.lastEpisodeUpdateEpochMs)
            "آخرین همگام‌سازی موفق: ${j.formatFull()}"
        } else {
            "داده رسمی آفلاین تا قسمت ${toPersianDigits(state.preferences.totalReleasedEpisodes)}"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Live Update & Released vs Upcoming Status Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            color = if (state.preferences.lastEpisodeUpdateFailed) {
                CrimsonPirate.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                1.dp,
                if (state.preferences.lastEpisodeUpdateFailed) CrimsonPirate.copy(alpha = 0.55f) else TreasureGold.copy(alpha = 0.4f)
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "منتشرشده: ${toPersianDigits(releasedCount)} قسمت • آینده: ${toPersianDigits(upcomingCount)} اسلات",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lastSyncLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        enabled = !isCheckingUpdates,
                        modifier = Modifier.testTag("episodes_check_updates_button")
                    ) {
                        if (isCheckingUpdates) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("در حال بررسی...")
                        } else {
                            Text(if (state.preferences.lastEpisodeUpdateFailed) "تلاش مجدد" else "بررسی قسمت‌های جدید")
                        }
                    }
                }
                if (state.preferences.lastEpisodeUpdateFailed || state.preferences.lastEpisodeUpdateEpochMs > 0L) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.preferences.lastEpisodeUpdateMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.preferences.lastEpisodeUpdateFailed) CrimsonPirate else EmeraldVictory
                    )
                }
            }
        }

        // Search + Multi-select bar
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جست‌وجو بر اساس شماره قسمت، عنوان یا یادداشت...") },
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
                    .testTag("episodes_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Watch/Canon filter chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EpisodeWatchFilter.entries) { filter ->
                    FilterChip(
                        selected = watchFilter == filter,
                        onClick = { watchFilter = filter },
                        label = { Text(filter.label) }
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

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تعداد نتایج: ${toPersianDigits(filtered.size)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenEpisodeNotes,
                        modifier = Modifier.testTag("episodes_open_notes_screen_button")
                    ) {
                        Icon(Icons.Default.NoteAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("یادداشت‌ها")
                    }
                    if (multiSelectMode && selectedNumbers.isNotEmpty()) {
                        Button(
                            onClick = {
                                onBatchMarkWatched(selectedNumbers.toList())
                                selectedNumbers.clear()
                                multiSelectMode = false
                            }
                        ) {
                            Text("ثبت ${toPersianDigits(selectedNumbers.size)} قسمت")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            multiSelectMode = !multiSelectMode
                            if (!multiSelectMode) selectedNumbers.clear()
                        }
                    ) {
                        Icon(Icons.Default.CheckBox, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (multiSelectMode) "لغو انتخاب" else "انتخاب گروهی")
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyPirateState(
                icon = Icons.Default.Search,
                title = "قسمتی با این فیلتر پیدا نشد",
                tip = "فیلتر آرک یا عبارت جست‌وجو را تغییر بده."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.episodeNumber }) { ep ->
                    val arc = arcMap[ep.arcId]
                    val cls = runCatching { EpisodeClassification.valueOf(ep.classification) }
                        .getOrDefault(EpisodeClassification.CANON)
                    val isSelected = ep.episodeNumber in selectedNumbers

                    EpisodeListItem(
                        episode = ep,
                        arcName = arc?.persianName ?: "",
                        classification = cls,
                        multiSelectMode = multiSelectMode,
                        isSelected = isSelected,
                        onClick = {
                            if (multiSelectMode) {
                                if (isSelected) selectedNumbers.remove(ep.episodeNumber) else selectedNumbers.add(ep.episodeNumber)
                            } else {
                                activeEpisodeNumber = ep.episodeNumber
                            }
                        },
                        onToggleWatch = {
                            if (ep.isReleased && ep.episodeNumber <= state.preferences.totalReleasedEpisodes) {
                                onToggleWatched(ep.episodeNumber, !ep.isWatched)
                            }
                        },
                        onToggleFavorite = { onToggleFavorite(ep.episodeNumber, !ep.isFavorite) },
                        onOpenNoteEditor = { noteEditorEpisodeNumber = ep.episodeNumber }
                    )
                }
            }
        }
    }

    // Dedicated Personal Episode Note Editor Dialog
    val noteEditorEpisode = noteEditorEpisodeNumber?.let { num -> state.episodes.firstOrNull { it.episodeNumber == num } }
    if (noteEditorEpisode != null) {
        EpisodeNoteEditorDialog(
            episode = noteEditorEpisode,
            onSave = { updated ->
                onSaveNote(noteEditorEpisode.episodeNumber, updated)
                noteEditorEpisodeNumber = null
            },
            onDelete = {
                onDeleteNote(noteEditorEpisode.episodeNumber)
                noteEditorEpisodeNumber = null
            },
            onDismiss = { noteEditorEpisodeNumber = null }
        )
    }

    // Episode Detail & Note Editor Dialog
    val detailEpisode = activeEpisodeNumber?.let { num -> state.episodes.firstOrNull { it.episodeNumber == num } }
    if (detailEpisode != null) {
        val arc = arcMap[detailEpisode.arcId]
        val relatedChars = remember(detailEpisode.relatedCharacterIds, state.characters, state.effectiveSpoilerMaxEpisode) {
            val ids = detailEpisode.relatedCharacterIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            state.characters.filter { it.id in ids }
        }
        EpisodeDetailDialog(
            episode = detailEpisode,
            arc = arc,
            relatedCharacters = relatedChars,
            spoilerMaxEpisode = state.effectiveSpoilerMaxEpisode,
            totalEpisodesCount = state.episodes.size,
            onDismiss = { activeEpisodeNumber = null },
            onNavigateEpisode = { newNum -> activeEpisodeNumber = newNum },
            onToggleWatched = { onToggleWatched(detailEpisode.episodeNumber, !detailEpisode.isWatched) },
            onMarkUpToHere = { onMarkUpTo(detailEpisode.episodeNumber) },
            onToggleFavorite = { onToggleFavorite(detailEpisode.episodeNumber, !detailEpisode.isFavorite) },
            onSaveNote = { note -> onSaveNote(detailEpisode.episodeNumber, note) },
            onUpdateMetadata = { offTitle, perTitle, date, cls ->
                onUpdateMetadata(detailEpisode.episodeNumber, offTitle, perTitle, date, cls)
            },
            onOpenCharacter = { charId ->
                activeEpisodeNumber = null
                onOpenCharacter(charId)
            }
        )
    }
}

@Composable
private fun EpisodeListItem(
    episode: EpisodeEntity,
    arcName: String,
    classification: EpisodeClassification,
    multiSelectMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleWatch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenNoteEditor: () -> Unit
) {
    val badgeColor = when (classification) {
        EpisodeClassification.CANON -> EmeraldVictory
        EpisodeClassification.FILLER -> WarmAmber
        EpisodeClassification.MIXED -> AzureWave
        EpisodeClassification.RECAP -> MutedSepia
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("episode_card_${episode.episodeNumber}"),
        shape = RoundedCornerShape(16.dp),
        color = if (episode.isWatched) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (multiSelectMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() }
                )
            } else {
                IconButton(
                    onClick = onToggleWatch,
                    enabled = episode.isReleased,
                    modifier = Modifier.testTag("episode_watch_toggle_${episode.episodeNumber}")
                ) {
                    Icon(
                        imageVector = if (episode.isWatched) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (episode.isWatched) "دیده‌شده" else "دیده‌نشده",
                        tint = if (episode.isWatched) EmeraldVictory else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "قسمت ${toPersianDigits(episode.episodeNumber)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    ClassificationBadge(text = classification.persianLabel, color = badgeColor)
                    if (!episode.isReleased) {
                        ClassificationBadge(text = "منتشرنشده", color = CrimsonPirate)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = episode.persianTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "آرک: $arcName • تاریخ: ${episode.releaseDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (episode.personalNote.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NoteAlt, contentDescription = null, tint = TreasureGold, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = episode.personalNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = TreasureGold,
                            maxLines = 1
                        )
                    }
                }
            }

            val hasNote = episode.personalNote.isNotBlank()
            IconButton(
                onClick = onOpenNoteEditor,
                modifier = Modifier.testTag("episode_note_button_${episode.episodeNumber}")
            ) {
                Icon(
                    imageVector = Icons.Default.NoteAlt,
                    contentDescription = if (hasNote) "ویرایش یادداشت قسمت" else "افزودن یادداشت قسمت",
                    tint = if (hasNote) TreasureGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (episode.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "علاقه‌مندی",
                    tint = if (episode.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EpisodeDetailDialog(
    episode: EpisodeEntity,
    arc: StoryArcEntity?,
    relatedCharacters: List<CharacterEntity>,
    spoilerMaxEpisode: Int,
    totalEpisodesCount: Int,
    onDismiss: () -> Unit,
    onNavigateEpisode: (Int) -> Unit,
    onToggleWatched: () -> Unit,
    onMarkUpToHere: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveNote: (String) -> Unit,
    onUpdateMetadata: (String, String, String, String) -> Unit,
    onOpenCharacter: (String) -> Unit
) {
    var noteText by remember(episode.episodeNumber) { mutableStateOf(episode.personalNote) }
    var editingMeta by remember(episode.episodeNumber) { mutableStateOf(false) }
    var editOfficial by remember(episode.episodeNumber) { mutableStateOf(episode.officialTitle) }
    var editPersian by remember(episode.episodeNumber) { mutableStateOf(episode.persianTitle) }
    var editDate by remember(episode.episodeNumber) { mutableStateOf(episode.releaseDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("قسمت ${toPersianDigits(episode.episodeNumber)}")
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (episode.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "علاقه‌مندی",
                            tint = if (episode.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { editingMeta = !editingMeta }) {
                        Icon(Icons.Default.Edit, contentDescription = "اصلاح اطلاعات قسمت")
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(episode.persianTitle, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = episode.officialTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "آرک: ${arc?.persianName ?: "-"} • تاریخ پخش: ${episode.releaseDate}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (!episode.isMetadataVerified && episode.isReleased) {
                    Text(
                        text = "عنوان رسمی کامل این قسمت هنوز در بسته آفلاین ثبت نشده و با دکمه ویرایش قابل تکمیل است.",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber
                    )
                }

                if (editingMeta) {
                    GrandLineCard {
                        Text("اصلاح دستی اطلاعات قسمت", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editPersian,
                            onValueChange = { editPersian = it },
                            label = { Text("عنوان فارسی") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editOfficial,
                            onValueChange = { editOfficial = it },
                            label = { Text("عنوان رسمی") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editDate,
                            onValueChange = { editDate = it },
                            label = { Text("تاریخ پخش") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = {
                            onUpdateMetadata(editOfficial, editPersian, editDate, episode.classification)
                            editingMeta = false
                        }) {
                            Text("ذخیره اصلاحات")
                        }
                    }
                }

                if (episode.isReleased) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onToggleWatched, modifier = Modifier.weight(1f)) {
                            Text(if (episode.isWatched) "لغو تیک تماشا" else "علامت به عنوان دیده‌شده")
                        }
                        if (!episode.isWatched) {
                            OutlinedButton(onClick = onMarkUpToHere) {
                                Text("همه تا اینجا")
                            }
                        }
                    }
                }

                // Connected Characters
                if (relatedCharacters.isNotEmpty()) {
                    Text("شخصیت‌های مرتبط:", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        relatedCharacters.forEach { ch ->
                            val unlocked = spoilerMaxEpisode >= ch.spoilerThresholdEpisode
                            AssistChip(
                                onClick = { onOpenCharacter(ch.id) },
                                label = {
                                    Text(if (unlocked) ch.persianName else "شخصیت قفل‌شده")
                                }
                            )
                        }
                    }
                }

                // Personal Note Editor
                Text("یادداشت شخصی این قسمت:", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("نکات جالب، تئوری‌ها، صحنه‌های ماندگار یا مشاهدات شخصیت‌ها...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("episode_note_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSaveNote(noteText.trim()) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ذخیره یادداشت")
                    }
                    if (episode.personalNote.isNotBlank()) {
                        OutlinedButton(onClick = {
                            noteText = ""
                            onSaveNote("")
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف یادداشت", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Prev / Next Episode Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { onNavigateEpisode(episode.episodeNumber - 1) },
                        enabled = episode.episodeNumber > 1
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("قسمت قبلی")
                    }
                    TextButton(
                        onClick = { onNavigateEpisode(episode.episodeNumber + 1) },
                        enabled = episode.episodeNumber < totalEpisodesCount
                    ) {
                        Text("قسمت بعدی")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن") }
        }
    )
}
