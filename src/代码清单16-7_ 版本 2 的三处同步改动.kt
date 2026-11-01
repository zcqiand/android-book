import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// 改动一：BookEntity 增加 author 字段。两侧必须对得上：
// SQL 侧的 DEFAULT '' 与实体侧的 defaultValue = "" 是 schema 校验的比对对象，
// 缺一边或值不一致，升级后首次打开库就会抛 IllegalStateException
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    @ColumnInfo(defaultValue = "") val author: String = ""
)

// 改动二：AppDatabase 注解同步，version 从 1 改成 2，
// 实体清单不变，只动版本号：
// @Database(entities = [BookEntity::class], version = 2)

// 改动三：迁移链补一环。Room 不允许版本跳变，1→2 必须有明确路径
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // ALTER TABLE ... ADD COLUMN 配合 DEFAULT ''，老行自动补上空作者，数据不丢
        db.execSQL("ALTER TABLE books ADD COLUMN author TEXT NOT NULL DEFAULT ''")
    }
}
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过；老库原地升级，1→2 迁移补列，数据不丢。