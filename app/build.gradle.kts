import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services") apply false
}

// A local Firebase configuration enables the Google Services plugin.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}
val local = Properties().apply {
    val source = rootProject.file("local.properties")
    if (source.exists()) source.inputStream().use { load(it) }
}
val metricaKey = local.getProperty("appmetrica.apiKey", "").trim()
require(metricaKey.isEmpty() || metricaKey.matches(Regex("[a-zA-Z0-9-]+"))) {
    "Invalid AppMetrica API key"
}
android {
    namespace = "ru.alexender.waterwatch"
    compileSdk = 35
    defaultConfig {
        applicationId = "ru.alexender.waterwatch"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "APPMETRICA_KEY", "\"$metricaKey\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("io.appmetrica.analytics:analytics:8.6.0")
}
