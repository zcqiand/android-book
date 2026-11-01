import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

// 可组合函数：只描述「给定名字时，问候语长什么样」，
// 函数体里没有任何「找到控件再修改」的动作。
@Composable
fun Greeting(name: String) {
    Text(text = "你好，$name")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 求值发生在这里：把 name="Android" 代入 Greeting，
            // 框架把得到的描述变成屏幕上的内容。
            Greeting(name = "Android")
        }
    }
}