package com.opensource.devsurf.web

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.http.SslCertificate
import android.os.Bundle
import android.os.Parcel
import android.webkit.WebView
import com.opensource.devsurf.core.WebViewUrlResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.text.DateFormat
import java.util.Date
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

class BundleStorage(private val context: Context) {
    private fun file(tag: String) = File(context.filesDir, "tabs/${tag.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.bundle").apply { parentFile?.mkdirs() }
    fun save(tag: String, view: WebView) { val b = Bundle(); view.saveState(b); val p = Parcel.obtain(); try { b.writeToParcel(p, 0); file(tag).writeBytes(p.marshall()) } finally { p.recycle() } }
    fun restore(tag: String, view: WebView): Boolean = runCatching { val f = file(tag); if (!f.exists()) return false; val p = Parcel.obtain(); try { val bytes = f.readBytes(); p.unmarshall(bytes, 0, bytes.size); p.setDataPosition(0); val b = Bundle.CREATOR.createFromParcel(p); view.restoreState(b) != null } finally { p.recycle() } }.getOrDefault(false)
    fun delete(tag: String) { file(tag).delete() }
}

class FaviconStore(private val context: Context) {
    private fun file(url: String): File? { val host = WebViewUrlResolver.host(url); if (host.isBlank()) return null; return File(context.cacheDir, "logos/${host.replace(Regex("[^a-zA-Z0-9.-]"), "_")}.ico").apply { parentFile?.mkdirs() } }
    fun save(url: String, bitmap: Bitmap) { val f = file(url) ?: return; runCatching { FileOutputStream(f).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } } }
    fun load(url: String): Bitmap? = file(url)?.takeIf { it.exists() }?.let { runCatching { BitmapFactory.decodeFile(it.absolutePath) }.getOrNull() }
}

object CertificateTools {
    fun fromX509(cert: X509Certificate): SslCertificate = SslCertificate(cert.subjectX500Principal.name, cert.issuerX500Principal.name, cert.notBefore, cert.notAfter)
    fun x509(cert: SslCertificate?): X509Certificate? { if (cert == null) return null; return runCatching { val m = SslCertificate::class.java.getDeclaredMethod("getX509Certificate"); m.isAccessible = true; m.invoke(cert) as? X509Certificate }.getOrNull() }
    fun info(cert: SslCertificate?, x509: X509Certificate? = null): CertificateInfo? { if (cert == null && x509 == null) return null; val x = x509 ?: x509(cert); val fmt = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT); val from = x?.notBefore ?: cert?.validNotBeforeDate; val until = x?.notAfter ?: cert?.validNotAfterDate; val issuedTo = x?.subjectX500Principal?.name ?: cert?.issuedTo?.cName ?: cert?.issuedTo?.oName ?: ""; val issuedBy = x?.issuerX500Principal?.name ?: cert?.issuedBy?.cName ?: cert?.issuedBy?.oName ?: ""; val fingerprint = x?.let { MessageDigest.getInstance("SHA-256").digest(it.encoded).joinToString(":") { b -> "%02X".format(b.toInt() and 255) } } ?: ""; return CertificateInfo(issuedTo, issuedBy, from?.let(fmt::format) ?: "", until?.let(fmt::format) ?: "", fingerprint, until?.before(Date()) == true) }
}
data class CertificateInfo(val issuedTo: String, val issuedBy: String, val validFrom: String, val validUntil: String, val fingerprint: String, val expired: Boolean)

object SslCertificateFetcher {
    suspend fun fetch(url: String): X509Certificate? = withContext(Dispatchers.IO) { runCatching { val u = URI(url); if (u.scheme != "https" || u.host.isNullOrBlank()) return@runCatching null; val port = if (u.port > 0) u.port else 443; val socket = SSLSocketFactory.getDefault().createSocket(u.host, port) as SSLSocket; socket.soTimeout = 5000; val params = SSLParameters().apply { serverNames = listOf(SNIHostName(u.host)) }; socket.sslParameters = params; socket.startHandshake(); val cert = socket.session.peerCertificates.firstOrNull() as? X509Certificate; socket.close(); cert }.getOrNull() }
}
