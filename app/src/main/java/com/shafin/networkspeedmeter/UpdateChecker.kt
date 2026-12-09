package com.shafin.networkspeedmeter

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object UpdateChecker {
    private const val API = "https://api.github.com/repos/shafinverse/NetworkSpeedMeter/releases/latest"
    private const val APK = "Network-SpeedMeter.apk"

    /** Automatic check: at most once a day, and only if "auto_update" is on. Manual check always runs. */
    fun check(a: Activity, manual: Boolean) {
        val sp = Cfg.p(a)
        if (!manual && !sp.getBoolean("auto_update", true)) return
        val now = System.currentTimeMillis()
        if (!manual && now - sp.getLong("last_update_check", 0L) < 86400000L) return
        sp.edit().putLong("last_update_check", now).apply()
        Thread {
            try {
                val c = URL(API).openConnection() as HttpURLConnection
                c.setRequestProperty("Accept", "application/vnd.github+json")
                c.connectTimeout = 8000; c.readTimeout = 8000
                val json = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
                c.disconnect()
                val tag = json.getString("tag_name")                      // e.g. v1.0-12
                val remote = tag.substringAfterLast('-').toIntOrNull() ?: 0
                val current = a.packageManager.getPackageInfo(a.packageName, 0).longVersionCode.toInt()
                var found: String? = null
                val assets = json.getJSONArray("assets")
                for (i in 0 until assets.length()) {
                    val o = assets.getJSONObject(i)
                    if (o.getString("name") == APK) found = o.getString("browser_download_url")
                }
                val url = found
                a.runOnUiThread {
                    when {
                        url == null -> if (manual) Toast.makeText(a, R.string.update_none, Toast.LENGTH_LONG).show()
                        remote > current -> askUpdate(a, url, tag)
                        manual -> Toast.makeText(a, R.string.up_to_date, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                if (manual) a.runOnUiThread { Toast.makeText(a, R.string.update_fail, Toast.LENGTH_LONG).show() }
            }
        }.start()
    }

    private fun askUpdate(a: Activity, url: String, tag: String) {
        AlertDialog.Builder(a)
            .setTitle(R.string.update_title)
            .setMessage(a.getString(R.string.update_msg, tag))
            .setPositiveButton(R.string.update_btn) { _, _ -> download(a, url) }
            .setNegativeButton(R.string.update_later, null)
            .show()
    }

    private fun download(a: Activity, url: String) {
        if (Build.VERSION.SDK_INT >= 26 && !a.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(a, R.string.allow_install, Toast.LENGTH_LONG).show()
            a.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${a.packageName}")))
            return
        }
        Toast.makeText(a, R.string.downloading, Toast.LENGTH_SHORT).show()
        Thread {
            try {
                val dir = File(a.cacheDir, "updates").apply { mkdirs() }
                val file = File(dir, "update.apk")
                val c = URL(url).openConnection() as HttpURLConnection
                c.connectTimeout = 15000; c.readTimeout = 60000
                c.inputStream.use { i -> file.outputStream().use { o -> i.copyTo(o) } }
                c.disconnect()
                val uri = FileProvider.getUriForFile(a, a.packageName + ".fileprovider", file)
                val install = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                a.runOnUiThread { a.startActivity(install) }
            } catch (e: Exception) {
                a.runOnUiThread { Toast.makeText(a, R.string.update_fail, Toast.LENGTH_LONG).show() }
            }
        }.start()
    }
}
