package com.godox.ble.studyapplication

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import com.godox.ble.studyapplication.strategy.StrategyManager
import com.godox.ble.studyapplication.util.SkinManager
import org.w3c.dom.Text

class MainActivity : AppCompatActivity() {
    private val stgManager = StrategyManager()

    /**
     * 应用当前保存的主题进去
     */
    private fun applyTheme() {
        val currentTheme = SkinManager.getCurrentTheme(this)
        setTheme(SkinManager.getCurrentThemeAttr(currentTheme))
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        // 先设置主题，再调用 super.onCreate(),否则不生效
        this.applyTheme()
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

    @SuppressLint("SetTextI18n")
    private fun initView() {
        val progressView = findViewById<DraggableProgressView>(R.id.seekbar_light)
        val colorPieView = findViewById<ColorPieView>(R.id.color_pic_view)
        val bcvView = findViewById<BatteryCanvasView>(R.id.bcv_view)
        val seekbar = findViewById<SeekBar>(R.id.seekbar)
        // val bcvView2 = findViewById<BatteryCanvasView>(R.id.bcv_view2)
        val tvStrategy = findViewById<TextView>(R.id.tv_strategy)
        val tvChangeColor = findViewById<TextView>(R.id.bt_change_color)
        progressView.setOnProgressListener { progress, isFromUser, isTouchEnd ->
            Log.d("TAG", "当前进度：${Math.round(progress)}")//要round一波，否则不够100
        }

        //策略模式的模范使用
        tvStrategy.text = "${stgManager.doAction(StrategyManager.Type.Car.name)},${
            stgManager.doAction(StrategyManager.Type.Music.name)
        },${stgManager.doAction(StrategyManager.Type.Write.name)},${
            stgManager.doAction(
                StrategyManager.Type.Print.name
            )
        }"


        //测试是不是只退出了本次循环进入下一次循环
        val data = arrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16)
        data.forEachIndexed { index, i ->
            //测试是不是只退出了本次循环进入下一次循环，类似JAVA的continue的功能
            if (i == 5 || i == 15) {
                Log.d("TAG", "退出值${i}不输出")
                return@forEachIndexed// 所以功能类型JAVA的continue的功能
            }
            Log.d("TAG", "输出的数值：${i},index:${index}")
        }

        // 设置充电样式
        bcvView.setStyle(BatteryCanvasView.Style.Fill)
        bcvView.setBatteryLevel(60, false)

//        bcvView2.setStyle(BatteryCanvasView.Style.Fill)
//        bcvView2.setBatteryLevel(99, true)


        colorPieView.setPointerDrawable(R.mipmap.picker_pointer, 60f)

        seekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                Log.d("Main", "fromUser:" + fromUser)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })
        //设置默认的按钮文本
        val curColor = SkinManager.getCurrentTheme(this)
        changeBtnColorText(tvChangeColor, curColor)

        tvChangeColor.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                // 切换主题
                val newTheme = SkinManager.toggleTheme(this@MainActivity)
                changeBtnColorText(tvChangeColor, newTheme)
                // 重启 Activity 使主题生效
                this@MainActivity.recreate()
            }
        })
    }

    /**
     * 根据当前主题色，更改按钮文本
     */
    private fun changeBtnColorText(tvChangeColor: TextView, newTheme: Int) {
        val colorText = if (newTheme == SkinManager.THEME_DAY) {
            "白色"
        } else if (newTheme == SkinManager.THEME_NIGHT) {
            "黑色"
        } else if (newTheme == SkinManager.THEME_GRADUAL) {
            "渐变"
        } else {
            "蓝色"
        }
        tvChangeColor.text = "换肤，目前${colorText}"
    }

}