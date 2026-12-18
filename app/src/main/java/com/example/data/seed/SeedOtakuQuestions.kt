package com.example.data.seed

import com.example.data.local.EpisodeEntity
import com.example.data.local.QuizEntity

data class OtakuQuestion(
    val id: String,
    val episodeRangeStart: Int,
    val episodeRangeEnd: Int,
    val sourceEpisode: Int,
    val difficulty: String,
    val category: String,
    val questionPersian: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationPersian: String
)

data class QuizBlockSummary(
    val blockId: String,
    val startEpisode: Int,
    val endEpisode: Int,
    val title: String,
    val isUnlocked: Boolean,
    val watchedInBlock: Int,
    val hasVerifiedQuestions: Boolean,
    val questions: List<OtakuQuestion>,
    val savedQuiz: QuizEntity?
)

object SeedOtakuQuestions {

    // Every verified 10-episode block strictly contains: 3 "ساده", 4 "متوسط", 3 "سخت"
    private val verifiedQuestionBank: List<OtakuQuestion> = listOf(
        // ==================== BLOCK 1..10 (Romance Dawn & Orange Town) ====================
        // 3 ساده (1, 2, 5), 4 متوسط (3, 4, 7, 8), 3 سخت (6, 9, 10)
        OtakuQuestion(
            id = "q_1_10_1",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 1,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "لوفی در قسمت اول درون چه چیزی از میان دریا پیدا شد و از دست دزدان دریایی آلویدا بیرون آمد؟",
            options = listOf("یک قایق شکسته", "یک بشکه چوبی", "یک صندوق گنج", "یک قفس آهنی"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۱، کوبی و افراد آلویدا بشکه‌ای را به کشتی می‌کشند که لوفی پس از غرق شدن قایقش درون آن پنهان شده بود."
        ),
        OtakuQuestion(
            id = "q_1_10_2",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 1,
            difficulty = "ساده", category = "شخصیت‌ها",
            questionPersian = "نخستین نوجوانی که لوفی در قسمت ۱ با او دوست شد و رؤیای پیوستن به نیروی دریایی را داشت که بود؟",
            options = listOf("هلمپو", "کوبی", "مورگان", "کاباجی"),
            correctIndex = 1,
            explanationPersian = "کوبی مجبور به کار اجباری روی کشتی آلویدا بود و آرزو داشت روزی افسر نیروی دریایی شود."
        ),
        OtakuQuestion(
            id = "q_1_10_3",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 2,
            difficulty = "متوسط", category = "روابط",
            questionPersian = "رورونوا زورو به چه شرطی به عنوان نخستین هم‌تیمی لوفی به او پیوست؟",
            options = listOf("دریافت نیمی از تمام گنج‌ها", "پیدا کردن تمام شمشیرهای نفرین‌شده", "اینکه لوفی مانع رؤیایش برای بهترین شمشیرزن جهان شدن نشود", "شکست دادن آلویدا"),
            correctIndex = 2,
            explanationPersian = "در قسمت ۲ و ۳، زورو پس از آزادی از پایگاه کاپیتان مورگان هشدار داد اگر لوفی مانع رسیدن او به رؤیای بزرگ‌ترین شمشیرزن جهان شود، از او جدا می‌شود."
        ),
        OtakuQuestion(
            id = "q_1_10_4",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 3,
            difficulty = "متوسط", category = "وقایع",
            questionPersian = "علت دستگیری و بسته شدن زورو به ستون چوبی در پایگاه کاپیتان مورگان چه بود؟",
            options = listOf("دزدی از انبار نیروی دریایی", "شکستن قفس و کشتن گرگ وحشی هلمپو برای نجات دختربچه‌ای بی‌گناه", "حمله به کشتی کوبی", "رد کردن پیشنهاد همکاری با باگی"),
            correctIndex = 1,
            explanationPersian = "زورو گرگ هلمپو (سورو) را که به ریکا حمله کرده بود از پا درآورد و در ازای امان شهر پذیرفت یک ماه بسته بماند."
        ),
        OtakuQuestion(
            id = "q_1_10_5",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 4,
            difficulty = "ساده", category = "روابط",
            questionPersian = "شنکس کلاه حصیری‌اش را در دهکده فوشا با چه قولی به لوفی سپرد؟",
            options = listOf("وقتی پادشاه شدی برش گردان", "وقتی دزد دریایی بزرگی شدی آن را به من برگردان", "هرگز آن را به دریا نبر", "به عنوان غنیمت نگهش دار"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۴، شنکس کلاه حصیری محبوبش را روی سر لوفی گذاشت و خواست زمانی که به دزد دریایی بزرگی تبدیل شد آن را پس بدهد."
        ),
        OtakuQuestion(
            id = "q_1_10_6",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 4,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "شنکس هنگام نجات جان لوفی از هیولای دریایی (ارباب ساحل) چه فداکاری بزرگی کرد؟",
            options = listOf("شمشیرش را برای همیشه گم کرد", "بازوی چپ خود را برای نجات لوفی از دست داد", "کشتی رد فورس را غرق کرد", "میوه شیطانی‌اش را فدا کرد"),
            correctIndex = 1,
            explanationPersian = "شنکس در لحظه آخر لوفی را از دهان هیولای دریایی نجات داد و بازوی چپش را از دست داد و گفت شرط‌بندی روی عصر جدید کرده است."
        ),
        OtakuQuestion(
            id = "q_1_10_7",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 5,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "میوه شیطانی کاپیتان باگی دلقک چه نام دارد و چه مزیت خاصی برابر زورو به او می‌داد؟",
            options = listOf("گومو گومو نو می — کش آمدن", "بارا بارا نو می — جدا شدن بخش‌های بدن و ایمنی در برابر بریدگی شمشیر", "سوکه سوکه نو می — نامرئی شدن", "موکو موکو نو می — دود"),
            correctIndex = 1,
            explanationPersian = "میوه بارا بارا نو می به باگی اجازه می‌دهد بدنش را به قطعات جداگانه تقسیم کند و حتی با ضربات شمشیر زورو زخمی نشود."
        ),
        OtakuQuestion(
            id = "q_1_10_8",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 6,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "در شهر اورنج، شهردار بودل با وجود پیری چرا مقابل باگی ایستاد؟",
            options = listOf("برای پس گرفتن طلای شخصی‌اش", "برای دفاع از شهری که چهل سال با دست‌های خودش ساخته بود", "به درخواست کاپیتان مورگان", "برای دزدیدن نقشه گرند لاین"),
            correctIndex = 1,
            explanationPersian = "شهردار بودل شهر اورنج را گنج واقعی مردمش می‌دانست و با زره و نیزه قدیمی برابر باگی ایستاد."
        ),
        OtakuQuestion(
            id = "q_1_10_9",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 8,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "علت کینه قدیمی باگی نسبت به شنکس در گذشته چه بود؟",
            options = listOf("شنکس نقشه گنج او را دزدید", "سر رسیدن ناگهانی شنکس باعث شد باگی تصادفاً میوه شیطانی را قورت دهد و نقشه گنج زیر دریایش هم به آب بیفتد", "شنکس او را به نیروی دریایی لو داد", "باگی در دوئل از شنکس شکست خورد"),
            correctIndex = 1,
            explanationPersian = "در فلاش‌بک قسمت ۸، باگی قصد داشت بارا بارا نو می را بفروشد اما با ترسیدن از شنکس آن را بلعید و نقشه گنجش به اقیانوس افتاد."
        ),
        OtakuQuestion(
            id = "q_1_10_10",
            episodeRangeStart = 1, episodeRangeEnd = 10, sourceEpisode = 10,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "چگونه باگی در نبرد نهایی شهر اورنج شکست خورد و به جزیره‌ای دیگر پرتاب شد؟",
            options = listOf("نامی قطعات بدنش را با طناب بست و لوفی با «گومو گومو نو بازوکا» او را پرتاب کرد", "زورو شمشیرهایش را در آب انداخت", "کوبی توپ کشتی را روی او شلیک کرد", "موهجی به او خیانت کرد"),
            correctIndex = 0,
            explanationPersian = "نامی بیشتر اعضای جداشده بدن باگی را محکم گره زد و لوفی تنها با باقی‌مانده دست و پا و سر باگی، ضربه بازوکا را به او زد."
        ),

        // ==================== BLOCK 11..20 (Syrup Village & Baratie Start) ====================
        // 3 ساده (1, 5, 7), 4 متوسط (2, 3, 9, 10), 3 سخت (4, 6, 8)
        OtakuQuestion(
            id = "q_11_20_1",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 11,
            difficulty = "ساده", category = "شخصیت‌ها",
            questionPersian = "خدمتکار وفادار عمارت کایا در دهکده سیروپ که در واقع کاپیتان کورو بود چه نام جعلی برای خود برگزیده بود؟",
            options = listOf("کلاهادور", "جنگو", "مری", "شام"),
            correctIndex = 0,
            explanationPersian = "کاپیتان کورو برای تصاحب ثروت کایا، خود را «کلاهادور» جا زد و سه سال نقش سرخدمتکار را بازی کرد."
        ),
        OtakuQuestion(
            id = "q_11_20_2",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 12,
            difficulty = "متوسط", category = "جزئیات",
            questionPersian = "پدر اوسوپ که تک‌تیرانداز ماهر دزدان دریایی شنکس موقرمز است چه نام دارد؟",
            options = listOf("بن بکمن", "یاسوپ", "لاکی رو", "گیسو"),
            correctIndex = 1,
            explanationPersian = "لوفی در گفتگو با اوسوپ فاش می‌کند که یاسوپ، تک‌تیرانداز ماهر کشتی شنکس، پدر اوسوپ است."
        ),
        OtakuQuestion(
            id = "q_11_20_3",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 13,
            difficulty = "متوسط", category = "وقایع",
            questionPersian = "توانایی عجیب جنگو که هنگام مبارزه با دشمنان (و گاهی خودش!) از آن استفاده می‌کرد چه بود؟",
            options = listOf("تیراندازی با تفنگ دولول", "هیپنوتیزم با حلقه آونگی", "تغییر چهره", "سم‌پاشی"),
            correctIndex = 1,
            explanationPersian = "جنگو با حلقه‌اش روی «یک، دو، جنگو!» افراد را هیپنوتیزم می‌کرد و گاهی خود را هم به خواب می‌برد."
        ),
        OtakuQuestion(
            id = "q_11_20_4",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 14,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "نقشه سه‌ساله کورو برای رسیدن به ثروت کایا در دهکده سیروپ چه بود؟",
            options = listOf("دزدیدن طلای عمارت و فرار شبانه", "حمله دزدان بلک کت، هیپنوتیزم کایا برای امضای وصیت‌نامه به نام کلاهادور و قتل او", "ازدواج اجباری در کلیسا", "فروش دهکده به نیروی دریایی"),
            correctIndex = 1,
            explanationPersian = "کورو می‌خواست خدمه قدیمی‌اش حمله کنند، جنگو کایا را برای نوشتن وصیت‌نامه هیپنوتیزم کند و خودش برای همیشه با ثروت ناپدید شود."
        ),
        OtakuQuestion(
            id = "q_11_20_5",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 17,
            difficulty = "ساده", category = "شخصیت‌ها",
            questionPersian = "نخستین کشتی واقعی خدمه کلاه حصیری که کایا و مری به آن‌ها هدیه دادند چه نام داشت؟",
            options = listOf("رد فورس", "گوئینگ مری", "موبی دیک", "ویکتوریا پانک"),
            correctIndex = 1,
            explanationPersian = "در پایان آرک دهکده سیروپ (قسمت ۱۷)، کایا کشتی کاراول «گوئینگ مری» را که طراحش مری بود به خدمه هدیه داد."
        ),
        OtakuQuestion(
            id = "q_11_20_6",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 17,
            difficulty = "سخت", category = "جزئیات",
            questionPersian = "چه کسی پرچم دزدان دریایی کلاه حصیری (جمجمه با کلاه حصیری) را پس از تلاش طنزآمیز لوفی نقاشی کرد؟",
            options = listOf("نامی", "زورو", "اوسوپ", "کایا"),
            correctIndex = 2,
            explanationPersian = "نقاشی اولیه لوفی بسیار خنده‌دار بود، بنابراین اوسوپ که طراحی‌اش خوب بود پرچم معروف را روی بادبان و پرچم کشید."
        ),
        OtakuQuestion(
            id = "q_11_20_7",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 19,
            difficulty = "ساده", category = "روابط",
            questionPersian = "دوست دوران کودکی زورو در دوجوی شیموتسوکی که زورو شمشیر «وادو ایچیمونجی» او را به ارث برد که بود؟",
            options = listOf("تاشیگی", "کوئینا", "بل‌مر", "آلویدا"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۱۹ فلاش‌بک زورو نشان می‌دهد که کوئینا رقیب و دوست او بود و پس از مرگش، پدرش شمشیر وادو ایچیمونجی را به زورو سپرد."
        ),
        OtakuQuestion(
            id = "q_11_20_8",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 19,
            difficulty = "سخت", category = "جزئیات",
            questionPersian = "کوئینا در دوجو چند بار متوالی زورو را در دوئل‌های تمرینی شکست داده بود؟",
            options = listOf("۱۰۰ بار", "۱٬۰۰۰ بار", "۲٬۰۰۱ بار", "۵۰۰ بار"),
            correctIndex = 2,
            explanationPersian = "کوئینا ۲٬۰۰۱ بار در دوئل‌های تمرینی از زورو برنده شده بود و حتی با شمشیر واقعی هم پیروز شد."
        ),
        OtakuQuestion(
            id = "q_11_20_9",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 20,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "جانی و یوساکو خدمه کلاه حصیری را به کدام رستوران شناور در آبی شرقی هدایت کردند تا آشپز پیدا کنند؟",
            options = listOf("بار بلومون", "رستوران دریایی باراتیه", "کشتی اسموکر", "پارک آرلانگ"),
            correctIndex = 1,
            explanationPersian = "جانی و یوساکو (شکارچیان جایزه همراه قدیمی زورو) خدمه را به رستوران دریایی باراتیه راهنمایی کردند."
        ),
        OtakuQuestion(
            id = "q_11_20_10",
            episodeRangeStart = 11, episodeRangeEnd = 20, sourceEpisode = 20,
            difficulty = "متوسط", category = "وقایع",
            questionPersian = "لوفی به خاطر کدام حادثه در قسمت ۲۰ مجبور شد به عنوان پیشخدمت در رستوران باراتیه کار کند؟",
            options = listOf("پولی برای پرداخت صورت‌حساب نداشت", "توپ کشتی هنگام دفع حمله نیروی دریایی به اتاق سرآشپز زف آسیب زد", "غذاهای آشپزخانه را دزدید", "کشتی گوئینگ مری غرق شد"),
            correctIndex = 1,
            explanationPersian = "لوفی هنگام منحرف کردن گلوله توپ ستوان فولبادی، سقف اتاق زف را خراب کرد و باید خسارتش را با یک سال کار در باراتیه می‌پرداخت."
        ),

        // ==================== BLOCK 21..30 (Baratie & Mihawk & Don Krieg) ====================
        // 3 ساده (1, 3, 7), 4 متوسط (2, 4, 6, 8), 3 سخت (5, 9, 10)
        OtakuQuestion(
            id = "q_21_30_1",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 21,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "سانجی در اولین برخوردش با گین گرسنه از دزدان دریایی دان کریگ چه رفتاری نشان داد؟",
            options = listOf("او را بیرون انداخت", "با وجود بی‌اعتباری‌اش یک بشقاب غذای گرم رایگان به او داد", "او را به نیروی دریایی تحویل داد", "از او پول دو برابر گرفت"),
            correctIndex = 1,
            explanationPersian = "سانجی معتقد است هیچ فرد گرسنه‌ای در دریا نباید گرسنه بماند، حتی اگر دشمن باشد."
        ),
        OtakuQuestion(
            id = "q_21_30_2",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 23,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "لقب معروف سرآشپز زف در دوران دزدی دریایی و دلیل این لقب چه بود؟",
            options = listOf("زف دست‌طلایی — به خاطر ثروتش", "زف پاسرخ (Red Leg) — به خاطر آغشته شدن کفشش به خون دشمنان از ضربات پا", "زف چشم‌عقاب — به خاطر دید قوی", "زف آهنین — به خاطر زرهش"),
            correctIndex = 1,
            explanationPersian = "زف در گرند لاین فقط با ضربات پا می‌جنگید تا دستان آشپزی‌اش آسیبی نبیند و به «زف پاسرخ» مشهور بود."
        ),
        OtakuQuestion(
            id = "q_21_30_3",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 24,
            difficulty = "ساده", category = "شخصیت‌ها",
            questionPersian = "کدام جنگسالار دریا ناوگان ۵۰ کشتی دان کریگ را در گرند لاین نابود کرد و تا باراتیه تعقیبش نمود؟",
            options = listOf("سر کروکودایل", "دراکیول میهاوک", "بارتولومیو کوما", "جینبه"),
            correctIndex = 1,
            explanationPersian = "میهاوک چشمان‌عقاب، بزرگ‌ترین شمشیرزن جهان، ناوگان کریگ را فقط برای گذراندن وقت نابود کرده بود."
        ),
        OtakuQuestion(
            id = "q_21_30_4",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 24,
            difficulty = "متوسط", category = "جزئیات",
            questionPersian = "میهاوک در ابتدای دوئالش با زورو ابتدا از چه وسیله‌ای به عنوان سلاح استفاده کرد؟",
            options = listOf("شمشیر بزرگ یورو", "یک چاقوی بسیار کوچک آویزان به گردن", "شمشیر چوبی", "فقط دست خالی"),
            correctIndex = 1,
            explanationPersian = "میهاوک با تحقیر محترمانه گفت شکار خرگوش نیازی به توپ ندارد و ابتدا با چاقوی کوچک صلیبی گردنش با سه شمشیر زورو جنگید."
        ),
        OtakuQuestion(
            id = "q_21_30_5",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 24,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "دو شمشیر دیگر زورو به جز «وادو ایچیمونجی» در دوئل مقابل میهاوک چه سرنوشتی پیدا کردند؟",
            options = listOf("به دریا افتادند", "توسط ضربه شمشیر سیاه یورو شکستند", "نامی آن‌ها را برداشت", "میهاوک آن‌ها را برد"),
            correctIndex = 1,
            explanationPersian = "ضربه نهایی میهاوک دو کاتانای معمولی زورو را شکست، اما وادو ایچیمونجی سالم ماند و زورو قسم خورد دیگر هرگز نبازد."
        ),
        OtakuQuestion(
            id = "q_21_30_6",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 26,
            difficulty = "متوسط", category = "روابط",
            questionPersian = "زف در جزیره سنگی وسط دریا هنگام گرسنگی چگونه جان سانجی کودک را نجات داد؟",
            options = listOf("ماهیگیری می‌کرد", "تمام کیسه غذا را به سانجی داد و کیسه پر از گنج طلا را برای خودش نگه داشت", "با کشتی نیروی دریایی تماس گرفت", "میوه شیطانی پیدا کرد"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۲۶ مشخص می‌شود زف کل غذا را به سانجی داد تا زنده بماند و خودش روزهای طولانی بدون غذا سر کرد."
        ),
        OtakuQuestion(
            id = "q_21_30_7",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 26,
            difficulty = "ساده", category = "جزئیات",
            questionPersian = "رؤیای مشترک سانجی و زف چیست؟",
            options = listOf("یافتن آل بلو (All Blue)", "ساخت بهترین رستوران روی زمین", "یافتن وان‌پیس", "شکست میهاوک"),
            correctIndex = 0,
            explanationPersian = "آل بلو دریای افسانه‌ای است که ماهی‌های هر چهار دریای جهان در آن جمع می‌شوند."
        ),
        OtakuQuestion(
            id = "q_21_30_8",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 28,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "نام زره طلایی و سلاح اصلی دان کریگ چیست؟",
            options = listOf("زره ووتز استیل همراه با نیزه جنگی انفجاری و گاز سمی MH5", "زره کایروسکی", "لباس جِرما", "چکش صد تنی"),
            correctIndex = 0,
            explanationPersian = "دان کریگ به جای مهارت، به زره فولادی سنگین، گاز سمی MH5 و نیزه انفجاری متکی بود."
        ),
        OtakuQuestion(
            id = "q_21_30_9",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 29,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "گین هنگامی که دان کریگ بمب گاز سمی MH5 را شلیک کرد چه فداکاری غیرمنتظره‌ای انجام داد؟",
            options = listOf("به لوفی شلیک کرد", "ماسک ضدگاز خود را به لوفی و سانجی داد و سم را تنفس کرد", "رستوران را ترک کرد", "سلاح کریگ را دزدید"),
            correctIndex = 1,
            explanationPersian = "گین به دلیل احترام به انسانیت سانجی نتوانست او را بکشد و حتی هنگام حمله شیمیایی کاپیتانش ماسکش را به دیگری داد."
        ),
        OtakuQuestion(
            id = "q_21_30_10",
            episodeRangeStart = 21, episodeRangeEnd = 30, sourceEpisode = 30,
            difficulty = "سخت", category = "ترتیب زمانی",
            questionPersian = "در جریان حوادث باراتیه، نامی چرا کشتی گوئینگ مری را به تنهایی ترک کرده بود و به کجا رفت؟",
            options = listOf("قصد داشت با گنج‌ها به دهکده کوکویاشی و پیش آرلانگ برگردد", "توسط میهاوک اسیر شده بود", "به دنبال زورو رفته بود", "به شهر اورنج برگشته بود"),
            correctIndex = 0,
            explanationPersian = "نامی با گنج‌های کشتی به سمت جزیره کنومی (دهکده کوکویاشی) رفت تا مبلغ ۱۰۰ میلیون بلی خرید آزادی دهکده‌اش را کامل کند."
        ),

        // ==================== BLOCK 31..40 (Arlong Park Part 1) ====================
        // 3 ساده (1, 3, 5), 4 متوسط (2, 4, 7, 9), 3 سخت (6, 8, 10)
        OtakuQuestion(
            id = "q_31_40_1",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 31,
            difficulty = "ساده", category = "شخصیت‌ها",
            questionPersian = "آرلانگ و فرماندهانش از چه نژادی بودند؟",
            options = listOf("غول‌ها", "ماهی‌انسان‌ها (فیش‌من)", "مینک‌ها", "دورف‌ها"),
            correctIndex = 1,
            explanationPersian = "دزدان دریایی آرلانگ از فیش‌من‌هایی بودند که خودشان را برتر از انسان‌ها می‌دانستند."
        ),
        OtakuQuestion(
            id = "q_31_40_2",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 32,
            difficulty = "متوسط", category = "وقایع",
            questionPersian = "افسر نیروی دریایی دودوزه‌بازی که با آرلانگ تبانی کرده بود و گنج جمع‌آوری‌شده نامی را مصادره کرد که بود؟",
            options = listOf("کاپیتان اسموکر", "کاپیتان نیزومی (موش)", "مورگان", "فولبادی"),
            correctIndex = 1,
            explanationPersian = "کاپیتان نیزومی با رشوه گرفتن از آرلانگ، کل ۹۳ میلیون بلی پس‌انداز هشت‌ساله نامی را توقیف کرد."
        ),
        OtakuQuestion(
            id = "q_31_40_3",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 35,
            difficulty = "ساده", category = "روابط",
            questionPersian = "مادرخوانده فداکار نامی و نوجیکو که در باغ نارنگی دهکده کوکویاشی زندگی می‌کرد چه نام داشت؟",
            options = listOf("بل‌مر (Bell-mère)", "کایا", "کورهه‌آ", "الودا"),
            correctIndex = 0,
            explanationPersian = "بل‌مر یک تفنگدار سابق نیروی دریایی بود که نامی و نوجیکو را پس از جنگ به فرزندی پذیرفت."
        ),
        OtakuQuestion(
            id = "q_31_40_4",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 36,
            difficulty = "متوسط", category = "جزئیات",
            questionPersian = "چند میلیون بلی برای خرید آزادی دهکده کوکویاشی طبق قرارداد نامی و آرلانگ لازم بود؟",
            options = listOf("۱۰ میلیون بلی", "۵۰ میلیون بلی", "۱۰۰ میلیون بلی", "۳۰۰ میلیون بلی"),
            correctIndex = 2,
            explanationPersian = "آرلانگ شرط گذاشته بود اگر نامی ۱۰۰ میلیون بلی بیاورد دهکده را می‌فروشد، اما بعد با نیزومی دسیسه کرد."
        ),
        OtakuQuestion(
            id = "q_31_40_5",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 37,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "لوفی پس از شنیدن جمله مشهور نامی «لوفی، کمکم کن!» چه کاری انجام داد؟",
            options = listOf("پول را به او برگرداند", "کلاه حصیری‌اش را روی سر نامی گذاشت و با صدای بلند گفت: معلومه که کمک می‌کنم!", "آرلانگ را به باراتیه دعوت کرد", "قایق را آماده فرار کرد"),
            correctIndex = 1,
            explanationPersian = "قسمت ۳۷ یکی از ماندگارترین صحنه‌های کل وان‌پیس را دارد: گذاشتن کلاه روی سر نامی و پیاده‌روی خدمه به سوی پارک آرلانگ."
        ),
        OtakuQuestion(
            id = "q_31_40_6",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 38,
            difficulty = "سخت", category = "جزئیات",
            questionPersian = "چرا پاهای لوفی در نبرد پارک آرلانگ درون زمین سنگی گیر افتاد و به استخر سقوط کرد؟",
            options = listOf("حمله موهومو", "تکنیک گومو گومو نو فرفره بدون بلد بودن نحوه بیرون کشیدن پاها پس از کوبیدن", "تله هاچی", "کوروئوبی او را در بتون انداخت"),
            correctIndex = 1,
            explanationPersian = "لوفی برای تقلید فرفره زدن گاو دریایی پاهایش را در سنگ کوبید و آرلانگ قطعه سنگ را شکست و او را به استخر انداخت."
        ),
        OtakuQuestion(
            id = "q_31_40_7",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 39,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "زورو در پارک آرلانگ با کدام فیش‌منِ هشت‌پا و شمشیرزنِ شش‌شمشیر مبارزه کرد؟",
            options = listOf("چو", "کوروئوبی", "هاچی (هاتچان)", "جینبه"),
            correctIndex = 2,
            explanationPersian = "هاچی با شش شمشیر سبک روکوتوریو مقابل زورو قرار گرفت که با وجود زخم عمیق میهاوک، او را شکست داد."
        ),
        OtakuQuestion(
            id = "q_31_40_8",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 36,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "چرا بل‌مر با وجود نداشتن پول کافی برای خودش و دخترانش تسلیم خواست آرلانگ برای انکار فرزندانش نشد؟",
            options = listOf("گنزو اجازه نداد", "چون نمی‌توانست حتی با زبان، رابطه‌اش را به عنوان مادر با نامی و نوجیکو انکار کند", "منتظر نیروی دریایی بود", "پولش را پنهان کرده بود"),
            correctIndex = 1,
            explanationPersian = "بل‌مر با ۱۰۰ هزار بلی فقط می‌توانست سهم خودش را بدهد، اما آن را سهم نامی و نوجیکو اعلام کرد و گفت نمی‌تواند مادر بودنش را انکار کند."
        ),
        OtakuQuestion(
            id = "q_31_40_9",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 40,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "اوسوپ در نبرد تک‌به‌تک پارک آرلانگ مقابل کدام افسر آرلانگ ایستادگی کرد و پیروز شد؟",
            options = listOf("کوروئوبی", "چو", "هاچی", "مومو"),
            correctIndex = 1,
            explanationPersian = "اوسوپ با وجود ترس، به جای فرار بازگشت و چو را با گلوله فلفل تند، سس تند و چکش اوسوپ شکست داد."
        ),
        OtakuQuestion(
            id = "q_31_40_10",
            episodeRangeStart = 31, episodeRangeEnd = 40, sourceEpisode = 40,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "سانجی در قسمت ۴۰ چگونه برتری زیرآبی کوروئوبی در کاراته ماهی‌انسان‌ها را از بین برد؟",
            options = listOf("او را به بیرون استخر کشاند", "با فوت کردن هوا به درون آبشش‌های کوروئوبی باعث ترکیدن مجرا و مجبور شدن او به صعود به سطح آب شد", "از چاقوی آشپزخانه استفاده کرد", "کمک زورو را گرفت"),
            correctIndex = 1,
            explanationPersian = "سانجی با هوشمندی آبشش کوروئوبی را با فوت کردن هدف قرار داد و سپس روی خشکی با ضربات متوالی پا کارش را تمام کرد."
        ),

        // ==================== BLOCK 41..50 (Arlong Park Finale & Loguetown) ====================
        // 3 ساده (2, 4, 6), 4 متوسط (1, 3, 7, 9), 3 سخت (5, 8, 10)
        OtakuQuestion(
            id = "q_41_50_1",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 42,
            difficulty = "متوسط", category = "جزئیات",
            questionPersian = "نام شمشیر بزرگ اره‌مانند آرلانگ که در نبرد نهایی مقابل لوفی به کار برد چه بود؟",
            options = listOf("یورو", "کیریباچی (Kiri-bachi)", "شودای کیتتسو", "جیته"),
            correctIndex = 1,
            explanationPersian = "آرلانگ از شمشیر دندانه‌دار عظیم کیریباچی در طبقه بالای برج آرلانگ پارک استفاده کرد."
        ),
        OtakuQuestion(
            id = "q_41_50_2",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 43,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "لوفی در طبقه آخر برج آرلانگ پارک وقتی اتاق نقشه‌کشی نامی و قلم خون‌آلودش را دید چه کرد؟",
            options = listOf("نبرد را متوقف کرد", "تمامی مبلمان و ابزار اسارت نامی را خرد کرد و با گومو گومو نو تبر کل برج را فرو ریخت", "با آرلانگ صلح کرد", "فقط نقشه‌ها را برداشت"),
            correctIndex = 1,
            explanationPersian = "لوفی متوجه رنج هشت‌ساله نامی در آن اتاق شد و با یک ضربه تبر از بالا تا پایین کل پارک آرلانگ را نابود کرد."
        ),
        OtakuQuestion(
            id = "q_41_50_3",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 44,
            difficulty = "متوسط", category = "جزئیات",
            questionPersian = "نامی پیش از ترک دهکده کوکویاشی برای همیشه، طرح خالکوبی جدید روی شانه‌اش را چه انتخاب کرد؟",
            options = listOf("مرجان دریایی", "فرفره و نارنگی (به یاد بل‌مر و گنزو)", "لنگر کشتی", "پرچم کلاه حصیری"),
            correctIndex = 1,
            explanationPersian = "پزشک دهکده (ناکو) نشان آرلانگ را با طرح نارنگی (نماد بل‌مر) و فرفره (نماد گنزو) جایگزین کرد."
        ),
        OtakuQuestion(
            id = "q_41_50_4",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 45,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "نخستین جایزه (وانتد) رسمی مانکی دی. لوفی پس از شکست آرلانگ چقدر اعلام شد؟",
            options = listOf("۱۰٬۰۰۰٬۰۰۰ بلی", "۳۰٬۰۰۰٬۰۰۰ بلی", "۶۰٬۰۰۰٬۰۰۰ بلی", "۱۰۰٬۰۰۰٬۰۰۰ بلی"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۴۵ نخستین پوستر تحت تعقیب لوفی با مبلغ ۳۰ میلیون بلی در سراسر جهان پخش شد (بالاترین جایزه آبی شرقی)."
        ),
        OtakuQuestion(
            id = "q_41_50_5",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 45,
            difficulty = "سخت", category = "روابط",
            questionPersian = "میهاوک پس از صدور اولین پوستر تحت تعقیب ۳۰ میلیون بلی لوفی، آن را شخصاً برای نشان دادن به کدام دزد دریایی برد؟",
            options = listOf("کاپیتان باگی", "شنکس موقرمز", "اسموکر", "کاپیتان کورو"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۴۵ میهاوک به جزیره محل اقامت شنکس می‌رود و با نشان دادن پوستر لوفی باعث می‌شود شنکس جشن بزرگی برپا کند."
        ),
        OtakuQuestion(
            id = "q_41_50_6",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 48,
            difficulty = "ساده", category = "شخصیت‌ها",
            questionPersian = "لوگ‌تاون به عنوان «شهر آغاز و پایان» میزبان چه رویداد تاریخی‌ای بود؟",
            options = listOf("ساخت اولین کشتی نیروی دریایی", "تولد و اعدام گلد راجر (پادشاه دزدان دریایی)", "جنگ مارین‌فورد", "ورود به دنیای جدید"),
            correctIndex = 1,
            explanationPersian = "گلد راجر در لوگ‌تاون متولد شد و ۲۲ سال پیش در میدان همین شهر اعدام شد."
        ),
        OtakuQuestion(
            id = "q_41_50_7",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 48,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "نام افسر نیروی دریایی لوگ‌تاون که قدرت میوه شیطانی لوگیای دود (موکو موکو نو می) را دارد چیست؟",
            options = listOf("سنگوکو", "اسموکر", "آئوکیجی", "تاشیگی"),
            correctIndex = 1,
            explanationPersian = "کاپیتان اسموکر محافظ لوگ‌تاون است و با لوگیا دود هیچ دزد دریایی‌ای را رها نمی‌کرد."
        ),
        OtakuQuestion(
            id = "q_41_50_8",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 49,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "زورو چگونه مالک اسلحه‌فروشی لوگ‌تاون (ایپون‌ماتسو) را متقاعد کرد که «ساندای کیتتسو» و «یوباشیری» را رایگان به او بدهد؟",
            options = listOf("با تهدید شمشیر", "شمشیر نفرین‌شده ساندای کیتتسو را به هوا پرتاب کرد و دستش را زیر آن گرفت تا شانسش را برابر نفرین بسنجد", "نامی با او معامله کرد", "اسموکر میانجیگری کرد"),
            correctIndex = 1,
            explanationPersian = "شمشیر ساندای کیتتسو دور بازوی زورو چرخید و بدون بریدن دستش در زمین فرو رفت؛ ایپون‌ماتسو با دیدن شجاعتش بهترین شمشیر مغازه‌اش را هم به او هدیه داد."
        ),
        OtakuQuestion(
            id = "q_41_50_9",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 49,
            difficulty = "متوسط", category = "روابط",
            questionPersian = "دختر شمشیرزن نیروی دریایی که شباهت عجیبی به کوئینا داشت و در لوگ‌تاون با زورو روبه‌رو شد کیست؟",
            options = listOf("هینا", "تاشیگی", "کالفا", "پلی"),
            correctIndex = 1,
            explanationPersian = "تاشیگی ستوان زیردست اسموکر است که آرزوی جمع‌آوری شمشیرهای افسانه‌ای از دست دزدان را دارد."
        ),
        OtakuQuestion(
            id = "q_41_50_10",
            episodeRangeStart = 41, episodeRangeEnd = 50, sourceEpisode = 47,
            difficulty = "سخت", category = "شخصیت‌ها",
            questionPersian = "دشمن نخستین لوفی یعنی آلویدا پس از اتحاد با باگی چه تغییری به کمک میوه شیطانی «سوبه سوبه نو می» کرده بود؟",
            options = listOf("می‌توانست پرواز کند", "پوست و اندامش کاملاً لغزنده شده بود به طوری که ضربات از رویش سر می‌خوردند", "به اژدها تبدیل می‌شد", "بدنش به دود تبدیل می‌شد"),
            correctIndex = 1,
            explanationPersian = "آلویدا با خوردن میوه لغزنده (Sube Sube no Mi) ظاهرش تغییر کرده بود و حملات فیزیکی از روی پوستش سر می‌خوردند."
        ),

        // ==================== BLOCK 51..60 (Loguetown Climax & Warship Island) ====================
        // 3 ساده (1, 2, 4), 4 متوسط (3, 5, 7, 8), 3 سخت (6, 9, 10)
        OtakuQuestion(
            id = "q_51_60_1",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 52,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "وقتی باگی شمشیر را بالای سر لوفی روی سکوی اعدام لوگ‌تاون گرفت، لوفی چه واکنشی نشان داد؟",
            options = listOf("فریاد کمک کشید", "لبخند زد و گفت: ببخشید، من مُردم!", "بدنش را تکه‌تکه کرد", "گریه کرد"),
            correctIndex = 1,
            explanationPersian = "اسموکر با دیدن لبخند لوفی پیش از مرگ، دقیقاً به یاد لبخند گلد راجر روی همان سکو افتاد."
        ),
        OtakuQuestion(
            id = "q_51_60_2",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 52,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "درست در لحظه فرود شمشیر باگی روی سکوی اعدام، چه اتفاقی جان لوفی را نجات داد؟",
            options = listOf("حمله زورو", "اصابت صاعقه ناگهانی به سکوی اعدام", "دخالت شنکس", "فروریختن برج ساعت"),
            correctIndex = 1,
            explanationPersian = "صاعقه‌ای سهمگین سکو را زد و باگی را بیهوش کرد، در حالی که لوفیِ لاستیکی سالم بیرون آمد."
        ),
        OtakuQuestion(
            id = "q_51_60_3",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 53,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "مرد مرموز با شنل سبز که دست اسموکر را در لوگ‌تاون گرفت و با طوفان به فرار کلاه حصیری‌ها کمک کرد که بود؟",
            options = listOf("شنکس", "دراگون", "گارپ", "ریلی"),
            correctIndex = 1,
            explanationPersian = "مانکی دی. دراگون در قسمت ۵۳ اسموکر را متوقف کرد و گفت: «دزد دریایی؟ اشکالی ندارد!»"
        ),
        OtakuQuestion(
            id = "q_51_60_4",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 53,
            difficulty = "ساده", category = "وقایع",
            questionPersian = "اعضای خدمه هنگام ترک لوگ‌تاون و پیش از حرکت به سمت کوهستان معکوس پاهایشان را روی چه چیزی گذاشتند و عهد بستند؟",
            options = listOf("سکان کشتی", "یک بشکه چوبی", "پرچم کشتی", "لنگر"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۵۳ لوفی، زورو، نامی، اوسوپ و سانجی پایشان را روی بشکه گذاشتند و رؤیاهایشان را فریاد زدند."
        ),
        OtakuQuestion(
            id = "q_51_60_5",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 54,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "در خط داستانی جزیره ناو جنگی، دختری که می‌توانست با حیوانات صحبت کند و با خدمه همراه شد که بود؟",
            options = listOf("ویوی", "آپیس", "کارینا", "موچا"),
            correctIndex = 1,
            explanationPersian = "آپیس با قدرت میوه هیسو هیسو نو می با ریو (اژدهای هزارساله) ارتباط می‌گرفت."
        ),
        OtakuQuestion(
            id = "q_51_60_6",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 55,
            difficulty = "سخت", category = "جزئیات",
            questionPersian = "اسم اژدهای سالخورده‌ای که در غار جزیره ناو جنگی پنهان شده بود چیست؟",
            options = listOf("مومونوسوکه", "ریو (پدربزرگ ریو)", "کایدو", "سزار"),
            correctIndex = 1,
            explanationPersian = "ریو اژدهای هزارساله‌ای بود که باید به لانه گمشده اژدهاها برمی‌گشت."
        ),
        OtakuQuestion(
            id = "q_51_60_7",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 56,
            difficulty = "متوسط", category = "شخصیت‌ها",
            questionPersian = "مزدور همکار نیروی دریایی با ناخن‌های برنده (اریک داس‌دار) برای چه دنبال اژدها می‌گشت؟",
            options = listOf("برای سواری گرفتن", "یافتن استخوان اژدها برای ساخت اکسیر جاودانگی (ریوگوتسو)", "فروش به باگی", "انتقام از آپیس"),
            correctIndex = 1,
            explanationPersian = "اریک و دریادار نلسون به دنبال استخوان افسانه‌ای اژدهای هزارساله بودند."
        ),
        OtakuQuestion(
            id = "q_51_60_8",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 52,
            difficulty = "متوسط", category = "جزئیات",
            questionPersian = "چرا سلاح جیته (Jitte) کاپیتان اسموکر در لوگ‌تاون توانست قدرت لاستیکی لوفی را از کار بیندازد؟",
            options = listOf("آغشته به سم بود", "نوک آن از سنگ دریا (کایروسکی) ساخته شده که انرژی دریا دارد", "جنس آن از طلا بود", "قدرت هاکی پادشاهی داشت"),
            correctIndex = 1,
            explanationPersian = "اسموکر توضیح داد نوک سلاحش از سنگ دریا (کایروسکی) ساخته شده و دقیقاً مثل دریا قدرت کاربران میوه شیطانی را خنثی می‌کند."
        ),
        OtakuQuestion(
            id = "q_51_60_9",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 60,
            difficulty = "سخت", category = "وقایع",
            questionPersian = "لانه واقعی اژدهاها و تولد دوباره ریو در کجا رخ داد؟",
            options = listOf("در اعماق دریا زیر جزیره لاست که همزمان با بالا آمدن زمین ظاهر شد", "در اسکای‌پیا", "در واتر سون", "در لوگ‌تاون"),
            correctIndex = 0,
            explanationPersian = "جزیره گمشده لاست پس از هزار سال از زیر آب سر برآورد و اژدهای جدید پس از درگذشت ریو به دنیا آمد."
        ),
        OtakuQuestion(
            id = "q_51_60_10",
            episodeRangeStart = 51, episodeRangeEnd = 60, sourceEpisode = 55,
            difficulty = "سخت", category = "جزئیات",
            questionPersian = "منطقه دریایی خطرناک اطراف گرند لاین که هیچ بادی در آن نمی‌وزد و لانه هیولاهای غول‌پیکر دریایی است چه نام دارد؟",
            options = listOf("رد لاین", "کالم بلت (Calm Belt / کمربند آرام)", "میشلین", "دریای شرقی"),
            correctIndex = 1,
            explanationPersian = "در قسمت ۵۵ هنگام خروج تصادفی کشتی از مسیر، نامی هشدار داد وارد کمربند آرام (Calm Belt) شده‌اند؛ جایی که تنها راه امن ورود به گرند لاین عبور از کوهستان معکوس است."
        )
    )

    val supportedBlocks: List<Pair<Int, Int>> by lazy {
        verifiedQuestionBank
            .map { it.episodeRangeStart to it.episodeRangeEnd }
            .distinct()
            .sortedBy { it.first }
    }

    fun getQuestionsForBlock(startEp: Int, endEp: Int): List<OtakuQuestion> {
        return verifiedQuestionBank
            .filter { it.episodeRangeStart == startEp && it.episodeRangeEnd == endEp }
            .distinctBy { it.id }
            .take(10)
    }

    /**
     * Generates all unlocked/locked 10-episode quiz blocks STRICTLY up to verified watched blocks.
     * Never asks about unwatched episodes and never fabricates questions when a block lacks
     * 10 verified questions.
     */
    fun buildQuizBlocks(
        episodes: List<EpisodeEntity>,
        savedQuizzes: List<QuizEntity>,
        maxReleasedEpisodes: Int
    ): List<QuizBlockSummary> {
        val epMap = episodes.associateBy { it.episodeNumber }
        val quizMap = savedQuizzes.associateBy { it.id }
        val maxWatchedEp = episodes.filter { it.isWatched && it.episodeNumber <= maxReleasedEpisodes }
            .maxOfOrNull { it.episodeNumber } ?: 0

        val highestBlockEnd = maxOf(
            ((maxWatchedEp + 9) / 10) * 10,
            10
        ).coerceAtMost(((maxReleasedEpisodes) / 10) * 10)

        val blockStarts = (1..highestBlockEnd step 10).toList()
        return blockStarts.map { start ->
            val end = start + 9
            val blockEps = (start..end).mapNotNull { epMap[it] }
            val watchedCount = blockEps.count { it.isWatched }
            val unlocked = blockEps.size == 10 && watchedCount == 10
            val blockId = "quiz_${start}_${end}"
            val verifiedQuestions = getQuestionsForBlock(start, end)
            val arc = SeedEpisodesAndArcs.findArcForEpisode(start)

            QuizBlockSummary(
                blockId = blockId,
                startEpisode = start,
                endEpisode = end,
                title = "آزمون قسمت‌های $start تا $end (${arc.persianName})",
                isUnlocked = unlocked,
                watchedInBlock = watchedCount,
                hasVerifiedQuestions = verifiedQuestions.size >= 10,
                questions = verifiedQuestions,
                savedQuiz = quizMap[blockId]
            )
        }
    }
}
