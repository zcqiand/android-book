package com.example.kotlinadvanced

class MenuBuilder {
    private val items = mutableListOf<String>()
    // 块内能调到的 item 只长在 MenuBuilder 上：想加条目，只能走这个类型给出的入口
    fun item(label: String) {
        // 错误处理：重复条目属于内容校验，构建期用 require 拦下
        require(label !in items) { "菜单条目重复：$label" }
        items += label
    }
    fun size(): Int = items.size
}

// 带接收者的 lambda：MenuBuilder.() -> Unit 让块内的 this 指向新建的 MenuBuilder
fun menu(block: MenuBuilder.() -> Unit): MenuBuilder =
    MenuBuilder().apply(block)

fun main() {
    val mainMenu = menu {
        item("首页")
        item("设置")
    }
    println("菜单共 ${mainMenu.size()} 项")
    try {
        menu {
            item("首页")
            item("首页")
        }
    } catch (e: IllegalArgumentException) {
        println("拦截：${e.message}")
    }
}
// 运行：直接运行 main。
// 预期效果: 先输出「菜单共 2 项」，再输出「拦截：菜单条目重复：首页」。