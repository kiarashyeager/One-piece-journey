package com.example.ui.screens.wanted

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CharacterEntity
import com.example.ui.components.CharacterPortraitArt
import com.example.ui.components.EmptyPirateState
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.DarkBrown
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.TreasureGold
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.toPersianDigits

enum class WantedFilterState(val label: String) {
    ALL("همه"),
    DISCOVERED("کشف‌شده"),
    LOCKED("قفل‌شده"),
    FAVORITE("علاقه‌مندی‌ها")
}

@Composable
fun WantedScreen(
    state: JourneyUiState,
    initialCharacterId: String? = null,
    onConsumeInitialCharacter: () -> Unit = {},
    onToggleFavorite: (String, Boolean) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onOpenEpisode: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var stateFilter by remember { mutableStateOf(WantedFilterState.ALL) }
    var selectedCrew by remember { mutableStateOf<String?>(null) }
    var activeCharacter by remember(initialCharacterId) {
        mutableStateOf(initialCharacterId?.let { id -> state.characters.firstOrNull { it.id == id } })
    }
    if (initialCharacterId != null) {
        onConsumeInitialCharacter()
    }

    val spoilerMax = state.effectiveSpoilerMaxEpisode
    val crewTags = remember(state.characters) { state.characters.map { it.crewTag }.distinct() }

    val filtered = remember(state.characters, searchQuery, stateFilter, selectedCrew, spoilerMax) {
        state.characters.filter { ch ->
            val unlocked = spoilerMax >= ch.spoilerThresholdEpisode
            val matchesState = when (stateFilter) {
                WantedFilterState.ALL -> true
                WantedFilterState.DISCOVERED -> unlocked
                WantedFilterState.LOCKED -> !unlocked
                WantedFilterState.FAVORITE -> ch.isFavorite
            }
            val matchesCrew = selectedCrew == null || ch.crewTag == selectedCrew
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() || (unlocked && (
                ch.persianName.contains(q, ignoreCase = true) ||
                    ch.originalName.contains(q, ignoreCase = true) ||
                    ch.affiliation.contains(q, ignoreCase = true)
                ))
            matchesState && matchesCrew && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "صفحه وانتدها",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جست‌وجوی شخصیت یا گروه...") },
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
                    .testTag("wanted_search_input")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WantedFilterState.entries) { fs ->
                    FilterChip(
                        selected = stateFilter == fs,
                        onClick = { stateFilter = fs },
                        label = { Text(fs.label) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCrew == null,
                        onClick = { selectedCrew = null },
                        label = { Text("همه گروه‌ها") }
                    )
                }
                items(crewTags) { tag ->
                    FilterChip(
                        selected = selectedCrew == tag,
                        onClick = { selectedCrew = if (selectedCrew == tag) null else tag },
                        label = { Text(tag) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyPirateState(
                icon = Icons.Default.Search,
                title = "پوستری یافت نشد",
                tip = "فیلتر یا عبارت جست‌وجو را تغییر بده."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(165.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { ch ->
                    val unlocked = spoilerMax >= ch.spoilerThresholdEpisode
                    WantedPosterCard(
                        character = ch,
                        unlocked = unlocked,
                        onClick = { activeCharacter = ch },
                        onToggleFavorite = { onToggleFavorite(ch.id, !ch.isFavorite) }
                    )
                }
            }
        }
    }

    activeCharacter?.let { ch ->
        val freshChar = state.characters.firstOrNull { it.id == ch.id } ?: ch
        val unlocked = spoilerMax >= freshChar.spoilerThresholdEpisode
        CharacterProfileDialog(
            character = freshChar,
            unlocked = unlocked,
            onDismiss = { activeCharacter = null },
            onToggleFavorite = { onToggleFavorite(freshChar.id, !freshChar.isFavorite) },
            onSaveNote = { note -> onSaveNote(freshChar.id, note) },
            onOpenFirstAppearance = {
                activeCharacter = null
                onOpenEpisode(freshChar.firstAppearanceEpisode)
            }
        )
    }
}

@Composable
private fun WantedPosterCard(
    character: CharacterEntity,
    unlocked: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(255.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, DarkBrown.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("wanted_card_${character.id}")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_wanted_parchment),
            contentDescription = "پوستر تحت تعقیب",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (!unlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepNavy.copy(alpha = 0.86f))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "قفل اسپویل",
                        tint = BrightGold,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "پوستر قفل‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrightGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "بازگشایی در قسمت ${toPersianDigits(character.spoilerThresholdEpisode)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "WANTED",
                                fontFamily = LalezarFontFamily,
                                fontSize = 18.sp,
                                color = DarkBrown
                            )
                            Text(
                                text = "DEAD OR ALIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SepiaInk
                            )
                        }
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (character.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "علاقه‌مندی",
                                tint = if (character.isFavorite) CrimsonPirate else SepiaInk
                            )
                        }
                    }

                    // Illustrated Character Portrait
                    CharacterPortraitArt(
                        characterId = character.id,
                        avatarColorHex = character.avatarColorHex,
                        size = 82.dp,
                        unlocked = unlocked
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = character.persianName,
                        fontFamily = LalezarFontFamily,
                        fontSize = 18.sp,
                        color = DarkBrown,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = character.originalName,
                        style = MaterialTheme.typography.labelSmall,
                        color = SepiaInk,
                        maxLines = 1
                    )
                }

                Surface(
                    color = DarkBrown.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = character.bountyDisplay,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterProfileDialog(
    character: CharacterEntity,
    unlocked: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveNote: (String) -> Unit,
    onOpenFirstAppearance: () -> Unit
) {
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(character.id) { animStarted = true }
    val scale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.72f),
        label = "posterOpen"
    )
    var noteText by remember(character.id) { mutableStateOf(character.personalNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.scale(scale),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (unlocked) character.persianName else "پرونده محرمانه")
                if (unlocked) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (character.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "علاقه‌مندی",
                            tint = if (character.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        text = {
            if (!unlocked) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = BrightGold, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "این شخصیت در قسمت ${toPersianDigits(character.spoilerThresholdEpisode)} معرفی می‌شود. با ادامه تماشای انیمه یا غیرفعال‌کردن محافظ اسپویل در تنظیمات می‌توانی پرونده او را ببینی.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = TreasureGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CharacterPortraitArt(
                                characterId = character.id,
                                avatarColorHex = character.avatarColorHex,
                                size = 76.dp,
                                unlocked = unlocked
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(character.originalName, style = MaterialTheme.typography.titleSmall)
                                Text("جایزه: ${character.bountyDisplay}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("وابستگی: ${character.affiliation}", style = MaterialTheme.typography.bodySmall)
                                Text("وضعیت: ${character.status}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    OutlinedButton(onClick = onOpenFirstAppearance, modifier = Modifier.fillMaxWidth()) {
                        Text("اولین حضور: قسمت ${toPersianDigits(character.firstAppearanceEpisode)} (مشاهده قسمت)")
                    }

                    ProfileField("زندگی‌نامه", character.biography)
                    ProfileField("شخصیت", character.personality)
                    ProfileField("توانایی‌ها", character.abilities)
                    ProfileField("میوه شیطانی", character.devilFruit)
                    ProfileField("انواع هاکی", character.hakiTypes)
                    ProfileField("سبک مبارزه", character.fightingStyle)
                    ProfileField("سلاح‌ها", character.weaponsText)
                    ProfileField("روابط مهم", character.relationshipsText)
                    ProfileField("تاریخچه جایزه", character.bountyHistory)

                    Spacer(Modifier.height(4.dp))
                    Text("یادداشت شخصی درباره این شخصیت:", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = { onSaveNote(noteText.trim()) }, modifier = Modifier.fillMaxWidth()) {
                        Text("ذخیره یادداشت")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن") }
        }
    )
}

@Composable
private fun ProfileField(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
