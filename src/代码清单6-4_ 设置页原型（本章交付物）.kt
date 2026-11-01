import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 行数据的建模把「有值文本」和「有开关」做成互斥可空：
// null 的那一侧不渲染对应控件，调用方少给一个字段界面自动退化，而不是画出一个空壳。
// 互斥约束在 init 里拦——非法组合在创建处就崩，错误暴露在写错的那一行，而不是渲染现场
data class SettingItem(
    val title: String,
    val value: String? = null,
    val checked: Boolean? = null,
    val onToggle: ((Boolean) -> Unit)? = null,
) {
    init {
        require(value == null || checked == null) {
            "value 与 checked 互斥，不允许同时给值：title=$title"
        }
    }
}

@Composable
fun SettingsScreen() {
    // remember + mutableStateOf 让开关状态活过重组，拨了不会弹回去；
    // 状态机制本身由后续章节正式展开，这里只取「开关能真的拨动」的最小用法
    var messageNotificationEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(false) }

    // 分组数据提前备成列表，界面层只剩「逐条渲染」一种逻辑——
    // 增删设置项只动数据不动布局代码
    val generalItems = listOf(
        SettingItem(
            title = "消息通知",
            checked = messageNotificationEnabled,
            onToggle = { messageNotificationEnabled = it }
        ),
        SettingItem(
            title = "深色模式",
            checked = darkModeEnabled,
            onToggle = { darkModeEnabled = it }
        ),
        SettingItem(title = "语言", value = "跟随系统"),
    )
    val accountItems = listOf(
        SettingItem(title = "手机号", value = "138****6688"),
        SettingItem(title = "清除缓存", value = "12.6 MB"),
        // value 与 checked 都是 null：行右侧不渲染任何 trailing 控件
        SettingItem(title = "退出登录"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            // 小屏（360×640 dp）竖向装不下全部内容：根 Column 挂 verticalScroll
            // 让整页可滚，内容再高也不溢出；rememberScrollState 负责记住滚动位置
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        // 标题行用 Row 而不是裸 Text：保持「标题也是一行」的结构，
        // 将来要加右侧入口时往 Row 里塞第二个子项即可，不必改动页面骨架
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text(text = "设置", style = MaterialTheme.typography.headlineMedium)
        }
        SectionHeader(title = "通用")
        generalItems.forEach { item ->
            SettingItemRow(item = item)
        }
        HorizontalDivider()
        SectionHeader(title = "账号")
        accountItems.forEach { item ->
            SettingItemRow(item = item)
        }
        // 页尾垫一段空隙：滚动到底时最后一行不至于贴死屏幕下沿
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingItemRow(item: SettingItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = item.title, style = MaterialTheme.typography.bodyLarge)
        // weight(1f) 把剩余宽度全部吃掉，把右侧控件顶到行尾——
        // 这是 Row 里「左标签、右控件」的标准解法，比手算文本宽度扛得住任何文案长度
        Spacer(modifier = Modifier.weight(1f))
        when {
            // 互斥字段谁不为 null 渲染谁；两者都 null 时 when 无命中分支，右侧什么都不画
            item.checked != null -> Switch(
                checked = item.checked,
                onCheckedChange = item.onToggle
            )
            item.value != null -> Text(
                text = item.value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
// 运行：把第 4 章模板工程 setContent { } 里的内容换成 SettingsScreen()。
// 预期效果: 360×640 dp 小屏与 800×1280 dp 平板两档模拟器均整页可竖向滚动、无横向溢出；开关拨动即时生效，「退出登录」行右侧留空。