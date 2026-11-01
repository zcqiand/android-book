package com.example.kotlinadvanced

// 误用一：缺上界就去比大小
fun <T> pickAny(first: T, second: T): T =
    if (first >= second) first else second
// 编译错误（Kotlin 2.x 实编）：candidate compareTo inapplicable：裸 T 没有 Comparable 上界，全部比较候选不可用
// 裸 T 没有比大小的证件，编译器拒绝放行

// 误用二：该只读的地方动了写心
class OpenHistory<T>(private val entries: List<T>) {
    fun add(item: T) { /* 省略：可变的容器保持不变 */ }
    fun latest(): T = entries.last()
}

fun misuseVariance() {
    val dogHistory = OpenHistory(listOf(Dog("旺财")))
    val animalHistory: OpenHistory<Animal> = dogHistory
    // 编译错误（Kotlin 2.x 实编）：initializer type mismatch: expected OpenHistory<Animal>, actual OpenHistory<Dog>
    // 不变的 T 挡住父子关系外传：否则 animalHistory.add(Cat(...)) 就能把猫塞进狗的历史
}

// 误用三：只会校验字符串的对象冒充万能校验器
val lengthValidator = object : Validator<String> {
    override fun validate(value: String): Boolean = value.length <= 20
}
val misuse: Validator<Any> = lengthValidator
// 编译错误（Kotlin 2.x 实编）：initializer type mismatch: expected Validator<Any>, actual Validator<String>
// in 方向挡住「以小充大」：拿它去校验 Int，第一条就露馅