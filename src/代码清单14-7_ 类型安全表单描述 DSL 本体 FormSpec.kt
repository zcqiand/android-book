package com.example.formdsl

// 字段种类：文本与数字，各自的合法约束不同
enum class FieldKind { TEXT, NUMBER }

// 约束统一建模；required 拆成独立标记，其余进约束列表
sealed interface Constraint {
    data class MinLength(val min: Int) : Constraint
    data class Range(val min: Int, val max: Int) : Constraint
}

class FieldSpec internal constructor(
    val name: String,
    val kind: FieldKind,
    internal val required: Boolean,
    internal val constraints: List<Constraint>
)

// 文本字段的构建器：只暴露文本字段的合法选项
class TextBuilder internal constructor(private val name: String) {
    internal var required = false
    internal val constraints = mutableListOf<Constraint>()
    fun required() { required = true }
    fun minLength(min: Int) {
        // 错误处理：约束参数不合法在构建期就报
        require(min > 0) { "minLength 须为正数，收到 $min" }
        constraints += Constraint.MinLength(min)
    }
    internal fun build() = FieldSpec(name, FieldKind.TEXT, required, constraints.toList())
}

// 数字字段的构建器：range 只长在这里，文本块里写 range 编译不过（见清单 14-8）
class NumberBuilder internal constructor(private val name: String) {
    internal var required = false
    internal val constraints = mutableListOf<Constraint>()
    fun required() { required = true }
    fun range(min: Int, max: Int) {
        require(min <= max) { "range 下界不能大于上界：$min > $max" }
        constraints += Constraint.Range(min, max)
    }
    internal fun build() = FieldSpec(name, FieldKind.NUMBER, required, constraints.toList())
}

class FormSpec private constructor(val id: String) {
    private val registered = mutableListOf<FieldSpec>()
    val fields: List<FieldSpec> get() = registered
    fun text(name: String, block: TextBuilder.() -> Unit = {}) {
        register(TextBuilder(name).apply(block).build())
    }
    fun number(name: String, block: NumberBuilder.() -> Unit = {}) {
        register(NumberBuilder(name).apply(block).build())
    }
    private fun register(spec: FieldSpec) {
        // 错误处理：字段重名属于内容校验，构建期拦截
        require(registered.none { it.name == spec.name }) { "字段名重复：${spec.name}" }
        registered += spec
    }
    companion object {
        // DSL 总入口：块内的 this 是 FormSpec，字段只可能注册进这张表
        fun build(id: String, block: FormSpec.() -> Unit): FormSpec =
            FormSpec(id).apply(block)
    }
}

fun main() {
    val profileForm = FormSpec.build(id = "profile") {
        text("昵称") {
            required()
            minLength(2)
        }
        number("年龄") {
            required()
            range(min = 1, max = 120)
        }
        text("个性签名")
    }
    println("表单 ${profileForm.id} 共 ${profileForm.fields.size} 个字段")
    try {
        FormSpec.build(id = "broken") {
            text("昵称")
            text("昵称")
        }
    } catch (e: IllegalArgumentException) {
        println("拦截：${e.message}")
    }
}
// 运行：直接运行 main。
// 预期效果: 先输出「表单 profile 共 3 个字段」，再输出「拦截：字段名重复：昵称」。