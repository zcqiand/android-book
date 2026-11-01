// Task 定义同清单 3-1；priorityLabel 扩展同清单 3-4（本章连排时直接可用）
data class Task(val id: Int, val title: String, val priority: Int, val isDone: Boolean)

val Task.priorityLabel: String
    get() = when (priority) {
        3 -> "高"
        2 -> "中"
        else -> "低"
    }

fun findUrgentTaskTitleJava(tasks: List<Task>): String {
    // 第一步：新建一个临时集合，准备装筛选结果
    val urgentTasks = ArrayList<Task>()
    // 第二步：用下标 for 循环逐条检查
    for (i in 0 until tasks.size) {
        val task = tasks[i]
        // 已完成的跳过
        if (task.isDone) {
            continue
        }
        // 优先级不够的也跳过
        if (task.priority < 3) {
            continue
        }
        urgentTasks.add(task)
    }
    // 第三步：先记成 null，回头再补第一条
    var first: Task? = null
    if (urgentTasks.size > 0) {
        first = urgentTasks[0]
    }
    // 第四步：最后才处理一条都没找到的情况
    if (first == null) {
        return "今天没有待办的高优先级任务"
    }
    // 第五步：用 + 号把展示文案拼出来
    return "[" + first.priorityLabel + "] " + first.title
}