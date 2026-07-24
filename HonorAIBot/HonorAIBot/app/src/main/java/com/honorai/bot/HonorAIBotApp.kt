package com.honorai.bot

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.honorai.bot.core.BotConfig
import com.honorai.bot.core.GameState

/**
 * 王者AI助手 Application
 * 全局初始化配置和游戏状态
 */
class HonorAIBotApp : Application() {

    companion object {
        lateinit var instance: HonorAIBotApp
            private set

        // 游戏包名
        const val GAME_PACKAGE = "com.tencent.tmgp.sgame"

        // 屏幕坐标常量 (基于 1080x2400 分辨率, 实际使用时需要自适应)
        const val SCREEN_WIDTH = 1080
        const val SCREEN_HEIGHT = 2400
    }

    lateinit var prefs: SharedPreferences
        private set

    lateinit var botConfig: BotConfig
        private set

    lateinit var gameState: GameState
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        prefs = getSharedPreferences("honor_ai_prefs", Context.MODE_PRIVATE)
        botConfig = BotConfig(prefs)
        gameState = GameState()

        // 初始化日志
        android.util.Log.i("HonorAIBot", "Application initialized")
    }
}