// Цветовые токены Material 3 заданы в ARGB.
@file:Suppress("MagicNumber")

package com.yana.echo.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3D59A1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF24386E),
    secondary = Color(0xFF405E77),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCF0FC),
    onSecondaryContainer = Color(0xFF24445B),
    tertiary = Color(0xFF704B80),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE0FA),
    onTertiaryContainer = Color(0xFF553260),
    background = Color(0xFFFAF8FE),
    onBackground = Color(0xFF23243B),
    surface = Color(0xFFFAF8FE),
    onSurface = Color(0xFF23243B),
    surfaceVariant = Color(0xFFF4E4ED),
    onSurfaceVariant = Color(0xFF604458)
)

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB8C9FF),
    onPrimary = Color(0xFF203564),
    primaryContainer = Color(0xFF304375),
    onPrimaryContainer = Color(0xFFE3EAFF),
    secondary = Color(0xFFB4DBF1),
    onSecondary = Color(0xFF1E3546),
    secondaryContainer = Color(0xFF284557),
    onSecondaryContainer = Color(0xFFD9F0FF),
    tertiary = Color(0xFFE0BDF0),
    onTertiary = Color(0xFF452753),
    tertiaryContainer = Color(0xFF543962),
    onTertiaryContainer = Color(0xFFF2DDFC),
    background = Color(0xFF191B2A),
    onBackground = Color(0xFFEAEAF8),
    surface = Color(0xFF191B2A),
    onSurface = Color(0xFFEAEAF8),
    surfaceVariant = Color(0xFF502F47),
    onSurfaceVariant = Color(0xFFF9DEEF)
)
