#!/bin/bash
# 王者AI助手 APK构建脚本
# 使用方法: 在Android Studio中打开本项目后自动构建
# 或使用命令行: ./gradlew assembleDebug

echo "=========================================="
echo "  王者AI助手 (HonorAIBot) APK构建脚本"
echo "=========================================="
echo ""

# 检查环境
echo "[1/4] 检查构建环境..."

if ! command -v java &> /dev/null; then
    echo "❌ 未找到Java, 请安装JDK 17+"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
echo "  ✓ Java版本: $JAVA_VERSION"

# 检查Android SDK
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
    echo "  ⚠️ 未设置ANDROID_HOME或ANDROID_SDK_ROOT环境变量"
    echo "  请在Android Studio中打开项目自动构建"
else
    echo "  ✓ Android SDK: ${ANDROID_HOME:-$ANDROID_SDK_ROOT}"
fi

echo ""
echo "[2/4] 项目结构:"
find . -name "*.kt" -o -name "*.xml" -o -name "*.gradle" | head -30 | while read f; do
    echo "  📄 $f"
done

echo ""
echo "[3/4] 构建说明:"
echo "  方式一 (推荐): 用Android Studio打开本项目目录"
echo "    1. 等待Gradle同步完成"
echo "    2. 点击 Build → Build Bundle(s) / APK(s) → Build APK(s)"
echo "    3. APK输出到 app/build/outputs/apk/debug/"
echo ""
echo "  方式二 (命令行):"
echo "    1. 安装Android SDK Command Line Tools"
echo "    2. 执行: ./gradlew assembleDebug"
echo "    3. APK输出到 app/build/outputs/apk/debug/"

echo ""
echo "[4/4] 项目统计:"
KT_FILES=$(find . -name "*.kt" | wc -l)
XML_FILES=$(find . -name "*.xml" | wc -l)
GRADLE_FILES=$(find . -name "*.gradle" | wc -l)
TOTAL_LINES=$(find . \( -name "*.kt" -o -name "*.xml" -o -name "*.gradle" \) -exec cat {} \; | wc -l)

echo "  Kotlin源文件: $KT_FILES 个"
echo "  XML资源文件: $XML_FILES 个"
echo "  Gradle构建文件: $GRADLE_FILES 个"
echo "  总代码行数: ~$TOTAL_LINES 行"

echo ""
echo "=========================================="
echo "  构建脚本执行完成"
echo "=========================================="