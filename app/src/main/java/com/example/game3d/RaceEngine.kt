package com.example.game3d

import com.example.audio.SoundEngine
import com.example.model.CharacterDefinition
import com.example.model.EmoteType
import com.example.model.GameCatalog
import com.example.model.GameMode
import com.example.model.MapDefinition
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class MatchPhase {
    COUNTDOWN, RACING, ROUND_END
}

enum class TeamSide(val label: String) {
    NONE(""), BLUE("Blue Squad"), PINK("Pink Squad")
}

class RacerState(val index: Int) {
    var name: String = ""
    var isPlayer: Boolean = false
    var character: CharacterDefinition = GameCatalog.allCharacters[0]
    var team: TeamSide = TeamSide.NONE

    var x: Float = 0f
    var y: Float = 1.5f
    var z: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var vz: Float = 0f
    var yaw: Float = 0f

    var grounded: Boolean = false
    var coyoteTimer: Float = 0f
    var jumpBufferTimer: Float = 0f
    var diveTimer: Float = 0f
    var diveCooldown: Float = 0f
    var stunTimer: Float = 0f
    var emoteTimer: Float = 0f
    var activeEmote: EmoteType = EmoteType.WAVE
    var runPhase: Float = 0f

    var checkpointX: Float = 0f
    var checkpointY: Float = 2.0f
    var checkpointZ: Float = 0f

    var qualified: Boolean = false
    var eliminated: Boolean = false
    var finishRank: Int = 0
    var finishTimeSec: Float = 0f
    var survivalTimeSec: Float = 0f

    var aiSeed: Float = 0f
    var aiTargetX: Float = 0f
    var aiSpeedMult: Float = 1f
}

data class RaceHudSnapshot(
    val phase: MatchPhase = MatchPhase.COUNTDOWN,
    val countdownValue: Int = 3,
    val roundNumber: Int = 1,
    val totalRounds: Int = 3,
    val elapsedSec: Float = 0f,
    val aliveCount: Int = 32,
    val totalPlayers: Int = 32,
    val qualifiedCount: Int = 0,
    val qualifyQuota: Int = 16,
    val playerRank: Int = 1,
    val playerQualified: Boolean = false,
    val playerEliminated: Boolean = false,
    val progressFraction: Float = 0f,
    val blueScore: Int = 0,
    val pinkScore: Int = 0,
    val playerTeam: TeamSide = TeamSide.NONE,
    val bannerText: String = "",
    val activeEmoteText: String = "",
    val isSurvival: Boolean = false,
    val survivalRemainingSec: Float = 45f,
    val roundFinished: Boolean = false,
    val playerWonMatch: Boolean = false
)

