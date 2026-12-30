# Android from Basics to Project Practice - Code Listings

## 📖 Buy the Book · 购买本书

This repository is the companion code for the book. All editions & purchase links: **[https://author.xiangru.uk/books/android](https://author.xiangru.uk/books/android)**

- Kindle（繁體中文）: https://www.amazon.com/dp/B0HPZZRMXR

English | [日本語](README.ja.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | [Deutsch](README.de.md) | [Español](README.es.md)

## About This Book

Android from Basics to Project Practice is an Android development tutorial written against the current stable baseline and aimed at engineering practice: it is built on Kotlin 2.4.21 + Jetpack Compose 1.12 (BOM 2026.09) + Material 3 1.4 + target API 36 (the current mandatory line on Google Play since 2026-08-31), directly filling the roughly 4-6 year version vacuum compounded by a paradigm gap in Chinese-language Android content. The book is Compose-first from the very first line of code, skipping the legacy baggage of XML Views to teach modern Android directly. Its core mental model is "everything is a composable function + declarative UI + UI=f(state) + state has a single write entry point." Starting from Kotlin prerequisite lessons, it moves through the engineering mainline of state architecture, navigation, network data layer, and testing and release, and finally completes enterprise-grade project practice on two real case repositories at frozen tags. Version baselines in the text are grounded in actual measurements of the frozen companion case repositories, and version numbers are managed centrally in the version catalog gradle/libs.versions.toml.

The book has 35 chapters in four volumes: Volume 1, Foundations, builds the mental model of Compose (environment setup, Kotlin groundwork, component model, layout system, Material 3, and list rendering); Volume 2, Intermediate, covers state, side effects, and navigation (remember/State, state hoisting and ViewModel, the LaunchedEffect family, Navigation Compose, coroutines and Flow, and animation); Volume 3, Comprehensive Capabilities, covers networking, data, injection, and quality assurance (Retrofit, Room, Hilt, offline-first architecture, three-layer testing and CI gates, View migration, and signing, release, and publishing); Volume 4, Project Practice, goes from backend integration to two real, runnable projects (contract-based integration, delivering Android clients for the laboratory management system and the SaaS multi-tenant, multi-app identity platform, plus a KMP cross-platform outlook). You can start reading with zero background or a bit of programming experience in any language; working engineers migrating from the XML View system can start from the interop migration path in Chapter 23, and learners who want to focus on the language can go straight into real engineering via the Kotlin groundwork in Chapters 2 and 3.

## What Makes This Book Different

**First, the version baseline is locked and the code runs.** Every example in the book is written and tested against the 2026 technology surface of Kotlin 2.4.21 + Compose BOM 2026.09.00 + Material 3 1.4 + target API 36; version numbers are recorded in only two places, the version catalog and the Gradle wrapper, and generational features such as Compose 1.12 and Material 3 are all covered in the text — the code you learn runs on the current baseline; this is not a history textbook.

**Second, two real case repositories run throughout, and the endpoint is not a toy demo.** Volume 4's case studies land on two enterprise-grade repositories at frozen tags: the Android edition of the laboratory management system (contract-based integration, login proxy, sample-receipt CRUD, workflow state machine) and the Android edition of the SaaS multi-tenant, multi-app identity platform (multi-tenancy, SSO authorization code protocol, RBAC authorization chain, integration acceptance, and production release). Clone them, check out the matching tag, and follow along chapter by chapter — no third-party API keys required.

**Third, decision-oriented: every choice has a rationale.** Compose vs. XML, StateFlow vs. LiveData, Hilt vs. manual DI, Retrofit vs. Ktor, the KMP trade-off — each technology choice comes with applicable scenarios, reasons, and trade-off analysis. "Which option to pick in which scenario" is the judgment the book trains repeatedly, rather than serving as an API reference.

**Fourth, a dual-track structure that works for two kinds of readers.** The main text is Compose-first along a zero-background route, starting with two chapters of Kotlin groundwork and assuming no Android or Java experience, integrating language learning and app development into one path; working readers on existing View projects can make a gradual transition along the interop migration path in Chapter 23 (embedding ComposeView + reverse-wrapping with AndroidView).

**Fifth, deliverable-oriented chapters with clear self-check criteria.** The test of finishing a chapter is whether you have independently built that chapter's runnable deliverable; UI chapters use a uniform self-check gate — "run it once on each of two emulator profiles, small-screen phone and tablet, with no layout overflow" — and this acceptance check is applied chapter by chapter starting from the layout section.

**Sixth, deep engineering coverage across the whole ecosystem.** A one-stop path: Kotlin→Compose→Material 3→coroutines/Flow→Retrofit→Room→Hilt→testing→CI gates→signing, release, and publishing, plus a forward look at KMP/Compose Multiplatform for cross-platform development. The full networking, data, and injection chains are completed in Volume 3, and Volume 4 then lands them in real front-end/back-end integration.

## Case Repositories

| Repository | Description |
| :--- | :--- |
| lab-management-system-android @ v0.1.0-20261031 | Android client for the construction-engineering laboratory management system; running project for Chapters 25-29: contract-based integration, login proxy, sample-receipt business CRUD, workflow state machine, testing and delivery |
| saas-identity-platform-android @ v0.1.0-20261031 | Android client for the SaaS multi-tenant, multi-app identity platform; running project for Chapters 30-35: SaaS architecture and multi-tenancy, SSO authorization code protocol, RBAC authorization chain, member management and app integration, integration acceptance and production release |

> The companion case repositories are independent, runnable real projects, each released at a frozen tag and anchored to the book's chapters; clone and check out the matching tag to follow along chapter by chapter. Repository addresses are announced with the book's companion resources.

## About the Code Listings

All code listings in this book are collected in this directory, corresponding to the "代码清单 N-M" (Listing N-M) caption blocks in the manuscript.

### Environment

```bash
# Android Studio installation and self-check (the whole book is tested against Rabbit 2 (2026.2.2); Chapter 4 includes a dedicated environment-setup section and a checklist)
# JDK 17: bundled with Android Studio, no separate installation needed (AGP 9.x requires JDK 17)
# Android SDK: API 36 (both compileSdk/targetSdk are 36, Google Play's current mandatory line; Gradle wrapper 9.8.2 is aligned automatically by the project)
# China mirrors: Alibaba Cloud google/central/gradle-plugin mirrors, configured in the project's settings.gradle.kts (see Chapter 4, Listing 4-1)
# New project: File → New → New Project, choose the Empty Activity template (make sure it is the Compose version), and keep the minimum SDK at the template default
# Devices: create one AVD for each of two emulator profiles (small-screen phone + tablet), the book's unified verification setup; a physical device is recognized once Developer options + USB debugging are enabled
# Case-study volumes (Chapters 25-35): clone the two case repositories and check out the frozen tag (repository addresses are announced with the book's companion resources)
git clone <lab-management-system-android repository URL>
cd lab-management-system-android && git checkout v0.1.0-20261031
git clone <saas-identity-platform-android repository URL>
cd saas-identity-platform-android && git checkout v0.1.0-20261031
# Open the project in Android Studio; the Gradle wrapper syncs automatically. For how to launch and fetch dependencies, follow the README inside the repository
# API address configuration for backend integration is explained chapter by chapter, starting from Chapter 25 in Volume 4
```

### Directory Structure

```
src/
├── 代码清单1-* … 代码清单34-*   # Chapters 1-34, 225 listing files in total (named 代码清单N-M_ 描述.扩展名)
└── extracted_code_manifest.json   # Index of all listings (title/lang/chapter_file/line/extracted_file/source)
```
