package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        EpisodeEntity::class,
        StoryArcEntity::class,
        MovieEntity::class,
        CharacterEntity::class,
        WeaponEntity::class,
        TechniqueEntity::class,
        IconicSceneEntity::class,
        IslandEntity::class,
        ViewingLogEntity::class,
        QuizEntity::class,
        AiOperationLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun episodeDao(): EpisodeDao
    abstract fun storyArcDao(): StoryArcDao
    abstract fun movieDao(): MovieDao
    abstract fun characterDao(): CharacterDao
    abstract fun weaponDao(): WeaponDao
    abstract fun techniqueDao(): TechniqueDao
    abstract fun iconicSceneDao(): IconicSceneDao
    abstract fun islandDao(): IslandDao
    abstract fun viewingLogDao(): ViewingLogDao
    abstract fun quizDao(): QuizDao
    abstract fun aiOperationLogDao(): AiOperationLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quizzes` (
                        `id` TEXT NOT NULL,
                        `startEpisode` INTEGER NOT NULL,
                        `endEpisode` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `completedAt` INTEGER,
                        `score` INTEGER,
                        `totalQuestions` INTEGER NOT NULL,
                        `answersJson` TEXT NOT NULL,
                        `jalaliDateStr` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_operation_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `functionName` TEXT NOT NULL,
                        `summaryPersian` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `jalaliDateStr` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `viewing_logs` ADD COLUMN `isBankRestDay` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `quizzes` ADD COLUMN `firstAttemptScore` INTEGER")
                db.execSQL("ALTER TABLE `quizzes` ADD COLUMN `firstAttemptAt` INTEGER")
                db.execSQL("ALTER TABLE `quizzes` ADD COLUMN `attemptsCount` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `quizzes` ADD COLUMN `bestScore` INTEGER")
                db.execSQL("ALTER TABLE `quizzes` ADD COLUMN `attemptsJson` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("UPDATE `quizzes` SET `firstAttemptScore` = `score`, `firstAttemptAt` = `completedAt`, `bestScore` = `score` WHERE `firstAttemptScore` IS NULL AND `score` IS NOT NULL")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `episodes` ADD COLUMN `noteUpdatedAt` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "one_piece_journey.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
