package io.xr.harness

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.xr.harness.core.ReceiptFilter
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReceiptsFilterRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun notYet_过滤项带选中对勾() {
        composeRule.setContent {
            ReceiptsFilterRow(selected = ReceiptFilter.NotYet, isLoading = false, onSelect = {})
        }
        composeRule.onNodeWithText("未提交 ✓").assertIsDisplayed()
        composeRule.onNodeWithText("全部").assertIsDisplayed()
    }
}
// 运行：需模拟器或真机在线（androidTest 通道）。
// 预期效果: 断言全部落在用户看得见的文字上；把「✓」的拼接逻辑改坏，本发当场翻红。