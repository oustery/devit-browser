package com.opensource.devsurf.browser

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.WebView
import androidx.documentfile.provider.DocumentFile
import com.opensource.devsurf.core.BrowserConstants
import com.opensource.devsurf.core.Json
import com.opensource.devsurf.web.JsProvider
import com.opensource.devsurf.web.ProxyInterceptor
import com.opensource.devsurf.web.WV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.coroutines.resume

class SavePageCoordinator(private val context: Context, private val proxy: ProxyInterceptor, private val client: OkHttpClient) {
    suspend fun save(view: WV, format: String, name: String, folder: Uri?, full: Boolean, progress: (String, Int, Int) -> Unit = { _, _, _ -> }): Uri? = withContext(Dispatchers.IO) {
        val currentUrl = withContext(Dispatchers.Main) { view.url }
        val safe = name.ifBlank { "untitled" }.replace(Regex("[^a-zA-Z0-9._-]"), "_"); val ext = when (format) { "PNG" -> "png"; "PDF" -> "pdf"; "MHTML" -> "mhtml"; "ZIP" -> "zip"; else -> "html" }; val fileName = if (safe.endsWith(".$ext", true)) safe else "$safe.$ext"; val mime = when (ext) { "png" -> "image/png"; "pdf" -> "application/pdf"; "mhtml" -> "multipart/related"; "zip" -> "application/zip"; else -> "text/html" }; val data = when (format) { "PNG" -> screenshot(view, full); "PDF" -> pdf(view); "MHTML" -> archive(view); "HTML" -> (proxy.html(currentUrl ?: "") ?: dom(view)).toByteArray(); "DOM" -> dom(view).toByteArray(); "ZIP" -> zip(view, currentUrl ?: "", progress); else -> dom(view).toByteArray() }; if (data == null) return@withContext null; write(folder, fileName, mime, data)
    }
    private suspend fun screenshot(view: WV, full: Boolean): ByteArray? = withContext(Dispatchers.Main) { val width = view.width.coerceAtLeast(1); val viewport = view.height.coerceAtLeast(1); val geometry = if (full) eval(view, JsProvider.screenshotGeometry()) else ""; val g = Json.obj(geometry); val pageHeight = (g["height"] as? Number)?.toInt()?.coerceIn(viewport, 20000) ?: viewport; val bitmap = runCatching { Bitmap.createBitmap(width, pageHeight, Bitmap.Config.ARGB_8888) }.getOrNull() ?: return@withContext null; val canvas = Canvas(bitmap); if (full && pageHeight > viewport) { var y = 0; var failed = false; while (y < pageHeight && !failed) { view.evaluate(JsProvider.scrollTo(y)); delay(120); val tile = runCatching { capture(view, width, viewport) }.getOrNull(); if (tile == null) { failed = true } else { canvas.drawBitmap(tile, 0f, y.toFloat(), null); tile.recycle(); y += viewport } } } else { val tile = runCatching { capture(view, width, viewport) }.getOrNull(); if (tile == null) { bitmap.recycle(); return@withContext null }; canvas.drawBitmap(tile, 0f, 0f, null); tile.recycle() }; val out = ByteArrayOutputStream(); runCatching { bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }; bitmap.recycle(); out.toByteArray() }
    private fun capture(view: WV, width: Int, height: Int): Bitmap { val b = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888); val c = Canvas(b); view.draw(c); return b }
    private suspend fun eval(view: WV, script: String): String = suspendCancellableCoroutine { cont -> view.evaluate(script) { value -> if (cont.isActive) cont.resume(view.jsResult(value)) } }
    private suspend fun dom(view: WV): String = withContext(Dispatchers.Main) { eval(view, JsProvider.domHtml()) }
    private suspend fun archive(view: WV): ByteArray? = withContext(Dispatchers.Main) { val file = File(context.cacheDir, "pro_exports/archive-${System.currentTimeMillis()}.mhtml").apply { parentFile?.mkdirs() }; suspendCancellableCoroutine<ByteArray?> { cont -> view.saveWebArchive(file.absolutePath, false) { path -> if (cont.isActive) cont.resume(if (path != null && File(path).exists()) File(path).readBytes() else null) } } }
    private suspend fun pdf(view: WV): ByteArray? = withContext(Dispatchers.Main) {
        val png = screenshot(view, true) ?: return@withContext null
        val bitmap = android.graphics.BitmapFactory.decodeByteArray(png, 0, png.size) ?: return@withContext null
        val document = android.graphics.pdf.PdfDocument()
        val width = 595; val height = 842
        val scale = width.toFloat() / bitmap.width.coerceAtLeast(1)
        val scaledHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val pages = ((scaledHeight + height - 1) / height).coerceAtMost(100)
        try {
            for (pageIndex in 0 until pages) {
                val page = document.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(width, height, pageIndex + 1).create())
                val top = (pageIndex * height / scale).toInt().coerceAtMost(bitmap.height)
                val bottom = ((pageIndex + 1) * height / scale).toInt().coerceAtMost(bitmap.height)
                if (bottom > top) page.canvas.drawBitmap(bitmap, android.graphics.Rect(0, top, bitmap.width, bottom), android.graphics.Rect(0, 0, width, ((bottom - top) * scale).toInt()), null)
                document.finishPage(page)
            }
            val out = ByteArrayOutputStream(); document.writeTo(out); out.toByteArray()
        } finally { document.close(); bitmap.recycle() }
    }
    private suspend fun zip(view: WV, url: String, progress: (String, Int, Int) -> Unit): ByteArray { val html = proxy.html(url) ?: dom(view); val urls = Regex("(?:src|href)=['\"]([^'\"]+)['\"]", RegexOption.IGNORE_CASE).findAll(html).map { it.groupValues[1] }.filter { it.startsWith("http") || it.startsWith("//") }.distinct().toList(); val out = ByteArrayOutputStream(); ZipOutputStream(out).use { z -> var source = html; urls.forEachIndexed { i, raw -> progress("Downloading files", i + 1, urls.size); val assetUrl = if (raw.startsWith("//")) "https:$raw" else raw; runCatching { val response = client.newCall(Request.Builder().url(assetUrl).build()).execute(); val bytes = response.body?.bytes() ?: ByteArray(0); val name = "assets/${i}_${assetUrl.substringAfterLast('/').substringBefore('?').ifBlank { "resource" }}"; z.putNextEntry(ZipEntry(name)); z.write(bytes); z.closeEntry(); source = source.replace(raw, name) } }; progress("Preparing", urls.size, urls.size); z.putNextEntry(ZipEntry("index.html")); z.write(source.toByteArray()); z.closeEntry(); progress("Writing", urls.size, urls.size) }; return out.toByteArray() }
    private fun write(folder: Uri?, name: String, mime: String, data: ByteArray): Uri? { if (folder != null) { val dir = DocumentFile.fromTreeUri(context, folder); val file = dir?.createFile(mime, name) ?: return null; context.contentResolver.openOutputStream(file.uri)?.use { it.write(data) }; return file.uri }; if (Build.VERSION.SDK_INT >= 29) { val values = ContentValues().apply { put(MediaStore.Downloads.DISPLAY_NAME, name); put(MediaStore.Downloads.MIME_TYPE, mime); put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS) }; val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null; context.contentResolver.openOutputStream(uri)?.use { it.write(data) }; return uri }; val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name); file.parentFile?.mkdirs(); FileOutputStream(file).use { it.write(data) }; return Uri.fromFile(file) }
    fun print(view: WebView) { val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager; pm.print("DevSurf", view.createPrintDocumentAdapter("DevSurf"), null) }
}
