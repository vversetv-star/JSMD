package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class HeroId(val routeKey: String) {
    BLUE_MASTER("blue_master"),
    RED_MASTER("red_master"),
    MECHA_DESTROYER("mecha_destroyer"),
    DARK_WARRIOR("dark_warrior");

    companion object {
        fun fromKey(key: String?): HeroId = entries.firstOrNull { it.routeKey == key } ?: BLUE_MASTER
    }
}

enum class CoreShape {
    CIRCLE,
    TRIANGLE,
    HEXAGON,
    V_EMBLEM
}

data class HeroProfile(
    val id: HeroId,
    val name: String,
    val shortTitle: String,
    val tagline: String,
    val description: String,
    val helmetDesc: String,
    val armorDesc: String,
    val chestCoreDesc: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val coreColor: Color,
    val coreShape: CoreShape,
    val baseArmorColor: Color,
    val signatureWorldId: String,
    @DrawableRes val portraitRes: Int,
    @DrawableRes val fullOutlineRes: Int,
    @DrawableRes val helmetOutlineRes: Int,
    @DrawableRes val chestOutlineRes: Int
)

enum class TemplateKind(val label: String, val subtitle: String) {
    FULL_BODY("Full Body", "Complete superhero armor"),
    HELMET("Helmet", "Original futuristic helmet"),
    FACE_MASK("Face Mask", "Close-up mask & glowing eyes"),
    CHEST_ARMOR("Chest Armor", "Energy core & chest plates"),
    ARMS_GLOVES("Arms & Gloves", "Gauntlets & power conduits"),
    LEGS_BOOTS("Legs & Boots", "Armored legs & energy boots"),
    ACTION_POSE("Action Pose", "Dynamic strike stance"),
    FLYING_POSE("Flying Pose", "Soaring above the city"),
    STANDING_POSE("Hero Stand", "Classic guardian pose"),
    POWER_POSE("Energy Power", "Charging ultimate core")
}

enum class BrushTool(val label: String, val isMagic: Boolean = false) {
    PENCIL("Pencil"),
    PAINTBRUSH("Brush"),
    FINE_MARKER("Fine"),
    THICK_MARKER("Marker"),
    CRAYON("Crayon"),
    WATERCOLOR("Water"),
    SPRAY("Spray"),
    GLOW("Glow", true),
    NEON("Neon", true),
    MAGIC("Magic", true),
    ERASER("Eraser"),
    FILL("Fill"),
    EYEDROPPER("Picker"),
    STICKER("Sticker")
}

enum class ColorCategory(val label: String) {
    BASIC("Basic"),
    NEON("Neon"),
    METALLIC("Metallic"),
    GLITTER("Glitter"),
    WATERCOLOR("Water"),
    GRADIENT("Gradient"),
    MAGICAL("Magical")
}

data class PaletteColor(
    val name: String,
    val color: Color,
    val secondaryColor: Color? = null,
    val isGlitter: Boolean = false,
    val isGradient: Boolean = false
)

enum class CanvasBackground(val label: String) {
    WHITE("Paper"),
    TRANSPARENT("Grid"),
    DARK_COSMOS("Cosmos"),
    WORLD_SCENE("World")
}

enum class HeroPose(val label: String) {
    STANDING("Stand"),
    POWER("Power"),
    FLYING("Fly"),
    BATTLE("Action")
}

enum class CameraView(val label: String, val yaw: Float, val pitch: Float, val zoom: Float) {
    FRONT("Front", 0f, 0f, 1.0f),
    BACK("Back", 180f, 0f, 1.0f),
    LEFT("Left", -72f, 4f, 1.05f),
    RIGHT("Right", 72f, 4f, 1.05f),
    HELMET("Helmet", 0f, 8f, 1.75f),
    CORE("Core", 0f, -6f, 1.65f)
}

data class DrawingWorld(
    val id: String,
    val name: String,
    val subtitle: String,
    val themeColor: Color,
    val accentColor: Color,
    val featuredHeroId: HeroId,
    val isMagicFocus: Boolean = false,
    @DrawableRes val backdropRes: Int? = null
)

data class AdventureMission(
    val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val heroId: HeroId,
    val worldId: String,
    val templateKind: TemplateKind,
    val starsReward: Int,
    val badgeName: String,
    val isMagicMode: Boolean = false
)

