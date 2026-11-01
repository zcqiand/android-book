data class Task(val id: Int, val title: String, val priority: Int, val isDone: Boolean) // Task 定义同清单 3-1

val Task.priorityLabel: String // priorityLabel 同清单 3-4
    get() = when (priority) {
        3 -> "高"
        2 -> "中"
        else -> "低"
    }

// 解析外部输入永远走安全版：不合法输入不抛异常，直接落到默认值 1
fun parsePriority(raw: String): Int = raw.trim().toIntOrNull() ?: 1

fun main() {
    val tasks = listOf(
        Task(1, "读完第 3 章", 3, false),
        Task(2, "整理错题本", 1, true),
        Task(3, "写练习题", 2, false),
        Task(4, "预习第 4 章", 3, false),
    )
    val pending = tasks
        .filter { !it.isDone && it.priority >= 2 }
        .map { "[${it.priorityLabel}] ${it.title}" }
    pending.forEach(::println)
    // firstOrNull 找不到时给出 null，用 ?: 落到兜底文案而不是硬崩
    val firstUrgent = tasks
        .filter { !it.isDone && it.priority >= 3 }
        .map { "[${it.priorityLabel}] ${it.title}" }
        .firstOrNull() ?: "今天没有待办任务"
    println(firstUrgent)
    println(parsePriority(" 2 "))
    println(parsePriority("abc"))
}