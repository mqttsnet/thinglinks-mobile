// 在根工程声明一次版本，子模块只引用
plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.skie) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
}

// 代码格式，规则写在仓库根目录的 .editorconfig
val ktlint = configurations.create("ktlint")
dependencies {
    ktlint(libs.ktlint) {
        attributes { attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL)) }
    }
}

fun registerKtlint(name: String, about: String, vararg options: String) = tasks.register<JavaExec>(name) {
    group = "verification"
    description = about
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    args("--relative", *options, "**/*.kt", "**/*.kts", "!**/build/**", "!**/generated/**")
    // 自动修正时要用到 JDK 内部的接口
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
}
registerKtlint("ktlint", "检查 Kotlin 代码格式")
registerKtlint("ktlintFormat", "自动修正 Kotlin 代码格式", "-F")
