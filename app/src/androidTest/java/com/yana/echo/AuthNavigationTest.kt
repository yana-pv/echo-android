package com.yana.echo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.yana.echo.feature.auth.impl.R as AuthR
import org.junit.Rule
import org.junit.Test

class AuthNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun opensSignInAndValidatesEmptyEmail() {
        val activity = compose.activity
        compose.onNodeWithText(activity.getString(R.string.start_sign_in)).performClick()
        compose.onNodeWithText(activity.getString(AuthR.string.auth_login)).assertIsDisplayed()
        compose.onNodeWithText(activity.getString(AuthR.string.auth_enter)).performClick()
        compose.onNodeWithText(activity.getString(AuthR.string.auth_invalid_email)).assertIsDisplayed()
    }
}
