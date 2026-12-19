import java.util.Properties

plugins {
    id("com.android.library")
}

// Réglages dans games/pokertraining/gradle.properties.
val config = Properties().apply { file("gradle.properties").reader().use { load(it) } }
fun prop(name: String): String = config.getProperty(name)?.trim().orEmpty()

android {
    namespace = "fr.pokertraining.app"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    buildFeatures { buildConfig = true }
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
