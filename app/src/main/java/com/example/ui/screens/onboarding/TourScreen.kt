package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AnimatedTreasureProgressBar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.TreasureGold
import com.example.util.SoundEffects
import com.example.util.toPersianDigits

private data class TourIslandStep(
    val title: String,
    val islandTag: String,
    val description: String,
    val previewHint: String,
    val icon: ImageVector,
    val imageRes: Int? = null
)

private val tourSteps = listOf(
    TourIslandStep("خانه", "جزیره ۱ — عرشه فرماندهی", "در داشبورد اصلی، درصد پیشرفت کل، قسمت‌های باقی‌مانده، آرک فعلی، وضعیت روتین روزانه و پیام انگیزشی کاپیتان را یک‌جا می‌بینی.", "پیش‌نمایش: نوار پیشرفت طلایی + کارت قسمت بعدی + وضعیت جبران روزانه", Icons.Default.Home, R.drawable.img_pirate_ship),
    TourIslandStep("قسمت‌ها", "جزیره ۲ — بایگانی اپیزودها", "فهرست کامل تمام قسمت‌های منتشرشده وان‌پیس با تفکیک کانن و فیلر، تیک زدن تکی یا گروهی و ثبت یادداشت شخصی برای هر قسمت.", "پیش‌نمایش: فیلتر آرک‌ها + جست‌وجو + ویرایشگر یادداشت هر قسمت", Icons.Default.PlayCircle),
    TourIslandStep("روتین روزانه", "جزیره ۳ — قطب‌نمای زمان‌بندی", "از ۱ تا ۱۰ قسمت در روز هدف‌گذاری کن و ببین سیستم جبران هوشمند چطور قسمت‌های اضافه یا عقب‌افتاده را متعادل می‌کند.", "پیش‌نمایش: ۱۰ کارت روتین + محاسبه‌گر هوشمند تاریخ پایان سفر", Icons.Default.Schedule),
    TourIslandStep("تقویم", "جزیره ۴ — تقویم شمسی سفر", "تقویم کامل هجری شمسی با تفکیک شفاف داده‌های تأییدشده، تخمینی و برنامه‌ریزی‌شده؛ هر روز را لمس کن و سابقه‌ات را ببین.", "پیش‌نمایش: تقویم ماهانه شمسی با نشانگرهای رنگی روزانه", Icons.Default.CalendarMonth),
    TourIslandStep("نقشه گرند لاین", "جزیره ۵ — اطلس گنج", "از آبی شرقی تا کوهستان معکوس، بهشت و دنیای جدید سفر کن و با تماشای هر آرک، جزایر تازه را روی نقشه گنج باز کن.", "پیش‌نمایش: نقشه تعاملی ۴ دریا و جزایر قفل/بازشده", Icons.Default.Map, R.drawable.img_grandline_map),
    TourIslandStep("صفحه وانتدها", "جزیره ۶ — پوسترهای تحت تعقیب", "پوسترهای کاهی شخصیت‌ها با مبلغ جایزه رسمی، بیوگرافی، میوه شیطانی، انواع هاکی و محافظت کامل از اسپویل.", "پیش‌نمایش: پوستر وینتیج تحت تعقیب + پروفایل متصل به قسمت‌ها", Icons.Default.Badge, R.drawable.img_wanted_parchment),
    TourIslandStep("صحنه‌های ماندگار", "جزیره ۷ — تالار خاطرات", "لحظه‌های حماسی و احساسی وان‌پیس که فقط پس از رسیدن به قسمت مربوطه باز می‌شوند؛ به‌علاوه امکان ثبت صحنه‌های محبوب خودت.", "پیش‌نمایش: کارت‌های سینمایی قفل‌شده تا زمان رسیدن به اپیزود", Icons.Default.AutoAwesome),
    TourIslandStep("سلاح‌ها و تجهیزات", "جزیره ۸ — زرادخانه افسانه‌ای", "دانشنامه شمشیرهای افسانه‌ای مثل یورو، انما و وادو ایچیمونجی به همراه تجهیزات ویژه و اتصال مستقیم به پروفایل مالک.", "پیش‌نمایش: دسته‌بندی شمشیرها، عصاها، سلاح‌های دوربرد و تجهیزات", Icons.Default.Security),
    TourIslandStep("حرکت‌های خاص", "جزیره ۹ — فنون نبرد و هاکی", "مجموعه تکنیک‌های نمادین از گومو گومو پیستول و سانتوریو تا گير ۵ و انواع هاکی با توضیح کامل و لینک به کاربر تکنیک.", "پیش‌نمایش: آرشیو تکنیک‌ها با دسته‌بندی فیزیکی، شمشیر و میوه شیطانی", Icons.Default.FlashOn),
    TourIslandStep("سینمایی‌ها", "جزیره ۱۰ — تالار فیلم‌های وان‌پیس", "تمام فیلم‌های سینمایی رسمی، قسمت‌های ویژه تلویزیونی و OVAها همراه با سال انتشار، امتیاز شخصی و ترتیب پیشنهادی تماشا.", "پیش‌نمایش: ۳ دسته مجزا + امتیاز ستاره‌ای + وضعیت تماشا", Icons.Default.Movie),
    TourIslandStep("لاگ‌پوز", "جزیره ۱۱ — قطب‌نمای مغناطیسی", "قطب‌نمای متحرک لاگ‌پوز که جزیره فعلی، مقصد بعدی و تعداد قسمت‌های باقی‌مانده تا جزیره جدید را بدون اسپویل نشان می‌دهد.", "پیش‌نمایش: لاگ‌پوز چرخان + نوار پیشرفت به سوی جزیره بعدی", Icons.Default.Explore),
    TourIslandStep("کشتی شخصی", "جزیره ۱۲ — اسکله ماجراجویی", "با قایق کوچک شروع کن و همگام با تماشای قسمت‌ها، کشتی شخصی‌ات را ارتقا بده و بخش‌های تازه مثل باغ نارنگی و توپ گائون را باز کن.", "پیش‌نمایش: ۶ سطح ارتقای کشتی با الهام از تاوزند سانی", Icons.Default.Sailing, R.drawable.img_pirate_ship),
    TourIslandStep("جایزه‌ها و آمار", "جزیره ۱۳ — بلی و رتبه‌های دزدان دریایی", "با هر قسمت، فیلم، هدف روزانه و یادداشت، جایزه بلی بگیر و از «دزد دریایی تازه‌کار» تا «یونکو» ارتقا پیدا کن.", "پیش‌نمایش: نمودارهای تحلیلی + نشان‌های دستاورد + سیستم رتبه", Icons.Default.WorkspacePremium),
    TourIslandStep("پرسش و پاسخ اوتاکو", "جزیره ۱۴ — آزمون‌های ۱۰ قسمتی بدون اسپویل", "با تماشای کامل هر بسته ۱۰ قسمتی، آزمون ویژه همان بازه با ۱۰ سؤال واقعی و توضیح کامل باز می‌شود.", "پیش‌نمایش: کارنامه ده‌سؤالی + بررسی پاسخ‌ها + تاریخچه آزمون‌ها", Icons.Default.Quiz),
    TourIslandStep("دستیار هوشمند وان‌پیس", "جزیره ۱۵ — دستیار یکپارچه و هوشمند سفر", "سؤالاتت را به فارسی بپرس، آمار و تقویم را مستقیم بازسازی کن، روتین را تغییر بده و گزارش‌های تصویری بگیر.", "پیش‌نمایش: ویجت‌های تعاملی داخل گفتگو + تأیید تغییرات + آفلاین/آنلاین", Icons.Default.SmartToy),
    TourIslandStep("قسمت‌های ذخیره", "جزیره ۱۶ — صندوق گنج تعادل", "هر قسمت اضافه (+۱، +۲...) به صندوق ذخیره اضافه می‌شود تا در روزهای شلوغ بتوانی با روز استراحت ذخیره از آن استفاده کنی.", "پیش‌نمایش: تراز ذخیره در خانه + نمودار صندوق گنج + دفترچه روزانه", Icons.Default.Savings),
    TourIslandStep("یادداشت‌های قسمت‌ها", "جزیره ۱۷ — یادداشت اختصاصی هر اپیزود", "در کنار هر قسمت دکمه یادداشت مستقل دارد تا نکات، تئوری‌ها و صحنه‌های محبوب همان قسمت را با تاریخ شمسی نگهداری کنی.", "پیش‌نمایش: دکمه یادداشت روی هر قسمت + صفحه جست‌وجوی یادداشت‌ها", Icons.Default.NoteAlt),
    TourIslandStep("یادداشت‌ها و علاقه‌مندی‌ها", "جزیره ۱۸ — گنجینه شخصی", "تمام تئوری‌ها، نکات مهم و موارد محبوبت از قسمت‌ها، شخصیت‌ها، سلاح‌ها و صحنه‌ها در یک آرشیو جست‌وجوپذیر نگهداری می‌شوند.", "پیش‌نمایش: دسته‌بندی علاقه‌مندی‌ها و جست‌وجوی یکپارچه یادداشت‌ها", Icons.Default.Bookmark)
)

