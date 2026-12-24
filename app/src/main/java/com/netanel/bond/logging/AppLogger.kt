package com.netanel.bond.logging

import android.util.Log
import com.netanel.bond.BuildConfig

/**
 * The only place that writes to Logcat. Every function checks [BuildConfig.DEBUG], so release builds
 * log nothing. Messages are lambdas, so their text is not even built when logging is off.
 */
object AppLogger {

    /** Normal flow: a screen opened, a search finished. */
    inline fun d(tag: String, message: () -> String) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, message())
        }
    }

    /** A failure we expect to happen sometimes, such as having no connection. */
    inline fun w(tag: String, throwable: Throwable? = null, message: () -> String) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, message(), throwable)
        }
    }

    /** A failure that points to a real problem, such as an unreadable response. */
    inline fun e(tag: String, throwable: Throwable? = null, message: () -> String) {
        if (BuildConfig.DEBUG) {
            Log.e(tag, message(), throwable)
        }
    }
}
