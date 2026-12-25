package com.opensource.devsurf.browser

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.URLUtil
import android.widget.Toast
import com.opensource.devsurf.R
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

class DownloadCoordinator(private val context: Context) {
    fun download(url: String, userAgent: String = "", contentDisposition: String = "", mime: String = "", length: Long = 0) { val name = URLUtil.guessFileName(url, contentDisposition, mime); val req = DownloadManager.Request(Uri.parse(url)).setTitle(name).setDescription(context.getString(R.string.common_downloads)).setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name).setAllowedOverMetered(true).setAllowedOverRoaming(true); if (userAgent.isNotBlank()) req.addRequestHeader("User-Agent", userAgent); val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager; runCatching { manager.enqueue(req) }.onFailure { Toast.makeText(context, R.string.common_download_failed, Toast.LENGTH_SHORT).show() } }
    suspend fun saveImage(url: String): Uri? { val bytes = OkHttpClient().newCall(Request.Builder().url(url).build()).execute().body?.bytes() ?: return null; val name = URLUtil.guessFileName(url, null, null); val values = ContentValues().apply { put(MediaStore.Images.Media.DISPLAY_NAME, name); put(MediaStore.Images.Media.MIME_TYPE, if (name.endsWith(".png", true)) "image/png" else "image/jpeg"); if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DevSurf") }; val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null; context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }; return uri }
    fun export(name: String, bytes: ByteArray, mime: String = "application/octet-stream"): Uri? { val values = ContentValues().apply { put(MediaStore.Downloads.DISPLAY_NAME, name); put(MediaStore.Downloads.MIME_TYPE, mime); if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS) }; val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null; context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }; return uri }
}
