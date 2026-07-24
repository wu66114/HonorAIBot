# 📱 没有 Android Studio？三个方案随便选

> 核心问题：编译 APK 需要 **JDK 17** + **Android SDK**，这两样东西加起来约 1.5GB
> 
> 下面三个方案按「省事程度」排序，**方案一最推荐**

---

## 🥇 方案一：GitHub Actions 云端编译（推荐）

**一句话总结：上传代码 → 点按钮 → 等5分钟 → 下载APK**

完全不需要安装任何东西，用浏览器就能搞定。

### 详细步骤

#### ① 注册 GitHub（1分钟）
- 打开 https://github.com/signup
- 填邮箱、密码、用户名 → 验证邮箱

#### ② 创建仓库（1分钟）
- 登录后点右上角 **+** → **New repository**
- 名字填 `HonorAIBot`
- 选 **Public**
- 勾选 **Add a README**
- 点 **Create repository**

#### ③ 上传代码（2分钟）
- 下载本项目的 ZIP：`HonorAIBot.zip`
- 解压到电脑
- 在 GitHub 仓库页面点 **Add file** → **Upload files**
- 把解压后的**所有文件和文件夹**拖进去
- 底部 Commit message 填 `add source code`
- 点 **Commit changes**

#### ④ 一键编译（3-5分钟）
- 点仓库顶部的 **Actions** 标签
- 左侧点 **Build HonorAI Bot APK**
- 点 **Run workflow** → 再点 **Run workflow**
- 页面显示 🟡 running → 等它变 🟢 ✅
- 点进去看 → 最下面有个绿色按钮 **HonorAIBot-APK** → 下载

#### ⑤ 安装到手机
- 把下载的 `app-debug.apk` 传到手机
- 手机点击安装
- 如果提示不允许 → 设置里开「未知来源安装」

> ✅ **全程不需要安装任何软件，不需要懂代码**

---

## 🥈 方案二：借电脑装 Android Studio

身边有朋友电脑/网吧电脑/公司电脑都行。

### 步骤

1. **下载 Android Studio**（约 1GB）
   - 地址：https://developer.android.com/studio
   - 选 Windows/Mac/Linux 版本

2. **安装**（一路 Next）
   - 选 "Standard" 安装类型
   - 会自动下载 SDK（约 500MB）

3. **打开项目**
   - 启动 Android Studio
   - 选 **Open** → 选 HonorAIBot 文件夹
   - 等 Gradle 同步完成（第一次约 5 分钟）

4. **编译 APK**
   - 菜单：Build → Build Bundle(s) / APK(s) → Build APK(s)
   - 等 3-5 分钟
   - 右下角弹出通知 → 点 **locate** 找到 APK

5. **APK 位置**
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

> ⏱️ 全程约 15-20 分钟（含下载），编译本身只要 3 分钟

---

## 🥉 方案三：Termux 手机直接编译

不需要电脑，但需要在手机上折腾一下。

### 前提
- Android 7.0 以上
- 至少 3GB 剩余空间
- 稳定网络

### 步骤

#### 1. 安装 Termux
- **不要从 Play 商店装**（版本太旧）
- 从 F-Droid 下载：https://f-droid.org/packages/com.termux/
- 或 GitHub Releases：https://github.com/termux/termux-app/releases

#### 2. 安装依赖
打开 Termux，依次粘贴执行：

```bash
pkg update -y
pkg install -y git wget unzip openjdk-17
```

#### 3. 下载代码并编译
```bash
# 如果你用GitHub方案上传了代码：
git clone https://github.com/YOUR_USERNAME/HonorAIBot.git
cd HonorAIBot
bash termux_build.sh
```

或者手动把项目文件传到手机：
```bash
# 用数据线/蓝牙把 HonorAIBot 文件夹传到手机
# 在Termux中复制到home目录
cp -r /storage/shared/HonorAIBot ~/HonorAIBot
cd ~/HonorAIBot
bash termux_build.sh
```

#### 4. 等待编译
首次编译会下载 Gradle（约 150MB）和依赖，需要 10-20 分钟。

#### 5. 安装
```bash
cp app/build/outputs/apk/debug/app-debug.apk /storage/downloads/
```
然后在文件管理器里点击安装。

---

## 🆚 方案对比总结

| | GitHub Actions | 借电脑装AS | Termux手机编 |
|---|---|---|---|
| **需要安装软件** | ❌ 不需要 | ✅ 需要 | ✅ 需要 |
| **需要电脑** | 任意浏览器 | 是 | ❌ 不需要 |
| **耗时** | ~5分钟 | ~20分钟 | ~20分钟 |
| **网络要求** | 上传代码 | 下载1.5GB | 下载1GB |
| **难度** | ⭐ 最简单 | ⭐⭐ 中等 | ⭐⭐⭐ 折腾 |
| **推荐度** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐ |

---

## 🔥 最快路径（30秒决定）

```
有GitHub账号? 
  ├─ 有 → 直接走方案一（上传+点按钮）
  └─ 没有 → 能借到电脑?
              ├─ 能 → 走方案二（装Android Studio）
              └─ 不能 → 走方案三（Termux手机编）
```

---

## ❓ 还是搞不定？

最后的大招：**把项目发给我（元宝），我帮你云端编译好 APK 直接给你下载。**

或者找身边会 Android 开发的朋友，把项目代码发给他，他 30 秒就能帮你编出来。

---

## ⚠️ 免责声明

本项目仅供**学习交流和技术研究**使用。
使用自动化工具可能违反王者荣耀用户协议，有封号风险。
请在训练营/人机模式测试，不要用于排位赛。