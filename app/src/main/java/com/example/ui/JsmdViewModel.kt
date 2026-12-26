package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.local.AchievementEntity
import com.example.data.local.AppSettings
import com.example.data.local.CustomHeroEntity
import com.example.data.local.HeroCustomizationEntity
import com.example.data.local.HeroOverrideEntity
import com.example.data.local.JsmdDatabase
import com.example.data.local.MissionProgressEntity
import com.example.data.local.QuizRecordEntity
import com.example.data.local.SavedArtworkEntity
import com.example.data.local.SettingsStore
import com.example.data.local.WeeklyAttemptPolicy
import java.util.Locale
import com.example.data.model.AdventureMission
import com.example.data.model.CanvasBackground
import com.example.data.model.ExtendedCatalog
import com.example.data.model.HeroId
import com.example.data.model.JnspCatalog
import com.example.data.model.LibraryHero
import com.example.data.model.QuizDifficulty
import com.example.data.model.TemplateKind
import com.example.data.repository.JsmdRepository
import com.example.ui.drawing.DrawingVersion
import com.example.ui.drawing.TemplateGenerator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DrawLaunchConfig(
    val heroId: HeroId = HeroId.BLUE_MASTER,
    val worldId: String = "blue_galaxy",
    val template: TemplateKind = TemplateKind.FULL_BODY,
    val isMagicMode: Boolean = false,
    val missionId: String? = null,
    val editingArtworkId: Long? = null,
    val editingArtworkPath: String? = null,
    val editingArtworkTitle: String? = null,
    val overrideTitle: String? = null,
    val overrideHeroKey: String? = null,
    val overrideSourceDrawableRes: Int? = null,
    val overrideSourceFilePath: String? = null,
    val overrideVersion: DrawingVersion = DrawingVersion.COLORING_BW,
    val overrideForceOutline: Boolean? = null,
    val overrideIsPreMadeOutline: Boolean = false,
    val referenceSketchRes: Int? = null,
    val startInDrawReferenceMode: Boolean = false,
    val initialDrawingSubject: com.example.data.model.DrawingSubject? = null
)

