package com.example.data.seed

import com.example.data.local.EpisodeClassification
import com.example.data.local.EpisodeEntity
import com.example.data.local.StoryArcEntity

object SeedEpisodesAndArcs {

    const val DEFAULT_RELEASED_EPISODES = 1180
    const val FUTURE_SLOTS_UNTIL = 1200

    val arcs: List<StoryArcEntity> = listOf(
        StoryArcEntity("romance_dawn", 1, "طلوع ماجراجویی", "Romance Dawn", "حماسه آبی شرقی", 1, 3, 3, "foosha_village", 1, "آغاز سفر مانکی دی. لوفی از دهکده فوشا، آشنایی با کوبی و پیوستن رورونوا زورو به عنوان اولین هم‌تیمی.", false),
        StoryArcEntity("orange_town", 2, "شهر اورنج", "Orange Town", "حماسه آبی شرقی", 4, 8, 5, "orange_town", 4, "روبه‌رو شدن لوفی و زورو با کاپیتان باگی دلقک و آشنایی با نامی، دریانورد ماهر.", false),
        StoryArcEntity("syrup_village", 3, "دهکده سیروپ", "Syrup Village", "حماسه آبی شرقی", 9, 18, 10, "syrup_village", 9, "ملاقات با اوسوپ، نبرد با کاپیتان کورو و دریافت اولین کشتی دزدان دریایی کلاه حصیری: گوئینگ مری.", false),
        StoryArcEntity("baratie", 4, "رستوران دریایی باراتیه", "Baratie", "حماسه آبی شرقی", 19, 30, 12, "baratie", 19, "آشنایی با سانجی آشپز، نبرد با ناوگان دان کریگ و دوئل فراموش‌نشدنی زورو مقابل میهاوک چشمان‌عقاب.", false),
        StoryArcEntity("arlong_park", 5, "پارک آرلانگ", "Arlong Park", "حماسه آبی شرقی", 31, 44, 14, "cocoyashi", 31, "مبارزه احساسی برای آزادی دهکده کوکویاشی و نجات نامی از چنگال دزدان دریایی آرلانگ.", false),
        StoryArcEntity("loguetown", 6, "لوگ‌تاون", "Loguetown", "حماسه آبی شرقی", 45, 53, 9, "loguetown", 45, "شهر آغاز و پایان؛ جایی که پادشاه دزدان دریایی اعدام شد و کلاه حصیری‌ها به سمت گرند لاین حرکت می‌کنند.", false),
        StoryArcEntity("warship_island", 7, "جزیره ناو جنگی (فیلر)", "Warship Island", "حماسه آبی شرقی", 54, 61, 8, "loguetown", 54, "ماجراجویی جانبی با دخترکی به نام آپیس و اژدهای هزارساله پیش از عبور از کوهستان معکوس.", false),
        StoryArcEntity("reverse_mountain", 8, "کوهستان معکوس و لابون", "Reverse Mountain", "حماسه آلاباستا", 62, 63, 2, "reverse_mountain", 62, "ورود به گرند لاین از طریق جریان‌های خروشان کوهستان معکوس و عهد لوفی با نهنگ غول‌پیکر، لابون.", false),
        StoryArcEntity("whisky_peak", 9, "ویسکی پیک", "Whisky Peak", "حماسه آلاباستا", 64, 69, 6, "whisky_peak", 64, "اولین جزیره در گرند لاین و رویارویی با شکارچیان جایزه‌بگیر سازمان مرموز باروک ورکس همراه با داستان کوبی.", false),
        StoryArcEntity("little_garden", 10, "باغ کوچک (لیتل گاردن)", "Little Garden", "حماسه آلاباستا", 70, 77, 8, "little_garden", 70, "جزیره ماقبل‌تاریخ و آشنایی با دو غول الباف، دروگی و بروگی، در میان توطئه‌های باروک ورکس.", false),
        StoryArcEntity("drum_island", 11, "جزیره درام", "Drum Island", "حماسه آلاباستا", 78, 91, 14, "drum_island", 78, "سفر به جزیره برفی برای درمان نامی و پیوستن تونی تونی چوپر، گوزن دکتر، به خدمه کلاه حصیری.", false),
        StoryArcEntity("alabasta", 12, "پادشاهی آلاباستا", "Alabasta", "حماسه آلاباستا", 92, 130, 39, "alabasta", 92, "جنگ بزرگ در سرزمین کویری برای نجات پادشاهی ویوی از چنگال سر کروکودایل، یکی از هفت جنگسالار دریا.", false),
        StoryArcEntity("post_alabasta", 13, "پسا آلاباستا و جزایر فرعی (فیلر)", "Post-Alabasta & Goat/Ruluka", "حماسه جزیره آسمان", 131, 143, 13, "alabasta", 131, "اپیزودهای فرعی و شخصیت‌پردازی خدمه پیش از صعود به آسمان.", false),
        StoryArcEntity("jaya", 14, "جزیره جایا", "Jaya", "حماسه جزیره آسمان", 144, 152, 9, "jaya", 144, "شهر موک تاون، آشنایی با ریش‌سیاه و جست‌وجوی جریان آب بالارونده برای رسیدن به جزیره افسانه‌ای آسمان.", false),
        StoryArcEntity("skypiea", 15, "جزیره آسمان (اسکای‌پیا)", "Skypiea", "حماسه جزیره آسمان", 153, 195, 43, "skypiea", 153, "ماجراجویی در ابرها، تاریخ گمشده شاندورا و نبرد حماسی لوفی مقابل خدای خودخوانده، انل.", false),
        StoryArcEntity("g8_filler", 16, "قلعه دریایی G-8 (فیلر)", "G-8 Arc", "حماسه واتر سون", 196, 206, 11, "skypiea", 196, "سقوط کشتی گوئینگ مری درون یکی از امن‌ترین پایگاه‌های نیروی دریایی و نقشه فرار هوشمندانه خدمه.", false),
        StoryArcEntity("long_ring_long_land", 17, "لانگ رینگ لانگ لند", "Long Ring Long Land", "حماسه واتر سون", 207, 228, 22, "long_ring", 207, "مسابقه دزدان دریایی دیوی بک فایت مقابل فوکسی و نخستین رویارویی تکان‌دهنده با دریاسالار آئوکیجی.", false),
        StoryArcEntity("water_7", 18, "واتر سون (شهر آب)", "Water 7", "حماسه واتر سون", 229, 263, 35, "water_7", 229, "شهر کشتی‌سازان بزرگ؛ بحران گوئینگ مری، دودستگی خدمه و راز تاریک نیکو روبین و سازمان CP9.", false),
        StoryArcEntity("enies_lobby", 19, "انیس لابی (جزیره قضات)", "Enies Lobby", "حماسه واتر سون", 264, 312, 49, "enies_lobby", 264, "اعلام جنگ علیه دولت جهانی، تولد گير ۲ و ۳ و نبرد تمام‌عیار برای بازگرداندن روبین.", false),
        StoryArcEntity("post_enies_lobby", 20, "پسا انیس لابی", "Post-Enies Lobby", "حماسه واتر سون", 313, 325, 13, "water_7", 313, "ساخت کشتی باشکوه تاوزند سانی، پیوستن فرانکی و اعلام جایزه‌های جدید تمام اعضای خدمه.", false),
        StoryArcEntity("thriller_bark", 21, "تریلر بارک", "Thriller Bark", "حماسه تریلر بارک", 326, 384, 59, "thriller_bark", 326, "جزیره اشباح در مثلث فلوریان، نبرد با گکو موریا، پیوستن بروک موسیقی‌دان و فداکاری افسانه‌ای زورو.", false),
        StoryArcEntity("sabaody", 22, "مجمع‌الجزایر سابائودی", "Sabaody Archipelago", "حماسه جنگ سران", 385, 407, 23, "sabaody", 385, "آشنایی با یازده سوپرنوا، قوانین اژدهایان آسمانی و فاجعه پراکنده شدن خدمه توسط بارتولومیو کوما.", false),
        StoryArcEntity("amazon_lily", 23, "آمازون لیلی", "Amazon Lily", "حماسه جنگ سران", 408, 421, 14, "amazon_lily", 408, "فرود لوفی در جزیره زنان جنگجو، آشنایی با ملکه دزدان دریایی بوآ هنکاک و خبر شوکه‌کننده اعدام ایس.", false),
        StoryArcEntity("impel_down", 24, "زندان ایمپل داون", "Impel Down", "حماسه جنگ سران", 422, 456, 35, "impel_down", 422, "نفوذ لوفی به شش طبقه جهنمی بزرگ‌ترین زندان جهان و اتحاد غیرمنتظره با زندانیان قدیمی.", false),
        StoryArcEntity("marineford", 25, "جنگ بزرگ مارین‌فورد", "Marineford", "حماسه جنگ سران", 457, 489, 33, "marineford", 457, "جنگ تاریخی دزدان دریایی ریش‌سفید و متحدانش علیه نیروی دریایی و شیشیبوکای برای نجات پورتگاس دی. ایس.", false),
        StoryArcEntity("post_war", 26, "پساجنگ و پیام ۳D2Y", "Post-War", "حماسه جنگ سران", 490, 516, 27, "sabaody", 490, "گذشته کودکی لوفی، ایس و سابو و تصمیم بزرگ خدمه برای دو سال تمرین پیش از ورود به دنیای جدید.", false),
        StoryArcEntity("fishman_island", 27, "جزیره ماهی‌ها (فیش‌من آیلند)", "Fish-Man Island", "حماسه جزیره ماهی‌ها", 517, 574, 58, "fishman_island", 517, "بازگشت باشکوه خدمه پس از دو سال، نمایش قدرت‌های تازه و نجات پادشاهی زیرآبی ریوگو.", false),
        StoryArcEntity("punk_hazard", 28, "پانک هازارد", "Punk Hazard", "حماسه درسروزا", 575, 628, 54, "punk_hazard", 575, "نخستین جزیره دنیای جدید با آب‌وهوای آتش و یخ؛ اتحاد سرنوشت‌ساز لوفی و ترافالگار لاو علیه یکی از چهار امپراتور.", false),
        StoryArcEntity("dressrosa", 29, "درسروزا", "Dressrosa", "حماسه درسروزا", 629, 746, 118, "dressrosa", 629, "جزیره عشق و اسباب‌بازی‌ها، بازگشت سابو، بیداری گير ۴ و سقوط امپراتوری دونکیهوته دوفلامینگو.", false),
        StoryArcEntity("zou", 30, "جزیره متحرک زو", "Zou", "حماسه چهار امپراتور", 747, 782, 36, "zou", 747, "صعود به پشت فیل غول‌پیکر زونیشا، کشف راز جاده‌پونگلیف‌ها و تشکیل اتحاد سامورایی-دزددریایی-مینک.", false),
        StoryArcEntity("whole_cake_island", 31, "جزیره کیک کامل (هول کیک آیلند)", "Whole Cake Island", "حماسه چهار امپراتور", 783, 891, 109, "whole_cake", 783, "عملیات نجات سانجی از سرزمین بیگ مام، نبرد تاریخی لوفی مقابل شارلوت کاتاکوری و کنفرانس روری.", false),
        StoryArcEntity("wano_country", 32, "سرزمین وانو", "Wano Country", "حماسه چهار امپراتور", 892, 1085, 194, "wano", 892, "حماسه‌آفرینی در سرزمین بسته سامورایی‌ها، یورش به اونیگاشیما، بیداری گير ۵ و سقوط دو یونکو.", false),
        StoryArcEntity("egghead", 33, "جزیره آینده ایگ‌هد", "Egghead", "حماسه نهایی", 1086, 1155, 70, "egghead", 1086, "جزیره آزمایشگاهی دکتر وگاپانک، افشای اسرار قرن گمشده، تقابل با گوروسِی و فرار به سوی الباف.", false),
        StoryArcEntity("elbaph", 34, "سرزمین غول‌ها (الباف)", "Elbaph Arc", "حماسه نهایی", 1156, 1180, 25, "elbaph", 1156, "ورود کلاه حصیری‌ها به سرزمین افسانه‌ای جنگجویان غول‌پیکر الباف، تجدید دیدار با دروگی، بروگی و سائول و تقابل با تهدیدهای پنهان.", false)
    )

