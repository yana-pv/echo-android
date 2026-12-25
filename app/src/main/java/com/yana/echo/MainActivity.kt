package com.yana.echo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yana.echo.core.analytics.ScreenAnalytics
import com.yana.echo.core.datastore.ThemeMode
import com.yana.echo.core.datastore.ThemePreferences
import com.yana.echo.core.designsystem.theme.EchoTheme
import com.yana.echo.feature.auth.impl.presentation.AuthIntent
import com.yana.echo.feature.auth.impl.presentation.AuthViewModel
import com.yana.echo.navigation.EchoNavHost
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val themePreferences: ThemePreferences by inject()
    private val screenAnalytics: ScreenAnalytics by inject()
    private val authViewModel: AuthViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LifecycleEventEffect(Lifecycle.Event.ON_START) {
                if (authViewModel.state.value.signedIn) authViewModel.onIntent(AuthIntent.Restore)
            }
            val themeMode by themePreferences.themeMode.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            EchoTheme(darkTheme = darkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EchoNavHost(screenAnalytics, authViewModel, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
