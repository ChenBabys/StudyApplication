package com.godox.ble.studyapplication

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.libpag.PAGFile
import org.libpag.PAGImage
import org.libpag.PAGView
import java.io.IOException
import java.io.InputStream


/**
 * 腾讯的libpag动画试验
 */
class TencentLibpagActivity : AppCompatActivity(), PAGView.PAGViewListener {
    var containerView: RelativeLayout? = null
    var btPlayFirst: Button? = null
    var btPlaySecond: Button? = null

    var pagView: PAGView? = null
    var pagImageViewGroup: RelativeLayout? = null

    private var eglDisplay: EGLDisplay? = null
    private var eglSurface: EGLSurface? = null
    private var eglContext: EGLContext? = null
    private var textureID = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tencent_libpag)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        containerView = findViewById<RelativeLayout>(R.id.container_view)
        addPAGViewAndPlay()
    }

    private fun addPAGViewAndPlay() {
        if (pagView == null) {
            eglSetup()
            pagView = PAGView(this, eglContext)
            pagView!!.addListener(this)
            pagView!!.setLayoutParams(RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

//            val pagFile = PAGFile.Load(assets, "alpha.pag")
            val pagFile = PAGFile.Load(assets, "complete_2_bmp.pag")
            if (pagFile.numTexts() > 0) {
                val pagText = pagFile.getTextData(0)
                pagText.text = "hahhha哈哈哈😆哈哈哈"
                pagText.fauxItalic = true
                pagFile.replaceText(0, pagText)
            }
            if (pagFile.numImages() > 0) {
//                PAGImage pagImage = PAGImage.FromAssets(this.getAssets(), "mountain.jpg");
//                PAGImage pagImage = makePAGImage(this, "mountain.jpg");
                val bitmap: Bitmap? = createBitmap(this, "mountain.jpg", true)
                val config = bitmap?.getConfig()
                val pagImage = PAGImage.FromBitmap(bitmap)
                pagFile.replaceImage(0, pagImage)
            }
            pagView!!.setComposition(pagFile)
            pagView!!.setRepeatCount(0)
            pagView!!.setOnClickListener(View.OnClickListener { v: View? ->
                if (pagView!!.isPlaying()) {
                    pagView!!.stop()
                } else {
                    pagView!!.play()
                }
            })
            containerView!!.addView(pagView)
            pagView!!.play()
        }
    }

//    private fun addPAGImageViewsAndPlay() {
//        if (pagImageViewGroup == null) {
//            pagImageViewGroup = RelativeLayout(this)
//            pagImageViewGroup!!.setLayoutParams(RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
//            containerView!!.addView(pagImageViewGroup)
//            pagImageViewGroup!!.setOnClickListener(View.OnClickListener { v: View? ->
//                PAGDiskCache.RemoveAll()
//                Toast.makeText(getApplicationContext(), "Disk Cache Removed!", Toast.LENGTH_SHORT).show()
//            })
//
//            val display = getWindowManager().getDefaultDisplay()
//            val point = Point()
//            display.getSize(point)
//            val sceenWidth = point.x
//            val itemWidth = sceenWidth / 4
//            val itemHeight = sceenWidth / 4
//
//            for (i in 0..19) {
//                PAGImage
//                val pagImageView: PAGImageView = PAGImageView(this)
//                val path = "assets://list/" + i + ".pag"
//                pagImageView.setPath(path)
//
//                pagImageViewGroup!!.addView(pagImageView)
//                val params = pagImageView.getLayoutParams() as RelativeLayout.LayoutParams
//                params.width = itemWidth
//                params.height = itemHeight
//                pagImageView.setLayoutParams(params)
//
//                pagImageView.setY((i shr 2) * itemWidth + 300)
//                pagImageView.setX((i % 4) * itemHeight)
//
//                pagImageView.setRepeatCount(-1)
//                pagImageView.setCacheAllFramesInMemory(false)
//                pagImageView.play()
//            }
//        }
//    }


    private fun eglSetup() {
        eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        EGL14.eglInitialize(eglDisplay, version, 0, version, 1)
        EGL14.eglBindAPI(EGL14.EGL_OPENGL_ES_API)
        val attributeList = intArrayOf(EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_STENCIL_SIZE, 8, EGL14.EGL_SAMPLE_BUFFERS, 1, EGL14.EGL_SAMPLES, 4, EGL14.EGL_NONE)
        val configs: Array<EGLConfig?> = kotlin.arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(eglDisplay, attributeList, 0, configs, 0, configs.size, numConfigs, 0)

        val attribute_list = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)

        eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, attribute_list, 0)

        val surfaceAttributes = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
        eglSurface = EGL14.eglCreatePbufferSurface(eglDisplay, configs[0], surfaceAttributes, 0)
    }


    private fun createBitmap(context: Context, filePath: String, tryHardware: Boolean): Bitmap? {
        try {
            val stream = context.getAssets().open(filePath)
            val options = BitmapFactory.Options()
            if (tryHardware && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                options.inPreferredConfig = Bitmap.Config.HARDWARE
            }
            return BitmapFactory.decodeStream(stream, null, options)
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    private fun makePAGImage(context: Context, filePath: String): PAGImage? {
        if (eglContext == null || !EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
            return null
        }
        val assetManager: AssetManager = context.getAssets()
        val stream: InputStream?
        var bitmap: Bitmap? = null
        try {
            stream = assetManager.open(filePath)
            bitmap = BitmapFactory.decodeStream(stream)
        } catch (e: IOException) {
            // handle exception
        }
        if (bitmap == null) {
            return null
        }
        val mTexturesBitmap = intArrayOf(0)
        GLES20.glGenTextures(1, mTexturesBitmap, 0)
        textureID = mTexturesBitmap[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureID)
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST.toFloat())
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST.toFloat())
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE.toFloat())
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE.toFloat())
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0)
        return PAGImage.FromTexture(mTexturesBitmap[0], GLES20.GL_TEXTURE_2D, bitmap.getWidth(), bitmap.getHeight())
    }

    override fun onAnimationStart(view: PAGView?) {
    }

    override fun onAnimationEnd(view: PAGView?) {
    }

    override fun onAnimationCancel(view: PAGView?) {
    }

    override fun onAnimationRepeat(view: PAGView?) {
    }

}