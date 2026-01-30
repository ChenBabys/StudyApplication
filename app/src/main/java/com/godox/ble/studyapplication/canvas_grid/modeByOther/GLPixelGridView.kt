package com.godox.ble.studyapplication.canvas_grid.modeByOther

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.util.AttributeSet
import android.view.MotionEvent
import com.godox.ble.studyapplication.canvas_grid.impl.CommonViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.DisabledViewImpl
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.godox.ble.studyapplication.canvas_grid.util.isSameRgb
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
 *
 * 那为什么左右的绘制线条会粗于上下的呢？问题在于：我们的纹理坐标空间不是正方形的！
 *
 * 这个View的使用，最好给固定大小，最好是正方形的
 */
class GLPixelGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : GLSurfaceView(context, attrs), GLSurfaceView.Renderer, CommonViewImpl, DisabledViewImpl {
    private var rows = 10
    private var cols = 10

    // 不可用格子的相关变量，使用Set存储不可用格子的索引
    private var disabledCellIndices = mutableSetOf<Int>()

    // 网格线相关
    private var showBorder = true
    private var borderColor = floatArrayOf(0.8f, 0.8f, 0.8f, 1.0f) // 网格线颜色 (RGBA)
    private var borderWidth = 0.02f // 网格线宽度

    //主要数据
    private var currentGridBgColor = Color.WHITE
    private var pixelColors = IntArray(rows * cols) { currentGridBgColor }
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

    // GLES30的支持版
    private val vertexShaderCode = """
        #version 300 es
        in vec4 vPosition;
        in vec2 aTexCoord;
        out vec2 vTexCoord;
        void main() {
            gl_Position = vPosition;
            vTexCoord = aTexCoord;
        }
    """.trimIndent()

    /**
     *  GLES30的版本着色器
     * 版本声明：着色器开头必须使用 #version 300 es。
     * 变量限定符：
     * 用 in 替代 attribute，用于顶点着色器的输入。
     * 用 out 替代 varying，用于顶点着色器向片段着色器传递数据。
     * 用 in 替代片段着色器中的 varying 输入。
     * 纹理采样：texture2D 和 texture3D 函数统一改为 texture。
     * 片段输出：不再使用内置变量 gl_FragColor，你需要自己用 out 声明一个颜色输出变量。
     */
//    private val fragmentShaderCode = """
//        #version 300 es
//        precision mediump float;
//        in vec2 vTexCoord;
//        out vec4 fragColor;
//        uniform sampler2D uTexture;
//        uniform bool uShowBorder;
//        uniform vec4 uBorderColor;
//        uniform float uBorderWidth;
//        uniform float uRows;
//        uniform float uCols;
//
//        void main() {
//            vec4 pixelColor = texture(uTexture, vTexCoord);
//
//            // alpha接近0表示透明（不可用格子）
//           if (pixelColor.a < 0.1) {
//                fragColor = pixelColor; // 保持透明
//                return;
//            }
//
//            if (!uShowBorder) {
//                fragColor = pixelColor;
//                return;
//            }
//
//            vec2 gridPos = vTexCoord * vec2(uCols, uRows);
//            vec2 cellPos = fract(gridPos);
//            vec2 cellIndex = floor(gridPos);
//
//            float col = cellIndex.x;
//            float row = cellIndex.y;
//
//            float bw = uBorderWidth;
//            bool isBorder = false;
//
//            // ========================
//            // 彻底解决：每个边界只由一个格子负责
//            // ========================
//
//            // 垂直边界：只由左侧格子绘制右边框
//            if (col < uCols - 1.0) {
//                // 内部垂直线：当前格子绘制自己的右边框
//                if (cellPos.x > 1.0 - bw) {
//                    isBorder = true;
//                }
//            } else {
//                // 最右侧外边框
//                if (cellPos.x > 1.0 - bw) {
//                    isBorder = true;
//                }
//            }
//
//            // 水平边界：只由上方格子绘制下边框
//            if (row < uRows - 1.0) {
//                // 内部水平线：当前格子绘制自己的下边框
//                if (cellPos.y > 1.0 - bw) {
//                    isBorder = true;
//                }
//            } else {
//                // 最下方外边框
//                if (cellPos.y > 1.0 - bw) {
//                    isBorder = true;
//                }
//            }
//
//            // 最左侧外边框（所有行）
//            if (col == 0.0 && cellPos.x < bw) {
//                isBorder = true;
//            }
//
//            // 最上方外边框（所有列）
//            if (row == 0.0 && cellPos.y < bw) {
//                isBorder = true;
//            }
//
//            if (isBorder) {
//                // 更智能的颜色混合
//                float luminance = dot(pixelColor.rgb, vec3(0.299, 0.587, 0.114));
//                float blendFactor = mix(0.7, 0.6, luminance);
//                fragColor = mix(pixelColor, uBorderColor, blendFactor);
//            } else {
//                fragColor = pixelColor;
//            }
//        }
//    """.trimIndent()

