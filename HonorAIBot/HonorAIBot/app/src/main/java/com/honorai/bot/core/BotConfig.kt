package com.honorai.bot.core

import android.content.SharedPreferences

/**
 * AI机器人配置参数
 */
class BotConfig(private val prefs: SharedPreferences) {

    // ========== 英雄选择 ==========
    var selectedHero: String
        get() = prefs.getString(KEY_HERO, HERO_KUANGTIE) ?: HERO_KUANGTIE
        set(value) = prefs.edit().putString(KEY_HERO, value).apply()

    // ========== 行为参数 ==========
    /** 响应速度 (ms) - 每次决策循环的间隔 */
    var responseSpeedMs: Long
        get() = prefs.getLong(KEY_RESPONSE_SPEED, 200L)
        set(value) = prefs.edit().putLong(KEY_RESPONSE_SPEED, value).apply()

    /** 攻击模式: aggressive/balanced/defensive */
    var attackMode: String
        get() = prefs.getString(KEY_ATTACK_MODE, MODE_AGGRESSIVE) ?: MODE_AGGRESSIVE
        set(value) = prefs.edit().putString(KEY_ATTACK_MODE, value).apply()

    /** 自动放技能 */
    var autoSkill: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SKILL, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SKILL, value).apply()

    /** 自动走位 */
    var autoMove: Boolean
        get() = prefs.getBoolean(KEY_AUTO_MOVE, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_MOVE, value).apply()

    /** 自动买装备 */
    var autoBuy: Boolean
        get() = prefs.getBoolean(KEY_AUTO_BUY, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_BUY, value).apply()

    /** 低血量自动撤退 */
    var lowHpRetreat: Boolean
        get() = prefs.getBoolean(KEY_LOW_HP_RETREAT, true)
        set(value) = prefs.edit().putBoolean(KEY_LOW_HP_RETREAT, value).apply()

    /** 低血量阈值 (0-100) */
    var lowHpThreshold: Int
        get() = prefs.getInt(KEY_LOW_HP_THRESHOLD, 30)
        set(value) = prefs.edit().putInt(KEY_LOW_HP_THRESHOLD, value).apply()

    /** 技能释放概率 (0-100) */
    var skillChance: Int
        get() = prefs.getInt(KEY_SKILL_CHANCE, 70)
        set(value) = prefs.edit().putInt(KEY_SKILL_CHANCE, value).apply()

    /** 普攻频率 (ms间隔) */
    var attackIntervalMs: Long
        get() = prefs.getLong(KEY_ATTACK_INTERVAL, 500L)
        set(value) = prefs.edit().putLong(KEY_ATTACK_INTERVAL, value).apply()

    // ========== 常量 ==========
    companion object {
        const val HERO_KUANGTIE = "kuangtie"
        const val HERO_CAOCAO = "caocao"
        const val HERO_NEZHA = "nezha"

        const val MODE_AGGRESSIVE = "aggressive"  // 激进
        const val MODE_BALANCED = "balanced"       // 均衡
        const val MODE_DEFENSIVE = "defensive"     // 保守

        private const val KEY_HERO = "selected_hero"
        private const val KEY_RESPONSE_SPEED = "response_speed"
        private const val KEY_ATTACK_MODE = "attack_mode"
        private const val KEY_AUTO_SKILL = "auto_skill"
        private const val KEY_AUTO_MOVE = "auto_move"
        private const val KEY_AUTO_BUY = "auto_buy"
        private const val KEY_LOW_HP_RETREAT = "low_hp_retreat"
        private const val KEY_LOW_HP_THRESHOLD = "low_hp_threshold"
        private const val KEY_SKILL_CHANCE = "skill_chance"
        private const val KEY_ATTACK_INTERVAL = "attack_interval"
    }

    /**
     * 获取当前英雄的技能策略
     */
    fun getHeroStrategy(): HeroStrategy {
        return when (selectedHero) {
            HERO_KUANGTIE -> KuangtieStrategy()
            HERO_CAOCAO -> CaocaoStrategy()
            HERO_NEZHA -> NezhaStrategy()
            else -> KuangtieStrategy()
        }
    }
}