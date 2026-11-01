package com.example.bookshelf

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

// 去 object 化：object 关键字退场，改成普通类 + @Inject 构造器，类级 @Singleton 锁定唯一。
// 「单例」的保证从 JVM 类加载机制移交给了 Hilt 容器；内部三件的构建代码与改造前一字未改。
// 改造后 ViewModel 已直接注入 BookApi 与 BookDao（清单 17-4），本类保留两个用途：
// 演示「@Inject 构造器 + 类级 @Singleton」这条免 @Module 的装配路线（与清单 17-5 的
// @Provides 路线在 17.6 对比选型），并让测试里可以用替身整类替换
@Singleton
class BookApiClient @Inject constructor() {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.example.com/")
        .client(client)
        // 官方 converter-kotlinx-serialization，细节见第 15 章
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .build()

    val bookApi: BookApi = retrofit.create(BookApi::class.java)
}

// BookListViewModel 构造不变，见清单 17-4。改造前后它的依赖声明一行未动，
// 变的只是背后「谁来供货」：从硬取单例换成 Hilt 按构造器自动装配。
//
// 验收三步（改造以「编译通过 + 行为不变」为硬标准）：
// ① ./gradlew assembleDebug。双 compiler 全链 KSP 编译通过，即 Hilt 已接线成功
// ② 运行应用：列表加载、错误提示等行为与改造前一致；杀进程重启，Room 缓存数据仍在
// ③ 反证实验：临时删掉 DataModule 里任一 @Provides 再编译。报错会精确指到
//    缺依赖的注入点，这正是编译期依赖图的用途；看完还原，别把它带进提交
// 运行：./gradlew assembleDebug，或 Android Studio 里直接运行到设备。
// 预期效果: 第①步编译通过、第②步行为与改造前无异；第③步看到编译期报错定位到注入点后还原代码，最终回到全绿。