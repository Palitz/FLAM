package com.example.realtimeedgedetection // Ensure this matches your package

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class MyGLRenderer : GLSurfaceView.Renderer {

    // --- Shader Code ---
    // A simple vertex shader that passes through texture coordinates.
    private val vertexShaderCode =
        "attribute vec4 vPosition;" +
        "attribute vec2 vTexCoord;" +
        "varying vec2 TexCoord;" +
        "void main() {" +
        "  gl_Position = vPosition;" +
        "  TexCoord = vTexCoord;" +
        "}"

    // A simple fragment shader that samples the texture.
    private val fragmentShaderCode =
        "precision mediump float;" +
        "uniform sampler2D uTexture;" +
        "varying vec2 TexCoord;" +
        "void main() {" +
        "  gl_FragColor = texture2D(uTexture, TexCoord);" +
        "}"

    // --- Geometry ---
    // A simple square (two triangles) that fills the screen.
    private val squareCoords = floatArrayOf(
        -1.0f,  1.0f, // top left
        -1.0f, -1.0f, // bottom left
         1.0f, -1.0f, // bottom right
         1.0f,  1.0f  // top right
    )
    private val drawOrder = shortArrayOf(0, 1, 2, 0, 2, 3) // Order to draw vertices

    // Texture coordinates to map the image onto the square.
    // NOTE: The Y-axis is flipped because camera data and OpenGL have different coordinate origins.
    private val textureCoords = floatArrayOf(
        0.0f, 0.0f, // top left
        0.0f, 1.0f, // bottom left
        1.0f, 1.0f, // bottom right
        1.0f, 0.0f  // top right
    )

    private lateinit var vertexBuffer: FloatBuffer
    private lateinit var textureCoordBuffer: FloatBuffer
    private var program: Int = 0
    private val textureId = IntArray(1)

    // --- Frame Data ---
    // These are marked 'volatile' because they are written by the camera thread
    // and read by the GL thread.
    @Volatile
    private var frameData: ByteBuffer? = null
    @Volatile
    private var frameWidth: Int = 0
    @Volatile
    private var frameHeight: Int = 0


    // Public method to be called from MainActivity to update the frame
    fun updateFrame(data: ByteArray, width: Int, height: Int) {
        // Allocate a direct ByteBuffer and copy the data into it
        this.frameData = ByteBuffer.allocateDirect(data.size).apply {
            put(data)
            position(0)
        }
        this.frameWidth = width
        this.frameHeight = height
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f)

        // Initialize vertex byte buffer for shape coordinates
        vertexBuffer = ByteBuffer.allocateDirect(squareCoords.size * 4).run {
            order(ByteOrder.nativeOrder())
            asFloatBuffer().apply {
                put(squareCoords)
                position(0)
            }
        }

        textureCoordBuffer = ByteBuffer.allocateDirect(textureCoords.size * 4).run {
            order(ByteOrder.nativeOrder())
            asFloatBuffer().apply {
                put(textureCoords)
                position(0)
            }
        }

        // --- Compile Shaders and Link Program ---
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertexShader)
            GLES20.glAttachShader(it, fragmentShader)
            GLES20.glLinkProgram(it)
        }

        // --- Create Texture ---
        GLES20.glGenTextures(1, textureId, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Check if we have a new frame to upload
        val localFrameData = frameData
        if (localFrameData != null && frameWidth > 0 && frameHeight > 0) {
            // Upload the frame data to the texture
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId[0])
            GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                frameWidth, frameHeight, 0, GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE, localFrameData
            )
            frameData = null // Mark as consumed
        }

        // --- Get shader handles ---
        val positionHandle = GLES20.glGetAttribLocation(program, "vPosition")
        val texCoordHandle = GLES20.glGetAttribLocation(program, "vTexCoord")
        val textureHandle = GLES20.glGetUniformLocation(program, "uTexture")

        // --- Pass data to shaders and draw ---
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        GLES20.glEnableVertexAttribArray(texCoordHandle)
        GLES20.glVertexAttribPointer(texCoordHandle, 2, GLES20.GL_FLOAT, false, 0, textureCoordBuffer)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId[0])
        GLES20.glUniform1i(textureHandle, 0)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, 4) // Draw the square

        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(texCoordHandle)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }
}