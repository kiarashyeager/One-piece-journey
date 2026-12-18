package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonPirate
import com.example.ui.theme.DarkBrown
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.SeafoamTeal
import com.example.ui.theme.TreasureGold

/**
 * Primary Straw Hat Skull Emblem (matches Android adaptive launcher icon & splash identity).
 * Always rendered with 1:1 aspect ratio inside a crisp gold-bordered frame.
 */
@Composable
fun StrawHatSkullLogo(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 2.dp
) {
    Surface(
        modifier = modifier
            .size(size)
            .testTag("straw_hat_skull_logo"),
        shape = CircleShape,
        color = Color(0xFF0C203B),
        border = BorderStroke(borderWidth, BrightGold),
        shadowElevation = 6.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_straw_hat_skull),
            contentDescription = "نشان جمجمه کلاه حصیری وان‌پیس",
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Fit
        )
    }
}

/**
 * Exact user-uploaded ONE PIECE wordmark graphic, preserving original aspect ratio (1000:344),
 * kept visually distinct and separate from the primary Straw Hat Skull logo.
 */
@Composable
fun OnePieceWordmark(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true,
    compact: Boolean = false
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .widthIn(max = if (compact) 260.dp else 360.dp)
                .testTag("one_piece_wordmark"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ParchmentCream.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, TreasureGold.copy(alpha = 0.85f)),
                shadowElevation = 4.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_one_piece_wordmark),
                    contentDescription = "نشان رسمی ONE PIECE",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 12.dp else 18.dp,
                            vertical = if (compact) 8.dp else 10.dp
                        )
                        .aspectRatio(1000f / 344f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )
            }

            if (showSubtitle) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "ONE PIECE JOURNEY — ماجراجویی من در دنیای وان‌پیس",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Recognizable custom character portrait illustration rendered on Canvas inside aWanted-frame style badge.
 * Displays silhouette lock when spoiler-protected.
 */
@Composable
fun CharacterPortraitArt(
    characterId: String,
    avatarColorHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    unlocked: Boolean = true
) {
    val baseColor = Color(avatarColorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (unlocked) {
                    Brush.verticalGradient(
                        listOf(
                            baseColor.copy(alpha = 0.30f),
                            baseColor.copy(alpha = 0.72f),
                            DeepNavy.copy(alpha = 0.90f)
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(DeepNavy, Color(0xFF060F1D)))
                }
            )
            .border(1.5.dp, if (unlocked) DarkBrown.copy(alpha = 0.85f) else TreasureGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val headR = w * 0.24f
            val headCy = h * 0.44f

            if (!unlocked) {
                // Dark silhouette for locked spoiler characters
                drawCircle(color = Color(0xFF1A2A44), radius = headR, center = Offset(cx, headCy))
                drawArc(
                    color = Color(0xFF1A2A44),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.34f, headCy + headR * 0.75f),
                    size = Size(w * 0.68f, h * 0.55f)
                )
                return@Canvas
            }

            // Shoulders / Coat
            val coatColor = when (characterId) {
                "luffy" -> Color(0xFFD32F2F)
                "zoro" -> Color(0xFF2E7D32)
                "nami" -> Color(0xFFFF8F00)
                "usopp" -> Color(0xFF6D4C41)
                "sanji" -> Color(0xFF212121)
                "chopper" -> Color(0xFFEC407A)
                "robin" -> Color(0xFF4A148C)
                "franky" -> Color(0xFF0288D1)
                "brook" -> Color(0xFF1C1C1C)
                "jinbe" -> Color(0xFF0D47A1)
                "shanks" -> Color(0xFF263238)
                "ace" -> Color(0xFFE65100)
                "sabo" -> Color(0xFF1565C0)
                "law" -> Color(0xFFFBC02D)
                "mihawk" -> Color(0xFF4A0E2E)
                "crocodile" -> Color(0xFF3E2723)
                "doflamingo" -> Color(0xFFE91E63)
                "hancock" -> Color(0xFF880E4F)
                "whitebeard" -> Color(0xFFECEFF1)
                "kaido" -> Color(0xFF311B92)
                "big_mom" -> Color(0xFFAD1457)
                "blackbeard" -> Color(0xFF1B1B1B)
                "roger" -> Color(0xFFB71C1C)
                else -> baseColor
            }
            drawArc(
                color = coatColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.36f, headCy + headR * 0.80f),
                size = Size(w * 0.72f, h * 0.52f)
            )

            // Face / Skin
            val skinColor = when (characterId) {
                "jinbe" -> Color(0xFF4FC3F7)
                "brook" -> Color(0xFFF5F5F5)
                "chopper" -> Color(0xFFA1887F)
                "kaido" -> Color(0xFFE0B499)
                else -> Color(0xFFF6D5B0)
            }
            drawCircle(color = skinColor, radius = headR, center = Offset(cx, headCy))
            drawCircle(color = DarkBrown.copy(alpha = 0.35f), radius = headR, center = Offset(cx, headCy), style = Stroke(2f))

            // Hair & Character-Specific Signature Attributes
            drawCharacterSignature(characterId, cx, headCy, headR, w, h)
        }
    }
}

