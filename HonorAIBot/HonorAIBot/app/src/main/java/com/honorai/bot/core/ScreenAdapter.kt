package com.honorai.bot.core

import android.content.Context
import android.content.res.Resources
import android.util.DisplayMetrics
import android.view.WindowManager

/**
 * 屏幕适配工具 - 将基准坐标(1080x2400)适配到实际屏幕
 */
class ScreenAdapter(context: Context) {

    companion object {
        // 设计基准分辨率
        const val BASE_WIDTH = 1080f
        const val BASE_HEIGHT = 2400f
    }

    private val displayMetrics: DisplayMetrics = DisplayMetrics()

    // 缩放比例
    var scaleX: Float = 1f
        private set
    var scaleY: Float = 1f
        private set

    // 实际屏幕
    var screenWidth: Int = 0
        private set
    var screenHeight: Int = 0
        private set

    // 导航栏高度
    var navBarHeight: Int = 0
        private set

    init {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getMetrics(displayMetrics)

        screenWidth = displayMetrics.widthPixels
        screenHeight = displayMetrics.heightPixels

        scaleX = screenWidth / BASE_WIDTH
        scaleY = screenHeight / BASE_HEIGHT

        // 获取导航栏高度
        val resourceId = Resources.getSystem().getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            navBarHeight = Resources.getSystem().getDimensionPixelSize(resourceId)
        }
    }

    /**
     * 适配X坐标
     */
    fun adaptX(x: Float): Float {
        return x * scaleX
    }

    /**
     * 适配Y坐标 (考虑可能的导航栏)
     */
    fun adaptY(y: Float): Float {
        return y * scaleY
    }

    /**
     * 适配坐标对
     */
    fun adapt(x: Float, y: Float): Pair<Float, Float> {
        return Pair(adaptX(x), adaptY(y))
    }

    /**
     * 适配距离
     */
    fun adaptDistance(distance: Float): Float {
        return distance * ((scaleX + scaleY) / 2f)
    }

    /**
     * 获取屏幕比例类型
     */
    fun getScreenRatio(): String {
        val ratio = screenWidth.toFloat() / screenHeight.toFloat()
        return when {
            ratio < 0.5 -> "ultra_tall"    // 超长屏
            ratio < 0.55 -> "tall"         // 长屏 如 1080x2400
            ratio < 0.6 -> "normal_tall"   // 较常见
            else -> "standard"             // 接近标准比例
        }
    }

    override fun toString(): String {
        return "ScreenAdapter(${screenWidth}x${screenHeight}, scaleX=$scaleX, scaleY=$scaleY, navBar=$navBarHeight)"
    }
}