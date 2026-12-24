package com.netanel.bond

import android.app.Application
import com.netanel.bond.logging.AppLogger
import dagger.hilt.android.HiltAndroidApp

private const val TAG = "BookFinderApp"

@HiltAndroidApp
class BookFinderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLogger.d(TAG) { "App started, version ${BuildConfig.VERSION_NAME}" }
    }
}
