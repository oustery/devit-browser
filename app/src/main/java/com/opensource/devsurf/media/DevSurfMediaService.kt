package com.opensource.devsurf.media

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.opensource.devsurf.MainActivity
import com.opensource.devsurf.R

class DevSurfMediaService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int { val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager; if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel("devsurf_media", getString(R.string.common_media_channel), NotificationManager.IMPORTANCE_LOW)); val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE); val n = NotificationCompat.Builder(this, "devsurf_media").setContentTitle(getString(R.string.app_name)).setContentText(getString(R.string.common_media_notification)).setSmallIcon(R.drawable.ic_devsurf_glyph).setContentIntent(pi).setOngoing(true).build(); startForeground(41, n); return START_STICKY }
    companion object { fun start(context: Context) { val i = Intent(context, DevSurfMediaService::class.java); if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i) else context.startService(i) }; fun stop(context: Context) { context.stopService(Intent(context, DevSurfMediaService::class.java)) } }
}