@Composable
fun TourScreen(
    isMuted: Boolean,
    onCompleteTour: () -> Unit
) {
    // 0..13 = 14 steps, 14 = final readiness screen
    var stepIndex by remember { mutableIntStateOf(0) }
    val isFinalReady = stepIndex >= tourSteps.size
    val totalDisplaySteps = tourSteps.size + 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepNavy, OceanBlue.copy(alpha = 0.85f), DeepNavy)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: step counter & Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تور جزایر برنامه (${toPersianDigits(stepIndex + 1)} از ${toPersianDigits(totalDisplaySteps)})",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrightGold
                )
                TextButton(
                    onClick = {
                        SoundEffects.playCompassTick(isMuted)
                        onCompleteTour()
                    },
                    modifier = Modifier.testTag("tour_skip_button")
                ) {
                    Text("رد کردن تور", color = ParchmentCream.copy(alpha = 0.85f))
                }
            }

            Spacer(Modifier.height(8.dp))
            AnimatedTreasureProgressBar(progress = (stepIndex + 1f) / totalDisplaySteps.toFloat(), heightDp = 8)
            Spacer(Modifier.height(20.dp))

            // Main content card
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(targetState = stepIndex, label = "tourStep") { current ->
                    if (current < tourSteps.size) {
                        val step = tourSteps[current]
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(24.dp),
                            color = DeepNavy.copy(alpha = 0.72f),
                            border = BorderStroke(1.5.dp, TreasureGold.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = TreasureGold.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = step.islandTag,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrightGold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                // Visual preview
                                if (step.imageRes != null) {
                                    Image(
                                        painter = painterResource(id = step.imageRes),
                                        contentDescription = step.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(175.dp)
                                            .clip(RoundedCornerShape(18.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(175.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(OceanBlue.copy(alpha = 0.65f), DeepNavy)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(92.dp)
                                                .clip(CircleShape)
                                                .background(TreasureGold.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = step.icon,
                                                contentDescription = step.title,
                                                tint = BrightGold,
                                                modifier = Modifier.size(48.dp)
                                            )
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.displaySmall,
                                        color = BrightGold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = step.description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = ParchmentCream,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = OceanBlue.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = step.previewHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFFE082),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // Final readiness screen
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(24.dp),
                            color = DeepNavy.copy(alpha = 0.85f),
                            border = BorderStroke(2.dp, BrightGold)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_grandline_map),
                                    contentDescription = "ورود به گرند لاین",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(18.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(24.dp))
                                Text(
                                    text = "«آماده‌ای وارد گرند لاین بشی؟»",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = BrightGold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "در گام بعد چند سؤال کوتاه درباره سابقه تماشای وان‌پیس از تو می‌پرسیم تا تقویم شمسی، مسیر جزایر و برنامه روزانه‌ات دقیق تنظیم شود.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ParchmentCream.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Navigation Buttons (Previous / Next or Enter Adventure)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(
                        onClick = {
                            SoundEffects.playCompassTick(isMuted)
                            stepIndex--
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("tour_prev_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = ParchmentCream)
                        Spacer(Modifier.width(6.dp))
                        Text("قبلی", color = ParchmentCream)
                    }
                }

                if (!isFinalReady) {
                    Button(
                        onClick = {
                            SoundEffects.playCompassTick(isMuted)
                            stepIndex++
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp)
                            .testTag("tour_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Text("بعدی", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = {
                            SoundEffects.playUnlockFanfare(isMuted)
                            onCompleteTour()
                        },
                        modifier = Modifier
                            .weight(1.6f)
                            .height(52.dp)
                            .testTag("tour_enter_adventure_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Icon(Icons.Default.Sailing, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("ورود به ماجراجویی", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
