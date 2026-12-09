package com.example

import com.example.audio.MusicCatalog
import com.example.game3d.CourseBuilder
import com.example.game3d.MatchPhase
import com.example.game3d.RaceEngine
import com.example.model.GameCatalog
import com.example.model.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RaceEngineTest {

    @Test
    fun allFifteenMapsThirtyCharactersAndSixteenSoundtracksExist() {
        assertEquals(15, GameCatalog.allMaps.size)
        assertEquals(30, GameCatalog.allCharacters.size)
        assertEquals(7, GameMode.entries.size)
        assertEquals(15, MusicCatalog.mapTracks.size)
        assertEquals(15, MusicCatalog.mapTracks.map { it.trackTitle }.distinct().size)
        assertTrue(MusicCatalog.lobbyTrack.bpm in 110f..160f)

        GameCatalog.allMaps.forEach { map ->
            val course = CourseBuilder.build(map, GameMode.SOLO_RACE)
            val track = MusicCatalog.trackForMap(map.musicThemeId)
            assertEquals(map.id, track.mapId)
            assertTrue("Track ${track.trackTitle} has 16-step sections", track.sectionA.size == 16 && track.sectionB.size == 16 && track.sectionC.size == 16)
            assertTrue("Map ${map.name} should have platforms", course.platforms.isNotEmpty())
            assertTrue("Map ${map.name} should have obstacles", course.obstacles.isNotEmpty())
        }
    }

    @Test
    fun usernameModerationBlocksUnsafeText() {
        assertEquals("HappyRacer", GameCatalog.sanitizeUsername("badword123"))
        assertEquals("Racer01", GameCatalog.sanitizeUsername("   "))
        assertEquals("Turbo_Ace", GameCatalog.sanitizeUsername("Turbo_Ace!!"))
    }

    @Test
    fun raceEngineMovementJumpDiveAndQualificationWork() {
        val engine = RaceEngine(soundEngine = null)
        val map = GameCatalog.allMaps.first()
        val ch = GameCatalog.allCharacters.first()

        engine.startRound(
            map = map,
            gameMode = GameMode.SOLO_RACE,
            round = 1,
            playerName = "Tester",
            playerCharacter = ch,
            playerCount = 32
        )

        assertEquals(32, engine.activeCount)
        assertEquals(MatchPhase.COUNTDOWN, engine.phase)

        // Advance past 3.2s countdown
        repeat(210) { engine.stepFrame(1f / 60f) }
        assertEquals(MatchPhase.RACING, engine.phase)

        val player = engine.racers[0]
        val startZ = player.z

        // Move forward with virtual joystick
        engine.joyX = 0f
        engine.joyY = -1f
        repeat(30) { engine.stepFrame(1f / 60f) }
        assertTrue("Player should advance forward (-Z)", player.z < startZ)

        // Jump
        val yBeforeJump = player.y
        engine.requestJump()
        repeat(10) { engine.stepFrame(1f / 60f) }
        assertTrue("Player should rise on jump", player.y > yBeforeJump)

        // Dive
        engine.requestDive()
        assertTrue("Dive timer should activate", player.diveTimer > 0f)

        // Cross finish line -> qualification
        player.z = engine.course.finishZ - 1f
        player.y = 1.5f
        engine.stepFrame(1f / 60f)
        assertTrue("Player should qualify upon crossing finishZ", player.qualified)
        assertFalse(player.eliminated)
    }
}
