import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    // 返回 Flow 的查询是响应式的：表一动（插入/更新/删除）自动重跑 SQL 并重发整表，
    // 界面因此能做到「写库即刷」，不需要手动通知刷新
    @Query("SELECT * FROM books ORDER BY id")
    fun observeAll(): Flow<List<BookEntity>>

    // @Upsert：同主键存在则更新、不存在则插入，网络名单回灌时不用先查再改
    @Upsert
    suspend fun upsertAll(books: List<BookEntity>)

    // 清库备用：需要整表重灌的场合用得上，本章验收不依赖它
    @Query("DELETE FROM books")
    suspend fun clearAll()
}
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过；suspend 方法直接消费第 12 章挂起函数的基本盘，Room 负责调度到
// 后台线程执行，不阻塞主线程；observeAll 的 Flow 在表变更时自动重发。