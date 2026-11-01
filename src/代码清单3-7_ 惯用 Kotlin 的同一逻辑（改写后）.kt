fun findUrgentTaskTitle(tasks: List<Task>): String =
    tasks.asSequence()
        .filter { !it.isDone && it.priority >= 3 }
        .map { "[${it.priorityLabel}] ${it.title}" }
        .firstOrNull() ?: "今天没有待办的高优先级任务"

fun main() {
    val tasks = listOf(
        Task(1, "读完第 3 章", 2, true),
        Task(2, "整理错题本", 1, false),
        Task(3, "写练习题", 3, false),
        Task(4, "预习第 4 章", 3, true),
    )
    val resultJava = findUrgentTaskTitleJava(tasks)
    val resultKt = findUrgentTaskTitle(tasks)
    println(resultJava)
    println(resultKt)
    // check 条件不满足就抛 IllegalStateException——两种写法必须等价，等价性也交给代码盯着
    check(resultJava == resultKt) { "两种写法结果不一致: $resultJava vs $resultKt" }
    println("两种写法结果一致")
    // 空列表走 ?: 兜底分支，验证「找不到」路径
    println(findUrgentTaskTitle(emptyList()))
}