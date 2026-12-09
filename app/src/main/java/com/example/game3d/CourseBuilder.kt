package com.example.game3d

import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.MapDefinition
import kotlin.random.Random

enum class PlatformKind {
    START, NORMAL, ICE, BOOST, BOUNCE, MOVING_X, ROTATING_DISC, CHECKPOINT, FINISH
}

enum class ObstacleKind {
    SWEEPER_BAR, PENDULUM_HAMMER, SLIDING_WALL, BOUNCE_PILLAR
}

data class PlatformPiece(
    val id: Int,
    val baseX: Float,
    val baseY: Float,
    val baseZ: Float,
    val width: Float,
    val height: Float,
    val length: Float,
    val kind: PlatformKind,
    val moveRange: Float = 0f,
    val moveSpeed: Float = 0f,
    val phaseOffset: Float = 0f,
    val spinSpeed: Float = 0f,
    val rgb: FloatArray
) {
    fun currentX(time: Float): Float =
        if (kind == PlatformKind.MOVING_X) baseX + kotlin.math.sin(time * moveSpeed + phaseOffset) * moveRange else baseX
}

data class ObstaclePiece(
    val id: Int,
    val anchorX: Float,
    val anchorY: Float,
    val anchorZ: Float,
    val kind: ObstacleKind,
    val radius: Float,
    val armLength: Float,
    val speed: Float,
    val phaseOffset: Float,
    val rgb: FloatArray
)

data class CourseData(
    val map: MapDefinition,
    val platforms: List<PlatformPiece>,
    val obstacles: List<ObstaclePiece>,
    val checkpointsZ: List<Float>,
    val finishZ: Float,
    val hazardBaseY: Float,
    val isSurvivalArena: Boolean
)

object CourseBuilder {

