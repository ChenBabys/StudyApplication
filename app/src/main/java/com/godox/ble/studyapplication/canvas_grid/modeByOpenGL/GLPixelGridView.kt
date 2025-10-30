package com.godox.ble.studyapplication.canvas_grid.modeByOpenGL

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.util.AttributeSet
import android.view.MotionEvent
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Author: ChenBabys
 * Date: 2025/10/30
 * Description: 用openGl实现，性能要更优
 * 要注意：OpenGL 的坐标系和 Android 的触摸坐标系是相反的。需要修正坐标转换
 *      OpenGL坐标系：原点在屏幕左下角，x轴向右，y轴向上。
 *      Android触摸坐标系：原点在屏幕左上角，x轴向右，y轴向下。
 *
 * 可行了的方案，可用，是完整的
 */
class GLPixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : GLSurfaceView(context, attrs), GLSurfaceView.Renderer, CommonViewImpl {

    private var rows = 12
    private var cols = 12

    // 网格线相关
    private var showBorder = true
    private var borderColor = floatArrayOf(0.8f, 0.8f, 0.8f, 1.0f) // 网格线颜色 (RGBA)
    private var borderWidth = 0.02f // 网格线宽度

    //主要数据
    private var pixelColors = IntArray(rows * cols) { Color.WHITE }
    private var textureId = 0
    private var needsTextureUpdate = true
    private var isInitialized = false

    private var currentColor = Color.BLACK
    private var isErasing = false
    private var isDrawingEnabled = false
    private var isDrawing = false
    private var pixelChangeListener: OnPixelChangeListener? = null

    // 坐标转换相关
    private var viewportWidth = 0
    private var viewportHeight = 0
    private var viewAspectRatio = 1f
    private var textureAspectRatio = 1f

    // 视口大小uniform
    // private var viewportSizeHandle = 0

    // OpenGL 着色器程序
    private val vertexShaderCode = """
        attribute vec4 vPosition;
        attribute vec2 aTexCoord;
        varying vec2 vTexCoord;
        void main() {
            gl_Position = vPosition;
            vTexCoord = aTexCoord;
        }
    """.trimIndent()

    // 没有网格线的简单着色器
//    private val fragmentShaderCode = """
//        precision mediump float;
//        varying vec2 vTexCoord;
//        uniform sampler2D uTexture;
//        void main() {
//            gl_FragColor = texture2D(uTexture, vTexCoord);
//        }
//    """.trimIndent()


    // 修复重复绘制问题的片段着色器 - 内部格子只绘制左边线，视图边沿才有右边线
//    private val fragmentShaderCode = """
//        precision mediump float;
//        varying vec2 vTexCoord;
//        uniform sampler2D uTexture;
//        uniform bool uShowBorder;
//        uniform vec4 uBorderColor;
//        uniform float uBorderWidth;
//        uniform float uRows;
//        uniform float uCols;
//
//        void main() {
//            // 获取纹理颜色
//            vec4 pixelColor = texture2D(uTexture, vTexCoord);
//
//            if (!uShowBorder) {
//                gl_FragColor = pixelColor;
//                return;
//            }
//
//            // 计算当前片段在网格中的位置
//            vec2 gridPos = vTexCoord * vec2(uCols, uRows);
//            vec2 cellPos = fract(gridPos);  // 当前格子内的相对位置 [0,1)
//            vec2 cellIndex = floor(gridPos); // 当前格子索引
//            float colIndex = cellIndex.x;
//            float rowIndex = cellIndex.y;
//
//            float bw = uBorderWidth;
//            bool isBorder = false;
//
//            // ===== 垂直边线：只在最右边缘绘制右边线，其他所有格子只靠左边线分割 =====
//            if (cellPos.x < bw) {
//                // 所有格子都画左边线（包含左外框）
//                isBorder = true;
//            } else if (colIndex >= uCols - 1.0 && cellPos.x > 1.0 - bw) {
//                // 只有最后一列才画右边线（右外框）
//                isBorder = true;
//            }
//
//            // ===== 水平边线：只在最下边缘绘制下边线，其他只靠上边线分割 =====
//            if (cellPos.y < bw) {
//                // 所有格子都画上边线（包含上外框）
//                isBorder = true;
//            } else if (rowIndex >= uRows - 1.0 && cellPos.y > 1.0 - bw) {
//                // 只有最后一行才画下边线（下外框）
//                isBorder = true;
//            }
//
//            if (isBorder) {
//                // 智能混合：避免在白色或亮色区域让边线太突兀
//                if (pixelColor.r > 0.2 || pixelColor.g > 0.2 || pixelColor.b > 0.2) {
//                    gl_FragColor = mix(pixelColor, uBorderColor, 0.3); // 轻微叠加
//                } else {
//                    gl_FragColor = uBorderColor; // 黑/透明区域直接使用边线色
//                }
//            } else {
//                gl_FragColor = pixelColor;
//            }
//        }
//    """.trimIndent()


