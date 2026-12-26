package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.AchievementEntity
import com.example.data.local.CustomHeroEntity
import com.example.data.local.HeroCustomizationEntity
import com.example.data.local.HeroOverrideEntity
import com.example.data.local.JsmdDao
import com.example.data.local.MissionProgressEntity
import com.example.data.local.QuizRecordEntity
import com.example.data.local.SavedArtworkEntity
import com.example.data.model.HeroId
import com.example.data.model.JnspCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class JsmdRepository(
    private val context: Context,
    private val dao: JsmdDao
) {
    val artworks: Flow<List<SavedArtworkEntity>> = dao.observeArtworks()
    val missionProgress: Flow<List<MissionProgressEntity>> = dao.observeMissionProgress()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val customizations: Flow<List<HeroCustomizationEntity>> = dao.observeCustomizations()
    val heroOverrides: Flow<List<HeroOverrideEntity>> = dao.observeHeroOverrides()
    val customHeroes: Flow<List<CustomHeroEntity>> = dao.observeCustomHeroes()
    val quizRecords: Flow<List<QuizRecordEntity>> = dao.observeQuizRecords()

    private val artworksDir: File
        get() = File(context.filesDir, "artworks").apply { if (!exists()) mkdirs() }

    suspend fun saveArtwork(
        existingId: Long?,
        title: String,
        heroId: String,
        worldId: String,
        templateKind: String,
        backgroundMode: String,
        isMagicArt: Boolean,
        collectionName: String,
        bitmap: Bitmap
    ): Long = withContext(Dispatchers.IO) {
        val fileName = if (existingId != null && existingId > 0L) {
            val prev = dao.getArtworkById(existingId)
            prev?.imagePath?.let { File(it).name } ?: "jsmd_${System.currentTimeMillis()}.png"
        } else {
            "jsmd_${System.currentTimeMillis()}.png"
        }
        val file = File(artworksDir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val now = System.currentTimeMillis()
        val prevEntity = existingId?.takeIf { it > 0L }?.let { dao.getArtworkById(it) }
        val entity = SavedArtworkEntity(
            id = prevEntity?.id ?: 0L,
            title = title.trim().ifEmpty { "JSMD Superhero Art" },
            heroId = heroId,
            worldId = worldId,
            templateKind = templateKind,
            imagePath = file.absolutePath,
            backgroundMode = backgroundMode,
            collectionName = collectionName.trim().ifEmpty { "My Heroes" },
            isMagicArt = isMagicArt,
            createdAt = prevEntity?.createdAt ?: now,
            updatedAt = now
        )
        val newId = dao.upsertArtwork(entity)
        evaluateAchievementsAfterSave(heroId, worldId, isMagicArt)
        newId
    }

    suspend fun renameArtwork(id: Long, newTitle: String, collectionName: String) {
        dao.renameArtwork(id, newTitle.trim().ifEmpty { "JNSP Artwork" }, collectionName.trim().ifEmpty { "My Heroes" }, System.currentTimeMillis())
    }

    suspend fun deleteArtwork(entity: SavedArtworkEntity) = withContext(Dispatchers.IO) {
        File(entity.imagePath).takeIf { it.exists() }?.delete()
        dao.deleteArtworkById(entity.id)
    }

    suspend fun completeMission(missionId: String) {
        val mission = JnspCatalog.missions.firstOrNull { it.id == missionId } ?: return
        dao.upsertMissionProgress(
            MissionProgressEntity(
                missionId = missionId,
                completed = true,
                starsEarned = mission.starsReward,
                completedAt = System.currentTimeMillis()
            )
        )
        when (mission.heroId) {
            HeroId.BLUE_MASTER -> unlockAchievement("blue_artist")
            HeroId.RED_MASTER -> unlockAchievement("red_artist")
            HeroId.MECHA_DESTROYER -> unlockAchievement("mecha_creator")
            HeroId.DARK_WARRIOR -> unlockAchievement("dark_artist")
        }
        val completedCount = dao.observeMissionProgress().first().count { it.completed }
        if (completedCount >= 5) unlockAchievement("magic_champion")
    }

    suspend fun saveCustomization(customization: HeroCustomizationEntity) {
        dao.upsertCustomization(customization.copy(updatedAt = System.currentTimeMillis()))
        unlockAchievement("team_designer")
    }

    suspend fun restoreOriginalHero(heroId: HeroId) {
        dao.deleteCustomization(heroId.routeKey)
    }

    suspend fun saveHeroOverride(override: HeroOverrideEntity) {
        dao.upsertHeroOverride(override.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun saveCustomHero(hero: CustomHeroEntity) {
        dao.upsertCustomHero(hero)
        unlockAchievement("team_designer")
    }

    suspend fun deleteCustomHero(id: String) {
        dao.deleteCustomHero(id)
    }

    suspend fun recordQuizResult(difficulty: String, score: Int, total: Int) {
        dao.insertQuizRecord(QuizRecordEntity(difficulty = difficulty, score = score, totalQuestions = total))
        if (score >= (total + 1) / 2) unlockAchievement("color_master")
    }

    suspend fun unlockAchievement(id: String) {
        dao.insertAchievement(AchievementEntity(achievementId = id, unlocked = true))
    }

    private suspend fun evaluateAchievementsAfterSave(heroId: String, worldId: String, isMagicArt: Boolean) {
        val all = dao.observeArtworks().first()
        if (all.isNotEmpty()) unlockAchievement("first_drawing")
        if (all.size >= 3) unlockAchievement("color_master")
        when (heroId) {
            "blue_master" -> unlockAchievement("blue_artist")
            "red_master" -> unlockAchievement("red_artist")
            "mecha_destroyer" -> unlockAchievement("mecha_creator")
            "dark_warrior" -> unlockAchievement("dark_artist")
        }
        if (isMagicArt || worldId == "blue_galaxy" || worldId == "space_station" || worldId == "rainbow_art" || worldId == "star_universe") {
            unlockAchievement("galaxy_painter")
        }
    }

    suspend fun exportPngToGallery(title: String, bitmap: Bitmap): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "jsmd_art" }
            val filename = "${safeName}_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/JSMD")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create image record")
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: error("Could not open image output stream")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        }
    }

    suspend fun createShareIntent(title: String, bitmap: Bitmap): Intent = withContext(Dispatchers.IO) {
        val shareDir = File(context.cacheDir, "shared_art").apply { if (!exists()) mkdirs() }
        val file = File(shareDir, "jsmd_share_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "Created in JNSP Mysterious Drawing (JSMD)!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
