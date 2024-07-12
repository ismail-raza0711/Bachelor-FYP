package com.example.dermaadvisor

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.example.dermaadvisor.utils.LocaleHelper
import com.example.dermaadvisor.utils.initAppSettings

class BaseApp : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(LocaleHelper.onAttach(base!!))
    }

    override fun onCreate() {
        super.onCreate()
        initAppSettings()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }


}