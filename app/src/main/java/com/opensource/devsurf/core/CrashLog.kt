package com.opensource.devsurf.core

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes uncaught exceptions to filesDir/crash_logs before the process dies, so a crash the
 * developer cannot reproduce locally still arrives with a full stack trace. Keeps the newest
 * 5 reports; everything else stays wrapped in runCatching — logging must never throw.
 */
object CrashLog {
    private const val KEEP = 5

    fun install(context: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching { write(context, thread, throwable) }
            previous?.uncaughtException(thread, throwable)
        }
    }

    private fun write(context: Context, thread: Thread, throwable: Throwable) {
        val dir = File(context.filesDir, "crash_logs").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())
        val file = File(dir, "crash_$stamp.txt")
        file.writeText(buildString {
            appendLine("time: $stamp")
            appendLine("app: ${com.opensource.devsurf.BuildConfig.VERSION_NAME} (${com.opensource.devsurf.BuildConfig.VERSION_CODE})")
            appendLine("android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("thread: ${thread.name}")
            appendLine()
            appendLine(android.util.Log.getStackTraceString(throwable))
        })
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(KEEP)?.forEach { it.delete() }
    }

    fun latest(context: Context): File? = File(context.filesDir, "crash_logs").listFiles()?.maxByOrNull { it.lastModified() }
}