data class JsmdUiState(
    val artworks: List<SavedArtworkEntity> = emptyList(),
    val completedMissionIds: Set<String> = emptySet(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val customizations: Map<String, HeroCustomizationEntity> = emptyMap(),
    val libraryHeroes: List<LibraryHero> = ExtendedCatalog.baseLibraryHeroes,
    val quizRecords: List<QuizRecordEntity> = emptyList(),
    val savedFusions: List<com.example.data.model.SavedFusion> = emptyList(),
    val customLessons: List<com.example.data.model.CustomVideoLesson> = emptyList(),
    val dailyCompletedIds: Set<String> = emptySet(),
    val settings: AppSettings = AppSettings(),
    val totalStars: Int = 0
)

private data class CoreFlowState(
    val artworks: List<SavedArtworkEntity>,
    val missions: List<MissionProgressEntity>,
    val achievements: List<AchievementEntity>,
    val customs: List<HeroCustomizationEntity>,
    val settings: AppSettings
)

sealed interface JsmdEvent {
    data class Toast(val message: String) : JsmdEvent
    data class LaunchShare(val intent: android.content.Intent) : JsmdEvent
    data class MissionReward(val mission: AdventureMission) : JsmdEvent
}

class JsmdViewModel(application: Application) : AndroidViewModel(application) {
    private val db = JsmdDatabase.getInstance(application)
    private val repository = JsmdRepository(application, db.jsmdDao())
    private val settingsStore = SettingsStore(application)
    val soundEngine = SoundEngine(application)

    private val _drawLaunch = MutableStateFlow(DrawLaunchConfig())
    val drawLaunch: StateFlow<DrawLaunchConfig> = _drawLaunch.asStateFlow()

    private val _studioHeroId = MutableStateFlow(HeroId.BLUE_MASTER)
    val studioHeroId: StateFlow<HeroId> = _studioHeroId.asStateFlow()

    private val _studioStartCustomize = MutableStateFlow(false)
    val studioStartCustomize: StateFlow<Boolean> = _studioStartCustomize.asStateFlow()

    private val _selectedHeroDetailId = MutableStateFlow("blue_master")
    val selectedHeroDetailId: StateFlow<String> = _selectedHeroDetailId.asStateFlow()

    private val _selectedWorldDetailId = MutableStateFlow("blue_galaxy")
    val selectedWorldDetailId: StateFlow<String> = _selectedWorldDetailId.asStateFlow()

    private val _showTutorialDialog = MutableStateFlow(false)
    val showTutorialDialog: StateFlow<Boolean> = _showTutorialDialog.asStateFlow()

    private val _introDone = MutableStateFlow(false)
    val introDone: StateFlow<Boolean> = _introDone.asStateFlow()

    private val _events = MutableSharedFlow<JsmdEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<JsmdEvent> = _events.asSharedFlow()

    private val coreFlow = combine(
        repository.artworks,
        repository.missionProgress,
        repository.achievements,
        repository.customizations,
        settingsStore.settingsFlow
    ) { artworks, missions, achievements, customs, settings ->
        CoreFlowState(artworks, missions, achievements, customs, settings)
    }

    private val extendedFlow = combine(
        repository.heroOverrides,
        repository.customHeroes,
        repository.quizRecords
    ) { overrides, customs, quizRecords ->
        Triple(overrides, customs, quizRecords)
    }

    val uiState: StateFlow<JsmdUiState> = combine(coreFlow, extendedFlow) { core, ext ->
        soundEngine.applySettings(
            musicEnabled = core.settings.backgroundMusicEnabled,
            sfxEnabled = core.settings.soundEffectsEnabled,
            musicVolume = core.settings.musicVolume,
            sfxVolume = core.settings.sfxVolume
        )

        val completedIds = core.missions.filter { it.completed }.map { it.missionId }.toSet()
        val achIds = core.achievements.filter { it.unlocked }.map { it.achievementId }.toSet()
        val missionStars = core.missions.sumOf { it.starsEarned }
        val badgeStars = JnspCatalog.achievements.filter { achIds.contains(it.id) }.sumOf { it.starsValue }
        val mergedHeroes = ExtendedCatalog.mergeWithOverridesAndCustom(
            overrides = ext.first.associateBy { it.heroId },
            customs = ext.second,
            includeSecretHero = core.settings.secretHeroUnlocked
        )
        val todayKey = WeeklyAttemptPolicy.currentDayKey()
        val allDailyKeys = com.example.data.model.UniverseCatalog.parseDailyKeys(core.settings.dailyCompletedKeysJson)
        val todayDone = allDailyKeys.filter { it.startsWith("$todayKey:") }.map { it.substringAfter(":") }.toSet()
        val dailyBonusStars = todayDone.sumOf { did ->
            com.example.data.model.UniverseCatalog.dailyMissions.firstOrNull { it.id == did }?.starsReward ?: 0
        }
        val fusions = com.example.data.model.FusionEngine.fromJson(core.settings.savedFusionsJson)
        val lessons = com.example.data.model.CustomLessonCodec.fromJson(core.settings.customLessonsJson)
        JsmdUiState(
            artworks = core.artworks,
            completedMissionIds = completedIds,
            unlockedAchievementIds = achIds,
            customizations = core.customs.associateBy { it.heroId },
            libraryHeroes = mergedHeroes,
            quizRecords = ext.third,
            savedFusions = fusions,
            customLessons = lessons,
            dailyCompletedIds = todayDone,
            settings = core.settings,
            totalStars = missionStars + badgeStars + dailyBonusStars
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), JsmdUiState())

    init {
        viewModelScope.launch {
            settingsStore.settingsFlow.collect { s ->
                if (!s.tutorialSeen) {
                    _showTutorialDialog.value = true
                }
            }
        }
    }

    fun dismissTutorial() {
        _showTutorialDialog.value = false
        viewModelScope.launch { settingsStore.markTutorialSeen() }
    }

    fun openTutorial() {
        soundEngine.playClick()
        _showTutorialDialog.value = true
    }

    fun finishIntro() {
        _introDone.value = true
    }

    fun replayIntro() {
        soundEngine.playClick()
        _introDone.value = false
    }

    fun prepareDraw(config: DrawLaunchConfig) {
        soundEngine.playSelectHero()
        _drawLaunch.value = config
    }

    fun prepare3DStudio(heroId: HeroId, customize: Boolean) {
        soundEngine.playSelectHero()
        _studioHeroId.value = heroId
        _studioStartCustomize.value = customize
    }

    fun selectHeroDetail(heroId: String) {
        soundEngine.playSelectHero()
        _selectedHeroDetailId.value = heroId
    }

    fun selectWorldDetail(worldId: String) {
        soundEngine.playClick()
        _selectedWorldDetailId.value = worldId
    }

    fun saveArtwork(
        existingId: Long?,
        title: String,
        heroKey: String,
        worldId: String,
        template: TemplateKind,
        bg: CanvasBackground,
        isMagic: Boolean,
        collection: String,
        bitmap: Bitmap
    ) {
        viewModelScope.launch {
            val savedId = repository.saveArtwork(
                existingId, title, heroKey, worldId, template.name, bg.name, isMagic, collection, bitmap
            )
            bitmap.recycle()
            soundEngine.playSaveArtwork()
            markDailyCompleted("daily_draw")
            _drawLaunch.value = _drawLaunch.value.copy(editingArtworkId = savedId)
            _events.emit(JsmdEvent.Toast("Saved \"$title\" to My Art Gallery!"))
        }
    }

    fun renameArtwork(id: Long, newTitle: String, collection: String) {
        viewModelScope.launch {
            repository.renameArtwork(id, newTitle, collection)
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("Renamed artwork!"))
        }
    }

    fun deleteArtwork(entity: SavedArtworkEntity) {
        viewModelScope.launch {
            repository.deleteArtwork(entity)
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("Deleted artwork."))
        }
    }

    fun exportBitmapPng(title: String, bitmap: Bitmap) {
        viewModelScope.launch {
            val res = repository.exportPngToGallery(title, bitmap)
            bitmap.recycle()
            res.onSuccess {
                soundEngine.playSaveArtwork()
                _events.emit(JsmdEvent.Toast("Exported PNG to Pictures/JSMD!"))
            }.onFailure {
                _events.emit(JsmdEvent.Toast("Could not export PNG: ${it.message}"))
            }
        }
    }

    fun shareBitmapPng(title: String, bitmap: Bitmap) {
        viewModelScope.launch {
            val intent = repository.createShareIntent(title, bitmap)
            bitmap.recycle()
            _events.emit(JsmdEvent.LaunchShare(intent))
        }
    }

    fun exportSavedArtwork(entity: SavedArtworkEntity) {
        viewModelScope.launch {
            val bmp = BitmapFactory.decodeFile(entity.imagePath) ?: run {
                _events.emit(JsmdEvent.Toast("Image file not found."))
                return@launch
            }
            exportBitmapPng(entity.title, bmp)
        }
    }

    fun shareSavedArtwork(entity: SavedArtworkEntity) {
        viewModelScope.launch {
            val bmp = BitmapFactory.decodeFile(entity.imagePath) ?: run {
                _events.emit(JsmdEvent.Toast("Image file not found."))
                return@launch
            }
            shareBitmapPng(entity.title, bmp)
        }
    }

    fun completeMission(missionId: String) {
        viewModelScope.launch {
            val mission = JnspCatalog.missions.firstOrNull { it.id == missionId } ?: return@launch
            repository.completeMission(missionId)
            soundEngine.playMissionReward()
            _events.emit(JsmdEvent.MissionReward(mission))
        }
    }

    fun saveCustomization(customization: HeroCustomizationEntity) {
        viewModelScope.launch {
            repository.saveCustomization(customization)
            soundEngine.playClick()
        }
    }

    fun restoreOriginalHero(heroId: HeroId) {
        viewModelScope.launch {
            repository.restoreOriginalHero(heroId)
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("${JnspCatalog.hero(heroId).name} restored to original look!"))
        }
    }

    fun uploadNewHero(name: String, uri: Uri) {
        viewModelScope.launch {
            val newId = "upload_${System.currentTimeMillis()}"
            val path = TemplateGenerator.importHeroPhoto(getApplication(), uri, newId)
            if (path == null) {
                _events.emit(JsmdEvent.Toast("Could not import image. Please pick a valid photo."))
                return@launch
            }
            val cleanName = name.trim().ifEmpty { "My Uploaded Hero" }
            repository.saveCustomHero(
                CustomHeroEntity(
                    id = newId,
                    name = cleanName,
                    heroType = "Uploaded Superhero",
                    costumeDesc = "Uploaded from your photo reference.",
                    powersText = "Custom superhero powers",
                    abilitiesText = "Tap Edit Profile to add abilities!",
                    imagePath = path
                )
            )
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Added $cleanName to your Superhero Collection!"))
        }
    }

    fun replaceHeroPhoto(heroId: String, uri: Uri) {
        viewModelScope.launch {
            val path = TemplateGenerator.importHeroPhoto(getApplication(), uri, heroId)
            if (path == null) {
                _events.emit(JsmdEvent.Toast("Could not load selected photo."))
                return@launch
            }
            val existingCustom = repository.customHeroes.first().firstOrNull { it.id == heroId }
            if (existingCustom != null) {
                repository.saveCustomHero(existingCustom.copy(imagePath = path))
            } else {
                val prevOverride = repository.heroOverrides.first().firstOrNull { it.heroId == heroId }
                val updated = prevOverride?.copy(customImagePath = path)
                    ?: HeroOverrideEntity(heroId = heroId, customImagePath = path)
                repository.saveHeroOverride(updated)
            }
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Updated reference photo & drawing templates!"))
        }
    }

    fun saveHeroOverride(override: HeroOverrideEntity) {
        viewModelScope.launch {
            repository.saveHeroOverride(override)
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Saved superhero profile!"))
        }
    }

    fun saveCustomHero(hero: CustomHeroEntity) {
        viewModelScope.launch {
            repository.saveCustomHero(hero)
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Created ${hero.name}!"))
        }
    }

    fun deleteCustomHero(heroId: String) {
        viewModelScope.launch {
            repository.deleteCustomHero(heroId)
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("Removed custom superhero."))
        }
    }

    fun recordQuizResult(difficulty: QuizDifficulty, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizResult(difficulty.label, score, total)
            markDailyCompleted("daily_quiz")
            soundEngine.playQuizComplete()
            _events.emit(JsmdEvent.Toast("Quiz finished: $score / $total!"))
        }
    }

    fun toggleSfx(enabled: Boolean) {
        soundEngine.sfxEnabled = enabled
        viewModelScope.launch { settingsStore.setSoundEffects(enabled) }
        if (enabled) soundEngine.playClick()
    }

    fun toggleMusic(enabled: Boolean) {
        soundEngine.musicEnabled = enabled
        viewModelScope.launch { settingsStore.setBackgroundMusic(enabled) }
        soundEngine.playClick()
    }

    fun setMusicVolume(volume: Float) {
        soundEngine.musicVolume = volume
        viewModelScope.launch { settingsStore.setMusicVolume(volume) }
    }

    fun setSfxVolume(volume: Float) {
        soundEngine.sfxVolume = volume
        viewModelScope.launch { settingsStore.setSfxVolume(volume) }
    }

    fun setDefaultBackground(bg: CanvasBackground) {
        viewModelScope.launch {
            settingsStore.setDefaultBackground(bg)
            soundEngine.playClick()
        }
    }

    private var secretSubmitInFlight = false

    fun submitSecretCode(code: String, onResult: (Boolean) -> Unit) {
        if (secretSubmitInFlight) return
        secretSubmitInFlight = true
        viewModelScope.launch {
            try {
                val settings = settingsStore.settingsFlow.first()
                if (settings.secretHeroUnlocked) {
                    onResult(true)
                    return@launch
                }
                if (!WeeklyAttemptPolicy.canAttemptThisWeek(settings.secretLastAttemptWeek)) {
                    _events.emit(JsmdEvent.Toast("Your weekly attempt has already been used. Come back next week!"))
                    onResult(false)
                    return@launch
                }
                val entered = code.trim().uppercase(Locale.US)
                val target = settings.secretCode.trim().uppercase(Locale.US)
                if (entered.isNotEmpty() && entered == target) {
                    settingsStore.unlockSecretHero()
                    soundEngine.playSecretUnlock()
                    _events.emit(JsmdEvent.Toast("SECRET HERO UNLOCKED: JNSP SHADOW LEGEND!"))
                    onResult(true)
                } else {
                    settingsStore.recordSecretAttempt()
                    soundEngine.playSecretDenied()
                    _events.emit(JsmdEvent.Toast("NOT QUITE! YOUR NEXT CHANCE WILL ARRIVE NEXT WEEK."))
                    onResult(false)
                }
            } finally {
                secretSubmitInFlight = false
            }
        }
    }

    fun ownerSaveSecretCode(newCode: String) {
        viewModelScope.launch {
            val clean = newCode.trim().uppercase(Locale.US)
            if (clean.isEmpty()) {
                _events.emit(JsmdEvent.Toast("Secret code cannot be empty."))
                return@launch
            }
            settingsStore.setSecretCode(clean)
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Secret code updated!"))
        }
    }

    fun ownerSaveYoutubeUrl(url: String) {
        viewModelScope.launch {
            val clean = url.trim()
            if (clean.isEmpty()) {
                _events.emit(JsmdEvent.Toast("YouTube URL cannot be empty."))
                return@launch
            }
            settingsStore.setYoutubeChannelUrl(clean)
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Channel link saved!"))
        }
    }

    fun ownerResetWeeklyAttempt() {
        viewModelScope.launch {
            settingsStore.clearWeeklyAttemptLock()
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("Weekly attempt lock reset!"))
        }
    }

    fun ownerResetSecretUnlock() {
        viewModelScope.launch {
            settingsStore.resetSecretHeroUnlock()
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("Secret Hero locked again."))
        }
    }

    // --- MEGA UNIVERSE ACTIONS ---

    private fun markDailyCompleted(missionId: String) {
        viewModelScope.launch {
            val s = settingsStore.settingsFlow.first()
            val key = "${WeeklyAttemptPolicy.currentDayKey()}:$missionId"
            val current = com.example.data.model.UniverseCatalog.parseDailyKeys(s.dailyCompletedKeysJson)
            if (key !in current) {
                settingsStore.setDailyCompletedKeysJson(
                    com.example.data.model.UniverseCatalog.encodeDailyKeys(current + key)
                )
            }
        }
    }

    fun saveFusion(fusion: com.example.data.model.SavedFusion) {
        viewModelScope.launch {
            val s = settingsStore.settingsFlow.first()
            val list = com.example.data.model.FusionEngine.fromJson(s.savedFusionsJson).toMutableList()
            list.removeAll { it.id == fusion.id }
            list.add(0, fusion)
            settingsStore.setSavedFusionsJson(com.example.data.model.FusionEngine.toJson(list))
            markDailyCompleted("daily_fusion")
            soundEngine.playMissionReward()
            _events.emit(JsmdEvent.Toast("Saved fusion hero: ${fusion.name}!"))
        }
    }

    fun deleteFusion(fusionId: String) {
        viewModelScope.launch {
            val s = settingsStore.settingsFlow.first()
            val updated = com.example.data.model.FusionEngine.fromJson(s.savedFusionsJson).filterNot { it.id == fusionId }
            settingsStore.setSavedFusionsJson(com.example.data.model.FusionEngine.toJson(updated))
            soundEngine.playClick()
        }
    }

    fun recordArenaTest() {
        viewModelScope.launch {
            settingsStore.incrementArenaTests()
            markDailyCompleted("daily_arena")
        }
    }

    fun recordMiniGamePlayed() {
        viewModelScope.launch { settingsStore.incrementMiniGamesPlayed() }
    }

    fun recordLessonPracticed() {
        viewModelScope.launch {
            settingsStore.incrementCompletedLessons()
            markDailyCompleted("daily_lesson")
        }
    }

    fun addCustomLesson(lesson: com.example.data.model.CustomVideoLesson) {
        viewModelScope.launch {
            val s = settingsStore.settingsFlow.first()
            val list = com.example.data.model.CustomLessonCodec.fromJson(s.customLessonsJson).toMutableList()
            list.add(0, lesson)
            settingsStore.setCustomLessonsJson(com.example.data.model.CustomLessonCodec.toJson(list))
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Published video lesson: ${lesson.title}"))
        }
    }

    fun deleteCustomLesson(lessonId: String) {
        viewModelScope.launch {
            val s = settingsStore.settingsFlow.first()
            val updated = com.example.data.model.CustomLessonCodec.fromJson(s.customLessonsJson).filterNot { it.id == lessonId }
            settingsStore.setCustomLessonsJson(com.example.data.model.CustomLessonCodec.toJson(updated))
            soundEngine.playClick()
        }
    }

    fun toggleAnimations(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setAnimationsEnabled(enabled) }
    }

    fun toggleReducedMotion(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setReducedMotion(enabled) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.setLanguageCode(code)
            _events.emit(JsmdEvent.Toast(if (code == "ur") "Roman Urdu preference saved!" else "English language saved!"))
        }
    }

    fun setDrawingSensitivity(value: Float) {
        viewModelScope.launch { settingsStore.setDrawingSensitivity(value) }
    }

    fun ownerUpdatePasscode(newPass: String) {
        viewModelScope.launch {
            settingsStore.setOwnerPasscode(newPass)
            soundEngine.playSuccess()
            _events.emit(JsmdEvent.Toast("Owner passcode updated!"))
        }
    }

    fun clearUniverseProgressOnly() {
        viewModelScope.launch {
            settingsStore.clearUniverseProgressOnly()
            soundEngine.playClick()
            _events.emit(JsmdEvent.Toast("Fusions & mini-game progress reset. Artworks preserved!"))
        }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
