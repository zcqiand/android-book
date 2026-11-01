// when 做进度分级：每个分支箭头右侧的值，就是函数返回的值
fun progressLabel(percent: Int): String =
    when {
        percent >= 80 -> "即将读完"
        percent >= 40 -> "稳步推进"
        percent > 0 -> "刚开个头"
        // else 兜住其余一切输入，包括 0 和负数这类异常值
        else -> "还没开始"
    }

fun main() {
    for (percent in listOf(0, 15, 55, 92)) {
        // if 也是表达式：求出一个后缀字符串，直接赋给 mood
        val mood = if (percent >= 80) "（可冲刺）" else "（按计划来）"
        println("进度 $percent%：${progressLabel(percent)}$mood")
    }
}