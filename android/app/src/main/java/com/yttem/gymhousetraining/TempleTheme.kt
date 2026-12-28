package com.yttem.gymhousetraining

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

/** Semantic Temple/Forja tokens. Never communicate state by color alone. */
object TempleTokens {
    val ink = Color(0xFF0E1013)
    val graphite = Color(0xFF181B20)
    val steel = Color(0xFF22262D)
    val chalk = Color(0xFFF2EEE6)
    val ash = Color(0xFF8A939E)
    val straw = Color(0xFFE8C468)
    val bronze = Color(0xFFC8813F)
    val violet = Color(0xFFB58AC5)
    val blue = Color(0xFF7FA2FF)
    val restBlue = Color(0xFF3F6FD1)
    val success = Color(0xFF65B98A)
    val danger = Color(0xFFE5604D)
    val lineDark = Color(0xFF343A43)

    val lightBackground = Color(0xFFF3F0E8)
    val lightSurface = Color(0xFFFFFDF8)
    val lightPanel = Color(0xFFE9E5DC)
    val lightText = Color(0xFF202329)
    val lightMuted = Color(0xFF555E68)
    val lightAction = Color(0xFF855B0A)
    val lightBlue = Color(0xFF315DB2)
    val lightSuccess = Color(0xFF246B49)
    val lightDanger = Color(0xFFB9362B)

    val recovery: Color get() = if (isDark) blue else lightBlue
    val statusSuccess: Color get() = if (isDark) success else lightSuccess
    val statusDanger: Color get() = if (isDark) danger else lightDanger
    val action: Color get() = if (isDark) straw else lightAction
    val onAction: Color get() = if (isDark) Color(0xFF28200A) else Color.White
    val isDark: Boolean get() = activeDarkTheme
    internal var activeDarkTheme: Boolean = true
}

private val TempleDark = darkColorScheme(
    primary = TempleTokens.blue,
    onPrimary = Color(0xFF101A32),
    primaryContainer = Color(0xFF263B67),
    onPrimaryContainer = Color(0xFFE0E8FF),
    secondary = TempleTokens.straw,
    onSecondary = Color(0xFF28200A),
    secondaryContainer = Color(0xFF3B321B),
    onSecondaryContainer = Color(0xFFFFEFC1),
    tertiary = TempleTokens.violet,
    onTertiary = Color(0xFF24152B),
    background = TempleTokens.ink,
    onBackground = TempleTokens.chalk,
    surface = TempleTokens.graphite,
    onSurface = TempleTokens.chalk,
    surfaceVariant = TempleTokens.steel,
    onSurfaceVariant = Color(0xFFB7C0CA),
    outline = Color(0xFF66717D),
    error = TempleTokens.danger,
    onError = Color(0xFF2A0B06)
)

private val TempleLight = lightColorScheme(
    primary = TempleTokens.lightBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE5FF),
    onPrimaryContainer = Color(0xFF102B61),
    secondary = TempleTokens.lightAction,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF4E7C5),
    onSecondaryContainer = Color(0xFF332300),
    tertiary = Color(0xFF70427F),
    onTertiary = Color.White,
    background = TempleTokens.lightBackground,
    onBackground = TempleTokens.lightText,
    surface = TempleTokens.lightSurface,
    onSurface = TempleTokens.lightText,
    surfaceVariant = TempleTokens.lightPanel,
    onSurfaceVariant = TempleTokens.lightMuted,
    outline = Color(0xFF747C85),
    error = Color(0xFFB9362B),
    onError = Color.White
)

/** Archivo is bundled and decoded at build time, so typography works offline. */
private val Archivo = FontFamily(Font(R.font.archivo_variable))

private val TempleTypography = Typography(
    displayLarge = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-1.2).sp, fontFeatureSettings = "tnum"),
    displayMedium = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.8).sp, fontFeatureSettings = "tnum"),
    displaySmall = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 40.sp, fontFeatureSettings = "tnum"),
    headlineLarge = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.6.sp),
    labelMedium = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.8.sp),
    labelSmall = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.0.sp)
)

private val TempleShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TempleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    TempleTokens.activeDarkTheme = darkTheme
    MaterialTheme(
        colorScheme = if (darkTheme) TempleDark else TempleLight,
        typography = TempleTypography,
        shapes = TempleShapes,
        content = content
    )
}
