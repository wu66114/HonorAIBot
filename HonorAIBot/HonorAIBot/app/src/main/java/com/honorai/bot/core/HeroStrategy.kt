package com.honorai.bot.core

/**
 * 英雄策略接口 - 定义每个英雄的AI行为逻辑
 */
interface HeroStrategy {

    /** 英雄标识 */
    val heroId: String

    /** 英雄名称 */
    val heroName: String

    /** 默认位置 */
    val defaultLane: GameState.Lane

    /**
     * 核心决策方法 - 根据当前游戏状态决定下一步动作
     * @param state 当前游戏状态
     * @param config 机器人配置
     * @return 动作列表 (按优先级排序)
     */
    fun decideActions(state: GameState, config: BotConfig): List<GameAction>

    /**
     * 获取该英雄的连招序列
     */
    fun getComboSequence(comboType: ComboType): List<SkillSlot>

    /**
     * 获取该英雄的技能优先级
     */
    fun getSkillPriority(): List<SkillSlot>

    /**
     * 判断当前是否应该释放某个技能
     */
    fun shouldUseSkill(slot: SkillSlot, state: GameState, config: BotConfig): Boolean
}

/**
 * 游戏动作类型
 */
sealed class GameAction {
    /** 普通攻击 */
    object Attack : GameAction()

    /** 释放技能 */
    data class UseSkill(val slot: SkillSlot) : GameAction()

    /** 移动方向 (归一化向量) */
    data class Move(val directionX: Float, val directionY: Float) : GameAction()

    /** 撤退/回城 */
    object Retreat : GameAction()

    /** 回城 */
    object Recall : GameAction()

    /** 购买装备 */
    object BuyItem : GameAction()

    /** 等待/不做操作 */
    object Wait : GameAction()
}

/**
 * 技能槽位
 */
enum class SkillSlot {
    SKILL_1,  // 1技能
    SKILL_2,  // 2技能
    SKILL_3,  // 大招
    SKILL_4   // 召唤师技能(闪现/斩杀等)
}

/**
 * 连招类型
 */
enum class ComboType {
    BURST,      // 爆发连招
    POKE,       // 消耗连招
    ESCAPE,     // 逃生连招
    DUAL_COMBAT  // 单挑连招
}