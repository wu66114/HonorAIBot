# 🚀 不用 Android Studio 编译 APK — 完整指南

## 方案对比

| 方案 | 难度 | 需要电脑 | 需要手机 | 耗时 | 推荐度 |
|------|------|---------|---------|------|--------|
| **GitHub Actions** | ⭐ 最简单 | 任意电脑/手机浏览器 | 否 | ~5分钟 | ⭐⭐⭐⭐⭐ |
| **Termux 手机编译** | ⭐⭐ 中等 | 否 | 是(Android 7+) | ~15分钟 | ⭐⭐⭐⭐ |
| **借电脑装Android Studio** | ⭐⭐⭐ | 是 | 否 | ~10分钟 | ⭐⭐⭐ |

---

## 🥇 方案一：GitHub Actions（强烈推荐，零安装）

> **只需要一个 GitHub 账号 + 浏览器**，不需要安装任何东西

### 详细步骤

#### 第1步：注册 GitHub（1分钟）
1. 打开 https://github.com/signup
2. 填邮箱、密码、用户名 → 完成注册
3. 验证邮箱

#### 第2步：创建仓库（1分钟）
1. 登录后点击右上角 **+** → **New repository**
2. Repository name 填 `HonorAIBot`
3. 选 **Public**（私有仓库Actions免费额度有限）
4. 勾选 **Add a README file**
5. 点击 **Create repository**

#### 第3步：上传代码（2分钟）
1. 在仓库页面点击 **Add file** → **Upload files**
2. 把你电脑上的 `HonorAIBot` 文件夹**所有内容**拖拽上传
   - 或者：下载本项目的 ZIP → 解压 → 上传
3. 往下翻，Commit message 填 `add project files`
4. 点击 **Commit changes**

> 💡 **重要**：确保上传后仓库里有这些关键文件：
> - `.github/workflows/build-apk.yml` ← 自动编译脚本
> - `build.gradle` (根目录)
> - `app/build.gradle`
> - `settings.gradle`
> - `gradlew` 和 `gradlew.bat`
> - `app/src/main/` 下的所有文件

#### 第4步：一键编译（3-5分钟）
1. 在仓库页面点击 **Actions** 标签
2. 如果看到绿色提示 "Workflows aren't being run on this fork..." → 点击 **I understand my workflows, go ahead and enable them**
3. 点击左侧 **Build HonorAI Bot APK**
4. 点击 **Run workflow** → 再点 **Run workflow**
5. 等待... 页面会显示 🟡 running → 🟢 ✅
6. 点击进去 → 拉到最下面 → 下载 **HonorAIBot-APK** (就是编译好的 APK!)

#### 第5步：安装到手机
1. 把下载的 `app-debug.apk` 传到手机
2. 手机打开 → 点击安装
3. 如果提示"不允许安装" → 去设置开"允许未知来源应用"

---

## 🥈 方案二：Termux 手机直接编译

> **不需要电脑**，在 Android 手机上直接编译出 APK

### 前提条件
- Android 7.0 以上手机
- 至少 3GB 存储空间
- 稳定的网络（下载 SDK 约 500MB）

### 步骤

#### 1. 安装 Termux
- ⚠️ **不要从 Google Play 下载**（版本太旧）
- 从 **F-Droid** 下载：https://f-droid.org/packages/com.termux/
- 或直接下载 APK：https://github.com/termux/termux-app/releases

#### 2. 一键编译
打开 Termux，粘贴以下命令（一行一个回车）：

```bash
pkg install -y git wget unzip openjdk-17
git clone https://github.com/YOUR_USERNAME/HonorAIBot.git
cd HonorAIBot
bash termux_build.sh
```

> 把 `YOUR_USERNAME` 换成你的 GitHub 用户名

等待编译完成（首次约 10-20 分钟），APK 会出现在：
```
app/build/outputs/apk/debug/app-debug.apk
```

#### 3. 安装
```bash
# 复制到下载目录
cp app/build/outputs/apk/debug/app-debug.apk /storage/downloads/
```
然后在手机文件管理器里点击安装

---

## 🥉 方案三：借一台电脑用 Android Studio

如果身边有朋友/网吧有电脑：

1. 下载 Android Studio：https://developer.android.com/studio
2. 安装时选 "Standard" 安装
3. 打开后选 **Open** → 选择 HonorAIBot 文件夹
4. 等待 Gradle 同步完成（自动下载依赖）
5. 点击菜单 **Build** → **Build APK(s)**
6. APK 输出到 `app/build/outputs/apk/debug/app-debug.apk`

---

## ❓ 常见问题

**Q: GitHub Actions 要钱吗？**
免费！公开仓库每月有 2000 分钟的免费额度，编译一次只要 3-5 分钟，够用很久。

**Q: 上传代码到 GitHub 安全吗？**
本项目代码完全开源无害。如果不想公开，可以用 Private 仓库（免费用户也能用 Actions）。

**Q: 编译失败怎么办？**
- 检查仓库里是否有 `.github/workflows/build-apk.yml` 文件
- 在 Actions 页面查看红色错误信息
- 常见错误：仓库是空的/文件没传全 → 重新上传完整代码

**Q: APK 安装后打不开？**
- 检查 Android 版本 ≥ 7.0
- 检查是否开启了"未知来源"安装权限
- 这是 Debug 版 APK，正常使用没问题

**Q: 有没有更简单的方法？**
如果上面三种都嫌麻烦，最后一个办法：
> 把项目代码发给任何一个会 Android 开发的朋友，让他帮你编译一下，30秒的事。

---

## 📞 快速链接

- GitHub 注册：https://github.com/signup
- F-Droid (Termux)：https://f-droid.org/packages/com.termux/
- Android Studio：https://developer.android.com/studio
- 本项目 GitHub Actions 文档：`.github/workflows/build-apk.yml`