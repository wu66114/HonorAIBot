package com.honorai.bot.core

import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 哪吒AI策略
 *
 * 哪吒核心机制:
 * - 被动: 普攻/1技能/2技能命中叠加真实护盾, 泉水快速回复
 * - 1技能: 旋转攻击(多段伤害), 灼烧标记
 * - 2技能: 翻滚突进, 可穿墙, 命中减速
 * - 3技能(大招): 全图锁定目标, 飞行冲击, 落地造成大量伤害+击退
 *
 * AI打法思路:
 * 1. 大招全图支援/切后排 - 核心特色
 * 2. 1技能贴脸持续输出+灼烧
 * 3. 2技能翻滚追击/穿墙gank
 * 4. 真实护盾管理 - 保持盾量
 */
class NezhaStrategy : HeroStrategy {

    override val heroId: String = BotConfig.HERO_NEZHA
    override val heroName: String = "哪吒"
    override val defaultLane: GameState.Lane = GameState.Lane.TOP

    private var ultReady: Boolean = true
    private var shieldStacks: Int = 0
    private var comboStep: Int = 0

    override fun decideActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()
        val rng = Random.Default

        // ===== 1. 死亡/撤退判断 =====
        if (state.hpPercent <= 0) {
            return listOf(GameAction.Wait)
        }

        if (config.lowHpRetreat && state.shouldRetreat(config.lowHpThreshold)) {
            // 哪吒有大招可以快速支援或逃跑
            if (state.skillReady[2] && state.hpPercent > 25) {
                // 大招飞走/支援队友
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_3))
            } else if (state.hpPercent < 20) {
                actions.add(GameAction.Recall)
            } else {
                // 2技能穿墙逃跑
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_2))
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
     * 哪吒战斗决策
     * 核心: 大招秒后排, 1技能贴脸灼烧, 2技能追击
     */
    private fun fightActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()

        // 大招起手秒脆皮 (哪吒招牌!)
        if (state.skillReady[2] && config.autoSkill && state.nearbyEnemies >= 1) {
            // 模拟大招锁定敌方后排
            actions.add(GameAction.UseSkill(SkillSlot.SKILL_3))
            ultReady = false
            // 大招后接31A连招
            actions.add(GameAction.UseSkill(SkillSlot.SKILL_1))
            actions.add(GameAction.Attack)
            return actions
        }

        // 1技能贴脸输出 (旋转灼烧)
        if (state.skillReady[0] && config.autoSkill) {
            actions.add(GameAction.UseSkill(SkillSlot.SKILL_1))
            shieldStacks++
        }

        // 2技能追击/翻滚调整位置
        if (state.skillReady[1] && config.autoSkill) {
            if (state.nearbyEnemies > 0) {
                actions.add(GameAction.UseSkill(SkillSlot.SKILL_2))
            }
        }

        // 普攻 (叠加真实护盾)
        actions.add(GameAction.Attack)
        if (shieldStacks < 3) {
            actions.add(GameAction.Attack)  // 多A一下叠盾
        }

        // 走位 - 哪吒需要贴脸
        val angle = 45f + Random.nextFloat() * 90f  // 偏向敌人的角度
        val dx = cos(Math.toRadians(angle.toDouble())).toFloat() * 0.4f
        val dy = sin(Math.toRadians(angle.toDouble())).toFloat() * 0.4f
        actions.add(GameAction.Move(dx, dy))

        return actions
    }

    /**
     * 非战斗行为
     */
    private fun passiveActions(state: GameState, config: BotConfig): List<GameAction> {
        val actions = mutableListOf<GameAction>()

        // 打野/gank路线
        if (state.lane == GameState.Lane.JUNGLE) {
            // 打野清野移动
            actions.add(GameAction.Move(0.4f, 0.4f))
        } else {
            // 对抗路推线
            actions.add(GameAction.Move(0.65f, 0.1f))
        }

        // 普攻清兵/打野
        actions.add(GameAction.Attack)

        // 买装备
        if (config.autoBuy && state.gold > 500) {
            actions.add(GameAction.BuyItem)
        }

        // 回泉水补盾 (哪吒特色)
        if (shieldStacks == 0 && state.hpPercent > 70 && rng.nextInt(100) < 5) {
            actions.add(GameAction.Retreat)
        }

        return actions
    }

    override fun getComboSequence(comboType: ComboType): List<SkillSlot> {
        return when (comboType) {
            ComboType.BURST -> listOf(
                SkillSlot.SKILL_3,  // 大招锁定飞行
                SkillSlot.SKILL_1,  // 落地1技能
                SkillSlot.SKILL_2,  // 2技能追击
                SkillSlot.SKILL_1   // 1技能再放
            )
            ComboType.DUAL_COMBAT -> listOf(
                SkillSlot.SKILL_1,  // 1技能起手灼烧
                SkillSlot.SKILL_2,  // 2技能贴脸
                SkillSlot.SKILL_1,  // 继续转
                SkillSlot.SKILL_2   // 翻滚追击
            )
            ComboType.ESCAPE -> listOf(
                SkillSlot.SKILL_2,  // 翻滚穿墙
                SkillSlot.SKILL_2,  // 再翻滚
                SkillSlot.SKILL_3   // 大招飞走
            )
            ComboType.POKE -> listOf(
                SkillSlot.SKILL_1,  // 远程转一下
                SkillSlot.SKILL_2   // 小突进
            )
        }
    }

    override fun getSkillPriority(): List<SkillSlot> {
        return listOf(
            SkillSlot.SKILL_3,  // 大招优先级最高(全图支援)
            SkillSlot.SKILL_1,  // 1技能核心输出
            SkillSlot.SKILL_2   // 2技能位移
        )
    }

    override fun shouldUseSkill(slot: SkillSlot, state: GameState, config: BotConfig): Boolean {
        if (!config.autoSkill) return false

        return when (slot) {
            SkillSlot.SKILL_1 -> {
                // 1技能随时可用, 近身就放
                state.nearbyEnemies > 0 || state.inCombat
            }
            SkillSlot.SKILL_2 -> {
                // 2技能追击或调整位置
                state.nearbyEnemies > 0 && state.skillReady[2]
            }
            SkillSlot.SKILL_3 -> {
                // 大招关键: 有敌人可锁定且血量允许
                state.nearbyEnemies > 0 && state.hpPercent > 30
            }
            else -> false
        }
    }
}