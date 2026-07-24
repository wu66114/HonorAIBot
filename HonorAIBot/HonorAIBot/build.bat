@echo off
REM ============================================================
REM   王者AI助手 - Windows 一键编译脚本
REM ============================================================
REM
REM 使用方法:
REM   双击此文件，或在CMD中运行: build.bat
REM
REM 前置要求:
REM   1. 安装 JDK 17: https://adoptium.net/temurin/releases/?version=17
REM   2. 安装 Android Studio: https://developer.android.com/studio
REM      (只需要SDK, 不用打开IDE)
REM   3. 设置环境变量:
REM      ANDROID_HOME = C:\Users\%USERNAME%\AppData\Local\Android\Sdk
REM
REM ============================================================

chcp 65001 >nul
setlocal EnableDelayedExpansion

echo.
echo ╔══════════════════════════════════════════════════╗
echo ║                                                ║
echo ║   🎮 王者AI助手 - Windows 编译工具             ║
echo ║                                                ║
echo ╚══════════════════════════════════════════════════╝
echo.

REM 检查 Java
echo ▶ 检查 Java 环境...
where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo   ❌ 未找到 Java
    echo.
    echo 请先安装 JDK 17:
    echo   https://adoptium.net/temurin/releases/?version=17
    echo.
    echo 安装后重新运行此脚本
    pause
    exit /b 1
)

for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set "JAVA_VER=%%g"
)
set "JAVA_VER=%JAVA_VER:"=%"
echo   ✅ Java 版本: %JAVA_VER%

REM 检查 JDK (javac)
where javac >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo   ❌ 未找到 javac (只有JRE, 需要JDK)
    echo.
    echo 请安装 JDK 17: https://adoptium.net/temurin/releases/?version=17
    pause
    exit /b 1
)
echo   ✅ JDK 已安装
echo.

REM 检查 Android SDK
echo ▶ 检查 Android SDK...
if "%ANDROID_HOME%"=="" (
    REM 尝试默认路径
    set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
)

if exist "%ANDROID_HOME%" (
    echo   ✅ ANDROID_HOME=%ANDROID_HOME%
) else (
    echo   ❌ 未找到 Android SDK
    echo.
    echo 请安装 Android Studio 或单独安装 SDK:
    echo   https://developer.android.com/studio
    echo.
    echo 安装后设置环境变量 ANDROID_HOME
    pause
    exit /b 1
)
echo.

REM 设置 PATH
set "PATH=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\cmdline-tools\latest\bin;%PATH%"

REM 检查 SDK 组件
echo ▶ 检查 SDK 组件...
if exist "%ANDROID_HOME%\platforms\android-34" (
    echo   ✅ Android 34 platform 已安装
) else (
    echo   ⚠️ 正在安装 Android 34 platform...
    call sdkmanager "platforms;android-34" 2>&1 | findstr /i "Downloading"
)
echo.

if exist "%ANDROID_HOME%\build-tools\34.0.0" (
    echo   ✅ Build Tools 34.0.0 已安装
) else (
    echo   ⚠️ 正在安装 Build Tools 34.0.0...
    call sdkmanager "build-tools;34.0.0" 2>&1 | findstr /i "Downloading"
)
echo.

REM 编译
echo ▶ 开始编译 APK...
echo.

set "GRADLE_OPTS=-Xmx1024m -Xms256m"

call gradlew.bat assembleDebug --no-daemon
set "RESULT=%ERRORLEVEL%"
echo.

if %RESULT% equ 0 (
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        echo ╔══════════════════════════════════════════════════╗
        echo ║                                                ║
        echo ║   🎉 APK 编译成功!                              ║
        echo ║                                                ║
        echo ║   文件: app-debug.apk                           ║
        echo ║   路径: app\build\outputs\apk\debug\            ║
        echo ║                                                ║
        echo ╚══════════════════════════════════════════════════╝
        echo.
        echo 下一步:
        echo   1. 把 app-debug.apk 传到手机
        echo   2. 手机点击安装
        echo   3. 开启无障碍服务
        echo   4. 选择英雄 → 启动AI
        echo.
    ) else (
        echo ❌ APK 文件未生成
    )
) else (
    echo ❌ 编译失败 ^(错误码: %RESULT%^)
    echo.
    echo 排查步骤:
    echo   1. 确认 JDK 17 已安装
    echo   2. 确认 ANDROID_HOME 已设置
    echo   3. 运行: sdkmanager "platforms;android-34"
    echo   4. 查看上方错误信息
    echo.
    echo 推荐方案: 使用 GitHub Actions 云端编译
    echo   查看 GITHUB_BUILD.md 文件
)

echo.
pause
endlocal