package com.example.bookshelf

import kotlinx.coroutines.delay

// 第 12 章假网络层的接口版变体：类名与两只开关原样保留，
// 多出一只弱网旋钮；实现 BookApi 接口、改吐 BookDto，对齐第 15 章网络层形态
class FakeBookApi : BookApi {
    var returnEmpty = false
    var failOnNext = false      // 第 12 章同款故障开关：true 即下一发必失败
    var latencyMillis = 1000L   // 弱网旋钮：请求在途时长，验收③拧到 5000

    override suspend fun fetchBookList(): List<BookDto> {
        delay(latencyMillis)
        if (failOnNext) throw IllegalStateException("网络在途中断了")
        if (returnEmpty) return emptyList()
        return listOf(
            BookDto(id = "b-001", title = "Compose 入门", author = "佚名", rating = 4.5),
            BookDto(id = "b-002", title = "布局进阶", author = "佚名", rating = 4.2),
            BookDto(id = "b-003", title = "状态管理", author = "佚名", rating = 4.8),
        )
    }
}

// 弱网验收期的临时换接：NetworkModule 里 provideBookApi 的实现整行换掉
//（同一类型全容器只容一个 @Provides，是替换、不是并存）：
//
//     @Provides
//     fun provideBookApi(): BookApi = FakeBookApi()
//
// 真网络联调时整行换回清单 17-5 原样：fun provideBookApi(retrofit: Retrofit): BookApi = retrofit.create(BookApi::class.java)（参数表一并还原），
// 装配只动这一行：17.2 痛点清单第二句「替换实现要动多处」的账，在这一行里翻面
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过；应用全程离线可跑，弱网行为由两只开关与一只旋钮人为制造。