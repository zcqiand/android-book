package com.example.formdsl

fun misuseForm() {
    FormSpec.build(id = "misuse") {
        text("年龄") {
            range(min = 1, max = 120)
            // 编译错误：unresolved reference: range
            // range 只长在 NumberBuilder 上，TextBuilder 的块里没有这个名字
        }
        number("备注") {
            minLength(2)
            // 编译错误：unresolved reference: minLength
            // 反方向同理：约束跟着字段类型走，混用零容忍
        }
    }
}