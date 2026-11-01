package com.example.bookshelf

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookListPanelsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loading_面板有加载提示() {
        composeRule.setContent { LoadingPanel() }
        composeRule.onNodeWithText("加载中").assertIsDisplayed()
    }

    @Test
    fun empty_面板有空态文案() {
        composeRule.setContent { EmptyPanel() }
        composeRule.onNodeWithText("书架还是空的").assertIsDisplayed()
    }

    @Test
    fun content_面板铺开名单() {
        composeRule.setContent {
            BookListPanel(
                books = listOf(
                    Book(id = "b-001", title = "Compose 入门"),
                    Book(id = "b-002", title = "布局进阶"),
                )
            )
        }
        // 列表行文案是「id　书名」整串，substring 放开按书名部分匹配
        composeRule.onNodeWithText("Compose 入门", substring = true).assertIsDisplayed()
    }

    @Test
    fun error_面板点重试触发回调() {
        var retried = false
        composeRule.setContent {
            ErrorPanel(reason = "网络在途中断了", onRetry = { retried = true })
        }
        composeRule.onNodeWithText("网络在途中断了").assertIsDisplayed()
        composeRule.onNodeWithText("重试").performClick()
        composeRule.runOnIdle { assertTrue("重试回调未触发", retried) }
    }
}
// 运行：右键测试类选 Run（需模拟器或真机在线）。
// 预期效果: 四发全绿；把 ErrorPanel 的「重试」按钮注释掉再跑，第 4 发当场翻红。