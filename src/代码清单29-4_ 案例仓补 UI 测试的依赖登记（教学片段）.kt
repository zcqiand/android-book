[versions]
# androidx.test 线两件：androidTest 通道按 androidx 惯例走 JUnit 4 线 runner
androidxTestRunner = "1.7.0"
androidxTestExtJunit = "1.3.0"

[libraries]
# ui-test 两件随 Compose BOM 2026.09.00 映射，不写死版本号
ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-test-runner = { group = "androidx.test", name = "runner", version.ref = "androidxTestRunner" }
androidx-test-ext-junit = { group = "androidx.test.ext", name = "junit", version.ref = "androidxTestExtJunit" }

# 预期效果: 模块 build.gradle.kts 补 androidTestImplementation 通道后，
# createComposeRule 与 onNodeWithText 相关 import 不再标红。