    fun build(map: MapDefinition, mode: GameMode): CourseData {
        val rng = Random(map.seed)
        val platforms = ArrayList<PlatformPiece>()
        val obstacles = ArrayList<ObstaclePiece>()
        val checkpoints = ArrayList<Float>()

        val pRgb = map.platformRgb
        val aRgb = map.accentRgb
        val hRgb = map.hazardRgb
        val diffMult = when (map.difficulty) {
            Difficulty.EASY -> 0.85f
            Difficulty.MEDIUM -> 1.0f
            Difficulty.HARD -> 1.18f
            Difficulty.EXTREME -> 1.32f
        }

        val survivalArena = mode == GameMode.SURVIVAL || (map.isSurvival && mode != GameMode.OFFLINE_PRACTICE)
        if (survivalArena) {
            // Central multi-ring survival stadium + outer safety islands
            platforms += PlatformPiece(
                id = 0, baseX = 0f, baseY = 0f, baseZ = 0f,
                width = 22f, height = 1.4f, length = 22f,
                kind = PlatformKind.ROTATING_DISC,
                spinSpeed = if (map.index % 2 == 0) 0.35f else -0.42f,
                rgb = pRgb
            )
            // Corner jump pads
            val offsets = listOf(-12.5f to 0f, 12.5f to 0f, 0f to -12.5f, 0f to 12.5f)
            offsets.forEachIndexed { i, (ox, oz) ->
                platforms += PlatformPiece(
                    id = i + 1, baseX = ox, baseY = 0.25f, baseZ = oz,
                    width = 5.5f, height = 1.1f, length = 5.5f,
                    kind = if (i % 2 == 0) PlatformKind.BOUNCE else PlatformKind.ICE,
                    rgb = aRgb
                )
            }
            // Sweeper bars at two heights + bounce pillars
            obstacles += ObstaclePiece(
                id = 0, anchorX = 0f, anchorY = 1.25f, anchorZ = 0f,
                kind = ObstacleKind.SWEEPER_BAR, radius = 0.45f, armLength = 10.5f,
                speed = 1.45f * diffMult, phaseOffset = 0f, rgb = hRgb
            )
            obstacles += ObstaclePiece(
                id = 1, anchorX = 0f, anchorY = 1.35f, anchorZ = 0f,
                kind = ObstacleKind.SWEEPER_BAR, radius = 0.42f, armLength = 8.2f,
                speed = -1.95f * diffMult, phaseOffset = 1.6f, rgb = aRgb
            )
            obstacles += ObstaclePiece(
                id = 2, anchorX = -5.5f, anchorY = 1.3f, anchorZ = -5.5f,
                kind = ObstacleKind.BOUNCE_PILLAR, radius = 1.0f, armLength = 2.0f,
                speed = 0f, phaseOffset = 0f, rgb = hRgb
            )
            obstacles += ObstaclePiece(
                id = 3, anchorX = 5.5f, anchorY = 1.3f, anchorZ = 5.5f,
                kind = ObstacleKind.BOUNCE_PILLAR, radius = 1.0f, armLength = 2.0f,
                speed = 0f, phaseOffset = 0f, rgb = hRgb
            )
            return CourseData(
                map = map,
                platforms = platforms,
                obstacles = obstacles,
                checkpointsZ = listOf(0f),
                finishZ = 999f,
                hazardBaseY = -5.5f,
                isSurvivalArena = true
            )
        }

        // Standard Race Gauntlet Course (15 distinct procedural themes along -Z)
        var pid = 0
        var oid = 0
        var cursorZ = 0f
        var cursorY = 0f

        // Start deck (fits 32 players comfortably)
        platforms += PlatformPiece(
            id = pid++, baseX = 0f, baseY = cursorY, baseZ = cursorZ,
            width = 16f, height = 1.4f, length = 16f,
            kind = PlatformKind.START, rgb = pRgb
        )
        checkpoints += 0f
        cursorZ -= 16f

        val segmentCount = 7 + (map.index % 3)
        for (seg in 0 until segmentCount) {
            val style = (map.index + seg * 3) % 7
            val laneWidth = (10.5f - (map.difficulty.ordinal * 0.6f)).coerceAtLeast(8.0f)

            when (style) {
                0 -> {
                    // Wide gauntlet with dual rotating sweepers
                    val segLen = 20f
                    val centerZ = cursorZ - segLen * 0.5f
                    platforms += PlatformPiece(
                        id = pid++, baseX = 0f, baseY = cursorY, baseZ = centerZ,
                        width = laneWidth, height = 1.3f, length = segLen,
                        kind = if (map.slipperyFactor > 0.3f) PlatformKind.ICE else PlatformKind.NORMAL,
                        rgb = if (seg % 2 == 0) pRgb else tintColor(pRgb, 0.12f)
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 1.15f, anchorZ = centerZ + 4f,
                        kind = ObstacleKind.SWEEPER_BAR, radius = 0.42f, armLength = laneWidth * 0.48f,
                        speed = (1.8f + rng.nextFloat() * 0.6f) * diffMult * if (seg % 2 == 0) 1f else -1f,
                        phaseOffset = seg * 0.9f, rgb = hRgb
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 1.15f, anchorZ = centerZ - 4.5f,
                        kind = ObstacleKind.SWEEPER_BAR, radius = 0.42f, armLength = laneWidth * 0.48f,
                        speed = (2.1f + rng.nextFloat() * 0.6f) * diffMult * if (seg % 2 == 0) -1f else 1f,
                        phaseOffset = seg * 1.3f, rgb = aRgb
                    )
                    cursorZ -= (segLen + 2.4f)
                }
                1 -> {
                    // Shifting moving sky platforms over gap
                    for (m in 0 until 2) {
                        val pz = cursorZ - 4.5f - m * 8.2f
                        platforms += PlatformPiece(
                            id = pid++, baseX = 0f, baseY = cursorY, baseZ = pz,
                            width = 6.2f, height = 1.2f, length = 6.0f,
                            kind = PlatformKind.MOVING_X,
                            moveRange = 3.8f,
                            moveSpeed = (1.35f + m * 0.35f) * diffMult,
                            phaseOffset = m * 1.8f + seg,
                            rgb = aRgb
                        )
                    }
                    cursorZ -= 18.5f
                }
                2 -> {
                    // Swinging pendulum hammer bridge
                    val segLen = 18f
                    val centerZ = cursorZ - segLen * 0.5f
                    platforms += PlatformPiece(
                        id = pid++, baseX = 0f, baseY = cursorY, baseZ = centerZ,
                        width = laneWidth * 0.9f, height = 1.3f, length = segLen,
                        kind = PlatformKind.NORMAL, rgb = pRgb
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 5.8f, anchorZ = centerZ + 3f,
                        kind = ObstacleKind.PENDULUM_HAMMER, radius = 1.05f, armLength = 4.6f,
                        speed = 2.0f * diffMult, phaseOffset = 0.4f, rgb = hRgb
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 5.8f, anchorZ = centerZ - 4f,
                        kind = ObstacleKind.PENDULUM_HAMMER, radius = 1.05f, armLength = 4.6f,
                        speed = 2.2f * diffMult, phaseOffset = 2.5f, rgb = aRgb
                    )
                    cursorZ -= (segLen + 2.2f)
                }
                3 -> {
                    // Turbo boost ramp + bounce pad climb
                    platforms += PlatformPiece(
                        id = pid++, baseX = 0f, baseY = cursorY, baseZ = cursorZ - 5f,
                        width = laneWidth * 0.85f, height = 1.2f, length = 10f,
                        kind = PlatformKind.BOOST, rgb = aRgb
                    )
                    platforms += PlatformPiece(
                        id = pid++, baseX = 0f, baseY = cursorY + 0.1f, baseZ = cursorZ - 14f,
                        width = 6.5f, height = 1.1f, length = 5.5f,
                        kind = PlatformKind.BOUNCE, rgb = hRgb
                    )
                    cursorY += 1.4f
                    cursorZ -= 20.5f
                }
                4 -> {
                    // Dual split lanes with pinball bounce pillars
                    val segLen = 18f
                    val centerZ = cursorZ - segLen * 0.5f
                    platforms += PlatformPiece(
                        id = pid++, baseX = -4.2f, baseY = cursorY, baseZ = centerZ,
                        width = 4.8f, height = 1.2f, length = segLen,
                        kind = if (map.slipperyFactor > 0f) PlatformKind.ICE else PlatformKind.NORMAL,
                        rgb = pRgb
                    )
                    platforms += PlatformPiece(
                        id = pid++, baseX = 4.2f, baseY = cursorY, baseZ = centerZ,
                        width = 4.8f, height = 1.2f, length = segLen,
                        kind = if (map.slipperyFactor > 0f) PlatformKind.ICE else PlatformKind.NORMAL,
                        rgb = tintColor(pRgb, 0.1f)
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = -4.2f, anchorY = cursorY + 1.25f, anchorZ = centerZ,
                        kind = ObstacleKind.BOUNCE_PILLAR, radius = 0.95f, armLength = 2.0f,
                        speed = 0f, phaseOffset = 0f, rgb = aRgb
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 4.2f, anchorY = cursorY + 1.25f, anchorZ = centerZ - 2f,
                        kind = ObstacleKind.BOUNCE_PILLAR, radius = 0.95f, armLength = 2.0f,
                        speed = 0f, phaseOffset = 0f, rgb = hRgb
                    )
                    cursorZ -= (segLen + 2.5f)
                }
                5 -> {
                    // Rotating turntable disc
                    val discSize = 14f
                    val centerZ = cursorZ - discSize * 0.5f - 1.2f
                    platforms += PlatformPiece(
                        id = pid++, baseX = 0f, baseY = cursorY, baseZ = centerZ,
                        width = discSize, height = 1.3f, length = discSize,
                        kind = PlatformKind.ROTATING_DISC,
                        spinSpeed = (if (seg % 2 == 0) 0.55f else -0.55f) * diffMult,
                        rgb = tintColor(aRgb, -0.05f)
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 1.2f, anchorZ = centerZ,
                        kind = ObstacleKind.SWEEPER_BAR, radius = 0.42f, armLength = 6.2f,
                        speed = -1.6f * diffMult, phaseOffset = 0.5f, rgb = hRgb
                    )
                    cursorZ -= (discSize + 3.8f)
                }
                else -> {
                    // Sliding blocker corridor
                    val segLen = 19f
                    val centerZ = cursorZ - segLen * 0.5f
                    platforms += PlatformPiece(
                        id = pid++, baseX = 0f, baseY = cursorY, baseZ = centerZ,
                        width = laneWidth, height = 1.3f, length = segLen,
                        kind = PlatformKind.NORMAL, rgb = pRgb
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 1.4f, anchorZ = centerZ + 4f,
                        kind = ObstacleKind.SLIDING_WALL, radius = 1.4f, armLength = laneWidth * 0.38f,
                        speed = 1.85f * diffMult, phaseOffset = 0f, rgb = hRgb
                    )
                    obstacles += ObstaclePiece(
                        id = oid++, anchorX = 0f, anchorY = cursorY + 1.4f, anchorZ = centerZ - 4f,
                        kind = ObstacleKind.SLIDING_WALL, radius = 1.4f, armLength = laneWidth * 0.38f,
                        speed = 2.05f * diffMult, phaseOffset = 2.1f, rgb = aRgb
                    )
                    cursorZ -= (segLen + 2.4f)
                }
            }

            // Place a checkpoint pad halfway through the course
            if (seg == segmentCount / 2) {
                val cpZ = cursorZ - 4f
                platforms += PlatformPiece(
                    id = pid++, baseX = 0f, baseY = cursorY, baseZ = cpZ,
                    width = 13f, height = 1.3f, length = 8f,
                    kind = PlatformKind.CHECKPOINT, rgb = aRgb
                )
                checkpoints += cpZ
                cursorZ -= 10.5f
            }
        }

        // Grand Finish Plaza
        val finishLen = 16f
        val finishCenterZ = cursorZ - finishLen * 0.5f
        val finishLineZ = cursorZ - 4.5f
        platforms += PlatformPiece(
            id = pid, baseX = 0f, baseY = cursorY, baseZ = finishCenterZ,
            width = 16f, height = 1.5f, length = finishLen,
            kind = PlatformKind.FINISH, rgb = floatArrayOf(0.95f, 0.96f, 0.99f)
        )

        return CourseData(
            map = map,
            platforms = platforms,
            obstacles = obstacles,
            checkpointsZ = checkpoints,
            finishZ = finishLineZ,
            hazardBaseY = -7.5f,
            isSurvivalArena = false
        )
    }

    private fun tintColor(rgb: FloatArray, delta: Float): FloatArray {
        return floatArrayOf(
            (rgb[0] + delta).coerceIn(0f, 1f),
            (rgb[1] + delta).coerceIn(0f, 1f),
            (rgb[2] + delta).coerceIn(0f, 1f)
        )
    }
}
