import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query

@Dao
interface TypoDao {
    // 误用一：列名敲错（title 敲成 titel）。
    // KSP 编译期直接报错，要点：no such column: titel
    // Room 拿生成的表结构比对 SQL，拼错在编译期就拦下，运行期根本到不了
    @Query("SELECT * FROM books WHERE titel = :title")
    suspend fun findByTitle(title: String): List<BookEntity>
}

// 误用二：表没有主键。
// KSP 编译期直接报错，要点：实体类必须有 @PrimaryKey 字段
//（一个表没有主键，Room 无法定位和更新某一行，直接拒绝建表）
@Entity(tableName = "drafts")
data class DraftEntity(
    val content: String
)
// 教学片段，非仓内文件；粘进工程 Build 一次看报错，看完即删。