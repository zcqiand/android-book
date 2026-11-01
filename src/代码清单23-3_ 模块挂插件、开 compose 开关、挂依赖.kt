plugins {
    // 加进模块既有的 plugins 块：Compose 编译器由这个插件启用
    alias(libs.plugins.android.compose.compiler)
}

android {
    buildFeatures {
        // 老工程默认不开 compose 开关；漏了它，ComposeView 相关代码全部编译不过
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.material3)
}