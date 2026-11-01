package com.example.networkbook

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor

// 公共头拦截器：每枚请求都带同样的身份标签，补头动作只该发生在这一处
class CommonHeaderInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            // 在请求出门前统一盖章：平台与版本号是后端做兼容统计的眼睛
            .header("X-Client-Platform", "android")
            .header("X-Client-Version", "1.0.0")
            .build()
        // proceed 是放行闸门：把补过头的新请求交还给链条上的下一站
        return chain.proceed(request)
    }
}

fun createClient(): OkHttpClient = OkHttpClient.Builder()
    // BASIC 级只打请求行与响应行；BODY 级会打印全量报文（含用户数据），
    // 仅本机调试时临时开，发布包里一律留 BASIC
    .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
    .addInterceptor(CommonHeaderInterceptor())
    // 缝位预留：token 注入与 401 拦截将来就插在这条链上（第 25 章收割），本章只立名字、不写实现
    .build()

fun createBookApi(baseUrl: String): BookApi =
    NetworkModule.createRetrofit(baseUrl, createClient())
        // 拦截器住在 OkHttpClient 上，先建好整只 client 再交 Retrofit 装配；
        // 两套 builder 的先后纪律见 15.3 节正文
        .create(BookApi::class.java)
// 预期效果: 编译通过即可；拦截器与接口组装线就位，真正的 401 收割等第 25 章。