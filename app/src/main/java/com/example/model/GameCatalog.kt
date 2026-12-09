package com.example.model

import androidx.compose.ui.graphics.Color

enum class GraphicsQuality(val label: String, val maxRenderedBots: Int, val shadowsEnabled: Boolean, val trailsEnabled: Boolean) {
    LOW("Low", 16, false, false),
    MEDIUM("Medium", 24, true, false),
    HIGH("High", 31, true, true)
}

enum class GameMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val roundsCount: Int,
    val playerLimit: Int,
    val badgeColor: Color
) {
    SOLO_RACE("solo", "Solo Race", "32 Racers • 3 Knockout Rounds", 3, 32, Color(0xFF00E5FF)),
    KNOCKOUT("knockout", "Knockout Challenge", "Fast Elimination • Top 50% Advance", 3, 32, Color(0xFFFF4D8D)),
    TEAM_RACE("team", "Team Race", "Blue vs Pink • Squad Points", 2, 32, Color(0xFF8B5CF6)),
    SURVIVAL("survival", "Survival Mode", "Outlast Hazards • Last Standing", 1, 32, Color(0xFFFF6B35)),
    TOURNAMENT("tournament", "Tournament Cup", "3-Stage Grand Prix • Bonus Gold", 3, 32, Color(0xFFFFB703)),
    OFFLINE_PRACTICE("practice", "Offline Practice", "Solo Course Run • Train Skills", 1, 8, Color(0xFF10B981)),
    CUSTOM_ROOM("custom", "Custom Room", "Create or Join Code with Friends", 2, 32, Color(0xFF38BDF8))
}

enum class Difficulty(val label: String, val color: Color) {
    EASY("Easy", Color(0xFF10B981)),
    MEDIUM("Medium", Color(0xFFFFB703)),
    HARD("Hard", Color(0xFFFF6B35)),
    EXTREME("Extreme", Color(0xFFFF4D8D))
}

enum class HeadgearType {
    GOGGLES, CROWN, HORNS, EARS, HALO, CAP, ANTENNA, BEANIE, PLUME, BANDANA
}

enum class EmoteType(val id: String, val label: String, val symbol: String) {
    WAVE("wave", "Wave", "👋"),
    BACKFLIP("flip", "Spin", "🌀"),
    CHEER("cheer", "Cheer", "🎉"),
    FLEX("flex", "Flex", "💪"),
    CROWN("crown", "Crown", "👑"),
    LAUGH("laugh", "Giggle", "😄")
}

data class CharacterDefinition(
    val id: String,
    val name: String,
    val title: String,
    val bodyRgb: FloatArray,
    val accentRgb: FloatArray,
    val visorRgb: FloatArray,
    val headgear: HeadgearType,
    val unlockCost: Int,
    val rarity: String
) {
    val primaryColor: Color
        get() = Color(bodyRgb[0], bodyRgb[1], bodyRgb[2])
    val accentColor: Color
        get() = Color(accentRgb[0], accentRgb[1], accentRgb[2])
}

data class MapDefinition(
    val id: String,
    val index: Int,
    val name: String,
    val subtitle: String,
    val difficulty: Difficulty,
    val skyTopRgb: FloatArray,
    val skyBottomRgb: FloatArray,
    val platformRgb: FloatArray,
    val accentRgb: FloatArray,
    val hazardRgb: FloatArray,
    val musicThemeId: Int,
    val isSurvival: Boolean = false,
    val slipperyFactor: Float = 0f,
    val hasRisingHazard: Boolean = false,
    val seed: Int
) {
    val cardColor: Color
        get() = Color(platformRgb[0], platformRgb[1], platformRgb[2])
    val accentColor: Color
        get() = Color(accentRgb[0], accentRgb[1], accentRgb[2])
}

object GameCatalog {

