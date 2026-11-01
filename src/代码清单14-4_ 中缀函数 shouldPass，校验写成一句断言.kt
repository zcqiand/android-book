package com.example.kotlinadvanced

// 中缀函数：恰一个参数的扩展函数加 infix 标记，调用时省点号与括号
infix fun <T> T.shouldPass(check: (T) -> Boolean): T {
    // 错误处理：校验不过就地失败，check 抛出的消息说明谁没过
    check(check(this)) { "校验未通过：$this 不满足给定规则" }
    return this
}

fun main() {
    val phoneNumber = "13800138000"
    phoneNumber shouldPass { it.length == 11 }
    println("手机号校验通过")

    val name = "  "
    try {
        name shouldPass { it.isNotBlank() }
    } catch (e: IllegalStateException) {
        println("拦截：${e.message}")
    }
}
// 运行：直接运行 main。
// 预期效果: 先输出「手机号校验通过」，再输出一行以「拦截：校验未通过」开头的失败信息。