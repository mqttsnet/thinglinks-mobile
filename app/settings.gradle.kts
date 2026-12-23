pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "thinglinks-app"
include(":shared")

// 没装安卓 SDK 时跳过安卓模块，只开发 iOS 或共享逻辑的人不受影响
val hasAndroidSdk = System.getenv("ANDROID_HOME") != null || file("local.properties").let { it.exists() && "sdk.dir" in it.readText() }
if (hasAndroidSdk) {
    include(":androidApp")
    include(":android:core:designsystem", ":android:core:ui", ":android:core:platform")
    include(":android:feature:auth", ":android:feature:tenant", ":android:feature:space", ":android:feature:scan")
    include(":android:feature:home", ":android:feature:device", ":android:feature:alarm", ":android:feature:me")
}
