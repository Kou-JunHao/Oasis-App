pluginManagement {
    includeBuild("uihelper/gradle/sfcompose-plugin")
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            content {
                includeGroup("io.github.compose-fluent")
            }
        }
        maven("https://jitpack.io")
    }
}

includeBuild("uihelper")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            content {
                includeGroup("io.github.compose-fluent")
            }
        }
        maven("https://jitpack.io")
    }
}

rootProject.name = "Oasis"
include(":app")
