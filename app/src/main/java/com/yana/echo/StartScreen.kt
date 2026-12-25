package com.yana.echo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yana.echo.core.designsystem.theme.EchoTheme

@Composable
internal fun StartScreen(
    onAction: () -> Unit,
    signedIn: Boolean = false,
    busy: Boolean = false,
    message: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Surface(
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EchoMark()
                    Text(stringResource(R.string.app_name), style = type.displayLarge)
                    Text(stringResource(R.string.start_description), style = type.bodyLarge)
                }
            }
            Surface(
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = colors.surfaceVariant,
                        contentColor = colors.onSurfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = stringResource(R.string.start_example_label),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = type.labelLarge
                        )
                    }
                    Text(stringResource(R.string.start_example_question), style = type.headlineMedium)
                }
            }
            if (signedIn) Text(stringResource(R.string.start_signed_in))
            message?.let { Text(it, color = colors.error) }
            StartAction(signedIn, busy, onAction)
        }
    }
}

@Composable
private fun StartAction(signedIn: Boolean, busy: Boolean, onAction: () -> Unit) {
    val label = when {
        busy -> R.string.start_wait
        signedIn -> R.string.start_sign_out
        else -> R.string.start_sign_in
    }
    Button(onClick = onAction, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(label))
    }
}

@Composable
private fun EchoMark() {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.size(width = 72.dp, height = 40.dp)) {
        val radius = size.height / 2
        drawCircle(colors.primary, radius, Offset(radius, radius))
        drawCircle(colors.tertiary, radius, Offset(size.width / 2, radius))
        drawCircle(colors.surfaceVariant, radius, Offset(size.width - radius, radius))
    }
}

@Preview(showBackground = true)
@Composable
internal fun LightStartPreview() {
    EchoTheme(darkTheme = false) { Surface { StartScreen(onAction = {}) } }
}

@Preview(showBackground = true)
@Composable
internal fun DarkStartPreview() {
    EchoTheme(darkTheme = true) { Surface { StartScreen(onAction = {}) } }
}
