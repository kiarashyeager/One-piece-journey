package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EpisodeDao {
    @Query("SELECT * FROM episodes ORDER BY episodeNumber ASC")
    fun observeAll(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes ORDER BY episodeNumber ASC")
    suspend fun getAllOnce(): List<EpisodeEntity>

    @Query("SELECT * FROM episodes WHERE episodeNumber = :number")
    suspend fun getByNumber(number: Int): EpisodeEntity?

    @Query("SELECT * FROM episodes WHERE episodeNumber = :number")
    fun observeByNumber(number: Int): Flow<EpisodeEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(episodes: List<EpisodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(episodes: List<EpisodeEntity>)

    @Update
    suspend fun update(episode: EpisodeEntity)

    @Query("UPDATE episodes SET isWatched = :watched, watchedEpochDay = :epochDay WHERE episodeNumber <= :upToEpisode AND isReleased = 1")
    suspend fun markWatchedUpTo(upToEpisode: Int, watched: Boolean, epochDay: Long?)

    @Query("UPDATE episodes SET isWatched = 1, watchedEpochDay = :epochDay WHERE episodeNumber IN (:numbers) AND isReleased = 1")
    suspend fun markEpisodesWatched(numbers: List<Int>, epochDay: Long)

    @Query("UPDATE episodes SET isWatched = :watched, watchedEpochDay = :epochDay WHERE episodeNumber = :number AND isReleased = 1")
    suspend fun setEpisodeWatched(number: Int, watched: Boolean, epochDay: Long?)

    @Query("UPDATE episodes SET isFavorite = :favorite WHERE episodeNumber = :number")
    suspend fun setFavorite(number: Int, favorite: Boolean)

    @Query("UPDATE episodes SET personalNote = :note, noteUpdatedAt = :updatedAt WHERE episodeNumber = :number")
    suspend fun setNote(number: Int, note: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE episodes SET officialTitle = :officialTitle, persianTitle = :persianTitle, releaseDate = :releaseDate, classification = :classification, isMetadataVerified = 1 WHERE episodeNumber = :number")
    suspend fun updateMetadata(number: Int, officialTitle: String, persianTitle: String, releaseDate: String, classification: String)

    @Query("UPDATE episodes SET isReleased = 1 WHERE episodeNumber <= :releasedCap")
    suspend fun markReleasedUpTo(releasedCap: Int)

    @Query("UPDATE episodes SET arcId = :arcId WHERE episodeNumber BETWEEN :startEp AND :endEp")
    suspend fun updateArcForRange(startEp: Int, endEp: Int, arcId: String)

    @Query("UPDATE episodes SET isWatched = 0, watchedEpochDay = NULL, personalNote = '', noteUpdatedAt = 0, isFavorite = 0")
    suspend fun resetAllUserProgress()
}

@Dao
interface StoryArcDao {
    @Query("SELECT * FROM story_arcs ORDER BY orderIndex ASC")
    fun observeAll(): Flow<List<StoryArcEntity>>

    @Query("SELECT * FROM story_arcs ORDER BY orderIndex ASC")
    suspend fun getAllOnce(): List<StoryArcEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(arcs: List<StoryArcEntity>)

    @Query("UPDATE story_arcs SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE story_arcs SET isFavorite = 0")
    suspend fun resetUserProgress()
}

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY releaseYear ASC")
    fun observeAll(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies ORDER BY releaseYear ASC")
    suspend fun getAllOnce(): List<MovieEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(movies: List<MovieEntity>)

    @Update
    suspend fun update(movie: MovieEntity)

    @Query("UPDATE movies SET isWatched = :watched WHERE id = :id")
    suspend fun setWatched(id: String, watched: Boolean)

    @Query("UPDATE movies SET personalRating = :rating WHERE id = :id")
    suspend fun setRating(id: String, rating: Int)

    @Query("UPDATE movies SET personalNote = :note WHERE id = :id")
    suspend fun setNote(id: String, note: String)

    @Query("UPDATE movies SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE movies SET isWatched = 0, personalRating = 0, personalNote = '', isFavorite = 0")
    suspend fun resetAllUserProgress()
}

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY firstAppearanceEpisode ASC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters ORDER BY firstAppearanceEpisode ASC")
    suspend fun getAllOnce(): List<CharacterEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(items: List<CharacterEntity>)

    @Query("UPDATE characters SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE characters SET personalNote = :note WHERE id = :id")
    suspend fun setNote(id: String, note: String)

    @Query("UPDATE characters SET isFavorite = 0, personalNote = ''")
    suspend fun resetAllUserProgress()
}

@Dao
interface WeaponDao {
    @Query("SELECT * FROM weapons ORDER BY firstAppearanceEpisode ASC")
    fun observeAll(): Flow<List<WeaponEntity>>

    @Query("SELECT * FROM weapons ORDER BY firstAppearanceEpisode ASC")
    suspend fun getAllOnce(): List<WeaponEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(items: List<WeaponEntity>)

    @Query("UPDATE weapons SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE weapons SET personalNote = :note WHERE id = :id")
    suspend fun setNote(id: String, note: String)

    @Query("UPDATE weapons SET isFavorite = 0, personalNote = ''")
    suspend fun resetAllUserProgress()
}

@Dao
interface TechniqueDao {
    @Query("SELECT * FROM techniques ORDER BY firstEpisode ASC")
    fun observeAll(): Flow<List<TechniqueEntity>>

    @Query("SELECT * FROM techniques ORDER BY firstEpisode ASC")
    suspend fun getAllOnce(): List<TechniqueEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(items: List<TechniqueEntity>)

    @Query("UPDATE techniques SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE techniques SET personalNote = :note WHERE id = :id")
    suspend fun setNote(id: String, note: String)

    @Query("UPDATE techniques SET isFavorite = 0, personalNote = ''")
    suspend fun resetAllUserProgress()
}

@Dao
interface IconicSceneDao {
    @Query("SELECT * FROM iconic_scenes ORDER BY episodeNumber ASC")
    fun observeAll(): Flow<List<IconicSceneEntity>>

    @Query("SELECT * FROM iconic_scenes ORDER BY episodeNumber ASC")
    suspend fun getAllOnce(): List<IconicSceneEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(items: List<IconicSceneEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(scene: IconicSceneEntity)

    @Query("UPDATE iconic_scenes SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE iconic_scenes SET personalNote = :note WHERE id = :id")
    suspend fun setNote(id: String, note: String)

    @Query("DELETE FROM iconic_scenes WHERE id = :id AND isUserCreated = 1")
    suspend fun deleteUserScene(id: String)

    @Query("DELETE FROM iconic_scenes WHERE isUserCreated = 1")
    suspend fun deleteAllUserScenes()

    @Query("UPDATE iconic_scenes SET isFavorite = 0, personalNote = '' WHERE isUserCreated = 0")
    suspend fun resetSeededUserProgress()
}

@Dao
interface IslandDao {
    @Query("SELECT * FROM islands ORDER BY orderIndex ASC")
    fun observeAll(): Flow<List<IslandEntity>>

    @Query("SELECT * FROM islands ORDER BY orderIndex ASC")
    suspend fun getAllOnce(): List<IslandEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(items: List<IslandEntity>)
}

@Dao
interface ViewingLogDao {
    @Query("SELECT * FROM viewing_logs ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<ViewingLogEntity>>

    @Query("SELECT * FROM viewing_logs ORDER BY epochDay ASC")
    suspend fun getAllOnce(): List<ViewingLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: ViewingLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(logs: List<ViewingLogEntity>)

    @Query("DELETE FROM viewing_logs WHERE epochDay = :epochDay")
    suspend fun deleteByEpochDay(epochDay: Long)

    @Query("DELETE FROM viewing_logs WHERE classification = :classification")
    suspend fun deleteByClassification(classification: String)

    @Query("DELETE FROM viewing_logs")
    suspend fun deleteAll()
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quizzes ORDER BY startEpisode ASC")
    fun observeAll(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM quizzes ORDER BY startEpisode ASC")
    suspend fun getAllOnce(): List<QuizEntity>

    @Query("SELECT * FROM quizzes WHERE id = :id")
    suspend fun getById(id: String): QuizEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(quiz: QuizEntity)

    @Query("DELETE FROM quizzes")
    suspend fun deleteAll()
}

@Dao
interface AiOperationLogDao {
    @Query("SELECT * FROM ai_operation_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<AiOperationLogEntity>>

    @Query("SELECT * FROM ai_operation_logs ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<AiOperationLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AiOperationLogEntity)

    @Query("DELETE FROM ai_operation_logs")
    suspend fun deleteAll()
}
