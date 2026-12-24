package com.yana.echo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.yana.echo.core.analytics.ScreenAnalytics

@Composable
internal fun TrackScreenView(screenName: String?, screenAnalytics: ScreenAnalytics) {
    var lastReportedScreen by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(screenName, screenAnalytics) {
        if (screenName != null && screenName != lastReportedScreen) {
            screenAnalytics.screenOpened(screenName)
        }
        lastReportedScreen = screenName
    }
}