    // Verified filler episode ranges & standalone filler/recap episodes
    private val fillerEpisodes: Set<Int> = buildSet {
        addAll(54..60) // Warship Island (61 has canon transition at end)
        addAll(131..135) // Post-Alabasta
        addAll(136..138) // Goat Island
        addAll(139..143) // Ruluka Island
        addAll(196..206) // G-8
        addAll(220..224) // Ocean's Dream
        addAll(225..226) // Foxy's Return
        addAll(279..283) // Enies Lobby recap specials
        add(291); add(292); add(303) // Boss Luffy historical specials
        addAll(326..336) // Ice Hunter + Chopperman
        addAll(382..384) // Spa Island
        add(406); add(407) // Boss Luffy
        addAll(426..429) // Little East Blue
        add(457); add(458) // Marineford recaps
        add(492) // Toriko crossover
        add(542) // Toriko crossover 2
        addAll(575..578) // Z's Ambition
        add(590) // Toriko + DBZ crossover
        addAll(626..628) // Caesar Retrieval
        addAll(747..750) // Silver Mine
        addAll(780..782) // Marine Rookie
        add(895); add(896) // Cidre Guild
        add(907) // Romance Dawn 20th anniversary special
        add(1029); add(1030) // Uta's Past
    }

    private val mixedEpisodes: Set<Int> = setOf(
        61, 68, 69, 98, 99, 101, 102, 213, 214, 215, 216, 227, 228, 317, 318, 319, 421, 497, 498, 499, 506, 520, 653, 737, 738, 751, 775, 807, 878, 889
    )

