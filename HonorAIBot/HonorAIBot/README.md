# 王者AI助手 (HonorAIBot)

基于 Android 无障碍服务 (AccessibilityService) 的王者荣耀 AI 辅助工具，支持 **狂铁、曹操、哪吒** 三个英雄的自动化操作。

> 📖 **没有 Android Studio？** → 先看 [NO_ANDROID_STUDIO.md](NO_ANDROID_STUDIO.md)  
> 📖 **想用 GitHub 一键出包？** → 先看 [GITHUB_BUILD.md](GITHUB_BUILD.md)

---

## ✨ 功能特性

- 🤖 **AI 自动操作** — 基于状态机的决策引擎，200ms 循环决策
- ⚡ **狂铁 AI** — 能量充能 → 2技能冲锋 → 强化1技能爆发 → 大招护盾
- 🗡️ **曹操 AI** — 技能穿插普攻(卡被动) → 三段击飞 → 大招反杀
- 🔥 **哪吒 AI** — 全图大招切后排 → 落地31A连招 → 真实护盾
- 🎚️ **参数可调** — 响应速度/技能概率/撤退阈值/自动买装
- 📱 **无需 Root** — 基于无障碍服务，兼容 Android 7.0+
- 🔋 **前台保活** — 防止系统后台杀死

---

## 🏗️ 项目结构

```
HonorAIBot/
├── .github/workflows/build-apk.yml   # GitHub Actions 自动编译
├── app/
│   ├── build.gradle                  # App 构建配置
│   └── src/main/
│       ├── AndroidManifest.xml       # 应用清单
│       ├── java/com/honorai/bot/
│       │   ├── HonorAIBotApp.kt     # Application 入口
│       │   ├── core/                # 核心逻辑
│       │   │   ├── BotConfig.kt     # 配置管理
│       │   │   ├── GameState.kt     # 游戏状态
│       │   │   ├── HeroStrategy.kt  # 英雄策略接口
│       │   │   ├── KuangtieStrategy.kt  # 狂铁AI
│       │   │   ├── CaocaoStrategy.kt    # 曹操AI
│       │   │   ├── NezhaStrategy.kt     # 哪吒AI
│       │   │   ├── ScreenAdapter.kt     # 屏幕适配
│       │   │   └── ScreenAnalyzer.kt    # 画面分析
│       │   ├── service/             # 服务层
│       │   │   ├── BotService.kt         # 简化版服务(Java)
│       │   │   ├── GameAccessibilityService.kt  # 完整版服务
│       │   │   └── BotForegroundService.kt      # 前台保活
│       │   └── ui/                  # 界面
│       │       ├── MainActivity.kt   # 主面板
│       │       ├── HeroSelectActivity.kt
│       │       └── SettingsActivity.kt
│       └── res/                     # 资源
│           ├── layout/              # 界面布局
│           ├── values/              # 字符串/颜色/主题
│           └── xml/                 # 无障碍配置
├── simple_build/                    # 简化版源码(用于快速编译)
│   ├── MainActivity.java
│   ├── BotService.java
│   └── AndroidManifest.xml
├── gradle/wrapper/                  # Gradle 包装器
├── build.gradle                     # 根构建配置
├── settings.gradle
├── gradlew / gradlew.bat            # Gradle 启动脚本
├── one_click_build.sh               # 一键编译(Linux/Mac)
├── build.bat                        # 一键编译(Windows)
├── termux_build.sh                  # Termux手机编译
├── NO_ANDROID_STUDIO.md             # 📖 无AS编译指南
├── GITHUB_BUILD.md                  # 📖 GitHub编译指南
└── README.md                        # 本文件
```

---

## 🚀 快速开始

### 方式 A：GitHub Actions（推荐，零安装）

详见 [GITHUB_BUILD.md](GITHUB_BUILD.md)

```
注册GitHub → 建仓库 → 上传代码 → Actions点按钮 → 下载APK
```

### 方式 B：本地编译

#### Linux/Mac
```bash
# 一键编译（自动检测/安装 JDK + SDK）
bash one_click_build.sh
```

