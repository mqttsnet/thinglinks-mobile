import java.util.Properties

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

val local = Properties().apply { file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load) }

// 没装安卓 SDK 时跳过安卓模块，只开发 iOS 或共享逻辑的人不受影响
if (System.getenv("ANDROID_HOME") != null || "sdk.dir" in local) {
    include(":androidApp")
    include(":android:core:designsystem", ":android:core:ui", ":android:core:platform")
    include(":android:core:panel", ":android:core:push", ":android:core:strings", ":android:core:testing")
    include(":android:feature:auth", ":android:feature:tenant", ":android:feature:space", ":android:feature:scan")
    include(":android:feature:home", ":android:feature:device", ":android:feature:alarm", ":android:feature:me")

    // 推送通道，默认没有。写在 local.properties，用逗号分开，例如 thinglinks.push.channels=huawei,fcm。
    // 写了的才参与编译，通道要用的仓库地址也只能在这时加
    local.getProperty("thinglinks.push.channels").orEmpty().split(',').map(String::trim).filter(String::isNotEmpty).forEach {
        require(file("android/push/$it").isDirectory) { "local.properties 的 thinglinks.push.channels 里有 $it，但没有 app/android/push/$it 模块" }
        include(":android:push:$it")
    }
}
