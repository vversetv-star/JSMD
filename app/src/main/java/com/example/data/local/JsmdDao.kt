package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JsmdDao {
    @Query("SELECT * FROM artworks ORDER BY updatedAt DESC")
    fun observeArtworks(): Flow<List<SavedArtworkEntity>>

    @Query("SELECT * FROM artworks WHERE id = :id LIMIT 1")
    suspend fun getArtworkById(id: Long): SavedArtworkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArtwork(artwork: SavedArtworkEntity): Long

    @Query("UPDATE artworks SET title = :title, collectionName = :collectionName, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameArtwork(id: Long, title: String, collectionName: String, updatedAt: Long)

    @Query("DELETE FROM artworks WHERE id = :id")
    suspend fun deleteArtworkById(id: Long)

    @Query("SELECT * FROM mission_progress")
    fun observeMissionProgress(): Flow<List<MissionProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissionProgress(progress: MissionProgressEntity)

    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Query("SELECT * FROM hero_customizations")
    fun observeCustomizations(): Flow<List<HeroCustomizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomization(customization: HeroCustomizationEntity)

    @Query("DELETE FROM hero_customizations WHERE heroId = :heroId")
    suspend fun deleteCustomization(heroId: String)

    // New v2 queries
    @Query("SELECT * FROM hero_overrides")
    fun observeHeroOverrides(): Flow<List<HeroOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHeroOverride(override: HeroOverrideEntity)

    @Query("DELETE FROM hero_overrides WHERE heroId = :heroId")
    suspend fun deleteHeroOverride(heroId: String)

    @Query("SELECT * FROM custom_heroes ORDER BY createdAt DESC")
    fun observeCustomHeroes(): Flow<List<CustomHeroEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomHero(hero: CustomHeroEntity)

    @Query("DELETE FROM custom_heroes WHERE id = :id")
    suspend fun deleteCustomHero(id: String)

    @Query("SELECT * FROM quiz_records ORDER BY playedAt DESC LIMIT 20")
    fun observeQuizRecords(): Flow<List<QuizRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizRecord(record: QuizRecordEntity)
}
