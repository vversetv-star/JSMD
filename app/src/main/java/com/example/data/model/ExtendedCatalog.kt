package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.local.CustomHeroEntity
import com.example.data.local.HeroOverrideEntity

/**
 * Unified hero record used by My Superhero Collection, Hero Detail Info Page,
 * Automatic Template Generator, Quiz Engine, and Coloring Studio.
 */
data class LibraryHero(
    val id: String,
    val name: String,
    val heroType: String,
    val costumeDesc: String,
    val helmetDesc: String,
    val mainColorsText: String,
    val eyeColorText: String,
    val chestSymbol: String,
    val powersText: String,
    val abilitiesText: String,
    val strengthsText: String,
    val skillsText: String,
    val missionText: String,
    val homeWorld: String,
    val factsText: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val eyeColor: Color,
    val isOriginalCore: Boolean = false,
    val isUserCreated: Boolean = false,
    val isEditableSuggested: Boolean = false,
    @DrawableRes val portraitRes: Int? = null,
    @DrawableRes val outlineRes: Int? = null,
    @DrawableRes val sketchRes: Int? = null,
    @DrawableRes val sketchOutlineRes: Int? = null,
    val lessonVideoRes: Int? = null,
    val isSecretHero: Boolean = false,
    val customImagePath: String? = null,
    val linkedHeroId: HeroId? = null,
    val customSpec: CustomHeroEntity? = null
)

data class VideoLessonItem(
    val id: String,
    val heroId: String,
    val heroName: String,
    val title: String,
    val difficulty: String,
    val stepsSummary: String,
    val videoRes: Int?,
    @DrawableRes val thumbnailRes: Int?
)

data class ChannelVideoItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val videoRes: Int,
    @DrawableRes val thumbnailRes: Int
)

data class MysteriousWorld(
    val id: String,
    val number: Int,
    val name: String,
    val subtitle: String,
    val atmosphere: String,
    val themeColor: Color,
    val accentColor: Color,
    @DrawableRes val sceneryRes: Int? = null,
    @DrawableRes val coloringTemplateRes: Int? = null,
    val category: String = "Mysterious World"
)

data class SolarPoster(
    val id: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int,
    @DrawableRes val coloringRes: Int? = null
)

enum class ExtendedColorGroup(val label: String) {
    BASIC("Basic"),
    NEON("Neon"),
    METALLIC("Metallic"),
    PASTEL("Pastel"),
    DARK("Dark"),
    MAGICAL("Magical"),
    EFFECTS("Effects")
}

enum class QuizDifficulty(val label: String, val questionCount: Int) {
    EASY("Easy", 5),
    MEDIUM("Medium", 8),
    HARD("Hard", 10)
}

data class QuizQuestion(
    val id: String,
    val heroId: String,
    val heroName: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val showImage: Boolean,
    val heroImageRes: Int?,
    val heroImagePath: String?,
    val category: String
)

object ExtendedCatalog {

    val baseLibraryHeroes: List<LibraryHero> = listOf(
        // 1-4: Original JNSP Core Heroes
        LibraryHero(
            id = "blue_master",
            name = "Blue Master",
            heroType = "Original JNSP Hero",
            costumeDesc = "Black futuristic armored superhero bodysuit with glowing electric-blue energy lines across arms, chest, and legs.",
            helmetDesc = "Fully enclosed futuristic black helmet with angled electric-blue glowing eyes.",
            mainColorsText = "Black and Electric Blue",
            eyeColorText = "Glowing Blue",
            chestSymbol = "Bright Circular Blue Energy Core",
            powersText = "Energy control, cosmic shielding, super strength",
            abilitiesText = "Super strength • Energy protection • Cosmic energy control • Advanced superhero movement",
            strengthsText = "Courageous leader with balanced power and defense",
            skillsText = "Tactical energy blasts and rapid flight maneuvers",
            missionText = "Protect the Blue Galaxy and guide young heroes.",
            homeWorld = "Blue Galaxy World",
            factsText = "His circular blue chest reactor powers his entire armored suit. (Editable info)",
            primaryColor = Color(0xFF1E90FF),
            secondaryColor = Color(0xFF00E5FF),
            eyeColor = Color(0xFF38D4FF),
            isOriginalCore = true,
            portraitRes = R.drawable.img_hero_blue_master,
            outlineRes = R.drawable.img_outline_sketch_blue_master,
            sketchRes = R.drawable.img_sketch_blue_master,
            sketchOutlineRes = R.drawable.img_outline_sketch_blue_master,
            linkedHeroId = HeroId.BLUE_MASTER
        ),
        LibraryHero(
            id = "red_master",
            name = "Red Master",
            heroType = "Original JNSP Hero",
            costumeDesc = "Black textured superhero armor with dark red plates and glowing crimson energy lines.",
            helmetDesc = "Fully enclosed futuristic black battle helmet with glowing red eyes.",
            mainColorsText = "Black, Red, and Blue Core",
            eyeColorText = "Glowing Red",
            chestSymbol = "Triangular Blue Glowing Energy Emblem",
            powersText = "Crimson power surge, plasma agility, shield burst",
            abilitiesText = "High-speed strikes • Plasma armor boost • Blue core stabilization • Aerial combat",
            strengthsText = "Fearless defender with rapid response reflexes",
            skillsText = "Channeling twin red-and-blue core energies",
            missionText = "Defend the Red Energy realms from shadow storms.",
            homeWorld = "Red Galaxy World",
            factsText = "Unique among heroes: red armor powered by a bright blue triangular chest core. (Editable info)",
            primaryColor = Color(0xFFFF2A4B),
            secondaryColor = Color(0xFF1E90FF),
            eyeColor = Color(0xFFFF4058),
            isOriginalCore = true,
            portraitRes = R.drawable.img_hero_red_master,
            outlineRes = R.drawable.img_outline_sketch_red_master,
            sketchRes = R.drawable.img_sketch_red_master,
            sketchOutlineRes = R.drawable.img_outline_sketch_red_master,
            linkedHeroId = HeroId.RED_MASTER
        ),
        LibraryHero(
            id = "mecha_destroyer",
            name = "Mecha Destroyer",
            heroType = "Original JNSP Mech Hero",
            costumeDesc = "Heavy futuristic silver and dark metallic mechanical armor plates with glowing cyan seams.",
            helmetDesc = "Armored robotic titan helmet with bright cyan optical visor eyes.",
            mainColorsText = "Silver, Dark Metallic, and Cyan",
            eyeColorText = "Glowing Cyan",
            chestSymbol = "Hexagonal Cyan Fusion Reactor",
            powersText = "Heavy armor defense, cyber strength, cyan fusion beam",
            abilitiesText = "Titan strength • Reinforced metallic plating • Hydraulic jump boosters • Reactor beam",
            strengthsText = "Unstoppable defensive guardian for team missions",
            skillsText = "Engineering precision and heavy terrain rescue",
            missionText = "Safeguard Mecha Robot City and space stations.",
            homeWorld = "Neon Space City",
            factsText = "Built with layered metallic plating powered by a massive cyan chest core. (Editable info)",
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFF9EB4CC),
            eyeColor = Color(0xFF5CF2FF),
            isOriginalCore = true,
            portraitRes = R.drawable.img_hero_mecha_destroyer,
            outlineRes = R.drawable.img_outline_sketch_mecha_destroyer,
            sketchRes = R.drawable.img_sketch_mecha_destroyer,
            sketchOutlineRes = R.drawable.img_outline_sketch_mecha_destroyer,
            linkedHeroId = HeroId.MECHA_DESTROYER
        ),
        LibraryHero(
            id = "dark_warrior",
            name = "Dark Warrior",
            heroType = "Original JNSP Shadow Hero",
            costumeDesc = "Dark black shadow-themed armor with sweeping mystic cape and glowing purple energy streaks.",
            helmetDesc = "Winged obsidian warrior helmet with glowing purple eyes.",
            mainColorsText = "Black and Glowing Purple",
            eyeColorText = "Glowing Purple",
            chestSymbol = "Winged Purple Energy Emblem",
            powersText = "Shadow stealth, portal dash, violet energy waves",
            abilitiesText = "Shadow cloak • Energy dash • Dimensional awareness • Mystic shield",
            strengthsText = "Calm strategist mastering night missions",
            skillsText = "Navigating portals across distant nebulae",
            missionText = "Guard the balance between light and shadow kingdoms.",
            homeWorld = "Dark Warrior Kingdom",
            factsText = "His violet chest emblem shines brightest under purple nebula skies. (Editable info)",
            primaryColor = Color(0xFFA259FF),
            secondaryColor = Color(0xFF6B21A8),
            eyeColor = Color(0xFFC084FC),
            isOriginalCore = true,
            portraitRes = R.drawable.img_hero_dark_warrior,
            outlineRes = R.drawable.img_outline_sketch_dark_warrior,
            sketchRes = R.drawable.img_sketch_dark_warrior,
            sketchOutlineRes = R.drawable.img_outline_sketch_dark_warrior,
            linkedHeroId = HeroId.DARK_WARRIOR
        ),

