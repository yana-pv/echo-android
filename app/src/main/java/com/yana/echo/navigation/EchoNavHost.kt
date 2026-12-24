package com.yana.echo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.yana.echo.Greeting
import com.yana.echo.core.analytics.ScreenAnalytics
import kotlinx.serialization.Serializable

@Serializable
private data object StartRoute : NavKey

@Composable
internal fun EchoNavHost(screenAnalytics: ScreenAnalytics, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(StartRoute)
    val screenName = when (backStack.lastOrNull()) {
        StartRoute -> "start"
        else -> null
    }
    TrackScreenView(screenName, screenAnalytics)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<StartRoute> { Greeting(name = "Android") }
        }
    )
}