    private val fragmentShaderCode = """
        precision mediump float;
        varying vec2 vTexCoord;
        uniform sampler2D uTexture;
        uniform bool uShowBorder;
        uniform vec4 uBorderColor;
        uniform float uBorderWidth;
        uniform float uRows;
        uniform float uCols;

        void main() {
            vec4 pixelColor = texture2D(uTexture, vTexCoord);

            if (!uShowBorder) {
                gl_FragColor = pixelColor;
                return;
            }

            // 归一化网格坐标
            vec2 gridPos = vTexCoord * vec2(uCols, uRows);
            vec2 cellPos = fract(gridPos);      // [0,1)
            vec2 cellIndex = floor(gridPos);    // 当前格子索引
            float colIndex = cellIndex.x;
            float rowIndex = cellIndex.y;

            float bw = uBorderWidth;
            bool isBorder = false;

            // ========================
            // ✅ 垂直方向：仅当是第一列时画左外边线
            //             其他列靠「右边线」机制分割（即当前格子是否处于右侧边缘）
            // ========================
            if (colIndex == 0.0 && cellPos.x < bw) {
                // 只有最左边一列才画左外边线
                isBorder = true;
            } else if (cellPos.x > 1.0 - bw) {
                // 每个格子画自己右边的分割线（除了最后一列，其实是内部分割）
                // 注意：最后一列也会触发这个条件，但它右边没格子 → 就成了右外边框
                isBorder = true;
            }

            // ========================
            // ✅ 水平方向：仅当是第一行时画上外边线
            //             其他行靠「下边线」机制分割
            // ========================
            if (rowIndex == 0.0 && cellPos.y < bw) {
                // 只有最上面一行才画上外边线
                isBorder = true;
            } else if (cellPos.y > 1.0 - bw) {
                // 每个格子画自己下方的分割线（最后一行自动成为下外框）
                isBorder = true;
            }

            if (isBorder) {
                // 避免在图像内容已有颜色的地方太突兀
                if (pixelColor.r > 0.2 || pixelColor.g > 0.2 || pixelColor.b > 0.2) {
                    gl_FragColor = mix(pixelColor, uBorderColor, 0.3);
                } else {
                    gl_FragColor = uBorderColor;
                }
            } else {
                gl_FragColor = pixelColor;
            }
        }
    """.trimIndent()



    // 其他参数
    private var program = 0
    private var positionHandle = 0
    private var texCoordHandle = 0
    private var textureHandle = 0

    // 网格线相关的uniform位置
    private var showBorderHandle = 0
    private var borderColorHandle = 0
    private var borderWidthHandle = 0
    private var rowsHandle = 0
    private var colsHandle = 0

    // 顶点数据
    private val squareCoords = floatArrayOf(
        -1.0f, 1.0f, 0.0f,   // 左上
        -1.0f, -1.0f, 0.0f,   // 左下
        1.0f, -1.0f, 0.0f,   // 右下
        1.0f, 1.0f, 0.0f    // 右上
    )

    /**
     * 原始的坐标样式，
     * 但是因为如下：
     * OpenGL坐标系：原点在屏幕左下角，x轴向右，y轴向上。
     * Android触摸坐标系：原点在屏幕左上角，x轴向右，y轴向下。
     *
     * 所以修改适配安卓
     */
    // private val texCoords = floatArrayOf(
    //     0.0f, 0.0f,  // 左下
    //     0.0f, 1.0f,  // 左上
    //     1.0f, 1.0f,  // 右上
    //     1.0f, 0.0f   // 右下
    // )
    /**
     * 改为y轴向下
     */
    private val texCoords = floatArrayOf(
        0.0f, 1.0f,  // 左下 (注意：OpenGL纹理坐标Y轴向下)
        0.0f, 0.0f,  // 左上
        1.0f, 0.0f,  // 右上
        1.0f, 1.0f   // 右下
    )

    private val drawOrder = shortArrayOf(0, 1, 2, 0, 2, 3)

    private val vertexBuffer: FloatBuffer
    private val texCoordBuffer: FloatBuffer
    private val drawListBuffer: ShortBuffer

