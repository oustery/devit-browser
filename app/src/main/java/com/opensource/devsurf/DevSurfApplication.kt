package com.opensource.devsurf

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.opensource.devsurf.core.CrashLog
import com.opensource.devsurf.di.AppModule
import com.opensource.devsurf.settings.AppSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class DevSurfApplication : Application() {
    override fun attachBaseContext(base: Context) { super.attachBaseContext(AppSettings.wrapLocale(base)) }
    override fun onCreate() { super.onCreate(); CrashLog.install(this); startKoin { androidContext(this@DevSurfApplication); modules(AppModule.module) } }
    override fun onConfigurationChanged(newConfig: Configuration) { super.onConfigurationChanged(newConfig) }
}
