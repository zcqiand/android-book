import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// SettingItem / SettingsScreen 同清单 6-4。
// 读者想给整页加表头时的自然写法：再包一层带 verticalScroll 的 Column。
// 崩溃根源是测量规则：滚动容器需要知道「内容超出了可视区多少」才能算滚动量，
// 这要求它拿到的最大高度约束是有限值；而外层 verticalScroll 给子项的最大高度
// 是无限（Infinity）——内层 SettingsScreen 的根 Column 也带 verticalScroll，
// 它在无限高度里做「内容高减可视高」这个减法没有意义，测量阶段直接抛异常。
// 记法：同向滚动嵌套 = 拿无限去量一个必须有限的东西。
@Composable
fun SettingsScreenBroken() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "我的设置",
            modifier = Modifier.padding(16.dp)
        )
        SettingsScreen()
    }
}
// 复现步骤：把 setContent { } 里的内容换成 SettingsScreenBroken()，直接运行。
// 预期效果: 运行即崩溃，logcat 报 IllegalStateException，首句为 Vertically scrollable component was measured with an infinity maximum height constraints, which is disallowed.