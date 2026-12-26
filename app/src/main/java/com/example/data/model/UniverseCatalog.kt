package com.example.data.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

// -----------------------------------------------------------------------------
// 1. SUPERPOWER ARENA DATA MODELS
// -----------------------------------------------------------------------------

enum class PowerEffectStyle {
    ENERGY_BLAST,
    SHIELD_DOME,
    SPEED_BOLTS,
    ENERGY_WAVE,
    POWER_JUMP,
    COSMIC_NOVA
}

data class HeroPower(
    val id: String,
    val name: String,
    val description: String,
    val effectStyle: PowerEffectStyle,
    val energyCost: Int,
    val powerRating: Int
)

data class HeroPowerStats(
    val energyLevel: Int,
    val animationStrength: Int,
    val speed: Int,
    val shieldEffect: Int,
    val accuracy: Int,
    val specialEffect: Int
)

enum class ArenaTargetKind(
    val title: String,
    val subtitle: String,
    val maxIntegrity: Int,
    val accentHex: Long
) {
    ENERGY_SHIELD("Energy Shield Target", "Test barrier reflection & pulse strength", 100, 0xFF38B6FF),
    TRAINING_ROBOT("Training Robot", "Safe practice target for superhero blasts", 120, 0xFF00E5FF),
    CRYSTAL_TARGET("Crystal Target", "Harmonic crystal that glows when charged", 90, 0xFFA259FF),
    MOVING_TARGET("Moving Target", "Agile drone testing speed & accuracy", 100, 0xFFFFC83D),
    ENERGY_WALL("Energy Wall", "High-resistance cosmic wall simulator", 150, 0xFFFF4DA6),
    DEFENSE_SIMULATOR("Defense Simulator", "Incoming wave test for shield timing", 110, 0xFF22E58B)
}

// -----------------------------------------------------------------------------
// 2. HERO POWER FUSION LAB MODELS & ENGINE
// -----------------------------------------------------------------------------

data class SavedFusion(
    val id: String,
    val name: String,
    val parentIds: List<String>,
    val parentNames: List<String>,
    val description: String,
    val emblemTitle: String,
    val powers: List<String>,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val energyRating: Int,
    val accuracy: Int,
    val speed: Int,
    val control: Int,
    val shieldPerformance: Int,
    val createdAt: Long = System.currentTimeMillis()
) {
    val primaryColor: Color get() = Color(primaryColorHex)
    val secondaryColor: Color get() = Color(secondaryColorHex)
}

data class FusionBlueprint(
    val key: Set<String>,
    val name: String,
    val description: String,
    val emblemTitle: String,
    val powers: List<String>
)

object FusionEngine {
    val namedCombos: List<FusionBlueprint> = listOf(
        FusionBlueprint(
            key = setOf("blue_master", "red_master"),
            name = "Plasma Legend",
            description = "Electric blue control meets crimson surge, creating balanced twin-core plasma armor.",
            emblemTitle = "Twin Plasma Star",
            powers = listOf("Plasma Beam", "Twin Energy Shield", "Hyper Dash", "Solar-Blue Wave", "Cosmic Leap", "Legend Mode")
        ),
        FusionBlueprint(
            key = setOf("thunder_hero", "speed_hero"),
            name = "Lightning Runner",
            description = "Storm energy fused with sonic velocity for dazzling golden-cyan lightning sprints.",
            emblemTitle = "Thunder Bolt Crest",
            powers = listOf("Bolt Dash", "Static Barrier", "Flash Sprint", "Thunder Pulse", "Sky Jump", "Storm Overdrive")
        ),
        FusionBlueprint(
            key = setOf("mecha_destroyer", "cyber_hero"),
            name = "Ultimate Tech Hero",
            description = "Reinforced mecha plating combined with digital cyber optics and precision drones.",
            emblemTitle = "Cyber Hex Reactor",
            powers = listOf("Reactor Beam", "Holo Matrix Shield", "Servo Boost", "Pulse Ring", "Jet Thrusters", "Omega Scan")
        ),
        FusionBlueprint(
            key = setOf("shadow_ninja", "dark_warrior"),
            name = "Shadow Master",
            description = "Stealth agility united with dark cosmic armor for mysterious violet starlight moves.",
            emblemTitle = "Eclipse Shadow Blade",
            powers = listOf("Shadow Bolt", "Umbra Cloak Shield", "Phantom Step", "Eclipse Wave", "Night Leap", "Shadow Vortex")
        )
    )

