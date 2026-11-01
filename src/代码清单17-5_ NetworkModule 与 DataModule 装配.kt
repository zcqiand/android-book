package com.example.bookshelf

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // 生产地址集中一处：换环境只动这一行，不必翻找散落各处的 Retrofit 构建
    private const val BASE_URL = "https://api.example.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            // 调试期临时开 BODY 排查接口（第 15 章口径：BASIC 常驻，BODY 仅临时开，发布包回 BASIC）
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        // 错误处理示范：装配期就把配置错误拦下，比第一个请求才炸出
        // MalformedURLException，报错位置友好得多
        require(BASE_URL.isNotBlank()) { "BASE_URL 未配置：NetworkModule 拒绝空地址装配" }
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            // 官方 converter-kotlinx-serialization（com.squareup.retrofit2 出品），细节见第 15 章
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    // 不加 @Singleton：create 本身轻量，注入点少时差异可忽略；多处共享时再补上即可
    @Provides
    fun provideBookApi(retrofit: Retrofit): BookApi =
        retrofit.create(BookApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    // @ApplicationContext 是 Hilt 的内置绑定：不用写任何 @Provides 就能注入应用级 Context。
    // 改造前 ViewModel 硬取 Application 的钥匙串问题，在这里被正面解掉
    @Provides
    @Singleton
    fun provideBookDb(@ApplicationContext context: Context): BookDb =
        BookDb.getInstance(context)

    @Provides
    fun provideBookDao(db: BookDb): BookDao = db.bookDao()
}
// 运行：与清单 17-4 同步落地后编译运行。
// 预期效果: 编译通过；日志拦截器照常输出请求明细，列表加载、缓存读写与改造前完全一致。