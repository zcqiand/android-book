plugins {
    // 三个插件全走 alias：版本不在本文件，在 libs.versions.toml 里
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.hellocompose"
    compileSdk = 36   // 编译用哪一版 SDK

    defaultConfig {
        applicationId = "com.example.hellocompose"
        minSdk = 24        // 保持新建模板默认值：本书示例不依赖更低系统版本
        targetSdk = 36     // 行为合规目标版本（Google Play 现行强制线）
        versionCode = 1
        versionName = "1.0"
    }

    // AGP 9.x 要求 JDK 17，编译目标对齐到 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // 平台依赖：把 BOM 引进来，族内 Compose 库版本全跟它对齐
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    // 图标扩展包：显式声明（坐标 androidx.compose.material:material-icons-extended，1.7.8），
    // 缺了这行，第 7 章一用图标就编译失败
    implementation(libs.androidx.material.icons.extended)
}