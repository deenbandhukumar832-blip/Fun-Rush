package com.example.audio

enum class SynthLeadType {
    BRIGHT_SAW, SQUARE_CHIP, MARIMBA_PLUCK, BELL_FM, BRASS_SYNTH
}

enum class PercStyle {
    STANDARD_EDM, TROPICAL_BONGO, WINTER_SLEIGH, CYBER_CRISP, EPIC_TAKO
}

data class MusicTrackDefinition(
    val id: Int,
    val mapId: String,
    val trackTitle: String,
    val styleLabel: String,
    val bpm: Float,
    val rootMidi: Int,
    val scaleIntervals: IntArray,
    val sectionA: IntArray,
    val sectionB: IntArray,
    val sectionC: IntArray,
    val bassPattern: IntArray,
    val chordRoots: IntArray,
    val leadType: SynthLeadType,
    val percStyle: PercStyle
)

object MusicCatalog {

    val lobbyTrack = MusicTrackDefinition(
        id = 100,
        mapId = "lobby",
        trackTitle = "Fun Rush Overture",
        styleLabel = "Cheerful Funky Electro-Pop",
        bpm = 124f,
        rootMidi = 60, // C4
        scaleIntervals = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12),
        sectionA = intArrayOf(0, 2, 4, 7, 4, 2, 5, 4, 3, 2, 1, 2, 4, 2, 0, -1),
        sectionB = intArrayOf(4, 5, 7, 5, 4, 2, 4, 5, 7, 6, 4, 2, 1, 2, 4, 0),
        sectionC = intArrayOf(0, 4, 2, 5, 4, 7, 5, 4, 2, 0, 1, 3, 2, 4, 7, 4),
        bassPattern = intArrayOf(0, 0, 4, 0, 3, 3, 4, 2, 0, 0, 4, 0, 5, 4, 2, 1),
        chordRoots = intArrayOf(0, 3, 4, 2),
        leadType = SynthLeadType.BRIGHT_SAW,
        percStyle = PercStyle.STANDARD_EDM
    )

    val mapTracks: List<MusicTrackDefinition> = listOf(
        // 1. Rainbow Run
        MusicTrackDefinition(
            id = 0, mapId = "rainbow_run", trackTitle = "Prism Dash",
            styleLabel = "Happy Bubblegum EDM", bpm = 132f, rootMidi = 60,
            scaleIntervals = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16),
            sectionA = intArrayOf(0, 2, 4, 5, 4, 2, 3, 1, 0, 4, 5, 6, 5, 4, 2, 1),
            sectionB = intArrayOf(5, 4, 2, 4, 5, 7, 6, 5, 4, 2, 1, 2, 4, 5, 2, 0),
            sectionC = intArrayOf(0, 4, 2, 5, 4, 6, 5, 4, 2, 3, 1, 2, 0, 2, 4, 5),
            bassPattern = intArrayOf(0, 0, 4, 4, 2, 2, 3, 1, 0, 0, 4, 4, 3, 2, 1, 0),
            chordRoots = intArrayOf(0, 3, 4, 2),
            leadType = SynthLeadType.BRIGHT_SAW, percStyle = PercStyle.STANDARD_EDM
        ),
        // 2. Lava Escape
        MusicTrackDefinition(
            id = 1, mapId = "lava_escape", trackTitle = "Magma Rush",
            styleLabel = "Fast-Paced Adventure", bpm = 146f, rootMidi = 62,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 10, 12),
            sectionA = intArrayOf(0, 3, 4, 5, 4, 3, 2, 0, 0, 4, 5, 7, 6, 5, 4, 2),
            sectionB = intArrayOf(4, 5, 6, 4, 5, 3, 2, 1, 0, 2, 3, 5, 4, 3, 2, 0),
            sectionC = intArrayOf(7, 5, 4, 3, 5, 4, 2, 1, 0, 3, 4, 6, 5, 4, 2, 0),
            bassPattern = intArrayOf(0, 0, 0, 3, 4, 4, 2, 1, 0, 0, 5, 4, 3, 2, 1, 0),
            chordRoots = intArrayOf(0, 5, 3, 4),
            leadType = SynthLeadType.SQUARE_CHIP, percStyle = PercStyle.EPIC_TAKO
        ),
        // 3. Ice Mountain
        MusicTrackDefinition(
            id = 2, mapId = "ice_mountain", trackTitle = "Frostbite Bounce",
            styleLabel = "Playful Electronic Winter", bpm = 126f, rootMidi = 69,
            scaleIntervals = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16),
            sectionA = intArrayOf(4, 5, 4, 2, 0, 2, 4, 5, 6, 5, 4, 2, 1, 2, 0, -1),
            sectionB = intArrayOf(0, 2, 4, 2, 5, 4, 2, 0, 3, 4, 5, 7, 5, 4, 2, 0),
            sectionC = intArrayOf(5, 6, 5, 4, 2, 4, 2, 1, 0, 2, 4, 5, 4, 2, 1, 0),
            bassPattern = intArrayOf(0, 4, 0, 4, 2, 4, 3, 2, 0, 4, 0, 4, 1, 3, 2, 0),
            chordRoots = intArrayOf(0, 2, 4, 1),
            leadType = SynthLeadType.BELL_FM, percStyle = PercStyle.WINTER_SLEIGH
        ),
        // 4. Jungle Adventure
        MusicTrackDefinition(
            id = 3, mapId = "jungle_adventure", trackTitle = "Tiki Groove",
            styleLabel = "Tropical Beats & Adventure", bpm = 124f, rootMidi = 65,
            scaleIntervals = intArrayOf(0, 2, 4, 5, 7, 9, 10, 12),
            sectionA = intArrayOf(0, 2, 4, 2, 5, 4, 2, 0, 2, 4, 6, 4, 5, 4, 2, 1),
            sectionB = intArrayOf(4, 6, 7, 6, 4, 2, 4, 5, 2, 4, 5, 4, 2, 1, 0, 2),
            sectionC = intArrayOf(0, 4, 5, 4, 2, 5, 4, 2, 0, 2, 4, 6, 7, 5, 4, 2),
            bassPattern = intArrayOf(0, 0, 4, 2, 3, 3, 4, 0, 0, 0, 4, 2, 5, 4, 2, 1),
            chordRoots = intArrayOf(0, 3, 4, 2),
            leadType = SynthLeadType.MARIMBA_PLUCK, percStyle = PercStyle.TROPICAL_BONGO
        ),
        // 5. Candy World
        MusicTrackDefinition(
            id = 4, mapId = "candy_world", trackTitle = "Sugar Pop Turbo",
            styleLabel = "Sweet, Bouncy & Cheerful", bpm = 134f, rootMidi = 67,
            scaleIntervals = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16),
            sectionA = intArrayOf(0, 4, 5, 4, 2, 4, 2, 0, 1, 2, 4, 5, 6, 5, 4, 2),
            sectionB = intArrayOf(4, 5, 6, 7, 5, 4, 2, 4, 5, 4, 2, 1, 0, 2, 4, 0),
            sectionC = intArrayOf(2, 4, 5, 2, 4, 5, 6, 4, 5, 7, 6, 5, 4, 2, 1, 0),
            bassPattern = intArrayOf(0, 4, 2, 4, 0, 4, 3, 1, 0, 4, 2, 4, 5, 4, 2, 0),
            chordRoots = intArrayOf(0, 4, 2, 3),
            leadType = SynthLeadType.BELL_FM, percStyle = PercStyle.STANDARD_EDM
        ),
        // 6. Sky Bridge
        MusicTrackDefinition(
            id = 5, mapId = "sky_bridge", trackTitle = "Stratosphere",
            styleLabel = "Futuristic Electronic Sky", bpm = 138f, rootMidi = 64,
            scaleIntervals = intArrayOf(0, 2, 4, 6, 7, 9, 11, 12),
            sectionA = intArrayOf(0, 2, 4, 6, 7, 6, 4, 2, 0, 4, 6, 7, 6, 4, 2, 1),
            sectionB = intArrayOf(4, 6, 7, 4, 6, 7, 6, 4, 2, 4, 6, 4, 2, 1, 0, 2),
            sectionC = intArrayOf(7, 6, 4, 2, 4, 6, 7, 4, 2, 1, 0, 2, 4, 6, 4, 2),
            bassPattern = intArrayOf(0, 0, 4, 4, 2, 2, 5, 4, 0, 0, 4, 4, 3, 2, 1, 0),
            chordRoots = intArrayOf(0, 4, 2, 5),
            leadType = SynthLeadType.BRIGHT_SAW, percStyle = PercStyle.CYBER_CRISP
        ),
        // 7. Water Slide
        MusicTrackDefinition(
            id = 6, mapId = "water_slide", trackTitle = "Splash Party",
            styleLabel = "Fun Summer Dance Party", bpm = 128f, rootMidi = 62,
            scaleIntervals = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12),
            sectionA = intArrayOf(0, 2, 4, 4, 5, 4, 2, 0, 2, 4, 5, 7, 5, 4, 2, 1),
            sectionB = intArrayOf(4, 5, 7, 5, 4, 2, 0, 2, 4, 5, 4, 2, 1, 2, 4, 0),
            sectionC = intArrayOf(0, 4, 2, 5, 4, 7, 5, 4, 2, 4, 5, 4, 2, 1, 0, 2),
            bassPattern = intArrayOf(0, 0, 3, 4, 0, 0, 4, 2, 0, 0, 3, 4, 5, 4, 2, 1),
            chordRoots = intArrayOf(0, 3, 4, 2),
            leadType = SynthLeadType.MARIMBA_PLUCK, percStyle = PercStyle.TROPICAL_BONGO
        ),
        // 8. Rotating World
        MusicTrackDefinition(
            id = 7, mapId = "rotating_world", trackTitle = "Dizzy Spin Funk",
            styleLabel = "Funny & Rhythmic Electro", bpm = 130f, rootMidi = 58,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 9, 10, 12),
            sectionA = intArrayOf(0, 3, 2, 4, 5, 3, 2, 0, 4, 5, 6, 4, 3, 2, 1, 0),
            sectionB = intArrayOf(2, 4, 5, 2, 4, 5, 6, 4, 5, 3, 2, 1, 0, 2, 3, 4),
            sectionC = intArrayOf(0, 5, 4, 2, 3, 6, 5, 3, 2, 4, 3, 1, 0, 2, 4, 2),
            bassPattern = intArrayOf(0, 4, 1, 4, 2, 4, 3, 1, 0, 4, 2, 5, 4, 3, 2, 1),
            chordRoots = intArrayOf(0, 2, 4, 3),
            leadType = SynthLeadType.SQUARE_CHIP, percStyle = PercStyle.STANDARD_EDM
        ),
        // 9. Moving Platforms
        MusicTrackDefinition(
            id = 8, mapId = "moving_platforms", trackTitle = "Skyline Hustle",
            styleLabel = "Fast & Catchy Challenge", bpm = 140f, rootMidi = 60,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 10, 12),
            sectionA = intArrayOf(0, 2, 3, 4, 5, 4, 3, 2, 0, 3, 4, 6, 5, 4, 2, 1),
            sectionB = intArrayOf(4, 5, 6, 7, 5, 4, 3, 2, 3, 4, 5, 3, 2, 1, 0, 2),
            sectionC = intArrayOf(0, 4, 3, 5, 4, 6, 5, 3, 2, 4, 3, 1, 0, 2, 4, 5),
            bassPattern = intArrayOf(0, 0, 4, 3, 2, 2, 5, 4, 0, 0, 4, 3, 5, 4, 2, 1),
            chordRoots = intArrayOf(0, 3, 5, 4),
            leadType = SynthLeadType.BRIGHT_SAW, percStyle = PercStyle.CYBER_CRISP
        ),
        // 10. Desert Challenge
        MusicTrackDefinition(
            id = 9, mapId = "desert_challenge", trackTitle = "Dune Mirage",
            styleLabel = "Adventure Electronic", bpm = 136f, rootMidi = 64,
            scaleIntervals = intArrayOf(0, 1, 4, 5, 7, 8, 10, 12),
            sectionA = intArrayOf(0, 1, 2, 4, 5, 4, 2, 1, 0, 2, 4, 6, 5, 4, 2, 1),
            sectionB = intArrayOf(4, 5, 6, 4, 2, 1, 2, 4, 5, 4, 2, 1, 0, 1, 2, 0),
            sectionC = intArrayOf(0, 4, 2, 5, 4, 6, 5, 4, 2, 1, 0, 2, 4, 2, 1, 0),
            bassPattern = intArrayOf(0, 0, 1, 0, 4, 4, 2, 1, 0, 0, 1, 0, 5, 4, 2, 1),
            chordRoots = intArrayOf(0, 1, 4, 2),
            leadType = SynthLeadType.BRASS_SYNTH, percStyle = PercStyle.TROPICAL_BONGO
        ),
        // 11. Space Jump
        MusicTrackDefinition(
            id = 10, mapId = "space_jump", trackTitle = "Zero-G Warp",
            styleLabel = "Futuristic Space Synth", bpm = 128f, rootMidi = 66,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 9, 10, 12),
            sectionA = intArrayOf(0, 4, 2, 6, 4, 7, 5, 4, 2, 3, 5, 4, 2, 0, 1, 2),
            sectionB = intArrayOf(4, 6, 7, 5, 4, 2, 3, 4, 5, 7, 6, 4, 2, 1, 0, 4),
            sectionC = intArrayOf(0, 2, 4, 5, 7, 5, 4, 2, 3, 5, 4, 2, 0, 2, 4, 6),
            bassPattern = intArrayOf(0, 0, 0, 4, 3, 3, 4, 2, 0, 0, 0, 4, 5, 4, 2, 1),
            chordRoots = intArrayOf(0, 4, 3, 5),
            leadType = SynthLeadType.BELL_FM, percStyle = PercStyle.CYBER_CRISP
        ),
        // 12. Pirate Island
        MusicTrackDefinition(
            id = 11, mapId = "pirate_island", trackTitle = "Buccaneer Beat",
            styleLabel = "Playful Adventure Soundtrack", bpm = 132f, rootMidi = 67,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 10, 12),
            sectionA = intArrayOf(0, 2, 4, 2, 3, 4, 5, 4, 2, 0, 1, 2, 4, 2, 0, -1),
            sectionB = intArrayOf(4, 5, 6, 4, 5, 3, 2, 0, 2, 4, 5, 6, 5, 4, 2, 0),
            sectionC = intArrayOf(0, 4, 5, 4, 2, 3, 4, 2, 0, 2, 4, 6, 5, 4, 2, 0),
            bassPattern = intArrayOf(0, 4, 0, 4, 3, 4, 2, 4, 0, 4, 0, 4, 5, 4, 2, 1),
            chordRoots = intArrayOf(0, 3, 4, 5),
            leadType = SynthLeadType.BRASS_SYNTH, percStyle = PercStyle.EPIC_TAKO
        ),
        // 13. Neon City
        MusicTrackDefinition(
            id = 12, mapId = "neon_city", trackTitle = "Cyberdrive 2099",
            styleLabel = "Modern Electronic Dance", bpm = 142f, rootMidi = 69,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 10, 12),
            sectionA = intArrayOf(0, 0, 4, 2, 5, 4, 3, 2, 0, 0, 6, 4, 5, 4, 2, 1),
            sectionB = intArrayOf(4, 5, 6, 4, 7, 6, 4, 2, 3, 4, 5, 3, 2, 1, 0, 2),
            sectionC = intArrayOf(7, 5, 4, 2, 4, 5, 6, 4, 2, 3, 4, 2, 0, 2, 4, 5),
            bassPattern = intArrayOf(0, 0, 4, 0, 3, 3, 4, 2, 0, 0, 5, 0, 4, 3, 2, 1),
            chordRoots = intArrayOf(0, 5, 3, 4),
            leadType = SynthLeadType.BRIGHT_SAW, percStyle = PercStyle.CYBER_CRISP
        ),
        // 14. Castle Race
        MusicTrackDefinition(
            id = 13, mapId = "castle_race", trackTitle = "Royal Quest",
            styleLabel = "Magical & Energetic", bpm = 134f, rootMidi = 62,
            scaleIntervals = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12),
            sectionA = intArrayOf(0, 2, 4, 5, 4, 2, 4, 7, 6, 5, 4, 2, 1, 2, 4, 0),
            sectionB = intArrayOf(4, 5, 7, 5, 4, 2, 1, 2, 4, 5, 6, 4, 2, 1, 0, 2),
            sectionC = intArrayOf(0, 4, 5, 7, 6, 4, 5, 2, 4, 2, 1, 0, 2, 4, 5, 7),
            bassPattern = intArrayOf(0, 0, 4, 2, 3, 3, 4, 1, 0, 0, 4, 2, 5, 4, 2, 0),
            chordRoots = intArrayOf(0, 4, 2, 3),
            leadType = SynthLeadType.BRASS_SYNTH, percStyle = PercStyle.EPIC_TAKO
        ),
        // 15. Ultimate Final Run
        MusicTrackDefinition(
            id = 14, mapId = "ultimate_final_run", trackTitle = "Crown Gauntlet",
            styleLabel = "Powerful Championship EDM", bpm = 150f, rootMidi = 61,
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 11, 12),
            sectionA = intArrayOf(0, 4, 5, 4, 3, 2, 4, 5, 7, 6, 5, 4, 2, 3, 4, 0),
            sectionB = intArrayOf(4, 5, 7, 6, 5, 4, 2, 3, 4, 5, 6, 7, 5, 4, 2, 1),
            sectionC = intArrayOf(7, 6, 5, 4, 5, 7, 6, 4, 2, 3, 4, 5, 4, 2, 1, 0),
            bassPattern = intArrayOf(0, 0, 4, 4, 5, 5, 3, 2, 0, 0, 4, 4, 6, 5, 4, 2),
            chordRoots = intArrayOf(0, 5, 3, 4),
            leadType = SynthLeadType.BRIGHT_SAW, percStyle = PercStyle.EPIC_TAKO
        )
    )

    fun trackForMap(musicThemeId: Int): MusicTrackDefinition {
        return mapTracks.getOrElse(musicThemeId.coerceIn(0, mapTracks.lastIndex)) { mapTracks.first() }
    }
}
