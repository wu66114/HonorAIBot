package com.honorai.bot.ui

import android.os.Bundle
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.honorai.bot.HonorAIBotApp
import com.honorai.bot.R
import com.honorai.bot.core.BotConfig

/**
 * 设置界面
 */
class SettingsActivity : AppCompatActivity() {

    // 开关
    private lateinit var swAutoSkill: Switch
    private lateinit var swAutoMove: Switch
    private lateinit var swAutoBuy: Switch
    private lateinit var swLowHpRetreat: Switch

    // 滑动条
    private lateinit var sbResponseSpeed: SeekBar
    private lateinit var sbLowHpThreshold: SeekBar
    private lateinit var sbSkillChance: SeekBar

    // 数值显示
    private lateinit var tvResponseSpeed: TextView
    private lateinit var tvLowHpThreshold: TextView
    private lateinit var tvSkillChance: TextView

    private lateinit var app: HonorAIBotApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        app = HonorAIBotApp.instance

        initViews()
        loadSettings()
        setupListeners()
    }

    private fun initViews() {
        swAutoSkill = findViewById(R.id.sw_auto_skill)
        swAutoMove = findViewById(R.id.sw_auto_move)
        swAutoBuy = findViewById(R.id.sw_auto_buy)
        swLowHpRetreat = findViewById(R.id.sw_low_hp_retreat)

        sbResponseSpeed = findViewById(R.id.sb_response_speed)
        sbLowHpThreshold = findViewById(R.id.sb_low_hp_threshold)
        sbSkillChance = findViewById(R.id.sb_skill_chance)

        tvResponseSpeed = findViewById(R.id.tv_response_speed)
        tvLowHpThreshold = findViewById(R.id.tv_low_hp_threshold)
        tvSkillChance = findViewById(R.id.tv_skill_chance)
    }

    private fun loadSettings() {
        val config = app.botConfig

        swAutoSkill.isChecked = config.autoSkill
        swAutoMove.isChecked = config.autoMove
        swAutoBuy.isChecked = config.autoBuy
        swLowHpRetreat.isChecked = config.lowHpRetreat

        // 响应速度: 50ms ~ 1000ms (进度0~95, 值=1000-进度*10)
        sbResponseSpeed.progress = ((1000 - config.responseSpeedMs) / 10).toInt().coerceIn(0, 95)
        tvResponseSpeed.text = "${config.responseSpeedMs}ms"

        // 低血量阈值: 10% ~ 50%
        sbLowHpThreshold.progress = config.lowHpThreshold
        tvLowHpThreshold.text = "${config.lowHpThreshold}%"

        // 技能释放概率: 30% ~ 100%
        sbSkillChance.progress = config.skillChance - 30
        tvSkillChance.text = "${config.skillChance}%"
    }

    private fun setupListeners() {
        swAutoSkill.setOnCheckedChangeListener { _, checked ->
            app.botConfig.autoSkill = checked
        }
        swAutoMove.setOnCheckedChangeListener { _, checked ->
            app.botConfig.autoMove = checked
        }
        swAutoBuy.setOnCheckedChangeListener { _, checked ->
            app.botConfig.autoBuy = checked
        }
        swLowHpRetreat.setOnCheckedChangeListener { _, checked ->
            app.botConfig.lowHpRetreat = checked
        }

        sbResponseSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val speed = (1000 - progress * 10).toLong().coerceIn(50, 1000)
                tvResponseSpeed.text = "${speed}ms"
                if (fromUser) app.botConfig.responseSpeedMs = speed
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbLowHpThreshold.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val threshold = progress.coerceIn(10, 50)
                tvLowHpThreshold.text = "$threshold%"
                if (fromUser) app.botConfig.lowHpThreshold = threshold
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbSkillChance.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val chance = (progress + 30).coerceIn(30, 100)
                tvSkillChance.text = "$chance%"
                if (fromUser) app.botConfig.skillChance = chance
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }
}