    fun fuse(selectedHeroes: List<LibraryHero>): SavedFusion {
        require(selectedHeroes.size in 2..3) { "Select 2 or 3 heroes to fuse." }
        val sortedIds = selectedHeroes.map { it.id }.sorted()
        val idSet = sortedIds.toSet()
        val named = namedCombos.firstOrNull { it.key == idSet }

        val first = selectedHeroes[0]
        val second = selectedHeroes[1]
        val third = selectedHeroes.getOrNull(2)

        val primaryColorHex = blendArgb(first.primaryColor, second.primaryColor, 0.5f)
        val secondaryColorHex = if (third != null) {
            blendArgb(first.secondaryColor, third.primaryColor, 0.55f)
        } else {
            blendArgb(second.secondaryColor, first.eyeColor, 0.45f)
        }

        val fusionName = named?.name ?: buildProceduralName(selectedHeroes)
        val description = named?.description ?: buildString {
            append("Cosmic fusion of ")
            append(selectedHeroes.joinToString(" + ") { it.name })
            append(". Blends their armor, color cores, and fictional hero abilities into a brand-new guardian!")
        }
        val emblem = named?.emblemTitle ?: "${first.name.substringBefore(" ")}-${second.name.substringBefore(" ")} Core"
        val powers = named?.powers ?: listOf(
            "${first.name.substringBefore(" ")} Blast",
            "${second.name.substringBefore(" ")} Shield",
            "Turbo Fusion Dash",
            if (third != null) "${third.name.substringBefore(" ")} Wave" else "Prismatic Wave",
            "Gravity Leap",
            "Universe Fusion Mode"
        )

        val hash = abs(sortedIds.joinToString("-").hashCode())
        val bonus3 = if (third != null) 7 else 0
        return SavedFusion(
            id = "fusion_${sortedIds.joinToString("_")}",
            name = fusionName,
            parentIds = sortedIds,
            parentNames = selectedHeroes.map { it.name },
            description = description,
            emblemTitle = emblem,
            powers = powers,
            primaryColorHex = primaryColorHex,
            secondaryColorHex = secondaryColorHex,
            energyRating = (82 + (hash % 14) + bonus3).coerceIn(75, 100),
            accuracy = (78 + ((hash / 3) % 18) + bonus3 / 2).coerceIn(72, 100),
            speed = (76 + ((hash / 7) % 20) + bonus3 / 2).coerceIn(70, 100),
            control = (80 + ((hash / 11) % 16) + bonus3 / 2).coerceIn(74, 100),
            shieldPerformance = (79 + ((hash / 13) % 17) + bonus3).coerceIn(72, 100)
        )
    }

    private fun buildProceduralName(heroes: List<LibraryHero>): String {
        val prefixes = heroes.map { it.name.substringBefore(" ") }
        val suffixes = listOf("Prime", "Nova", "Titan", "Fusion", "Omega", "Guardian", "Vanguard")
        val idx = abs(heroes.joinToString { it.id }.hashCode()) % suffixes.size
        return if (heroes.size == 2) {
            "${prefixes[0]}-${prefixes[1]} ${suffixes[idx]}"
        } else {
            "${prefixes[0]} ${prefixes[1]} Tri-${suffixes[idx]}"
        }
    }

