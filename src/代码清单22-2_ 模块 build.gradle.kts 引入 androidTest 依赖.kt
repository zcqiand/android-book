dependencies {
    // androidTestImplementation：只进测试 APK，不进交付产物——集成测试的依赖一律走这条配置
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.androidx.test.ext.junit)
}
// 预期效果: Gradle Sync 通过；androidTest 源集可 import androidx.test.uiautomator 与 androidx.test.ext.junit。