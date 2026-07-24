package com.honorai.bot.core

import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 狂铁AI策略
 *
 * 狂铁核心机制:
 * - 被动: 普攻和技能命中充能, >=30能量时技能强化
 * - 1技能: 横挥两次伤害+回血, 强化后伤害更高回血更多
 * - 2技能: 冲锋+强化普攻, 强化后击飞控制
 * - 3技能: 砸地伤害+护盾, 强化后更高伤害+电弧
 *
 * AI打法思路:
 * 1. 利用2技能冲锋近身+击飞控制
 * 2. 充能>=30时释放强化1技能输出+回血
 * 3. 大招提供护盾抗伤
 * 4. 能量不足时普攻积攒
 */
class KuangtieStrategy : HeroStrategy {

    override val heroId: String = BotConfig.HERO_KUANGTIE
    override val heroName: String = "狂铁"
    override val defaultLane: GameState.Lane = GameState.Lane.TOP

    companion object {
        const val ENERGY_THRESHOLD = 30  // 强化阈值
        const val MAX_ENERGY = 90
    }

    override fun decideActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()

        // ===== 1. 死亡/撤退判断 =====
        if (state.hpPercent <= 0) {
            return listOf(GameAction.Wait)
        }

        if (config.lowHpRetreat && state.shouldRetreat(config.lowHpThreshold)) {
            if (state.hpPercent < 15) {
                actions.add(GameAction.Recall)  // 极低血量直接回城
            } else {
                actions.add(GameAction.Retreat)  // 撤退
            }
            return actions
        }

        // ===== 2. 战斗中决策 =====
        if (state.inCombat && state.nearbyEnemies > 0) {
            return fightActions(state, config)
        }

        // ===== 3. 非战斗 - 清线/游走 =====
        return passiveActions(state, config)
    }

    /**
     * 战斗中的行为决策
     */
    private fun fightActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()
        val energy = state.energy
        val rng = Random.Default

        // 能量>=30时优先释放强化技能
        if (energy >= ENERGY_THRESHOLD) {
            // 优先1技能 (强化后回血+高伤害)
            if (state.skillReady[0] && config.autoSkill) {
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_1))
            }
            // 2技能强化击飞控制
            if (state.skillReady[1] && config.autoSkill && actions.isEmpty()) {
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_2))
            }
            // 大招护盾 (低血量或团战时)
            if (state.skillReady[2] && config.autoSkill &&
                (state.hpPercent < 60 || state.nearbyEnemies >= 2)) {
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_3))
            }
        } else {
            // 能量不足时先积攒
            // 用2技能冲锋+普攻充能
            if (state.skillReady[1] && config.autoSkill) {
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_2))
            }
            // 靠近敌人普攻
            actions.add(GameAction.Attack)
        }

        // 普攻 (充能/输出)
        if (actions.isEmpty() || rng.nextInt(100) < 60) {
            actions.add(GameAction.Attack)
        }

        // 走位 - 围绕敌人保持近战距离
        val moveAngle = rng.nextFloat() * 360f
        val moveDir = if (state.hpPercent > 50) {
            // 高血量往前压
            Pair(cos(Math.toRadians(moveAngle.toDouble())).toFloat() * 0.3f,
                 sin(Math.toRadians(moveAngle.toDouble())).toFloat() * 0.3f)
        } else {
            // 低血量拉扯
            Pair(cos(Math.toRadians((moveAngle + 180).toDouble())).toFloat() * 0.5f,
                 sin(Math.toRadians((moveAngle + 180).toDouble())).toFloat() * 0.5f)
        }
        actions.add(GameAction.Move(moveDir.first, moveDir.second))

        return actions
    }

    /**
     * 非战斗行为 - 推线/发育
     */
    private fun passiveActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()

        // 朝敌方防御塔方向移动 (推线)
        actions.add(GameAction.Move(0.6f, 0.1f))  // 大致朝上路方向

        // 沿途普攻清兵
        actions.add(GameAction.Attack)

        // 定期买装备
        if (config.autoBuy && state.gold > 500) {
            actions.add(GameAction.BuyItem)
        }

        return actions
    }

    override fun getComboSequence(comboType: ComboType): List<SkillSlot> {
        return when (comboType) {
            ComboType.BURST -> listOf(
                SkillSlot.SKILL_2,  // 冲锋近身
                SkillSlot.SKILL_1,  // 强化1技能爆发
                SkillSlot.SKILL_3   // 大招护盾+伤害
            )
            ComboType.DUAL_COMBAT -> listOf(
                SkillSlot.SKILL_2,  // 冲锋+击飞
                SkillSlot.SKILL_1,  // 回血+伤害
                SkillSlot.SKILL_3,  // 护盾
                SkillSlot.SKILL_1   // 1技能CD好了再放
            )
            ComboType.ESCAPE -> listOf(
                SkillSlot.SKILL_2,  // 冲锋拉开距离
                SkillSlot.SKILL_3   // 护盾抗伤
            )
            ComboType.POKE -> listOf(
                SkillSlot.SKILL_1,  // 远程消耗
                SkillSlot.SKILL_2   // 小突进
            )
        }
    }

    override fun getSkillPriority(): List<SkillSlot> {
        return listOf(
            SkillSlot.SKILL_1,  // 1技能核心输出+回血
            SkillSlot.SKILL_2,  // 2技能位移+控制
            SkillSlot.SKILL_3   // 大招护盾
        )
    }

    override fun shouldUseSkill(slot: SkillSlot, state: GameState, config: BotConfig): Boolean {
        if (!config.autoSkill) return false

        return when (slot) {
            SkillSlot.SKILL_1 -> {
                // 有能量就放, 战斗中必放
                state.energy >= ENERGY_THRESHOLD || state.inCombat
            }
            SkillSlot.SKILL_2 -> {
                // 需要近身或追击时
                state.nearbyEnemies > 0 || state.inCombat
            }
            SkillSlot.SKILL_3 -> {
                // 低血量或大招可改变战局时
                state.hpPercent < 50 || state.nearbyEnemies >= 2
            }
            else -> false
        }
    }
}