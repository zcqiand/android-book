# ① 检出冻结 tag 并同步（与 29.4 节操作单第①步、33.5 节第①发同款）
git checkout v0.1.0-20261031

# ② JVM 全量回归：12 只测试类 113 发用例，不依赖服务端
./gradlew test

# ③ debug 出包装机冒烟（minSdk 29，Android 10 及以上设备可装）
./gradlew assembleDebug

# ④ release 正式包（规划态）：先按清单 24-3 铸 keystore、按清单 24-4 立签名配置，
#    再出包（无 flavor，任务名为 bundleRelease）并按 24.4 节做产物核对与 bundletool 验证
# ./gradlew bundleRelease