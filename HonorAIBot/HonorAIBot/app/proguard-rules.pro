# 保留无障碍服务
-keep class com.honorai.bot.service.GameAccessibilityService { *; }

# 保留数据模型
-keep class com.honorai.bot.core.** { *; }

# Kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
-keepclassmembers class **$* {
    volatile <fields>;
}