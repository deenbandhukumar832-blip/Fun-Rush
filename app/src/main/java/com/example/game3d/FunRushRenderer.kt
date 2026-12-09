package com.example.game3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.HeadgearType
import com.example.model.GraphicsQuality
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class FunRushRenderer(
    private val engine: RaceEngine,
    private val onHudTick: (RaceHudSnapshot) -> Unit
) : GLSurfaceView.Renderer {

    @Volatile
    var graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM

    private lateinit var shader: ShaderProgram
    private lateinit var skyShader: SkyShaderProgram
    private lateinit var skyQuad: FloatBuffer
    private lateinit var cube: MeshBuffer
    private lateinit var cylinder: MeshBuffer
    private lateinit var sphere: MeshBuffer
    private lateinit var cone: MeshBuffer

    // Pre-allocated matrices for zero GC pressure during 60fps rendering
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val childMatrix = FloatArray(16)

    private var lastTimeNs = 0L
    private var camX = 0f
    private var camY = 7f
    private var camZ = 10f
    private var hudTickCounter = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        shader = ShaderProgram()
        skyShader = SkyShaderProgram()
        skyQuad = MeshPrimitives.createSkyQuad()
        cube = MeshPrimitives.createUnitCube()
        cylinder = MeshPrimitives.createCylinder(14)
        sphere = MeshPrimitives.createSphere(8, 12)
        cone = MeshPrimitives.createCone(12)
        lastTimeNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projMatrix, 0, 56f, ratio, 0.4f, 220f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastTimeNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastTimeNs = now

        engine.stepFrame(dt)
        hudTickCounter++
        if (hudTickCounter % 2 == 0) {
            onHudTick(engine.hudSnapshot)
        }

        val course = engine.course
        val map = course.map
        val simTime = engine.simTime

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // 1. Draw gradient sky background
        drawSky(map.skyTopRgb, map.skyBottomRgb)

        // 2. Update smooth 3rd-person follow camera around player racer
        val player = engine.racers[0]
        val camDist = if (course.isSurvivalArena) 14.5f else 11.2f
        val yaw = engine.cameraYaw
        val pitch = engine.cameraPitch
        val desiredX = player.x + sin(yaw) * cos(pitch) * camDist
        val desiredY = player.y + 2.4f + sin(pitch) * camDist
        val desiredZ = player.z + cos(yaw) * cos(pitch) * camDist

        val lerp = (dt * 8.5f).coerceAtMost(1f)
        camX += (desiredX - camX) * lerp
        camY += (desiredY - camY) * lerp
        camZ += (desiredZ - camZ) * lerp

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            player.x, player.y + 1.1f, player.z - 1.8f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // 3. Activate lit 3D shader
        GLES20.glUseProgram(shader.programId)
        GLES20.glUniform3f(shader.uLightDir, 0.45f, 0.85f, 0.35f)

        // 4. Draw Hazard Floor below course
        val hazardY = if (map.hasRisingHazard) {
            course.hazardBaseY + (engine.raceElapsed * 0.14f).coerceAtMost(4.2f)
        } else {
            course.hazardBaseY
        }
        drawBox(
            x = 0f, y = hazardY - 0.5f, z = if (course.isSurvivalArena) 0f else course.finishZ * 0.5f,
            sx = 160f, sy = 0.6f, sz = 280f, rotY = 0f,
            r = map.hazardRgb[0], g = map.hazardRgb[1], b = map.hazardRgb[2], a = 0.92f, emissive = 0.25f
        )

        // 5. Draw Course Platforms
        for (p in course.platforms) {
            val px = p.currentX(simTime)
            val rotY = if (p.kind == PlatformKind.ROTATING_DISC) Math.toDegrees((simTime * p.spinSpeed).toDouble()).toFloat() else 0f
            if (p.kind == PlatformKind.ROTATING_DISC) {
                drawCylinder(px, p.baseY, p.baseZ, p.width, p.height, p.length, rotY, p.rgb[0], p.rgb[1], p.rgb[2], 1f, 0.05f)
                // Decorative ring accent
                drawCylinder(px, p.baseY + p.height * 0.52f, p.baseZ, p.width * 0.72f, 0.08f, p.length * 0.72f, rotY, map.accentRgb[0], map.accentRgb[1], map.accentRgb[2], 1f, 0.1f)
            } else {
                drawBox(px, p.baseY, p.baseZ, p.width, p.height, p.length, 0f, p.rgb[0], p.rgb[1], p.rgb[2], 1f, 0.04f)
                // Side trim rails for crisp visual depth
                drawBox(px - p.width * 0.48f, p.baseY + p.height * 0.52f, p.baseZ, 0.25f, 0.18f, p.length, 0f, map.accentRgb[0], map.accentRgb[1], map.accentRgb[2], 1f, 0.12f)
                drawBox(px + p.width * 0.48f, p.baseY + p.height * 0.52f, p.baseZ, 0.25f, 0.18f, p.length, 0f, map.accentRgb[0], map.accentRgb[1], map.accentRgb[2], 1f, 0.12f)

                when (p.kind) {
                    PlatformKind.BOOST -> {
                        for (k in -1..1) {
                            drawBox(px, p.baseY + p.height * 0.54f, p.baseZ + k * 2.8f, p.width * 0.55f, 0.08f, 1.0f, 0f, 0.0f, 1.0f, 0.85f, 1f, 0.35f)
                        }
                    }
                    PlatformKind.BOUNCE -> {
                        drawCylinder(px, p.baseY + p.height * 0.55f, p.baseZ, 3.6f, 0.26f, 3.6f, 0f, 1.0f, 0.28f, 0.62f, 1f, 0.3f)
                        drawCylinder(px, p.baseY + p.height * 0.68f, p.baseZ, 2.0f, 0.18f, 2.0f, 0f, 1.0f, 0.90f, 0.20f, 1f, 0.35f)
                    }
                    PlatformKind.CHECKPOINT -> {
                        drawBox(px - p.width * 0.42f, p.baseY + 2.4f, p.baseZ, 0.35f, 4.0f, 0.35f, 0f, 1f, 0.85f, 0.1f, 1f, 0.2f)
                        drawBox(px + p.width * 0.42f, p.baseY + 2.4f, p.baseZ, 0.35f, 4.0f, 0.35f, 0f, 1f, 0.85f, 0.1f, 1f, 0.2f)
                        drawBox(px, p.baseY + 4.2f, p.baseZ, p.width * 0.88f, 0.55f, 0.45f, 0f, 0.1f, 0.92f, 0.65f, 1f, 0.3f)
                    }
                    PlatformKind.FINISH -> {
                        val fz = course.finishZ
                        drawBox(px - 6.8f, p.baseY + 3.2f, fz, 0.6f, 6.0f, 0.6f, 0f, 1.0f, 0.78f, 0.1f, 1f, 0.2f)
                        drawBox(px + 6.8f, p.baseY + 3.2f, fz, 0.6f, 6.0f, 0.6f, 0f, 1.0f, 0.78f, 0.1f, 1f, 0.2f)
                        // Checkered top banner
                        for (c in 0 until 8) {
                            val isDark = c % 2 == 0
                            val cx = px - 5.95f + c * 1.7f
                            drawBox(cx, p.baseY + 5.9f, fz, 1.7f, 0.9f, 0.7f, 0f, if (isDark) 0.12f else 0.98f, if (isDark) 0.12f else 0.98f, if (isDark) 0.16f else 0.98f, 1f, 0.25f)
                        }
                        // Checkered floor strip
                        for (c in 0 until 10) {
                            val isDark = c % 2 == 0
                            drawBox(px - 6.75f + c * 1.5f, p.baseY + p.height * 0.53f, fz, 1.5f, 0.06f, 1.8f, 0f, if (isDark) 0.1f else 1f, if (isDark) 0.1f else 1f, if (isDark) 0.14f else 1f, 1f, 0.15f)
                        }
                    }
                    else -> {}
                }
            }
        }

        // 6. Draw Animated Obstacles
        for (obs in course.obstacles) {
            when (obs.kind) {
                ObstacleKind.SWEEPER_BAR -> {
                    val deg = Math.toDegrees((simTime * obs.speed + obs.phaseOffset).toDouble()).toFloat()
                    drawCylinder(obs.anchorX, obs.anchorY, obs.anchorZ, 1.3f, 1.6f, 1.3f, 0f, 0.95f, 0.95f, 1f, 1f, 0.1f)
                    drawBox(obs.anchorX, obs.anchorY, obs.anchorZ, obs.armLength * 2f, obs.radius * 1.5f, obs.radius * 1.5f, -deg, obs.rgb[0], obs.rgb[1], obs.rgb[2], 1f, 0.22f)
                }
                ObstacleKind.PENDULUM_HAMMER -> {
                    val swing = sin(simTime * obs.speed + obs.phaseOffset) * 1.1f
                    val hx = obs.anchorX + sin(swing) * obs.armLength
                    val hy = obs.anchorY - cos(swing) * obs.armLength
                    // Pivot crossbar
                    drawBox(obs.anchorX, obs.anchorY, obs.anchorZ, 1.2f, 0.6f, 1.2f, 0f, 0.9f, 0.9f, 0.95f, 1f, 0.1f)
                    // Rod
                    drawTiltedRod(obs.anchorX, obs.anchorY, obs.anchorZ, Math.toDegrees(swing.toDouble()).toFloat(), obs.armLength)
                    // Hammer head
                    drawSphere(hx, hy, obs.anchorZ, obs.radius * 2.1f, obs.rgb[0], obs.rgb[1], obs.rgb[2], 0.22f)
                }
                ObstacleKind.SLIDING_WALL -> {
                    val wx = obs.anchorX + sin(simTime * obs.speed + obs.phaseOffset) * obs.armLength
                    drawBox(wx, obs.anchorY, obs.anchorZ, obs.radius * 2f, 2.2f, 1.5f, 0f, obs.rgb[0], obs.rgb[1], obs.rgb[2], 1f, 0.18f)
                }
                ObstacleKind.BOUNCE_PILLAR -> {
                    val pulse = 1f + 0.08f * sin(simTime * 5f + obs.id)
                    drawCylinder(obs.anchorX, obs.anchorY, obs.anchorZ, obs.radius * 2f * pulse, 2.2f, obs.radius * 2f * pulse, 0f, obs.rgb[0], obs.rgb[1], obs.rgb[2], 1f, 0.30f)
                }
            }
        }

        // 7. Draw Racers (LOD by graphics quality)
        val maxVisible = (graphicsQuality.maxRenderedBots + 1).coerceAtMost(engine.activeCount)
        val showShadows = graphicsQuality.shadowsEnabled
        for (i in 0 until maxVisible) {
            val r = engine.racers[i]
            if (r.eliminated) continue
            drawRacer3D(r, simTime, showShadows)
        }
    }

    private fun drawSky(topRgb: FloatArray, bottomRgb: FloatArray) {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glUseProgram(skyShader.programId)
        GLES20.glUniform3f(skyShader.uTopColor, topRgb[0], topRgb[1], topRgb[2])
        GLES20.glUniform3f(skyShader.uBottomColor, bottomRgb[0], bottomRgb[1], bottomRgb[2])
        skyQuad.position(0)
        GLES20.glEnableVertexAttribArray(skyShader.aPosition)
        GLES20.glVertexAttribPointer(skyShader.aPosition, 2, GLES20.GL_FLOAT, false, 0, skyQuad)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun drawRacer3D(r: RacerState, simTime: Float, showShadow: Boolean) {
        val ch = r.character
        val yawDeg = Math.toDegrees(r.yaw.toDouble()).toFloat()

        // Projected soft shadow disc
        if (showShadow) {
            drawCylinder(r.x, r.y + 0.03f, r.z, 0.95f, 0.02f, 0.95f, 0f, 0.08f, 0.08f, 0.14f, 0.42f, 0f)
        }

        // Base character transform
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, r.x, r.y + 0.85f, r.z)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)

        // Dive or Stun or Emote pose
        if (r.diveTimer > 0f) {
            Matrix.rotateM(modelMatrix, 0, -72f, 1f, 0f, 0f)
        } else if (r.stunTimer > 0f) {
            Matrix.rotateM(modelMatrix, 0, simTime * 720f, 0f, 1f, 0f)
            Matrix.rotateM(modelMatrix, 0, 25f, 0f, 0f, 1f)
        } else if (r.emoteTimer > 0f) {
            Matrix.translateM(modelMatrix, 0, 0f, kotlin.math.abs(sin(simTime * 8f)) * 0.45f, 0f)
            Matrix.rotateM(modelMatrix, 0, simTime * 360f, 0f, 1f, 0f)
        } else if (r.qualified) {
            Matrix.translateM(modelMatrix, 0, 0f, kotlin.math.abs(sin(simTime * 7f)) * 0.35f, 0f)
        }

        val bodyR = ch.bodyRgb[0]
        val bodyG = ch.bodyRgb[1]
        val bodyB = ch.bodyRgb[2]
        val accR = ch.accentRgb[0]
        val accG = ch.accentRgb[1]
        val accB = ch.accentRgb[2]

        // Torso bean
        drawChild(sphere, 0f, 0.08f, 0f, 0.82f, 1.05f, 0.74f, 0f, bodyR, bodyG, bodyB, 0.08f)
        // Belly stripe
        drawChild(sphere, 0f, 0.02f, -0.14f, 0.54f, 0.65f, 0.54f, 0f, accR, accG, accB, 0.1f)
        // Head
        drawChild(sphere, 0f, 0.62f, 0f, 0.66f, 0.62f, 0.64f, 0f, bodyR, bodyG, bodyB, 0.1f)
        // Eyes/Visor facing -Z (forward)
        drawChild(cube, 0f, 0.64f, -0.29f, 0.42f, 0.16f, 0.12f, 0f, ch.visorRgb[0], ch.visorRgb[1], ch.visorRgb[2], 0.18f)

        // Headgear
        when (ch.headgear) {
            HeadgearType.CROWN -> {
                drawChild(cylinder, 0f, 0.96f, 0f, 0.38f, 0.18f, 0.38f, 0f, 1.0f, 0.82f, 0.10f, 0.35f)
            }
            HeadgearType.HORNS -> {
                drawChild(cone, -0.22f, 0.95f, 0f, 0.16f, 0.28f, 0.16f, 0f, accR, accG, accB, 0.2f)
                drawChild(cone, 0.22f, 0.95f, 0f, 0.16f, 0.28f, 0.16f, 0f, accR, accG, accB, 0.2f)
            }
            HeadgearType.EARS -> {
                drawChild(sphere, -0.22f, 0.98f, 0f, 0.18f, 0.36f, 0.14f, 0f, accR, accG, accB, 0.15f)
                drawChild(sphere, 0.22f, 0.98f, 0f, 0.18f, 0.36f, 0.14f, 0f, accR, accG, accB, 0.15f)
            }
            HeadgearType.HALO -> {
                drawChild(cylinder, 0f, 1.08f, 0f, 0.48f, 0.06f, 0.48f, 0f, 1.0f, 0.92f, 0.30f, 0.55f)
            }
            HeadgearType.ANTENNA -> {
                drawChild(cylinder, 0f, 0.96f, 0f, 0.06f, 0.26f, 0.06f, 0f, accR, accG, accB, 0.2f)
                drawChild(sphere, 0f, 1.12f, 0f, 0.16f, 0.16f, 0.16f, 0f, 0.0f, 1.0f, 0.9f, 0.5f)
            }
            else -> {
                drawChild(sphere, 0f, 0.88f, 0.02f, 0.52f, 0.20f, 0.50f, 0f, accR, accG, accB, 0.15f)
            }
        }

        // Animated arms & legs
        val swing = sin(r.runPhase) * 38f
        drawChild(cylinder, -0.48f, 0.08f, 0f, 0.20f, 0.48f, 0.20f, swing, bodyR, bodyG, bodyB, 0.06f)
        drawChild(cylinder, 0.48f, 0.08f, 0f, 0.20f, 0.48f, 0.20f, -swing, bodyR, bodyG, bodyB, 0.06f)
        drawChild(cylinder, -0.20f, -0.58f, 0f, 0.22f, 0.46f, 0.24f, -swing * 1.15f, accR, accG, accB, 0.08f)
        drawChild(cylinder, 0.20f, -0.58f, 0f, 0.22f, 0.46f, 0.24f, swing * 1.15f, accR, accG, accB, 0.08f)

        // Team badge or Player beacon above head
        if (r.isPlayer) {
            val bob = sin(simTime * 5f) * 0.12f
            drawChild(cone, 0f, 1.48f + bob, 0f, 0.34f, 0.36f, 0.34f, 180f, 1.0f, 0.88f, 0.08f, 0.6f)
        } else if (r.team != TeamSide.NONE) {
            val tr = if (r.team == TeamSide.BLUE) 0.1f else 1.0f
            val tg = if (r.team == TeamSide.BLUE) 0.65f else 0.25f
            val tb = if (r.team == TeamSide.BLUE) 1.0f else 0.65f
            drawChild(sphere, 0f, 1.32f, 0f, 0.22f, 0.22f, 0.22f, 0f, tr, tg, tb, 0.45f)
        }
    }

    private fun drawChild(
        mesh: MeshBuffer,
        ox: Float, oy: Float, oz: Float,
        sx: Float, sy: Float, sz: Float,
        rotX: Float,
        r: Float, g: Float, b: Float,
        emissive: Float
    ) {
        Matrix.setIdentityM(childMatrix, 0)
        System.arraycopy(modelMatrix, 0, childMatrix, 0, 16)
        Matrix.translateM(childMatrix, 0, ox, oy, oz)
        if (rotX != 0f) {
            if (rotX == 180f) {
                Matrix.rotateM(childMatrix, 0, 180f, 1f, 0f, 0f)
            } else {
                Matrix.rotateM(childMatrix, 0, rotX, 1f, 0f, 0f)
            }
        }
        Matrix.scaleM(childMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, childMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, childMatrix, 0)
        GLES20.glUniform4f(shader.uColor, r, g, b, 1f)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        mesh.draw(shader.aPosition, shader.aNormal)
    }

    private fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        rotY: Float,
        r: Float, g: Float, b: Float, a: Float, emissive: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotY != 0f) Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(shader.uColor, r, g, b, a)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        cube.draw(shader.aPosition, shader.aNormal)
    }

    private fun drawCylinder(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        rotY: Float,
        r: Float, g: Float, b: Float, a: Float, emissive: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotY != 0f) Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(shader.uColor, r, g, b, a)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        cylinder.draw(shader.aPosition, shader.aNormal)
    }

    private fun drawSphere(x: Float, y: Float, z: Float, diameter: Float, r: Float, g: Float, b: Float, emissive: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, diameter, diameter, diameter)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(shader.uColor, r, g, b, 1f)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        sphere.draw(shader.aPosition, shader.aNormal)
    }

    private fun drawTiltedRod(ax: Float, ay: Float, az: Float, swingDeg: Float, length: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, ax, ay, az)
        Matrix.rotateM(modelMatrix, 0, swingDeg, 0f, 0f, 1f)
        Matrix.translateM(modelMatrix, 0, 0f, -length * 0.5f, 0f)
        Matrix.scaleM(modelMatrix, 0, 0.22f, length, 0.22f)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(shader.uColor, 0.85f, 0.88f, 0.94f, 1f)
        GLES20.glUniform1f(shader.uEmissive, 0.1f)
        cylinder.draw(shader.aPosition, shader.aNormal)
    }
}
