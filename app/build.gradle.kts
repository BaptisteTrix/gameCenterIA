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
    // L'APK publié est la variante « debug » signée avec la vraie clé : on la rend non débogable,
    // sinon un câble USB suffit pour lire les données privées de l'appli.
    buildTypes.getByName("debug") { isDebuggable = false }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

/**
 * « Quoi de neuf » et notes de version : les derniers messages de commit, rangés dans les assets
 * (changelog.txt, une ligne « horodatage|version|message »). Sur GitHub, RUNS_FILE liste les
 * compilations déjà publiées (« numéro sha ») : chaque commit est rattaché à la version qui l'a apporté.
 * En local, la version reste vide.
 */
abstract class Changelog : DefaultTask() {
    @get:OutputDirectory abstract val outputDir: DirectoryProperty
    @get:Internal abstract val repo: DirectoryProperty
    @get:Internal abstract val runsFile: Property<String>
    @get:Internal abstract val current: Property<String>
    @get:Inject abstract val exec: ExecOperations

    private fun log(vararg args: String): List<String> {
        val out = ByteArrayOutputStream()
        runCatching {
            exec.exec {
                workingDir = repo.get().asFile
                commandLine(listOf("git", "log", "--format=%ct|%s") + args)
                standardOutput = out
                errorOutput = ByteArrayOutputStream()
                isIgnoreExitValue = true
            }
        }
        return out.toString(Charsets.UTF_8).lines().filter { it.contains('|') }
    }

    @TaskAction
    fun write() {
        val number = current.getOrElse("").toIntOrNull()
        val published = runsFile.getOrElse("").takeIf { it.isNotEmpty() }?.let { File(it) }?.takeIf { it.exists() }
            ?.readLines()?.mapNotNull { line ->
                val parts = line.trim().split(' ')
                parts.getOrNull(0)?.toIntOrNull()?.let { it to parts.getOrElse(1) { "" } }
            }.orEmpty()
        val lines = mutableListOf<String>()
        if (number != null) {
            // de la plus récente à la plus ancienne : cette compilation, puis celles déjà publiées
            val versions = listOf(number to "HEAD") + published.filter { it.first < number && it.second.isNotEmpty() }
            for (k in versions.indices) {
                val (version, sha) = versions[k]
                val range = versions.getOrNull(k + 1)?.let { arrayOf("${it.second}..$sha") } ?: arrayOf("-1", sha)
                log(*range).forEach { lines += "${it.substringBefore('|')}|$version|${it.substringAfter('|')}" }
                if (lines.size >= 60) break
            }
        } else {
            log("-60").forEach { lines += "${it.substringBefore('|')}||${it.substringAfter('|')}" }
        }
        val file = outputDir.get().file("changelog.txt").asFile
        file.parentFile.mkdirs()
        file.writeText(lines.joinToString("\n"))
    }
}

val changelog = tasks.register<Changelog>("changelog") {
    repo.set(rootProject.layout.projectDirectory)
    runsFile.set(System.getenv("RUNS_FILE") ?: "")
    current.set(System.getenv("BUILD_NUMBER") ?: "")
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
    implementation(project(":games:bombe"))
    implementation(project(":games:faussaire"))
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.3")
    testImplementation("junit:junit:4.13.2")
}
