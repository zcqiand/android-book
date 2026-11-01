package com.example.bookshelf

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.system.exitProcess

// 应用级最后防线：接住连协程都没来得及出生的崩溃，
// 留下证据，再递给用户一张看得见的兜底界面
object GlobalCrashGuard {

    private const val CRASH_FILE = "last_crash_reason.txt"

    fun install(context: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // 崩溃时刻任何一步都可能再炸：保证据的代码自己先裹上 runCatching
            runCatching {
                context.openFileOutput(CRASH_FILE, Context.MODE_PRIVATE).use { out ->
                    out.write((throwable.message ?: "未知原因").toByteArray())
                }
            }
            // NEW_TASK + CLEAR_TASK：旧界面栈随进程将亡，兜底界面自立门户
            context.startActivity(
                Intent(context, FallbackActivity::class.java)
                    .putExtra(FallbackActivity.EXTRA_REASON, throwable.message ?: "未知原因")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            // 给系统留出登记兜底界面的时间；链回系统处理器收走进程，exitProcess 作保底
            Thread.sleep(300)
            previous?.uncaughtException(thread, throwable)
            exitProcess(10)
        }
    }
}

// 兜底界面：普通 Activity 足矣，Compose 照常可用
class FallbackActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reason = intent.getStringExtra(EXTRA_REASON) ?: "应用遇到了意外状况"
        setContent { FallbackScreen(reason) }
    }

    @Composable
    private fun FallbackScreen(reason: String) {
        MaterialTheme {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("应用刚刚闪了个小错", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(reason, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    // 回启动页从头来过：兜底的使命是让用户有路可走
                    startActivity(
                        packageManager.getLaunchIntentForPackage(packageName)
                            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                    finish()
                }) { Text("重启应用") }
            }
        }
    }

    companion object {
        const val EXTRA_REASON = "reason"
    }
}
// 运行：随 19.5 的埋雷按钮一起验证。
// 预期效果: 崩溃后半秒内切到本界面，原因行显示埋雷文案；点「重启应用」回到书单页，Logcat 里原始崩溃栈仍在