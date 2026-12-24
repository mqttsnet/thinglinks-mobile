plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.mqttsnet.thinglinks.ui"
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
    api(project(":android:core:designsystem"))
    api(project(":android:core:platform"))
    api(project(":shared"))
    api(libs.lifecycle.compose)
    api(libs.lifecycle.viewmodel.compose)
    implementation(libs.activity.compose)
    implementation(libs.compose.tooling.preview)
    testImplementation(project(":android:core:testing"))
}
