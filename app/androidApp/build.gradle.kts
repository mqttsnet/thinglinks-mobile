import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// 自己的配置写到 app/local.properties，该文件不会提交
val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load) }

android {
    namespace = "com.mqttsnet.thinglinks.app"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) { minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt() }
    }

    defaultConfig {
        applicationId = "com.mqttsnet.thinglinks"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        // 模拟器里用 10.0.2.2 访问电脑本机
        buildConfigField("String", "BASE_URL", "\"${local.getProperty("thinglinks.baseUrl", "http://10.0.2.2:18760/api")}\"")
        buildConfigField("String", "CLIENT_ID", "\"${local.getProperty("thinglinks.clientId", "thinglinks_mobile")}\"")
        // 公开客户端的兼容参数，需与服务端 def_client 一致；会打进安装包，不能当作机密
        buildConfigField("String", "CLIENT_SECRET", "\"${local.getProperty("thinglinks.clientSecret", "")}\"")
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":android:core:ui"))
    implementation(project(":android:core:platform"))
    implementation(project(":android:feature:auth"))
    implementation(project(":android:feature:tenant"))
    implementation(project(":android:feature:space"))
    implementation(project(":android:feature:scan"))
    implementation(project(":android:feature:home"))
    implementation(project(":android:feature:device"))
    implementation(project(":android:feature:alarm"))
    implementation(project(":android:feature:me"))
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
}