        // 5-10: Uploaded Reference Heroes + Matched Individual Sketches
        LibraryHero(
            id = "shadow_ninja",
            name = "Shadow Ninja",
            heroType = "Night Stealth Hero",
            costumeDesc = "Stealth-plated armored ninja suit with dual back katanas, spiked forearm guards, and glowing purple chest core.",
            helmetDesc = "Finned futuristic stealth ninja helmet with sharp glowing visor slit.",
            mainColorsText = "Obsidian Black, Silver, and Violet",
            eyeColorText = "Glowing Silver-Violet",
            chestSymbol = "Hexagonal Violet Ninja Core",
            powersText = "Stealth dash, twin blade defense, shadow acrobatics",
            abilitiesText = "Silent strike • Dual katana guard • Armored agility • Night vision",
            strengthsText = "Master of speed, stealth, and precision",
            skillsText = "Navigating neon rooftops without a sound",
            missionText = "Guard the hidden temples of the night kingdom.",
            homeWorld = "Neon Space City",
            factsText = "Dual katanas strapped across his back balance his armored stealth suit. (Editable info)",
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF1E293B),
            eyeColor = Color(0xFF7DD3FC),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_shadow_knight,
            outlineRes = R.drawable.img_outline_sketch_shadow_ninja,
            sketchRes = R.drawable.img_sketch_shadow_ninja,
            sketchOutlineRes = R.drawable.img_outline_sketch_shadow_ninja
        ),
        LibraryHero(
            id = "thunder_hero",
            name = "Thunder Hero",
            heroType = "Storm Armored Hero",
            costumeDesc = "Sleek lightning-channeling armor with charged gauntlets, utility belt, and glowing storm lines.",
            helmetDesc = "Storm helmet crowned with a bold lightning crest and winged ear fins.",
            mainColorsText = "Silver, Royal Blue, and Electric Yellow",
            eyeColorText = "Glowing Electric Blue",
            chestSymbol = "Circular Lightning Bolt Emblem",
            powersText = "Lightning strike, storm summoning, thunder pulse",
            abilitiesText = "Thunder burst • Sky dash • Lightning resistance • Charged armor",
            strengthsText = "Radiant protector commanding storm energy",
            skillsText = "Calling down crackling energy arcs in battle",
            missionText = "Defend the mountain peaks and cosmic sky portals.",
            homeWorld = "Purple Nebula World",
            factsText = "His circular lightning bolt emblem flashes before every thunder jump. (Editable info)",
            primaryColor = Color(0xFF3B82F6),
            secondaryColor = Color(0xFFE2E8F0),
            eyeColor = Color(0xFF93C5FD),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_thunder_hero,
            outlineRes = R.drawable.img_outline_sketch_thunder_hero,
            sketchRes = R.drawable.img_sketch_thunder_hero,
            sketchOutlineRes = R.drawable.img_outline_sketch_thunder_hero
        ),
        LibraryHero(
            id = "speed_hero",
            name = "Speed Hero",
            heroType = "Lightning Runner Hero",
            costumeDesc = "Aerodynamic crimson-red armored runner suit illuminated by golden lightning seams.",
            helmetDesc = "Streamlined red speed helmet with gold ear wings and glowing yellow eyes.",
            mainColorsText = "Crimson Red and Golden Yellow",
            eyeColorText = "Glowing Yellow",
            chestSymbol = "Golden Lightning Bolt Emblem",
            powersText = "Super speed, lightning trail, rapid reflex dash",
            abilitiesText = "Supersonic sprint • Lightning trail • Quick-save reflexes • Time-blur dodge",
            strengthsText = "Fastest hero across every city highway and skybridge",
            skillsText = "Generating golden sparks with every step",
            missionText = "Race across worlds to help anyone in need instantly.",
            homeWorld = "Neon Space City",
            factsText = "Leaves a blazing golden lightning trail as he dashes through futuristic streets. (Editable info)",
            primaryColor = Color(0xFFFF2A4B),
            secondaryColor = Color(0xFFFFC83D),
            eyeColor = Color(0xFFFFEA00),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_speed_hero,
            outlineRes = R.drawable.img_outline_sketch_speed_hero,
            sketchRes = R.drawable.img_sketch_speed_hero,
            sketchOutlineRes = R.drawable.img_outline_sketch_speed_hero
        ),
        LibraryHero(
            id = "cyber_hero",
            name = "Cyber Hero",
            heroType = "Tech Exosuit Guardian",
            costumeDesc = "Precision-engineered robotic exoskeleton with layered armor plating and turbine chest reactor.",
            helmetDesc = "Futuristic enclosed cyber helmet with twin communication antennae.",
            mainColorsText = "Navy Blue, Silver, and Cyan",
            eyeColorText = "Glowing Cyan Visor",
            chestSymbol = "Circular Turbine Cyber Reactor",
            powersText = "Holographic shield, cyber defense, energy tech",
            abilitiesText = "Holo-shield projection • Armor lock • Digital radar • Team barrier",
            strengthsText = "Calm protector who defends teammates with light shields",
            skillsText = "Building energy barriers around city plazas",
            missionText = "Guard futuristic skylines and floating sky-bridges.",
            homeWorld = "Space Adventure Station",
            factsText = "Includes an actual 8-step drawing lesson video inside Video Drawing Lessons! (Editable info)",
            primaryColor = Color(0xFF0EA5E9),
            secondaryColor = Color(0xFF94A3B8),
            eyeColor = Color(0xFF67E8F9),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_cyber_guardian,
            outlineRes = R.drawable.img_outline_sketch_cyber_hero,
            sketchRes = R.drawable.img_sketch_cyber_hero,
            sketchOutlineRes = R.drawable.img_outline_sketch_cyber_hero,
            lessonVideoRes = R.raw.vid_lesson_cyber
        ),
        LibraryHero(
            id = "phantom_warrior",
            name = "Phantom Warrior",
            heroType = "Blade Phantom Hero",
            costumeDesc = "Sculpted shadow-plated battle armor wielding a rune-etched phantom blade.",
            helmetDesc = "Angular masked warrior helmet with intense narrow eye slits.",
            mainColorsText = "Charcoal, Crimson, and Silver",
            eyeColorText = "Glowing Silver-Red",
            chestSymbol = "Blazing Skull-Flame Chest Emblem",
            powersText = "Phantom sword strike, mirage step, spirit shield",
            abilitiesText = "Blade mastery • Afterimage dash • Spirit guard • Precision stance",
            strengthsText = "Fearless duelist protecting mysterious gateways",
            skillsText = "Defending narrow bridges and tower peaks",
            missionText = "Keep futuristic rooftops safe above the glowing streets.",
            homeWorld = "Dark Warrior Kingdom",
            factsText = "Carries an energy-etched sword forged to match his skull-flame chest crest. (Editable info)",
            primaryColor = Color(0xFFE11D48),
            secondaryColor = Color(0xFF64748B),
            eyeColor = Color(0xFFFDA4AF),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_web_phantom,
            outlineRes = R.drawable.img_outline_sketch_phantom_warrior,
            sketchRes = R.drawable.img_sketch_phantom_warrior,
            sketchOutlineRes = R.drawable.img_outline_sketch_phantom_warrior
        ),
        LibraryHero(
            id = "dragon_warrior",
            name = "Dragon Warrior",
            heroType = "Dragon-Scale Champion",
            costumeDesc = "Overlapping dragon-scale armor plating across shoulders, forearms, legs, and armored gauntlets.",
            helmetDesc = "Horned sculpted dragon helmet with fierce armored crest.",
            mainColorsText = "Emerald Green, Gold, and Dark Iron",
            eyeColorText = "Glowing Emerald Green",
            chestSymbol = "Winged Dragon Chest Emblem",
            powersText = "Dragon shield, scale armor, fiery roar pulse",
            abilitiesText = "Dragon strength • Armored gauntlets • Energy pulse • Scale barrier",
            strengthsText = "Strongest guardian of ancient dragon realms",
            skillsText = "Deflecting attacks with layered scale armor",
            missionText = "Shield fallen cities and stand strong for the entire team.",
            homeWorld = "Magical Green Forest",
            factsText = "Every scale on his shoulder plates interlocks like legendary dragon armor. (Editable info)",
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF374151),
            eyeColor = Color(0xFF34D399),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_green_titan,
            outlineRes = R.drawable.img_outline_sketch_dragon_warrior,
            sketchRes = R.drawable.img_sketch_dragon_warrior,
            sketchOutlineRes = R.drawable.img_outline_sketch_dragon_warrior
        ),

        // 11-14: Elemental & Cosmic Library Heroes + Matched Sketches
        LibraryHero(
            id = "fire_warrior",
            name = "Fire Warrior",
            heroType = "Solar Flame Trooper",
            costumeDesc = "Flame-etched tactical armor with heavy left shoulder shield and solar blaster.",
            helmetDesc = "Thermal trooper helmet adorned with flame crests and antenna.",
            mainColorsText = "Fire Orange, Red, and Gold",
            eyeColorText = "Glowing Amber",
            chestSymbol = "Solar Torch Chest Emblem",
            powersText = "Heat shield, flame wave, bright flare light",
            abilitiesText = "Solar bursts • Lava walk • Warm rescue light",
            strengthsText = "Brings light into dark icy caverns",
            skillsText = "Shaping glowing ember shields",
            missionText = "Explore and protect the Fire and Lava World.",
            homeWorld = "Fire and Lava World",
            factsText = "Flame patterns cover his boots, knee guards, helmet, and chest armor! (Editable info)",
            primaryColor = Color(0xFFFF6D00),
            secondaryColor = Color(0xFFFFD600),
            eyeColor = Color(0xFFFFAB40),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_world_red_galaxy,
            outlineRes = R.drawable.img_outline_sketch_fire_warrior,
            sketchRes = R.drawable.img_sketch_fire_warrior,
            sketchOutlineRes = R.drawable.img_outline_sketch_fire_warrior
        ),
        LibraryHero(
            id = "ice_master",
            name = "Ice Master",
            heroType = "Frost Crystal Hero",
            costumeDesc = "Crystalline frost-shard armor with jagged ice gauntlets and glowing shoulder crystals.",
            helmetDesc = "Sharp crowned ice-crystal helmet with sleek angled visor.",
            mainColorsText = "Ice Blue, White, and Silver",
            eyeColorText = "Glowing Frost Cyan",
            chestSymbol = "Snowflake Shield Emblem",
            powersText = "Ice bridge creation, frost shield, snowflake mist",
            abilitiesText = "Freeze beams • Crystal ramparts • Aurora glide",
            strengthsText = "Cool-headed strategist in any adventure",
            skillsText = "Building safe crystalline walkways over oceans",
            missionText = "Protect the sparkling Crystal Ice Kingdom.",
            homeWorld = "Crystal Ice Kingdom",
            factsText = "His chest holds a symmetrical six-point snowflake shield emblem. (Editable info)",
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFE0F2FE),
            eyeColor = Color(0xFFBAE6FD),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_world_crystal_ice,
            outlineRes = R.drawable.img_outline_sketch_ice_master,
            sketchRes = R.drawable.img_sketch_ice_master,
            sketchOutlineRes = R.drawable.img_outline_sketch_ice_master
        ),
        LibraryHero(
            id = "cosmic_guardian",
            name = "Cosmic Guardian",
            heroType = "Starlight Explorer",
            costumeDesc = "Star-map armor etched with constellations, planets, and nebula streaks across every plate.",
            helmetDesc = "Smooth star-visor helmet reflecting distant galaxies.",
            mainColorsText = "Cosmic Indigo, Purple, and Gold",
            eyeColorText = "Starlight White",
            chestSymbol = "Hexagonal Galaxy Core",
            powersText = "Zero-gravity flight, star navigation, nebula aura",
            abilitiesText = "Space travel • Planet scanner • Meteor shield",
            strengthsText = "Knows every orbit in the Solar System",
            skillsText = "Charting safe routes past the Asteroid Belt",
            missionText = "Map every planet and moon across the Star Universe.",
            homeWorld = "Star Universe",
            factsText = "Tiny constellations and star sparkles decorate his entire cosmic suit! (Editable info)",
            primaryColor = Color(0xFF7C3AED),
            secondaryColor = Color(0xFF38BDF8),
            eyeColor = Color(0xFFE0E7FF),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_world_purple_nebula,
            outlineRes = R.drawable.img_outline_sketch_cosmic_guardian,
            sketchRes = R.drawable.img_sketch_cosmic_guardian,
            sketchOutlineRes = R.drawable.img_outline_sketch_cosmic_guardian
        ),
        LibraryHero(
            id = "golden_knight",
            name = "Golden Knight",
            heroType = "Royal Armored Defender",
            costumeDesc = "Ornate medieval plate armor with flowing cape, lion-crest shield, and engraved knight blade.",
            helmetDesc = "Plumed visored royal knight helmet with proud feather crest.",
            mainColorsText = "Radiant Gold, Silver, and Bronze",
            eyeColorText = "Glowing Gold",
            chestSymbol = "Royal Lion Heraldry Crest",
            powersText = "Golden barrier, sunbeam flash, heroic rally",
            abilitiesText = "Radiant shield • Armored stance • Courage aura",
            strengthsText = "Inspires every hero to stand tall together",
            skillsText = "Protecting ancient temples and kingdoms",
            missionText = "Guard the secrets of the Golden Desert World.",
            homeWorld = "Golden Desert World",
            factsText = "Bears matching crowned lion emblems on both his chest plate and shield. (Editable info)",
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFFEF08A),
            eyeColor = Color(0xFFFDE047),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_world_golden_desert,
            outlineRes = R.drawable.img_outline_sketch_golden_knight,
            sketchRes = R.drawable.img_sketch_golden_knight,
            sketchOutlineRes = R.drawable.img_outline_sketch_golden_knight
        ),

        // 15-21: Newly Integrated Heroes from Master Sketch Sheet (zero omitted!)
        LibraryHero(
            id = "night_shadow",
            name = "Night Shadow",
            heroType = "Winged City Protector",
            costumeDesc = "Armored tactical night suit with sweeping bat-edged cape, forearm blades, and utility belt.",
            helmetDesc = "Sharp twin-eared stealth helmet with intense angled eyes.",
            mainColorsText = "Midnight Black, Slate, and Ice Blue",
            eyeColorText = "Glowing White-Blue",
            chestSymbol = "NS Night Crest Emblem",
            powersText = "Silent glide, shadow grapple, rooftop radar",
            abilitiesText = "Night stealth • Winged cape glide • Forearm blade guard",
            strengthsText = "Sharp detective watching over sleeping cities",
            skillsText = "Acrobatic leaps across neon towers",
            missionText = "Keep every city street safe after sunset.",
            homeWorld = "Neon Space City",
            factsText = "Hero #15 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFF475569),
            secondaryColor = Color(0xFF38BDF8),
            eyeColor = Color(0xFFBAE6FD),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_shadow_knight,
            outlineRes = R.drawable.img_outline_sketch_night_shadow,
            sketchRes = R.drawable.img_sketch_night_shadow,
            sketchOutlineRes = R.drawable.img_outline_sketch_night_shadow
        ),
        LibraryHero(
            id = "solar_titan",
            name = "Solar Titan",
            heroType = "Skyborne Sun Champion",
            costumeDesc = "Sleek flying armor with sweeping solar cape hovering boldly in mid-air.",
            helmetDesc = "Open-chin solar guardian helm with bright visor band.",
            mainColorsText = "Radiant Gold, Royal Blue, and White",
            eyeColorText = "Glowing Solar Gold",
            chestSymbol = "Circular Sunburst Crest",
            powersText = "Solar flight, radiant beam, super strength",
            abilitiesText = "Cloud-high flight • Sunburst shield • Warm beacon glow",
            strengthsText = "Fearless aerial rescuer across bright skies",
            skillsText = "Hovering above floating islands to guide teams",
            missionText = "Bring bright sunrise hope to every mysterious world.",
            homeWorld = "Floating Islands Kingdom",
            factsText = "Hero #16 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF38BDF8),
            eyeColor = Color(0xFFFDE047),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_world_floating_islands,
            outlineRes = R.drawable.img_outline_sketch_solar_titan,
            sketchRes = R.drawable.img_sketch_solar_titan,
            sketchOutlineRes = R.drawable.img_outline_sketch_solar_titan
        ),
        LibraryHero(
            id = "web_phantom",
            name = "Web Phantom",
            heroType = "Web Acrobat Hero",
            costumeDesc = "Full-body armored web-pattern suit with precision cyber wrist gadgets and agile boots.",
            helmetDesc = "Web-etched full mask with bold glowing cyan-blue lenses.",
            mainColorsText = "Black, Crimson Red, and Cyan",
            eyeColorText = "Glowing Cyan",
            chestSymbol = "Armored Spider-Web Crest",
            powersText = "Wall-cling balance, high leap, wrist-tech gadgets",
            abilitiesText = "Rooftop acrobatic swing • Web sensors • Quick dodge",
            strengthsText = "Quick-thinking scout navigating tall neon skylines",
            skillsText = "Precision landings and cyber gadget repairs",
            missionText = "Patrol the high sky-bridges above Futuristic City.",
            homeWorld = "Neon Space City",
            factsText = "Hero #17 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFFE11D48),
            secondaryColor = Color(0xFF06B6D4),
            eyeColor = Color(0xFF22D3EE),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_web_phantom,
            outlineRes = R.drawable.img_outline_sketch_web_phantom,
            sketchRes = R.drawable.img_sketch_web_phantom,
            sketchOutlineRes = R.drawable.img_outline_sketch_web_phantom
        ),
        LibraryHero(
            id = "titan_beast",
            name = "Titan Beast",
            heroType = "Colossal Power Titan",
            costumeDesc = "Massive muscular horned titan wearing thick shoulder armor and spiked forearm gauntlets.",
            helmetDesc = "Armored horned beast brow framing glowing fierce eyes.",
            mainColorsText = "Emerald Green, Steel, and Bronze",
            eyeColorText = "Glowing Emerald",
            chestSymbol = "Armored Triangle Chest Lock",
            powersText = "Mega strength, seismic slam, tough armor defense",
            abilitiesText = "Ground shockwave • Heavy lifting • Unbreakable guard",
            strengthsText = "Strongest defender holding the front line",
            skillsText = "Clearing boulders and rescuing trapped explorers",
            missionText = "Stand unshakable whenever a kingdom needs strength.",
            homeWorld = "Magical Green Forest",
            factsText = "Hero #18 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF475569),
            eyeColor = Color(0xFF34D399),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_green_titan,
            outlineRes = R.drawable.img_outline_sketch_titan_beast,
            sketchRes = R.drawable.img_sketch_titan_beast,
            sketchOutlineRes = R.drawable.img_outline_sketch_titan_beast
        ),
        LibraryHero(
            id = "shield_guardian",
            name = "Shield Guardian",
            heroType = "Star-Shield Defender",
            costumeDesc = "Riveted armored guardian with flowing cape and huge glowing round star shield.",
            helmetDesc = "Solid tactical helmet with wide protective visor.",
            mainColorsText = "Navy Blue, Silver, and Cyan",
            eyeColorText = "Glowing Blue",
            chestSymbol = "Shielded G Crest Emblem",
            powersText = "Energy shield bounce, team barrier, heroic defense",
            abilitiesText = "Round star shield • Shock deflection • Squad rally",
            strengthsText = "Loyal captain protecting every teammate in battle",
            skillsText = "Angles his glowing star shield to block cosmic blasts",
            missionText = "Defend the Space Adventure Station and its crew.",
            homeWorld = "Space Adventure Station",
            factsText = "Hero #19 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFF0EA5E9),
            secondaryColor = Color(0xFFE2E8F0),
            eyeColor = Color(0xFF7DD3FC),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_cyber_guardian,
            outlineRes = R.drawable.img_outline_sketch_shield_guardian,
            sketchRes = R.drawable.img_sketch_shield_guardian,
            sketchOutlineRes = R.drawable.img_outline_sketch_shield_guardian
        ),
        LibraryHero(
            id = "storm_king",
            name = "Storm King",
            heroType = "Hammer of Thunder",
            costumeDesc = "Regal caped storm armor crackling with electric arcs from palm and lightning hammer.",
            helmetDesc = "Winged warrior crown etched with a bold thunderbolt.",
            mainColorsText = "Silver, Cobalt Blue, and Electric White",
            eyeColorText = "Glowing Storm Blue",
            chestSymbol = "Twin-Arc Lightning Chest Core",
            powersText = "Hammer thunderbolt, sky storm, electric aura",
            abilitiesText = "Storm hammer summon • Lightning palm • Wind flight",
            strengthsText = "Commands thunderclouds and bright sky bolts",
            skillsText = "Striking evil meteors away with crackling energy",
            missionText = "Rule the skies peacefully over cosmic storm realms.",
            homeWorld = "Purple Nebula World",
            factsText = "Hero #20 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFF2563EB),
            secondaryColor = Color(0xFF93C5FD),
            eyeColor = Color(0xFFE0F2FE),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_thunder_hero,
            outlineRes = R.drawable.img_outline_sketch_storm_king,
            sketchRes = R.drawable.img_sketch_storm_king,
            sketchOutlineRes = R.drawable.img_outline_sketch_storm_king
        ),
        LibraryHero(
            id = "velocity",
            name = "Velocity",
            heroType = "Turbo Wing-Boot Runner",
            costumeDesc = "Ultra-sleek lightning-seamed runner armor featuring iconic winged ear fins and winged boots.",
            helmetDesc = "Aerodynamic speed helm with dual side wings and sleek lenses.",
            mainColorsText = "Crimson Red, Gold, and White",
            eyeColorText = "Glowing Gold",
            chestSymbol = "Circle Lightning Bolt Emblem",
            powersText = "Hyper sprint, whirlwind spin, quick rescue flash",
            abilitiesText = "Wing-boot boost • Bolt dash • Lightning reflection",
            strengthsText = "Blazing speed paired with sharp turns",
            skillsText = "Crossing entire worlds in the blink of an eye",
            missionText = "Deliver urgent messages and save friends fast!",
            homeWorld = "Neon Space City",
            factsText = "Hero #21 on the JNSP Master Sketch Sheet! (Editable info)",
            primaryColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFFFACC15),
            eyeColor = Color(0xFFFEF08A),
            isEditableSuggested = true,
            portraitRes = R.drawable.img_hero_speed_hero,
            outlineRes = R.drawable.img_outline_sketch_velocity,
            sketchRes = R.drawable.img_sketch_velocity,
            sketchOutlineRes = R.drawable.img_outline_sketch_velocity
        )
    )

    /**
     * Hidden legendary hero from the uploaded Secret Hero Unlock System file.
     * NEVER shown in the normal Hero Collection until unlocked with the secret code!
     */
    val secretHero: LibraryHero = LibraryHero(
        id = "shadow_legend",
        name = "JNSP Shadow Legend",
        heroType = "Legendary Secret Cosmic Guardian",
        costumeDesc = "Premium futuristic Shadow Black armor reinforced with Metallic Silver plates, flowing cosmic cape, and dual-color chest core.",
        helmetDesc = "Full-face enclosed futuristic helmet with glowing Cosmic Violet left eye and Electric Blue right eye.",
        mainColorsText = "Shadow Black, Metallic Silver, Cosmic Violet, Electric Blue",
        eyeColorText = "Cosmic Violet & Electric Blue",
        chestSymbol = "Dual-Color Energy Core",
        powersText = "Shadow Phase, Cosmic Pulse, Starlight Shield, Dual-Core Surge",
        abilitiesText = "Shadow Phase • Cosmic Pulse • Starlight Shield • Dual-Core Surge • Super-speed cosmic flight",
        strengthsText = "Forged in a swirling nebula to protect young dreamers and creators across the galaxy",
        skillsText = "Channeling twin violet and electric-blue energies from a dual-color chest core",
        missionText = "Protect creators and unlock endless imagination across the JNSP universe!",
        homeWorld = "Purple Nebula World",
        factsText = "Armor Class: Shadow-Silver MK-X • Energy Source: Dual-Color Core • Unlocked via Secret Code!",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFF38BDF8),
        eyeColor = Color(0xFFC084FC),
        isSecretHero = true,
        portraitRes = R.drawable.img_hero_shadow_legend,
        outlineRes = R.drawable.img_outline_sketch_shadow_legend,
        sketchRes = R.drawable.img_sketch_shadow_legend,
        sketchOutlineRes = R.drawable.img_outline_sketch_shadow_legend
    )

    /** Exact 4 quiz questions from JNSP_Mysterious_Drawing_-_Secret_Hero_Unlock_System_e07c2183.html */
    val shadowLegendQuizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "sl_q1", heroId = "shadow_legend", heroName = "JNSP Shadow Legend",
            prompt = "What is the name of the secret unlocked superhero?",
            options = listOf("Solar Flare", "JNSP Shadow Legend", "Star Knight", "Aqua Guardian"),
            correctIndex = 1, showImage = false, heroImageRes = R.drawable.img_hero_shadow_legend, heroImagePath = null, category = "Secret Hero"
        ),
        QuizQuestion(
            id = "sl_q2", heroId = "shadow_legend", heroName = "JNSP Shadow Legend",
            prompt = "What colors are JNSP Shadow Legend's glowing eyes?",
            options = listOf("Violet & Electric Blue", "Red & Green", "Gold & Silver", "Orange & Pink"),
            correctIndex = 0, showImage = true, heroImageRes = R.drawable.img_hero_shadow_legend, heroImagePath = null, category = "Secret Hero"
        ),
        QuizQuestion(
            id = "sl_q3", heroId = "shadow_legend", heroName = "JNSP Shadow Legend",
            prompt = "What sits in the center of the hero's chest?",
            options = listOf("A wooden shield", "A dual-color energy core", "A compass", "A golden crown"),
            correctIndex = 1, showImage = true, heroImageRes = R.drawable.img_hero_shadow_legend, heroImagePath = null, category = "Secret Hero"
        ),
        QuizQuestion(
            id = "sl_q4", heroId = "shadow_legend", heroName = "JNSP Shadow Legend",
            prompt = "Which power lets the hero step invisibly between starlight shadows?",
            options = listOf("Shadow Phase", "Bubble Blast", "Super Nap", "Sandstorm Stride"),
            correctIndex = 0, showImage = false, heroImageRes = R.drawable.img_hero_shadow_legend, heroImagePath = null, category = "Secret Hero"
        )
    )

    val videoLessons: List<VideoLessonItem> = listOf(
        VideoLessonItem(
            id = "lesson_cyber_hero",
            heroId = "cyber_hero",
            heroName = "Cyber Hero",
            title = "How to Draw a Futuristic Hero (8 Steps)",
            difficulty = "Easy → Advanced",
            stepsSummary = "Step 1 shapes → Helmet → Chest armor → Arms → Legs → Emblem → Sketch → Color!",
            videoRes = R.raw.vid_lesson_cyber,
            thumbnailRes = R.drawable.img_thumb_lesson_cyber
        )
    )

    val channelVideos: List<ChannelVideoItem> = listOf(
        ChannelVideoItem(
            id = "ch_intro_1",
            title = "JSMD Official Cinematic Intro",
            subtitle = "JNSP Games & Adventures Universe Reveal",
            videoRes = R.raw.vid_intro_1,
            thumbnailRes = R.drawable.img_thumb_intro_1
        ),
        ChannelVideoItem(
            id = "ch_intro_2",
            title = "JNSP Cosmic Action Teaser",
            subtitle = "Blue Master & Speed Hero in Action",
            videoRes = R.raw.vid_intro_2,
            thumbnailRes = R.drawable.img_thumb_intro_2
        ),
        ChannelVideoItem(
            id = "ch_lesson",
            title = "Step-by-Step Superhero Drawing Lesson",
            subtitle = "Draw & Color a Hero in 8 Easy Steps",
            videoRes = R.raw.vid_lesson_cyber,
            thumbnailRes = R.drawable.img_thumb_lesson_cyber
        ),
        ChannelVideoItem(
            id = "ch_secret_teaser",
            title = "Mystery Teaser: Secret Hero Discovery",
            subtitle = "Can you unlock the hidden cosmic guardian?",
            videoRes = R.raw.vid_secret_unlock,
            thumbnailRes = R.drawable.img_thumb_secret_unlock
        )
    )

    fun mergeWithOverridesAndCustom(
        overrides: Map<String, HeroOverrideEntity>,
        customs: List<CustomHeroEntity>,
        includeSecretHero: Boolean = false
    ): List<LibraryHero> {
        val basePool = if (includeSecretHero) baseLibraryHeroes + secretHero else baseLibraryHeroes
        val mergedBuiltIns = basePool.map { h ->
            val ov = overrides[h.id] ?: return@map h
            h.copy(
                name = ov.name.ifBlank { h.name },
                heroType = ov.heroType.ifBlank { h.heroType },
                costumeDesc = ov.costumeDesc.ifBlank { h.costumeDesc },
                helmetDesc = ov.helmetDesc.ifBlank { h.helmetDesc },
                mainColorsText = ov.mainColorsText.ifBlank { h.mainColorsText },
                eyeColorText = ov.eyeColorText.ifBlank { h.eyeColorText },
                chestSymbol = ov.chestSymbol.ifBlank { h.chestSymbol },
                powersText = ov.powersText.ifBlank { h.powersText },
                abilitiesText = ov.abilitiesText.ifBlank { h.abilitiesText },
                strengthsText = ov.strengthsText.ifBlank { h.strengthsText },
                skillsText = ov.skillsText.ifBlank { h.skillsText },
                missionText = ov.missionText.ifBlank { h.missionText },
                homeWorld = ov.homeWorld.ifBlank { h.homeWorld },
                factsText = ov.factsText.ifBlank { h.factsText },
                customImagePath = ov.customImagePath.ifBlank { h.customImagePath }
            )
        }
        val mappedCustoms = customs.map { c ->
            LibraryHero(
                id = c.id,
                name = c.name,
                heroType = c.heroType,
                costumeDesc = c.costumeDesc.ifBlank { "Custom hero armor designed in JSMD Hero Creator." },
                helmetDesc = listOf("Classic Enclosed", "Winged Shadow", "Cyber Visor", "Storm Crown")[c.helmetStyle.coerceIn(0, 3)],
                mainColorsText = "Custom Colors",
                eyeColorText = "Glowing Custom Eyes",
                chestSymbol = listOf("Energy Circle", "Power Triangle", "Hex Core", "Lightning Bolt", "Star Emblem")[c.chestEmblemIndex.coerceIn(0, 4)],
                powersText = c.powersText.ifBlank { "Creative Imagination Power" },
                abilitiesText = c.abilitiesText.ifBlank { "Original Hero Abilities" },
                strengthsText = "One-of-a-kind original hero!",
                skillsText = "Created right inside JSMD.",
                missionText = "Protect ${c.homeWorld}!",
                homeWorld = c.homeWorld,
                factsText = "Created by you in Create Your Own Hero!",
                primaryColor = Color(c.primaryColorHex),
                secondaryColor = Color(c.secondaryColorHex),
                eyeColor = Color(c.eyeColorHex),
                isUserCreated = true,
                customImagePath = c.imagePath.ifBlank { null },
                customSpec = c
            )
        }
        return mergedBuiltIns + mappedCustoms
    }

    /**
     * All 20 unique Mysterious Worlds — pure scenery without embedded superheroes!
     */
    val mysteriousWorlds: List<MysteriousWorld> = listOf(
        MysteriousWorld("blue_galaxy", 1, "Blue Galaxy World", "Spiral blue galaxy & glowing moons", "Deep cosmic blue with swirling starlight", Color(0xFF1E90FF), Color(0xFF00E5FF), R.drawable.img_world_blue_galaxy),
        MysteriousWorld("red_galaxy", 2, "Red Galaxy World", "Crimson spiral nebula & ringed worlds", "Dramatic warm red cosmic dust", Color(0xFFFF2A4B), Color(0xFFFF8A5B), R.drawable.img_world_red_galaxy),
        MysteriousWorld("purple_nebula", 3, "Purple Nebula World", "Violet star clouds & distant galaxies", "Dreamy ultraviolet nebula mist", Color(0xFFA259FF), Color(0xFFF472B6), R.drawable.img_world_purple_nebula),
        MysteriousWorld("magical_forest", 4, "Magical Green Forest", "Ancient glowing trees & stone bridge", "Emerald fairy-light woodland", Color(0xFF10B981), Color(0xFF6EE7B7), R.drawable.img_world_magic_forest),
        MysteriousWorld("crystal_ice", 5, "Crystal Ice Kingdom", "Aurora sky, icy peaks & crystal castle", "Shimmering polar cyan glow", Color(0xFF38BDF8), Color(0xFFE0F2FE), R.drawable.img_world_crystal_ice),
        MysteriousWorld("golden_desert", 6, "Golden Desert World", "Warm sunlit dunes & emerald oasis", "Golden hour canyon radiance", Color(0xFFF59E0B), Color(0xFFFEF08A), R.drawable.img_world_golden_desert),
        MysteriousWorld("cosmic_ocean", 7, "Cosmic Ocean World", "Crystal waterfall arch & glowing reef", "Bioluminescent turquoise sea", Color(0xFF06B6D4), Color(0xFFA855F7), R.drawable.img_world_cosmic_ocean),
        MysteriousWorld("floating_islands", 8, "Floating Islands Kingdom", "Sky islands with pouring waterfalls", "Sunlit airy sky kingdom", Color(0xFF38BDF8), Color(0xFF4ADE80), R.drawable.img_world_floating_islands),
        MysteriousWorld("neon_space_city", 9, "Neon Space City", "Holographic towers & glowing avenues", "Electric futuristic twilight", Color(0xFF00E5FF), Color(0xFFFF4DA6)),
        MysteriousWorld("dark_kingdom", 10, "Dark Warrior Kingdom", "Violet spires & hovering shadow stones", "Mysterious purple dusk", Color(0xFF7C3AED), Color(0xFFC084FC)),
        MysteriousWorld("fire_lava", 11, "Fire and Lava World", "Molten golden rivers & volcanic arches", "Bright ember and solar heat", Color(0xFFFF5722), Color(0xFFFFD600)),
        MysteriousWorld("rainbow_art", 12, "Rainbow Art World", "Color arcs, soft clouds & sparkles", "Playful bright spectrum", Color(0xFFFF4DA6), Color(0xFFFFE042)),
        MysteriousWorld("mysterious_portal", 13, "Mysterious Portal World", "Swirling gateway rings across space", "Hypnotic neon portal light", Color(0xFF8B5CF6), Color(0xFF22D3EE)),
        MysteriousWorld("alien_civilization", 14, "Alien Civilization World", "Giant gas world & orbiting moons", "Exoplanet alien twilight", Color(0xFFF97316), Color(0xFF38BDF8), R.drawable.img_world_jupiter, category = "Space"),
        MysteriousWorld("crystal_planet", 15, "Crystal Planet", "Five planets across the deep sky", "Educational planetary spectrum", Color(0xFF60A5FA), Color(0xFFFBBF24), R.drawable.img_world_planets, category = "Space"),
        MysteriousWorld("space_station", 16, "Space Adventure Station", "Sun, Earth, Moon & starry orbit", "Calm orbital glow", Color(0xFF3B82F6), Color(0xFFFACC15), R.drawable.img_world_earth_moon, category = "Space"),
        MysteriousWorld("tropical_island", 17, "Tropical Island World", "Turquoise lagoon & lush palm peaks", "Bright sunny island paradise", Color(0xFF14B8A6), Color(0xFF86EFAC), R.drawable.img_world_tropical_island),
        MysteriousWorld("ancient_kingdom", 18, "Ancient Fantasy Kingdom", "Golden castle arches above the mist", "Warm storybook twilight", Color(0xFFEAB308), Color(0xFFFB7185)),
        MysteriousWorld("star_universe", 19, "Star Universe", "Complete Solar System poster & rings", "Deep cosmic learning chart", Color(0xFF6366F1), Color(0xFFFBBF24), R.drawable.img_world_solar_system, R.drawable.img_outline_solar_system, category = "Space"),
        MysteriousWorld("magical_waterfall", 20, "Magical Waterfall World", "Cascading silver falls & misty rainbows", "Fresh aqua spray & sunlight", Color(0xFF0EA5E9), Color(0xFF5EEAD4))
    )

    val solarPosters: List<SolarPoster> = listOf(
        SolarPoster("sol_all", "Solar System", "Sun to Neptune + Asteroid Belt", R.drawable.img_world_solar_system, R.drawable.img_outline_solar_system),
        SolarPoster("sol_saturn", "Saturn & Moons", "Titan, Rhea, Dione, Enceladus, Iapetus", R.drawable.img_world_saturn),
        SolarPoster("sol_jupiter", "Jupiter & Moons", "Callisto, Io, Europa, Ganymede", R.drawable.img_world_jupiter),
        SolarPoster("sol_earth", "Sun, Earth & Moon", "Our glowing home in space", R.drawable.img_world_earth_moon),
        SolarPoster("sol_planets", "5 Inner & Outer Planets", "Mercury, Venus, Mars, Uranus, Neptune", R.drawable.img_world_planets)
    )

    val extendedColorPalettes: Map<ExtendedColorGroup, List<PaletteColor>> = mapOf(
        ExtendedColorGroup.BASIC to listOf(
            PaletteColor("Red", Color(0xFFE5253F)),
            PaletteColor("Blue", Color(0xFF1E78FF)),
            PaletteColor("Green", Color(0xFF16B35E)),
            PaletteColor("Yellow", Color(0xFFFFD426)),
            PaletteColor("Orange", Color(0xFFFF7A18)),
            PaletteColor("Purple", Color(0xFF7B3FE4)),
            PaletteColor("Pink", Color(0xFFFF5C9E)),
            PaletteColor("Black", Color(0xFF10131C)),
            PaletteColor("White", Color(0xFFF8FAFF)),
            PaletteColor("Brown", Color(0xFF7C4D2B)),
            PaletteColor("Grey", Color(0xFF7E8A9E))
        ),
        ExtendedColorGroup.NEON to listOf(
            PaletteColor("Neon Blue", Color(0xFF00C2FF)),
            PaletteColor("Neon Green", Color(0xFF00FF87)),
            PaletteColor("Neon Red", Color(0xFFFF1E56)),
            PaletteColor("Neon Pink", Color(0xFFFF2EE6)),
            PaletteColor("Neon Purple", Color(0xFFBF40FF)),
            PaletteColor("Neon Yellow", Color(0xFFEEFF00))
        ),
        ExtendedColorGroup.METALLIC to listOf(
            PaletteColor("Silver", Color(0xFFD0D9E8), Color(0xFF7D8FA8)),
            PaletteColor("Gold", Color(0xFFFFC93C), Color(0xFFB8860B)),
            PaletteColor("Bronze", Color(0xFFCD7F32), Color(0xFF7A4414)),
            PaletteColor("Copper", Color(0xFFD97757), Color(0xFF8C3B2B)),
            PaletteColor("Metallic Blue", Color(0xFF2D6BB3), Color(0xFF0F2D57)),
            PaletteColor("Metallic Red", Color(0xFFA82032), Color(0xFF540D18))
        ),
        ExtendedColorGroup.PASTEL to listOf(
            PaletteColor("Pastel Pink", Color(0xFFFFB5D0)),
            PaletteColor("Pastel Blue", Color(0xFFA8D8FF)),
            PaletteColor("Pastel Green", Color(0xFFA8F0C8)),
            PaletteColor("Lavender", Color(0xFFD0BAFF)),
            PaletteColor("Peach", Color(0xFFFFCBA4)),
            PaletteColor("Cream", Color(0xFFFFF5D6))
        ),
        ExtendedColorGroup.DARK to listOf(
            PaletteColor("Dark Blue", Color(0xFF0F2B5B)),
            PaletteColor("Dark Red", Color(0xFF6B0F1A)),
            PaletteColor("Dark Green", Color(0xFF0E4429)),
            PaletteColor("Dark Purple", Color(0xFF31105E)),
            PaletteColor("Charcoal", Color(0xFF2B303A)),
            PaletteColor("Midnight Black", Color(0xFF080A10))
        ),
        ExtendedColorGroup.MAGICAL to listOf(
            PaletteColor("Rainbow", Color(0xFFFF2A4B), Color(0xFF00E5FF), isGradient = true),
            PaletteColor("Galaxy Purple", Color(0xFF6B2CF5), Color(0xFFFF4DA6), isGradient = true, isGlitter = true),
            PaletteColor("Cosmic Blue", Color(0xFF0D47FF), Color(0xFF00F0FF), isGradient = true),
            PaletteColor("Electric Cyan", Color(0xFF00F5FF), Color(0xFF0077FF), isGradient = true),
            PaletteColor("Fire Orange", Color(0xFFFF5722), Color(0xFFFFD600), isGradient = true),
            PaletteColor("Crystal Ice Blue", Color(0xFF81D4FA), Color(0xFFE1F5FE), isGlitter = true)
        ),
        ExtendedColorGroup.EFFECTS to listOf(
            PaletteColor("Gold Glitter", Color(0xFFFFD54F), Color(0xFFFFFFFF), isGlitter = true),
            PaletteColor("Metallic Shine", Color(0xFFE2E8F0), Color(0xFF64748B), isGradient = true, isGlitter = true),
            PaletteColor("Rainbow Gradient", Color(0xFFFF2EE6), Color(0xFF00FF87), isGradient = true),
            PaletteColor("Galaxy Gradient", Color(0xFF3A0CA3), Color(0xFF4CC9F0), isGradient = true, isGlitter = true),
            PaletteColor("Fire Gradient", Color(0xFFFF1744), Color(0xFFFFEA00), isGradient = true),
            PaletteColor("Ice Gradient", Color(0xFF00B4D8), Color(0xFFE0F7FA), isGradient = true),
            PaletteColor("Glow Effect", Color(0xFF00F0FF), Color(0xFFFFFFFF), isGlitter = true),
            PaletteColor("Neon Glow", Color(0xFFFF2EE6), Color(0xFF00E5FF), isGradient = true, isGlitter = true)
        )
    )
}

