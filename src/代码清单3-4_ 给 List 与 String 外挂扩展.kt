data class Task(val id: Int, val title: String, val priority: Int, val isDone: Boolean) // Task 定义同清单 3-1

// 扩展函数：拿不到 List 的源码，也能给它挂上业务统计能力
fun List<Task>.completedCount(): Int = count { it.isDone }

// 扩展属性：get() 每次现算，不占实例的存储字段
val Task.priorityLabel: String
    get() = when (priority) {
        3 -> "高"
        2 -> "中"
        else -> "低"
    }

// 第 2 章的 ?. 与 ?: 在这里落成可复用的空安全工具：null 一律显示成占位破折号
fun String?.orDash(): String = this ?: "—"

fun main() {
    val tasks = listOf(
        Task(1, "读完第 3 章", 3, true),
        Task(2, "整理错题本", 2, false),
    )
    println("已完成 ${tasks.completedCount()} 项")
    println(tasks[0].priorityLabel)
    println(tasks[1].priorityLabel)
    val nickname: String? = null
    println(nickname.orDash())
    println("kotlin".orDash())
}