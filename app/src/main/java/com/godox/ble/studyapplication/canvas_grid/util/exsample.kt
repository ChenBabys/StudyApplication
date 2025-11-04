package com.godox.ble.studyapplication.canvas_grid.util


/**
 * Author: ChenBabys
 * Date: 2025/11/4
 * Description:
 */
//class MainActivity : AppCompatActivity() {
//    private lateinit var gridView: PixelGridView
//    private lateinit var flashManager: ExportableFlashEffectManager
//    private lateinit var breathManager: ExportableBreathEffectManager
//    private lateinit var effectExporter: EffectExporter
//    private var currentColors: Array<Array<IntArray>>? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_main)
//
//        gridView = findViewById(R.id.pixelGridView)
//        flashManager = ExportableFlashEffectManager(gridView)
//        breathManager = ExportableBreathEffectManager(gridView)
//        effectExporter = EffectExporter()
//
//        setupExportButtons()
//    }
//
//    private fun setupExportButtons() {
//        // 带导出的闪烁效果
//        findViewById<Button>(R.id.btnFlashWithExport).setOnClickListener {
//            currentColors?.let { colors ->
//                flashManager.startFlash(colors, enableExport = true)
//
//                // 显示导出进度
//                startExportProgressMonitor()
//            }
//        }
//
//        // 带导出的呼吸效果
//        findViewById<Button>(R.id.btnBreathWithExport).setOnClickListener {
//            currentColors?.let { colors ->
//                breathManager.startBreath(colors, enableExport = true, targetFrames = 60)
//
//                // 显示导出进度
//                startExportProgressMonitor()
//            }
//        }
//
//        // 停止并导出
//        findViewById<Button>(R.id.btnStopAndExport).setOnClickListener {
//            stopAndExportEffects()
//        }
//
//        // 导出为文件
//        findViewById<Button>(R.id.btnExportToFile).setOnClickListener {
//            exportToFile()
//        }
//    }
//
//    private fun startExportProgressMonitor() {
//        val progressDialog = ProgressDialog(this).apply {
//            setTitle("导出中...")
//            setMessage("正在录制动画帧")
//            setProgressStyle(ProgressDialog.STYLE_HORIZONTAL)
//            max = 100
//            setCancelable(false)
//        }
//        progressDialog.show()
//
//        val progressHandler = Handler(Looper.getMainLooper())
//        val progressRunnable = object : Runnable {
//            override fun run() {
//                val (current, total) = flashManager.getExportProgress()
//                val progress = (current * 100 / total).coerceAtMost(100)
//                progressDialog.progress = progress
//
//                if (progress < 100) {
//                    progressHandler.postDelayed(this, 100)
//                } else {
//                    progressDialog.dismiss()
//                }
//            }
//        }
//        progressHandler.post(progressRunnable)
//    }
//
//    private fun stopAndExportEffects() {
//        // 停止效果并获取帧数据
//        val flashFrames = flashManager.stopAndExport()
//        val breathFrames = breathManager.stopAndExport()
//
//        // 显示导出选项
//        showExportOptions(flashFrames + breathFrames)
//    }
//
//    private fun showExportOptions(frames: List<Array<Array<IntArray>>>) {
//        val items = arrayOf("导出为JSON", "导出为CSV", "保存到文件", "分享")
//
//        AlertDialog.Builder(this)
//            .setTitle("导出选项")
//            .setItems(items) { dialog, which ->
//                when (which) {
//                    0 -> exportAsJson(frames)
//                    1 -> exportAsCsv(frames)
//                    2 -> saveToFile(frames)
//                    3 -> shareExport(frames)
//                }
//            }
//            .setNegativeButton("取消", null)
//            .show()
//    }
//
//    private fun exportAsJson(frames: List<Array<Array<IntArray>>>) {
//        val json = effectExporter.exportToCompactJson(frames)
//
//        // 显示JSON预览
//        AlertDialog.Builder(this)
//            .setTitle("JSON导出")
//            .setMessage("共${frames.size}帧\n前1000字符:\n${json.take(1000)}...")
//            .setPositiveButton("复制") { _, _ ->
//                copyToClipboard(json)
//                Toast.makeText(this, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
//            }
//            .setNegativeButton("关闭", null)
//            .show()
//    }
//
//    private fun exportAsCsv(frames: List<Array<Array<IntArray>>>) {
//        val csv = effectExporter.exportToCsv(frames)
//        copyToClipboard(csv)
//        Toast.makeText(this, "CSV已复制到剪贴板", Toast.LENGTH_SHORT).show()
//    }
//
//    private fun saveToFile(frames: List<Array<Array<IntArray>>>) {
//        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
//        val file = effectExporter.saveToFile(this, frames, "animation_$timestamp", "json")
//
//        Toast.makeText(this, "已保存到: ${file.absolutePath}", Toast.LENGTH_LONG).show()
//    }
//
//    private fun shareExport(frames: List<Array<Array<IntArray>>>) {
//        val json = effectExporter.exportToCompactJson(frames)
//        val shareIntent = Intent().apply {
//            action = Intent.ACTION_SEND
//            type = "text/plain"
//            putExtra(Intent.EXTRA_TEXT, json)
//            putExtra(Intent.EXTRA_SUBJECT, "像素动画导出")
//        }
//        startActivity(Intent.createChooser(shareIntent, "分享动画数据"))
//    }
//
//    private fun copyToClipboard(text: String) {
//        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
//        val clip = ClipData.newPlainText("像素动画数据", text)
//        clipboard.setPrimaryClip(clip)
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        flashManager.stopAndExport()
//        breathManager.stopBreath()
//    }
//}