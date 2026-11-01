import androidx.room.Database
import androidx.room.RoomDatabase

// 汇总入口：把表和 DAO 收拢到一个类上，KSP 据此生成 AppDatabase_Impl
// version 是库的户口版本号，改表结构必须同步改它，否则启动即崩（16.4 正题）
@Database(entities = [BookEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过，KSP 生成 AppDatabase_Impl，三件套合体。