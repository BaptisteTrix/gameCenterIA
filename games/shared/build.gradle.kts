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
    testOptions.unitTests.isIncludeAndroidResources = true
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
}
