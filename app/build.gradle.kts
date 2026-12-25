plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val devSurfApplicationId = "com.opensource.devsurf"

android {
    namespace = devSurfApplicationId
    compileSdk = 36
    defaultConfig {
        applicationId = devSurfApplicationId
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "PROJECT_URL", "\"\"") // TODO: set to your own repository URL.
        buildConfigField("String", "CONTACT_EMAIL", "\"\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    lint { abortOnError = true; warningsAsErrors = false; disable += setOf("NewApi", "ObsoleteSdkInt", "SetJavaScriptEnabled", "TrustAllX509TrustManager", "HardcodedText", "UnusedResources") }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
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
}
