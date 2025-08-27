package com.godox.ble.studyapplication

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.godox.ble.studyapplication.canvas_grid.PixelGridView
import com.waynejo.androidndkgif.GifEncoder
import java.io.File

class CanvasGridRgbActivity : AppCompatActivity() {

    private lateinit var pixelGrid: PixelGridView
    private lateinit var colorPreview: View
    private lateinit var brushBtn: Button
    private lateinit var eraseBtn: Button
    private lateinit var exportBtn: Button
    private lateinit var importBtn: Button
    private lateinit var gifBtn: Button
    private lateinit var clearBtn: Button
    private lateinit var toggleBorderBtn: Button
    private lateinit var redSeekBar: SeekBar
    private lateinit var greenSeekBar: SeekBar
    private lateinit var blueSeekBar: SeekBar

    private var currentColor = Color.BLACK
    private var showBorders = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_canvas_grid_rgb)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initViews()
        setupListeners()
    }

    private fun initViews() {
        pixelGrid = findViewById(R.id.pixelGrid)
        colorPreview = findViewById(R.id.colorPreview)
        brushBtn = findViewById(R.id.brushBtn)
        eraseBtn = findViewById(R.id.eraseBtn)
        exportBtn = findViewById(R.id.exportBtn)
        importBtn = findViewById(R.id.importBtn)
        gifBtn = findViewById(R.id.gifBtn)
        clearBtn = findViewById(R.id.clearBtn)
        toggleBorderBtn = findViewById(R.id.toggleBorderBtn)
        redSeekBar = findViewById(R.id.redSeekBar)
        greenSeekBar = findViewById(R.id.greenSeekBar)
        blueSeekBar = findViewById(R.id.blueSeekBar)

        updateColorPreview()
        updateButtonStates()
    }

    private fun setupListeners() {
        brushBtn.setOnClickListener {
            pixelGrid.setErasing(false)
            pixelGrid.setDrawingColor(currentColor)
            updateButtonStates()
        }

        eraseBtn.setOnClickListener {
            pixelGrid.setErasing(true)
            updateButtonStates()
        }

        clearBtn.setOnClickListener {
            pixelGrid.clearGrid()
        }

        toggleBorderBtn.setOnClickListener {
            showBorders = !showBorders
            pixelGrid.toggleBorders(showBorders)
            toggleBorderBtn.text = if (showBorders) "隐藏边框" else "显示边框"
        }

        val colorChangeListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentColor = Color.rgb(
                    redSeekBar.progress,
                    greenSeekBar.progress,
                    blueSeekBar.progress
                )
                updateColorPreview()
                pixelGrid.setDrawingColor(currentColor)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }

        redSeekBar.setOnSeekBarChangeListener(colorChangeListener)
        greenSeekBar.setOnSeekBarChangeListener(colorChangeListener)
        blueSeekBar.setOnSeekBarChangeListener(colorChangeListener)

        exportBtn.setOnClickListener { exportArray() }
        importBtn.setOnClickListener { importArray() }
        gifBtn.setOnClickListener { exportGif() }
    }

    private fun updateColorPreview() {
        colorPreview.setBackgroundColor(currentColor)
    }

    private fun updateButtonStates() {
        brushBtn.isActivated = !pixelGrid.getIsErasing()
        eraseBtn.isActivated = pixelGrid.getIsErasing()
    }

    private fun exportArray() {
        val colors = pixelGrid.getPixelColors()
        val arrayString = StringBuilder()
        arrayString.append("[\n")

        for (i in colors.indices) {
            arrayString.append("  [")
            for (j in colors[i].indices) {
                val rgb = colors[i][j]
                arrayString.append("[${rgb[0]}, ${rgb[1]}, ${rgb[2]}]")
                if (j < colors[i].size - 1) arrayString.append(", ")
            }
            arrayString.append("]")
            if (i < colors.size - 1) arrayString.append(",")
            arrayString.append("\n")
        }
        arrayString.append("]")

        // 这里可以添加将数组复制到剪贴板或保存到文件的代码
        Toast.makeText(this, "数组已导出到控制台", Toast.LENGTH_LONG).show()
        println(arrayString.toString())
    }

    private fun importArray() {
        // 这里需要实现从字符串或文件解析数组的逻辑
        // 示例代码仅演示如何设置颜色
        Toast.makeText(this, "导入功能待实现", Toast.LENGTH_SHORT).show()

        // 示例：创建一个测试数组
        val testArray = Array(12) { Array(12) { IntArray(3) } }
        for (i in 0 until 12) {
            for (j in 0 until 12) {
                testArray[i][j] = intArrayOf(
                    (i * 20) % 256,
                    (j * 20) % 256,
                    ((i + j) * 10) % 256
                )
            }
        }

        pixelGrid.setPixelColors(testArray)
    }

    private fun exportGif() {
        val colors = pixelGrid.getPixelColors()
        val bitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888)

        for (x in 0 until 12) {
            for (y in 0 until 12) {
                val rgb = colors[y][x]
                bitmap.setPixel(x, y, Color.rgb(rgb[0], rgb[1], rgb[2]))
            }
        }

        val gifEncoder = GifEncoder()
        val file = File(getExternalFilesDir(null), "pixel_art_${System.currentTimeMillis()}.gif")
        gifEncoder.init(bitmap.width, bitmap.height, file.absolutePath, GifEncoder.EncodingType.ENCODING_TYPE_NORMAL_LOW_MEMORY)
        gifEncoder.encodeFrame(bitmap, 100)
        gifEncoder.close()

        Toast.makeText(this, "GIF 已保存: ${file.absolutePath}", Toast.LENGTH_LONG).show()
    }
}