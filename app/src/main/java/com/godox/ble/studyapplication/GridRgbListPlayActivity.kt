package com.godox.ble.studyapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.godox.ble.studyapplication.databinding.ActivityGridRgbListPlayBinding

/**
 * 用于播放多帧格子数组的
 */
class GridRgbListPlayActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGridRgbListPlayBinding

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
        // 设置初始帧数据
        val frames = createSampleFrames()
        binding.pgfView.setFrameRate(24) // 24fps
        binding.pgfView.setRepeatPlay(false)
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

    }

    /**
     * 创建示例帧数据
     */
    private fun createSampleFrames(): List<Array<Array<IntArray>>> {
        val frames = mutableListOf<Array<Array<IntArray>>>()
        // 一共10帧
        val frame = 10
        // 一帧的行与列
        val rows = 12
        val cols = 12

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

    override fun onDestroy() {
        super.onDestroy()
        binding.pgfView.release()
    }

}