    private fun blendArgb(a: Color, b: Color, t: Float): Long {
        val r = ((a.red * (1f - t) + b.red * t) * 255f).toInt().coerceIn(0, 255)
        val g = ((a.green * (1f - t) + b.green * t) * 255f).toInt().coerceIn(0, 255)
        val bl = ((a.blue * (1f - t) + b.blue * t) * 255f).toInt().coerceIn(0, 255)
        return (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or bl.toLong()
    }

    fun toJson(list: List<SavedFusion>): String {
        val arr = JSONArray()
        list.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("parentIds", JSONArray(f.parentIds))
                put("parentNames", JSONArray(f.parentNames))
                put("description", f.description)
                put("emblemTitle", f.emblemTitle)
                put("powers", JSONArray(f.powers))
                put("primaryColorHex", f.primaryColorHex)
                put("secondaryColorHex", f.secondaryColorHex)
                put("energyRating", f.energyRating)
                put("accuracy", f.accuracy)
                put("speed", f.speed)
                put("control", f.control)
                put("shieldPerformance", f.shieldPerformance)
                put("createdAt", f.createdAt)
            })
        }
        return arr.toString()
    }

    fun fromJson(raw: String): List<SavedFusion> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val pIds = o.optJSONArray("parentIds")?.toStringList().orEmpty()
                    val pNames = o.optJSONArray("parentNames")?.toStringList().orEmpty()
                    val powers = o.optJSONArray("powers")?.toStringList().orEmpty()
                    add(
                        SavedFusion(
                            id = o.optString("id", "fusion_$i"),
                            name = o.optString("name", "Fusion Hero"),
                            parentIds = pIds,
                            parentNames = pNames,
                            description = o.optString("description", ""),
                            emblemTitle = o.optString("emblemTitle", "Fusion Core"),
                            powers = powers,
                            primaryColorHex = o.optLong("primaryColorHex", 0xFF1E90FF),
                            secondaryColorHex = o.optLong("secondaryColorHex", 0xFFA259FF),
                            energyRating = o.optInt("energyRating", 85),
                            accuracy = o.optInt("accuracy", 82),
                            speed = o.optInt("speed", 84),
                            control = o.optInt("control", 80),
                            shieldPerformance = o.optInt("shieldPerformance", 83),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

// -----------------------------------------------------------------------------
// 3. CUSTOM VIDEO LESSONS (OWNER/ADMIN SUPPORT — NO FAKE URLS)
// -----------------------------------------------------------------------------

enum class LessonCategory(val label: String) {
    ALL("All"),
    SUPERHERO_DRAWING("Superhero Drawing"),
    SUPERHERO_COLORING("Superhero Coloring"),
    ANIMAL("Animal Drawing"),
    VEHICLE("Vehicle Drawing"),
    MACHINE("Machine Drawing"),
    BEGINNER("Beginner"),
    ADVANCED("Advanced")
}

data class CustomVideoLesson(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val videoUrlOrUri: String,
    val stepsText: String,
    val createdAt: Long = System.currentTimeMillis()
)

object CustomLessonCodec {
    fun toJson(list: List<CustomVideoLesson>): String {
        val arr = JSONArray()
        list.forEach { l ->
            arr.put(JSONObject().apply {
                put("id", l.id)
                put("title", l.title)
                put("category", l.category)
                put("difficulty", l.difficulty)
                put("videoUrlOrUri", l.videoUrlOrUri)
                put("stepsText", l.stepsText)
                put("createdAt", l.createdAt)
            })
        }
        return arr.toString()
    }

    fun fromJson(raw: String): List<CustomVideoLesson> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CustomVideoLesson(
                            id = o.optString("id", "custom_lesson_$i"),
                            title = o.optString("title", "Lesson"),
                            category = o.optString("category", LessonCategory.SUPERHERO_DRAWING.label),
                            difficulty = o.optString("difficulty", "Beginner"),
                            videoUrlOrUri = o.optString("videoUrlOrUri", ""),
                            stepsText = o.optString("stepsText", ""),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

// -----------------------------------------------------------------------------
// 4. EXPANDED DRAWING STUDIO CATEGORIES & DIFFICULTY LEVELS
// -----------------------------------------------------------------------------

enum class DrawingCategory(val label: String) {
    SUPERHEROES("Superheroes"),
    ANIMALS("Animals"),
    VEHICLES("Vehicles"),
    MACHINES("Machines"),
    NATURE("Nature"),
    FANTASY("Fantasy"),
    BUILDINGS("Buildings"),
    FOOD("Food & Fruits")
}

enum class DrawingDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

data class DrawingSubject(
    val id: String,
    val name: String,
    val category: DrawingCategory,
    val tip: String
)

// -----------------------------------------------------------------------------
// 5. DAILY CHALLENGES & ACHIEVEMENTS
// -----------------------------------------------------------------------------

enum class DailyChallengeAction {
    DRAW,
    COLOR,
    ARENA,
    QUIZ,
    FUSION,
    LESSON
}

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val starsReward: Int,
    val action: DailyChallengeAction
)

data class UniverseAchievement(
    val id: String,
    val title: String,
    val description: String,
    val goal: Int,
    val starsValue: Int,
    val accentHex: Long
)

// -----------------------------------------------------------------------------
// 6. MAIN UNIVERSE CATALOG
// -----------------------------------------------------------------------------

object UniverseCatalog {

    val blueMasterPowers: List<HeroPower> = listOf(
        HeroPower("bm_blast", "Blue Energy Blast", "Fires a glowing electric-blue reactor beam at training targets.", PowerEffectStyle.ENERGY_BLAST, 18, 92),
        HeroPower("bm_shield", "Super Shield", "Projects a shimmering cobalt energy barrier for team defense.", PowerEffectStyle.SHIELD_DOME, 14, 90),
        HeroPower("bm_speed", "Super Speed", "Accelerates with electric-blue trails across the galaxy arena.", PowerEffectStyle.SPEED_BOLTS, 15, 88),
        HeroPower("bm_wave", "Energy Wave", "Releases expanding concentric blue rings to clear obstacles.", PowerEffectStyle.ENERGY_WAVE, 22, 91),
        HeroPower("bm_jump", "Power Jump", "Launches sky-high with reactor boot thrusters.", PowerEffectStyle.POWER_JUMP, 12, 85),
        HeroPower("bm_cosmic", "Cosmic Mode", "Unlocks full circular chest-core radiance across all systems.", PowerEffectStyle.COSMIC_NOVA, 30, 98)
    )

    fun powersForHero(hero: LibraryHero): List<HeroPower> {
        if (hero.id == "blue_master") return blueMasterPowers
        val short = hero.name.substringBefore(" ")
        val stylePrefix = when (hero.id) {
            "red_master" -> listOf("Crimson Plasma Blast", "Twin-Core Shield", "Red Surge Sprint", "Scarlet Wave", "Rocket Leap", "Red Core Overdrive")
            "mecha_destroyer" -> listOf("Cyan Fusion Beam", "Titan Alloy Shield", "Hydraulic Boost", "Reactor Pulse Wave", "Jetpack Jump", "Mecha Titan Mode")
            "dark_warrior" -> listOf("Shadow Energy Blast", "Dark Star Barrier", "Phantom Dash", "Eclipse Shockwave", "Night Vault", "Shadow Nova Mode")
            "shadow_ninja" -> listOf("Starlight Shuriken", "Smoke Veil Shield", "Silent Flash Step", "Ninja Cyclone", "Rooftop Leap", "Midnight Mode")
            "thunder_hero" -> listOf("Thunder Bolt Strike", "Static Dome Shield", "Lightning Dash", "Storm Echo Wave", "Cloud Jump", "Thunder King Mode")
            "speed_hero" -> listOf("Kinetic Bolt", "Aero Slip Shield", "Hypersonic Run", "Sonic Boom Wave", "Spring Vault", "Flashline Mode")
            "cyber_hero" -> listOf("Holo Laser Beam", "Firewall Shield", "Data Warp Dash", "Digital Ring Wave", "Pulse Thruster Jump", "Cyber Matrix Mode")
            "shadow_legend" -> listOf("Legend Shadow Beam", "Mysterious Void Shield", "Secret Rift Dash", "Galactic Shadow Wave", "Eclipse Sky Jump", "True Legend Mode")
            else -> listOf("$short Energy Blast", "$short Shield", "$short Speed Boost", "$short Shockwave", "$short Power Jump", "$short Cosmic Mode")
        }
        val hash = abs(hero.id.hashCode())
        return listOf(
            HeroPower("${hero.id}_p1", stylePrefix[0], "Signature fictional blast powered by ${hero.chestSymbol}.", PowerEffectStyle.ENERGY_BLAST, 18, 84 + (hash % 14)),
            HeroPower("${hero.id}_p2", stylePrefix[1], "Defensive energy dome tuned to ${hero.mainColorsText}.", PowerEffectStyle.SHIELD_DOME, 14, 82 + ((hash / 3) % 15)),
            HeroPower("${hero.id}_p3", stylePrefix[2], "High-speed burst across ${hero.homeWorld}.", PowerEffectStyle.SPEED_BOLTS, 15, 80 + ((hash / 5) % 17)),
            HeroPower("${hero.id}_p4", stylePrefix[3], "Expanding ripple effect showing hero range.", PowerEffectStyle.ENERGY_WAVE, 22, 83 + ((hash / 7) % 14)),
            HeroPower("${hero.id}_p5", stylePrefix[4], "Athletic leap with glowing boot sparks.", PowerEffectStyle.POWER_JUMP, 12, 79 + ((hash / 9) % 16)),
            HeroPower("${hero.id}_p6", stylePrefix[5], "Ultimate cosmic aura animation for showcase fun.", PowerEffectStyle.COSMIC_NOVA, 30, 91 + ((hash / 11) % 9))
        )
    }

    fun statsForHero(hero: LibraryHero): HeroPowerStats {
        val h = abs(hero.id.hashCode())
        return when (hero.id) {
            "blue_master" -> HeroPowerStats(94, 92, 88, 95, 91, 96)
            "red_master" -> HeroPowerStats(92, 91, 93, 86, 90, 94)
            "mecha_destroyer" -> HeroPowerStats(96, 95, 76, 98, 88, 93)
            "dark_warrior" -> HeroPowerStats(93, 94, 90, 89, 92, 97)
            "shadow_legend" -> HeroPowerStats(99, 98, 95, 94, 96, 100)
            else -> HeroPowerStats(
                energyLevel = 78 + (h % 19),
                animationStrength = 80 + ((h / 2) % 17),
                speed = 74 + ((h / 3) % 23),
                shieldEffect = 75 + ((h / 5) % 22),
                accuracy = 77 + ((h / 7) % 20),
                specialEffect = 82 + ((h / 11) % 16)
            )
        }
    }

    val drawingSubjects: List<DrawingSubject> = listOf(
        // Animals
        DrawingSubject("cat", "Cat", DrawingCategory.ANIMALS, "Start with a soft circle head, pointy ears, and a curved tail!"),
        DrawingSubject("dog", "Dog", DrawingCategory.ANIMALS, "Draw floppy ears, a friendly snout, and a wagging tail."),
        DrawingSubject("lion", "Lion", DrawingCategory.ANIMALS, "Add a fluffy zigzag mane around the round face."),
        DrawingSubject("elephant", "Elephant", DrawingCategory.ANIMALS, "Big fan ears and a sweeping trunk make it fun!"),
        DrawingSubject("rabbit", "Rabbit", DrawingCategory.ANIMALS, "Two tall oval ears and a puffy cotton tail."),
        DrawingSubject("bird", "Bird", DrawingCategory.ANIMALS, "A teardrop body with a bright beak and layered wing."),
        DrawingSubject("dinosaur", "Dinosaur", DrawingCategory.ANIMALS, "Curved neck, chunky legs, and playful back plates."),
        DrawingSubject("fish", "Fish", DrawingCategory.ANIMALS, "An oval body with fan fins and sparkling bubble rings."),
        // Vehicles
        DrawingSubject("car", "Car", DrawingCategory.VEHICLES, "Two round wheels, sporty cabin arch, and bright headlights."),
        DrawingSubject("bus", "Bus", DrawingCategory.VEHICLES, "Long rectangle body with a row of happy passenger windows."),
        DrawingSubject("truck", "Truck", DrawingCategory.VEHICLES, "Strong cargo box paired with a sturdy front cab."),
        DrawingSubject("racing_car", "Racing Car", DrawingCategory.VEHICLES, "Low sleek nose, rear spoiler wing, and racing stripes."),
        DrawingSubject("train", "Train", DrawingCategory.VEHICLES, "Engine chimney, puffing clouds, and connected rail wheels."),
        DrawingSubject("airplane", "Airplane", DrawingCategory.VEHICLES, "Pointed fuselage, wide wings, and a tall tail fin."),
        DrawingSubject("helicopter", "Helicopter", DrawingCategory.VEHICLES, "Bubble cockpit with spinning rotor blades on top."),
        DrawingSubject("motorcycle", "Motorcycle", DrawingCategory.VEHICLES, "Bold twin wheels, curved frame, and glowing headlight."),
        // Machines
        DrawingSubject("robot", "Robot", DrawingCategory.MACHINES, "Square visor head, antenna, glowing chest dial, and blocky arms."),
        DrawingSubject("tractor", "Tractor", DrawingCategory.MACHINES, "Giant rear wheel, smaller front wheel, and tall exhaust pipe."),
        DrawingSubject("crane", "Crane", DrawingCategory.MACHINES, "Tall lattice tower extending an arm with a hanging hook."),
        DrawingSubject("excavator", "Construction Machine", DrawingCategory.MACHINES, "Heavy tread base, hinged boom arm, and digging bucket."),
        // Nature
        DrawingSubject("tree", "Tree", DrawingCategory.NATURE, "Strong trunk branching up into puffy leafy clouds."),
        DrawingSubject("flower", "Flower", DrawingCategory.NATURE, "Round smiling center surrounded by even petals."),
        DrawingSubject("mountain", "Mountains", DrawingCategory.NATURE, "Layered snowy peaks with a shining sun above."),
        DrawingSubject("ocean", "Ocean Wave", DrawingCategory.NATURE, "Rolling curved waves topped with cheerful foam curls."),
        // Fantasy
        DrawingSubject("dragon", "Dragon", DrawingCategory.FANTASY, "Horned crest, soaring bat wings, and a fiery tail tip."),
        DrawingSubject("unicorn", "Unicorn", DrawingCategory.FANTASY, "Curved horse head, swirling magic horn, and flowing mane."),
        DrawingSubject("magic_star", "Magic Portal", DrawingCategory.FANTASY, "Concentric rings glowing with floating cosmic stars."),
        // Buildings
        DrawingSubject("house", "House", DrawingCategory.BUILDINGS, "Classic pitched roof, cozy doorway, windows, and chimney."),
        DrawingSubject("castle", "Castle", DrawingCategory.BUILDINGS, "Twin battlement towers, flying flags, and arched gate."),
        DrawingSubject("bridge", "Bridge", DrawingCategory.BUILDINGS, "Sweeping suspension arc supported by tall vertical cables."),
        DrawingSubject("city", "Futuristic City", DrawingCategory.BUILDINGS, "Layered sci-fi towers, domes, and sky bridges."),
        // Food & Fruits
        DrawingSubject("apple", "Apple", DrawingCategory.FOOD, "Curved heart-like fruit with a crisp stem and leaf."),
        DrawingSubject("banana", "Banana", DrawingCategory.FOOD, "Gentle smiling crescent with curved peel tips."),
        DrawingSubject("cake", "Birthday Cake", DrawingCategory.FOOD, "Two frosted tiers topped with glowing candles."),
        DrawingSubject("cupcake", "Cartoon Cupcake", DrawingCategory.FOOD, "Crinkled wrapper cup with swirl icing and a cherry!")
    )

    val dailyMissions: List<DailyMission> = listOf(
        DailyMission("daily_draw", "Daily Drawing", "Draw a hero or category template in Drawing Studio.", 25, DailyChallengeAction.DRAW),
        DailyMission("daily_color", "Daily Coloring", "Color inside the outlines in Coloring Studio.", 25, DailyChallengeAction.COLOR),
        DailyMission("daily_arena", "Superpower Testing", "Test a hero power against a target in the Arena.", 20, DailyChallengeAction.ARENA),
        DailyMission("daily_quiz", "Hero Quiz", "Finish a superhero knowledge quiz challenge.", 30, DailyChallengeAction.QUIZ),
        DailyMission("daily_fusion", "Fusion Discovery", "Create & save a 2- or 3-hero fusion in the Fusion Lab.", 35, DailyChallengeAction.FUSION),
        DailyMission("daily_lesson", "Drawing Lesson", "Explore a step-by-step video lesson tutorial.", 20, DailyChallengeAction.LESSON)
    )

    val achievements: List<UniverseAchievement> = listOf(
        UniverseAchievement("ach_first_draw", "First Drawing", "Save your very first artwork in the gallery.", 1, 20, 0xFF38B6FF),
        UniverseAchievement("ach_master_artist", "Master Artist", "Save 5 creative artworks or colored sketches.", 5, 60, 0xFFFFC83D),
        UniverseAchievement("ach_coloring_champ", "Coloring Champion", "Save 3 colorful artworks to your collection.", 3, 40, 0xFFA259FF),
        UniverseAchievement("ach_power_explorer", "Superpower Explorer", "Test 5 hero powers in the Superpower Arena.", 5, 35, 0xFF00E5FF),
        UniverseAchievement("ach_fusion_creator", "Fusion Creator", "Save your first fused hero in the Fusion Lab.", 1, 45, 0xFFFF4DA6),
        UniverseAchievement("ach_fusion_scientist", "Fusion Scientist", "Discover and save 3 unique hero fusions.", 3, 80, 0xFFFF2A4B),
        UniverseAchievement("ach_quiz_master", "Quiz Master", "Complete 2 Superhero Quiz sessions.", 2, 50, 0xFF22E58B),
        UniverseAchievement("ach_arcade_star", "Mini Game Star", "Finish 3 challenges in the Mini Games Zone.", 3, 40, 0xFFFF9500),
        UniverseAchievement("ach_daily_winner", "Daily Challenge Winner", "Complete 3 daily missions.", 3, 65, 0xFFFFC83D),
        UniverseAchievement("ach_lesson_learner", "Academy Apprentice", "Watch or practice 1 drawing lesson.", 1, 25, 0xFF0EA5E9),
        UniverseAchievement("ach_secret_finder", "Shadow Legend Seeker", "Unlock the secret hero JNSP Shadow Legend.", 1, 100, 0xFFA259FF)
    )

    fun parseDailyKeys(raw: String): Set<String> =
        runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
        }.getOrDefault(emptySet())

    fun encodeDailyKeys(keys: Set<String>): String = JSONArray(keys.toList()).toString()
}

private fun JSONArray.toStringList(): List<String> = buildList {
    for (i in 0 until length()) add(optString(i, ""))
}
