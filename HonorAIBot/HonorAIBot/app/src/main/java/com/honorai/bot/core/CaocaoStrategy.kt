package com.honorai.bot.core

import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 曹操AI策略
 *
 * 曹操核心机制:
 * - 被动: 技能后获得攻速+强化普攻(远程剑气), 最多叠加5层
 * - 1技能: 三段位移突袭, 第三段击飞 (核心位移+控制)
 * - 2技能: 挥出剑气伤害+减速, 命中英雄回血, 普攻减CD
 * - 3技能: 浴血枭雄, 解控+伤害+加生命上限+韧性
 *
 * AI打法思路:
 * 1. 利用1技能三段位移灵活进退
 * 2. 技能后穿插普攻(卡被动), 保持剑气输出
 * 3. 大招解控+加血量, 反杀神技
 * 4. 2技能减速留人/远程消耗
 */
class CaocaoStrategy : HeroStrategy {

    override val heroId: String = BotConfig.HERO_CAOCAO
    override val heroName: String = "曹操"
    override val defaultLane: GameState.Lane = GameState.Lane.TOP

    private var passiveStacks: Int = 0  // 当前被动层数
    private var lastSkillTime: Long = 0

    override fun decideActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()
        val rng = Random.Default

        // ===== 1. 死亡/撤退判断 =====
        if (state.hpPercent <= 0) {
            return listOf(GameAction.Wait)
        }

        // 曹操大招可以反杀, 所以撤退阈值稍低
        val retreatThreshold = (config.lowHpThreshold - 10).coerceAtLeast(15)
        if (config.lowHpRetreat && state.shouldRetreat(retreatThreshold)) {
            // 有大招且敌人在附近 -> 尝试反杀
            if (state.skillReady[2] && state.nearbyEnemies == 1 && state.hpPercent > 20) {
                // 开大反杀!
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_3))
                actions.add(GameAction.Attack)
                return actions
            }
            if (state.hpPercent < 15) {
                actions.add(GameAction.Recall)
            } else {
                // 1技能第三段位移逃跑
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_1))
                actions.add(GameAction.Retreat)
            }
            return actions
        }

        // ===== 2. 战斗中决策 =====
        if (state.inCombat && state.nearbyEnemies > 0) {
            return fightActions(state, config)
        }

        // ===== 3. 非战斗 =====
        return passiveActions(state, config)
    }

    /**
     * 曹操战斗决策
     * 核心: 技能穿插普攻, 最大化被动层数
     */
    private fun fightActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()
        val rng = Random.Default

        // 连招: 1技能接近 -> 普攻(强化) -> 大招 -> 普攻 -> 2技能减速 -> 普攻
        // 1技能优先 (三段位移+击飞)
        if (state.skillReady[0] && config.autoSkill) {
            actions.add(GameAction.UseSkill(SkillSlot.SKILL_1))
            passiveStacks++
        }

        // 大招 - 血量低或1v多时开
        if (state.skillReady[2] && config.autoSkill &&
            (state.hpPercent < 55 || state.nearbyEnemies >= 2)) {
            actions.add(GameAction.UseSkill(SkillSlot.SKILL_3))
        }

        // 2技能 - 减速留人/回血
        if (state.skillReady[1] && config.autoSkill) {
            if (state.nearbyEnemies > 0) {
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_2))
                passiveStacks++
            }
        }

        // 穿插普攻 (卡被动核心!)
        val attackCount = if (passiveStacks >= 3) 2 else 1
        repeat(attackCount) {
            actions.add(GameAction.Attack)
        }

        // 走位 - 曹操需要近身输出
        val angle = rng.nextFloat() * 360f
        val dx = cos(Math.toRadians(angle.toDouble())).toFloat() * 0.2f
        val dy = sin(Math.toRadians(angle.toDouble())).toFloat() * 0.2f
        actions.add(GameAction.Move(dx, dy))

        // 降低被动层数 (模拟时间衰减)
        if (passiveStacks > 0 && rng.nextInt(100) < 10) {
            passiveStacks--
        }

        return actions
    }

    /**
     * 非战斗行为
     */
    private fun passiveActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()

        // 打野/清线移动
        if (state.lane == GameState.Lane.JUNGLE) {
            // 打野路线移动
            actions.add(GameAction.Move(0.5f, 0.5f))
        } else {
            // 对抗路推线
            actions.add(GameAction.Move(0.6f, 0.15f))
        }

        // 普攻清兵/打野
        actions.add(GameAction.Attack)

        // 买装备
        if (config.autoBuy && state.gold > 500) {
            actions.add(GameAction.BuyItem)
        }

        return actions
    }

    override fun getComboSequence(comboType: ComboType): List<SkillSlot> {
        return when (comboType) {
            ComboType.BURST -> listOf(
                SkillSlot.SKILL_1,  // 1技能三段突进+击飞
                SkillSlot.SKILL_3,  // 大招加血量解控
                SkillSlot.SKILL_2,  // 2技能减速+回血
                SkillSlot.SKILL_1   // 1技能再用(CD缩减后)
            )
            ComboType.DUAL_COMBAT -> listOf(
                SkillSlot.SKILL_1,  // 突进
                SkillSlot.SKILL_3,  // 大招反杀
                SkillSlot.SKILL_2,  // 减速留人
                SkillSlot.SKILL_1   // 第三段击飞
            )
            ComboType.ESCAPE -> listOf(
                SkillSlot.SKILL_3,  // 大招解控
                SkillSlot.SKILL_1,  // 位移逃跑
                SkillSlot.SKILL_1,  // 继续位移
                SkillSlot.SKILL_1   // 第三段拉开
            )
            ComboType.POKE -> listOf(
                SkillSlot.SKILL_2,  // 远程剑气消耗
                SkillSlot.SKILL_2   // 再放一次
            )
        }
    }

    override fun getSkillPriority(): List<SkillSlot> {
        return listOf(
            SkillSlot.SKILL_1,  // 1技能核心位移+控制
            SkillSlot.SKILL_3,  // 大招保命反杀
            SkillSlot.SKILL_2   // 2技能减速回血
        )
    }

    override fun shouldUseSkill(slot: SkillSlot, state: GameState, config: BotConfig): Boolean {
        if (!config.autoSkill) return false

        return when (slot) {
            SkillSlot.SKILL_1 -> {
                // 突进/追击/逃跑都需要
                state.nearbyEnemies > 0 || state.inCombat || state.hpPercent < 30
            }
            SkillSlot.SKILL_2 -> {
                // 减速留人或远程消耗
                state.nearbyEnemies > 0 && state.skillReady[1]
            }
            SkillSlot.SKILL_3 -> {
                // 大招关键时机: 低血量/被控/多敌人
                state.hpPercent < 55 || state.nearbyEnemies >= 2
            }
            else -> false
        }
    }
}