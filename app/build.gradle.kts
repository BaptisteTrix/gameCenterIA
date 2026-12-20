import java.io.ByteArrayOutputStream
import javax.inject.Inject

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Numéro de compilation donné par GitHub Actions, 1 en local.
val buildNumber = System.getenv("BUILD_NUMBER")?.toInt() ?: 1
// Clé fixe, hors du dépôt : sans elle, Android refuse d'installer une mise à jour.
val keystore = file(System.getenv("KEYSTORE_FILE") ?: "${System.getProperty("user.home")}/.android/gamecenteria.keystore")

android {
    namespace = "fr.baptiste.gamecenter"
    compileSdk = 35
    defaultConfig {
        applicationId = "fr.baptiste.gamecenter"
        minSdk = 26
        targetSdk = 35
        versionCode = buildNumber
        versionName = "1.$buildNumber"
    }
    if (keystore.exists()) {
        signingConfigs.getByName("debug") {
            storeFile = keystore
            storePassword = "gamecenteria"
            keyAlias = "gamecenteria"
            keyPassword = "gamecenteria"
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

/**
 * Écran « Quoi de neuf » : les derniers messages de commit, avec leur date, rangés dans les assets
 * (changelog.txt, une ligne « horodatage|message » par envoi).
 */
abstract class Changelog : DefaultTask() {
    @get:OutputDirectory abstract val outputDir: DirectoryProperty
    @get:Internal abstract val repo: DirectoryProperty
    @get:Inject abstract val exec: ExecOperations

    @TaskAction
    fun write() {
        val out = ByteArrayOutputStream()
        runCatching {
            exec.exec {
                workingDir = repo.get().asFile
                commandLine("git", "log", "-60", "--format=%ct|%s")
                standardOutput = out
                isIgnoreExitValue = true
            }
        }
        val file = outputDir.get().file("changelog.txt").asFile
        file.parentFile.mkdirs()
        file.writeText(out.toString(Charsets.UTF_8))
    }
}

val changelog = tasks.register<Changelog>("changelog") {
    repo.set(rootProject.layout.projectDirectory)
    outputs.upToDateWhen { false }
}

androidComponents {
    onVariants { variant -> variant.sources.assets?.addGeneratedSourceDirectory(changelog, Changelog::outputDir) }
}

dependencies {
    implementation(project(":games:shared"))
    implementation(project(":games:undercover"))
    implementation(project(":games:complice"))
    implementation(project(":games:timesup"))
    implementation(project(":games:nuitdeloups"))
    implementation(project(":games:pokertraining"))
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.3")
    testImplementation("junit:junit:4.13.2")
}
