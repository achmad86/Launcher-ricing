package com.example

import android.app.Application
import com.example.data.apps.AppRepository
import com.example.data.prefs.LauncherPreferencesRepository
import com.example.data.system.SystemStatsRepository

class AppContainer(application: Application) {
    val preferencesRepository = LauncherPreferencesRepository(application)
    val appRepository = AppRepository(application)
    val systemStatsRepository = SystemStatsRepository(application)
}

class HyprRiceApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
