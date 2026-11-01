import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Box 允许子项互相重叠：叠放次序 = 书写次序，先写的画在下层、后写的画在上层。
// 这里先放头像块再放角标，角标才盖得住头像；写反了角标会被头像整个埋掉。
@Composable
fun AvatarWithBadge() {
    Box(modifier = Modifier.size(56.dp)) {
        // 第一个子项 = 最底层：56dp 的圆形头像块。
        // clip 在 background 之前——裁剪只对链上「排在它后面」的绘制生效，
        // 顺序写反（先 background 后 clip）颜色会先画满方形、再被裁掉，圆边就不露色了
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF90CAF9))
        )
        // 第二个子项 = 上层：未读数角标。
        // align 是 BoxScope 的成员修饰符，只在 Box 的直接子项上可用，
        // 把这枚角标钉到容器右上角；若想让 Box 的全部子项共用同一对齐，
        // 可以改用 Box(contentAlignment = Alignment.TopEnd)（按子项微调时 align 更灵活）
        Text(
            text = "3",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFE53935))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
// 预期效果: 一枚 56dp 的浅蓝圆形头像块，右上角压着一枚红色圆角小角标，角标里是白色数字 3。