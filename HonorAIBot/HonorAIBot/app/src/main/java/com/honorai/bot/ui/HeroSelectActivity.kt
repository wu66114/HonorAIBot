package com.honorai.bot.ui

import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.honorai.bot.HonorAIBotApp
import com.honorai.bot.R
import com.honorai.bot.core.BotConfig

/**
 * 英雄选择界面
 */
class HeroSelectActivity : AppCompatActivity() {

    private lateinit var rgHeroes: RadioGroup
    private lateinit var tvDescription: TextView
    private lateinit var btnConfirm: TextView

    private val heroDescriptions = mapOf(
        R.id.rb_kuangtie to "狂铁 - 对抗路战士/坦克\n\n" +
            "核心机制: 能量充能, >=30能量技能强化\n" +
            "1技能: 横挥两次+回血 (核心输出)\n" +
            "2技能: 冲锋+击飞 (突进控制)\n" +
            "3技能: 砸地+护盾 (抗压反打)\n\n" +
            "AI打法: 充能后2技能冲锋→1技能爆发→大招护盾\n" +
            "适合: 对线抗压, 团战前排",
        R.id.rb_caocao to "曹操 - 对抗路/打野战士\n\n" +
            "核心机制: 技能后强化普攻(远程剑气)\n" +
            "1技能: 三段位移+第三段击飞\n" +
            "2技能: 剑气减速+命中回血\n" +
            "3技能: 浴血枭雄(解控+加血量+韧性)\n\n" +
            "AI打法: 1技能突进→穿插普攻→大招反杀→2技能留人\n" +
            "适合: 1v1单挑, 反杀, 打野gank",
        R.id.rb_nezha to "哪吒 - 对抗路/打野战士\n\n" +
            "核心机制: 普攻/技能叠加真实护盾\n" +
            "1技能: 旋转多段伤害+灼烧\n" +
            "2技能: 翻滚突进+穿墙+减速\n" +
            "3技能: 全图锁定飞行(切后排神技)\n\n" +
            "AI打法: 大招全图支援→落地31A秒脆皮\n" +
            "适合: 全图gank, 切后排, 团战先手"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hero_select)

        initViews()
        loadCurrentSelection()
        setupListeners()
    }

    private fun initViews() {
        rgHeroes = findViewById(R.id.rg_heroes)
        tvDescription = findViewById(R.id.tv_hero_desc)
        btnConfirm = findViewById(R.id.btn_confirm)
    }

    private fun loadCurrentSelection() {
        val app = HonorAIBotApp.instance
        val heroId = app.botConfig.selectedHero

        val rbId = when (heroId) {
            BotConfig.HERO_KUANGTIE -> R.id.rb_kuangtie
            BotConfig.HERO_CAOCAO -> R.id.rb_caocao
            BotConfig.HERO_NEZHA -> R.id.rb_nezha
            else -> R.id.rb_kuangtie
        }
        findViewById<RadioButton>(rbId).isChecked = true
        updateDescription(rbId)
    }

    private fun setupListeners() {
        rgHeroes.setOnCheckedChangeListener { _, checkedId ->
            updateDescription(checkedId)
        }

        btnConfirm.setOnClickListener {
            val checkedId = rgHeroes.checkedRadioButtonId
            val heroId = when (checkedId) {
                R.id.rb_kuangtie -> BotConfig.HERO_KUANGTIE
                R.id.rb_caocao -> BotConfig.HERO_CAOCAO
                R.id.rb_nezha -> BotConfig.HERO_NEZHA
                else -> {
                    Toast.makeText(this, "请选择一个英雄", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            HonorAIBotApp.instance.botConfig.selectedHero = heroId
            val heroName = when (heroId) {
                BotConfig.HERO_KUANGTIE -> "狂铁"
                BotConfig.HERO_CAOCAO -> "曹操"
                BotConfig.HERO_NEZHA -> "哪吒"
                else -> ""
            }

            Toast.makeText(this, "已选择: $heroName", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateDescription(radioButtonId: Int) {
        tvDescription.text = heroDescriptions[radioButtonId] ?: ""
    }
}