# Android 從入門到專案實踐 - 程式碼清單

[English](README.md) | [日本語](README.ja.md) | [简体中文](README.zh-CN.md) | 繁體中文 | [Deutsch](README.de.md) | [Español](README.es.md)

## 關於本書

《Android 從入門到專案實踐》是一本錨定當前穩定口徑寫作、面向工程化實戰的 Android 開發教程書：基於 Kotlin 2.4.21 + Jetpack Compose 1.12（BOM 2026.09）+ Material 3 1.4 + target API 36（Google Play 2026-08-31 起的現行強制線），正面填補中文 Android 內容約 4-6 年的版本真空疊加正規化斷層。全書 Compose-first 從第一行程式碼講起，跳過 XML View 歷史包袱直接學現代 Android，以「一切皆可組合函式 + 宣告式 UI + UI=f(state) + 狀態只有一個寫入口」為核心心智模型，從 Kotlin 前置補課起步，走到狀態架構、導航、網路資料層與測試釋出的工程化主線，最終在兩個凍結 tag 的真實案例倉上完成企業級專案實踐收官。正文版本口徑以配套案例倉凍結工程實測為準，版本號統一收攏在版本目錄 gradle/libs.versions.toml 中管理。

全書 35 章四卷：卷一基礎篇——建立 Compose 的心智模型（環境搭建、Kotlin 補課、元件模型、佈局系統、Material 3 與列表渲染），卷二進階篇——狀態、副作用與導航（remember/State、狀態提升與 ViewModel、LaunchedEffect 家族、Navigation Compose、協程與 Flow、動畫），卷三綜合能力篇——網路、資料、注入與質量保障（Retrofit、Room、Hilt、離線優先架構、三層測試與 CI 門禁、View 遷移、簽名釋出上架），卷四專案實戰篇——從後端聯調到兩個真實可跑專案（契約聯調、交付實驗室管理系統與 SaaS 多租戶多應用身份平臺兩個 Android 客戶端，附 KMP 跨端前瞻）。你零基礎或有一點任意語言的程式設計經驗即可開讀；從 XML View 體系遷移過來的在職工程師可從第 23 章互操作遷移路徑切入，想專攻語言的學習者沿第 2、3 章 Kotlin 補課直入真實工程。

## 本書特點

**第一，版本基線鎖定，程式碼可執行。** 全書示例基於 Kotlin 2.4.21 + Compose BOM 2026.09.00 + Material 3 1.4 + target API 36 的 2026 技術面編寫並實測，版本號只在版本目錄與 Gradle wrapper 兩處登記；Compose 1.12、Material 3 等代際特性全部納入正文——學到的程式碼在當前基線上跑得起來，不是歷史教材。

**第二，雙真實案例倉貫穿，終點不是示範小工具。** 卷四案例實戰落在兩個凍結 tag 的企業級倉上：實驗室管理系統 Android 版（契約聯調、登入代理化、接樣單 CRUD、流程狀態機）與 SaaS 多租戶多應用身份平臺 Android 版（多租戶、SSO 授權碼協議、RBAC 授權鏈、聯調驗收與生產釋出），clone 後切到對應 tag 即可按章跟跑，無需任何第三方 API Key。

**第三，決策導向：每處選型都有依據。** Compose 與 XML、StateFlow 與 LiveData、Hilt 與手動 DI、Retrofit 與 Ktor、KMP 取捨——每個技術選型都給出適用場景、選擇理由與取捨分析，「在什麼場景選什麼方案」是全書反覆訓練的判斷力，而非 API 手冊。

**第四，雙軌結構，兩類讀者都能走通。** 正文 Compose-first 走零基礎路線，兩章 Kotlin 前置補課起步、不假設任何 Android 或 Java 經驗，語言學習與應用開發一體打通；存量 View 工程的在職讀者沿第 23 章互操作遷移路徑（ComposeView 嵌入 + AndroidView 反向包裹）漸進過渡。

**第五，每章交付物導向，自檢口徑明確。** 學完一章的檢驗標準，是該章的可執行成果你是否獨立做出來了；介面類章節以「小屏手機與平板兩檔模擬器各跑一遍、佈局不溢位」為統一自檢門，從佈局篇起逐章驗收。

**第六，生態全覆蓋的工程化深水區。** Kotlin→Compose→Material 3→協程/Flow→Retrofit→Room→Hilt→測試→CI 門禁→簽名釋出上架一站式覆蓋，並前瞻 KMP/Compose Multiplatform 跨端方向；網路、資料、注入全鏈路在卷三完整走通，卷四再落到真實前後端聯調。

## 案例倉庫

| 倉庫名 | 說明 |
| :--- | :--- |
| lab-management-system-android @ v0.1.0-20261031 | 建築工程實驗室管理系統的 Android 客戶端，第 25-29 章貫穿專案：契約聯調、登入代理化、接樣單業務 CRUD、流程狀態機、測試與交付 |
| saas-identity-platform-android @ v0.1.0-20261031 | SaaS 多租戶多應用身份平臺的 Android 客戶端，第 30-35 章貫穿專案：SaaS 架構與多租戶、SSO 授權碼協議、RBAC 授權鏈、成員管理與應用整合、聯調驗收與生產釋出 |

> 配套案例倉庫為獨立可跑的真實工程，均以凍結 tag 釋出、與書稿章節錨定，clone 後切到對應 tag 即可按章跟跑；倉庫地址隨本書配書資源公佈。

## 程式碼清單說明

本書所有程式碼清單均收錄於本目錄，對應書稿中「程式碼清單 N-M」標題塊。

### 執行環境

```bash
# Android Studio 安装与自检（全书实测锚定 Rabbit 2（2026.2.2），第 4 章含环境搭建专节与体检表）
# JDK 17：Android Studio 内置，无须另行安装（AGP 9.x 要求 JDK 17）
# Android SDK：API 36（compileSdk/targetSdk 均为 36，Google Play 现行强制线；Gradle wrapper 9.8.2 由工程自动对齐）
# 国内镜像：阿里云 google/central/gradle-plugin 三镜像，配置在工程 settings.gradle.kts（写法见第 4 章清单 4-1）
# 新建工程：File → New → New Project，模板选 Empty Activity（认准 Compose 版），最低 SDK 保持模板默认
# 设备：模拟器两档（小屏手机 + 平板）各建一个 AVD，本书统一验证口径；真机开启开发者选项 + USB 调试即可被识别
# 案例卷（第 25-35 章）：克隆双案例仓库后切到冻结 tag（仓库地址随本书配书资源公布）
git clone <lab-management-system-android 仓库地址>
cd lab-management-system-android && git checkout v0.1.0-20261031
git clone <saas-identity-platform-android 仓库地址>
cd saas-identity-platform-android && git checkout v0.1.0-20261031
# 用 Android Studio 打开工程，Gradle wrapper 自动同步；启动方式与依赖拉取以仓内 README 为准
# 与后端联调的 API 地址配置逐章说明，见卷四第 25 章起
```

### 目錄結構

```
src/
├── 代码清单1-* … 代码清单34-*   # 第 1-34 章，共 225 个清单文件（命名「代码清单N-M_ 描述.扩展名」）
└── extracted_code_manifest.json   # 全部清单索引（title/lang/chapter_file/line/extracted_file/source）
```
