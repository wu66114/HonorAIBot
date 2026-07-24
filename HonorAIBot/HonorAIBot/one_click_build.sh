#!/bin/bash
# ============================================================
#  王者AI助手 - 一键编译APK脚本 (电脑端)
#  自动检测环境，选择合适的编译方式
# ============================================================
# 
# 使用方法:
#   Linux/Mac: bash one_click_build.sh
#   Windows: 双击 build.bat 或在Git Bash中运行
#
# 脚本会自动:
#   1. 检测系统环境 (Linux/Mac/Windows/Termux)
#   2. 安装/检查 JDK 17
#   3. 安装/检查 Android SDK
#   4. 编译生成 APK
#   5. 输出 APK 路径
# ============================================================

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
NC='\033[0m' # No Color

print_banner() {
    echo ""
    echo -e "${PURPLE}╔══════════════════════════════════════════════════╗${NC}"
    echo -e "${PURPLE}║                                              ║${NC}"
    echo -e "${PURPLE}║   ${BLUE}🎮 王者AI助手 - 一键编译工具${PURPLE}           ║${NC}"
    echo -e "${PURPLE}║                                              ║${NC}"
    echo -e "${PURPLE}║   支持英雄: ⚡狂铁 🗡️曹操 🔥哪吒              ║${NC}"
    echo -e "${PURPLE}╚══════════════════════════════════════════════════╝${NC}"
    echo ""
}

print_step() {
    echo -e "${BLUE}▶ $1${NC}"
}

print_ok() {
    echo -e "${GREEN}  ✅ $1${NC}"
}

print_warn() {
    echo -e "${YELLOW}  ⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}  ❌ $1${NC}"
}

print_banner

# 检测运行环境
print_step "检测运行环境..."
OS="unknown"
if [[ "$OSTYPE" == "linux-gnu"* ]]; then
    if [ -n "$TERMUX_VERSION" ]; then
        OS="termux"
        print_ok "检测到 Termux (Android)"
    else
        OS="linux"
        print_ok "检测到 Linux"
    fi
elif [[ "$OSTYPE" == "darwin"* ]]; then
    OS="macos"
    print_ok "检测到 macOS"
elif [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" ]]; then
    OS="windows"
    print_ok "检测到 Windows"
else
    print_warn "未知系统: $OSTYPE"
fi

# 检查 Java
print_step "检查 Java 环境..."
JAVA_VERSION=""
if command -v javac >/dev/null 2>&1; then
    JAVA_VERSION=$(javac -version 2>&1 | cut -d' ' -f2 | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge 17 ] 2>/dev/null; then
        print_ok "JDK $JAVA_VERSION 已安装"
    else
        print_warn "JDK版本过低 ($JAVA_VERSION), 需要 JDK 17+"
    fi
elif command -v java >/dev/null 2>&1; then
    print_warn "只有 JRE, 没有 JDK (javac 不可用)"
    JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
else
    print_warn "未安装 Java"
fi

# 检查/安装 JDK
if [ -z "$JAVA_VERSION" ] || [ "$JAVA_VERSION" -lt 17 ] 2>/dev/null; then
    print_step "尝试安装 JDK 17..."
    
    case "$OS" in
        "linux")
            # 尝试多种包管理器
            if command -v apt-get >/dev/null 2>&1; then
                apt-get update -qq 2>/dev/null && apt-get install -y -qq openjdk-17-jdk-headless 2>&1 | tail -3
            elif command -v yum >/dev/null 2>&1; then
                yum install -y java-17-openjdk-devel 2>&1 | tail -3
            elif command -v pacman >/dev/null 2>&1; then
                pacman -S --noconfirm jdk17-openjdk 2>&1 | tail -3
            fi
            ;;
        "macos")
            if command -v brew >/dev/null 2>&1; then
                brew install openjdk@17 2>&1 | tail -3
            else
                print_error "请先安装 Homebrew: https://brew.sh"
                print_error "或手动安装 JDK 17: https://adoptium.net"
            fi
            ;;
        "termux")
            pkg install -y openjdk-17 2>&1 | tail -3
            ;;
        "windows")
            print_error "Windows请手动安装 JDK 17:"
            echo "  https://adoptium.net/temurin/releases/?version=17"
            exit 1
            ;;
    esac
    
    # 验证安装
    if command -v javac >/dev/null 2>&1; then
        print_ok "JDK 安装成功: $(javac -version 2>&1)"
    else
        print_error "JDK 自动安装失败, 请手动安装 JDK 17"
        echo ""
        echo "  下载地址: https://adoptium.net/temurin/releases/?version=17"
        echo "  安装后重新运行此脚本"
        exit 1
    fi
fi

# 检查 Android SDK
print_step "检查 Android SDK..."
SDK_OK=false
if [ -n "$ANDROID_HOME" ] && [ -d "$ANDROID_HOME" ]; then
    print_ok "ANDROID_HOME=$ANDROID_HOME"
    SDK_OK=true
elif [ -n "$ANDROID_SDK_ROOT" ] && [ -d "$ANDROID_SDK_ROOT" ]; then
    print_ok "ANDROID_SDK_ROOT=$ANDROID_SDK_ROOT"
    export ANDROID_HOME="$ANDROID_SDK_ROOT"
    SDK_OK=true
