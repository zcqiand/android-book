// 改造前的手工装配全景：网络、数据库、界面三层各管各的「取件」。
// 本清单把第 15/16 章的关键代码并置一处做结构摘要，方便与改造后逐行对照。
// 实名对照（防回翻落空）：BookApiClient=第 15 章 NetworkModule/createClient 的合并改记；
// BookDb=第 16 章 AppDatabase/AppDb 的改记，取库点 AppDb.get(context) 改记 getInstance(context)，
// 库名 bookshelf.db 改记 book.db，version 呈第 16 章 1 代形态（终态已随清单 16-7 升 2）
package com.example.bookshelf

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

data class Book(val id: String, val title: String)

// 第 15 章形态（摘要）：接口声明与实现分离
interface BookApi {
    @GET("books")
    suspend fun fetchBookList(): List<Book>
}

// 单例靠 object：JVM 类加载保证唯一，但也意味着「换不掉、看不见」
object BookApiClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        // 日志拦截器是排查网络问题的第一件工具；第 15 章口径：BASIC 常驻，BODY 仅本机调试临时开
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.example.com/")
        .client(client)
        // 官方 converter-kotlinx-serialization（com.squareup.retrofit2 口径），细节见第 15 章
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .build()

    val bookApi: BookApi = retrofit.create(BookApi::class.java)
}

// 第 16 章形态（摘要）：Room 实体与 DAO，建库细节以第 16 章为准
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
)

@Database(entities = [BookEntity::class], version = 1, exportSchema = false)
abstract class BookDb : RoomDatabase() {
    abstract fun bookDao(): BookDao

    companion object {
        @Volatile
        private var instance: BookDb? = null

        fun getInstance(context: Context): BookDb =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, BookDb::class.java, "book.db"
                ).build().also { instance = it }
            }
    }
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books")
    fun observeAll(): Flow<List<BookEntity>>

    // 方法名沿用第 16 章实名 upsertAll（@Upsert：同主键更新、否则插入）；第 16 章另有清库备用 clearAll，本章摘要省列
    @Upsert
    suspend fun upsertAll(books: List<BookEntity>)
}

// 痛点集中地：构造器收的是 Application，依赖全靠类体内「自取」。
// 注：第 16 章交付态的 ViewModel 已构造收参（api、dao），真散落的硬取点在界面 factory
// 的 AppDb.get(context)；本清单并回 ViewModel 视角呈现改造前全貌，硬取痛点不变
class BookListViewModel(application: Application) : AndroidViewModel(application) {
    private val uiState = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = uiState

    // 单例直取：依赖藏在实现里，构造器看不见也换不掉，想用假 Api 做测试没有入口
    private val api = BookApiClient.bookApi

    // 更深的痛点：BookDb 单例需要 Application，ViewModel 只能硬取。
    // 界面层组件背着数据层的钥匙串走，依赖方向整个倒挂
    private val dao = BookDb.getInstance(application).bookDao()

    init {
        viewModelScope.launch {
            uiState.value = try {
                val books = api.fetchBookList()
                dao.upsertAll(books.map { BookEntity(it.id, it.title) })
                UiState.Success(books)
            } catch (e: CancellationException) {
                throw e // 协程取消是正常控制流，不能吞成界面报错
            } catch (e: Exception) {
                UiState.Error(e.message ?: "网络与缓存均不可用")
            }
        }
    }
}

// 三态建模沿用第 12 章的密封接口手法（第 12 章为 Loading/Content/Empty/Error 四态，
// 本章演示场景名单恒有内容，裁去 Empty 并将 Content 更名 Success）
sealed interface UiState {
    data object Loading : UiState
    data class Success(val books: List<Book>) : UiState
    data class Error(val message: String) : UiState
}
// 运行：本清单是改造前快照，不独立成文件，可对照第 15/16 章各自工程直接运行。
// 预期效果: 功能一切正常。问题不在能不能跑，而在依赖埋没：每个新组件都得重新摸一遍装配路径。