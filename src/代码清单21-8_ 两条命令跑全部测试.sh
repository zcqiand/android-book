./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
# 预期效果: 第一条 BUILD SUCCESSFUL（单元测试四族全绿，离线可跑）；
# 第二条需设备在线，BUILD SUCCESSFUL（界面测试一族四发全绿）。