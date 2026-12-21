import java.util.Properties

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Réglages dans games/pokertraining/gradle.properties.
val config = Properties().apply { file("gradle.properties").reader().use { load(it) } }
fun prop(name: String): String = config.getProperty(name)?.trim().orEmpty()

android {
    namespace = "fr.pokertraining.app"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    buildFeatures { buildConfig = true; compose = true }
    kotlinOptions { jvmTarget = "17" }
    defaultConfig {
        buildConfigField("String", "DEFAULT_SERVER_URL", "\"${prop("pokerServerUrl")}\"")
        buildConfigField("String", "FEEDBACK_EMAIL", "\"${prop("feedbackEmail")}\"")
        buildConfigField("String", "FEEDBACK_ENDPOINT", "\"${prop("feedbackEndpoint")}\"")
        buildConfigField("String", "FEEDBACK_ACCESS_KEY", "\"${prop("feedbackAccessKey")}\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

android.testOptions.unitTests.isIncludeAndroidResources = true

dependencies {
    implementation(project(":games:shared"))
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
}
