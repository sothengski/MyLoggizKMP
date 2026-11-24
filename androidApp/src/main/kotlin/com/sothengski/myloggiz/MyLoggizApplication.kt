package com.sothengski.myloggiz

import android.app.Application
import com.sothengski.myloggiz.composeapp.di.initKoin
import org.koin.android.ext.koin.androidContext

class MyLoggizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MyLoggizApplication)
        }
    }
}