    val allCharacters: List<CharacterDefinition> = listOf(
        CharacterDefinition("char_01", "Bouncy Bean", "Rookie Runner", floatArrayOf(1.0f, 0.72f, 0.02f), floatArrayOf(0.0f, 0.90f, 1.0f), floatArrayOf(0.15f, 0.25f, 0.65f), HeadgearType.GOGGLES, 0, "Starter"),
        CharacterDefinition("char_02", "Cobalt Dash", "Sky Sprinter", floatArrayOf(0.15f, 0.58f, 1.0f), floatArrayOf(1.0f, 0.85f, 0.20f), floatArrayOf(0.95f, 0.98f, 1.0f), HeadgearType.CAP, 0, "Starter"),
        CharacterDefinition("char_03", "Bubblegum", "Candy Hopper", floatArrayOf(1.0f, 0.35f, 0.62f), floatArrayOf(1.0f, 0.95f, 0.65f), floatArrayOf(0.35f, 0.12f, 0.45f), HeadgearType.EARS, 0, "Starter"),
        CharacterDefinition("char_04", "Minty Pop", "Emerald Zoom", floatArrayOf(0.12f, 0.82f, 0.58f), floatArrayOf(0.95f, 0.98f, 1.0f), floatArrayOf(0.08f, 0.30f, 0.35f), HeadgearType.BANDANA, 0, "Starter"),
        CharacterDefinition("char_05", "Blaze Rex", "Lava Striker", floatArrayOf(0.98f, 0.32f, 0.18f), floatArrayOf(1.0f, 0.82f, 0.10f), floatArrayOf(0.25f, 0.08f, 0.05f), HeadgearType.HORNS, 150, "Common"),
        CharacterDefinition("char_06", "Frosty Cub", "Glacier Glider", floatArrayOf(0.55f, 0.88f, 1.0f), floatArrayOf(0.95f, 0.98f, 1.0f), floatArrayOf(0.10f, 0.35f, 0.65f), HeadgearType.BEANIE, 150, "Common"),
        CharacterDefinition("char_07", "Sunny Spark", "Solar Flier", floatArrayOf(1.0f, 0.88f, 0.18f), floatArrayOf(1.0f, 0.42f, 0.12f), floatArrayOf(0.35f, 0.20f, 0.02f), HeadgearType.HALO, 200, "Common"),
        CharacterDefinition("char_08", "Astro Bot", "Orbit Jumper", floatArrayOf(0.76f, 0.80f, 0.88f), floatArrayOf(0.0f, 0.90f, 1.0f), floatArrayOf(0.08f, 0.14f, 0.32f), HeadgearType.ANTENNA, 200, "Common"),
        CharacterDefinition("char_09", "Berry Blitz", "Wild Racer", floatArrayOf(0.56f, 0.28f, 0.96f), floatArrayOf(0.0f, 0.95f, 0.78f), floatArrayOf(0.98f, 0.90f, 0.25f), HeadgearType.GOGGLES, 250, "Rare"),
        CharacterDefinition("char_10", "Tiki Leaf", "Jungle Scout", floatArrayOf(0.34f, 0.76f, 0.24f), floatArrayOf(0.95f, 0.62f, 0.14f), floatArrayOf(0.25f, 0.15f, 0.05f), HeadgearType.PLUME, 250, "Rare"),
        CharacterDefinition("char_11", "Captain Reef", "Pirate Buccaneer", floatArrayOf(0.22f, 0.34f, 0.62f), floatArrayOf(1.0f, 0.78f, 0.18f), floatArrayOf(0.92f, 0.22f, 0.28f), HeadgearType.BANDANA, 300, "Rare"),
        CharacterDefinition("char_12", "Neon Pulse", "Cyber Sprinter", floatArrayOf(0.12f, 0.14f, 0.28f), floatArrayOf(0.0f, 1.0f, 0.85f), floatArrayOf(1.0f, 0.18f, 0.72f), HeadgearType.GOGGLES, 300, "Rare"),
        CharacterDefinition("char_13", "Sir Clank", "Castle Knight", floatArrayOf(0.68f, 0.74f, 0.82f), floatArrayOf(0.92f, 0.22f, 0.28f), floatArrayOf(0.16f, 0.18f, 0.24f), HeadgearType.PLUME, 350, "Rare"),
        CharacterDefinition("char_14", "Dune Fox", "Mirage Dasher", floatArrayOf(0.96f, 0.56f, 0.16f), floatArrayOf(1.0f, 0.92f, 0.68f), floatArrayOf(0.28f, 0.16f, 0.06f), HeadgearType.EARS, 350, "Rare"),
        CharacterDefinition("char_15", "Sugar Swirl", "Waffle Runner", floatArrayOf(0.98f, 0.68f, 0.80f), floatArrayOf(0.45f, 0.92f, 0.98f), floatArrayOf(0.55f, 0.15f, 0.42f), HeadgearType.CROWN, 400, "Epic"),
        CharacterDefinition("char_16", "Coral Splash", "Tide Surfer", floatArrayOf(1.0f, 0.46f, 0.36f), floatArrayOf(0.0f, 0.86f, 0.95f), floatArrayOf(0.10f, 0.35f, 0.48f), HeadgearType.GOGGLES, 400, "Epic"),
        CharacterDefinition("char_17", "Volt Bunny", "Arcade Hopper", floatArrayOf(0.98f, 0.96f, 0.26f), floatArrayOf(0.62f, 0.24f, 0.98f), floatArrayOf(0.12f, 0.12f, 0.22f), HeadgearType.EARS, 450, "Epic"),
        CharacterDefinition("char_18", "Shadow Ninja", "Midnight Blur", floatArrayOf(0.16f, 0.17f, 0.26f), floatArrayOf(1.0f, 0.26f, 0.44f), floatArrayOf(0.95f, 0.95f, 1.0f), HeadgearType.BANDANA, 450, "Epic"),
        CharacterDefinition("char_19", "King Chomp", "Dino Dasher", floatArrayOf(0.20f, 0.78f, 0.38f), floatArrayOf(1.0f, 0.84f, 0.15f), floatArrayOf(0.98f, 0.36f, 0.18f), HeadgearType.HORNS, 500, "Epic"),
        CharacterDefinition("char_20", "Pixel Bee", "Honey Zoomer", floatArrayOf(1.0f, 0.78f, 0.08f), floatArrayOf(0.14f, 0.14f, 0.18f), floatArrayOf(0.65f, 0.95f, 1.0f), HeadgearType.ANTENNA, 500, "Epic"),
        CharacterDefinition("char_21", "Cloud Puff", "Sky Glider", floatArrayOf(0.94f, 0.97f, 1.0f), floatArrayOf(0.45f, 0.78f, 1.0f), floatArrayOf(1.0f, 0.76f, 0.25f), HeadgearType.HALO, 550, "Epic"),
        CharacterDefinition("char_22", "Magma Core", "Volcano Titan", floatArrayOf(0.28f, 0.14f, 0.16f), floatArrayOf(1.0f, 0.44f, 0.08f), floatArrayOf(1.0f, 0.88f, 0.22f), HeadgearType.HORNS, 600, "Epic"),
        CharacterDefinition("char_23", "Prism Panda", "Rainbow Bouncer", floatArrayOf(0.95f, 0.95f, 0.97f), floatArrayOf(0.18f, 0.18f, 0.24f), floatArrayOf(0.0f, 0.90f, 0.85f), HeadgearType.EARS, 650, "Epic"),
        CharacterDefinition("char_24", "Comet Kid", "Starlight Ace", floatArrayOf(0.28f, 0.32f, 0.88f), floatArrayOf(1.0f, 0.82f, 0.18f), floatArrayOf(0.0f, 0.96f, 1.0f), HeadgearType.CAP, 700, "Epic"),
        CharacterDefinition("char_25", "Mango Twist", "Tropics King", floatArrayOf(1.0f, 0.58f, 0.12f), floatArrayOf(0.18f, 0.86f, 0.45f), floatArrayOf(0.28f, 0.12f, 0.05f), HeadgearType.PLUME, 750, "Legendary"),
        CharacterDefinition("char_26", "Galactic Rex", "Nebula Champ", floatArrayOf(0.42f, 0.18f, 0.82f), floatArrayOf(1.0f, 0.35f, 0.78f), floatArrayOf(0.20f, 0.98f, 0.92f), HeadgearType.CROWN, 850, "Legendary"),
        CharacterDefinition("char_27", "Golden Ace", "Trophy Legend", floatArrayOf(1.0f, 0.82f, 0.18f), floatArrayOf(1.0f, 0.98f, 0.82f), floatArrayOf(0.25f, 0.15f, 0.02f), HeadgearType.CROWN, 1000, "Legendary"),
        CharacterDefinition("char_28", "Hyper Nova", "Plasma Jet", floatArrayOf(0.0f, 0.86f, 0.98f), floatArrayOf(1.0f, 0.24f, 0.68f), floatArrayOf(0.98f, 0.98f, 1.0f), HeadgearType.HALO, 1100, "Legendary"),
        CharacterDefinition("char_29", "Royal Jester", "Crown Trickster", floatArrayOf(0.84f, 0.20f, 0.46f), floatArrayOf(1.0f, 0.80f, 0.12f), floatArrayOf(0.14f, 0.84f, 0.96f), HeadgearType.BEANIE, 1200, "Legendary"),
        CharacterDefinition("char_30", "Grand Champion", "Ultimate Crown", floatArrayOf(0.98f, 0.98f, 1.0f), floatArrayOf(1.0f, 0.78f, 0.12f), floatArrayOf(0.48f, 0.22f, 0.96f), HeadgearType.CROWN, 1500, "Mythic")
    )

