package com.example.ui.screens.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IslandEntity
import com.example.data.local.SeaRegion
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GrandLineCard
import com.example.ui.components.SpoilerLockedCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.TreasureGold
import com.example.ui.viewmodel.JourneyUiState
import com.example.util.toPersianDigits
import kotlin.math.roundToInt

@Composable
fun GrandLineMapScreen(
    state: JourneyUiState,
    onOpenArc: (String) -> Unit
) {
    val stats = state.stats
    val currentEp = state.effectiveSpoilerMaxEpisode
    val actualProgressEp = stats?.currentEpisodeNumber ?: 0
    val sortedIslands = remember(state.islands) { state.islands.sortedBy { it.orderIndex } }
    var selectedRegion by remember { mutableStateOf<SeaRegion?>(null) }
    var selectedIsland by remember(stats?.currentIsland) {
        mutableStateOf(stats?.currentIsland ?: sortedIslands.firstOrNull())
    }

    val filteredIslands = remember(sortedIslands, selectedRegion) {
        if (selectedRegion == null) sortedIslands else sortedIslands.filter { it.seaRegion == selectedRegion!!.name }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "نقشه تعاملی گرند لاین",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "چهار دریا، کوهستان معکوس، بهشت و دنیای جدید — جزایر با پیشرفت تو باز می‌شوند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Interactive Treasure Map Canvas
        item {
            val mapWidth = 960.dp
            val mapHeight = 310.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mapHeight)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.dp, TreasureGold.copy(alpha = 0.75f), RoundedCornerShape(20.dp))
                    .horizontalScroll(rememberScrollState())
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .width(mapWidth)
                        .height(mapHeight)
                ) {
                    val wPx = constraints.maxWidth.toFloat()
                    val hPx = constraints.maxHeight.toFloat()

                    Image(
                        painter = painterResource(id = R.drawable.img_grandline_map),
                        contentDescription = "اطلس گرند لاین",
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.85f),
                        contentScale = ContentScale.Crop
                    )

                    // Sea route dotted path
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                        for (i in 0 until sortedIslands.size - 1) {
                            val a = sortedIslands[i]
                            val b = sortedIslands[i + 1]
                            val unlocked = actualProgressEp >= b.unlockEpisode
                            drawLine(
                                color = if (unlocked) BrightGold else DeepNavy.copy(alpha = 0.5f),
                                start = Offset(a.mapX * size.width, a.mapY * size.height),
                                end = Offset(b.mapX * size.width, b.mapY * size.height),
                                strokeWidth = if (unlocked) 5f else 3f,
                                pathEffect = dash
                            )
                        }
                    }

                    // Island pins
                    sortedIslands.forEach { island ->
                        val isUnlocked = currentEp >= island.unlockEpisode
                        val isVisited = actualProgressEp >= island.unlockEpisode
                        val isCurrent = stats?.currentIsland?.id == island.id
                        val pinColor = when {
                            isCurrent -> BrightGold
                            isVisited -> EmeraldVictory
                            else -> DeepNavy.copy(alpha = 0.85f)
                        }

                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (island.mapX * wPx).roundToInt() - 22,
                                        y = (island.mapY * hPx).roundToInt() - 22
                                    )
                                }
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(pinColor.copy(alpha = 0.92f))
                                .border(
                                    2.dp,
                                    if (selectedIsland?.id == island.id) Color.White else TreasureGold,
                                    CircleShape
                                )
                                .clickable { selectedIsland = island }
                                .testTag("map_island_pin_${island.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    isCurrent -> Icons.Default.Sailing
                                    isVisited -> Icons.Default.CheckCircle
                                    else -> Icons.Default.Lock
                                },
                                contentDescription = if (isUnlocked) island.persianName else "جزیره قفل‌شده",
                                tint = if (isCurrent) DeepNavy else ParchmentCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Selected Island Info Card (Spoiler Protected!)
        selectedIsland?.let { island ->
            item {
                val isUnlocked = currentEp >= island.unlockEpisode
                val isCurrent = stats?.currentIsland?.id == island.id
                val region = runCatching { SeaRegion.valueOf(island.seaRegion) }.getOrDefault(SeaRegion.PARADISE)

                if (!isUnlocked) {
                    SpoilerLockedCard(
                        title = "جزیره ناشناخته (${region.persianLabel})",
                        unlockEpisode = island.unlockEpisode
                    )
                } else {
                    GoldAccentCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isCurrent) "موقعیت فعلی: ${island.persianName}" else island.persianName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${island.englishName} • ${region.persianLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = EmeraldVictory.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "قسمت ${toPersianDigits(island.unlockEpisode)}+",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldVictory,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(island.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { onOpenArc(island.arcId) }) {
                            Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مشاهده آرک داستانی این جزیره")
                        }
                    }
                }
            }
        }

        // Sea Region Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedRegion == null,
                        onClick = { selectedRegion = null },
                        label = { Text("کل دریاها") }
                    )
                }
                items(SeaRegion.entries) { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = if (selectedRegion == region) null else region },
                        label = { Text(region.persianLabel) }
                    )
                }
            }
        }

        // Island Directory List
        items(filteredIslands, key = { it.id }) { island ->
            val unlocked = currentEp >= island.unlockEpisode
            val visited = actualProgressEp >= island.unlockEpisode
            val isCurrent = stats?.currentIsland?.id == island.id
            val region = runCatching { SeaRegion.valueOf(island.seaRegion) }.getOrDefault(SeaRegion.PARADISE)

            GrandLineCard(
                modifier = Modifier.clickable { selectedIsland = island },
                borderColor = if (isCurrent) BrightGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = when {
                                isCurrent -> Icons.Default.Sailing
                                visited -> Icons.Default.CheckCircle
                                else -> Icons.Default.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                isCurrent -> BrightGold
                                visited -> EmeraldVictory
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (unlocked) island.persianName else "جزیره قفل‌شده #${toPersianDigits(island.orderIndex)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${region.persianLabel} • بازگشایی: قسمت ${toPersianDigits(island.unlockEpisode)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isCurrent) {
                        Text("اینجا هستی", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                    }
                }
            }
        }
    }
}
