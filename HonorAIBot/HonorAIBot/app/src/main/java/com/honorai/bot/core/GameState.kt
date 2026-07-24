package com.honorai.bot.core

/**
 * 游戏状态管理 - 跟踪当前对局信息
 */
class GameState {

    enum class GamePhase {
        UNKNOWN,       // 未知
        LOADING,       // 加载中
        IN_LOBBY,      // 大厅
        HERO_SELECT,    // 选英雄
        LOADING_SCREEN, // 加载画面
        IN_GAME,       // 游戏中
        DEAD,          // 死亡
        VICTORY,       // 胜利
        DEFEAT         // 失败
    }

    enum class Lane {
        TOP,      // 上路/对抗路
        MID,      // 中路
        BOTTOM,   // 下路
        JUNGLE,   // 打野
        UNKNOWN
    }

    // ========== 当前状态 ==========
    var phase: GamePhase = GamePhase.UNKNOWN
        private set

    var lane: Lane = Lane.UNKNOWN
        private set

    /** 当前血量百分比 (0-100) */
    var hpPercent: Int = 100
        private set

    /** 当前能量/怒气 (针对狂铁等能量英雄) */
    var energy: Int = 0
        private set

    /** 技能冷却状态 [1技能, 2技能, 3技能] true=可用 */
    val skillReady = booleanArrayOf(true, true, true)

    /** 是否在战斗中 */
    var inCombat: Boolean = false
        private set

    /** 附近敌人数量 */
    var nearbyEnemies: Int = 0
        private set

    /** 附近友军数量 */
    var nearbyAllies: Int = 0
        private set

    /** 当前位置坐标 (归一化 0-1) */
    var posX: Float = 0.5f
        private set
    var posY: Float = 0.5f
        private set

    /** 当前金钱 */
    var gold: Int = 0
        private set

    /** 当前等级 */
    var level: Int = 1
        private set

    /** 存活时间(秒) */
    var aliveTimeSec: Long = 0
        private set

    // ========== 更新方法 ==========

    fun setPhase(p: GamePhase) {
        if (phase != p) {
            android.util.Log.d("GameState", "Phase: $phase -> $p")
            phase = p
        }
    }

    fun updateHp(hp: Int) {
        hpPercent = hp.coerceIn(0, 100)
    }

    fun updateEnergy(e: Int) {
        energy = e.coerceIn(0, 100)
    }

    fun setSkillReady(slot: Int, ready: Boolean) {
        if (slot in 1..3) {
            skillReady[slot - 1] = ready
        }
    }

    fun setCombat(inCombat: Boolean) {
        this.inCombat = inCombat
    }

    fun setNearbyEnemies(count: Int) {
        nearbyEnemies = count.coerceAtLeast(0)
    }

    fun setNearbyAllies(count: Int) {
        nearbyAllies = count.coerceAtLeast(0)
    }

    fun setPosition(x: Float, y: Float) {
        posX = x.coerceIn(0f, 1f)
        posY = y.coerceIn(0f, 1f)
    }

    fun setGold(g: Int) {
        gold = g.coerceAtLeast(0)
    }

    fun setLevel(lv: Int) {
        level = lv.coerceAtLeast(1)
    }

    fun reset() {
        phase = GamePhase.UNKNOWN
        lane = Lane.UNKNOWN
        hpPercent = 100
        energy = 0
        skillReady[0] = true
        skillReady[1] = true
        skillReady[2] = true
        inCombat = false
        nearbyEnemies = 0
        nearbyAllies = 0
        posX = 0.5f
        posY = 0.5f
        gold = 0
        level = 1
        aliveTimeSec = 0
    }

    /**
     * 判断当前是否应该保守/撤退
     */
    fun shouldRetreat(threshold: Int): Boolean {
        return hpPercent < threshold || (nearbyEnemies > nearbyAllies + 1 && hpPercent < 50)
    }

    /**
     * 判断是否可以发起进攻
     */
    fun canEngage(): Boolean {
        return hpPercent > 40 && nearbyEnemies > 0 && !shouldRetreat(30)
    }

    override fun toString(): String {
        return "GameState(phase=$phase, hp=$hpPercent%, energy=$energy, " +
               "combat=$inCombat, enemies=$nearbyEnemies, allies=$nearbyAllies, " +
               "pos=($posX,$posY), gold=$gold, lv=$level)"
    }
}