    private val fragmentShaderCode = """
          #version 300 es
precision mediump float;
in vec2 vTexCoord;
out vec4 fragColor;
uniform sampler2D uTexture;
uniform bool uShowBorder;
uniform vec4 uBorderColor;
uniform float uBorderWidth;
uniform float uRows;
uniform float uCols;

void main() {
    vec4 pixelColor = texture(uTexture, vTexCoord);

    if (pixelColor.a < 0.1) {
        fragColor = pixelColor;
        return;
    }

    if (!uShowBorder) {
        fragColor = pixelColor;
        return;
    }

    vec2 gridPos = vTexCoord * vec2(uCols, uRows);
    vec2 cellPos = fract(gridPos);
    vec2 cellIndex = floor(gridPos);

    float col = cellIndex.x;
    float row = cellIndex.y;

    float bw = uBorderWidth;
    bool isBorder = false;
    
    // 计算到各边的距离
    float distToLeft = cellPos.x;
    float distToRight = 1.0 - cellPos.x;
    float distToTop = cellPos.y;
    float distToBottom = 1.0 - cellPos.y;
    
    // 检查是否为边缘像素
    bool isLeftEdge = distToLeft < bw;
    bool isRightEdge = distToRight < bw;
    bool isTopEdge = distToTop < bw;
    bool isBottomEdge = distToBottom < bw;
    
    // ========== 关键修复：避免重复绘制 ==========
    // 规则：每个内部边框只由一个格子负责
    // - 垂直线：由左侧格子绘制右边框
    // - 水平线：由上方格子绘制下边框
    
    // 1. 外边框：总是绘制
    if (col == 0.0 && isLeftEdge) isBorder = true;           // 最左边框
    if (row == 0.0 && isTopEdge) isBorder = true;           // 最上边框
    if (col == uCols - 1.0 && isRightEdge) isBorder = true; // 最右边框
    if (row == uRows - 1.0 && isBottomEdge) isBorder = true;// 最下边框
    
    // 2. 内部垂直线：当前格子绘制自己的右边框（除非是最右边）
    if (col < uCols - 1.0 && isRightEdge) {
        isBorder = true;  // 当前格子绘制自己的右边框
    }
    
    // 3. 内部水平线：当前格子绘制自己的下边框（除非是最下边）
    if (row < uRows - 1.0 && isBottomEdge) {
        isBorder = true;  // 当前格子绘制自己的下边框
    }
    
    // 4. 特殊情况：如果左侧格子透明，需要绘制左边框
    if (col > 0.0 && isLeftEdge) {
        // 检查左侧格子是否透明
        vec2 leftTexCoord = vTexCoord - vec2(1.0 / uCols, 0.0);
        vec4 leftPixelColor = texture(uTexture, leftTexCoord);
        if (leftPixelColor.a < 0.1) {
            isBorder = true;  // 左侧格子透明，绘制左边框
        }
    }
    
    // 5. 特殊情况：如果上方格子透明，需要绘制上边框
    if (row > 0.0 && isTopEdge) {
        // 检查上方格子是否透明
        vec2 topTexCoord = vTexCoord - vec2(0.0, 1.0 / uRows);
        vec4 topPixelColor = texture(uTexture, topTexCoord);
        if (topPixelColor.a < 0.1) {
            isBorder = true;  // 上方格子透明，绘制上边框
        }
    }

    if (isBorder) {
        float luminance = dot(pixelColor.rgb, vec3(0.299, 0.587, 0.114));
        float blendFactor = mix(0.7, 0.6, luminance);
        fragColor = mix(pixelColor, uBorderColor, blendFactor);
    } else {
        fragColor = pixelColor;
    }
}
    """.trimIndent()


