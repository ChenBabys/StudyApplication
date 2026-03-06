package com.godox.ble.studyapplication

import android.Manifest
import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.view.KeyEvent
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.godox.ble.studyapplication.canvas_grid.impl.OnPixelCanvasChangeListener
import com.godox.ble.studyapplication.canvas_grid.manager.BreathEffectManager
import com.godox.ble.studyapplication.canvas_grid.manager.BreathEffectManager.BreathMode
import com.godox.ble.studyapplication.canvas_grid.brightness.BrightnessEffectManager
import com.godox.ble.studyapplication.canvas_grid.brightness.BrightnessNormalManager
import com.godox.ble.studyapplication.canvas_grid.brightness.BrightnessOrdinaryManager
import com.godox.ble.studyapplication.canvas_grid.manager.CharDotMatrix12Builder
import com.godox.ble.studyapplication.canvas_grid.manager.CharDotMatrix14Builder
import com.godox.ble.studyapplication.canvas_grid.manager.CharsDotMatrix14Builder
import com.godox.ble.studyapplication.canvas_grid.manager.FlashEffectManager
import com.godox.ble.studyapplication.canvas_grid.manager.FlashEffectManager.FlashMode
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager
import com.godox.ble.studyapplication.canvas_grid.manager.SelectionManager.DragMode
import com.godox.ble.studyapplication.canvas_grid.manager.SimpleBarrameManager
import com.godox.ble.studyapplication.canvas_grid.manager.TransformManager.TransformDetailType
import com.godox.ble.studyapplication.canvas_grid.util.FrameRecordHelper
import com.godox.ble.studyapplication.databinding.ActivityCanvasGridRgbBinding
import com.godox.ble.studyapplication.impl.OnRequestPermissionCallback
import com.godox.ble.studyapplication.canvas_grid.util.BitmapToArrayConverter
import com.godox.ble.studyapplication.util.BitmapUtil
import com.godox.ble.studyapplication.util.FileSizeUtil
import com.godox.ble.studyapplication.util.FileUtil
import com.godox.ble.studyapplication.util.PermissionConst.getOpenCameraPermission
import com.godox.ble.studyapplication.util.PermissionConst.getReadWriteImagePermission
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.waynejo.androidndkgif.GifEncoder
import java.io.File
import kotlin.random.Random

/**
 * 用于格子画布的操作的
 */
class CanvasGridRgbActivity : AppCompatActivity() {
    /**
     * 选图片和拍照都是它
     */
    private var selectImageLauncher: ActivityResultLauncher<Intent>? = null

    // 浅天蓝色
    val lightSkyBlue = Color.rgb(135, 206, 250)  // #87CEFA

    // 深天蓝色
    val deepSkyBlue = Color.rgb(0, 191, 255)     // #00BFFF

    // 明亮天蓝色
    val brightSkyBlue = Color.rgb(118, 215, 234) // #76D7EA

    /**
     * 是否是选择了打开相机
     */
    private var selectOpenCamera: Boolean = false

    private lateinit var binding: ActivityCanvasGridRgbBinding
    private var currentColor: Int = deepSkyBlue
    private var bgColor: Int = Color.DKGRAY
    private var showBorders = true

    private val rows = 12
    private val cols = 12

    private lateinit var flashManager: FlashEffectManager
    private lateinit var breathManager: BreathEffectManager
    private lateinit var brightnessOrdinaryManager: BrightnessOrdinaryManager
    private lateinit var brightnessNormalManager: BrightnessNormalManager
    private lateinit var brightnessEffectManager: BrightnessEffectManager

    private lateinit var barrameManager: SimpleBarrameManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        initSelectPicLaunch()
        binding = ActivityCanvasGridRgbBinding.inflate(layoutInflater)
        // setContentView(R.layout.activity_canvas_grid_rgb)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initViews()
        setupListeners()

        // 设置初始颜色,TODO 初始颜色若设置为透明的[Color.TRANSPARENT]，则会有拖拽后的bug，注意了，
        //  TODO 不能使用透明色,因为在getPixelColors获取的颜色不具备透明度的，所以会不准确

        // 批量设置不可用格子,根据情况设置四个角不可用的像素格子
        val disabledPixels = setOf(0, 1, 2, 11, 12, 13, 14, 27, 28, 41, 154, 167, 168, 181, 182, 183, 184, 193, 194, 195, 196)

