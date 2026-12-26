package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "artworks")
data class SavedArtworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val heroId: String,
    val worldId: String,
    val templateKind: String,
    val imagePath: String,
    val backgroundMode: String,
    val collectionName: String = "My Heroes",
    val isMagicArt: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val completed: Boolean = true,
    val starsEarned: Int = 3,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlocked: Boolean = true,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hero_customizations")
data class HeroCustomizationEntity(
    @PrimaryKey val heroId: String,
    val armorTintHex: Long = 0L,
    val energyPatternIndex: Int = 0,
    val coreEffectIndex: Int = 0,
    val helmetAccentHex: Long = 0L,
    val shoulderAccentHex: Long = 0L,
    val gloveAccentHex: Long = 0L,
    val bootAccentHex: Long = 0L,
    val auraEffectIndex: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Stores owner-edited info or uploaded photo overrides for ANY built-in hero without losing defaults. */
@Entity(tableName = "hero_overrides")
data class HeroOverrideEntity(
    @PrimaryKey val heroId: String,
    val name: String = "",
    val heroType: String = "",
    val costumeDesc: String = "",
    val helmetDesc: String = "",
    val mainColorsText: String = "",
    val eyeColorText: String = "",
    val chestSymbol: String = "",
    val powersText: String = "",
    val abilitiesText: String = "",
    val strengthsText: String = "",
    val skillsText: String = "",
    val missionText: String = "",
    val homeWorld: String = "",
    val factsText: String = "",
    val customImagePath: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

/** Stores brand new superheroes uploaded by the owner OR created in Create Your Own Hero. */
@Entity(tableName = "custom_heroes")
data class CustomHeroEntity(
    @PrimaryKey val id: String,
    val name: String,
    val heroType: String = "Original Hero",
    val costumeDesc: String = "",
    val helmetStyle: Int = 0,
    val armorStyle: Int = 0,
    val primaryColorHex: Long = 0xFF1E90FFL,
    val secondaryColorHex: Long = 0xFF00E5FFL,
    val eyeColorHex: Long = 0xFF38D4FFL,
    val chestEmblemIndex: Int = 0,
    val energyEffectIndex: Int = 0,
    val hasCape: Boolean = false,
    val powersText: String = "",
    val abilitiesText: String = "",
    val homeWorld: String = "Blue Galaxy World",
    val imagePath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_records")
data class QuizRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val difficulty: String,
    val score: Int,
    val totalQuestions: Int,
    val playedAt: Long = System.currentTimeMillis()
)
