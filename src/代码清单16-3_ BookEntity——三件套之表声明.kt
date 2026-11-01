import androidx.room.Entity
import androidx.room.PrimaryKey

// 表声明：tableName 显式指定，避免依赖默认类名，SQL 里写的是 "books" 而不是 "BookEntity"
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String
)

// 界面与库各说各的话：Book 是界面认识的领域模型，BookEntity 是库里的行，
// 互转收在扩展函数里，ViewModel 与界面全程不接触 Entity 类型
fun BookEntity.toBook(): Book = Book(id = id, title = title)

fun Book.toEntity(): BookEntity = BookEntity(id = id, title = title)
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过，KSP 为 books 表生成对应的校验骨架。