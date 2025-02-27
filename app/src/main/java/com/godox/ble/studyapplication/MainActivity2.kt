package com.godox.ble.studyapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 第二个测试换肤的页面，这里用的方式和SkinManager无关，使用系统自带的只有白天、夜晚、跟随系统
 *
 * 所以，做一个测试，就是结合起来用，将黑夜、白天、跟随系统用theme和theme-night结合AppCompatDelegate.setDefaultNightMode来做就可以了，
 * 而其他自定义颜色，则用setTheme的方式来结合使用即可。所以我已经将这个 页面的方式，结合到MainActivity中去了。那边是合并的方式，这边只有单独的theme方式
 *
 */
class MainActivity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        //默认跟随系统，默认设置为跟随系统后，点击切换就无效了，得在重启才会做效果
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        val tvChangeColor = findViewById<TextView>(R.id.bt_change_color2)
        tvChangeColor.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        })
    }
}