import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// 同一内容、同一组修饰符，只调换 background 与 padding 的先后，
// 屏幕上就是两种不同的黄边形态——Modifier 链是从外向里逐层包裹的，顺序即语义。
@Composable
fun ModifierOrderDemo() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "A：先 background 后 padding")
        Text(
            text = "同一段文字",
            modifier = Modifier
                // A 链：background 先包裹，黄色先铺在最外层整块；
                // 随后 padding 向内收缩，缩出来的 16dp 内边距仍落在黄色范围里
                .background(Color(0xFFFFD54F))
                .padding(16.dp)
        )
        Text(text = "B：先 padding 后 background")
        Text(
            text = "同一段文字",
            modifier = Modifier
                // B 链：padding 先把可用区域向内收缩 16dp，
                // 后上场的 background 只铺到收缩后的区域——文字四周留着透明空隙，黄色贴不住外沿
                .padding(16.dp)
                .background(Color(0xFFFFD54F))
        )
    }
}
// 预期效果: A 的黄色延伸到内边距外缘，B 的黄色只贴住文字；两条链仅顺序不同，调换即复现差异。