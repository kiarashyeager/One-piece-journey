package com.example.ui.screens.encyclopedia

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.IconicSceneEntity
import com.example.data.local.MovieCategory
import com.example.data.local.MovieEntity
import com.example.data.local.TechniqueCategory
import com.example.data.local.TechniqueEntity
import com.example.data.local.WeaponCategory
import com.example.data.local.WeaponEntity
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.EmptyPirateState
import com.example.ui.components.GrandLineCard
import com.example.ui.components.SpoilerLockedCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.TreasureGold
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.toPersianDigits

@Composable
fun MoviesScreen(
    state: JourneyUiState,
    onToggleWatched: (String, Boolean) -> Unit,
    onSetRating: (String, Int) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val categories = listOf(MovieCategory.THEATRICAL, MovieCategory.TV_SPECIAL, MovieCategory.OVA)
    val currentCategory = categories[selectedTab]
    val filtered = remember(state.movies, currentCategory) {
        state.movies.filter { it.category == currentCategory.name }
    }
    var detailMovie by remember { mutableStateOf<MovieEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            categories.forEachIndexed { idx, cat ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(cat.persianLabel) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { movie ->
                GrandLineCard(
                    modifier = Modifier.clickable { detailMovie = movie },
                    borderColor = if (movie.isWatched) EmeraldVictory.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleWatched(movie.id, !movie.isWatched) }) {
                            Icon(
                                imageVector = if (movie.isWatched) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "وضعیت تماشا",
                                tint = if (movie.isWatched) EmeraldVictory else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(movie.persianTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${movie.officialTitle} (${toPersianDigits(movie.releaseYear)})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text(movie.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                (1..5).forEach { star ->
                                    Icon(
                                        imageVector = if (star <= movie.personalRating) Icons.Default.Star else Icons.Default.StarOutline,
                                        contentDescription = null,
                                        tint = BrightGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "پیشنهاد: بعد از قسمت ${toPersianDigits(movie.recommendedAfterEpisode)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(onClick = { onToggleFavorite(movie.id, !movie.isFavorite) }) {
                            Icon(
                                imageVector = if (movie.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "علاقه‌مندی",
                                tint = if (movie.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    detailMovie?.let { m ->
        val fresh = state.movies.firstOrNull { it.id == m.id } ?: m
        var noteText by remember(fresh.id) { mutableStateOf(fresh.personalNote) }
        AlertDialog(
            onDismissRequest = { detailMovie = null },
            title = { Text(fresh.persianTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("${fresh.officialTitle} • ${toPersianDigits(fresh.releaseYear)}", style = MaterialTheme.typography.bodySmall)
                    Text(fresh.description, style = MaterialTheme.typography.bodyMedium)
                    Text("امتیاز شخصی:", style = MaterialTheme.typography.titleSmall)
                    Row {
                        (1..5).forEach { star ->
                            IconButton(onClick = { onSetRating(fresh.id, star) }) {
                                Icon(
                                    imageVector = if (star <= fresh.personalRating) Icons.Default.Star else Icons.Default.StarOutline,
                                    contentDescription = "امتیاز $star",
                                    tint = BrightGold
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("یادداشت شخصی فیلم") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = { onSaveNote(fresh.id, noteText.trim()) }, modifier = Modifier.fillMaxWidth()) {
                        Text("ذخیره یادداشت")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onToggleWatched(fresh.id, !fresh.isWatched)
                    detailMovie = null
                }) {
                    Text(if (fresh.isWatched) "لغو تماشا" else "ثبت تماشاشده")
                }
            },
            dismissButton = {
                TextButton(onClick = { detailMovie = null }) { Text("بستن") }
            }
        )
    }
}

@Composable
fun IconicScenesScreen(
    state: JourneyUiState,
    onToggleFavorite: (String, Boolean) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onAddCustomScene: (String, Int, String, String) -> Unit,
    onDeleteCustomScene: (String) -> Unit,
    onOpenEpisode: (Int) -> Unit
) {
    val spoilerMax = state.effectiveSpoilerMaxEpisode
    var showAddDialog by remember { mutableStateOf(false) }
    var activeScene by remember { mutableStateOf<IconicSceneEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "ثبت صحنه ماندگار جدید")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("صحنه‌های ماندگار", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text("فقط پس از رسیدن به اپیزود مربوطه باز می‌شوند تا هیجان داستان محفوظ بماند.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            items(state.scenes, key = { it.id }) { scene ->
                val unlocked = scene.isUserCreated || spoilerMax >= scene.spoilerThresholdEpisode
                if (!unlocked) {
                    SpoilerLockedCard(
                        title = "صحنه ماندگار قفل‌شده",
                        unlockEpisode = scene.spoilerThresholdEpisode
                    )
                } else {
                    GrandLineCard(
                        modifier = Modifier.clickable { activeScene = scene },
                        borderColor = TreasureGold.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(scene.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("قسمت ${toPersianDigits(scene.episodeNumber)} • ${scene.arcName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Row {
                                IconButton(onClick = { onToggleFavorite(scene.id, !scene.isFavorite) }) {
                                    Icon(
                                        imageVector = if (scene.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "علاقه‌مندی",
                                        tint = if (scene.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (scene.isUserCreated) {
                                    IconButton(onClick = { onDeleteCustomScene(scene.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف صحنه شخصی")
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(scene.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("شخصیت‌ها: ${scene.charactersText}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            AssistChip(
                                onClick = { onOpenEpisode(scene.episodeNumber) },
                                label = { Text("باز کردن قسمت") }
                            )
                        }
                    }
                }
            }
        }
    }

    activeScene?.let { sc ->
        val fresh = state.scenes.firstOrNull { it.id == sc.id } ?: sc
        var noteText by remember(fresh.id) { mutableStateOf(fresh.personalNote) }
        AlertDialog(
            onDismissRequest = { activeScene = null },
            title = { Text(fresh.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(fresh.description)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("یادداشت شخصی این صحنه") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(fresh.id, noteText.trim())
                    activeScene = null
                }) { Text("ذخیره یادداشت") }
            },
            dismissButton = {
                TextButton(onClick = { activeScene = null }) { Text("بستن") }
            }
        )
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var epText by remember { mutableStateOf((state.stats?.currentEpisodeNumber ?: 1).coerceAtLeast(1).toString()) }
        var chars by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("ثبت صحنه ماندگار شخصی") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان صحنه") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = epText,
                        onValueChange = { epText = it.filter { c -> c.isDigit() } },
                        label = { Text("شماره قسمت") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = chars, onValueChange = { chars = it }, label = { Text("شخصیت‌های درگیر") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("توضیح صحنه") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddCustomScene(
                                title.trim(),
                                (epText.toIntOrNull() ?: 1).coerceIn(1, state.preferences.totalReleasedEpisodes),
                                chars.trim().ifBlank { "نامشخص" },
                                desc.trim()
                            )
                            showAddDialog = false
                        }
                    }
                ) { Text("افزودن") }
            },
            dismissButton = { OutlinedButton(onClick = { showAddDialog = false }) { Text("انصراف") } }
        )
    }
}

@Composable
fun WeaponsScreen(
    state: JourneyUiState,
    onToggleFavorite: (String, Boolean) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onOpenCharacter: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<WeaponCategory?>(null) }
    val spoilerMax = state.effectiveSpoilerMaxEpisode
    var activeWeapon by remember { mutableStateOf<WeaponEntity?>(null) }

    val filtered = remember(state.weapons, selectedCategory) {
        if (selectedCategory == null) state.weapons else state.weapons.filter { it.category == selectedCategory!!.name }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("سلاح‌ها و تجهیزات", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه") }
                    )
                }
                items(WeaponCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.persianLabel) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { weapon ->
                val unlocked = spoilerMax >= weapon.spoilerThresholdEpisode
                if (!unlocked) {
                    SpoilerLockedCard(title = "سلاح ناشناخته", unlockEpisode = weapon.spoilerThresholdEpisode)
                } else {
                    val cat = runCatching { WeaponCategory.valueOf(weapon.category) }.getOrDefault(WeaponCategory.UNIQUE)
                    GrandLineCard(modifier = Modifier.clickable { activeWeapon = weapon }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(weapon.persianName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${weapon.originalName} • ${cat.persianLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onToggleFavorite(weapon.id, !weapon.isFavorite) }) {
                                Icon(
                                    imageVector = if (weapon.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "علاقه‌مندی",
                                    tint = if (weapon.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(weapon.specialProperties, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        AssistChip(
                            onClick = { onOpenCharacter(weapon.ownerCharacterId) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("مالک: ${weapon.ownerName}") }
                        )
                    }
                }
            }
        }
    }

    activeWeapon?.let { w ->
        val fresh = state.weapons.firstOrNull { it.id == w.id } ?: w
        var noteText by remember(fresh.id) { mutableStateOf(fresh.personalNote) }
        AlertDialog(
            onDismissRequest = { activeWeapon = null },
            title = { Text(fresh.persianName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("درجه/رده: ${fresh.grade}", style = MaterialTheme.typography.bodySmall)
                    Text("حضورهای مهم: ${fresh.importantAppearances}", style = MaterialTheme.typography.bodySmall)
                    Text("اپیزودهای مرتبط: ${fresh.relatedEpisodes}", style = MaterialTheme.typography.bodySmall)
                    Text(fresh.specialProperties)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("یادداشت شخصی سلاح") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(fresh.id, noteText.trim())
                    activeWeapon = null
                }) { Text("ذخیره یادداشت") }
            },
            dismissButton = { TextButton(onClick = { activeWeapon = null }) { Text("بستن") } }
        )
    }
}

@Composable
fun TechniquesScreen(
    state: JourneyUiState,
    onToggleFavorite: (String, Boolean) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onOpenCharacter: (String) -> Unit,
    onOpenEpisode: (Int) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<TechniqueCategory?>(null) }
    val spoilerMax = state.effectiveSpoilerMaxEpisode
    var activeTech by remember { mutableStateOf<TechniqueEntity?>(null) }

    val filtered = remember(state.techniques, selectedCategory) {
        if (selectedCategory == null) state.techniques else state.techniques.filter { it.category == selectedCategory!!.name }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("حرکت‌های خاص و تکنیک‌ها", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه") }
                    )
                }
                items(TechniqueCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.persianLabel) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { tech ->
                val unlocked = spoilerMax >= tech.spoilerThresholdEpisode
                if (!unlocked) {
                    SpoilerLockedCard(title = "تکنیک قفل‌شده", unlockEpisode = tech.spoilerThresholdEpisode)
                } else {
                    val cat = runCatching { TechniqueCategory.valueOf(tech.category) }.getOrDefault(TechniqueCategory.UNIQUE)
                    GrandLineCard(modifier = Modifier.clickable { activeTech = tech }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tech.persianName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(tech.originalName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onToggleFavorite(tech.id, !tech.isFavorite) }) {
                                Icon(
                                    imageVector = if (tech.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "علاقه‌مندی",
                                    tint = if (tech.isFavorite) CrimsonPirate else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        ClassificationBadge(text = cat.persianLabel, color = TreasureGold)
                        Spacer(Modifier.height(6.dp))
                        Text(tech.explanation, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { onOpenCharacter(tech.characterId) },
                                label = { Text("کاربر: ${tech.characterName}") }
                            )
                            AssistChip(
                                onClick = { onOpenEpisode(tech.firstEpisode) },
                                label = { Text("قسمت ${toPersianDigits(tech.firstEpisode)}") }
                            )
                        }
                    }
                }
            }
        }
    }

    activeTech?.let { t ->
        val fresh = state.techniques.firstOrNull { it.id == t.id } ?: t
        var noteText by remember(fresh.id) { mutableStateOf(fresh.personalNote) }
        AlertDialog(
            onDismissRequest = { activeTech = null },
            title = { Text(fresh.persianName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(fresh.explanation)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("یادداشت شخصی تکنیک") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(fresh.id, noteText.trim())
                    activeTech = null
                }) { Text("ذخیره یادداشت") }
            },
            dismissButton = { TextButton(onClick = { activeTech = null }) { Text("بستن") } }
        )
    }
}