#### Windows
```cmd
# 双击 build.bat 或在CMD中运行
build.bat
```

#### 手动编译
```bash
# 前置：JDK 17 + Android SDK (API 34)
./gradlew assembleDebug
# APK 输出: app/build/outputs/apk/debug/app-debug.apk
```

---

## 📲 安装与使用

### 安装
```bash
adb install app-debug.apk
# 或传到手机直接点击安装
```

### 首次配置

| 步骤 | 操作 | 说明 |
|------|------|------|
| 1 | 设置 → 无障碍 → 王者AI助手 → 开启 | **必须**，AI操作的核心权限 |
| 2 | 设置 → 应用 → 王者AI助手 → 悬浮窗 → 允许 | 推荐 |
| 3 | 设置 → 电池 → 电池优化 → 王者AI助手 → 不优化 | 推荐，防后台被杀 |

### 使用流程
```
1. 打开「王者AI助手」App
2. 点「选择英雄」→ 选 狂铁/曹操/哪吒
3. 点「设置」→ 调整参数(可选)
4. 打开王者荣耀 → 进入对局
5. 切回AI助手 → 点「启动AI」
6. 🎮 AI自动操作!
7. 点「停止AI」结束
```

---

## ⚙️ AI 参数说明

| 参数 | 范围 | 默认 | 说明 |
|------|------|------|------|
| 响应速度 | 50~1000ms | 200ms | AI决策频率，越快越灵敏 |
| 自动放技能 | 开关 | 开 | 是否自动释放技能 |
| 自动走位 | 开关 | 开 | 是否自动移动摇杆 |
| 自动买装备 | 开关 | 开 | 是否自动购买推荐装备 |
| 低血量撤退 | 开关 | 开 | 血量低时自动后撤 |
| 撤退阈值 | 10%~50% | 30% | 低于此血量触发撤退 |
| 技能概率 | 30%~100% | 70% | 每次决策释放技能的概率 |

### 推荐配置

| 场景 | 响应速度 | 技能概率 | 撤退阈值 |
|------|---------|---------|---------|
| 保守发育 | 300ms | 50% | 40% |
| 均衡对线 | 200ms | 70% | 30% |
| 激进进攻 | 100ms | 90% | 20% |

---

## 🧠 AI 决策逻辑

### 通用流程
```
每200ms执行一次:
  if (血量≤0) → 等待复活
  if (血量<阈值) → 撤退/回城
  if (附近有敌人) → 执行战斗策略
  else → 推线/清野/游走
```

### 狂铁专属逻辑
```
能量≥30 → 2技能冲锋击飞 → 强化1技能爆发+回血
能量<30  → 2技能冲锋+普攻积攒能量
血量低   → 大招护盾抗伤
```

### 曹操专属逻辑
```
技能后必接普攻(卡被动叠剑气)
1技能三段: 突进→追击→击飞
血量低   → 大招解控+加血→反杀!
```

### 哪吒专属逻辑
```
有大招 → 锁定敌方后排→飞行冲击→落地31A
无大招 → 1技能贴脸灼烧→2技能翻滚追击
真伤护盾 → 保持3层叠加
```

---

## 🔧 进阶开发

### 添加新英雄
```kotlin
// 1. BotConfig 添加英雄ID
const val HERO_XIN = "xin"

// 2. 实现 HeroStrategy 接口
class XinStrategy : HeroStrategy {
    override fun decideActions(state: GameState, config: BotConfig): List<GameAction> {
        // 你的AI逻辑
    }
}

// 3. BotConfig.getHeroStrategy() 中注册
```

### 接入图像识别
```kotlin
// GameAccessibilityService 中:
// 1. MediaProjection API 截屏
// 2. OpenCV 模板匹配识别英雄/技能CD
// 3. 更新 GameState → AI自动适配
```

---

## ⚠️ 重要声明

1. **仅供学习交流**，严禁用于排位赛等影响他人的场景
2. 使用自动化工具可能违反王者荣耀用户协议，**有封号风险**
3. 建议在**训练营/人机模式**测试
4. 本项目目的是学习 **AI决策、Android自动化、游戏辅助** 技术

---

## 📄 License

MIT License