    val allMaps: List<MapDefinition> = listOf(
        MapDefinition(
            id = "rainbow_run", index = 0, name = "Rainbow Run",
            subtitle = "Floating prism lanes & giant sweepers",
            difficulty = Difficulty.EASY,
            skyTopRgb = floatArrayOf(0.20f, 0.56f, 0.98f), skyBottomRgb = floatArrayOf(0.68f, 0.88f, 1.0f),
            platformRgb = floatArrayOf(0.98f, 0.42f, 0.62f), accentRgb = floatArrayOf(1.0f, 0.82f, 0.18f),
            hazardRgb = floatArrayOf(0.55f, 0.28f, 0.96f), musicThemeId = 0, seed = 101
        ),
        MapDefinition(
            id = "lava_escape", index = 1, name = "Lava Escape",
            subtitle = "Volcanic stepping stones & rising magma",
            difficulty = Difficulty.HARD,
            skyTopRgb = floatArrayOf(0.24f, 0.06f, 0.08f), skyBottomRgb = floatArrayOf(0.76f, 0.24f, 0.08f),
            platformRgb = floatArrayOf(0.28f, 0.24f, 0.26f), accentRgb = floatArrayOf(1.0f, 0.48f, 0.10f),
            hazardRgb = floatArrayOf(1.0f, 0.24f, 0.04f), musicThemeId = 1, hasRisingHazard = true, seed = 202
        ),
        MapDefinition(
            id = "ice_mountain", index = 2, name = "Ice Mountain",
            subtitle = "Slippery glaciers & snowball pendulums",
            difficulty = Difficulty.MEDIUM,
            skyTopRgb = floatArrayOf(0.14f, 0.44f, 0.82f), skyBottomRgb = floatArrayOf(0.84f, 0.96f, 1.0f),
            platformRgb = floatArrayOf(0.64f, 0.90f, 1.0f), accentRgb = floatArrayOf(0.18f, 0.62f, 0.98f),
            hazardRgb = floatArrayOf(0.10f, 0.25f, 0.55f), musicThemeId = 2, slipperyFactor = 0.72f, seed = 303
        ),
        MapDefinition(
            id = "jungle_adventure", index = 3, name = "Jungle Adventure",
            subtitle = "Canopy bridges & swinging temple logs",
            difficulty = Difficulty.EASY,
            skyTopRgb = floatArrayOf(0.12f, 0.58f, 0.48f), skyBottomRgb = floatArrayOf(0.68f, 0.94f, 0.72f),
            platformRgb = floatArrayOf(0.32f, 0.76f, 0.30f), accentRgb = floatArrayOf(0.95f, 0.64f, 0.18f),
            hazardRgb = floatArrayOf(0.54f, 0.32f, 0.14f), musicThemeId = 3, seed = 404
        ),
        MapDefinition(
            id = "candy_world", index = 4, name = "Candy World",
            subtitle = "Waffle bridges & gummy bounce pads",
            difficulty = Difficulty.EASY,
            skyTopRgb = floatArrayOf(0.96f, 0.54f, 0.82f), skyBottomRgb = floatArrayOf(1.0f, 0.88f, 0.94f),
            platformRgb = floatArrayOf(1.0f, 0.64f, 0.80f), accentRgb = floatArrayOf(0.36f, 0.92f, 0.95f),
            hazardRgb = floatArrayOf(0.92f, 0.22f, 0.46f), musicThemeId = 4, seed = 505
        ),
        MapDefinition(
            id = "sky_bridge", index = 5, name = "Sky Bridge",
            subtitle = "High-altitude beams & cloud trampolines",
            difficulty = Difficulty.MEDIUM,
            skyTopRgb = floatArrayOf(0.16f, 0.38f, 0.92f), skyBottomRgb = floatArrayOf(0.96f, 0.86f, 0.66f),
            platformRgb = floatArrayOf(0.94f, 0.97f, 1.0f), accentRgb = floatArrayOf(1.0f, 0.76f, 0.16f),
            hazardRgb = floatArrayOf(0.28f, 0.68f, 0.98f), musicThemeId = 5, seed = 606
        ),
        MapDefinition(
            id = "water_slide", index = 6, name = "Water Slide",
            subtitle = "Slick splash chutes & aqua bumpers",
            difficulty = Difficulty.MEDIUM,
            skyTopRgb = floatArrayOf(0.04f, 0.66f, 0.94f), skyBottomRgb = floatArrayOf(0.72f, 0.98f, 1.0f),
            platformRgb = floatArrayOf(0.16f, 0.82f, 0.96f), accentRgb = floatArrayOf(1.0f, 0.86f, 0.22f),
            hazardRgb = floatArrayOf(0.04f, 0.36f, 0.74f), musicThemeId = 6, slipperyFactor = 0.55f, seed = 707
        ),
        MapDefinition(
            id = "rotating_world", index = 7, name = "Rotating World",
            subtitle = "Spinning turntables & sweeper rings",
            difficulty = Difficulty.HARD,
            skyTopRgb = floatArrayOf(0.24f, 0.14f, 0.56f), skyBottomRgb = floatArrayOf(0.58f, 0.36f, 0.92f),
            platformRgb = floatArrayOf(0.46f, 0.32f, 0.88f), accentRgb = floatArrayOf(0.0f, 0.94f, 0.86f),
            hazardRgb = floatArrayOf(1.0f, 0.28f, 0.62f), musicThemeId = 7, isSurvival = false, seed = 808
        ),
        MapDefinition(
            id = "moving_platforms", index = 8, name = "Moving Platforms",
            subtitle = "Shifting sky ferries & gap jumps",
            difficulty = Difficulty.MEDIUM,
            skyTopRgb = floatArrayOf(0.12f, 0.24f, 0.52f), skyBottomRgb = floatArrayOf(0.32f, 0.68f, 0.88f),
            platformRgb = floatArrayOf(0.22f, 0.74f, 0.86f), accentRgb = floatArrayOf(1.0f, 0.70f, 0.14f),
            hazardRgb = floatArrayOf(0.95f, 0.32f, 0.26f), musicThemeId = 8, seed = 909
        ),
        MapDefinition(
            id = "desert_challenge", index = 9, name = "Desert Challenge",
            subtitle = "Sandstone ruins & rolling pillars",
            difficulty = Difficulty.MEDIUM,
            skyTopRgb = floatArrayOf(0.92f, 0.54f, 0.22f), skyBottomRgb = floatArrayOf(1.0f, 0.86f, 0.56f),
            platformRgb = floatArrayOf(0.94f, 0.74f, 0.42f), accentRgb = floatArrayOf(0.82f, 0.34f, 0.14f),
            hazardRgb = floatArrayOf(0.56f, 0.20f, 0.12f), musicThemeId = 9, seed = 1010
        ),
        MapDefinition(
            id = "space_jump", index = 10, name = "Space Jump",
            subtitle = "Low-gravity bounce pads & laser bars",
            difficulty = Difficulty.HARD,
            skyTopRgb = floatArrayOf(0.04f, 0.04f, 0.14f), skyBottomRgb = floatArrayOf(0.18f, 0.10f, 0.40f),
            platformRgb = floatArrayOf(0.26f, 0.28f, 0.48f), accentRgb = floatArrayOf(0.0f, 0.95f, 1.0f),
            hazardRgb = floatArrayOf(1.0f, 0.18f, 0.56f), musicThemeId = 10, seed = 1111
        ),
        MapDefinition(
            id = "pirate_island", index = 11, name = "Pirate Island",
            subtitle = "Shifting decks & cannonball swings",
            difficulty = Difficulty.MEDIUM,
            skyTopRgb = floatArrayOf(0.14f, 0.52f, 0.78f), skyBottomRgb = floatArrayOf(0.64f, 0.90f, 0.96f),
            platformRgb = floatArrayOf(0.68f, 0.44f, 0.24f), accentRgb = floatArrayOf(1.0f, 0.78f, 0.18f),
            hazardRgb = floatArrayOf(0.18f, 0.20f, 0.26f), musicThemeId = 11, seed = 1212
        ),
        MapDefinition(
            id = "neon_city", index = 12, name = "Neon City",
            subtitle = "Cyber rooftops & turbo speed lanes",
            difficulty = Difficulty.HARD,
            skyTopRgb = floatArrayOf(0.06f, 0.04f, 0.22f), skyBottomRgb = floatArrayOf(0.32f, 0.08f, 0.48f),
            platformRgb = floatArrayOf(0.16f, 0.18f, 0.36f), accentRgb = floatArrayOf(0.0f, 1.0f, 0.85f),
            hazardRgb = floatArrayOf(1.0f, 0.16f, 0.74f), musicThemeId = 12, seed = 1313
        ),
        MapDefinition(
            id = "castle_race", index = 13, name = "Castle Race",
            subtitle = "Drawbridges & giant swinging hammers",
            difficulty = Difficulty.HARD,
            skyTopRgb = floatArrayOf(0.24f, 0.30f, 0.54f), skyBottomRgb = floatArrayOf(0.76f, 0.64f, 0.82f),
            platformRgb = floatArrayOf(0.56f, 0.58f, 0.66f), accentRgb = floatArrayOf(0.94f, 0.24f, 0.32f),
            hazardRgb = floatArrayOf(0.22f, 0.22f, 0.28f), musicThemeId = 13, seed = 1414
        ),
        MapDefinition(
            id = "ultimate_final_run", index = 14, name = "Ultimate Final Run",
            subtitle = "Every hazard combined • Crown gauntlet",
            difficulty = Difficulty.EXTREME,
            skyTopRgb = floatArrayOf(0.14f, 0.06f, 0.32f), skyBottomRgb = floatArrayOf(0.94f, 0.36f, 0.48f),
            platformRgb = floatArrayOf(1.0f, 0.76f, 0.14f), accentRgb = floatArrayOf(0.0f, 0.92f, 1.0f),
            hazardRgb = floatArrayOf(1.0f, 0.18f, 0.44f), musicThemeId = 14, isSurvival = true, seed = 1515
        )
    )

    val botNames: List<String> = listOf(
        "ZoomyFox", "TurboPanda", "PixelKnight", "CandyHopper", "GlacierAce",
        "BlazeRunner", "SkyDasher", "NeonNinja", "BouncyBear", "CoralKid",
        "VoltTiger", "MangoSpin", "CometCat", "SirBounce", "FrostWolf",
        "TikiFlash", "PrismDuck", "LavaFrog", "StarChimp", "ReefShark",
        "DuneHawk", "SugarBean", "ShadowOwl", "HyperSloth", "CrownPup",
        "MagmaLynx", "CloudBunny", "JesterJet", "AstroCrab", "TurboKoala",
        "RacerMax"
    )

    val profanityBlockList: Set<String> = setOf(
        "badword", "spam", "hack", "cheat", "admin", "mod", "nazi", "fuck", "shit", "bitch", "asshole"
    )

    fun sanitizeUsername(input: String): String {
        val cleaned = input.trim().replace(Regex("[^A-Za-z0-9_ ]"), "").take(16).trim()
        if (cleaned.isBlank()) return "Racer01"
        val lower = cleaned.lowercase()
        for (bad in profanityBlockList) {
            if (lower.contains(bad)) return "HappyRacer"
        }
        return cleaned
    }
}