    init {
        setEGLContextClientVersion(2)
        setRenderer(this)
        renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY // 仅当有变化时渲染

        // 初始化缓冲区
        vertexBuffer = ByteBuffer.allocateDirect(squareCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(squareCoords)
                position(0)
            }

        texCoordBuffer = ByteBuffer.allocateDirect(texCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(texCoords)
                position(0)
            }

        drawListBuffer = ByteBuffer.allocateDirect(drawOrder.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply {
                put(drawOrder)
                position(0)
            }

        isClickable = true
        isFocusable = true

        // 计算宽高比
        textureAspectRatio = cols.toFloat() / rows.toFloat()
    }

    /**
     * 注意是javax.microedition.khronos.egl.EGLConfig而非android.opengl.EGLConfig
     */
    override fun onSurfaceCreated(gl: GL10, config: EGLConfig) {
        GLES20.glClearColor(1.0f, 1.0f, 1.0f, 1.0f)

        // 创建着色器程序
        program = createProgram(vertexShaderCode, fragmentShaderCode)

        // 获取属性位置
        positionHandle = GLES20.glGetAttribLocation(program, "vPosition")
        texCoordHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        textureHandle = GLES20.glGetUniformLocation(program, "uTexture")

        // 获取网格线相关的uniform位置
        showBorderHandle = GLES20.glGetUniformLocation(program, "uShowBorder")
        borderColorHandle = GLES20.glGetUniformLocation(program, "uBorderColor")
        borderWidthHandle = GLES20.glGetUniformLocation(program, "uBorderWidth")
        rowsHandle = GLES20.glGetUniformLocation(program, "uRows")
        colsHandle = GLES20.glGetUniformLocation(program, "uCols")
        // viewportSizeHandle = GLES20.glGetUniformLocation(program, "uViewportSize")

        // 创建纹理
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        textureId = textures[0]

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        // 这俩是额外补的，非必要
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        isInitialized = true
        updateTexture()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width
        viewportHeight = height
        viewAspectRatio = width.toFloat() / height.toFloat()
        // 设置视口，确保内容正确显示
        GLES20.glViewport(0, 0, width, height)
        updateTexture() // 这句也是补的
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        if (needsTextureUpdate && isInitialized) {
            updateTexture()
            needsTextureUpdate = false
        }

        GLES20.glUseProgram(program)

        // 设置网格线参数（若不需要网格线可以都不要）
        GLES20.glUniform1i(showBorderHandle, if (showBorder) 1 else 0)
        GLES20.glUniform4f(borderColorHandle, borderColor[0], borderColor[1], borderColor[2], borderColor[3])
        GLES20.glUniform1f(borderWidthHandle, borderWidth)
        GLES20.glUniform1f(rowsHandle, rows.toFloat())
        GLES20.glUniform1f(colsHandle, cols.toFloat())
        // GLES20.glUniform2f(viewportSizeHandle, viewportWidth.toFloat(), viewportHeight.toFloat())

        // 设置顶点数据
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        // 设置纹理坐标
        GLES20.glEnableVertexAttribArray(texCoordHandle)
        GLES20.glVertexAttribPointer(texCoordHandle, 2, GLES20.GL_FLOAT, false, 0, texCoordBuffer)

        // 绑定纹理
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(textureHandle, 0)

        // 绘制
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, drawOrder.size, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)

        // 禁用顶点数组
        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(texCoordHandle)
    }

