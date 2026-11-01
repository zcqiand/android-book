dependencies {
    // 访问器 libs.androidx.navigation.compose 由代码清单 11-1 的版本目录条目自动生成：
    // 目录条目里的连字符逐段变成点号，这里照抄生成名即可，不手写版本号——
    // 版本只认 11-1 里的单一出处，两处各写一个迟早打架
    implementation(libs.androidx.navigation.compose)
}
// 预期效果: Gradle Sync 通过，androidx.navigation.compose 下的 import 不再标红，导航 API 可用。