import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Column 的主轴是纵向、交叉轴是横向；Row 正好相反。
// 排列参数选错轴是初学阶段最高频的视觉 bug，这里把两根轴的参数各摆一个。
@Composable
fun AxisDemo() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        // verticalArrangement 管主轴（纵向）：子项之间统一留 12dp 空隙，
        // 比给每个子项单独写 padding 靠谱——新增子项自动继承同样的节奏，不会漏
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // horizontalAlignment 管交叉轴（横向）：Column 里所有子项水平居中
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "下面这行由 Row 排出")
        Row(
            // Row 的 verticalAlignment 管交叉轴（纵向）：让一行里高矮不齐的
            // 子项沿垂直方向居中对齐，而不是各自顶到上沿
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "标签")
            // Spacer 是一个真实的子项而不是参数：固定 16dp 宽的空隙插在两项中间，
            // 位置完全由你决定——这是它与 Arrangement.spacedBy（均匀撒间距）的本质分工
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = "开关")
        }
        Text(text = "Column 的第三个子项")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AxisDemo()
        }
    }
}
// 预期效果: 屏幕上三块内容纵向排列、彼此间隔 12dp 且整体水平居中；中间一行里「标签」与「开关」垂直居中地隔开 16dp。