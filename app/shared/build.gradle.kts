import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.skie)
}

kotlin {
    explicitApi()
    // 安卓直接使用 JVM 版本，因此这里不需要安卓插件和 SDK
    jvm { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
            binaryOption("bundleId", "com.mqttsnet.thinglinks.shared")
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.coroutines.core)
            implementation(libs.serialization.json)
            implementation(libs.ktor.core)
            implementation(libs.ktor.negotiation)
            implementation(libs.ktor.json)
            implementation(libs.ktor.websockets)
        }
        iosMain.dependencies { implementation(libs.ktor.darwin) }
        jvmMain.dependencies { implementation(libs.ktor.okhttp) }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
            implementation(libs.ktor.mock)
        }
    }
}

skie {
    analytics { enabled = false }
}

tasks.withType<Test>().configureEach {
    val contracts = rootDir.resolve("../contracts/cases")
    inputs.dir(contracts).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("contracts", contracts.path)
}