    private val recapEpisodes: Set<Int> = setOf(
        279, 280, 281, 282, 283, 457, 458
    )

    // Verified official titles & dates for milestone episodes (never fabricated for unbundled episodes)
    private data class VerifiedEpMeta(
        val officialTitle: String,
        val persianTitle: String,
        val releaseDate: String,
        val characters: String = ""
    )

    private val verifiedMetadata: Map<Int, VerifiedEpMeta> = mapOf(
        1 to VerifiedEpMeta("I'm Luffy! The Man Who's Gonna Be King of the Pirates!", "من لوفی‌ام! مردی که پادشاه دزدان دریایی خواهد شد!", "1999-10-20", "luffy,shanks,koby"),
        2 to VerifiedEpMeta("Enter the Great Swordsman! Pirate Hunter Roronoa Zoro!", "ورود شمشیرزن بزرگ! شکارچی دزدان دریایی رورونوا زورو!", "1999-11-17", "luffy,zoro,koby"),
        3 to VerifiedEpMeta("Morgan versus Luffy! Who's the Mysterious Pretty Girl?", "مورگان در برابر لوفی! دختر مرموز کیست؟", "1999-11-24", "luffy,zoro,nami,koby"),
        4 to VerifiedEpMeta("Luffy's Past! Enter Red-Haired Shanks!", "گذشته لوفی! ورود شنکس موقرمز!", "1999-12-08", "luffy,shanks"),
        5 to VerifiedEpMeta("Fear, Mysterious Power! Pirate Clown Captain Buggy!", "قدرت مرموز و ترسناک! کاپیتان باگی دلقک!", "1999-12-15", "luffy,zoro,nami,buggy"),
        6 to VerifiedEpMeta("Desperate Situation! Beast Tamer Mohji vs. Luffy!", "موقعیت بحرانی! موجی رام‌کننده حیوانات در برابر لوفی!", "1999-12-29", "luffy,zoro,nami,buggy"),
        7 to VerifiedEpMeta("Epic Showdown! Swordsman Zoro vs. Acrobat Cabaji!", "نبرد بزرگ! زورو شمشیرزن در برابر کاباجی!", "1999-12-29", "luffy,zoro,nami,buggy"),
        8 to VerifiedEpMeta("Who is the Victor? Devil Fruit Power Showdown!", "پیروز کیست؟ نبرد قدرت‌های میوه شیطانی!", "1999-12-29", "luffy,zoro,nami,buggy"),
        9 to VerifiedEpMeta("The Honorable Liar? Captain Usopp!", "دروغگوی شرافتمند؟ کاپیتان اوسوپ!", "2000-01-12", "luffy,zoro,nami,usopp"),
        10 to VerifiedEpMeta("The Weirdest Guy Ever! Jango the Hypnotist!", "عجیب‌ترین مرد! جنگو هیپنوتیزم‌کننده!", "2000-01-19", "luffy,zoro,nami,usopp"),
        17 to VerifiedEpMeta("Anger Explosion! Kuro vs. Luffy! How It Ends!", "انفجار خشم! نبرد نهایی کورو در برابر لوفی!", "2000-03-29", "luffy,zoro,nami,usopp"),
        19 to VerifiedEpMeta("The Three-Sword Style's Past! Zoro and Kuina's Vow!", "گذشته سبک سه شمشیر! عهد زورو و کوئینا!", "2000-04-12", "zoro"),
        24 to VerifiedEpMeta("Hawk-Eye Mihawk! The Great Swordsman Zoro Falls at Sea!", "میهاوک چشمان‌عقاب! سقوط زورو در دریا!", "2000-05-10", "zoro,mihawk,luffy,sanji"),
        37 to VerifiedEpMeta("Luffy Rises! Result of the Broken Promise!", "قیام لوفی! نتیجه یک پیمان شکسته!", "2000-08-16", "luffy,nami,zoro,sanji,usopp"),
        44 to VerifiedEpMeta("Setting Out with a Smile! Farewell, Hometown Cocoyashi Village!", "سفر با لبخند! خداحافظ دهکده کوکویاشی!", "2000-10-11", "luffy,nami,zoro,sanji,usopp"),
        45 to VerifiedEpMeta("Bounty! Straw Hat Luffy Becomes Known to the World!", "جایزه! کلاه‌حصیری لوفی به جهان معرفی می‌شود!", "2000-10-25", "luffy,shanks,mihawk"),
        53 to VerifiedEpMeta("The Legend Has Started! Head for the Grand Line!", "افسانه آغاز شد! حرکت به سوی گرند لاین!", "2001-01-10", "luffy,zoro,nami,usopp,sanji,smoker"),
        62 to VerifiedEpMeta("The First Line of Defense? The Giant Whale Laboon Appears!", "اولین خط دفاعی؟ ظهور نهنگ غول‌پیکر لابون!", "2001-03-21", "luffy,zoro,nami,usopp,sanji"),
        91 to VerifiedEpMeta("Goodbye Drum Island! I'm Going Out to Sea!", "خداحافظ جزیره درام! من به دریا می‌روم!", "2001-12-09", "luffy,chopper,nami"),
        126 to VerifiedEpMeta("I Will Surpass You! Rain Falls in Alabasta!", "از تو عبور خواهم کرد! باران در آلاباستا می‌بارد!", "2002-09-15", "luffy,crocodile"),
        151 to VerifiedEpMeta("100 Million Man! World's Greatest Power and Pirate Blackbeard!", "مرد ۱۰۰ میلیونی! قدرت جهانی و دزد دریایی ریش‌سیاه!", "2003-04-20", "luffy,blackbeard,shanks,mihawk,whitebeard"),
        192 to VerifiedEpMeta("Miracle on Skypiea! The Love Song Heard in the Clouds!", "معجزه در اسکای‌پیا! آواز عشقی که در ابرها شنیده شد!", "2004-05-02", "luffy,zoro,nami,robin,chopper"),
        228 to VerifiedEpMeta("Duel Between Rubber and Ice! Luffy vs. Aokiji!", "دوئل لاستیک و یخ! لوفی در برابر آئوکیجی!", "2005-03-27", "luffy,robin,zoro,sanji"),
        236 to VerifiedEpMeta("Luffy vs. Usopp! Collision of Two Men's Pride!", "لوفی در برابر اوسوپ! برخورد غرور دو مرد!", "2005-06-19", "luffy,usopp,nami,zoro"),
        272 to VerifiedEpMeta("Almost to Luffy! Gather at the Courthouse Plaza!", "نزدیک به لوفی! گردهمایی در میدان دادگاه انیس لابی!", "2006-07-23", "luffy,zoro,nami,sanji,chopper,franky"),
        278 to VerifiedEpMeta("Say You Want to Live! We Are Your Friends!!", "بگو که می‌خواهی زندگی کنی! ما دوستان تو هستیم!!", "2006-09-24", "luffy,robin,zoro,nami,sanji,chopper,franky,usopp"),
        309 to VerifiedEpMeta("Fists Full of Emotion! Luffy Unleashes Gatling with All His Might!", "مشت‌هایی سرشار از احساس! گتلینگ تمام‌عیار لوفی!", "2007-05-06", "luffy,robin"),
        312 to VerifiedEpMeta("Thank You, Merry! Snow Falls over the Parting Sea!", "ممنون مری! برف بر فراز دریای جدایی می‌بارد!", "2007-05-27", "luffy,zoro,nami,usopp,sanji,chopper,robin"),
        325 to VerifiedEpMeta("The Most Heinous Power! Blackbeard's Darkness Attacks Ace!", "شوم‌ترین قدرت! تاریکی ریش‌سیاه به ایس حمله می‌کند!", "2007-09-23", "ace,blackbeard"),
        377 to VerifiedEpMeta("The Pain of My Crewmates Is My Pain! Zoro's Desperate Fight!", "درد هم‌تیمی‌هایم درد من است! ایستادگی جان‌فدایانه زورو!", "2008-11-16", "zoro,luffy"),
        381 to VerifiedEpMeta("A New Crewmate! The Musician - Humming Brook!", "یک هم‌تیمی جدید! موسیقی‌دان — بروکِ زمزمه‌گر!", "2008-12-14", "brook,luffy"),
        396 to VerifiedEpMeta("The Fist Explodes! Destroy the Auction!", "انفجار مشت! نابودی حراجی سابائودی!", "2009-04-12", "luffy,law,kid,zoro"),
        405 to VerifiedEpMeta("Eliminated Friends! The Final Day of the Straw Hat Crew!", "ناپدید شدن دوستان! آخرین روز خدمه کلاه حصیری!", "2009-06-14", "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook"),
        483 to VerifiedEpMeta("Looking for the Answer! Fire Fist Ace Dies on the Battlefield!", "در جست‌وجوی پاسخ! فداکاری ایس مشت‌آتشین در میدان نبرد!", "2011-01-16", "luffy,ace,whitebeard"),
        485 to VerifiedEpMeta("Settling the Score! Whitebeard vs. The Blackbeard Pirates!", "تسویه حساب! ریش‌سفید در برابر دزدان دریایی ریش‌سیاه!", "2011-01-30", "whitebeard,blackbeard"),
        489 to VerifiedEpMeta("Here Comes Shanks! The War of the Best is Finally Over!", "شنکس وارد می‌شود! پایان جنگ سران در مارین‌فورد!", "2011-03-06", "shanks,luffy,koby,buggy"),
        516 to VerifiedEpMeta("Luffy's Training Begins! To the Promised Place in 2 Years!", "آغاز تمرین لوفی! به سوی مکان وعده در ۲ سال آینده!", "2011-09-25", "luffy"),
        517 to VerifiedEpMeta("The Beginning of The New Chapter! The Straw Hats Reunite!", "آغاز فصل جدید! تجدید دیدار کلاه حصیری‌ها!", "2011-10-02", "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook"),
        521 to VerifiedEpMeta("The Battle is On! Show Them What You Got From Training!", "نبرد آغاز شد! نمایش دستاوردهای دو سال تمرین!", "2011-10-30", "luffy,zoro,sanji"),
        678 to VerifiedEpMeta("The Fire Fist Strikes! The Flare-Flare Fruit Power Returns!", "ضربه مشت آتشین! بازگشت قدرت میوه شعله‌شعله!", "2015-01-18", "sabo,luffy"),
        726 to VerifiedEpMeta("Fourth Gear! The Phenomenal Bounce-Man!", "گير چهارم! مرد جهنده شگفت‌انگیز!", "2016-01-17", "luffy,doflamingo,law"),
        808 to VerifiedEpMeta("A Heartbreaking Duel! Luffy vs. Sanji - Part 2!", "دوئلی دل‌شکن! لوفی در برابر سانجی!", "2017-10-01", "luffy,sanji,nami"),
        870 to VerifiedEpMeta("A Fist of Divine Speed! Another Gear Four Application Activated!", "مشتی با سرعت الهی! فعال‌سازی حالت دیگر گير چهارم!", "2019-01-27", "luffy"),
        877 to VerifiedEpMeta("The Time of Parting! Pudding's Last Request!", "زمان جدایی! آخرین خواسته پودینگ!", "2019-03-24", "luffy,sanji,jinbe"),
        892 to VerifiedEpMeta("The Land of Wano! To the Samurai Country where Cherry Blossoms Flutter!", "سرزمین وانو! به سوی کشور سامورایی‌ها!", "2019-07-07", "luffy,zoro"),
        957 to VerifiedEpMeta("Big News! An Incident That Will Affect the Seven Warlords!", "خبر بزرگ! رویدادی که هفت جنگسالار دریا را تکان می‌دهد!", "2021-01-10", "shanks,mihawk,crocodile,hancock,buggy"),
        968 to VerifiedEpMeta("The Pirate King is Born! Arriving at the Last Island!", "تولد پادشاه دزدان دریایی! رسیدن به آخرین جزیره!", "2021-03-28", "roger,whitebeard"),
        982 to VerifiedEpMeta("Kaido's Trump Card! The Tobi Roppo Appear!", "برگ برنده کایدو! ورود توبی روپو!", "2021-07-11", "kaido,luffy,jinbe"),
        1015 to VerifiedEpMeta("Straw Hat Luffy! The Man Who Will Become the King of the Pirates!", "لوفی کلاه‌حصیری! مردی که پادشاه دزدان دریایی می‌شود!", "2022-04-24", "luffy,zoro,law,kid,kaido,big_mom,yamato"),
        1061 to VerifiedEpMeta("The Strike of an Ifrit! Sanji vs. Queen!", "ضربه ایفرِیت! سانجی در برابر کوئین!", "2023-05-07", "sanji"),
        1062 to VerifiedEpMeta("The Three-Sword Style of the Supreme King! Zoro vs. King!", "سبک سه شمشیر پادشاه برتر! زورو در برابر کینگ!", "2023-05-21", "zoro"),
        1071 to VerifiedEpMeta("Luffy's Peak - Attained! Gear Five!", "اوج قدرت لوفی — دنده پنجم (گير ۵)!", "2023-08-06", "luffy,kaido"),
        1072 to VerifiedEpMeta("The Ridiculous Power! Gear Five in Full Play!", "قدرت خارق‌العاده! نمایش کامل گير ۵!", "2023-08-13", "luffy,kaido"),
        1076 to VerifiedEpMeta("The World That Luffy Wants!", "دنیایی که لوفی می‌خواهد!", "2023-09-17", "luffy,kaido,yamato"),
        1085 to VerifiedEpMeta("The Last Curtain! Luffy and Momonosuke's Vow!", "پرده آخر! پیمان لوفی و مومونوسوکه!", "2023-11-26", "luffy,zoro,yamato"),
        1089 to VerifiedEpMeta("Entering a New Chapter! Luffy and Sabo's Paths!", "ورود به فصلی نو! مسیرهای لوفی و سابو!", "2024-01-07", "luffy,sabo"),
        1100 to VerifiedEpMeta("Powers on a Different Level! Luffy vs. Lucci!", "قدرت‌هایی در سطحی دیگر! لوفی در برابر لوچی!", "2024-04-07", "luffy,zoro,nami"),
        1112 to VerifiedEpMeta("Clash! Shanks vs. Eustass Kid!", "برخورد بزرگ! شنکس در برابر یوستاس کید!", "2024-07-14", "shanks,kid"),
        1122 to VerifiedEpMeta("The Last Lesson! Impact Inherited!", "آخرین درس! میراث ضربه!", "2024-10-13", "koby"),
        1155 to VerifiedEpMeta("The Promised Horizon - Off to the Long-Awaited Elbaph!", "افق وعده‌داده‌شده — حرکت به سوی سرزمین الباف!", "2025-12-28", "luffy,zoro,nami,usopp,sanji"),
        1156 to VerifiedEpMeta("The Long-sought Elbaph! The Big Reunion Banquet", "سرزمین رؤیایی الباف! ضیافت بزرگ تجدید دیدار", "2026-04-05", "luffy,usopp,robin"),
        1180 to VerifiedEpMeta("Elbaph in Despair – Diabolical Covenant, Domi Reversi", "الباف در ناامیدی — پیمان اهریمنی", "2026-09-27", "luffy,zoro")
    )

