package com.maros.launcher

import android.app.Application
import com.maros.launcher.data.LauncherStore

class MarOsApp : Application() {
    lateinit var store: LauncherStore
        private set

    override fun onCreate() {
        super.onCreate()
        store = LauncherStore(this)
    }
}
