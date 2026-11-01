import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// mutableStateOf 两件套照常工作：Compose 读的是 State 对象，不在乎宿主是谁。
// 状态从组件肚子里搬进 ViewModel，等于换了个能扛配置变更的宿主：
// 旋转屏幕重建的是 Activity 与界面，ViewModel 不参与重建，数值得以保留。
// var 直接暴露是过渡写法；跨层暴露状态的正式载体（StateFlow）下一节给出
class TapViewModel : ViewModel() {
    // private set：外界读得到、改不了，写入只能走 increment()，改动有迹可循
    var tapCount by mutableStateOf(0)
        private set

    fun increment() {
        tapCount++
    }

    // ViewModel 被永久销毁时回调：打一行日志便于在 logcat 亲眼看清销毁时机；
    // 旋转屏幕不会触发它，页面永久退出才会，正好用来验证宿主寿命
    override fun onCleared() {
        Log.d("TapViewModel", "onCleared")
    }
}

@Composable
fun TapScreen() {
    // viewModel() 向最近的 ViewModelStoreOwner（通常是当前 Activity）要实例：
    // 首次调用创建，旋转屏幕后 Activity 新建，原 ViewModel 原样归还
    val viewModel: TapViewModel = viewModel()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "点了 ${viewModel.tapCount} 下",
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = { viewModel.increment() }) {
            Text(text = "点一下")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TapScreen()
        }
    }
}
// 运行：先把清单 9-3 的依赖登记好，再把 setContent { } 里的内容换成 TapScreen()。
// 预期效果: 点击自增；旋转屏幕后数值保留；用返回键退出页面时 logcat 出现 TapViewModel: onCleared。