    fun buildAllEpisodes(releasedCap: Int = DEFAULT_RELEASED_EPISODES): List<EpisodeEntity> {
        val list = ArrayList<EpisodeEntity>(FUTURE_SLOTS_UNTIL)
        for (ep in 1..FUTURE_SLOTS_UNTIL) {
            val arc = findArcForEpisode(ep)
            val isReleased = ep <= releasedCap
            val verified = verifiedMetadata[ep]
            val classification = when {
                !isReleased -> EpisodeClassification.CANON
                ep in recapEpisodes -> EpisodeClassification.RECAP
                ep in fillerEpisodes -> EpisodeClassification.FILLER
                ep in mixedEpisodes -> EpisodeClassification.MIXED
                else -> EpisodeClassification.CANON
            }
            val officialTitle = when {
                !isReleased -> "Future Episode #$ep (Not Yet Released)"
                verified != null -> verified.officialTitle
                else -> "Episode $ep — Official title pending local update"
            }
            val persianTitle = when {
                !isReleased -> "قسمت ${com.example.util.toPersianDigits(ep)} (هنوز منتشر نشده)"
                verified != null -> verified.persianTitle
                else -> "قسمت ${com.example.util.toPersianDigits(ep)} — ${arc.persianName} (عنوان رسمی ثبت‌نشده)"
            }
            val releaseDate = when {
                !isReleased -> "آینده / نامشخص"
                verified != null -> verified.releaseDate
                else -> "ثبت‌نشده"
            }
            val relatedChars = verified?.characters ?: defaultCharactersForArc(arc.id)
            list.add(
                EpisodeEntity(
                    episodeNumber = ep,
                    officialTitle = officialTitle,
                    persianTitle = persianTitle,
                    releaseDate = releaseDate,
                    arcId = arc.id,
                    classification = classification.name,
                    isMetadataVerified = verified != null,
                    isReleased = isReleased,
                    relatedCharacterIds = relatedChars
                )
            )
        }
        return list
    }

