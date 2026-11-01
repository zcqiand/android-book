package com.example.networkbook

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

// BookDto 只在这里借个名字让签名完整；它的 @Serializable 全文在清单 15-6
// suspend 一出手，「等网络」就交还给协程调度器，签名上看不出任何回调痕迹；
// 本书一律挂起函数写法，RxJava 移除的版本交底见 15.2 节正文
interface BookApi {
    @GET("books")
    suspend fun fetchBookList(): List<BookDto>
}

object NetworkModule {
    // ignoreUnknownKeys = true 是给客户端留的活路：后端迟早往响应里加新字段，
    // 我们不能要求服务端每加一个字段就等所有旧客户端升级，多余的字段安静扔掉即可
    val bookJson: Json = Json { ignoreUnknownKeys = true }

    // baseUrl 由调用方传入而非写死在库代码里，默认值只是教学占位地址；
    // client 参数留了空位：本清单先用一只裸 client，清单 15-3 把带拦截器的整只换上；
    // Retrofit 建成即定型，client 只能在 Builder 装配阶段给，这决定了它必须排在参数表里
    fun createRetrofit(
        baseUrl: String = "https://example.com/",
        client: OkHttpClient = OkHttpClient(),
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            // 转换器负责把响应报文翻译成 BookDto：装的是官方 kotlinx-serialization 件，
            // 与 bookJson 共用一套「忽略未知字段」的规矩
            .addConverterFactory(bookJson.asConverterFactory("application/json".toMediaType()))
            .build()
}
// 预期效果: 编译通过即可；本清单只立接口与组装线，不打真实网络请求。