        // 所以若使用Color.rgb构造颜色，则应该自始至终不要使用有透明度的默认颜色
        binding.pixelGrid.setRowAndColsAndBgColor(rows, cols, bgColor, null)

        binding.pixelGrid.setDrawingColor(currentColor)

        flashManager = FlashEffectManager(binding.pixelGrid)
        breathManager = BreathEffectManager(binding.pixelGrid)

        brightnessOrdinaryManager = BrightnessOrdinaryManager()
        brightnessNormalManager = BrightnessNormalManager(binding.pixelGrid)
        brightnessEffectManager = BrightnessEffectManager(binding.pixelGrid)

        barrameManager = SimpleBarrameManager(this)

        updateUndoRedoButtons()
    }

    private fun initViews() {
        updateColorPreview()
        updateButtonStates()
        updateUndoRedoButtons()
    }

    private fun setupListeners() {
        // 添加历史状态变化监听器
        binding.pixelGrid.setOnPixelCanvasChangeListener(
            object : OnPixelCanvasChangeListener {
                override fun onPixelChanged(row: Int, col: Int, color: Int) {
                    // 像素变化时不需要特别处理
                }

                override fun onHistoryChanged(undoAvailable: Boolean, redoAvailable: Boolean) {
                    runOnUiThread {
                        updateUndoRedoButtons()
                    }
                }

                override fun onPixelsMoved() {

                }

                override fun onSelectionChanged(hasSelection: Boolean) {

                }

                override fun onCanvasTransformed(transformType: TransformDetailType) {

                }

                override fun onSavePixelState() {

                }

                override fun onPixelsCleared() {

                }
            }
        )

        binding.brushBtn.setOnClickListener {
            binding.pixelGrid.setErasing(false)
            binding.pixelGrid.setDrawingColor(currentColor)
            updateButtonStates()
        }

        binding.eraseBtn.setOnClickListener {
            binding.pixelGrid.setErasing(true)
            updateButtonStates()
        }

        binding.clearBtn.setOnClickListener {
            binding.pixelGrid.clearPixelGrid()
        }

        binding.toggleBorderBtn.setOnClickListener {
            showBorders = !showBorders
            binding.pixelGrid.showBorders(showBorders)
            binding.toggleBorderBtn.text = if (showBorders) "隐藏边框" else "显示边框"
        }

        binding.undoBtn.setOnClickListener {
            if (binding.pixelGrid.undo()) {
                Toast.makeText(this, "撤销上一步", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "无法撤销", Toast.LENGTH_SHORT).show()
            }
            updateUndoRedoButtons()
        }

        binding.redoBtn.setOnClickListener {
            if (binding.pixelGrid.redo()) {
                Toast.makeText(this, "重做下一步", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "无法重做", Toast.LENGTH_SHORT).show()
            }
            updateUndoRedoButtons()
        }

        binding.bitmapBtn.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("选择图片")
                .setMessage("选择获取图片方式")
                .setPositiveButton("拍照") { dialog, which ->
                    openCamera()
                }
                .setNegativeButton("从相册选择") { dialog, which ->
                    startImageCapture()
                }
                .setNeutralButton("取消") { dialog, which ->
                    dialog.dismiss()
                }
                .setOnKeyListener { dialog, keyCode, event ->
                    if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                        dialog.dismiss()
                        true
                    } else {
                        false
                    }
                }
                .setCancelable(false) // 防止点击外部取消
                .show()
        }

        binding.stopEffectBtn.setOnClickListener {
            flashManager.stopFlash()
            breathManager.stopBreath()
            clearSelection()
        }

        // 闪烁
        binding.flashBtn.setOnClickListener {
            binding.stopEffectBtn.performClick()

            val flashModeNext = when (flashManager.flashMode) {
                FlashMode.NORMAL -> {
                    FlashMode.ALTERNATING
                }

                FlashMode.ALTERNATING -> {
                    FlashMode.RANDOM
                }

                FlashMode.RANDOM -> {
                    FlashMode.WAVE
                }

                FlashMode.WAVE -> {
                    FlashMode.NORMAL
                }
            }
            flashManager.startFlash(binding.pixelGrid.getPixelColors(), flashModeNext, 100L)
        }

        // 呼吸
        binding.breathBtn.setOnClickListener {
            binding.stopEffectBtn.performClick()

            val breathModeNext = when (breathManager.breathMode) {
                BreathMode.UNIFIED -> {
                    BreathMode.SEQUENTIAL
                }

                BreathMode.SEQUENTIAL -> {
                    BreathMode.RADIAL
                }

                BreathMode.RADIAL -> {
                    BreathMode.COLOR_CYCLE
                }

                BreathMode.COLOR_CYCLE -> {
                    BreathMode.UNIFIED
                }
            }
            breathManager.startBreath(binding.pixelGrid.getPixelColors(), breathModeNext)
        }

        binding.generateBarrameBtn.setOnClickListener {
            showSimpleInputDialog()
        }

        //自由整体变动或者框选变动
        binding.boxFrameBtn.setOnClickListener {
            toggleSelectionMode()
            binding.pixelGrid.endSelection()
        }

        // 整体或者区域框选
        binding.boxChangeBtn.setOnClickListener {
            val currentDragScopeType = binding.pixelGrid.getDragScopeType()
            when (currentDragScopeType) {
                SelectionManager.DragScopeType.WHOLE -> {
                    binding.pixelGrid.setDragScopeType(SelectionManager.DragScopeType.AREA)
                    binding.boxChangeBtn.text = "框选"
                }

                SelectionManager.DragScopeType.AREA -> {
                    binding.pixelGrid.setDragScopeType(SelectionManager.DragScopeType.WHOLE)
                    binding.boxChangeBtn.text = "整体"
                }
            }
        }

        // 是否循环填充
        binding.boxCycleBtn.setOnClickListener {
            val isLoop = binding.pixelGrid.isLoopBoundaryEnabled()
            binding.pixelGrid.setLoopBoundaryEnabled(!isLoop)
            if (binding.pixelGrid.isLoopBoundaryEnabled()) {
                binding.boxCycleBtn.text = "循环填充"
            } else {
                binding.boxCycleBtn.text = "不循环填充"
            }
        }

        // 复制、移动
        binding.boxCopyBtn.setOnClickListener {
            when (binding.pixelGrid.getDragMode()) {
                DragMode.MOVE -> {
                    binding.pixelGrid.setDragMode(DragMode.COPY)
                }

                DragMode.COPY -> {
                    binding.pixelGrid.setDragMode(DragMode.TRANSFORM)
                }

                DragMode.TRANSFORM -> {
                    binding.pixelGrid.setDragMode(DragMode.MOVE)
                }
            }
            boxCopyOrMoveShowText()
        }
        // 默认展示
        boxCopyOrMoveShowText()

        // 方向
        var currentTransformType = TransformDetailType.ROTATE_CLOCKWISE
        binding.boxDireBtn.setOnClickListener {
            binding.pixelGrid.transformCanvas(currentTransformType)
            when (currentTransformType) {
                TransformDetailType.ROTATE_CLOCKWISE -> {
                    currentTransformType = TransformDetailType.ROTATE_COUNTERCLOCKWISE
                    binding.boxDireBtn.text = "顺时针旋转90度"
                }

                TransformDetailType.ROTATE_COUNTERCLOCKWISE -> {
                    currentTransformType = TransformDetailType.FLIP_HORIZONTAL
                    binding.boxDireBtn.text = "逆时针旋转90度"
                }

                TransformDetailType.FLIP_HORIZONTAL -> {
                    currentTransformType = TransformDetailType.FLIP_VERTICAL
                    binding.boxDireBtn.text = "水平翻转"
                }

                TransformDetailType.FLIP_VERTICAL -> {
                    currentTransformType = TransformDetailType.ROTATE_CLOCKWISE
                    binding.boxDireBtn.text = "垂直翻转"
                }
            }
        }

        // 背景色
        binding.backgroundColorBtn.setOnClickListener {
            // binding.pixelGrid.setRowAndColsAndBgColor(20, 20, generateRandomColor())
            binding.pixelGrid.setGridBgColor(generateRandomColor())
        }

        //*********************************其他通用配置******************************//

        val colorChangeListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentColor = Color.rgb(
                    binding.redSeekBar.progress,
                    binding.greenSeekBar.progress,
                    binding.blueSeekBar.progress
                )
                updateColorPreview()
                // pixelGrid.setDrawingColor(currentColor)
                // 只有在画笔模式下才更新颜色
                if (!binding.pixelGrid.getIsErasing()) {
                    binding.pixelGrid.setDrawingColor(currentColor)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }

        binding.redSeekBar.setOnSeekBarChangeListener(colorChangeListener)
        binding.greenSeekBar.setOnSeekBarChangeListener(colorChangeListener)
        binding.blueSeekBar.setOnSeekBarChangeListener(colorChangeListener)

        binding.brightnessSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val brightness = progress / 100f
                    val pixelColors = binding.pixelGrid.getPixelColors()
                    Log.d("亮度", "brightness:${brightness},progress:${progress}")
                    // TODO 亮度不好使，再看看
                    // brightnessOrdinaryManager.adjustBrightness(pixelColors, brightness)
                    // brightnessNormalManager.setBrightness(pixelColors, brightness)

                    // 这个还可以
                    brightnessEffectManager.applyBrightnessSafely(
                        pixelColors, brightness,
                        mode = BrightnessEffectManager.BrightnessMode.ADDITIVE,
                        includeBackGround = false
                    )
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })

        binding.exportBtn.setOnClickListener { exportArray() }
        binding.importBtn.setOnClickListener { importArray() }
        binding.gifBtn.setOnClickListener { exportGif() }
    }

    /**
     * 随机生成一个颜色
     */
    fun generateRandomColor(): Int {
        val random = Random
        val red = random.nextInt(256)
        val green = random.nextInt(256)
        val blue = random.nextInt(256)
        return Color.rgb(red, green, blue)
    }

    // 切换选择模式
    fun toggleSelectionMode() {
        val isSelectionMode = !binding.pixelGrid.isInSelectionMode()
        binding.pixelGrid.setSelectionMode(isSelectionMode)
        binding.boxFrameBtn.text = if (isSelectionMode) "可变动" else "可绘制"
    }

    // 清除选择
    fun clearSelection() {
        binding.pixelGrid.clearSelection()
    }

    // 框选时是复制还是移动
    fun boxCopyOrMoveShowText() {
        when (binding.pixelGrid.getDragMode()) {
            DragMode.MOVE -> {
                binding.boxCopyBtn.text = "移动"
            }

            DragMode.COPY -> {
                binding.boxCopyBtn.text = "复制"
            }

            DragMode.TRANSFORM -> {
                binding.boxCopyBtn.text = "自由变换"
            }
        }
    }

    private fun startExportProgressMonitor() {
        val progressDialog = ProgressDialog(this).apply {
            setTitle("导出中...")
            setMessage("正在录制动画帧")
            setProgressStyle(ProgressDialog.STYLE_HORIZONTAL)
            max = 100
            setCancelable(false)
        }
        progressDialog.show()

        val progressHandler = Handler(Looper.getMainLooper())
        val progressRunnable = object : Runnable {
            override fun run() {
                val (current, total) = FrameRecordHelper.instance.getFrameCountInfo()
                val progress = (current * 100 / total).coerceAtMost(100)
                progressDialog.progress = progress

                if (progress < 100) {
                    progressHandler.postDelayed(this, 100)
                } else {
                    progressDialog.dismiss()
                }
            }
        }
        progressHandler.post(progressRunnable)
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

    /**
     * 生成字幕
     */
    private fun generateFrames(text: String) {
        // barrameManager.setGridSize(rows)
        // val currentFrames = barrameManager.generateFrames(
        //     text, currentColor,
        //     binding.pixelGrid.getGridBgColor()
        // )
        // // currentFrameIndex = 0

        // binding.pixelGrid.setPixelColors(currentFrames[0])

        // showCurrentFrame()


        //   val manager = CharDotMatrix14Builder(this)
        //   val array = manager.build(text, currentColor, bgColor)
        //   if (!array.isNullOrEmpty()) {
        //       binding.pixelGrid.setPixelColors(array)
        //       Toast.makeText(this, "生成 ${array.size} 帧", Toast.LENGTH_SHORT).show()
        //   }


        val manager = CharDotMatrix12Builder(this)
        val array = manager.getAutoDotMatrix12(text, currentColor, bgColor)
        if (!array.isNullOrEmpty()) {
            binding.pixelGrid.setPixelColors(array)
            Toast.makeText(this, "生成 ${array.size} 帧", Toast.LENGTH_SHORT).show()
        }
    }


//    private fun showNextFrame() {
//        if (currentFrames.isEmpty()) return
//        currentFrameIndex = (currentFrameIndex + 1) % currentFrames.size
//        showCurrentFrame()
//    }
//
//    private fun showPrevFrame() {
//        if (currentFrames.isEmpty()) return
//        currentFrameIndex = if (currentFrameIndex == 0) currentFrames.size - 1 else currentFrameIndex - 1
//        showCurrentFrame()
//    }

    private fun showCurrentFrame() {
        //  binding.pixelGrid.setPixelColors(currentFrames[currentFrameIndex])
    }


    private fun updateColorPreview() {
        binding.colorPreview.setBackgroundColor(currentColor)
    }

    private fun updateButtonStates() {
        binding.brushBtn.isActivated = !binding.pixelGrid.getIsErasing()
        binding.eraseBtn.isActivated = binding.pixelGrid.getIsErasing()

        // 更新按钮背景色以显示状态
        val activeColor = ContextCompat.getColor(this, android.R.color.holo_blue_light)
        val inactiveColor = ContextCompat.getColor(this, android.R.color.transparent)

        binding.brushBtn.setBackgroundColor(if (!binding.pixelGrid.getIsErasing()) activeColor else inactiveColor)
        binding.eraseBtn.setBackgroundColor(if (binding.pixelGrid.getIsErasing()) activeColor else inactiveColor)

    }

    private fun exportArray() {
        val colors = binding.pixelGrid.getPixelColors()
        val canvasRows = binding.pixelGrid.getRow()
        val canvasCols = binding.pixelGrid.getCols()

        val arrayString = StringBuilder()

        // 添加注释说明尺寸
        arrayString.append("// 画布尺寸：${canvasRows}行 × ${canvasCols}列\n")
        arrayString.append("// 总像素数：${colors.size}\n")
        arrayString.append("[\n")

        // 按行分组输出，便于阅读
        for (row in 0 until canvasRows) {
            arrayString.append("  // 第${row}行\n  ")
            for (col in 0 until canvasCols) {
                val index = row * canvasCols + col
                if (index < colors.size) {
                    val rgb = colors[index]
                    arrayString.append("[${rgb[0]}, ${rgb[1]}, ${rgb[2]}]")
                } else {
                    arrayString.append("[0, 0, 0]")
                }

                if (col < canvasCols - 1) arrayString.append(", ")
            }
            if (row < canvasRows - 1) arrayString.append(",\n")
        }
        arrayString.append("\n]")

        // 显示提示
        Toast.makeText(this, "数组已导出到控制台", Toast.LENGTH_LONG).show()
        println(arrayString.toString())

        // 分享数组内容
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
        val testArray = Array(rows * cols) { IntArray(3) }
        for (i in 0 until rows * cols) {
            testArray[i] = intArrayOf(
                (i * 20) % 256,
                (i * 20) % 256,
                ((i) * 10) % 256
            )
        }

        binding.pixelGrid.setPixelColors(testArray)
    }


    private fun exportGif() {
        val colors = binding.pixelGrid.getPixelColors()
        val rows = binding.pixelGrid.getRow()
        val cols = binding.pixelGrid.getCols()

        val bitmap = Bitmap.createBitmap(cols, rows, Bitmap.Config.ARGB_8888)

        // 简化的转换逻辑
        for (i in colors.indices) {
            val row = i / cols
            val col = i % cols
            val rgb = colors[i]
            bitmap.setPixel(col, row, Color.rgb(rgb[0], rgb[1], rgb[2]))
        }

        try {
            val gifEncoder = GifEncoder()
            val file = File(getExternalFilesDir(null), "pixel_art_${System.currentTimeMillis()}.gif")
            gifEncoder.init(cols, rows, file.absolutePath, GifEncoder.EncodingType.ENCODING_TYPE_NORMAL_LOW_MEMORY)
            gifEncoder.encodeFrame(bitmap, 100)
            gifEncoder.close()

            Toast.makeText(this, "GIF 已保存: ${file.name}", Toast.LENGTH_LONG).show()

            // 可选：在Log中显示文件路径
            Log.d("ExportGIF", "文件保存路径: ${file.absolutePath}")

        } catch (e: Exception) {
            Toast.makeText(this, "保存GIF失败", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun updateUndoRedoButtons() {
        // 更新撤销和重做按钮状态
        binding.undoBtn.isEnabled = binding.pixelGrid.canUndo()
        binding.redoBtn.isEnabled = binding.pixelGrid.canRedo()

        // 设置按钮透明度以显示可用状态
        binding.undoBtn.alpha = if (binding.pixelGrid.canUndo()) 1.0f else 0.5f
        binding.redoBtn.alpha = if (binding.pixelGrid.canRedo()) 1.0f else 0.5f
    }

    /**
     *注册ActivityResultLauncher来处理结果,选择图片/拍照
     * 这个要在activity的onCreate中创建
     */
    private fun initSelectPicLaunch() {
        selectImageLauncher = registerForActivityResult<Intent, ActivityResult>(
            ActivityResultContracts.StartActivityForResult(),
        ) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                var imgFile: File? = null
                if (selectOpenCamera) {
                    val photo: Bitmap? = result.data!!.getParcelableExtra<Bitmap>("data")
                    val img = FileUtil.getFileFromBitmap(this, photo)
                    imgFile = img
                } else {
                    // 图片的Uri
                    val imageUri = result.data!!.data
                    imageUri?.let {
                        val path = FileUtil.getFileAbsolutePath(this, it)
                        imgFile = File(path)
                        if (!FileSizeUtil.isSatisfyUpload(imgFile)) {
                            val bitmap = BitmapUtil.getBitmapFormUri(this, it)
                            imgFile = FileUtil.getFileFromBitmap(this, bitmap)
                        }
                        //resultBitmap = BitmapFactory.decodeFile(path)
                    } ?: let {
                        toast("图片有误")
                        return@registerForActivityResult
                    }
                }
                if (imgFile == null) {
                    toast("没找到文件")
                    return@registerForActivityResult
                }

                val pixelArray = BitmapToArrayConverter.processCameraPhoto(this, imgFile!!, rows, cols)
                binding.pixelGrid.setPixelColors(pixelArray)

                // this.onImageObtain(imgFile!!)
            } else {
                toast("没找到图片")
            }
        }
    }


    fun toast(msg: String?) {
        Toast.makeText(this, "${msg}", Toast.LENGTH_SHORT).show()
    }


    /**
     * 打开相机
     */
    protected fun openCamera() {
        checkRequestPermission(getOpenCameraPermission(), "相机") { agreeList: List<String?>, isAllAgree: Boolean ->
            if (!isAllAgree) {
            }
            if (agreeList.contains(Manifest.permission.CAMERA)) {
                selectOpenCamera = true
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                selectImageLauncher?.launch(intent)
            }
        }
    }


    /**
     * 开始图片选择
     */
    protected fun startImageCapture() {
        checkRequestPermission(getReadWriteImagePermission(), "相册") { agreeList: List<String?>?, isAllAgree: Boolean ->
            val intent = Intent(Intent.ACTION_PICK)
            intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
            try {
                selectOpenCamera = false
                selectImageLauncher?.launch(intent)
            } catch (e: Exception) {
            }
        }
    }

    /**
     * 请求权限入口
     * permissionSpec：权限说明，申请时可以展示在顶部弹框中
     */
    protected fun checkRequestPermission(permissions: Array<String>?, permissionSpec: String?, callback: OnRequestPermissionCallback) {
        XXPermissions.with(this)
            .unchecked() // 设置不触发错误检测机制（局部设置），全部设置了，避免报错
            //.interceptor(PermissionInterceptor(permissionSpec)) // 权限使用说明的描述
            .permission(permissions)
            .request(
                object : OnPermissionCallback {
                    override fun onGranted(list: List<String>, isAllAgree: Boolean) {
                        callback.onGranted(list, isAllAgree)
                    }

                    override fun onDenied(permissions: List<String>, doNotAskAgain: Boolean) {
                        super.onDenied(permissions, doNotAskAgain)
                        callback.onDenied(permissions, doNotAskAgain)
                    }
                },
            )
    }


    override fun onDestroy() {
        super.onDestroy()
        flashManager.stopFlash()
        breathManager.stopBreath()
    }
}