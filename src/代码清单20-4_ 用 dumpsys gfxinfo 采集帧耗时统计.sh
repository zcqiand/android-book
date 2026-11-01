# 第一发：清零统计，随后执行「敲入 android 十个字符」操作脚本
adb shell dumpsys gfxinfo com.example.recompositiondemo reset
# 第二发：操作完成后读取帧统计，关注 Janky frames 占比与 P90/P95/P99 三行
adb shell dumpsys gfxinfo com.example.recompositiondemo