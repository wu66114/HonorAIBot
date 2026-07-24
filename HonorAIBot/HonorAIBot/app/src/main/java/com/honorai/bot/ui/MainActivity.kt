package com.honorai.bot.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.honorai.bot.HonorAIBotApp
import com.honorai.bot.R
import com.honorai.bot.service.BotForegroundService
import com.honorai.bot.service.GameAccessibilityService

/**
 * 主界面 - AI控制面板
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvHero: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnSelectHero: Button
    private lateinit var btnSettings: Button

    private var isRunning: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
        updateUI()
    }

    private fun initViews() {
        tvStatus = findViewById(R.id.tv_status)
        tvHero = findViewById(R.id.tv_hero)
        btnStart = findViewById(R.id.btn_start)
        btnStop = findViewById(R.id.btn_stop)
        btnSelectHero = findViewById(R.id.btn_select_hero)
        btnSettings = findViewById(R.id.btn_settings)
    }

    private fun setupListeners() {
        // 启动AI
        btnStart.setOnClickListener {
            if (!checkAccessibilityPermission()) {
                requestAccessibilityPermission()
                return@setOnClickListener
            }

            startBot()
        }

        // 停止AI
        btnStop.setOnClickListener {
            stopBot()
        }

        // 选择英雄
        btnSelectHero.setOnClickListener {
            val intent = Intent(this, HeroSelectActivity::class.java)
            startActivity(intent)
        }

        // 设置
        btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * 检查无障碍权限
     */
    private fun checkAccessibilityPermission(): Boolean {
        val service = GameAccessibilityService.instance
        if (service != null && service.isReady()) return true

        // 检查系统无障碍设置
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""

        return enabledServices.contains(packageName)
    }

    /**
     * 请求无障碍权限
     */
    private fun requestAccessibilityPermission() {
        Toast.makeText(this, "请开启无障碍服务权限", Toast.LENGTH_LONG).show()
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    /**
     * 启动AI
     */
    private fun startBot() {
        val service = GameAccessibilityService.instance
        if (service == null || !service.isReady()) {
            Toast.makeText(this, "无障碍服务未连接,请先开启", Toast.LENGTH_SHORT).show()
            requestAccessibilityPermission()
            return
        }

        val heroName = when (HonorAIBotApp.instance.botConfig.selectedHero) {
            "kuangtie" -> "狂铁"
            "caocao" -> "曹操"
            "nezha" -> "哪吒"
            else -> "未选择"
        }

        if (heroName == "未选择") {
            Toast.makeText(this, "请先选择英雄", Toast.LENGTH_SHORT).show()
            return
        }

        service.startBot()
        BotForegroundService.start(this)

        isRunning = true
        updateUI()
        Toast.makeText(this, "AI已启动 - 英雄: $heroName", Toast.LENGTH_SHORT).show()
    }

    /**
     * 停止AI
     */
    private fun stopBot() {
        val service = GameAccessibilityService.instance
        service?.stopBot()
        BotForegroundService.stop(this)

        isRunning = false
        updateUI()
        Toast.makeText(this, "AI已停止", Toast.LENGTH_SHORT).show()
    }

    /**
     * 更新UI状态
     */
    private fun updateUI() {
        val app = HonorAIBotApp.instance
        val heroName = when (app.botConfig.selectedHero) {
            "kuangtie" -> "狂铁"
            "caocao" -> "曹操"
            "nezha" -> "哪吒"
            else -> "未选择"
        }

        tvHero.text = "当前英雄: $heroName"

        if (isRunning) {
            tvStatus.text = "● 运行中"
            tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_light, null))
            btnStart.isEnabled = false
            btnStop.isEnabled = true
        } else {
            tvStatus.text = "○ 待机"
            tvStatus.setTextColor(resources.getColor(android.R.color.darker_gray, null))
            btnStart.isEnabled = true
            btnStop.isEnabled = false
        }
    }

    override fun onResume() {
        super.onResume()
        // 检查无障碍服务状态
        if (GameAccessibilityService.instance == null || !GameAccessibilityService.instance!!.isReady()) {
            Toast.makeText(this, "请开启无障碍服务以使用AI功能", Toast.LENGTH_SHORT).show()
        }
        updateUI()
    }
}