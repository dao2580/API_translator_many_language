import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
}

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val AZURE_KEY = localProps.getProperty("AZURE_TRANSLATOR_KEY") ?: ""
val AZURE_REGION = localProps.getProperty("AZURE_TRANSLATOR_REGION") ?: ""

android {
    namespace = "vn.edu.usth.api_translate"
    compileSdk = 34

    defaultConfig {
        applicationId = "vn.edu.usth.api_translate"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 🔹 các buildConfigField bạn đã khai báo ở đây
        buildConfigField("String", "AZURE_TRANSLATOR_KEY", "\"$AZURE_KEY\"")
        buildConfigField("String", "AZURE_TRANSLATOR_REGION", "\"$AZURE_REGION\"")
    }

    // 🔹 thêm block này để bật BuildConfig
    buildFeatures {
        buildConfig = true
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.json:json:20231013")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("com.google.android.material:material:1.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")


}
