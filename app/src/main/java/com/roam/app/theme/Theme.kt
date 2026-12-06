package com.roam.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Paper = Color(0xFFF5EFE3)
val PaperDark = Color(0xFFEDE4D3)
val WarmGray = Color(0xFFE4DDD0)
val Charcoal = Color(0xFF2B2A28)
val Muted = Color(0xFF7D776D)
val Line = Color(0xFFD8CFBF)
val Olive = Color(0xFF6B7148)
val OliveLight = Color(0xFFDDE0C8)
val Terracotta = Color(0xFFC0603F)
val TerracottaLight = Color(0xFFF2D9CC)

val Serif = FontFamily.Serif
val Hand = FontFamily.Cursive

private val colors = lightColorScheme(
    primary = Olive,
    onPrimary = Paper,
    primaryContainer = OliveLight,
    onPrimaryContainer = Charcoal,
    secondary = Terracotta,
    onSecondary = Paper,
    secondaryContainer = TerracottaLight,
    onSecondaryContainer = Charcoal,
    background = Paper,
    onBackground = Charcoal,
    surface = Paper,
    onSurface = Charcoal,
    surfaceVariant = PaperDark,
    onSurfaceVariant = Muted,
    surfaceContainer = PaperDark,
    surfaceContainerHigh = PaperDark,
    surfaceContainerHighest = WarmGray,
    surfaceContainerLow = Paper,
    outline = Line,
    outlineVariant = Line,
    error = Color(0xFFB3261E)
)

private val typography = Typography(
    displayLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 46.sp, lineHeight = 50.sp),
    displayMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 40.sp),
    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp)
)

// Style for small "handwritten" notes
val HandStyle = TextStyle(fontFamily = Hand, fontSize = 19.sp, lineHeight = 24.sp, color = Muted)
val ItalicSerif = TextStyle(fontFamily = Serif, fontStyle = FontStyle.Italic, fontSize = 16.sp, color = Muted)

@Composable
fun RoamTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
