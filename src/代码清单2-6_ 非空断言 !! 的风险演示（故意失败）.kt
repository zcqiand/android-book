// 与清单 2-4 同款的查昵称函数，此处重新完整定义，保持本清单可独立粘贴运行
fun findNickname(userId: Int): String? =
    when (userId) {
        1 -> "小鹿"
        2 -> "阿澈"
        else -> null
    }

fun main() {
    // 第一次非空断言赌对了：值确实非空，正常取出长度
    println(findNickname(1)!!.length)
    // 第二次非空断言赌错了：!! 在运行时抛出 NullPointerException，程序中止
    println(findNickname(3)!!)
}