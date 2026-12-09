package com.example.game3d

import android.opengl.GLES20

/**
 * OpenGL ES 2.0 lit 3D shader program with directional sun light, hemisphere fill,
 * and specular rim highlights for vibrant cartoon toy visuals.
 */
class ShaderProgram {

    val programId: Int
    val aPosition: Int
    val aNormal: Int
    val uMvpMatrix: Int
    val uModelMatrix: Int
    val uColor: Int
    val uLightDir: Int
    val uEmissive: Int

    init {
        val vertexShaderCode = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            uniform float uEmissive;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            void main() {
                vec3 n = normalize(vNormal);
                vec3 l = normalize(uLightDir);
                float diff = max(dot(n, l), 0.0);
                float hemi = 0.5 + 0.5 * n.y;
                vec3 ambient = mix(vec3(0.32, 0.30, 0.46), vec3(0.62, 0.66f, 0.78f), hemi);
                vec3 lit = uColor.rgb * (ambient * 0.68 + diff * 0.68 + uEmissive);
                float rim = pow(1.0 - max(dot(n, vec3(0.0, 0.35, 0.94)), 0.0), 3.0) * 0.14;
                lit += vec3(rim);
                gl_FragColor = vec4(clamp(lit, 0.0, 1.0), uColor.a);
            }
        """.trimIndent()

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        programId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
        uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uColor = GLES20.glGetUniformLocation(programId, "uColor")
        uLightDir = GLES20.glGetUniformLocation(programId, "uLightDir")
        uEmissive = GLES20.glGetUniformLocation(programId, "uEmissive")
    }

    private fun compileShader(type: Int, code: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, code)
            GLES20.glCompileShader(shader)
        }
    }
}

class SkyShaderProgram {
    val programId: Int
    val aPosition: Int
    val uTopColor: Int
    val uBottomColor: Int

    init {
        val vsCode = """
            attribute vec2 aPosition;
            varying float vY;
            void main() {
                vY = aPosition.y * 0.5 + 0.5;
                gl_Position = vec4(aPosition, 0.999, 1.0);
            }
        """.trimIndent()
        val fsCode = """
            precision mediump float;
            uniform vec3 uTopColor;
            uniform vec3 uBottomColor;
            varying float vY;
            void main() {
                vec3 col = mix(uBottomColor, uTopColor, smoothstep(0.05, 0.95, vY));
                gl_FragColor = vec4(col, 1.0);
            }
        """.trimIndent()
        val vs = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also {
            GLES20.glShaderSource(it, vsCode)
            GLES20.glCompileShader(it)
        }
        val fs = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also {
            GLES20.glShaderSource(it, fsCode)
            GLES20.glCompileShader(it)
        }
        programId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
        uTopColor = GLES20.glGetUniformLocation(programId, "uTopColor")
        uBottomColor = GLES20.glGetUniformLocation(programId, "uBottomColor")
    }
}
