package com.example.bookshelf

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

// 在清单 15-3 的基础上只动缝位一格：日志与公共头原样保留
fun createClient(): OkHttpClient = OkHttpClient.Builder()
    // 15.3 预留的缝位在此落位：注入排在最前，日志须装在注入之后，
    // 才能在请求日志里看到注入的 Authorization 头
    .addInterceptor(AuthTokenInterceptor())
    .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
    .addInterceptor(CommonHeaderInterceptor())
    // 守卫收尾：对登录端点的豁免判定只看请求路径，与令牌无关
    .addInterceptor(UnauthorizedInterceptor())
    .build()
// 预期效果: Gradle Sync 通过；createBookApi()（清单 24-2）经 createClient() 拿到带全套拦截器的 client，调用面零改动。