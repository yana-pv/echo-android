package com.yana.echo

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import com.yana.echo.core.analytics.ScreenAnalytics
import com.yana.echo.navigation.TrackScreenView
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ScreenViewTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun recordsScreenChangesAndSkipsRecompositionAndRestoration() {
        val screenViews = mutableListOf<String>()
        val analytics = ScreenAnalytics { screenViews.add(it) }
        var screenName by mutableStateOf("start")
        var title by mutableStateOf("Echo")
        val restorationTester = StateRestorationTester(compose)

        restorationTester.setContent {
            TrackScreenView(screenName, analytics)
            Text(title)
        }

        compose.runOnIdle {
            assertEquals(listOf("start"), screenViews)
            title = "Updated Echo"
        }

        restorationTester.emulateSavedInstanceStateRestore()

        compose.runOnIdle {
            assertEquals(listOf("start"), screenViews)
            screenName = "settings"
        }
        compose.runOnIdle {
            assertEquals(listOf("start", "settings"), screenViews)
            screenName = "start"
        }
        compose.runOnIdle { assertEquals(listOf("start", "settings", "start"), screenViews) }
    }
}
