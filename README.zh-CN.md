# Android 从入门到项目实践 - 代码清单

[English](README.md) | [日本語](README.ja.md) | 简体中文 | [繁體中文](README.zh-TW.md) | [Deutsch](README.de.md) | [Español](README.es.md)

## 关于本书

《Android 从入门到项目实践》是一本锚定当前稳定口径写作、面向工程化实战的 Android 开发教程书：基于 Kotlin 2.4.21 + Jetpack Compose 1.12（BOM 2026.09）+ Material 3 1.4 + target API 36（Google Play 2026-08-31 起的现行强制线），正面填补中文 Android 内容约 4-6 年的版本真空叠加范式断层。全书 Compose-first 从第一行代码讲起，跳过 XML View 历史包袱直接学现代 Android，以「一切皆可组合函数 + 声明式 UI + UI=f(state) + 状态只有一个写入口」为核心心智模型，从 Kotlin 前置补课起步，走到状态架构、导航、网络数据层与测试发布的工程化主线，最终在两个冻结 tag 的真实案例仓上完成企业级项目实践收官。正文版本口径以配套案例仓冻结工程实测为准，版本号统一收拢在版本目录 gradle/libs.versions.toml 中管理。

全书 35 章四卷：卷一基础篇——建立 Compose 的心智模型（环境搭建、Kotlin 补课、组件模型、布局系统、Material 3 与列表渲染），卷二进阶篇——状态、副作用与导航（remember/State、状态提升与 ViewModel、LaunchedEffect 家族、Navigation Compose、协程与 Flow、动画），卷三综合能力篇——网络、数据、注入与质量保障（Retrofit、Room、Hilt、离线优先架构、三层测试与 CI 门禁、View 迁移、签名发布上架），卷四项目实战篇——从后端联调到两个真实可跑项目（契约联调、交付实验室管理系统与 SaaS 多租户多应用身份平台两个 Android 客户端，附 KMP 跨端前瞻）。你零基础或有一点任意语言的编程经验即可开读；从 XML View 体系迁移过来的在职工程师可从第 23 章互操作迁移路径切入，想专攻语言的学习者沿第 2、3 章 Kotlin 补课直入真实工程。

## 本书特点

**第一，版本基线锁定，代码可运行。** 全书示例基于 Kotlin 2.4.21 + Compose BOM 2026.09.00 + Material 3 1.4 + target API 36 的 2026 技术面编写并实测，版本号只在版本目录与 Gradle wrapper 两处登记；Compose 1.12、Material 3 等代际特性全部纳入正文——学到的代码在当前基线上跑得起来，不是历史教材。

**第二，双真实案例仓贯穿，终点不是示范小工具。** 卷四案例实战落在两个冻结 tag 的企业级仓上：实验室管理系统 Android 版（契约联调、登录代理化、接样单 CRUD、流程状态机）与 SaaS 多租户多应用身份平台 Android 版（多租户、SSO 授权码协议、RBAC 授权链、联调验收与生产发布），clone 后切到对应 tag 即可按章跟跑，无需任何第三方 API Key。

**第三，决策导向：每处选型都有依据。** Compose 与 XML、StateFlow 与 LiveData、Hilt 与手动 DI、Retrofit 与 Ktor、KMP 取舍——每个技术选型都给出适用场景、选择理由与取舍分析，「在什么场景选什么方案」是全书反复训练的判断力，而非 API 手册。

**第四，双轨结构，两类读者都能走通。** 正文 Compose-first 走零基础路线，两章 Kotlin 前置补课起步、不假设任何 Android 或 Java 经验，语言学习与应用开发一体打通；存量 View 工程的在职读者沿第 23 章互操作迁移路径（ComposeView 嵌入 + AndroidView 反向包裹）渐进过渡。

**第五，每章交付物导向，自检口径明确。** 学完一章的检验标准，是该章的可运行成果你是否独立做出来了；界面类章节以「小屏手机与平板两档模拟器各跑一遍、布局不溢出」为统一自检门，从布局篇起逐章验收。

**第六，生态全覆盖的工程化深水区。** Kotlin→Compose→Material 3→协程/Flow→Retrofit→Room→Hilt→测试→CI 门禁→签名发布上架一站式覆盖，并前瞻 KMP/Compose Multiplatform 跨端方向；网络、数据、注入全链路在卷三完整走通，卷四再落到真实前后端联调。

## 案例仓库

| 仓库名 | 说明 |
| :--- | :--- |
| lab-management-system-android @ v0.1.0-20261031 | 建筑工程实验室管理系统的 Android 客户端，第 25-29 章贯穿项目：契约联调、登录代理化、接样单业务 CRUD、流程状态机、测试与交付 |
| saas-identity-platform-android @ v0.1.0-20261031 | SaaS 多租户多应用身份平台的 Android 客户端，第 30-35 章贯穿项目：SaaS 架构与多租户、SSO 授权码协议、RBAC 授权链、成员管理与应用集成、联调验收与生产发布 |

> 配套案例仓库为独立可跑的真实工程，均以冻结 tag 发布、与书稿章节锚定，clone 后切到对应 tag 即可按章跟跑；仓库地址随本书配书资源公布。

## 代码清单说明

本书所有代码清单均收录于本目录，对应书稿中「代码清单 N-M」标题块。

### 运行环境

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

### 目录结构

```
src/
├── 代码清单1-* … 代码清单34-*   # 第 1-34 章，共 225 个清单文件（命名「代码清单N-M_ 描述.扩展名」）
└── extracted_code_manifest.json   # 全部清单索引（title/lang/chapter_file/line/extracted_file/source）
```
