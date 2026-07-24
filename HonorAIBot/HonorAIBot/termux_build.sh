#!/bin/bash
# ============================================================
#  王者AI助手 - Termux 一键编译脚本
#  在你的 Android 手机上安装 Termux 后运行此脚本即可编译出 APK
# ============================================================
# 
# 使用方法:
#   1. 安装 Termux (从 F-Droid 下载, 不要从Play商店)
#   2. 打开 Termux, 执行: pkg install git -y
#   3. 克隆本项目: git clone https://github.com/YOUR_USERNAME/HonorAIBot.git
#   4. 进入目录: cd HonorAIBot
#   5. 运行: bash termux_build.sh
#   6. 等待编译完成, APK 在 app/build/outputs/apk/debug/
#
# 或者更简单: 直接执行以下一行命令
#   pkg install -y git && git clone https://github.com/YOUR_USERNAME/HonorAIBot.git && cd HonorAIBot && bash termux_build.sh
# ============================================================

set -e

echo ""
echo "╔════════════════════════════════════════════╗"
echo "║     🎮 王者AI助手 - Termux 一键编译      ║"
echo "╚════════════════════════════════════════════╝"
echo ""

# 检测是否在 Termux 环境
if [ -z "$TERMUX_VERSION" ] && [ -z "$PREFIX" ]; then
    echo "⚠️ 警告: 当前不在 Termux 环境中"
    echo "   此脚本设计在 Android Termux 中运行"
    echo "   在电脑上请使用: ./gradlew assembleDebug"
    echo ""
fi

# 步骤1: 安装依赖
echo "📦 [1/5] 安装编译依赖..."
if [ -n "$PREFIX" ]; then
    # Termux
    pkg update -y
    pkg install -y openjdk-17 git wget unzip 2>&1 | tail -3
else
    # Linux/macOS
    echo "   检测到非Termux环境, 请确认已安装 JDK 17 和 Git"
    which java || { echo "❌ 未找到Java, 请先安装JDK 17"; exit 1; }
    which git || { echo "❌ 未找到Git"; exit 1; }
fi
echo "   ✅ 依赖安装完成"
echo ""

# 步骤2: 下载 Android SDK Command Line Tools
echo "📱 [2/5] 设置 Android SDK..."
SDK_ROOT="${HOME}/android-sdk"
mkdir -p "$SDK_ROOT/cmdline-tools"

if [ ! -f "$SDK_ROOT/cmdline-tools/bin/sdkmanager" ]; then
    echo "   下载 Android SDK Command Line Tools..."
    cd /tmp
    if [ -n "$PREFIX" ]; then
        # Termux - 下载适配的版本
        wget -q "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" -O sdk-tools.zip 2>&1 || true
    else
        wget -q "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" -O sdk-tools.zip 2>&1 || true
    fi
    
    if [ -f sdk-tools.zip ] && [ -s sdk-tools.zip ]; then
        unzip -q sdk-tools.zip -d "$SDK_ROOT/cmdline-tools/"
        mv "$SDK_ROOT/cmdline-tools/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest" 2>/dev/null || true
        rm sdk-tools.zip
        echo "   ✅ SDK 下载完成"
    else
        echo "   ⚠️ SDK 下载失败 (网络问题)"
        echo "   尝试使用环境变量中的 SDK..."
        if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
            echo "   ❌ 未找到 Android SDK, 无法继续"
            echo "   请手动安装 Android SDK 或检查网络连接"
            exit 1
        fi
        SDK_ROOT="${ANDROID_HOME:-$ANDROID_SDK_ROOT}"
    fi
else
    echo "   ✅ SDK 已存在, 跳过下载"
fi

# 设置环境变量
export ANDROID_HOME="$SDK_ROOT"
export ANDROID_SDK_ROOT="$SDK_ROOT"
export PATH="$SDK_ROOT/cmdline-tools/latest/bin:$PATH"

echo "   ANDROID_HOME=$ANDROID_HOME"
echo ""

# 步骤3: 安装 SDK 组件
echo "🔧 [3/5] 安装 SDK 组件..."
if [ -f "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" ]; then
    yes | sdkmanager --licenses > /dev/null 2>&1 || true
    sdkmanager "platforms;android-34" "build-tools;34.0.0" "platform-tools" 2>&1 | tail -5
    echo "   ✅ SDK 组件安装完成"
else
    echo "   ⚠️ sdkmanager 不可用, 跳过组件安装"
fi
echo ""

# 步骤4: 编译项目
echo "⚙️ [4/5] 编译 APK..."
cd "$(dirname "$0")"

# 确保 gradlew 有执行权限
chmod +x ./gradlew 2>/dev/null || true

# 设置 JVM 内存 (Termux 设备内存可能有限)
export GRADLE_OPTS="-Xmx512m -Xms128m"

# 执行编译
echo "   开始 Gradle 构建 (首次约5-15分钟)..."
./gradlew assembleDebug --no-daemon --stacktrace 2>&1 | tail -30

echo ""
echo "   ✅ 编译完成!"
echo ""

# 步骤5: 输出结果
echo "📲 [5/5] APK 输出..."
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_PATH" ]; then
    APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
    echo ""
    echo "╔════════════════════════════════════════════╗"
    echo "║  ✅ APK 编译成功!                         ║"
    echo "║                                            ║"
    echo "║  文件路径: $APK_PATH"
    echo "║  文件大小: $APK_SIZE"
    echo "║                                            ║"
    echo "║  安装命令: adb install $APK_PATH"
    echo "║  或传到手机直接点击安装                     ║"
    echo "╚════════════════════════════════════════════╝"
    echo ""
    
    # 在 Termux 中尝试安装到本机
    if [ -n "$TERMUX_VERSION" ]; then
        echo "📲 是否在当前设备直接安装? (y/n)"
        read -r INSTALL
        if [ "$INSTALL" = "y" ] || [ "$INSTALL" = "Y" ]; then
            # 尝试安装
            if command -v pm > /dev/null; then
                pm install "$APK_PATH" 2>&1 && echo "✅ 安装成功!" || echo "⚠️ 安装需要授权, 请手动安装"
            else
                echo "请手动复制APK到手机并安装:"
                echo "  cp $APK_PATH /storage/downloads/"
            fi
        fi
    fi
else
    echo "❌ 未找到 APK 文件, 编译可能失败"
    echo "   请检查上面的错误信息"
    echo "   或尝试在 Android Studio 中打开项目编译"
    exit 1
fi