package com.godox.ble.studyapplication

import android.graphics.Color
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.godox.ble.studyapplication.canvas_grid.manager.SimpleBarrameManager
import com.godox.ble.studyapplication.databinding.ActivityGridRgbListPlayBinding

/**
 * 用于播放多帧格子数组的
 */
class GridRgbListPlayActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGridRgbListPlayBinding

    private lateinit var barrameManager: SimpleBarrameManager

    // 一帧的行与列（若是每个格子是一个自定义View（即：modeByViewGroup.PixelGridView）,那么150*150已经有一些手机承受不住了）
    private val rows = 12
    private val cols = 12

    // 一共多少帧数据
    private val frame = 60

    // fps,越高速度越快，直接用它代表速度也可以的
    private val fps = 24

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGridRgbListPlayBinding.inflate(layoutInflater)
        //setContentView(R.layout.activity_grid_rgb_list_play)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        barrameManager = SimpleBarrameManager(this, binding.pgfView)

        // 设置初始帧数据
        val frames = createSampleFrames()
        binding.pgfView.setRowAndCols(rows, cols)
        binding.pgfView.setFrameRate(fps)
        binding.pgfView.setRepeatPlay(true)
        binding.pgfView.setFrames(frames)

        binding.startPlay.setOnClickListener {
            binding.pgfView.play()
        }
        binding.pausePlay.setOnClickListener {
            binding.pgfView.pause()
        }
        binding.stopPlay.setOnClickListener {
            binding.pgfView.stop()
        }

        binding.generateBarrameBtn.setOnClickListener {
            showSimpleInputDialog()
        }
    }

    /**
     * 创建示例帧数据
     */
    private fun createSampleFrames(): List<Array<Array<IntArray>>> {
        val frames = mutableListOf<Array<Array<IntArray>>>()
        // 构建模拟数据
        for (frame in 0 until frame) {
            val frameData = Array(rows) { i ->
                Array(cols) { j ->
                    intArrayOf(
                        (i * 32 + frame * 25) % 256,
                        (j * 32 + frame * 25) % 256,
                        (frame * 50) % 256
                    )
                }
            }
            frames.add(frameData)
        }
        return frames
    }

    private fun showSimpleInputDialog() {
        val input = EditText(this).apply {
            hint = "输入弹幕文本"
            setSingleLine(true)
        }

        AlertDialog.Builder(this)
            .setTitle("生成弹幕")
            .setView(input)
            .setPositiveButton("生成") { _, _ ->
                val text = input.text.toString()
                if (text.isNotEmpty()) {
                    generateFrames(text)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun generateFrames(text: String) {
        barrameManager.setGridSize(rows)
        //val currentFrames = barrameManager.generateFrames(text, Color.BLUE)
        // currentFrameIndex = 0

        // 若是外部做好的滚动字幕，还是用setFrames即可
        //binding.pgfView.setFrames(currentFrames)

        binding.pgfView.startScrollingText(text, textColor = Color.CYAN, fps = fps) // 每秒左移 8 列

        //Toast.makeText(this, "生成 ${currentFrames.size} 帧", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.pgfView.release()
    }

}