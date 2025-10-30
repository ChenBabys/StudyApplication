package com.godox.ble.studyapplication

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.godox.ble.studyapplication.canvas_grid.PixelGridCanvasView
import com.godox.ble.studyapplication.canvas_grid.PixelGridView
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelCanvasChangeListener
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelChangeListener
import com.waynejo.androidndkgif.GifEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * 用于格子画布的操作的
 */
class CanvasGridRgbActivity : AppCompatActivity() {
    private lateinit var pixelGrid: PixelGridCanvasView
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
    private lateinit var undoBtn: Button
    private lateinit var redoBtn: Button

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


        // 设置初始颜色
        pixelGrid.setDrawingColor(currentColor)
        updateUndoRedoButtons()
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
        undoBtn = findViewById(R.id.undoBtn)
        redoBtn = findViewById(R.id.redoBtn)


        updateColorPreview()
        updateButtonStates()
        updateUndoRedoButtons()
    }

    private fun setupListeners() {
        // 添加历史状态变化监听器
        pixelGrid.setOnPixelCanvasChangeListener(
            object : OnPixelCanvasChangeListener {
                override fun onPixelChanged(row: Int, col: Int, color: Int) {
                    // 像素变化时不需要特别处理
                }

                override fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean) {
                    runOnUiThread {
                        updateUndoRedoButtons()
                    }
                }
            }
        )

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
            pixelGrid.clearPixelGrid()
        }

        toggleBorderBtn.setOnClickListener {
            showBorders = !showBorders
            pixelGrid.showBorders(showBorders)
            toggleBorderBtn.text = if (showBorders) "隐藏边框" else "显示边框"
        }

        undoBtn.setOnClickListener {
            if (pixelGrid.undo()) {
                Toast.makeText(this, "撤销上一步", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "无法撤销", Toast.LENGTH_SHORT).show()
            }
            updateUndoRedoButtons()
        }

        redoBtn.setOnClickListener {
            if (pixelGrid.redo()) {
                Toast.makeText(this, "重做下一步", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "无法重做", Toast.LENGTH_SHORT).show()
            }
            updateUndoRedoButtons()
        }

        val colorChangeListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentColor = Color.rgb(
                    redSeekBar.progress,
                    greenSeekBar.progress,
                    blueSeekBar.progress
                )
                updateColorPreview()
                // pixelGrid.setDrawingColor(currentColor)
                // 只有在画笔模式下才更新颜色
                if (!pixelGrid.getIsErasing()) {
                    pixelGrid.setDrawingColor(currentColor)
                }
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

        // 更新按钮背景色以显示状态
        val activeColor = ContextCompat.getColor(this, android.R.color.holo_blue_light)
        val inactiveColor = ContextCompat.getColor(this, android.R.color.transparent)

        brushBtn.setBackgroundColor(if (!pixelGrid.getIsErasing()) activeColor else inactiveColor)
        eraseBtn.setBackgroundColor(if (pixelGrid.getIsErasing()) activeColor else inactiveColor)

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

        // 显示数组内容
        val shareIntent = Intent.createChooser(Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, arrayString.toString())
            type = "text/plain"
        }, "分享颜色数组")

        startActivity(shareIntent)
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
        try {
            val gifEncoder = GifEncoder()
            val file = File(getExternalFilesDir(null), "pixel_art_${System.currentTimeMillis()}.gif")
            gifEncoder.init(bitmap.width, bitmap.height, file.absolutePath, GifEncoder.EncodingType.ENCODING_TYPE_NORMAL_LOW_MEMORY)
            gifEncoder.encodeFrame(bitmap, 100)
            gifEncoder.close()
            Toast.makeText(this, "GIF 已保存: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "保存GIF失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUndoRedoButtons() {
        // 更新撤销和重做按钮状态
        undoBtn.isEnabled = pixelGrid.canUndo()
        redoBtn.isEnabled = pixelGrid.canRedo()

        // 设置按钮透明度以显示可用状态
        undoBtn.alpha = if (pixelGrid.canUndo()) 1.0f else 0.5f
        redoBtn.alpha = if (pixelGrid.canRedo()) 1.0f else 0.5f
    }

}