    private fun updateTexture() {
        if (!isInitialized) return

        // 将像素数据转换为Bitmap
        val bitmap = Bitmap.createBitmap(cols, rows, Bitmap.Config.ARGB_8888)
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    bitmap.setPixel(j, i, pixelColors[index])
                }
            }
        }

        // 上传纹理到GPU
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()
    }

    private fun createProgram(vertexShaderCode: String, fragmentShaderCode: String): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)

        return program
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, shaderCode)
        GLES20.glCompileShader(shader)
        return shader
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isDrawingEnabled) {
            return super.onTouchEvent(event)
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                isDrawing = true
                handleTouch(event.x, event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (isDrawing) {
                    handleTouch(event.x, event.y)
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDrawing = false
                savePixelState()
                return true
            }
        }
        return super.onTouchEvent(event)
    }


    /**
     * 坐标转换
     * OpenGL坐标系: (0,0)在左下角，Y轴向上
     * Android触摸坐标系: (0,0)在左上角，Y轴向下
     *
     * 修复坐标转换问题 - 核心修复
     * 坐标系说明：
     * - OpenGL: (0,0)在左下角，Y轴向上
     * - Android触摸: (0,0)在左上角，Y轴向下
     * - 纹理坐标: (0,0)在左下角，Y轴向上
     *
     */
    private fun handleTouch(x: Float, y: Float) {
        if (viewportWidth == 0 || viewportHeight == 0) {
            return
        }

        // 将触摸坐标转换为OpenGL纹理坐标
        val normalizedX = x / viewportWidth
        val normalizedY = 1.0f - (y / viewportHeight) // 反转Y轴

        // 转换为像素坐标
        val col = (normalizedX * cols).toInt()
        val row = (normalizedY * rows).toInt()

        val viewport = IntArray(4)
        GLES20.glGetIntegerv(GLES20.GL_VIEWPORT, viewport, 0)

        updatePixel(row, col)
    }

    /**
     * 更新像素颜色
     */
    private fun updatePixel(row: Int, col: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            val newColor = if (isErasing) Color.WHITE else currentColor

            if (pixelColors[index] != newColor) {
                pixelColors[index] = newColor
                pixelChangeListener?.onPixelChanged(row, col, newColor)
                needsTextureUpdate = true
                requestRender() // 请求重绘
            }
        }
    }

    /**
     * 更新行与列
     */
    fun setRowAndCols(rows: Int, cols: Int) {
        if (this.rows == rows && this.cols == cols) {
            return
        }

        val oldColors = getPixelColors()
        this.rows = rows
        this.cols = cols

        //  重要，要更新数组的固定大小
        pixelColors = IntArray(rows * cols) { Color.WHITE }

        val minRows = minOf(rows, oldColors.size)
        for (i in 0 until minRows) {
            val minCols = minOf(cols, oldColors[i].size)
            for (j in 0 until minCols) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    val colorArray = oldColors[i][j]
                    pixelColors[index] = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                }
            }
        }

        // 更新宽高比
        textureAspectRatio = cols.toFloat() / rows.toFloat()

        needsTextureUpdate = true
        requestRender()
    }

    fun setTouchDrawEnable(enabled: Boolean) {
        isDrawingEnabled = enabled
    }

    fun setDrawingColor(color: Int) {
        currentColor = color
        isErasing = false
    }

    /**
     *
     */
    fun setErasing(erasing: Boolean) {
        isErasing = erasing
    }

    /**
     * 是否展示网格线
     */
    fun showBorders(show: Boolean) {
        if (showBorder != show) {
            showBorder = show
            requestRender() // 触发重绘以更新网格线状态
        }
    }

    /**
     * 设置网格线颜色
     */
    fun setBorderColor(color: Int) {
        borderColor = floatArrayOf(
            Color.red(color) / 255f,
            Color.green(color) / 255f,
            Color.blue(color) / 255f,
            Color.alpha(color) / 255f
        )
        if (showBorder) {
            requestRender()
        }
    }

    /**
     * 设置网格线宽度
     * @param width 网格线宽度，范围 0.0 - 0.1，建议 0.005 - 0.02
     */
    fun setBorderWidth(width: Float) {
        borderWidth = width.coerceIn(0.001f, 0.1f)
        if (showBorder) {
            requestRender()
        }
    }

    /**
     * 设置网格线颜色（RGB分量）
     */
    fun setBorderColor(r: Float, g: Float, b: Float, a: Float = 1.0f) {
        borderColor = floatArrayOf(r, g, b, a)
        if (showBorder) {
            requestRender()
        }
    }

    /**
     * 获取当前网格线状态
     */
    fun getBorderState(): BorderState {
        return BorderState(
            isVisible = showBorder,
            color = borderColor,
            width = borderWidth
        )
    }

    override fun getPixelColors(): Array<Array<IntArray>> {
        val colors = Array(rows) { i ->
            Array(cols) { j ->
                val index = i * cols + j
                val color = if (index < pixelColors.size) pixelColors[index] else Color.WHITE
                intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
            }
        }
        return colors
    }

    override fun setPixelColors(colors: Array<Array<IntArray>>) {
        for (i in 0 until minOf(rows, colors.size)) {
            for (j in 0 until minOf(cols, colors[i].size)) {
                val index = i * cols + j
                if (index < pixelColors.size) {
                    val colorArray = colors[i][j]
                    if (colorArray.size == 3) {
                        pixelColors[index] = Color.rgb(colorArray[0], colorArray[1], colorArray[2])
                    }
                }
            }
        }
        needsTextureUpdate = true
        requestRender()
    }

    override fun clearPixelGrid() {
        savePixelState()
        pixelColors.fill(Color.WHITE)
        needsTextureUpdate = true
        requestRender()
    }

    fun getIsErasing(): Boolean {
        return isErasing
    }

    override fun savePixelState() {
        pixelChangeListener?.onSavePixelState()
    }

    fun setOnPixelChangeListener(listener: OnPixelChangeListener) {
        pixelChangeListener = listener
    }

    /**
     * 用于反馈网格线状态的bean
     */
    data class BorderState(
        val isVisible: Boolean,
        val color: FloatArray,
        val width: Float
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as BorderState

            if (isVisible != other.isVisible) return false
            if (!color.contentEquals(other.color)) return false
            if (width != other.width) return false

            return true
        }

        override fun hashCode(): Int {
            var result = isVisible.hashCode()
            result = 31 * result + color.contentHashCode()
            result = 31 * result + width.hashCode()
            return result
        }
    }

}