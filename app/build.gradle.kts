import com.android.build.api.variant.FilterConfiguration

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val devSurfApplicationId = "com.opensource.devsurf"
val releaseVersionName = System.getenv("VERSION_NAME")?.takeIf { it.isNotBlank() } ?: "1.0.0"
val releaseVersionParts = releaseVersionName.split('.')
require(releaseVersionParts.size == 3 && releaseVersionParts.all { it.matches(Regex("0|[1-9][0-9]{0,2}")) }) {
    "VERSION_NAME must have the form MAJOR.MINOR.PATCH (components 0-999, no leading zeros)"
}
val (major, minor, patch) = releaseVersionParts.map(String::toInt)
val releaseVersionCode = System.getenv("VERSION_CODE")?.let {
    it.toIntOrNull() ?: error("VERSION_CODE must be an integer")
} ?: (major * 1_000_000 + minor * 1_000 + patch + 1)
require(releaseVersionCode in 1..209_999_999) { "VERSION_CODE exceeds the Android versionCode range" }
val releaseSigning = listOf(
    System.getenv("ANDROID_KEYSTORE_PATH"),
    System.getenv("ANDROID_KEYSTORE_PASSWORD"),
    System.getenv("ANDROID_KEY_ALIAS"),
    System.getenv("ANDROID_KEY_PASSWORD")
)
val hasReleaseSigning = releaseSigning.all { !it.isNullOrBlank() }
require(hasReleaseSigning || releaseSigning.all { it.isNullOrBlank() }) {
    "Set ANDROID_KEYSTORE_PATH, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS and ANDROID_KEY_PASSWORD together"
}

android {
    namespace = devSurfApplicationId
    compileSdk = 36
    defaultConfig {
        applicationId = devSurfApplicationId
        minSdk = 26
        targetSdk = 36
        versionCode = releaseVersionCode
        versionName = releaseVersionName
        buildConfigField("String", "PROJECT_URL", "\"\"") // TODO: set to your own repository URL.
        buildConfigField("String", "CONTACT_EMAIL", "\"\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a")
            isUniversalApk = false
        }
    }
    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(releaseSigning[0]!!)
                storePassword = releaseSigning[1]
                keyAlias = releaseSigning[2]
                keyPassword = releaseSigning[3]
            }
        }
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName(if (hasReleaseSigning) "release" else "debug")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    testOptions { unitTests { isIncludeAndroidResources = true } }

// Robolectric normally downloads its android-all jars from Maven Central at test runtime:
// an uncached, non-deterministic fetch that breaks CI when the CDN rate-limits. Resolve the
// exact artifact through Gradle (cached, retried) and run Robolectric offline from build/.
val robolectricJars by configurations.creating
dependencies {
    robolectricJars("org.robolectric:android-all-instrumented:14-robolectric-10818077-i7")
    robolectricJars("org.robolectric:android-all-instrumented:15-robolectric-12650502-i7")
}
val stageRobolectricJars by tasks.registering(Copy::class) { from(robolectricJars); into(layout.buildDirectory.dir("robolectric-jars")) }
tasks.withType<Test>().configureEach {
    dependsOn(stageRobolectricJars)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", layout.buildDirectory.dir("robolectric-jars").get().asFile.path)
}

    lint { abortOnError = true; warningsAsErrors = false; disable += setOf("NewApi", "ObsoleteSdkInt", "SetJavaScriptEnabled", "TrustAllX509TrustManager", "HardcodedText", "UnusedResources") }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val abi = output.filters.firstOrNull { it.filterType == FilterConfiguration.FilterType.ABI }?.identifier
            val offset = when (abi) { "armeabi-v7a" -> 1; "arm64-v8a" -> 2; else -> null }
            if (offset != null) output.versionCode.set(releaseVersionCode * 10 + offset)
        }
    }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(project(":ad-filter"))
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle)
    implementation(libs.androidx.viewmodel)
    implementation(libs.compose.ui)
    implementation(libs.compose.graphics)
    implementation(libs.compose.tooling)
    implementation(libs.compose.material)
    implementation(libs.compose.icons)
    implementation(libs.compose.foundation)
    debugImplementation(libs.compose.tooling.debug)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.work)
    implementation(libs.koin)
    implementation(libs.koin.compose)
    implementation(libs.okhttp)
    implementation(libs.coroutines.android)
    implementation(libs.serialization)
    implementation(libs.webkit)
    implementation(libs.documentfile)
    implementation(libs.startup)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.compose.uitest)
    testImplementation(libs.compose.uitest.manifest)
    testImplementation(libs.coroutines.android)
}
