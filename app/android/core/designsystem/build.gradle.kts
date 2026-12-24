plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.mqttsnet.thinglinks.designsystem"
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
    api(project(":android:core:strings"))
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.material3)
    implementation(libs.compose.tooling.preview)
    // 生成二维码
    implementation(libs.zxing.core)
    debugImplementation(libs.compose.tooling)
    testImplementation(libs.kotlin.test.junit)
}
