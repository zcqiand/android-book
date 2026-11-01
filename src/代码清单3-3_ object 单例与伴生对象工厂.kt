// object 单例：全局只有一份实例，计数器状态不会因为新建对象而分叉
object IdGenerator {
    private var next = 0
    fun nextId(): Int = ++next
}

data class Task(val id: Int, val title: String, val priority: Int, val isDone: Boolean) {
    companion object {
        // 工厂函数把「id 从哪来、priority 合不合法」收进类内部，
        // 调用方走这条路就构造不出非法实例——错误处理前置到入口
        fun of(title: String, priority: Int): Task {
            require(priority in 1..3) { "priority 必须在 1..3 之间，实际收到 $priority" }
            return Task(IdGenerator.nextId(), title, priority, isDone = false)
        }
    }
}

fun main() {
    val task = Task.of("整理书桌", 2)
    println(task)
    try {
        Task.of("非法任务", 5)
    } catch (e: IllegalArgumentException) {
        // require 校验失败抛的就是 IllegalArgumentException，消息来自尾 lambda
        println("被拦下: ${e.message}")
    }
}