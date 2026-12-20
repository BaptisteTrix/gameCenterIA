plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

// Réglages communs à tous les jeux : son, vibrations, panneau qui s'ouvre depuis le bord droit.
android {
    namespace = "fr.gamecenter.reglages"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    kotlinOptions { jvmTarget = "17" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
