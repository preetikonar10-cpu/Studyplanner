package com.example.studyplanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgBlack = Color(0xFF11100E)
val SurfaceDark = Color(0xFF1C1A17)
val BorderGrey = Color(0xFF423E38)
val DividerGrey = Color(0xFF2C2925)

val AccentOrange = Color(0xFFFF7A00)
val CountdownCardBg = Color(0xFF5A2A00)
val SelectedChipBg = Color(0xFF2B1400)

val CompletedGreen = Color(0xFF1ED760)
val TextWhite = Color(0xFFFFFFFF)
val TextMuted = Color(0xFF8E8E93)
val TextSubtle = Color(0xFF636366)

private val DarkColorScheme = darkColorScheme(
    primary = AccentOrange,
    onPrimary = TextWhite,
    background = BgBlack,
    onBackground = TextWhite,
    surface = SurfaceDark,
    onSurface = TextWhite,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextMuted,
    outline = BorderGrey
)

@Composable
fun StudyPlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
