package com.infinitystairs.bot

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val projectionLauncher =
        registerForActivityResultCompat { resultCode, data ->
            if (resultCode == RESULT_OK && data != null) {
                val serviceIntent = Intent(this, CaptureService::class.java).apply {
                    action = CaptureService.ACTION_START
                    putExtra(CaptureService.EXTRA_RESULT_CODE, resultCode)
                    putExtra(CaptureService.EXTRA_DATA, data)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
                else startService(serviceIntent)
                status.text = "Захват экрана запущен. Анализатор пока в тестовом каркасе."
            } else {
                status.text = "Разрешение на захват экрана не выдано."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 10)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "INFINITY STAIRS BOT"
            textSize = 23f
        }
        status = TextView(this).apply {
            text = "Готов. Сначала включи службу специальных возможностей."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        val accessibility = Button(this).apply {
            text = "Открыть настройки специальных возможностей"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val capture = Button(this).apply {
            text = "Разрешить захват экрана"
            setOnClickListener {
                val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                projectionLauncher.launch(manager.createScreenCaptureIntent())
            }
        }
        val stop = Button(this).apply {
            text = "Остановить захват"
            setOnClickListener {
                startService(Intent(this@MainActivity, CaptureService::class.java).setAction(CaptureService.ACTION_STOP))
                status.text = "Остановка запрошена."
            }
        }
        val test = TextView(this).apply {
            text = "\nРежим: TEST / касания отключены\nСкорость: MAX AUTO (будет включена после проверки распознавания)\n\nВажно: приложение пока не нажимает игровые кнопки. На этом этапе проверяем сборку, системный захват и стабильность получения кадров."
            textSize = 14f
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(accessibility)
        layout.addView(capture)
        layout.addView(stop)
        layout.addView(test)
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    // Activity Result API без AndroidX: небольшой совместимый launcher через onActivityResult.
    private fun registerForActivityResultCompat(callback: (Int, Intent?) -> Unit): ProjectionLauncher {
        projectionCallback = callback
        return ProjectionLauncher { intent -> startActivityForResult(intent, REQUEST_CAPTURE) }
    }

    private var projectionCallback: ((Int, Intent?) -> Unit)? = null

    @Deprecated("Legacy result callback used to keep the starter project dependency-free")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CAPTURE) projectionCallback?.invoke(resultCode, data)
    }

    private class ProjectionLauncher(val launchBlock: (Intent) -> Unit) {
        fun launch(intent: Intent) = launchBlock(intent)
    }

    companion object { private const val REQUEST_CAPTURE = 4102 }
}