data class StickerAsset(
    val id: String,
    val label: String,
    val kind: StickerKind,
    val primaryColor: Color,
    val secondaryColor: Color
)

enum class StickerKind {
    MASK_BLUE, MASK_RED, ENERGY_CORE, LIGHTNING,
    STAR, PLANET, SPACESHIP, CRYSTAL,
    CITY_TOWER, JNSP_BADGE, PAINT_SPLASH, RAINBOW
}

data class AchievementInfo(
    val id: String,
    val title: String,
    val description: String,
    val color: Color,
    val starsValue: Int
)

object JnspCatalog {
    val heroes: List<HeroProfile> = listOf(
        HeroProfile(
            id = HeroId.BLUE_MASTER,
            name = "BLUE MASTER",
            shortTitle = "Electric Guardian",
            tagline = "Master of Blue Cosmic Energy",
            description = "Enclosed futuristic black helmet with bright glowing blue eyes, textured dark armor, electric-blue conduits, and the iconic circular glowing blue chest core.",
            helmetDesc = "Enclosed obsidian armor helmet with angled electric-blue glowing visor eyes.",
            armorDesc = "Athletic dark textured bodysuit lined with pulsing electric-blue power veins, black gauntlets, and armored boots.",
            chestCoreDesc = "Prominent circular glowing blue energy reactor centered in the chest plate.",
            primaryColor = Color(0xFF1E90FF),
            secondaryColor = Color(0xFF00E5FF),
            glowColor = Color(0xFF38B6FF),
            coreColor = Color(0xFF66EEFF),
            coreShape = CoreShape.CIRCLE,
            baseArmorColor = Color(0xFF101829),
            signatureWorldId = "blue_galaxy",
            portraitRes = R.drawable.img_hero_blue_master,
            fullOutlineRes = R.drawable.img_outline_blue_master,
            helmetOutlineRes = R.drawable.img_outline_blue_helmet,
            chestOutlineRes = R.drawable.img_outline_blue_chest
        ),
        HeroProfile(
            id = HeroId.RED_MASTER,
            name = "RED MASTER",
            shortTitle = "Crimson Striker",
            tagline = "Power of Crimson & Blue Core",
            description = "Fully enclosed black futuristic helmet with glowing red eyes, dark red armored accents, and the signature blue glowing chest energy emblem.",
            helmetDesc = "Sleek black battle helmet with intense glowing crimson visor eyes.",
            armorDesc = "Dark textured black-and-red armor plates with glowing red conduits across shoulders, arms, and legs.",
            chestCoreDesc = "Signature triangular glowing electric-blue chest core contrasting against crimson armor.",
            primaryColor = Color(0xFFFF2A4B),
            secondaryColor = Color(0xFF1E90FF),
            glowColor = Color(0xFFFF5268),
            coreColor = Color(0xFF38C9FF),
            coreShape = CoreShape.TRIANGLE,
            baseArmorColor = Color(0xFF1B1117),
            signatureWorldId = "red_energy",
            portraitRes = R.drawable.img_hero_red_master,
            fullOutlineRes = R.drawable.img_outline_red_master,
            helmetOutlineRes = R.drawable.img_outline_red_helmet,
            chestOutlineRes = R.drawable.img_outline_red_chest
        ),
        HeroProfile(
            id = HeroId.MECHA_DESTROYER,
            name = "MECHA DESTROYER",
            shortTitle = "Heavy Mech Titan",
            tagline = "Armored Steel & Cyan Power",
            description = "Colossal mechanical superhero forged from silver and dark metallic plates with bright cyan eyes and a massive hexagonal cyan chest reactor.",
            helmetDesc = "Heavy armored robotic helm with bright glowing cyan optical sensors.",
            armorDesc = "Layered silver, titanium, and dark metallic mechanical plates with cyan hydraulic power lines.",
            chestCoreDesc = "Large glowing hexagonal cyan fusion reactor powering the armored frame.",
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFF9EB4CC),
            glowColor = Color(0xFF42F3FF),
            coreColor = Color(0xFF9BFAFF),
            coreShape = CoreShape.HEXAGON,
            baseArmorColor = Color(0xFF283747),
            signatureWorldId = "mecha_city",
            portraitRes = R.drawable.img_hero_mecha_destroyer,
            fullOutlineRes = R.drawable.img_outline_mecha_destroyer,
            helmetOutlineRes = R.drawable.img_outline_mecha_helmet,
            chestOutlineRes = R.drawable.img_outline_mecha_chest
        ),
        HeroProfile(
            id = HeroId.DARK_WARRIOR,
            name = "DARK WARRIOR",
            shortTitle = "Shadow Mystic",
            tagline = "Wielder of Purple Shadow Energy",
            description = "Mysterious black shadow-themed armor with winged warrior helmet, flowing dark cape, glowing purple eyes, and a radiant purple energy emblem.",
            helmetDesc = "Sculpted shadow warrior helm with swept fin accents and glowing violet eyes.",
            armorDesc = "Obsidian shadow armor wrapped in a sweeping mystic cloak with purple energy streaks.",
            chestCoreDesc = "Winged violet energy emblem pulsing at the center of the dark chest plate.",
            primaryColor = Color(0xFFA259FF),
            secondaryColor = Color(0xFF6B21A8),
            glowColor = Color(0xFFC084FC),
            coreColor = Color(0xFFE0B3FF),
            coreShape = CoreShape.V_EMBLEM,
            baseArmorColor = Color(0xFF140D21),
            signatureWorldId = "dark_kingdom",
            portraitRes = R.drawable.img_hero_dark_warrior,
            fullOutlineRes = R.drawable.img_outline_dark_warrior,
            helmetOutlineRes = R.drawable.img_outline_dark_helmet,
            chestOutlineRes = R.drawable.img_outline_dark_chest
        )
    )

    fun hero(id: HeroId): HeroProfile = heroes.first { it.id == id }

    val colorPalettes: Map<ColorCategory, List<PaletteColor>> = mapOf(
        ColorCategory.BASIC to listOf(
            PaletteColor("Red", Color(0xFFE5253F)),
            PaletteColor("Blue", Color(0xFF1E78FF)),
            PaletteColor("Green", Color(0xFF16B35E)),
            PaletteColor("Yellow", Color(0xFFFFD426)),
            PaletteColor("Orange", Color(0xFFFF7A18)),
            PaletteColor("Purple", Color(0xFF7B3FE4)),
            PaletteColor("Pink", Color(0xFFFF5C9E)),
            PaletteColor("Black", Color(0xFF10131C)),
            PaletteColor("White", Color(0xFFF8FAFF)),
            PaletteColor("Brown", Color(0xFF7C4D2B))
        ),
        ColorCategory.NEON to listOf(
            PaletteColor("Neon Blue", Color(0xFF00C2FF)),
            PaletteColor("Neon Red", Color(0xFFFF1E56)),
            PaletteColor("Neon Green", Color(0xFF00FF87)),
            PaletteColor("Neon Purple", Color(0xFFBF40FF)),
            PaletteColor("Neon Pink", Color(0xFFFF2EE6)),
            PaletteColor("Neon Orange", Color(0xFFFF6E00)),
            PaletteColor("Neon Yellow", Color(0xFFEEFF00))
        ),
        ColorCategory.METALLIC to listOf(
            PaletteColor("Gold", Color(0xFFFFC93C), Color(0xFFB8860B)),
            PaletteColor("Silver", Color(0xFFD0D9E8), Color(0xFF7D8FA8)),
            PaletteColor("Bronze", Color(0xFFCD7F32), Color(0xFF7A4414)),
            PaletteColor("Platinum", Color(0xFFE8EEF5), Color(0xFF9BA8B8)),
            PaletteColor("Metal Blue", Color(0xFF2D6BB3), Color(0xFF0F2D57)),
            PaletteColor("Metal Red", Color(0xFFA82032), Color(0xFF540D18))
        ),
        ColorCategory.GLITTER to listOf(
            PaletteColor("Gold Glitter", Color(0xFFFFD54F), Color(0xFFFFFFFF), isGlitter = true),
            PaletteColor("Silver Glitter", Color(0xFFDDE7F5), Color(0xFFFFFFFF), isGlitter = true),
            PaletteColor("Blue Glitter", Color(0xFF29B6F6), Color(0xFFE1F5FE), isGlitter = true),
            PaletteColor("Purple Glitter", Color(0xFFB388FF), Color(0xFFF3E5F5), isGlitter = true),
            PaletteColor("Rainbow Glitter", Color(0xFFFF4DA6), Color(0xFF00E5FF), isGlitter = true, isGradient = true)
        ),
        ColorCategory.WATERCOLOR to listOf(
            PaletteColor("Soft Blue", Color(0xFF8ECAE6)),
            PaletteColor("Sky Blue", Color(0xFF72C3FF)),
            PaletteColor("Aqua", Color(0xFF64E6DC)),
            PaletteColor("Turquoise", Color(0xFF40CFC0)),
            PaletteColor("Lavender", Color(0xFFC5A3FF)),
            PaletteColor("Rose", Color(0xFFFFA6C1)),
            PaletteColor("Peach", Color(0xFFFFC49B)),
            PaletteColor("Mint", Color(0xFF9CF0C8)),
            PaletteColor("Pastel Yellow", Color(0xFFFFF099))
        ),
        ColorCategory.GRADIENT to listOf(
            PaletteColor("Blue-Purple", Color(0xFF1E90FF), Color(0xFFA259FF), isGradient = true),
            PaletteColor("Red-Orange", Color(0xFFFF2A4B), Color(0xFFFF9800), isGradient = true),
            PaletteColor("Rainbow", Color(0xFFFF2A4B), Color(0xFF00E5FF), isGradient = true),
            PaletteColor("Pink-Purple", Color(0xFFFF4DA6), Color(0xFF7B3FE4), isGradient = true),
            PaletteColor("Gold-Orange", Color(0xFFFFE042), Color(0xFFFF5E00), isGradient = true),
            PaletteColor("Cyan-Blue", Color(0xFF00E5FF), Color(0xFF0055FF), isGradient = true)
        ),
        ColorCategory.MAGICAL to listOf(
            PaletteColor("Galaxy Purple", Color(0xFF6B2CF5), Color(0xFFFF4DA6), isGradient = true, isGlitter = true),
            PaletteColor("Cosmic Blue", Color(0xFF0D47FF), Color(0xFF00F0FF), isGradient = true, isGlitter = true),
            PaletteColor("Electric Red", Color(0xFFFF1744), Color(0xFFFF9100), isGradient = true),
            PaletteColor("Crystal Cyan", Color(0xFF00F5FF), Color(0xFFB3E5FC), isGlitter = true),
            PaletteColor("Magic Green", Color(0xFF00E676), Color(0xFF00B0FF), isGradient = true, isGlitter = true)
        )
    )

    val worlds: List<DrawingWorld> = listOf(
        DrawingWorld(
            id = "blue_galaxy",
            name = "Blue Galaxy World",
            subtitle = "Floating planets & electric blue energy",
            themeColor = Color(0xFF1E90FF),
            accentColor = Color(0xFF00E5FF),
            featuredHeroId = HeroId.BLUE_MASTER,
            backdropRes = R.drawable.img_hero_blue_master
        ),
        DrawingWorld(
            id = "red_energy",
            name = "Red Energy World",
            subtitle = "Crimson crystals & power pulses",
            themeColor = Color(0xFFFF2A4B),
            accentColor = Color(0xFFFF8A5B),
            featuredHeroId = HeroId.RED_MASTER,
            backdropRes = R.drawable.img_hero_red_master
        ),
        DrawingWorld(
            id = "mecha_city",
            name = "Mecha Robot City",
            subtitle = "Metallic towers & cyan mech lights",
            themeColor = Color(0xFF00E5FF),
            accentColor = Color(0xFF9EB4CC),
            featuredHeroId = HeroId.MECHA_DESTROYER,
            backdropRes = R.drawable.img_hero_mecha_destroyer
        ),
        DrawingWorld(
            id = "dark_kingdom",
            name = "Dark Warrior Kingdom",
            subtitle = "Mystic castle & violet floating rocks",
            themeColor = Color(0xFFA259FF),
            accentColor = Color(0xFF6B21A8),
            featuredHeroId = HeroId.DARK_WARRIOR,
            backdropRes = R.drawable.img_hero_dark_warrior
        ),
        DrawingWorld(
            id = "rainbow_art",
            name = "Rainbow Art World",
            subtitle = "Vibrant clouds & floating brushes",
            themeColor = Color(0xFFFF4DA6),
            accentColor = Color(0xFFFFD426),
            featuredHeroId = HeroId.BLUE_MASTER,
            isMagicFocus = true
        ),
        DrawingWorld(
            id = "magic_water",
            name = "Magic Water World",
            subtitle = "Waterfalls, oceans & crystal lakes",
            themeColor = Color(0xFF00B4D8),
            accentColor = Color(0xFF72EFDD),
            featuredHeroId = HeroId.MECHA_DESTROYER,
            isMagicFocus = true
        ),
        DrawingWorld(
            id = "crystal_ice",
            name = "Crystal Ice World",
            subtitle = "Frozen peaks & glowing snowflakes",
            themeColor = Color(0xFF64DFDF),
            accentColor = Color(0xFFD6F5FF),
            featuredHeroId = HeroId.BLUE_MASTER
        ),
        DrawingWorld(
            id = "fire_light",
            name = "Fire & Light World",
            subtitle = "Warm glowing crystals & solar rays",
            themeColor = Color(0xFFFF6D00),
            accentColor = Color(0xFFFFD600),
            featuredHeroId = HeroId.RED_MASTER,
            isMagicFocus = true
        ),
        DrawingWorld(
            id = "space_station",
            name = "Space Art Station",
            subtitle = "Orbiting decks & flying spaceships",
            themeColor = Color(0xFF3A86FF),
            accentColor = Color(0xFF8338EC),
            featuredHeroId = HeroId.DARK_WARRIOR,
            isMagicFocus = true
        ),
        DrawingWorld(
            id = "training_world",
            name = "Hero Training World",
            subtitle = "Action poses & armor blueprint arena",
            themeColor = Color(0xFF22E58B),
            accentColor = Color(0xFF1E90FF),
            featuredHeroId = HeroId.BLUE_MASTER
        )
    )

    fun world(id: String?): DrawingWorld = worlds.firstOrNull { it.id == id } ?: worlds.first()

    val missions: List<AdventureMission> = listOf(
        AdventureMission(
            "m1", 1, "Original Blue Master",
            "Color the Blue Master in his signature black armor and glowing electric-blue core.",
            HeroId.BLUE_MASTER, "blue_galaxy", TemplateKind.FULL_BODY, 3, "Blue Master Artist"
        ),
        AdventureMission(
            "m2", 2, "Crimson Armor Forge",
            "Design a blazing Red Master armor look while protecting his blue chest emblem.",
            HeroId.RED_MASTER, "red_energy", TemplateKind.CHEST_ARMOR, 3, "Red Master Artist"
        ),
        AdventureMission(
            "m3", 3, "Mecha Steel Shine",
            "Paint Mecha Destroyer's heavy metallic armor plates and cyan power core.",
            HeroId.MECHA_DESTROYER, "mecha_city", TemplateKind.FULL_BODY, 3, "Mecha Creator"
        ),
        AdventureMission(
            "m4", 4, "Shadow Energy Art",
            "Create a magical glowing purple aura around the Dark Warrior.",
            HeroId.DARK_WARRIOR, "dark_kingdom", TemplateKind.POWER_POSE, 4, "Dark Warrior Artist", true
        ),
        AdventureMission(
            "m5", 5, "Futuristic Hero City",
            "Paint glowing skyscrapers and flying lights inside Mecha Robot City.",
            HeroId.MECHA_DESTROYER, "mecha_city", TemplateKind.FLYING_POSE, 3, "City Architect", true
        ),
        AdventureMission(
            "m6", 6, "Colorful Galaxy Paint",
            "Swirl neon stars, rainbow nebulas, and cosmic sparkles in Rainbow Art World.",
            HeroId.BLUE_MASTER, "rainbow_art", TemplateKind.ACTION_POSE, 4, "Galaxy Painter", true
        ),
        AdventureMission(
            "m7", 7, "Magic Energy Emblem",
            "Design and glow-paint a legendary superhero chest emblem.",
            HeroId.RED_MASTER, "fire_light", TemplateKind.CHEST_ARMOR, 3, "Emblem Master", true
        ),
        AdventureMission(
            "m8", 8, "Superhero Team Poster",
            "Decorate a cosmic poster with stickers, planets, and energy streaks.",
            HeroId.BLUE_MASTER, "space_station", TemplateKind.STANDING_POSE, 5, "Team Designer", true
        ),
        AdventureMission(
            "m9", 9, "Starship Rescue Art",
            "Color a soaring hero flight pose in the Space Art Station.",
            HeroId.DARK_WARRIOR, "space_station", TemplateKind.FLYING_POSE, 4, "Star Pilot", true
        ),
        AdventureMission(
            "m10", 10, "Original Suit Concept",
            "Invent your own colorful training-arena superhero style!",
            HeroId.RED_MASTER, "training_world", TemplateKind.HELMET, 5, "Legend Creator"
        )
    )

    val stickers: List<StickerAsset> = listOf(
        StickerAsset("s1", "Blue Mask", StickerKind.MASK_BLUE, Color(0xFF1E90FF), Color(0xFF00E5FF)),
        StickerAsset("s2", "Red Mask", StickerKind.MASK_RED, Color(0xFFFF2A4B), Color(0xFF1E90FF)),
        StickerAsset("s3", "Energy Core", StickerKind.ENERGY_CORE, Color(0xFF00E5FF), Color(0xFFFFFFFF)),
        StickerAsset("s4", "Lightning", StickerKind.LIGHTNING, Color(0xFFFFD426), Color(0xFF00E5FF)),
        StickerAsset("s5", "Power Star", StickerKind.STAR, Color(0xFFFFC83D), Color(0xFFFFF59D)),
        StickerAsset("s6", "Planet", StickerKind.PLANET, Color(0xFFA259FF), Color(0xFF00E5FF)),
        StickerAsset("s7", "Spaceship", StickerKind.SPACESHIP, Color(0xFF9EB4CC), Color(0xFF1E90FF)),
        StickerAsset("s8", "Crystal", StickerKind.CRYSTAL, Color(0xFF00F5FF), Color(0xFF7B3FE4)),
        StickerAsset("s9", "Sky Tower", StickerKind.CITY_TOWER, Color(0xFF1E90FF), Color(0xFF9EB4CC)),
        StickerAsset("s10", "JNSP Logo", StickerKind.JNSP_BADGE, Color(0xFF1E90FF), Color(0xFFFF2A4B)),
        StickerAsset("s11", "Paint Splash", StickerKind.PAINT_SPLASH, Color(0xFFFF4DA6), Color(0xFFFFD426)),
        StickerAsset("s12", "Rainbow", StickerKind.RAINBOW, Color(0xFFFF2A4B), Color(0xFF00E5FF))
    )

    val achievements: List<AchievementInfo> = listOf(
        AchievementInfo("first_drawing", "First Drawing", "Save your very first JNSP artwork.", Color(0xFF1E90FF), 2),
        AchievementInfo("color_master", "Color Master", "Save 3 colorful artworks to your gallery.", Color(0xFFFFC83D), 3),
        AchievementInfo("blue_artist", "Blue Master Artist", "Complete Mission 1 or draw Blue Master.", Color(0xFF38B6FF), 3),
        AchievementInfo("red_artist", "Red Master Artist", "Complete Mission 2 or draw Red Master.", Color(0xFFFF2A4B), 3),
        AchievementInfo("mecha_creator", "Mecha Creator", "Complete Mission 3 or draw Mecha Destroyer.", Color(0xFF00E5FF), 3),
        AchievementInfo("dark_artist", "Dark Warrior Artist", "Complete Mission 4 or draw Dark Warrior.", Color(0xFFA259FF), 4),
        AchievementInfo("galaxy_painter", "Galaxy Painter", "Use Magic Art Studio or save in a Space world.", Color(0xFFFF4DA6), 4),
        AchievementInfo("magic_champion", "Magic Art Champion", "Complete 5 Adventure Missions.", Color(0xFF22E58B), 5),
        AchievementInfo("team_designer", "Superhero Team Designer", "Customize a hero in the 3D Studio.", Color(0xFFFF9500), 4)
    )
}