else
    print_warn "未设置 ANDROID_HOME"
fi

# 尝试安装 Android SDK
if [ "$SDK_OK" = false ]; then
    print_step "尝试安装 Android SDK Command Line Tools..."
    
    INSTALL_DIR="$HOME/android-sdk"
    mkdir -p "$INSTALL_DIR/cmdline-tools"
    
    # 下载
    TMP_ZIP="/tmp/android-sdk-tools.zip"
    DL_OK=false
    
    if command -v curl >/dev/null 2>&1; then
        if curl -sL --connect-timeout 15 \
            "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" \
            -o "$TMP_ZIP" 2>&1; then
            DL_OK=true
        fi
    elif command -v wget >/dev/null 2>&1; then
        if wget -q --timeout=15 \
            "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" \
            -O "$TMP_ZIP" 2>&1; then
            DL_OK=true
        fi
    fi
    
    if [ "$DL_OK" = true ] && [ -f "$TMP_ZIP" ] && [ -s "$TMP_ZIP" ]; then
        # 解压
        cd "$INSTALL_DIR/cmdline-tools"
        unzip -q "$TMP_ZIP"
        # 重命名目录
        if [ -d "cmdline-tools" ]; then
            mv cmdline-tools latest
        else
            # 文件直接解压出来了
            mkdir -p latest
            mv * latest/ 2>/dev/null || true
        fi
        rm -f "$TMP_ZIP"
        
        export ANDROID_HOME="$INSTALL_DIR"
        export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
        
        print_ok "Android SDK 下载完成"
        
        # 安装 SDK 组件
        print_step "安装 SDK 组件 (platforms/android-34, build-tools)..."
        yes | sdkmanager --licenses > /dev/null 2>&1 || true
        sdkmanager "platforms;android-34" "build-tools;34.0.0" "platform-tools" 2>&1 | tail -5
        print_ok "SDK 组件安装完成"
    else
        print_error "Android SDK 下载失败"
        echo ""
        echo "  请手动安装 Android SDK:"
        echo "  1. 下载 cmdline-tools: https://developer.android.com/studio"
        echo "  2. 解压到 ~/android-sdk/cmdline-tools/latest/"
        echo "  3. 设置环境变量 ANDROID_HOME"
        echo "  4. 运行: sdkmanager \"platforms;android-34\" \"build-tools;34.0.0\""
        echo ""
        echo "  或者使用 GitHub Actions 方案 (不需要本地SDK):"
        echo "  查看 GITHUB_BUILD.md 文件"
        exit 1
    fi
fi

# 设置环境变量
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"

# 编译项目
print_step "开始编译 APK..."
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

# 设置 Gradle 内存
export GRADLE_OPTS="-Xmx1024m -Xms256m"

# 给 gradlew 执行权限
chmod +x ./gradlew 2>/dev/null || true

# 清理旧构建
print_step "清理旧构建..."
./gradlew clean --no-daemon 2>&1 | tail -3

# 编译
print_step "编译 Debug APK (首次约5-15分钟)..."
echo ""
./gradlew assembleDebug --no-daemon 2>&1
BUILD_RESULT=$?

echo ""

if [ $BUILD_RESULT -eq 0 ]; then
    APK_PATH="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
    if [ -f "$APK_PATH" ]; then
        APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
        
        echo -e "${GREEN}╔══════════════════════════════════════════════════╗${NC}"
        echo -e "${GREEN}║                                              ║${NC}"
        echo -e "${GREEN}║   🎉 APK 编译成功!                            ║${NC}"
        echo -e "${GREEN}║                                              ║${NC}"
        echo -e "${GREEN}║   文件: app-debug.apk                        ║${NC}"
        echo -e "${GREEN}║   大小: $APK_SIZE${' ' * 30}${NC}"
        echo -e "${GREEN}║   路径: $APK_PATH${NC}"
        echo -e "${GREEN}║                                              ║${NC}"
        echo -e "${GREEN}╚══════════════════════════════════════════════════╝${NC}"
        echo ""
        echo "📲 安装到手机:"
        echo "   adb install \"$APK_PATH\""
        echo ""
        echo "📦 或直接传到手机点击安装"
        echo ""
        echo "🚀 下一步:"
        echo "   1. 安装APK → 2. 开启无障碍服务 → 3. 选择英雄 → 4. 启动AI"
        echo ""
        echo "📖 详细教程: 查看 GITHUB_BUILD.md 或 README.md"
    else
        print_error "APK 文件未生成"
        exit 1
    fi
else
    print_error "编译失败 (退出码: $BUILD_RESULT)"
    echo ""
    echo "可能的原因:"
    echo "  1. 网络问题导致依赖下载失败 → 重试一次"
    echo "  2. SDK 组件缺失 → 运行: sdkmanager \"platforms;android-34\""
    echo "  3. 内存不足 → 设置: export GRADLE_OPTS=\"-Xmx512m\""
    echo ""
    echo "推荐替代方案: 使用 GitHub Actions (查看 GITHUB_BUILD.md)"
    exit 1
fi