class RaceEngine(
    private val soundEngine: SoundEngine?,
    private val onHapticBump: () -> Unit = {}
) {
    val racers: Array<RacerState> = Array(32) { RacerState(it) }

    @Volatile
    var activeCount: Int = 32
        private set

    @Volatile
    var course: CourseData = CourseBuilder.build(GameCatalog.allMaps[0], GameMode.SOLO_RACE)
        private set

    @Volatile
    var mode: GameMode = GameMode.SOLO_RACE
        private set

    @Volatile
    var roundNumber: Int = 1
        private set

    @Volatile
    var qualifyQuota: Int = 16
        private set

    @Volatile
    var phase: MatchPhase = MatchPhase.COUNTDOWN
        private set

    @Volatile
    var simTime: Float = 0f
        private set

    @Volatile
    var raceElapsed: Float = 0f
        private set

    @Volatile
    var countdownTimer: Float = 3.2f
        private set

    private var lastCountdownInt: Int = 4

    @Volatile
    var cameraYaw: Float = 0f

    @Volatile
    var cameraPitch: Float = 0.42f

    // Player touch inputs
    @Volatile
    var joyX: Float = 0f
    @Volatile
    var joyY: Float = 0f

    private var qualifiedCounter = 0
    private var survivalTimer = 45f
    private var bannerMessage = ""
    private var bannerTimer = 0f
    private var activeEmoteLabel = ""
    private var accumulator = 0f

    @Volatile
    var hudSnapshot: RaceHudSnapshot = RaceHudSnapshot()
        private set

    fun startRound(
        map: MapDefinition,
        gameMode: GameMode,
        round: Int,
        playerName: String,
        playerCharacter: CharacterDefinition,
        playerCount: Int = gameMode.playerLimit
    ) {
        mode = gameMode
        roundNumber = round
        activeCount = playerCount.coerceIn(1, 32)
        course = CourseBuilder.build(map, gameMode)

        qualifyQuota = when {
            gameMode == GameMode.OFFLINE_PRACTICE -> 1
            course.isSurvivalArena -> (activeCount / 2).coerceAtLeast(1)
            round == 1 && gameMode.roundsCount >= 3 -> (activeCount / 2).coerceAtLeast(1)
            round == 2 && gameMode.roundsCount >= 3 -> (activeCount / 4).coerceAtLeast(1)
            else -> 1
        }

        phase = MatchPhase.COUNTDOWN
        countdownTimer = 3.2f
        lastCountdownInt = 4
        simTime = 0f
        raceElapsed = 0f
        qualifiedCounter = 0
        survivalTimer = 42f
        cameraYaw = 0f
        cameraPitch = 0.40f
        bannerMessage = if (course.isSurvivalArena) "SURVIVE ${survivalTimer.toInt()}s!" else "ROUND $round • TOP $qualifyQuota QUALIFY!"
        bannerTimer = 2.8f
        activeEmoteLabel = ""
        accumulator = 0f

        soundEngine?.finalRoundBoost = (round >= gameMode.roundsCount && gameMode.roundsCount > 1) || gameMode == GameMode.SURVIVAL
        soundEngine?.finishClimaxActive = false
        if (round >= gameMode.roundsCount && gameMode.roundsCount > 1) {
            soundEngine?.playFinalRoundStinger()
        } else {
            soundEngine?.playMatchIntro()
        }

        val rng = Random(map.seed + round * 37)
        val chars = GameCatalog.allCharacters
        val botNames = GameCatalog.botNames.shuffled(rng)

        for (i in 0 until activeCount) {
            val r = racers[i]
            val col = i % 8
            val row = i / 8
            val spawnX = (col - 3.5f) * 1.65f
            val spawnZ = if (course.isSurvivalArena) (row - 1.5f) * 2.2f else 4.5f - row * 2.1f
            r.isPlayer = (i == 0)
            r.name = if (i == 0) playerName else botNames[(i - 1) % botNames.size]
            r.character = if (i == 0) playerCharacter else chars[(i * 7 + round) % chars.size]
            r.team = if (gameMode == GameMode.TEAM_RACE) {
                if (i % 2 == 0) TeamSide.BLUE else TeamSide.PINK
            } else TeamSide.NONE

            r.x = spawnX
            r.y = 1.6f
            r.z = spawnZ
            r.vx = 0f
            r.vy = 0f
            r.vz = 0f
            r.yaw = 0f
            r.grounded = true
            r.coyoteTimer = 0f
            r.jumpBufferTimer = 0f
            r.diveTimer = 0f
            r.diveCooldown = 0f
            r.stunTimer = 0f
            r.emoteTimer = 0f
            r.runPhase = rng.nextFloat() * 6.28f
            r.checkpointX = spawnX
            r.checkpointY = 2.0f
            r.checkpointZ = spawnZ
            r.qualified = false
            r.eliminated = false
            r.finishRank = 0
            r.finishTimeSec = 0f
            r.survivalTimeSec = 0f
            r.aiSeed = rng.nextFloat() * 100f
            r.aiTargetX = (rng.nextFloat() - 0.5f) * 5f
            r.aiSpeedMult = 0.84f + rng.nextFloat() * 0.25f
        }

        updateSnapshot()
    }

    fun requestJump() {
        if (phase != MatchPhase.RACING) return
        val p = racers[0]
        if (!p.eliminated && !p.qualified) {
            p.jumpBufferTimer = 0.14f
        }
    }

    fun requestDive() {
        if (phase != MatchPhase.RACING) return
        val p = racers[0]
        if (!p.eliminated && !p.qualified && p.diveCooldown <= 0f && p.stunTimer <= 0f) {
            p.diveTimer = 0.34f
            p.diveCooldown = 0.85f
            val fwdX = -sin(p.yaw)
            val fwdZ = -cos(p.yaw)
            p.vx = fwdX * 13.5f
            p.vz = fwdZ * 13.5f
            p.vy = maxOf(p.vy, 5.2f)
            p.grounded = false
            soundEngine?.playDive()
        }
    }

    fun triggerEmote(emote: EmoteType) {
        val p = racers[0]
        p.activeEmote = emote
        p.emoteTimer = 1.6f
        activeEmoteLabel = "${emote.symbol} ${emote.label}!"
        soundEngine?.playEmote()
    }

    fun stepFrame(deltaSec: Float) {
        val clamped = deltaSec.coerceIn(0f, 0.05f)
        accumulator += clamped
        val fixedDt = 1f / 60f
        while (accumulator >= fixedDt) {
            stepPhysics(fixedDt)
            accumulator -= fixedDt
        }
        updateSnapshot()
    }

    private fun stepPhysics(dt: Float) {
        simTime += dt
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerMessage = ""
        }

        if (phase == MatchPhase.COUNTDOWN) {
            countdownTimer -= dt
            val ceilVal = kotlin.math.ceil(countdownTimer).toInt().coerceIn(0, 3)
            if (ceilVal != lastCountdownInt && ceilVal in 1..3) {
                lastCountdownInt = ceilVal
                soundEngine?.playCountdown(ceilVal)
            }
            if (countdownTimer <= 0f) {
                phase = MatchPhase.RACING
                soundEngine?.playCountdown(0)
                bannerMessage = "GO! RUSH TO THE FINISH!"
                bannerTimer = 1.6f
            }
            return
        }

        if (phase == MatchPhase.ROUND_END) {
            for (i in 0 until activeCount) {
                val r = racers[i]
                if (r.qualified || (!r.eliminated && course.isSurvivalArena)) {
                    r.runPhase += dt * 7f
                    r.yaw += dt * 2.4f
                }
            }
            return
        }

        raceElapsed += dt
        if (course.isSurvivalArena) {
            survivalTimer = (survivalTimer - dt).coerceAtLeast(0f)
        }

        val currentHazardY = if (course.map.hasRisingHazard) {
            course.hazardBaseY + (raceElapsed * 0.14f).coerceAtMost(4.2f)
        } else {
            course.hazardBaseY
        }

        // Step every racer
        for (i in 0 until activeCount) {
            val r = racers[i]
            if (r.eliminated) continue
            if (r.qualified) {
                r.runPhase += dt * 7.5f
                r.yaw += dt * 2.6f
                continue
            }

            if (r.emoteTimer > 0f) {
                r.emoteTimer -= dt
                if (r.emoteTimer <= 0f && r.isPlayer) activeEmoteLabel = ""
            }
            if (r.diveCooldown > 0f) r.diveCooldown -= dt
            if (r.diveTimer > 0f) r.diveTimer -= dt
            if (r.stunTimer > 0f) r.stunTimer -= dt
            if (r.jumpBufferTimer > 0f) r.jumpBufferTimer -= dt
            if (r.grounded) r.coyoteTimer = 0.12f else r.coyoteTimer -= dt

            // Compute desired horizontal movement vector
            var moveX = 0f
            var moveZ = 0f
            if (r.stunTimer <= 0f && r.diveTimer <= 0f) {
                if (r.isPlayer) {
                    val jx = joyX
                    val jy = joyY
                    val mag = hypot(jx, jy)
                    if (mag > 0.08f) {
                        val cy = cos(cameraYaw)
                        val sy = sin(cameraYaw)
                        // Joystick up (jy < 0) moves forward (-Z in camera space)
                        val rightX = cy
                        val rightZ = -sy
                        val fwdX = -sy
                        val fwdZ = -cy
                        moveX = rightX * jx + fwdX * (-jy)
                        moveZ = rightZ * jx + fwdZ * (-jy)
                        val norm = hypot(moveX, moveZ).coerceAtLeast(0.001f)
                        val clampedMag = mag.coerceAtMost(1f)
                        moveX = (moveX / norm) * clampedMag
                        moveZ = (moveZ / norm) * clampedMag
                    }
                } else {
                    computeAiInput(r, dt, currentHazardY)
                    moveX = r.vx
                    moveZ = r.vz
                    // AI uses separate steering target stored temporarily
                }
            }

            // Apply AI or Player acceleration
            val maxSpeed = if (r.isPlayer) 9.4f else 8.9f * r.aiSpeedMult
            if (r.isPlayer && r.stunTimer <= 0f && r.diveTimer <= 0f) {
                val grip = if (course.map.slipperyFactor > 0f && r.grounded) {
                    (1f - course.map.slipperyFactor) * 14f + 2.5f
                } else if (r.grounded) 14f else 7.5f
                val targetVx = moveX * maxSpeed
                val targetVz = moveZ * maxSpeed
                r.vx += (targetVx - r.vx) * (grip * dt).coerceAtMost(1f)
                r.vz += (targetVz - r.vz) * (grip * dt).coerceAtMost(1f)
                if (hypot(moveX, moveZ) > 0.1f) {
                    r.yaw = atan2(-moveX, -moveZ)
                }
            } else if (!r.isPlayer && r.stunTimer <= 0f && r.diveTimer <= 0f) {
                val speed = hypot(r.vx, r.vz)
                if (speed > 0.2f) {
                    r.yaw = atan2(-r.vx, -r.vz)
                }
            }

            // Jump check (coyote + buffer)
            if (r.jumpBufferTimer > 0f && r.coyoteTimer > 0f && r.stunTimer <= 0f) {
                r.vy = if (course.map.id == "space_jump") 11.4f else 10.2f
                r.grounded = false
                r.coyoteTimer = 0f
                r.jumpBufferTimer = 0f
                if (r.isPlayer) soundEngine?.playJump()
            }

            // Gravity
            val gravity = if (course.map.id == "space_jump") 21.5f else 26.5f
            r.vy -= gravity * dt

            // Integrate position
            r.x += r.vx * dt
            r.y += r.vy * dt
            r.z += r.vz * dt

            val horizSpeed = hypot(r.vx, r.vz)
            if (r.grounded && horizSpeed > 0.4f) {
                r.runPhase += dt * horizSpeed * 1.45f
                if (r.isPlayer && horizSpeed > 1.8f) {
                    if (course.map.slipperyFactor > 0.35f) {
                        soundEngine?.playSlide()
                    } else {
                        soundEngine?.playFootstep()
                    }
                }
            }

            // Platform collisions
            resolvePlatforms(r, dt)

            // Obstacle collisions
            resolveObstacles(r)

            // Fall / Hazard Check
            if (r.y < currentHazardY) {
                if (course.isSurvivalArena) {
                    r.eliminated = true
                    r.survivalTimeSec = raceElapsed
                    if (r.isPlayer) {
                        soundEngine?.playFall()
                        onHapticBump()
                        bannerMessage = "ELIMINATED!"
                        bannerTimer = 2.5f
                    }
                } else {
                    // Respawn at last checkpoint
                    r.x = r.checkpointX + ((r.index % 5) - 2) * 0.9f
                    r.y = r.checkpointY + 1.5f
                    r.z = r.checkpointZ
                    r.vx = 0f
                    r.vy = 0f
                    r.vz = 0f
                    r.stunTimer = 0.25f
                    if (r.isPlayer) {
                        soundEngine?.playFall()
                        onHapticBump()
                        bannerMessage = "RESPAWNING AT CHECKPOINT!"
                        bannerTimer = 1.4f
                    }
                }
            }

            // Finish Line Check
            if (!course.isSurvivalArena && r.z <= course.finishZ && !r.qualified) {
                r.qualified = true
                qualifiedCounter++
                r.finishRank = qualifiedCounter
                r.finishTimeSec = raceElapsed
                if (r.isPlayer) {
                    if (mode == GameMode.OFFLINE_PRACTICE || roundNumber >= mode.roundsCount) {
                        soundEngine?.playVictory()
                    } else {
                        soundEngine?.playQualify()
                    }
                    bannerMessage = "QUALIFIED! RANK #$qualifiedCounter"
                    bannerTimer = 3.0f
                }
            }
        }

        // Racer-vs-racer soft cartoon bumps
        resolveRacerBumps()

        // Check round end conditions
        checkRoundCompletion()
    }

    private fun computeAiInput(r: RacerState, dt: Float, hazardY: Float) {
        if (course.isSurvivalArena) {
            // Stay near center while dodging sweepers
            val angle = simTime * 0.45f + r.aiSeed
            val desiredX = cos(angle) * 4.5f
            val desiredZ = sin(angle) * 4.5f
            val dx = desiredX - r.x
            val dz = desiredZ - r.z
            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
            val spd = 6.2f * r.aiSpeedMult
            r.vx += ((dx / dist) * spd - r.vx) * (6f * dt).coerceAtMost(1f)
            r.vz += ((dz / dist) * spd - r.vz) * (6f * dt).coerceAtMost(1f)

            // Jump over sweepers
            for (obs in course.obstacles) {
                if (obs.kind == ObstacleKind.SWEEPER_BAR) {
                    val d = hypot(r.x - obs.anchorX, r.z - obs.anchorZ)
                    if (d < obs.armLength && r.grounded && sin(simTime * obs.speed + obs.phaseOffset).let { abs(it) > 0.7f }) {
                        if ((r.index + (simTime * 10).toInt()) % 17 == 0) {
                            r.jumpBufferTimer = 0.1f
                        }
                    }
                }
            }
            return
        }

        // Race course AI: steer toward nearest ahead platform center
        var lookTargetX = 0f
        var foundPlatformAhead: PlatformPiece? = null
        var bestDist = Float.MAX_VALUE
        for (p in course.platforms) {
            if (p.baseZ <= r.z + 1f && p.baseZ >= r.z - 16f) {
                val d = abs(p.baseZ - (r.z - 6f)) + abs(p.currentX(simTime) - r.x) * 0.4f
                if (d < bestDist) {
                    bestDist = d
                    foundPlatformAhead = p
                }
            }
        }
        if (foundPlatformAhead != null) {
            val wobble = sin(simTime * 1.4f + r.aiSeed) * (foundPlatformAhead.width * 0.24f)
            lookTargetX = foundPlatformAhead.currentX(simTime) + wobble
        }

        val dx = lookTargetX - r.x
        val steerX = (dx * 0.8f).coerceIn(-1f, 1f)
        val spd = 8.4f * r.aiSpeedMult
        r.vx += (steerX * spd - r.vx) * (7f * dt).coerceAtMost(1f)
        r.vz += (-spd - r.vz) * (7f * dt).coerceAtMost(1f)

        // Jump when approaching gap or obstacle
        if (r.grounded) {
            var hasFloorAhead = false
            val probeZ = r.z - 1.6f
            for (p in course.platforms) {
                val px = p.currentX(simTime)
                if (abs(r.x - px) <= p.width * 0.5f && abs(probeZ - p.baseZ) <= p.length * 0.5f) {
                    hasFloorAhead = true
                    break
                }
            }
            if (!hasFloorAhead) {
                r.jumpBufferTimer = 0.12f
            } else {
                for (obs in course.obstacles) {
                    if (abs(obs.anchorZ - (r.z - 2.2f)) < 1.3f && obs.kind == ObstacleKind.SWEEPER_BAR) {
                        r.jumpBufferTimer = 0.12f
                        break
                    }
                }
            }
        }
    }

    private fun resolvePlatforms(r: RacerState, dt: Float) {
        val racerRadius = 0.48f
        val prevGrounded = r.grounded
        var landedOnAny = false

        for (p in course.platforms) {
            val px = p.currentX(simTime)
            val halfW = p.width * 0.5f + racerRadius * 0.6f
            val halfL = p.length * 0.5f + racerRadius * 0.6f
            val topY = p.baseY + p.height * 0.5f
            val bottomY = p.baseY - p.height * 0.5f

            val withinXZ = if (p.kind == PlatformKind.ROTATING_DISC) {
                hypot(r.x - px, r.z - p.baseZ) <= (p.width * 0.5f + racerRadius * 0.5f)
            } else {
                abs(r.x - px) <= halfW && abs(r.z - p.baseZ) <= halfL
            }

            if (withinXZ && r.vy <= 0.5f && r.y >= topY - 0.85f && r.y <= topY + 0.65f) {
                val justLanded = !prevGrounded && r.vy < -2.2f
                r.y = topY
                r.vy = 0f
                r.grounded = true
                landedOnAny = true
                if (justLanded && r.isPlayer) {
                    soundEngine?.playLand()
                }

                // Carry by moving platform
                if (p.kind == PlatformKind.MOVING_X) {
                    val velX = cos(simTime * p.moveSpeed + p.phaseOffset) * p.moveRange * p.moveSpeed
                    r.x += velX * dt
                } else if (p.kind == PlatformKind.ROTATING_DISC) {
                    val rx = r.x - px
                    val rz = r.z - p.baseZ
                    val ang = p.spinSpeed * dt
                    val ca = cos(ang)
                    val sa = sin(ang)
                    r.x = px + rx * ca - rz * sa
                    r.z = p.baseZ + rx * sa + rz * ca
                }

                // Special tiles
                when (p.kind) {
                    PlatformKind.BOOST -> {
                        r.vz = minOf(r.vz, -15.5f)
                    }
                    PlatformKind.BOUNCE -> {
                        r.vy = 14.5f
                        r.grounded = false
                        if (r.isPlayer) soundEngine?.playBounce()
                    }
                    PlatformKind.CHECKPOINT -> {
                        if (p.baseZ < r.checkpointZ) {
                            r.checkpointX = px
                            r.checkpointY = topY + 0.8f
                            r.checkpointZ = p.baseZ
                            if (r.isPlayer) soundEngine?.playCheckpoint()
                        }
                    }
                    PlatformKind.ICE -> {
                        r.vz -= 1.2f * dt
                    }
                    else -> {}
                }
                break
            } else if (withinXZ && r.y < topY && r.y > bottomY - 0.5f && !prevGrounded) {
                // Side nudge out
            }
        }
        if (!landedOnAny) {
            r.grounded = false
        }
    }

    private fun resolveObstacles(r: RacerState) {
        val racerRadius = 0.50f
        for (obs in course.obstacles) {
            when (obs.kind) {
                ObstacleKind.SWEEPER_BAR -> {
                    if (abs(r.y - obs.anchorY) > 1.15f) continue
                    val angle = simTime * obs.speed + obs.phaseOffset
                    val dirX = cos(angle)
                    val dirZ = sin(angle)
                    val relX = r.x - obs.anchorX
                    val relZ = r.z - obs.anchorZ
                    val proj = (relX * dirX + relZ * dirZ).coerceIn(-obs.armLength, obs.armLength)
                    val closestX = obs.anchorX + dirX * proj
                    val closestZ = obs.anchorZ + dirZ * proj
                    val dx = r.x - closestX
                    val dz = r.z - closestZ
                    val dist = hypot(dx, dz)
                    val hitDist = obs.radius + racerRadius
                    if (dist < hitDist) {
                        val tangentX = -dirZ * proj * obs.speed
                        val tangentZ = dirX * proj * obs.speed
                        val nx = if (dist > 0.01f) dx / dist else -dirZ
                        val nz = if (dist > 0.01f) dz / dist else dirX
                        r.x = closestX + nx * (hitDist + 0.1f)
                        r.z = closestZ + nz * (hitDist + 0.1f)
                        r.vx = tangentX * 0.7f + nx * 8.5f
                        r.vz = tangentZ * 0.7f + nz * 8.5f
                        r.vy = maxOf(r.vy, 5.2f)
                        r.grounded = false
                        r.stunTimer = 0.35f
                        if (r.isPlayer) {
                            soundEngine?.playBump()
                            onHapticBump()
                        }
                    }
                }
                ObstacleKind.PENDULUM_HAMMER -> {
                    val swing = sin(simTime * obs.speed + obs.phaseOffset) * 1.1f
                    val hx = obs.anchorX + sin(swing) * obs.armLength
                    val hy = obs.anchorY - cos(swing) * obs.armLength
                    val hz = obs.anchorZ
                    val dx = r.x - hx
                    val dy = (r.y + 0.6f) - hy
                    val dz = r.z - hz
                    val dist = sqrt(dx * dx + dy * dy + dz * dz)
                    val hitDist = obs.radius + racerRadius
                    if (dist < hitDist) {
                        val nx = if (dist > 0.01f) dx / dist else 1f
                        val nz = if (dist > 0.01f) dz / dist else 0f
                        r.vx = nx * 12f
                        r.vz = nz * 12f + 4f
                        r.vy = 6.5f
                        r.grounded = false
                        r.stunTimer = 0.45f
                        if (r.isPlayer) {
                            soundEngine?.playBump()
                            onHapticBump()
                        }
                    }
                }
                ObstacleKind.SLIDING_WALL -> {
                    val wx = obs.anchorX + sin(simTime * obs.speed + obs.phaseOffset) * obs.armLength
                    val dx = r.x - wx
                    val dz = r.z - obs.anchorZ
                    if (abs(r.y - obs.anchorY) < 1.3f && abs(dx) < obs.radius + racerRadius && abs(dz) < 0.9f + racerRadius) {
                        val pushSign = if (dx >= 0f) 1f else -1f
                        r.x = wx + pushSign * (obs.radius + racerRadius + 0.1f)
                        r.vx = pushSign * 9.5f
                        r.vz += 3.5f
                        r.vy = 4.2f
                        r.stunTimer = 0.28f
                        if (r.isPlayer) {
                            soundEngine?.playBump()
                            onHapticBump()
                        }
                    }
                }
                ObstacleKind.BOUNCE_PILLAR -> {
                    if (abs(r.y - obs.anchorY) > 1.6f) continue
                    val dx = r.x - obs.anchorX
                    val dz = r.z - obs.anchorZ
                    val dist = hypot(dx, dz)
                    val hitDist = obs.radius + racerRadius
                    if (dist < hitDist) {
                        val nx = if (dist > 0.01f) dx / dist else 1f
                        val nz = if (dist > 0.01f) dz / dist else 0f
                        r.x = obs.anchorX + nx * (hitDist + 0.1f)
                        r.z = obs.anchorZ + nz * (hitDist + 0.1f)
                        r.vx = nx * 12.5f
                        r.vz = nz * 12.5f
                        r.vy = 5.8f
                        r.grounded = false
                        if (r.isPlayer) {
                            soundEngine?.playBounce()
                            onHapticBump()
                        }
                    }
                }
            }
        }
    }

    private fun resolveRacerBumps() {
        val minDist = 0.88f
        for (i in 0 until activeCount) {
            val a = racers[i]
            if (a.eliminated || a.qualified) continue
            for (j in i + 1 until activeCount) {
                val b = racers[j]
                if (b.eliminated || b.qualified) continue
                if (abs(a.y - b.y) > 1.0f) continue
                val dx = b.x - a.x
                val dz = b.z - a.z
                val distSq = dx * dx + dz * dz
                if (distSq in 0.0001f..(minDist * minDist)) {
                    val dist = sqrt(distSq)
                    val overlap = (minDist - dist) * 0.5f
                    val nx = dx / dist
                    val nz = dz / dist
                    a.x -= nx * overlap
                    a.z -= nz * overlap
                    b.x += nx * overlap
                    b.z += nz * overlap
                    val impulse = if (a.diveTimer > 0f || b.diveTimer > 0f) 4.5f else 1.2f
                    a.vx -= nx * impulse
                    a.vz -= nz * impulse
                    b.vx += nx * impulse
                    b.vz += nz * impulse
                }
            }
        }
    }

    private fun checkRoundCompletion() {
        if (course.isSurvivalArena) {
            var alive = 0
            for (i in 0 until activeCount) {
                if (!racers[i].eliminated) alive++
            }
            if (survivalTimer <= 0f || alive <= qualifyQuota || racers[0].eliminated) {
                phase = MatchPhase.ROUND_END
                val playerAlive = !racers[0].eliminated
                racers[0].qualified = playerAlive
                if (playerAlive) soundEngine?.playVictory()
                bannerMessage = if (playerAlive) "SURVIVED! VICTORY!" else "KNOCKED OUT!"
            }
            return
        }

        val playerDone = racers[0].qualified || racers[0].eliminated
        if (qualifiedCounter >= qualifyQuota || (mode == GameMode.OFFLINE_PRACTICE && playerDone) || raceElapsed > 75f) {
            if (!racers[0].qualified && qualifiedCounter >= qualifyQuota) {
                racers[0].eliminated = true
            }
            phase = MatchPhase.ROUND_END
            if (!racers[0].qualified) {
                bannerMessage = "ROUND OVER • ELIMINATED!"
            }
        }
    }

    private fun updateSnapshot() {
        val player = racers[0]
        var alive = 0
        var playerRank = 1
        var bluePts = 0
        var pinkPts = 0

        for (i in 0 until activeCount) {
            val r = racers[i]
            if (!r.eliminated) alive++
            if (i > 0) {
                if (course.isSurvivalArena) {
                    if (!r.eliminated && player.eliminated) playerRank++
                } else {
                    if (r.qualified && !player.qualified) {
                        playerRank++
                    } else if (r.qualified && player.qualified && r.finishRank < player.finishRank) {
                        playerRank++
                    } else if (!r.qualified && !player.qualified && r.z < player.z) {
                        playerRank++
                    }
                }
            }
            if (mode == GameMode.TEAM_RACE && r.qualified) {
                val pts = (activeCount - r.finishRank + 1).coerceAtLeast(1)
                if (r.team == TeamSide.BLUE) bluePts += pts else if (r.team == TeamSide.PINK) pinkPts += pts
            }
        }

        val totalCourseLen = abs(course.finishZ).coerceAtLeast(1f)
        val progress = if (course.isSurvivalArena) {
            (1f - survivalTimer / 42f).coerceIn(0f, 1f)
        } else {
            ((-player.z) / totalCourseLen).coerceIn(0f, 1f)
        }
        soundEngine?.finishClimaxActive = (phase == MatchPhase.RACING && progress >= 0.72f)

        val roundEnded = phase == MatchPhase.ROUND_END
        val wonMatch = roundEnded && (
            (player.qualified && roundNumber >= mode.roundsCount) ||
                (mode == GameMode.TEAM_RACE && ((player.team == TeamSide.BLUE && bluePts >= pinkPts) || (player.team == TeamSide.PINK && pinkPts >= bluePts)))
            )

        hudSnapshot = RaceHudSnapshot(
            phase = phase,
            countdownValue = kotlin.math.ceil(countdownTimer).toInt().coerceIn(0, 3),
            roundNumber = roundNumber,
            totalRounds = mode.roundsCount,
            elapsedSec = raceElapsed,
            aliveCount = alive,
            totalPlayers = activeCount,
            qualifiedCount = qualifiedCounter,
            qualifyQuota = qualifyQuota,
            playerRank = playerRank,
            playerQualified = player.qualified,
            playerEliminated = player.eliminated,
            progressFraction = progress,
            blueScore = bluePts,
            pinkScore = pinkPts,
            playerTeam = player.team,
            bannerText = bannerMessage,
            activeEmoteText = activeEmoteLabel,
            isSurvival = course.isSurvivalArena,
            survivalRemainingSec = survivalTimer,
            roundFinished = roundEnded,
            playerWonMatch = wonMatch
        )
    }
}