    fun findArcForEpisode(ep: Int): StoryArcEntity {
        return arcs.firstOrNull { ep in it.startEpisode..it.endEpisode } ?: arcs.last()
    }

    private fun defaultCharactersForArc(arcId: String): String {
        return when (arcId) {
            "romance_dawn" -> "luffy,zoro,shanks,koby"
            "orange_town" -> "luffy,zoro,nami,buggy"
            "syrup_village" -> "luffy,zoro,nami,usopp"
            "baratie" -> "luffy,zoro,nami,usopp,sanji,mihawk"
            "arlong_park", "loguetown", "warship_island" -> "luffy,zoro,nami,usopp,sanji,smoker"
            "reverse_mountain", "whisky_peak", "little_garden" -> "luffy,zoro,nami,usopp,sanji,crocodile"
            "drum_island" -> "luffy,zoro,nami,usopp,sanji,chopper"
            "alabasta", "post_alabasta" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,crocodile,ace"
            "jaya", "skypiea", "g8_filler" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,blackbeard"
            "long_ring_long_land", "water_7", "enies_lobby", "post_enies_lobby" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky"
            "thriller_bark" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook"
            "sabaody" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook,law,kid"
            "amazon_lily" -> "luffy,hancock"
            "impel_down" -> "luffy,jinbe,crocodile,buggy"
            "marineford", "post_war" -> "luffy,ace,whitebeard,shanks,blackbeard,sabo,jinbe"
            "fishman_island" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook,jinbe"
            "punk_hazard", "dressrosa" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,law,doflamingo,sabo"
            "zou", "whole_cake_island" -> "luffy,nami,chopper,brook,sanji,jinbe,big_mom"
            "wano_country" -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook,jinbe,law,kid,kaido,yamato"
            else -> "luffy,zoro,nami,usopp,sanji,chopper,robin,franky,brook,jinbe,shanks"
        }
    }
}
