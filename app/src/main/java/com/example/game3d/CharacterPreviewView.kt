package com.example.game3d

import android.graphics.PixelFormat
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.CharacterDefinition
import com.example.model.HeadgearType
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

class CharacterPreviewRenderer : GLSurfaceView.Renderer {

    @Volatile
    var character: CharacterDefinition? = null

    @Volatile
    var userYawOffset: Float = 0.35f

    private lateinit var shader: ShaderProgram
    private lateinit var cube: MeshBuffer
    private lateinit var cylinder: MeshBuffer
    private lateinit var sphere: MeshBuffer
    private lateinit var cone: MeshBuffer

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val baseMatrix = FloatArray(16)
    private val childMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private var startNs = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        shader = ShaderProgram()
        cube = MeshPrimitives.createUnitCube()
        cylinder = MeshPrimitives.createCylinder(16)
        sphere = MeshPrimitives.createSphere(10, 14)
        cone = MeshPrimitives.createCone(14)
        startNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projMatrix, 0, 38f, ratio, 0.5f, 30f)
        Matrix.setLookAtM(viewMatrix, 0, 0f, 0.85f, -4.3f, 0f, 0.2f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val ch = character ?: return
        val t = (System.nanoTime() - startNs) / 1_000_000_000f

        GLES20.glUseProgram(shader.programId)
        GLES20.glUniform3f(shader.uLightDir, 0.4f, 0.8f, -0.6f)

        val bob = kotlin.math.abs(sin(t * 3.2f)) * 0.14f
        Matrix.setIdentityM(baseMatrix, 0)
        Matrix.translateM(baseMatrix, 0, 0f, bob, 0f)
        Matrix.rotateM(baseMatrix, 0, Math.toDegrees(userYawOffset.toDouble()).toFloat() + sin(t * 1.1f) * 18f, 0f, 1f, 0f)

        val br = ch.bodyRgb[0]; val bg = ch.bodyRgb[1]; val bb = ch.bodyRgb[2]
        val ar = ch.accentRgb[0]; val ag = ch.accentRgb[1]; val ab = ch.accentRgb[2]

        // Pedestal disc
        drawPart(cylinder, 0f, -0.92f, 0f, 1.55f, 0.16f, 1.55f, 0f, 0.25f, 0.22f, 0.58f, 0.2f)
        // Torso
        drawPart(sphere, 0f, 0.06f, 0f, 0.90f, 1.12f, 0.82f, 0f, br, bg, bb, 0.1f)
        drawPart(sphere, 0f, 0.0f, -0.15f, 0.60f, 0.70f, 0.60f, 0f, ar, ag, ab, 0.12f)
        // Head
        drawPart(sphere, 0f, 0.68f, 0f, 0.72f, 0.68f, 0.70f, 0f, br, bg, bb, 0.12f)
        // Visor
        drawPart(cube, 0f, 0.70f, -0.32f, 0.46f, 0.18f, 0.14f, 0f, ch.visorRgb[0], ch.visorRgb[1], ch.visorRgb[2], 0.22f)

        when (ch.headgear) {
            HeadgearType.CROWN -> drawPart(cylinder, 0f, 1.05f, 0f, 0.42f, 0.20f, 0.42f, 0f, 1f, 0.82f, 0.1f, 0.38f)
            HeadgearType.HORNS -> {
                drawPart(cone, -0.24f, 1.05f, 0f, 0.18f, 0.30f, 0.18f, 0f, ar, ag, ab, 0.22f)
                drawPart(cone, 0.24f, 1.05f, 0f, 0.18f, 0.30f, 0.18f, 0f, ar, ag, ab, 0.22f)
            }
            HeadgearType.EARS -> {
                drawPart(sphere, -0.24f, 1.08f, 0f, 0.20f, 0.38f, 0.15f, 0f, ar, ag, ab, 0.15f)
                drawPart(sphere, 0.24f, 1.08f, 0f, 0.20f, 0.38f, 0.15f, 0f, ar, ag, ab, 0.15f)
            }
            HeadgearType.HALO -> drawPart(cylinder, 0f, 1.18f, 0f, 0.52f, 0.06f, 0.52f, 0f, 1f, 0.92f, 0.3f, 0.55f)
            HeadgearType.ANTENNA -> {
                drawPart(cylinder, 0f, 1.05f, 0f, 0.06f, 0.28f, 0.06f, 0f, ar, ag, ab, 0.2f)
                drawPart(sphere, 0f, 1.22f, 0f, 0.18f, 0.18f, 0.18f, 0f, 0f, 1f, 0.9f, 0.5f)
            }
            else -> drawPart(sphere, 0f, 0.96f, 0.02f, 0.58f, 0.22f, 0.55f, 0f, ar, ag, ab, 0.15f)
        }

        val wave = sin(t * 4.5f) * 28f
        drawPart(cylinder, -0.52f, 0.08f, 0f, 0.22f, 0.52f, 0.22f, wave, br, bg, bb, 0.08f)
        drawPart(cylinder, 0.52f, 0.08f, 0f, 0.22f, 0.52f, 0.22f, -wave, br, bg, bb, 0.08f)
        drawPart(cylinder, -0.22f, -0.62f, 0f, 0.24f, 0.48f, 0.26f, -wave * 0.5f, ar, ag, ab, 0.1f)
        drawPart(cylinder, 0.22f, -0.62f, 0f, 0.24f, 0.48f, 0.26f, wave * 0.5f, ar, ag, ab, 0.1f)
    }

    private fun drawPart(
        mesh: MeshBuffer,
        ox: Float, oy: Float, oz: Float,
        sx: Float, sy: Float, sz: Float,
        rotX: Float,
        r: Float, g: Float, b: Float,
        emissive: Float
    ) {
        System.arraycopy(baseMatrix, 0, childMatrix, 0, 16)
        Matrix.translateM(childMatrix, 0, ox, oy, oz)
        if (rotX != 0f) Matrix.rotateM(childMatrix, 0, rotX, 1f, 0f, 0f)
        Matrix.scaleM(childMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, childMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, childMatrix, 0)
        GLES20.glUniform4f(shader.uColor, r, g, b, 1f)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        mesh.draw(shader.aPosition, shader.aNormal)
    }
}

@Composable
fun CharacterPreviewView(
    character: CharacterDefinition,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember { CharacterPreviewRenderer() }
    renderer.character = character

    val glView = remember(context, renderer) {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            holder.setFormat(PixelFormat.TRANSLUCENT)
            setZOrderOnTop(true)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    DisposableEffect(glView) {
        glView.onResume()
        onDispose { glView.onPause() }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                renderer.userYawOffset += dragAmount.x * 0.012f
            }
        }
    )
}
