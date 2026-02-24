pluginManagement {
    repositories {
        // 【新增】阿里云 Gradle 插件镜像（必须放在最前面）
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        // 【新增】阿里云公共仓库
        maven { url = uri("https://maven.aliyun.com/repository/public") }

        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 【新增】阿里云公共仓库（代替 mavenCentral）
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        // 【新增】阿里云 Google 镜像（代替 google）
        maven { url = uri("https://maven.aliyun.com/repository/google") }

        // 原有仓库作为备用（当阿里云没有时才去这里找）
        google()
        mavenCentral()
    }
}

rootProject.name = "SpeedMath"
include(":app")