package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SavedArtworkEntity::class,
        MissionProgressEntity::class,
        AchievementEntity::class,
        HeroCustomizationEntity::class,
        HeroOverrideEntity::class,
        CustomHeroEntity::class,
        QuizRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class JsmdDatabase : RoomDatabase() {
    abstract fun jsmdDao(): JsmdDao

    companion object {
        @Volatile
        private var INSTANCE: JsmdDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hero_overrides` (
                        `heroId` TEXT NOT NULL PRIMARY KEY,
                        `name` TEXT NOT NULL,
                        `heroType` TEXT NOT NULL,
                        `costumeDesc` TEXT NOT NULL,
                        `helmetDesc` TEXT NOT NULL,
                        `mainColorsText` TEXT NOT NULL,
                        `eyeColorText` TEXT NOT NULL,
                        `chestSymbol` TEXT NOT NULL,
                        `powersText` TEXT NOT NULL,
                        `abilitiesText` TEXT NOT NULL,
                        `strengthsText` TEXT NOT NULL,
                        `skillsText` TEXT NOT NULL,
                        `missionText` TEXT NOT NULL,
                        `homeWorld` TEXT NOT NULL,
                        `factsText` TEXT NOT NULL,
                        `customImagePath` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_heroes` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `name` TEXT NOT NULL,
                        `heroType` TEXT NOT NULL,
                        `costumeDesc` TEXT NOT NULL,
                        `helmetStyle` INTEGER NOT NULL,
                        `armorStyle` INTEGER NOT NULL,
                        `primaryColorHex` INTEGER NOT NULL,
                        `secondaryColorHex` INTEGER NOT NULL,
                        `eyeColorHex` INTEGER NOT NULL,
                        `chestEmblemIndex` INTEGER NOT NULL,
                        `energyEffectIndex` INTEGER NOT NULL,
                        `hasCape` INTEGER NOT NULL,
                        `powersText` TEXT NOT NULL,
                        `abilitiesText` TEXT NOT NULL,
                        `homeWorld` TEXT NOT NULL,
                        `imagePath` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `score` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `playedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): JsmdDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JsmdDatabase::class.java,
                    "jsmd_studio.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
