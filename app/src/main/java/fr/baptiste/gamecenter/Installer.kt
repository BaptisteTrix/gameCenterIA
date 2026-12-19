package fr.baptiste.gamecenter

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.widget.Toast
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

private fun open(url: String): HttpURLConnection {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 15_000
    connection.readTimeout = 30_000
    connection.useCaches = false
    if (connection.responseCode != 200) throw IOException("HTTP ${connection.responseCode}")
    return connection
}

fun fetchText(url: String): String = open(url).inputStream.bufferedReader().use { it.readText() }

fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

/** Télécharge l'APK dans le cache. [onProgress] reçoit 0..1. */
fun download(context: Context, url: String, packageName: String, onProgress: (Float) -> Unit): File {
    val target = File(context.cacheDir, "$packageName.apk")
    val connection = open(url)
    try {
        val total = connection.contentLengthLong
        connection.inputStream.use { input ->
            target.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var done = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    done += read
                    if (total > 0) onProgress(done.toFloat() / total)
                }
            }
        }
    } finally {
        connection.disconnect()
    }
    val name = context.packageManager.getPackageArchiveInfo(target.path, 0)?.packageName
    if (name != packageName) throw IOException("fichier inattendu")
    return target
}

/** Confie l'APK à Android, qui demande confirmation à l'utilisateur. */
fun install(context: Context, apk: File) {
    val installer = context.packageManager.packageInstaller
    val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
    val id = installer.createSession(params)
    installer.openSession(id).use { session ->
        session.openWrite("apk", 0, apk.length()).use { output ->
            apk.inputStream().use { it.copyTo(output) }
            session.fsync(output)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val status = PendingIntent.getBroadcast(
            context, id, Intent(context, InstallReceiver::class.java), flags
        )
        session.commit(status.intentSender)
    }
}

/** L'écran s'y abonne pour relire les badges : la fin d'installation peut arriver après son retour. */
var onInstalled: (() -> Unit)? = null

class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            PackageInstaller.STATUS_SUCCESS -> {
                Toast.makeText(context, "Installation terminée", Toast.LENGTH_SHORT).show()
                onInstalled?.invoke()
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> Unit
            else -> Toast.makeText(
                context,
                "Installation impossible : ${intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)}",
                Toast.LENGTH_LONG,
            ).show()
        }
    }
}
