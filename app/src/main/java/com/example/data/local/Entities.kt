package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EpisodeClassification(val persianLabel: String) {
    CANON("اصلی (کانن)"),
    FILLER("فیلر"),
    MIXED("ترکیبی (کانن + فیلر)"),
    RECAP("مرور داستان")
}

enum class MovieCategory(val persianLabel: String) {
    THEATRICAL("فیلم سینمایی"),
    TV_SPECIAL("قسمت ویژه تلویزیونی"),
    OVA("OVA")
}

enum class WeaponCategory(val persianLabel: String) {
    SWORDS("شمشیرها"),
    LEGENDARY_BLADES("تیغه‌های افسانه‌ای"),
    SPEARS("نیزه‌ها"),
    STAFFS("عصاها و چوب‌دستی‌ها"),
    RANGED("سلاح‌های دوربرد"),
    SPECIAL_EQUIPMENT("تجهیزات ویژه"),
    UNIQUE("سایر سلاح‌های منحصربه‌فرد")
}

enum class TechniqueCategory(val persianLabel: String) {
    PHYSICAL("حملات فیزیکی"),
    SWORD("تکنیک‌های شمشیرزنی"),
    DEVIL_FRUIT("قابلیت‌های میوه شیطانی"),
    HAKI("تکنیک‌های هاکی"),
    MARTIAL_ARTS("هنرهای رزمی"),
    TRANSFORMATION("تبدیل‌های ویژه"),
    UNIQUE("توانایی‌های منحصربه‌فرد")
}

enum class SeaRegion(val persianLabel: String) {
    EAST_BLUE("آبی شرقی (East Blue)"),
    WEST_BLUE("آبی غربی (West Blue)"),
    NORTH_BLUE("آبی شمالی (North Blue)"),
    SOUTH_BLUE("آبی جنوبی (South Blue)"),
    REVERSE_MOUNTAIN("کوهستان معکوس"),
    PARADISE("گرند لاین — بهشت (Paradise)"),
    NEW_WORLD("دنیای جدید (New World)")
}

enum class LogClassification(val persianLabel: String) {
    ACTUAL("تأییدشده (واقعی)"),
    ESTIMATED("تخمینی (برآورد تاریخی)"),
    PLANNED("برنامه‌ریزی‌شده (آینده)")
}

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val episodeNumber: Int,
    val officialTitle: String,
    val persianTitle: String,
    val releaseDate: String,
    val arcId: String,
    val classification: String, // EpisodeClassification.name
    val isMetadataVerified: Boolean,
    val isReleased: Boolean,
    val isWatched: Boolean = false,
    val watchedEpochDay: Long? = null,
    val personalNote: String = "",
    val noteUpdatedAt: Long = 0L,
    val isFavorite: Boolean = false,
    val relatedCharacterIds: String = "" // comma-separated IDs
)

@Entity(tableName = "story_arcs")
data class StoryArcEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val persianName: String,
    val englishName: String,
    val sagaName: String,
    val startEpisode: Int,
    val endEpisode: Int,
    val totalEpisodes: Int,
    val islandId: String,
    val unlockEpisode: Int,
    val summary: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: String,
    val category: String, // MovieCategory.name
    val officialTitle: String,
    val persianTitle: String,
    val releaseYear: Int,
    val description: String,
    val recommendedAfterEpisode: Int,
    val isWatched: Boolean = false,
    val personalRating: Int = 0, // 0..5
    val personalNote: String = "",
    val isFavorite: Boolean = false
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: String,
    val persianName: String,
    val originalName: String,
    val bounty: Long?, // null if never officially revealed
    val bountyDisplay: String,
    val affiliation: String,
    val crewTag: String,
    val status: String,
    val firstAppearanceEpisode: Int,
    val spoilerThresholdEpisode: Int,
    val biography: String,
    val personality: String,
    val abilities: String,
    val devilFruit: String,
    val hakiTypes: String,
    val fightingStyle: String,
    val weaponsText: String,
    val relationshipsText: String,
    val bountyHistory: String,
    val avatarColorHex: Long,
    val emblemIcon: String,
    val isFavorite: Boolean = false,
    val personalNote: String = ""
)

@Entity(tableName = "weapons")
data class WeaponEntity(
    @PrimaryKey val id: String,
    val persianName: String,
    val originalName: String,
    val category: String, // WeaponCategory.name
    val grade: String,
    val ownerCharacterId: String,
    val ownerName: String,
    val firstAppearanceEpisode: Int,
    val spoilerThresholdEpisode: Int,
    val specialProperties: String,
    val importantAppearances: String,
    val relatedEpisodes: String,
    val personalNote: String = "",
    val isFavorite: Boolean = false
)

@Entity(tableName = "techniques")
data class TechniqueEntity(
    @PrimaryKey val id: String,
    val persianName: String,
    val originalName: String,
    val characterId: String,
    val characterName: String,
    val category: String, // TechniqueCategory.name
    val firstEpisode: Int,
    val spoilerThresholdEpisode: Int,
    val explanation: String,
    val personalNote: String = "",
    val isFavorite: Boolean = false
)

@Entity(tableName = "iconic_scenes")
data class IconicSceneEntity(
    @PrimaryKey val id: String,
    val title: String,
    val episodeNumber: Int,
    val arcId: String,
    val arcName: String,
    val characterIds: String,
    val charactersText: String,
    val description: String,
    val spoilerThresholdEpisode: Int,
    val isUserCreated: Boolean = false,
    val personalNote: String = "",
    val isFavorite: Boolean = false
)

@Entity(tableName = "islands")
data class IslandEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val persianName: String,
    val englishName: String,
    val seaRegion: String, // SeaRegion.name
    val mapX: Float, // 0..1 normalized position on treasure map
    val mapY: Float, // 0..1 normalized position on treasure map
    val unlockEpisode: Int,
    val arcId: String,
    val description: String
)

@Entity(tableName = "viewing_logs")
data class ViewingLogEntity(
    @PrimaryKey val epochDay: Long,
    val jalaliDateStr: String,
    val episodesWatched: Int,
    val targetEpisodes: Int,
    val classification: String, // LogClassification.name
    val notes: String = "",
    val isBankRestDay: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey val id: String, // e.g. quiz_1_10
    val startEpisode: Int,
    val endEpisode: Int,
    val title: String,
    val createdAt: Long,
    val completedAt: Long? = null,
    val score: Int? = null,
    val totalQuestions: Int = 10,
    val answersJson: String = "{}", // {"qId": selectedIndex}
    val jalaliDateStr: String = "",
    val firstAttemptScore: Int? = null,
    val firstAttemptAt: Long? = null,
    val attemptsCount: Int = 1,
    val bestScore: Int? = null,
    val attemptsJson: String = "[]" // [{"attempt":1,"score":7,"date":"1404-01-01","ts":123}]
)

@Entity(tableName = "ai_operation_logs")
data class AiOperationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val functionName: String,
    val summaryPersian: String,
    val status: String, // SUCCESS, FAILED, CANCELLED
    val timestamp: Long = System.currentTimeMillis(),
    val jalaliDateStr: String = ""
)

