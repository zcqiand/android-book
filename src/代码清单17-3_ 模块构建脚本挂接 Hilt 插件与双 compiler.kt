// app 模块 build.gradle.kts 摘录：原有 android / compose 配置一律保持不动
plugins {
    // alias(libs.plugins.android.application) 与 kotlin 相关插件原样保留，此处省列
    alias(libs.plugins.ksp)   // 注解处理统一走 KSP：零 kapt，编译更快、增量更稳
    alias(libs.plugins.hilt)  // Hilt Gradle 插件：负责组件聚合生成与字节码校验
}

dependencies {
    // 运行期：Hilt 主件 + 导航补件（hiltViewModel() 所在）
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.navigation.compose)

    // 编译期：双 compiler 同走 KSP。Room 的 compiler 第 16 章已挂 KSP，
    // Hilt 与 androidx.hilt 的 compiler 挂上同一条管线即可，互不干扰、一并处理
    ksp(libs.hilt.compiler)
    ksp(libs.androidx.hilt.compiler)
}
// 运行：改完点 Gradle Sync；本清单与清单 17-4 的三处注解是一组，须一起落地后编译。
// 预期效果: 同步无报错；零注解的工程编译静默通过，报错只在工程里已有其它 Hilt 注解（如 @AndroidEntryPoint）而缺 @HiltAndroidApp 时出现——补上 @HiltAndroidApp 即过，这说明插件已生效，等着接线。