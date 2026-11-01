package com.example.bookshelf

import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// 集成测试住在 androidTest 源集：它在真机/模拟器上跑，驱动的是装进设备的完整应用，
// 被测对象从单个组件换成完整应用——这正是它与第 21 章 Compose UI 测试的分野
@RunWith(AndroidJUnit4::class)
class LoginToShelfFlowTest {

    // FakeBookApi 默认弱网一秒（latencyMillis = 1000）：等待上限放宽到五秒，
    // 断言的是「名单终将出现」，不是掐表——上限给太紧，门禁会在快机器慢机器之间乱抖
    private val timeoutMs = 5_000L

    @get:Rule
    val mainActivityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun loginToShelf_showsBookList() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        // 第一站：登录页上屏。断言文案与清单 22-3 逐字对码
        assertTrue(
            "启动后五秒内应见登录页（未见到「登录」标题）",
            device.wait(Until.hasObject(By.text("登录")), timeoutMs)
        )

        // 第二站：点「进入列表」，主流程推进。找不到按钮会让 click 抛空指针，
        // 所以先用 wait 确认在、再拿对象点——失败信息要能指路
        val enterButton = device.wait(Until.findObject(By.text("进入列表")), timeoutMs)
        assertTrue("登录页上找不到「进入列表」按钮", enterButton != null)
        enterButton.click()

        // 第三站：名单铺开。BookListPanel 每行是「id　书名」，textContains 按子串匹配书名即可
        assertTrue(
            "进入列表后五秒内应见书单名单（未匹配到「Compose 入门」）",
            device.wait(Until.hasObject(By.textContains("Compose 入门")), timeoutMs)
        )
    }
}
// 运行：./gradlew connectedDebugAndroidTest（设备或模拟器在线）。
// 预期效果: 测试通过，构建输出出现 1 test passed；把清单 22-3 的「进入列表」文案临时改掉再跑，测试当场变红——这就是脚本真的在替你把关。