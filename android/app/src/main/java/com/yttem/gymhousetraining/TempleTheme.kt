package com.yttem.gymhousetraining

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Temple semantic palette. Color is never the sole carrier of state. */
private val TempleDark = darkColorScheme(
    primary = Color(0xFF7FA2FF),
    onPrimary = Color(0xFF101A32),
    primaryContainer = Color(0xFF263B67),
    onPrimaryContainer = Color(0xFFE0E8FF),
    secondary = Color(0xFFE8C468),
    onSecondary = Color(0xFF28200A),
    secondaryContainer = Color(0xFF3B321B),
    onSecondaryContainer = Color(0xFFFFEFC1),
    tertiary = Color(0xFFB58AC5),
    onTertiary = Color(0xFF24152B),
    background = Color(0xFF0E1013),
    onBackground = Color(0xFFF2EEE6),
    surface = Color(0xFF181B20),
    onSurface = Color(0xFFF2EEE6),
    surfaceVariant = Color(0xFF22262D),
    onSurfaceVariant = Color(0xFFB7C0CA),
    outline = Color(0xFF66717D),
    error = Color(0xFFE5604D),
    onError = Color(0xFF2A0B06)
)

private val TempleLight = lightColorScheme(
    primary = Color(0xFF315DB2),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF102B61),
    secondary = Color(0xFF855B0A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4E7C5),
    onSecondaryContainer = Color(0xFF332300),
    tertiary = Color(0xFF70427F),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF3F0E8),
    onBackground = Color(0xFF202329),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF202329),
    surfaceVariant = Color(0xFFE9E5DC),
    onSurfaceVariant = Color(0xFF555E68),
    outline = Color(0xFF747C85),
    error = Color(0xFFB9362B),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun TempleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) TempleDark else TempleLight,
        content = content
    )
}
