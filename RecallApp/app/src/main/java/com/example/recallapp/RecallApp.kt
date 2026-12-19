package com.example.recallapp

import android.app.Application
import com.example.recallapp.di.appModule
import com.example.recallapp.di.firebaseModule
import com.example.recallapp.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RecallApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@RecallApp)
            modules(networkModule, firebaseModule, appModule)
        }
    }
}
