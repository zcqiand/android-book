data class Task(val id: Int, val title: String, val priority: Int, val isDone: Boolean)

fun main() {
    val task = Task(1, "读完第 3 章", 3, false)
    // 数据类自动生成 toString，实例可以直接打印出全部字段
    println(task)
    // 同字段的两份实例自动 equals 为 true——equals/hashCode 由编译器生成，不用手写
    val sameTask = Task(1, "读完第 3 章", 3, false)
    println("同字段实例相等: ${task == sameTask}")
    // copy 只替换指定字段，其余字段原样带过去，改一个状态不必重建整个对象
    val doneTask = task.copy(isDone = true)
    println(doneTask)
}