private fun DrawScope.drawCharacterSignature(
    id: String,
    cx: Float,
    headCy: Float,
    headR: Float,
    w: Float,
    h: Float
) {
    when (id) {
        "luffy" -> {
            // Black hair + Iconic Straw Hat with red band + eye scar
            drawArc(Color(0xFF1C1C1C), 170f, 200f, true, Offset(cx - headR, headCy - headR), Size(headR * 2, headR * 1.4f))
            // Hat dome
            drawArc(BrightGold, 180f, 180f, true, Offset(cx - headR * 1.05f, headCy - headR * 1.45f), Size(headR * 2.1f, headR * 1.5f))
            // Red band
            drawRect(CrimsonPirate, Offset(cx - headR * 1.0f, headCy - headR * 0.85f), Size(headR * 2.0f, headR * 0.24f))
            // Brim
            drawLine(BrightGold, Offset(cx - headR * 1.55f, headCy - headR * 0.62f), Offset(cx + headR * 1.55f, headCy - headR * 0.62f), strokeWidth = 7f, cap = StrokeCap.Round)
            // Under-eye scar
            drawLine(CrimsonPirate, Offset(cx - headR * 0.48f, headCy + headR * 0.15f), Offset(cx - headR * 0.22f, headCy + headR * 0.25f), strokeWidth = 2.5f)
        }

        "zoro" -> {
            // Spiky green hair + scar + 3 katana hilts behind
            drawLine(Color(0xFFD4AF37), Offset(w * 0.16f, h * 0.18f), Offset(w * 0.82f, h * 0.85f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFB0BEC5), Offset(w * 0.84f, h * 0.18f), Offset(w * 0.18f, h * 0.85f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawArc(Color(0xFF2E7D32), 165f, 210f, true, Offset(cx - headR * 1.05f, headCy - headR * 1.15f), Size(headR * 2.1f, headR * 1.4f))
            // Green bandana knot at forehead
            drawRect(Color(0xFF1B5E20), Offset(cx - headR, headCy - headR * 0.45f), Size(headR * 2f, headR * 0.25f))
            // Left eye vertical scar
            drawLine(DarkBrown, Offset(cx - headR * 0.36f, headCy - headR * 0.2f), Offset(cx - headR * 0.36f, headCy + headR * 0.3f), strokeWidth = 2.5f)
        }

        "nami" -> {
            // Vibrant orange flowing hair + Clima-Tact blue staff diagonal
            drawArc(Color(0xFFFF6D00), 150f, 240f, true, Offset(cx - headR * 1.15f, headCy - headR * 1.1f), Size(headR * 2.3f, headR * 1.9f))
            drawCircle(Color(0xFFFF6D00), headR * 0.4f, Offset(cx - headR * 0.9f, headCy + headR * 0.5f))
            drawCircle(Color(0xFFFF6D00), headR * 0.4f, Offset(cx + headR * 0.9f, headCy + headR * 0.5f))
            drawLine(SeafoamTeal, Offset(w * 0.85f, h * 0.14f), Offset(w * 0.85f, h * 0.9f), strokeWidth = 5f, cap = StrokeCap.Round)
        }

        "usopp" -> {
            // Curly dark hair + Sniper goggles + distinctive nose
            drawArc(Color(0xFF1C1C1C), 165f, 210f, true, Offset(cx - headR * 1.1f, headCy - headR * 1.15f), Size(headR * 2.2f, headR * 1.45f))
            // Forehead goggles
            drawCircle(BrightGold, headR * 0.32f, Offset(cx - headR * 0.42f, headCy - headR * 0.58f))
            drawCircle(BrightGold, headR * 0.32f, Offset(cx + headR * 0.42f, headCy - headR * 0.58f))
            // Nose
            drawLine(Color(0xFFE6BE94), Offset(cx, headCy + headR * 0.05f), Offset(cx + headR * 0.72f, headCy + headR * 0.12f), strokeWidth = 5f, cap = StrokeCap.Round)
        }

        "sanji" -> {
            // Blonde hair covering one eye + curly eyebrow + suit tie
            drawArc(BrightGold, 160f, 210f, true, Offset(cx - headR * 1.05f, headCy - headR * 1.12f), Size(headR * 2.1f, headR * 1.45f))
            // Swept bangs over left eye
            drawLine(BrightGold, Offset(cx + headR * 0.2f, headCy - headR * 0.8f), Offset(cx - headR * 0.55f, headCy + headR * 0.25f), strokeWidth = 8f, cap = StrokeCap.Round)
            // Tie
            drawLine(Color(0xFF1565C0), Offset(cx, headCy + headR * 0.9f), Offset(cx, h * 0.95f), strokeWidth = 6f)
        }

        "chopper" -> {
            // Reindeer antlers + iconic pink top-hat with white cross
            drawLine(DarkBrown, Offset(cx - headR * 0.9f, headCy - headR * 0.8f), Offset(cx - headR * 1.45f, headCy - headR * 1.55f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(DarkBrown, Offset(cx + headR * 0.9f, headCy - headR * 0.8f), Offset(cx + headR * 1.45f, headCy - headR * 1.55f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawRoundRect(Color(0xFFF06292), Offset(cx - headR * 0.9f, headCy - headR * 1.45f), Size(headR * 1.8f, headR * 1.0f), CornerRadius(6f, 6f))
            drawLine(Color(0xFFF06292), Offset(cx - headR * 1.35f, headCy - headR * 0.45f), Offset(cx + headR * 1.35f, headCy - headR * 0.45f), strokeWidth = 6f, cap = StrokeCap.Round)
            // Cross on hat
            drawLine(Color.White, Offset(cx - 6f, headCy - headR * 0.95f), Offset(cx + 6f, headCy - headR * 0.95f), strokeWidth = 3f)
            drawLine(Color.White, Offset(cx, headCy - headR * 0.95f - 6f), Offset(cx, headCy - headR * 0.95f + 6f), strokeWidth = 3f)
            // Blue nose
            drawCircle(Color(0xFF1E88E5), headR * 0.18f, Offset(cx, headCy + headR * 0.1f))
        }

        "robin" -> {
            // Sleek black hair + sunglasses/visor on forehead + purple flower accent
            drawArc(Color(0xFF111111), 145f, 250f, true, Offset(cx - headR * 1.15f, headCy - headR * 1.1f), Size(headR * 2.3f, headR * 2.1f))
            drawCircle(Color(0xFFBA68C8), headR * 0.28f, Offset(cx + headR * 0.85f, headCy - headR * 0.4f))
            drawRect(Color(0xFF3949AB), Offset(cx - headR * 0.85f, headCy - headR * 0.62f), Size(headR * 1.7f, headR * 0.28f))
        }

        "franky" -> {
            // Blue pompadour + sunglasses + gold star
            drawRoundRect(Color(0xFF00B0FF), Offset(cx - headR * 0.65f, headCy - headR * 1.65f), Size(headR * 1.45f, headR * 0.95f), CornerRadius(10f, 10f))
            drawRect(Color.Black, Offset(cx - headR * 0.8f, headCy - headR * 0.18f), Size(headR * 0.7f, headR * 0.35f))
            drawRect(Color.Black, Offset(cx + headR * 0.1f, headCy - headR * 0.18f), Size(headR * 0.7f, headR * 0.35f))
        }

        "brook" -> {
            // Giant Afro + Golden crown + skull teeth
            drawCircle(Color(0xFF181818), headR * 1.35f, Offset(cx, headCy - headR * 0.55f))
            drawCircle(Color.White, headR * 0.72f, Offset(cx, headCy + headR * 0.15f))
            drawCircle(Color.Black, headR * 0.18f, Offset(cx - headR * 0.26f, headCy + headR * 0.05f))
            drawCircle(Color.Black, headR * 0.18f, Offset(cx + headR * 0.26f, headCy + headR * 0.05f))
            // Mini top crown
            drawRect(BrightGold, Offset(cx - headR * 0.45f, headCy - headR * 1.85f), Size(headR * 0.9f, headR * 0.38f))
        }

        "jinbe" -> {
            // Dark topknot + curved fang + crimson Sun Pirates mark
            drawCircle(Color(0xFF1A1A1A), headR * 0.42f, Offset(cx, headCy - headR * 1.15f))
            drawArc(Color(0xFF1A1A1A), 170f, 200f, true, Offset(cx - headR, headCy - headR), Size(headR * 2f, headR * 1.1f))
            drawCircle(CrimsonPirate, headR * 0.25f, Offset(cx, headCy + headR * 1.32f))
        }

        "shanks" -> {
            // Crimson hair + 3 parallel scars over left eye
            drawArc(CrimsonPirate, 160f, 220f, true, Offset(cx - headR * 1.12f, headCy - headR * 1.15f), Size(headR * 2.24f, headR * 1.5f))
            for (i in -1..1) {
                drawLine(Color(0xFF5D0000), Offset(cx - headR * 0.55f + i * 5f, headCy - headR * 0.4f), Offset(cx - headR * 0.35f + i * 5f, headCy + headR * 0.32f), strokeWidth = 2.2f)
            }
        }

        "ace", "sabo" -> {
            // Hat + Goggles/beads + Flame aura
            val hatCol = if (id == "ace") Color(0xFFFF7043) else Color(0xFF263238)
            drawArc(Color(0xFF1C1C1C), 165f, 210f, true, Offset(cx - headR, headCy - headR), Size(headR * 2f, headR * 1.3f))
            drawRoundRect(hatCol, Offset(cx - headR * 0.9f, headCy - headR * 1.45f), Size(headR * 1.8f, headR * 0.85f), CornerRadius(8f, 8f))
            drawLine(hatCol, Offset(cx - headR * 1.45f, headCy - headR * 0.6f), Offset(cx + headR * 1.45f, headCy - headR * 0.6f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawCircle(if (id == "ace") CrimsonPirate else SeafoamTeal, headR * 0.22f, Offset(cx - headR * 0.35f, headCy - headR * 1.0f))
            drawCircle(if (id == "ace") CrimsonPirate else SeafoamTeal, headR * 0.22f, Offset(cx + headR * 0.35f, headCy - headR * 1.0f))
        }

        "law" -> {
            // White spotted winter hat + goatee
            drawArc(Color(0xFFF5F5F5), 180f, 180f, true, Offset(cx - headR * 1.15f, headCy - headR * 1.35f), Size(headR * 2.3f, headR * 1.45f))
            drawCircle(Color(0xFF212121), 5f, Offset(cx - headR * 0.55f, headCy - headR * 0.9f))
            drawCircle(Color(0xFF212121), 5f, Offset(cx + headR * 0.2f, headCy - headR * 1.05f))
            drawCircle(Color(0xFF212121), 5f, Offset(cx + headR * 0.65f, headCy - headR * 0.8f))
        }

        "mihawk" -> {
            // Wide plumed dark hat + white feather + golden hawk eyes
            drawArc(Color(0xFF1A1A1A), 180f, 180f, true, Offset(cx - headR * 0.95f, headCy - headR * 1.35f), Size(headR * 1.9f, headR * 1.2f))
            drawLine(Color(0xFF1A1A1A), Offset(cx - headR * 1.6f, headCy - headR * 0.5f), Offset(cx + headR * 1.6f, headCy - headR * 0.5f), strokeWidth = 6.5f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(cx + headR * 0.6f, headCy - headR * 1.25f), Offset(cx + headR * 1.35f, headCy - headR * 1.55f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(BrightGold, 4f, Offset(cx - headR * 0.35f, headCy - headR * 0.1f))
            drawCircle(BrightGold, 4f, Offset(cx + headR * 0.35f, headCy - headR * 0.1f))
        }

        "whitebeard" -> {
            // Iconic wide white crescent mustache + bandana
            drawArc(Color.Black, 180f, 180f, true, Offset(cx - headR, headCy - headR), Size(headR * 2f, headR * 1.1f))
            drawArc(Color.White, 15f, 150f, false, Offset(cx - headR * 1.45f, headCy + headR * 0.1f), Size(headR * 2.9f, headR * 0.7f), style = Stroke(7f, cap = StrokeCap.Round))
        }

        "kaido" -> {
            // Curved dragon horns + long wild dark mane + mustache
            drawArc(Color(0xFF151515), 140f, 260f, true, Offset(cx - headR * 1.2f, headCy - headR * 1.1f), Size(headR * 2.4f, headR * 2.0f))
            drawLine(Color(0xFFD7CCC8), Offset(cx - headR * 0.7f, headCy - headR * 0.7f), Offset(cx - headR * 1.35f, headCy - headR * 1.6f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(Color(0xFFD7CCC8), Offset(cx + headR * 0.7f, headCy - headR * 0.7f), Offset(cx + headR * 1.35f, headCy - headR * 1.6f), strokeWidth = 6f, cap = StrokeCap.Round)
        }

        "buggy" -> {
            // Blue pigtails + Pirate hat + iconic red clown nose
            drawCircle(Color(0xFF1E88E5), headR * 0.48f, Offset(cx - headR * 1.1f, headCy + headR * 0.25f))
            drawCircle(Color(0xFF1E88E5), headR * 0.48f, Offset(cx + headR * 1.1f, headCy + headR * 0.25f))
            drawArc(Color(0xFFE65100), 180f, 180f, true, Offset(cx - headR * 1.25f, headCy - headR * 1.4f), Size(headR * 2.5f, headR * 1.35f))
            drawCircle(CrimsonPirate, headR * 0.26f, Offset(cx, headCy + headR * 0.08f))
        }

        "doflamingo" -> {
            // Spiky blonde hair + pink shades + pink feather collar
            drawArc(BrightGold, 165f, 210f, true, Offset(cx - headR * 1.05f, headCy - headR * 1.15f), Size(headR * 2.1f, headR * 1.35f))
            drawLine(Color(0xFFFF4081), Offset(cx - headR * 0.8f, headCy - headR * 0.1f), Offset(cx + headR * 0.8f, headCy - headR * 0.1f), strokeWidth = 8f, cap = StrokeCap.Round)
        }

        "hancock" -> {
            // Princess hime-cut black hair + gold serpent earrings
            drawArc(Color(0xFF111111), 140f, 260f, true, Offset(cx - headR * 1.15f, headCy - headR * 1.15f), Size(headR * 2.3f, headR * 2.2f))
            drawCircle(BrightGold, headR * 0.22f, Offset(cx - headR * 0.95f, headCy + headR * 0.35f), style = Stroke(3f))
            drawCircle(BrightGold, headR * 0.22f, Offset(cx + headR * 0.95f, headCy + headR * 0.35f), style = Stroke(3f))
        }

        "roger", "blackbeard" -> {
            // Grand Captain Bicorne + Beard / Mustache
            drawArc(Color(0xFF1C1C1C), 180f, 180f, true, Offset(cx - headR * 1.4f, headCy - headR * 1.45f), Size(headR * 2.8f, headR * 1.35f))
            drawCircle(BrightGold, 6f, Offset(cx, headCy - headR * 1.05f))
            if (id == "roger") {
                drawLine(Color.Black, Offset(cx - headR * 0.95f, headCy + headR * 0.35f), Offset(cx + headR * 0.95f, headCy + headR * 0.35f), strokeWidth = 5f, cap = StrokeCap.Round)
            } else {
                drawArc(Color.Black, 0f, 180f, true, Offset(cx - headR * 0.95f, headCy + headR * 0.25f), Size(headR * 1.9f, headR * 1.1f))
            }
        }

        else -> {
            drawArc(Color(0xFF263238), 165f, 210f, true, Offset(cx - headR, headCy - headR * 1.1f), Size(headR * 2f, headR * 1.4f))
            drawCircle(BrightGold, headR * 0.22f, Offset(cx, headCy - headR * 1.05f))
        }
    }
}

/**
 * Animated pirate treasure chest graphic representing the user's Episode Bank.
 */
@Composable
fun TreasureChestGraphic(
    bankBalance: Int,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier,
    size: Dp = 82.dp
) {
    val glowAlpha = if (reducedMotion || bankBalance <= 0) {
        if (bankBalance > 0) 0.9f else 0.25f
    } else {
        val infinite = rememberInfiniteTransition(label = "chestGlow")
        val anim by infinite.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowAlpha"
        )
        anim
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Gold aura when positive
        if (bankBalance > 0) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(BrightGold.copy(alpha = 0.38f * glowAlpha), Color.Transparent)
                ),
                radius = w * 0.48f,
                center = Offset(w / 2f, h * 0.48f)
            )
        }

        // Chest body
        drawRoundRect(
            color = DarkBrown,
            topLeft = Offset(w * 0.14f, h * 0.46f),
            size = Size(w * 0.72f, h * 0.40f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Gold bands
        drawRect(
            color = TreasureGold,
            topLeft = Offset(w * 0.26f, h * 0.46f),
            size = Size(w * 0.08f, h * 0.40f)
        )
        drawRect(
            color = TreasureGold,
            topLeft = Offset(w * 0.66f, h * 0.46f),
            size = Size(w * 0.08f, h * 0.40f)
        )

        // Gold coins inside if positive
        if (bankBalance > 0) {
            val coins = bankBalance.coerceIn(1, 5)
            for (i in 0 until coins) {
                drawCircle(
                    color = BrightGold,
                    radius = w * 0.065f,
                    center = Offset(w * (0.28f + i * 0.11f), h * 0.44f)
                )
            }
        }

        // Chest lid (lifted up slightly if bank > 0)
        val lidLift = if (bankBalance > 0) -h * 0.06f else 0f
        drawRoundRect(
            color = Color(0xFF5D4037),
            topLeft = Offset(w * 0.12f, h * 0.24f + lidLift),
            size = Size(w * 0.76f, h * 0.22f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = TreasureGold,
            topLeft = Offset(w * 0.12f, h * 0.41f + lidLift),
            size = Size(w * 0.76f, h * 0.06f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Center golden lock
        drawRoundRect(
            color = BrightGold,
            topLeft = Offset(w * 0.44f, h * 0.48f),
            size = Size(w * 0.12f, h * 0.16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
