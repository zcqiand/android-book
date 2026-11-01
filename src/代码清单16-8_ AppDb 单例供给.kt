import android.content.Context
import androidx.room.Room

// 全库一个实例：RoomDatabase 每次 build 都各开一条连接，
// 多处各自 build 会养出一窝数据库实例，白耗内存还可能互相踩
object AppDb {
    // @Volatile 保证多线程读到的 instance 是最新值（双检锁的标准配套）
    @Volatile
    private var instance: AppDatabase? = null

    fun get(context: Context): AppDatabase =
        instance ?: synchronized(this) {
            // 进锁后再查一次：两个线程同时挤到门口，只有后进者能看到前者刚建好的实例
            instance ?: Room.databaseBuilder(
                context.applicationContext, // 用 applicationContext，避免持有 Activity 泄漏
                AppDatabase::class.java,
                "bookshelf.db"
            )
                .addMigrations(MIGRATION_1_2) // 登记迁移链：不登记，版本升了 Room 直接崩
                .build()
                .also { instance = it }
        }
}
// 运行：Build 工程（Gradle 编译）。
// 预期效果: 编译通过；全应用复用同一个 AppDatabase 实例，老库自动走 MIGRATION_1_2 升级。