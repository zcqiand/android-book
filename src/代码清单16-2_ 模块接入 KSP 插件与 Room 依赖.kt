plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // KSP 插件激活后，dependencies 里的 ksp(...) 配置才有归属
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    // 编译期一件：注解处理器走 ksp 配置，由 KSP 在编译期生成实现类
    ksp(libs.room.compiler)
}
// 运行：Gradle Sync（Android Studio 中点击 Sync Now）。
// 预期效果: 同步通过，androidx.room 包下的 import 不再标红。