    private val fragmentShaderCode1 = """
#version 300 es
precision mediump float;
in vec2 vTexCoord;
out vec4 fragColor;
uniform sampler2D uTexture;
uniform bool uShowBorder;
uniform vec4 uBorderColor;
uniform float uBorderWidth;
uniform float uRows;
uniform float uCols;

void main() {
    vec4 pixelColor = texture(uTexture, vTexCoord);

    if (pixelColor.a < 0.1) {
        fragColor = pixelColor;
        return;
    }

    if (!uShowBorder) {
        fragColor = pixelColor;
        return;
    }

    vec2 gridPos = vTexCoord * vec2(uCols, uRows);
    vec2 cellPos = fract(gridPos);
    vec2 cellIndex = floor(gridPos);

    float col = cellIndex.x;
    float row = cellIndex.y;

    float bw = uBorderWidth;
    bool isBorder = false;
    
    // 计算到各边的距离
    float distToLeft = cellPos.x;
    float distToRight = 1.0 - cellPos.x;
    float distToTop = cellPos.y;
    float distToBottom = 1.0 - cellPos.y;
    
    // ========== 新的分配策略：基于坐标的奇偶性 ==========
    // 核心思想：每个边框由固定的格子绘制，避免冲突
    // 垂直边框：由左侧格子绘制（col较小的绘制右边框）
    // 水平边框：由上方格子绘制（row较小的绘制下边框）
    
    // 1. 检查当前像素是否在垂直边框区域
    bool inVerticalBorder = distToRight < bw || distToLeft < bw;
    bool inHorizontalBorder = distToBottom < bw || distToTop < bw;
    
    // 2. 垂直边框分配：当前格子绘制自己的右边框
    //    但只有当当前格子是"负责人"时才绘制
    if (inVerticalBorder) {
        // 判断当前像素更靠近哪个垂直边
        if (distToRight < bw) {
            // 当前像素靠近右边框
            // 当前格子总是绘制自己的右边框（因为我们是左侧格子）
            isBorder = true;
        } else if (distToLeft < bw) {
            // 当前像素靠近左边框
            // 只有满足以下条件时才绘制：
            // a) 是最左列的外边框
            // b) 或者左侧格子是透明的
            if (col == 0.0) {
                // 最左列的外边框
                isBorder = true;
            } else {
                // 检查左侧格子
                vec2 leftTexCoord = vTexCoord - vec2(1.0 / uCols, 0.0);
                vec4 leftPixelColor = texture(uTexture, leftTexCoord);
                if (leftPixelColor.a < 0.1) {
                    // 左侧格子透明，需要绘制左边框
                    isBorder = true;
                }
            }
        }
    }
    
    // 3. 水平边框分配：当前格子绘制自己的下边框
    //    但只有当当前格子是"负责人"时才绘制
    if (inHorizontalBorder) {
        // 判断当前像素更靠近哪个水平边
        if (distToBottom < bw) {
            // 当前像素靠近下边框
            // 当前格子总是绘制自己的下边框（因为我们是上方格子）
            isBorder = true;
        } else if (distToTop < bw) {
            // 当前像素靠近上边框
            // 只有满足以下条件时才绘制：
            // a) 是最上行的外边框
            // b) 或者上方格子是透明的
            if (row == 0.0) {
                // 最上行的外边框
                isBorder = true;
            } else {
                // 检查上方格子
                vec2 topTexCoord = vTexCoord - vec2(0.0, 1.0 / uRows);
                vec4 topPixelColor = texture(uTexture, topTexCoord);
                if (topPixelColor.a < 0.1) {
                    // 上方格子透明，需要绘制上边框
                    isBorder = true;
                }
            }
        }
    }
    
    // 4. 处理最右侧和最下侧的外边框
    if (col == uCols - 1.0 && distToRight < bw) {
        // 最右侧外边框
        isBorder = true;
    }
    
    if (row == uRows - 1.0 && distToBottom < bw) {
        // 最下侧外边框
        isBorder = true;
    }

    if (isBorder) {
        fragColor = mix(pixelColor, uBorderColor, 0.5);
    } else {
        fragColor = pixelColor;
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
     * 改为y轴向下的纹理坐标系，然后再在bitmap.setPixel时翻转一下y轴像素即可，其他地方就都不用翻转了
     *
     * 左下 (纹理坐标：Y=1在底部)
     * 左上 (纹理坐标：Y=0在顶部)
     * 右上 (纹理坐标：Y=0在顶部)
     * 右下 (纹理坐标：Y=1在底部)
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
        // 设置使用 OpenGL ES 3.0，若是2.0则给2
        setEGLContextClientVersion(3)
        // 配置 EGL 属性以确保兼容性，可选的这个
        // setEGLConfigChooser(8, 8, 8, 8, 16, 0)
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

        // 计算宽高比
        textureAspectRatio = cols.toFloat() / rows.toFloat()
    }

    /**
     * 注意是javax.microedition.khronos.egl.EGLConfig而非android.opengl.EGLConfig
     */
    override fun onSurfaceCreated(gl: GL10, config: EGLConfig) {
        GLES30.glClearColor(1.0f, 1.0f, 1.0f, 1.0f)

        // 创建着色器程序
        program = createProgram(vertexShaderCode, fragmentShaderCode)

        // 获取属性位置
        positionHandle = GLES30.glGetAttribLocation(program, "vPosition")
        texCoordHandle = GLES30.glGetAttribLocation(program, "aTexCoord")
        textureHandle = GLES30.glGetUniformLocation(program, "uTexture")

        // 获取网格线相关的uniform位置
        showBorderHandle = GLES30.glGetUniformLocation(program, "uShowBorder")
        borderColorHandle = GLES30.glGetUniformLocation(program, "uBorderColor")
        borderWidthHandle = GLES30.glGetUniformLocation(program, "uBorderWidth")
        rowsHandle = GLES30.glGetUniformLocation(program, "uRows")
        colsHandle = GLES30.glGetUniformLocation(program, "uCols")

        // 创建纹理
        val textures = IntArray(1)
        GLES30.glGenTextures(1, textures, 0)
        textureId = textures[0]

        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, textureId)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_NEAREST)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_NEAREST)
        // 这俩是额外补的，非必要
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)

        isInitialized = true
        updateTexture()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width
        viewportHeight = height
        viewAspectRatio = width.toFloat() / height.toFloat()
        // 设置视口，确保内容正确显示
        GLES30.glViewport(0, 0, width, height)
        updateTexture() // 这句也是补的
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        if (needsTextureUpdate && isInitialized) {
            updateTexture()
            needsTextureUpdate = false
        }

        GLES30.glUseProgram(program)

        // 设置网格线参数（若不需要网格线可以都不要）
        GLES30.glUniform1i(showBorderHandle, if (showBorder) 1 else 0)
        GLES30.glUniform4f(borderColorHandle, borderColor[0], borderColor[1], borderColor[2], borderColor[3])
        GLES30.glUniform1f(borderWidthHandle, borderWidth)
        GLES30.glUniform1f(rowsHandle, rows.toFloat())
        GLES30.glUniform1f(colsHandle, cols.toFloat())

        // 设置顶点数据
        GLES30.glEnableVertexAttribArray(positionHandle)
        GLES30.glVertexAttribPointer(positionHandle, 3, GLES30.GL_FLOAT, false, 0, vertexBuffer)

        // 设置纹理坐标
        GLES30.glEnableVertexAttribArray(texCoordHandle)
        GLES30.glVertexAttribPointer(texCoordHandle, 2, GLES30.GL_FLOAT, false, 0, texCoordBuffer)

        // 绑定纹理
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, textureId)
        GLES30.glUniform1i(textureHandle, 0)

        // 绘制
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, drawOrder.size, GLES30.GL_UNSIGNED_SHORT, drawListBuffer)

        // 禁用顶点数组
        GLES30.glDisableVertexAttribArray(positionHandle)
        GLES30.glDisableVertexAttribArray(texCoordHandle)
    }

    @SuppressLint("UseKtx")
    private fun updateTexture() {
        if (!isInitialized) return

        // 将像素数据转换为Bitmap
        val bitmap = Bitmap.createBitmap(cols, rows, Bitmap.Config.ARGB_8888)

//        // 先填充整个Bitmap为背景色
//        bitmap.eraseColor(currentGridBgColor)

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val index = row * cols + col
                if (index < pixelColors.size) {
                    // 直接在这里翻转看看，其他地方就不用翻转了吧
                    // 明确反转Y轴：让 row=0 对应底部，row=rows-1 对应顶部
                    val bitmapY = (rows - 1) - row
                    // 关键逻辑：不可用格子显示特殊样式
                    if (index in disabledCellIndices) {
                        // 完全透明（推荐）
                        bitmap.setPixel(col, bitmapY, Color.TRANSPARENT)
                    } else {
                        // 正常格子
                        bitmap.setPixel(col, bitmapY, pixelColors[index])
                    }
                }
            }
        }

        // 上传纹理到GPU
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, textureId)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()
    }

    // 创建禁用格子的图案
    private fun createDisabledPattern(row: Int, col: Int, index: Int): Int {
        //半透明背景 + 斜线
        val baseColor = Color.argb(128, 240, 240, 240) // 半透明浅灰色

        // 添加斜线效果（每2个像素画一个点）
        if ((row + col) % 2 == 0) {
            return Color.argb(180, 200, 200, 200) // 稍深的点
        }

        return baseColor
    }

    private fun createProgram(vertexShaderCode: String, fragmentShaderCode: String): Int {
        val vertexShader = loadShader(GLES30.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES30.GL_FRAGMENT_SHADER, fragmentShaderCode)

        val program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vertexShader)
        GLES30.glAttachShader(program, fragmentShader)
        GLES30.glLinkProgram(program)

        return program
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, shaderCode)
        GLES30.glCompileShader(shader)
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
        // 反转Y轴（不需要了）
        // val normalizedY = 1.0f - (y / viewportHeight)

        // setPixel处处理了，这里不用翻转了
        val normalizedY = y / viewportHeight

        // 转换为像素坐标
        val col = (normalizedX * cols).toInt()
        val row = (normalizedY * rows).toInt()

        val viewport = IntArray(4)
        GLES30.glGetIntegerv(GLES30.GL_VIEWPORT, viewport, 0)

        updatePixel(row, col)
    }

    /**
     * 更新像素颜色
     */
    private fun updatePixel(row: Int, col: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col

            // 检查格子是否可用（不可点击），如果格子被禁用，不进行任何操作
            if (isCellDisabled(row, col)) {
                return
            }

            val newColor = if (isErasing) getGridBgColor() else currentColor

            if (pixelColors[index] != newColor) {
                pixelColors[index] = newColor
                pixelChangeListener?.onPixelChanged(row, col, newColor)
                requestSelfInvalidate()
            }
        }
    }

    /**
     * 更新行与列
     * disabledPixels:不可用的像素格子
     */
    override fun setRowAndCols(rows: Int, cols: Int, disabledPixels: Set<Int>?) {
        if (this.rows == rows && this.cols == cols) {
            return
        }

        val oldColors = getPixelColors()
        this.rows = rows
        this.cols = cols

        //  重要，要更新数组的固定大小
        pixelColors = IntArray(rows * cols) { getGridBgColor() }

        // 这里简化处理：如果索引在范围内就保留
        if (disabledPixels != null) {
            disabledCellIndices.clear()
            disabledCellIndices.addAll(disabledPixels)
        } else {
            // 重新计算不可用格子的索引
            val newDisabledIndices = mutableSetOf<Int>()
            disabledCellIndices.forEach { oldIndex ->
                if (oldIndex < rows * cols) {
                    newDisabledIndices.add(oldIndex)
                }
            }
            disabledCellIndices = newDisabledIndices
        }

        val copyCount = minOf(rows * cols, oldColors.size)
        for (index in 0 until copyCount) {
            // 如果是不可用的格子，跳过
            if (index in disabledCellIndices) {
                continue
            }

            if (index < pixelColors.size) {
                val colorArray = oldColors[index]
                pixelColors[index] = Color.rgb(
                    colorArray[0], colorArray[1], colorArray[2]
                )
            }
        }

        // 更新宽高比
        textureAspectRatio = cols.toFloat() / rows.toFloat()

        requestSelfInvalidate()
    }

    override fun setRowAndColsAndBgColor(rows: Int, cols: Int, bgColor: Int, disabledPixels: Set<Int>?) {
        if (this.rows == rows && this.cols == cols && this.currentGridBgColor == bgColor) {
            return
        }

        val oldColors = getPixelColors()
        val oldBgGridColor = getGridBgColor()
        this.rows = rows
        this.cols = cols
        this.currentGridBgColor = bgColor

        // 这里简化处理：如果索引在范围内就保留
        if (disabledPixels != null) {
            disabledCellIndices.clear()
            disabledCellIndices.addAll(disabledPixels)
        } else {
            // 重新计算不可用格子的索引
            val newDisabledIndices = mutableSetOf<Int>()
            disabledCellIndices.forEach { oldIndex ->
                if (oldIndex < rows * cols) {
                    newDisabledIndices.add(oldIndex)
                }
            }
            disabledCellIndices = newDisabledIndices
        }

        //  重要，要更新数组的固定大小
        pixelColors = IntArray(rows * cols) { getGridBgColor() }

        val copyCount = minOf(rows * cols, oldColors.size)
        for (index in 0 until copyCount) {
            // 如果是不可用的格子，跳过
            if (index in disabledCellIndices) {
                continue
            }

            if (index < pixelColors.size) {
                val colorArray = oldColors[index]
                val color = Color.rgb(
                    colorArray[0], colorArray[1], colorArray[2]
                )
                // 过滤掉旧的背景色填充
                if (!color.isSameRgb(oldBgGridColor)) {
                    pixelColors[index] = color
                }
            }
        }

        // 更新宽高比
        textureAspectRatio = cols.toFloat() / rows.toFloat()

        requestSelfInvalidate()
    }

    override fun setGridBgColor(color: Int) {
        if (this.currentGridBgColor == color) {
            return
        }

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val index = row * cols + col

                if (index in disabledCellIndices) {
                    continue // 跳过不可用的格子
                }

                if (index < pixelColors.size) {
                    val currentColor = pixelColors[index]
                    if (currentColor == currentGridBgColor) {
                        pixelColors[index] = color
                    }
                }
            }
        }
        // 让上面处理了旧的背景色替换了再赋值
        this.currentGridBgColor = color

        requestSelfInvalidate()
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

    override fun getRow(): Int {
        return rows
    }

    override fun getCols(): Int {
        return cols
    }

    override fun getGridBgColor(): Int {
        return currentGridBgColor
    }

    override fun getPixelColors(): Array<IntArray> {
        val colors = Array(rows * cols) { index ->
            val color = if (index < pixelColors.size) {
                pixelColors[index]
            } else {
                getGridBgColor()
            }
            intArrayOf(Color.red(color), Color.green(color), Color.blue(color))
        }
        return colors
    }

    override fun setPixelColors(colors: Array<IntArray>) {
        val totalCells = rows * cols
        val copyCount = minOf(totalCells, colors.size, pixelColors.size)

        for (index in 0 until copyCount) {
            // 如果是不可用的格子，跳过不设置
            if (index in disabledCellIndices) {
                continue
            }

            val rgb = colors[index]
            if (rgb.size >= 3) {
                pixelColors[index] = Color.rgb(rgb[0], rgb[1], rgb[2])
            }
        }

        // 如果有剩余格子，用背景色填充
        for (index in copyCount until minOf(totalCells, pixelColors.size)) {
            if (index !in disabledCellIndices) {
                pixelColors[index] = getGridBgColor()
            }
        }

        requestSelfInvalidate()
    }

    /**
     * 设置单个像素颜色
     * 不更新到本地的currentColor,和[updatePixel]有所不同，即此
     */
    override fun setPixelColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {

            // 反转行索引，不再需要了，在setPixel处处理了其他都不用了
            // val correctedRow = (rows - 1) - row

            val index = row * cols + col

            // 如果是不可用的格子，不设置颜色
            if (index in disabledCellIndices) {
                return
            }

            pixelColors[index] = color
            pixelChangeListener?.onPixelChanged(row, col, color)
            requestSelfInvalidate()
        }
    }

    /**
     * 获取单个像素颜色，同样需要修复Y轴反转
     */
    override fun getPixelColor(row: Int, col: Int): Int {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col

            // 如果是不可用的格子，可以返回特殊颜色或抛异常
            if (index in disabledCellIndices) {
                return Color.TRANSPARENT
            }

            return pixelColors[index]
        }
        return getGridBgColor()
    }

    /**
     * 根据Y坐标获取行索引 - 保持原样，不需要反转
     * 因为我们在像素存储时已经处理了反转
     * setPixel处处理了，这里不再需要翻转了
     */
    override fun getRowFromY(y: Float): Int {
        if (viewportHeight == 0) return -1

        val normalizedY = y / viewportHeight
        val row = (normalizedY * rows).toInt()

        return if (row in 0 until rows) row else -1
    }

    /**
     * 根据X坐标获取列索引
     */
    override fun getColFromX(x: Float): Int {
        if (viewportWidth == 0) return -1

        val normalizedX = x / viewportWidth
        val col = (normalizedX * cols).toInt()

        return if (col in 0 until cols) col else -1
    }

    /**
     * 获取单元格宽度（基于视口）
     */
    override fun getCellWidth(): Float {
        return if (viewportWidth > 0 && cols > 0) {
            viewportWidth.toFloat() / cols
        } else {
            0f
        }
    }

    /**
     * 获取单元格高度（基于视口）
     */
    override fun getCellHeight(): Float {
        return if (viewportHeight > 0 && rows > 0) {
            viewportHeight.toFloat() / rows
        } else {
            0f
        }
    }

    /**
     * 设置格子是否可用
     * @param row 行索引
     * @param col 列索引
     * @param enabled 是否可用（true=可用，false=不可用）
     */
    override fun setCellEnabled(row: Int, col: Int, enabled: Boolean) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            if (enabled) {
                disabledCellIndices.remove(index)
            } else {
                disabledCellIndices.add(index)
            }
        }
    }

    /**
     * 批量设置不可用格子
     */
    override fun setDisabledCells(indices: Set<Int>) {
        disabledCellIndices.clear()
        disabledCellIndices.addAll(indices.filter { it in 0 until rows * cols })
    }

    /**
     * 通过行列设置不可用格子
     */
    override fun setDisabledCellsByRowCol(cells: List<Pair<Int, Int>>) {
        disabledCellIndices.clear()
        cells.forEach { (row, col) ->
            if (row in 0 until rows && col in 0 until cols) {
                disabledCellIndices.add(row * cols + col)
            }
        }
    }

    /**
     * 检查格子是否不可用
     */
    override fun isCellDisabled(row: Int, col: Int): Boolean {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            return index in disabledCellIndices
        }
        return false
    }

    /**
     * 清除所有不可用格子
     */
    override fun clearDisabledCells() {
        disabledCellIndices.clear()
    }

    /**
     * 获取所有不可用格子的索引
     */
    override fun getDisabledCellIndices(): Set<Int> {
        return disabledCellIndices.toSet()
    }

    /**
     * 获取所有不可用格子的行列位置
     */
    override fun getDisabledCellPositions(): List<Pair<Int, Int>> {
        return disabledCellIndices.map { index ->
            val row = index / cols
            val col = index % cols
            Pair(row, col)
        }
    }

    /**
     *特殊方法 - 强制设置不可用格子的颜色（用于特殊显示）
     */
    override fun setDisabledCellColor(row: Int, col: Int, color: Int) {
        if (row in 0 until rows && col in 0 until cols) {
            val index = row * cols + col
            if (index in disabledCellIndices) {
                pixelColors[index] = color
                requestSelfInvalidate()
            }
        }
    }

    /**
     * 批量设置不可用格子的颜色
     */
    override fun setAllDisabledCellsColor(color: Int) {
        disabledCellIndices.forEach { index ->
            if (index in pixelColors.indices) {
                pixelColors[index] = color
            }
        }
        requestSelfInvalidate()
    }


    override fun clearPixelGrid() {
        savePixelState()

        for (index in pixelColors.indices) {
            // 如果是不可用的格子，保持原样
            if (index in disabledCellIndices) {
                continue
            }
            pixelColors[index] = getGridBgColor()
        }

        requestSelfInvalidate()
    }

    fun getIsErasing(): Boolean {
        return isErasing
    }

    override fun savePixelState() {
        pixelChangeListener?.onSavePixelState()
    }

    /**
     * 和网格数据有关的绘制再调用，若只是重绘网格先不用设置needsTextureUpdate = true
     */
    override fun requestSelfInvalidate() {
        needsTextureUpdate = true
        requestRender()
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