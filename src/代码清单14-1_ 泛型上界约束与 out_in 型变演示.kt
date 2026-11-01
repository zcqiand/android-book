package com.example.kotlinadvanced

// 上界约束：T 必须实现 Comparable<T>，否则调用点编译不过
fun <T : Comparable<T>> pickPreferred(first: T, second: T): T =
    if (first >= second) first else second

// 协变：History 只对外产出 T，因此 History<Dog> 可以安全地当作 History<Animal> 使用
class History<out T>(private val entries: List<T>) {
    // 错误处理：空历史没有「最近一条」，require 把坏状态拦在读取之前
    fun latest(): T {
        require(entries.isNotEmpty()) { "空历史没有最近一条可取" }
        return entries.last()
    }
    fun latestOrNull(): T? = entries.lastOrNull()
}

interface Animal {
    val name: String
}
data class Dog(override val name: String) : Animal

// 逆变：校验器只消费 T。能校验任意对象的「非空校验器」，当然也能校验字符串
interface Validator<in T> {
    fun validate(value: T): Boolean
}

val notBlankValidator = object : Validator<Any> {
    override fun validate(value: Any): Boolean = value.toString().isNotBlank()
}

fun main() {
    // 上界约束生效：Int 实现了 Comparable<Int>，调用合法
    println(pickPreferred(3, 7))
    // 型变生效：History<Dog> 交给 History<Animal> 的位置
    val dogHistory: History<Animal> = History(listOf(Dog("旺财")))
    println(dogHistory.latest().name)
    // 逆变生效：Validator<Any> 可以交给需要 Validator<String> 的位置
    val stringValidator: Validator<String> = notBlankValidator
    val nickname = "  "
    if (!stringValidator.validate(nickname)) {
        println("校验未通过：昵称不能是空白")
    }
}
// 运行：直接运行 main。
// 预期效果: 依次输出 7、旺财、校验未通过：昵称不能是空白。