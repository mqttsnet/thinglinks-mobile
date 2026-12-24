import com.android.build.api.dsl.VariantDimension
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// 各环境的配置写在 app/local.properties，键名是 thinglinks.<环境>.<名称>，该文件不会提交
val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load) }

// 变体名 → 环境代号。安卓插件不允许变体名以 test 开头，所以测试环境的变体叫 qa，其余地方都叫 test
val environments = mapOf("dev" to "dev", "qa" to "test", "prod" to "prod")

fun setting(environment: String, name: String, default: String = "") = local.getProperty("thinglinks.$environment.$name")?.trim().orEmpty().ifEmpty { default }

fun VariantDimension.field(name: String, value: String) = buildConfigField("String", name, "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\"")

/** 缺少配置时停下来，不打出连不上服务的包。只在构建那个环境时执行 */
abstract class CheckEnvironment : DefaultTask() {
    @get:Input
    abstract val problems: ListProperty<String>

    @TaskAction
    fun check() {
        val found = problems.get()
        if (found.isNotEmpty()) throw GradleException("请修改 app/local.properties：\n" + found.joinToString("\n") { "  $it" })
    }
}

fun problemsOf(environment: String): List<String> {
    val required = when (environment) {
        "dev" -> emptyList()
        "prod" -> listOf("baseUrl", "termsUrl", "privacyUrl")
        else -> listOf("baseUrl")
    }
    return required.mapNotNull {
        val value = setting(environment, it)
        when {
            value.isEmpty() -> "缺少 thinglinks.$environment.$it"
            environment == "prod" && !value.startsWith("https://") -> "thinglinks.prod.$it 必须以 https:// 开头"
            else -> null
        }
    }
}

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
    }

    flavorDimensions += "env"
    productFlavors {
        for ((flavor, environment) in environments) {
            register(flavor) {
                dimension = "env"
                isDefault = environment == "dev"
                // 三个环境的包可以同时安装
                if (environment != "prod") applicationIdSuffix = ".$environment"
                field("ENVIRONMENT", environment)
                // 模拟器里用 10.0.2.2 访问电脑本机
                field("BASE_URL", setting(environment, "baseUrl", if (environment == "dev") "http://10.0.2.2:18760/api" else ""))
                field("CLIENT_ID", setting(environment, "clientId", "thinglinks_mobile"))
                // 公开客户端的兼容参数，需与服务端 def_client 一致；会打进安装包，不能当作机密
                field("CLIENT_SECRET", setting(environment, "clientSecret"))
                field("TERMS_URL", setting(environment, "termsUrl"))
                field("PRIVACY_URL", setting(environment, "privacyUrl"))
                field("POLICY_VERSION", providers.gradleProperty("thinglinks.policyVersion").get())
            }
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    // 组件库自带几十种语言，只留 App 支持的
    androidResources { localeFilters += listOf("zh-rCN", "en") }
    // 应用商店默认只下发手机语言的文案，那样在 App 里换语言会取不到
    bundle { language { enableSplit = false } }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // 没有安卓系统，日志这类系统调用什么都不做
    testOptions { unitTests.isReturnDefaultValues = true }
}

androidComponents.onVariants { variant ->
    val name = variant.name.replaceFirstChar(Char::uppercase)
    val check = tasks.register<CheckEnvironment>("check${name}Environment") { problems = problemsOf(environments.getValue(variant.flavorName.orEmpty())) }
    tasks.named { it == "pre${name}Build" }.configureEach { dependsOn(check) }
}

dependencies {
    implementation(project(":android:core:ui"))
    implementation(project(":android:core:platform"))
    implementation(project(":android:core:panel"))
    implementation(project(":android:core:push"))
    // 选了推送通道才有，见 settings.gradle.kts
    findProject(":android:push")?.childProjects?.values?.forEach { implementation(project(it.path)) }
    implementation(project(":android:feature:auth"))
    implementation(project(":android:feature:tenant"))
    implementation(project(":android:feature:space"))
    implementation(project(":android:feature:scan"))
    implementation(project(":android:feature:home"))
    implementation(project(":android:feature:device"))
    implementation(project(":android:feature:alarm"))
    implementation(project(":android:feature:me"))
    implementation(libs.activity.compose)
    implementation(libs.compose.tooling.preview)
    implementation(libs.navigation.compose)
    testImplementation(project(":android:core:testing"))
}
