package com.yana.echo.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics

fun interface ScreenAnalytics {
    fun screenOpened(screenName: String)

    companion object {
        fun firebase(context: Context): ScreenAnalytics {
            val analytics = FirebaseApp.getApps(context)
                .firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
                ?.let { FirebaseAnalytics.getInstance(context) }

            return ScreenAnalytics { screenName ->
                analytics?.logEvent(
                    FirebaseAnalytics.Event.SCREEN_VIEW,
                    Bundle().apply { putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName) }
                )
            }
        }
    }
}
