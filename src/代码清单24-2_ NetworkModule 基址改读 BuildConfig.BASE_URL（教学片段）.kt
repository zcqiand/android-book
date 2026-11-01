// 教学片段：只给增量。NetworkModule（清单 15-2）与 createClient()（清单 15-3）本体一行不动；
// 唯一的变化是原 createBookApi(baseUrl: String) 的基址参数退役
package com.example.bookshelf

// BuildConfig 生成在 namespace 同名包（com.example.bookshelf）下，与本文件同包，无须 import

fun createBookApi(): BookApi {
    // 基址随构建变体在编译期定死：dev 变体读到开发地址，prod 变体读到生产地址，
    // 从机制上杜绝「dev 包手滑连上生产库」这类人为失误——想连错都没有入口
    val baseUrl = BuildConfig.BASE_URL
    // BuildConfig 字段正常情况下不可能是空串（清单 24-1 已在配置期校验过）；
    // 这道 require 守的是有人日后删改 buildConfigField 时的编译期防线：
    // 宁可在启动装配时给出可读报错，也不放一枚空基址的包出门
    require(baseUrl.isNotBlank()) {
        "BuildConfig.BASE_URL 为空：请检查 app/build.gradle.kts 中当前 flavor 的 buildConfigField"
    }
    return NetworkModule.createRetrofit(baseUrl, createClient())
        .create(BookApi::class.java)
}