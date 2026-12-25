package com.yana.echo.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.yana.echo.StartScreen
import com.yana.echo.core.analytics.ScreenAnalytics
import com.yana.echo.feature.auth.impl.presentation.AuthIntent
import com.yana.echo.feature.auth.impl.presentation.AuthScreen
import com.yana.echo.feature.auth.impl.presentation.AuthState
import com.yana.echo.feature.auth.impl.presentation.AuthViewModel
import com.yana.echo.feature.auth.impl.presentation.messageResource
import kotlinx.serialization.Serializable

@Serializable
private data object StartRoute : NavKey

@Serializable
private data object AuthRoute : NavKey

@Composable
internal fun EchoNavHost(
    screenAnalytics: ScreenAnalytics,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val auth by authViewModel.state.collectAsStateWithLifecycle()
    if (auth.restoring) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        key(auth.signedIn) {
            EchoRoutes(screenAnalytics, auth, authViewModel::onIntent, modifier)
        }
    }
}

@Composable
private fun EchoRoutes(
    screenAnalytics: ScreenAnalytics,
    auth: AuthState,
    onAuthIntent: (AuthIntent) -> Unit,
    modifier: Modifier
) {
    val backStack = rememberNavBackStack(StartRoute)
    val screenName = when (backStack.lastOrNull()) {
        StartRoute -> if (auth.signedIn) "signed_in" else "start"
        AuthRoute -> "auth"
        else -> null
    }
    TrackScreenView(screenName, screenAnalytics)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<StartRoute> {
                StartScreen(
                    signedIn = auth.signedIn,
                    busy = auth.busy,
                    message = auth.problem?.let { stringResource(it.messageResource()) },
                    onAction = {
                        if (auth.signedIn) {
                            onAuthIntent(AuthIntent.SignOut)
                        } else {
                            onAuthIntent(AuthIntent.ClearMessage)
                            backStack.add(AuthRoute)
                        }
                    }
                )
            }
            entry<AuthRoute> { AuthScreen(auth, onAuthIntent) { backStack.removeLastOrNull() } }
        }
    )
}
