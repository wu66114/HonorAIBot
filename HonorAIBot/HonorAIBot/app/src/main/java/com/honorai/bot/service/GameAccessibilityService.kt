package com.honorai.bot.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.honorai.bot.HonorAIBotApp
import com.honorai.bot.core.*

/**
 * 游戏无障碍服务 - AI操作的核心执行器
 *
 * 功能:
 * - 监听游戏界面变化
 * - 通过dispatchGesture模拟点击/滑动
 * - 执行AI决策的动作
 */
class GameAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "GameA11yService"

        // 王者荣耀屏幕坐标 (基于 1080x2400, 需根据实际分辨率缩放)
        // 这些坐标是虚拟按键位置
        const val BTN_ATTACK_X = 970f      // 普攻按钮
        const val BTN_ATTACK_Y = 1900f
        const val BTN_SKILL_1_X = 730f     // 1技能
        const val BTN_SKILL_1_Y = 2000f
        const val BTN_SKILL_2_X = 850f     // 2技能
        const val BTN_SKILL_2_Y = 1800f
        const val BTN_SKILL_3_X = 970f     // 大招
        const val BTN_SKILL_3_Y = 1600f
        const val BTN_SKILL_4_X = 1090f    // 召唤师技能
        const val BTN_SKILL_4_Y = 1750f
        const val BTN_MOVE_BASE_X = 300f   // 移动摇杆中心
        const val BTN_MOVE_BASE_Y = 1900f
        const val BTN_RECALL_X = 540f      // 回城
        const val BTN_RECALL_Y = 1550f
        const val BTN_BUY_X = 50f          // 装备商店
        const val BTN_BUY_Y = 1200f

        // 摇杆最大偏移
        const val JOYSTICK_MAX_OFFSET = 120f

        @Volatile
        var instance: GameAccessibilityService? = null
            private set
    }

    private lateinit var app: HonorAIBotApp
    private var isServiceActive: Boolean = false

    // 分辨率缩放比例
    private var scaleX: Float = 1f
    private var scaleY: Float = 1f

    // 决策循环
    private var decisionLoop: Thread? = null
    @Volatile
    private var loopRunning: Boolean = false

    override fun onCreate() {
        super.onCreate()
        app = HonorAIBotApp.instance
        instance = this

        // 计算分辨率缩放
        val displayMetrics = resources.displayMetrics
        scaleX = displayMetrics.widthPixels / HonorAIBotApp.SCREEN_WIDTH.toFloat()
        scaleY = displayMetrics.heightPixels / HonorAIBotApp.SCREEN_HEIGHT.toFloat()

        Log.i(TAG, "Service created, scaleX=$scaleX, scaleY=$scaleY, " +
            "screen=${displayMetrics.widthPixels}x${displayMetrics.heightPixels}")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceActive = true
        Log.i(TAG, "Accessibility service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        // 检测是否在王者荣耀中
        val pkg = event.packageName?.toString() ?: return
        if (pkg != HonorAIBotApp.GAME_PACKAGE) return

        // 检测游戏阶段变化
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                detectGamePhase(event)
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                // 分析屏幕内容更新状态
                analyzeScreenContent(event)
            }
        }
    }

    /**
     * 检测当前游戏阶段
     */
    private fun detectGamePhase(event: AccessibilityEvent) {
        val className = event.className?.toString() ?: return

        when {
            className.contains("Loading") -> {
                app.gameState.setPhase(GameState.GamePhase.LOADING_SCREEN)
            }
            className.contains("Home") || className.contains("Lobby") -> {
                app.gameState.setPhase(GameState.GamePhase.IN_LOBBY)
            }
            className.contains("Select") || className.contains("BanPick") -> {
                app.gameState.setPhase(GameState.GamePhase.HERO_SELECT)
            }
            className.contains("Game") || className.contains("Battle") -> {
                app.gameState.setPhase(GameState.GamePhase.IN_GAME)
            }
        }
    }

    /**
     * 分析屏幕内容 (简化版 - 实际需要用OpenCV做图像识别)
     */
    private fun analyzeScreenContent(event: AccessibilityEvent) {
        // 这里可以通过分析AccessibilityNodeInfo来获取部分信息
        // 但游戏画面大部分是SurfaceView, 节点信息有限
        // 完整实现需要截图+OpenCV图像识别

        val root = rootInActiveWindow ?: return

        try {
            // 遍历节点寻找有用信息
            traverseNode(root)
        } finally {
            root.recycle()
        }
    }

    private fun traverseNode(node: android.view.accessibility.AccessibilityNodeInfo?, depth: Int = 0) {
        node ?: return
        if (depth > 5) return  // 限制深度

        try {
            // 检测血量 (通过进度条等控件)
            val text = node.text?.toString() ?: ""
            val desc = node.contentDescription?.toString() ?: ""

            if (text.isNotEmpty() && depth < 3) {
                // 解析血量百分比等信息
                parseGameInfo(text, desc)
            }

            for (i in 0 until node.childCount) {
                traverseNode(node.getChild(i), depth + 1)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Traverse error: ${e.message}")
        }
    }

    /**
     * 解析游戏信息 (简化版)
     */
    private fun parseGameInfo(text: String, desc: String) {
        // 实际实现中这里会解析:
        // - 血量百分比
        // - 技能冷却状态
        // - 金币数量
        // - 小地图信息
        // 需要配合图像识别才能准确获取
    }

    override fun onInterrupt() {
        isServiceActive = false
        stopDecisionLoop()
        Log.w(TAG, "Accessibility service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceActive = false
        stopDecisionLoop()
        instance = null
        Log.i(TAG, "Service destroyed")
    }

    // ========== AI决策循环 ==========

    /**
     * 启动AI决策循环
     */
    fun startBot() {
        if (loopRunning) return

        loopRunning = true
        app.gameState.reset()

        decisionLoop = Thread({
            Log.i(TAG, "Decision loop started")
            val strategy = app.botConfig.getHeroStrategy()
            Log.i(TAG, "Using hero strategy: ${strategy.heroName}")

            while (loopRunning && isServiceActive) {
                try {
                    runDecisionCycle(strategy)
                    Thread.sleep(app.botConfig.responseSpeedMs)
                } catch (e: InterruptedException) {
                    break
                } catch (e: Exception) {
                    Log.e(TAG, "Decision error: ${e.message}", e)
                }
            }
            Log.i(TAG, "Decision loop ended")
        }, "BotDecisionLoop")

        decisionLoop?.start()
    }

    /**
     * 停止AI决策循环
     */
    fun stopBot() {
        stopDecisionLoop()
    }

    private fun stopDecisionLoop() {
        loopRunning = false
        decisionLoop?.interrupt()
        decisionLoop = null
    }

    /**
     * 单次决策循环
     */
    private fun runDecisionCycle(strategy: HeroStrategy) {
        val state = app.gameState
        val config = app.botConfig

        // 仅在游戏中且未死亡时操作
        if (state.phase != GameState.GamePhase.IN_GAME) return
        if (state.hpPercent <= 0) return

        // 获取AI决策
        val actions = strategy.decideActions(state, config)

        // 执行动作
        for (action in actions) {
            if (!loopRunning) break
            executeAction(action)
            Thread.sleep(50)  // 动作间隔
        }
    }

    /**
     * 执行单个游戏动作 - 通过手势模拟
     */
    private fun executeAction(action: GameAction) {
        when (action) {
            is GameAction.Attack -> {
                tapScaled(BTN_ATTACK_X, BTN_ATTACK_Y, 80)
            }

            is GameAction.UseSkill -> {
                val (x, y) = getSkillButtonPos(action.slot)
                tapScaled(x, y, 100)
                Log.d(TAG, "Skill: ${action.slot} at ($x, $y)")
            }

            is GameAction.Move -> {
                // 移动摇杆
                val angle = Math.atan2(action.directionY.toDouble(), action.directionX.toDouble())
                val distance = Math.min(
                    Math.sqrt((action.directionX * action.directionX + action.directionY * action.directionY).toDouble()),
                    1.0
                ) * JOYSTICK_MAX_OFFSET
                val offsetX = (Math.cos(angle) * distance).toFloat()
                val offsetY = (Math.sin(angle) * distance).toFloat()
                swipeScaled(
                    BTN_MOVE_BASE_X, BTN_MOVE_BASE_Y,
                    BTN_MOVE_BASE_X + offsetX, BTN_MOVE_BASE_Y + offsetY,
                    300
                )
            }

            is GameAction.Retreat -> {
                // 向后移动
                swipeScaled(
                    BTN_MOVE_BASE_X, BTN_MOVE_BASE_Y,
                    BTN_MOVE_BASE_X, BTN_MOVE_BASE_Y + JOYSTICK_MAX_OFFSET,
                    500
                )
            }

            is GameAction.Recall -> {
                tapScaled(BTN_RECALL_X, BTN_RECALL_Y, 2000)
            }

            is GameAction.BuyItem -> {
                // 打开商店买装备 (简化)
                tapScaled(BTN_BUY_X, BTN_BUY_Y, 100)
                Thread.sleep(500)
                // 点击推荐装备
                tapScaled(540f, 1800f, 100)
                // 关闭商店
                tapScaled(1000f, 100f, 100)
            }

            is GameAction.Wait -> {
                // 什么都不做
            }
        }
    }

    /**
     * 获取技能按钮坐标
     */
    private fun getSkillButtonPos(slot: SkillSlot): Pair<Float, Float> {
        return when (slot) {
            SkillSlot.SKILL_1 -> Pair(BTN_SKILL_1_X, BTN_SKILL_1_Y)
            SkillSlot.SKILL_2 -> Pair(BTN_SKILL_2_X, BTN_SKILL_2_Y)
            SkillSlot.SKILL_3 -> Pair(BTN_SKILL_3_X, BTN_SKILL_3_Y)
            SkillSlot.SKILL_4 -> Pair(BTN_SKILL_4_X, BTN_SKILL_4_Y)
        }
    }

    // ========== 手势执行方法 ==========

    /**
     * 点击 (带缩放)
     */
    private fun tapScaled(x: Float, y: Float, durationMs: Long = 50) {
        val px = x * scaleX
        val py = y * scaleY
        tap(px, py, durationMs)
    }

    /**
     * 点击
     */
    private fun tap(x: Float, y: Float, durationMs: Long = 50) {
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x, y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()

        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                // 点击完成
            }
            override fun onCancelled(gestureDescription: GestureDescription?) {
                Log.w(TAG, "Tap cancelled at ($x, $y)")
            }
        }, null)
    }

    /**
     * 滑动 (带缩放)
     */
    private fun swipeScaled(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long) {
        val sx = startX * scaleX
        val sy = startY * scaleY
        val ex = endX * scaleX
        val ey = endY * scaleY
        swipe(sx, sy, ex, ey, durationMs)
    }

    /**
     * 滑动
     */
    private fun swipe(sx: Float, sy: Float, ex: Float, ey: Float, durationMs: Long) {
        val path = Path().apply {
            moveTo(sx, sy)
            lineTo(ex, ey)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()

        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {}
            override fun onCancelled(gestureDescription: GestureDescription?) {}
        }, null)
    }

    /**
     * 长按
     */
    private fun longPress(x: Float, y: Float, durationMs: Long) {
        val path = Path().apply {
            moveTo(x * scaleX, y * scaleY)
            lineTo(x * scaleX, y * scaleY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        dispatchGesture(gesture, null, null)
    }

    /**
     * 检查服务是否就绪
     */
    fun isReady(): Boolean {
        return isServiceActive && instance != null
    }
}