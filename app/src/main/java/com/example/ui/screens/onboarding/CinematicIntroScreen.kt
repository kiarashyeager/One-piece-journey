package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.OnePieceWordmark
import com.example.ui.components.StrawHatSkullLogo
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.TreasureGold
import com.example.util.SoundEffects
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CinematicIntroScreen(
    isMuted: Boolean,
    reducedMotion: Boolean = false,
    onToggleMute: () -> Unit,
    onFinishIntro: () -> Unit
) {
    var showMap by remember { mutableStateOf(reducedMotion) }
    var showLogo by remember { mutableStateOf(reducedMotion) }
    var showCta by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        SoundEffects.playAdventureChime(isMuted)
        if (!reducedMotion) {
            delay(450)
            showMap = true
            delay(600)
            showLogo = true
            delay(550)
            showCta = true
        }
    }

    val infinite = rememberInfiniteTransition(label = "oceanMotion")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val animatedShipBob by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shipBob"
    )
    val shipBob = if (reducedMotion) 0f else animatedShipBob

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        // Atmospheric deep blue ocean backdrop
        Image(
            painter = painterResource(id = R.drawable.img_ocean_opening),
            contentDescription = "اقیانوس بزرگ گرند لاین",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.75f),
            contentScale = ContentScale.Crop
        )

        // Deep gradient vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepNavy.copy(alpha = 0.68f),
                            OceanBlue.copy(alpha = 0.25f),
                            DeepNavy.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        // Animated gentle ocean waves at the lower third
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height
            val path1 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.45f)
                var x = 0f
                while (x <= w) {
                    val y = h * 0.45f + sin((x / w) * 3.5f * PI + wavePhase).toFloat() * 14f
                    lineTo(x, y)
                    x += 18f
                }
                lineTo(w, h)
                close()
            }
            drawPath(path1, color = OceanBlue.copy(alpha = 0.55f), style = Fill)

            val path2 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.62f)
                var x = 0f
                while (x <= w) {
                    val y = h * 0.62f + sin((x / w) * 4.2f * PI - wavePhase * 1.2f).toFloat() * 11f
                    lineTo(x, y)
                    x += 18f
                }
                lineTo(w, h)
                close()
            }
            drawPath(path2, color = DeepNavy.copy(alpha = 0.85f), style = Fill)
        }

        // Top controls: Mute & Skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DeepNavy.copy(alpha = 0.6f))
                    .testTag("intro_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "فعال‌سازی صدا" else "بی‌صدا کردن",
                    tint = BrightGold
                )
            }

            TextButton(
                onClick = {
                    SoundEffects.playCompassTick(isMuted)
                    onFinishIntro()
                },
                modifier = Modifier.testTag("intro_skip_button")
            ) {
                Text(
                    text = "رد کردن معرفی",
                    color = ParchmentCream.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Center cinematic stage
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(0.5f))

            // Emerging treasure map preview card
            AnimatedVisibility(
                visible = showMap,
                enter = fadeIn(tween(900)) + slideInVertically(tween(900)) { it / 3 }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .offset(y = shipBob.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(2.dp, TreasureGold.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_grandline_map),
                        contentDescription = "نقشه گنج گرند لاین",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepNavy.copy(alpha = 0.72f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sailing,
                            contentDescription = "کشتی دزدان دریایی",
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "نقشه گرند لاین در حال گشوده شدن است...",
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentCream
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // App Logo + Subtitle
            AnimatedVisibility(
                visible = showLogo,
                enter = fadeIn(tween(850)) + slideInVertically(tween(850)) { 30 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StrawHatSkullLogo(size = 82.dp, borderWidth = 2.5.dp)

                    Spacer(Modifier.height(12.dp))

                    OnePieceWordmark(showSubtitle = false, compact = true)

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "ماجراجویی من در دنیای وان‌پیس",
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentCream,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "«ماجراجویی بزرگ تو از اینجا آغاز می‌شود!»",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFE082),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            AnimatedVisibility(
                visible = showCta,
                enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { 40 }
            ) {
                Button(
                    onClick = {
                        SoundEffects.playAdventureChime(isMuted)
                        onFinishIntro()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("intro_start_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrightGold,
                        contentColor = DeepNavy
                    )
                ) {
                    Icon(Icons.Default.Sailing, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "شروع سفر من",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
