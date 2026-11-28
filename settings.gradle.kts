pluginManagement {
    repositories {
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
        google()
        mavenCentral()
    }
}

// 机器上的 init 脚本（android-mirrors、zz-jitpack）会在 settingsEvaluated 里把依赖仓库整个清空重设，
// 这里声明的仓库连同 mavenLocal 一起被清掉，本地的 mochi 快照就解析不到。
// 只能等它们跑完再补，并且排在最前面：mochi 的 SNAPSHOT 远端都没有，先问远端的仓库会先撞上 404 / 401。
gradle.settingsEvaluated {
    val repositories = dependencyResolutionManagement.repositories
    val local = repositories.mavenLocal()
    repositories.remove(local)
    repositories.add(0, local)
}

rootProject.name = "Remember"
include(":app")
