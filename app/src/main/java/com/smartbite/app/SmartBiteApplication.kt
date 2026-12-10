package com.smartbite.app

import android.app.Application
import com.smartbite.app.di.AppContainer

class SmartBiteApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}