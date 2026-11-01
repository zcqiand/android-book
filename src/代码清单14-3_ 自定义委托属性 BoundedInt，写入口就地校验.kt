package com.example.kotlinadvanced

import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

// 委托协议的完整实现：getValue 管读，setValue 管写，写入口正是校验的天然位置
class BoundedInt(
    private var current: Int,
    private val min: Int,
    private val max: Int
) : ReadWriteProperty<Any?, Int> {
    override fun getValue(thisRef: Any?, property: KProperty<*>): Int = current
    override fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) {
        // 错误处理：越界写入在赋值现场抛出，消息带上属性名，坏值进不了对象
        require(value in min..max) {
            "${property.name} 须在 $min~$max 之间，收到 $value"
        }
        current = value
    }
}

class Player {
    var health by BoundedInt(100, min = 0, max = 100)
}

fun main() {
    val player = Player()
    player.health -= 10
    println(player.health)
    try {
        player.health = 150
    } catch (e: IllegalArgumentException) {
        println("拦截：${e.message}")
    }
}
// 运行：直接运行 main。
// 预期效果: 先输出 90，再输出「拦截：health 须在 0~100 之间，收到 150」。