pluginManagement {
    repositories {
        // 镜像先行：阿里云的 google/central/gradle-plugin 三个镜像把最慢的三类下载兜住，
        // 命中不了再落到官方源——下载慢与下载失败两条路同时堵上
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    // FAIL_ON_PROJECT_REPOS：依赖仓库只认这里这一份声明，模块里私配仓库直接报错，
    // 防止有人在模块脚本里悄悄绕过镜像
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }
        google()
        mavenCentral()
    }
}
rootProject.name = "hellocompose"
include(":app")