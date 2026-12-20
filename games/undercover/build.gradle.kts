plugins {
    id("com.android.library")
}

android {
    namespace = "fr.undercover.jeu"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":games:shared"))
}
