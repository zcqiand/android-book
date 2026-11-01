import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 第 1 章只读过的 setContent，在这里亲手写下：窗口内容从这行起交给 Compose 求值
        setContent {
            Column(
                modifier = Modifier.fillMaxSize().padding(top = 96.dp)
            ) {
                GreetingCard(name = "Android")
                GreetingCard(name = "Compose")
            }
        }
    }
}

// 可组合函数：只描述「给定名字时，这一行问候长什么样」，
// 改文字能被热重载（Live Edit）即时推到运行中的界面
@Composable
fun GreetingCard(name: String) {
    Text(text = "你好，$name！", fontSize = 24.sp)
}