import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// SettingItem / SectionHeader / SettingItemRow 同清单 6-4。
// 修复思路：删掉 6-5 里多套的那层滚动容器，整页只保留一个 verticalScroll；
// 「表头」的诉求不靠新容器解决，而是降级成根 Column 的第一个普通子项——
// 它本来就在滚动容器内部，跟着内容一起滚，「表头 + 内容同屏」照样成立。
// 选这条结构是因为它最简单：不引入任何新容器，也不给未来留第二层滚动的隐患。
@Composable
fun SettingsScreenFixed() {
    var messageNotificationEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // 全页唯一的滚动层：报错的对岸——所有内容都在这层里，同向不再嵌套
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        // 表头 = 第一个普通子项，随页面一起滚动
        Text(
            text = "我的设置",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
        // 以下与清单 6-4 标题行以下的内容一致：分组 + HorizontalDivider
        SectionHeader(title = "通用")
        SettingItemRow(
            item = SettingItem(
                title = "消息通知",
                checked = messageNotificationEnabled,
                onToggle = { messageNotificationEnabled = it }
            )
        )
        SettingItemRow(
            item = SettingItem(
                title = "深色模式",
                checked = darkModeEnabled,
                onToggle = { darkModeEnabled = it }
            )
        )
        SettingItemRow(item = SettingItem(title = "语言", value = "跟随系统"))
        HorizontalDivider()
        SectionHeader(title = "账号")
        SettingItemRow(item = SettingItem(title = "手机号", value = "138****6688"))
        SettingItemRow(item = SettingItem(title = "清除缓存", value = "12.6 MB"))
        SettingItemRow(item = SettingItem(title = "退出登录"))
        Spacer(modifier = Modifier.height(24.dp))
    }
}
// 运行：把 setContent { } 里的内容换成 SettingsScreenFixed()。
// 预期效果: 恢复正常运行，360×640 dp 与 800×1280 dp 两档模拟器均不溢出，表头随内容一起滚动。