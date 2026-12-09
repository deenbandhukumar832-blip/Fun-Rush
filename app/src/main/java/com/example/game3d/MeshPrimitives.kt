package com.example.game3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MeshBuffer(verticesWithNormals: FloatArray) {
    val vertexCount: Int = verticesWithNormals.size / 6
    private val buffer: FloatBuffer = ByteBuffer
        .allocateDirect(verticesWithNormals.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(verticesWithNormals)
            position(0)
        }

    fun draw(aPos: Int, aNorm: Int) {
        val stride = 6 * 4
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(3)
        GLES20.glEnableVertexAttribArray(aNorm)
        GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, stride, buffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }
}

object MeshPrimitives {

    fun createUnitCube(): MeshBuffer {
        val data = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f,  0.5f,  0f,  0f,  1f,
             0.5f, -0.5f,  0.5f,  0f,  0f,  1f,
             0.5f,  0.5f,  0.5f,  0f,  0f,  1f,
            -0.5f, -0.5f,  0.5f,  0f,  0f,  1f,
             0.5f,  0.5f,  0.5f,  0f,  0f,  1f,
            -0.5f,  0.5f,  0.5f,  0f,  0f,  1f,
            // Back (-Z)
             0.5f, -0.5f, -0.5f,  0f,  0f, -1f,
            -0.5f, -0.5f, -0.5f,  0f,  0f, -1f,
            -0.5f,  0.5f, -0.5f,  0f,  0f, -1f,
             0.5f, -0.5f, -0.5f,  0f,  0f, -1f,
            -0.5f,  0.5f, -0.5f,  0f,  0f, -1f,
             0.5f,  0.5f, -0.5f,  0f,  0f, -1f,
            // Top (+Y)
            -0.5f,  0.5f,  0.5f,  0f,  1f,  0f,
             0.5f,  0.5f,  0.5f,  0f,  1f,  0f,
             0.5f,  0.5f, -0.5f,  0f,  1f,  0f,
            -0.5f,  0.5f,  0.5f,  0f,  1f,  0f,
             0.5f,  0.5f, -0.5f,  0f,  1f,  0f,
            -0.5f,  0.5f, -0.5f,  0f,  1f,  0f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f,  0f, -1f,  0f,
             0.5f, -0.5f, -0.5f,  0f, -1f,  0f,
             0.5f, -0.5f,  0.5f,  0f, -1f,  0f,
            -0.5f, -0.5f, -0.5f,  0f, -1f,  0f,
             0.5f, -0.5f,  0.5f,  0f, -1f,  0f,
            -0.5f, -0.5f,  0.5f,  0f, -1f,  0f,
            // Right (+X)
             0.5f, -0.5f,  0.5f,  1f,  0f,  0f,
             0.5f, -0.5f, -0.5f,  1f,  0f,  0f,
             0.5f,  0.5f, -0.5f,  1f,  0f,  0f,
             0.5f, -0.5f,  0.5f,  1f,  0f,  0f,
             0.5f,  0.5f, -0.5f,  1f,  0f,  0f,
             0.5f,  0.5f,  0.5f,  1f,  0f,  0f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -1f,  0f,  0f,
            -0.5f, -0.5f,  0.5f, -1f,  0f,  0f,
            -0.5f,  0.5f,  0.5f, -1f,  0f,  0f,
            -0.5f, -0.5f, -0.5f, -1f,  0f,  0f,
            -0.5f,  0.5f,  0.5f, -1f,  0f,  0f,
            -0.5f,  0.5f, -0.5f, -1f,  0f,  0f
        )
        return MeshBuffer(data)
    }

    fun createCylinder(segments: Int = 14): MeshBuffer {
        val list = ArrayList<Float>(segments * 12 * 6)
        val r = 0.5f
        val h = 0.5f
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cos(a0) * r
            val z0 = sin(a0) * r
            val x1 = cos(a1) * r
            val z1 = sin(a1) * r
            val nx0 = cos(a0)
            val nz0 = sin(a0)
            val nx1 = cos(a1)
            val nz1 = sin(a1)

            // Side triangles
            addV(list, x0, -h, z0, nx0, 0f, nz0)
            addV(list, x1, -h, z1, nx1, 0f, nz1)
            addV(list, x1, h, z1, nx1, 0f, nz1)

            addV(list, x0, -h, z0, nx0, 0f, nz0)
            addV(list, x1, h, z1, nx1, 0f, nz1)
            addV(list, x0, h, z0, nx0, 0f, nz0)

            // Top cap
            addV(list, 0f, h, 0f, 0f, 1f, 0f)
            addV(list, x0, h, z0, 0f, 1f, 0f)
            addV(list, x1, h, z1, 0f, 1f, 0f)

            // Bottom cap
            addV(list, 0f, -h, 0f, 0f, -1f, 0f)
            addV(list, x1, -h, z1, 0f, -1f, 0f)
            addV(list, x0, -h, z0, 0f, -1f, 0f)
        }
        return MeshBuffer(list.toFloatArray())
    }

    fun createSphere(stacks: Int = 8, slices: Int = 12): MeshBuffer {
        val list = ArrayList<Float>(stacks * slices * 6 * 6)
        val r = 0.5f
        for (i in 0 until stacks) {
            val p0 = (PI * i / stacks - PI / 2.0).toFloat()
            val p1 = (PI * (i + 1) / stacks - PI / 2.0).toFloat()
            for (j in 0 until slices) {
                val t0 = (2.0 * PI * j / slices).toFloat()
                val t1 = (2.0 * PI * (j + 1) / slices).toFloat()

                val v00 = spherePoint(r, p0, t0)
                val v01 = spherePoint(r, p0, t1)
                val v10 = spherePoint(r, p1, t0)
                val v11 = spherePoint(r, p1, t1)

                addSphereV(list, v00)
                addSphereV(list, v10)
                addSphereV(list, v11)

                addSphereV(list, v00)
                addSphereV(list, v11)
                addSphereV(list, v01)
            }
        }
        return MeshBuffer(list.toFloatArray())
    }

    fun createCone(segments: Int = 12): MeshBuffer {
        val list = ArrayList<Float>(segments * 6 * 6)
        val r = 0.5f
        val h = 0.5f
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cos(a0) * r
            val z0 = sin(a0) * r
            val x1 = cos(a1) * r
            val z1 = sin(a1) * r

            val nx = cos((a0 + a1) * 0.5f)
            val nz = sin((a0 + a1) * 0.5f)
            addV(list, 0f, h, 0f, nx, 0.5f, nz)
            addV(list, x0, -h, z0, cos(a0), 0.35f, sin(a0))
            addV(list, x1, -h, z1, cos(a1), 0.35f, sin(a1))

            addV(list, 0f, -h, 0f, 0f, -1f, 0f)
            addV(list, x1, -h, z1, 0f, -1f, 0f)
            addV(list, x0, -h, z0, 0f, -1f, 0f)
        }
        return MeshBuffer(list.toFloatArray())
    }

    fun createSkyQuad(): FloatBuffer {
        val quad = floatArrayOf(
            -1f, -1f,
             1f, -1f,
             1f,  1f,
            -1f, -1f,
             1f,  1f,
            -1f,  1f
        )
        return ByteBuffer
            .allocateDirect(quad.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(quad)
                position(0)
            }
    }

    private fun spherePoint(r: Float, phi: Float, theta: Float): FloatArray {
        val nx = cos(phi) * cos(theta)
        val ny = sin(phi)
        val nz = cos(phi) * sin(theta)
        return floatArrayOf(nx * r, ny * r, nz * r, nx, ny, nz)
    }

    private fun addSphereV(list: MutableList<Float>, v: FloatArray) {
        for (f in v) list.add(f)
    }

    private fun addV(list: MutableList<Float>, x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) {
        list.add(x)
        list.add(y)
        list.add(z)
        list.add(nx)
        list.add(ny)
        list.add(nz)
    }
}