object QuizGenerator {
    fun generate(heroes: List<LibraryHero>, difficulty: QuizDifficulty, seed: Int = (System.currentTimeMillis() % 100000).toInt()): List<QuizQuestion> {
        val pool = heroes.filter { it.portraitRes != null || !it.customImagePath.isNullOrBlank() || it.isUserCreated }
            .ifEmpty { ExtendedCatalog.baseLibraryHeroes }
        val rng = kotlin.random.Random(seed)
        val questions = mutableListOf<QuizQuestion>()

        val shuffled = pool.shuffled(rng)
        for (hero in shuffled) {
            // 1. Name from picture
            val otherNames = pool.filter { it.id != hero.id }.map { it.name }.distinct().shuffled(rng).take(3)
            if (otherNames.size == 3) {
                val opts = (otherNames + hero.name).shuffled(rng)
                questions.add(
                    QuizQuestion(
                        id = "name_${hero.id}",
                        heroId = hero.id,
                        heroName = hero.name,
                        prompt = "What is the name of this superhero?",
                        options = opts,
                        correctIndex = opts.indexOf(hero.name),
                        showImage = true,
                        heroImageRes = hero.portraitRes,
                        heroImagePath = hero.customImagePath,
                        category = "Identity"
                    )
                )
            }

            // 2. Costume color question
            val otherColors = pool.filter { it.id != hero.id && it.mainColorsText != hero.mainColorsText }
                .map { it.mainColorsText }.distinct().shuffled(rng).take(3)
            if (otherColors.size == 3) {
                val opts = (otherColors + hero.mainColorsText).shuffled(rng)
                questions.add(
                    QuizQuestion(
                        id = "color_${hero.id}",
                        heroId = hero.id,
                        heroName = hero.name,
                        prompt = "Which colors match ${hero.name}'s costume?",
                        options = opts,
                        correctIndex = opts.indexOf(hero.mainColorsText),
                        showImage = difficulty == QuizDifficulty.EASY,
                        heroImageRes = hero.portraitRes,
                        heroImagePath = hero.customImagePath,
                        category = "Costume"
                    )
                )
            }

            // 3. Eye color question
            val otherEyes = pool.filter { it.id != hero.id && it.eyeColorText != hero.eyeColorText }
                .map { it.eyeColorText }.distinct().shuffled(rng).take(3)
            if (otherEyes.size == 3) {
                val opts = (otherEyes + hero.eyeColorText).shuffled(rng)
                questions.add(
                    QuizQuestion(
                        id = "eye_${hero.id}",
                        heroId = hero.id,
                        heroName = hero.name,
                        prompt = "What color are ${hero.name}'s eyes?",
                        options = opts,
                        correctIndex = opts.indexOf(hero.eyeColorText),
                        showImage = false,
                        heroImageRes = hero.portraitRes,
                        heroImagePath = hero.customImagePath,
                        category = "Details"
                    )
                )
            }

            // 4. Chest symbol question
            val otherSymbols = pool.filter { it.id != hero.id && it.chestSymbol != hero.chestSymbol }
                .map { it.chestSymbol }.distinct().shuffled(rng).take(3)
            if (otherSymbols.size == 3 && difficulty != QuizDifficulty.EASY) {
                val opts = (otherSymbols + hero.chestSymbol).shuffled(rng)
                questions.add(
                    QuizQuestion(
                        id = "sym_${hero.id}",
                        heroId = hero.id,
                        heroName = hero.name,
                        prompt = "What symbol shines on ${hero.name}'s chest?",
                        options = opts,
                        correctIndex = opts.indexOf(hero.chestSymbol),
                        showImage = false,
                        heroImageRes = hero.portraitRes,
                        heroImagePath = hero.customImagePath,
                        category = "Emblem"
                    )
                )
            }

            // 5. Home world question
            val otherWorlds = pool.filter { it.id != hero.id && it.homeWorld != hero.homeWorld }
                .map { it.homeWorld }.distinct().shuffled(rng).take(3)
            if (otherWorlds.size == 3) {
                val opts = (otherWorlds + hero.homeWorld).shuffled(rng)
                questions.add(
                    QuizQuestion(
                        id = "world_${hero.id}",
                        heroId = hero.id,
                        heroName = hero.name,
                        prompt = "Which world is ${hero.name}'s home?",
                        options = opts,
                        correctIndex = opts.indexOf(hero.homeWorld),
                        showImage = difficulty == QuizDifficulty.EASY,
                        heroImageRes = hero.portraitRes,
                        heroImagePath = hero.customImagePath,
                        category = "World"
                    )
                )
            }

            // 6. Ability / powers question
            val otherPowers = pool.filter { it.id != hero.id && it.powersText != hero.powersText }
                .map { it.powersText }.distinct().shuffled(rng).take(3)
            if (otherPowers.size == 3 && difficulty == QuizDifficulty.HARD) {
                val opts = (otherPowers + hero.powersText).shuffled(rng)
                questions.add(
                    QuizQuestion(
                        id = "pow_${hero.id}",
                        heroId = hero.id,
                        heroName = hero.name,
                        prompt = "Which special powers belong to ${hero.name}?",
                        options = opts,
                        correctIndex = opts.indexOf(hero.powersText),
                        showImage = false,
                        heroImageRes = hero.portraitRes,
                        heroImagePath = hero.customImagePath,
                        category = "Powers"
                    )
                )
            }
        }
        return questions.shuffled(rng).take(difficulty.questionCount)
    }
}
