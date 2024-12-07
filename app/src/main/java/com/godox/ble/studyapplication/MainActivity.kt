package com.godox.ble.studyapplication

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.godox.ble.studyapplication.strategy.StrategyManager

class MainActivity : AppCompatActivity() {
    private val stgManager = StrategyManager()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        val progressView = findViewById<DraggableProgressView>(R.id.seekbar_light)
        val tvStrategy = findViewById<TextView>(R.id.tv_strategy)
        progressView.setOnProgressListener { progress, isFromUser, isTouchEnd ->
            Log.d("TAG","当前进度：${Math.round(progress)}")//要round一波，否则不够100
        }

        //策略模式的模范使用
        tvStrategy.text = "${stgManager.doAction(StrategyManager.Type.Car.name)},${stgManager.doAction(StrategyManager.Type.Music.name)},${stgManager.doAction(StrategyManager.Type.Write.name)},${stgManager.doAction(StrategyManager.Type.Print.name)}"

    }
}