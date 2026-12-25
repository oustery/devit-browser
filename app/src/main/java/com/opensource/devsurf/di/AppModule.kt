package com.opensource.devsurf.di

import androidx.room.Room
import com.opensource.devsurf.adblock.AdFilterService
import com.opensource.devsurf.api.ApiClient
import com.opensource.devsurf.data.BrowserDatabase
import com.opensource.devsurf.data.BrowserRepository
import com.opensource.devsurf.data.ToolsDatabase
import com.opensource.devsurf.data.ToolsRepository
import com.opensource.devsurf.security.SecretStore
import com.opensource.devsurf.settings.AppSettings
import com.opensource.devsurf.vm.AppViewModel
import com.opensource.devsurf.vm.DevToolsViewModel
import com.opensource.devsurf.vm.ToolsViewModel
import com.opensource.devsurf.web.BrowserBus
import com.opensource.devsurf.web.ProxyInterceptor
import com.opensource.devsurf.web.WebViewTabManager
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

object AppModule {
    val module = module {
        single { AppSettings(androidContext()) }
        single { Room.databaseBuilder(androidContext(), BrowserDatabase::class.java, "browser.db").build() }
        single { Room.databaseBuilder(androidContext(), ToolsDatabase::class.java, "tools.db").build() }
        single { BrowserRepository(get(), androidContext()) }
        single { ToolsRepository(get(), androidContext()) }
        single { SecretStore(androidContext()) }
        single { BrowserBus() }
        single { OkHttpClient.Builder().followRedirects(true).followSslRedirects(true).build() }
        single { AdFilterService(androidContext(), get()) }
        single { get<AdFilterService>().filter }
        single { ProxyInterceptor(androidContext(), get(), get(), get(), get(), get()) }
        single { WebViewTabManager(androidContext(), get(), get(), get(), get(), get()) }
        single { ApiClient(androidContext(), get(), get()) }
        viewModel { DevToolsViewModel(get(), get(), get(), get()) }
        viewModel { ToolsViewModel(get(), get(), get()) }
        viewModel { AppViewModel(androidContext(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    }
}
