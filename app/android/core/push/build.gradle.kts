plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.mqttsnet.thinglinks.push"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) { minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt() }
    }
    defaultConfig { minSdk = libs.versions.android.minSdk.get().toInt() }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // 没有安卓系统，日志这类系统调用什么都不做
    testOptions { unitTests.isReturnDefaultValues = true }
}

dependencies {
    implementation(project(":android:core:strings"))
    api(project(":shared"))
    testImplementation(libs.kotlin.test.junit)
}
