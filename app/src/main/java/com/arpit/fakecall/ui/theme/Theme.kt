package com.arpit.fakecall.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.arpit.fakecall.model.DialerThemeStyle

data class DialerPalette(
    val background: Color,
    val surfaceCard: Color,
    val searchBar: Color,
    val navBar: Color,
    val activePill: Color,
    val activePillText: Color,
    val keypadPillActive: Color,
    val keypadLabelActive: Color,
    val accent: Color,
    val keypadSheet: Color,
    val keypadButton: Color,
    val callGreen: Color,
    val declineRed: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val chipBorder: Color,
    val divider: Color
)

val PixelSlateBluePalette = DialerPalette(
    background = Color(0xFF111318),
    surfaceCard = Color(0xFF1B1F26),
    searchBar = Color(0xFF232831),
    navBar = Color(0xFF13161C),
    activePill = Color(0xFF2B4162),
    activePillText = Color(0xFFD3E3FD),
    keypadPillActive = Color(0xFF2B4162),
    keypadLabelActive = Color(0xFFA8C7FA),
    accent = Color(0xFFA8C7FA),
    keypadSheet = Color(0xFF20242C),
    keypadButton = Color(0xFF111318),
    callGreen = Color(0xFF34A853),
    declineRed = Color(0xFFD93025),
    textPrimary = Color(0xFFE8EAED),
    textSecondary = Color(0xFF9AA0A6),
    chipBorder = Color(0xFF363C47),
    divider = Color(0xFF262B33)
)

val WarmRosePalette = DialerPalette(
    background = Color(0xFF121011),
    surfaceCard = Color(0xFF1E1B1C),
    searchBar = Color(0xFF262223),
    navBar = Color(0xFF141213),
    activePill = Color(0xFF533638),
    activePillText = Color(0xFFF5F2F3),
    keypadPillActive = Color(0xFFB92828),
    keypadLabelActive = Color(0xFFF87171),
    accent = Color(0xFFF2B8B5),
    keypadSheet = Color(0xFF262628),
    keypadButton = Color(0xFF0E0E0F),
    callGreen = Color(0xFF4CD964),
    declineRed = Color(0xFFE53935),
    textPrimary = Color(0xFFF5F2F3),
    textSecondary = Color(0xFFB5ACAD),
    chipBorder = Color(0xFF3E3839),
    divider = Color(0xFF2B2627)
)

val NaturalSagePalette = DialerPalette(
    background = Color(0xFF111512),
    surfaceCard = Color(0xFF1A201C),
    searchBar = Color(0xFF222924),
    navBar = Color(0xFF121613),
    activePill = Color(0xFF2D4A39),
    activePillText = Color(0xFFD7F2DF),
    keypadPillActive = Color(0xFF2D4A39),
    keypadLabelActive = Color(0xFFA6DAB8),
    accent = Color(0xFFA6DAB8),
    keypadSheet = Color(0xFF1F2621),
    keypadButton = Color(0xFF101411),
    callGreen = Color(0xFF34A853),
    declineRed = Color(0xFFD93025),
    textPrimary = Color(0xFFEDF2EE),
    textSecondary = Color(0xFFA2ADA5),
    chipBorder = Color(0xFF343F37),
    divider = Color(0xFF252D27)
)

val PureAmoledPalette = DialerPalette(
    background = Color(0xFF000000),
    surfaceCard = Color(0xFF121214),
    searchBar = Color(0xFF1A1A1E),
    navBar = Color(0xFF000000),
    activePill = Color(0xFF283548),
    activePillText = Color(0xFFE3ECFA),
    keypadPillActive = Color(0xFF283548),
    keypadLabelActive = Color(0xFFA8C7FA),
    accent = Color(0xFFA8C7FA),
    keypadSheet = Color(0xFF141417),
    keypadButton = Color(0xFF070708),
    callGreen = Color(0xFF34A853),
    declineRed = Color(0xFFD93025),
    textPrimary = Color(0xFFF2F2F4),
    textSecondary = Color(0xFF8E9196),
    chipBorder = Color(0xFF2C2C30),
    divider = Color(0xFF1D1D20)
)

val LocalDialerPalette = staticCompositionLocalOf { PixelSlateBluePalette }

fun paletteFor(style: DialerThemeStyle): DialerPalette = when (style) {
    DialerThemeStyle.GOOGLE_BLUE -> PixelSlateBluePalette
    DialerThemeStyle.WARM_ROSE -> WarmRosePalette
    DialerThemeStyle.SAGE_GREEN -> NaturalSagePalette
    DialerThemeStyle.PURE_AMOLED -> PureAmoledPalette
}

@Composable
fun FakeCallDialerTheme(
    style: DialerThemeStyle = DialerThemeStyle.GOOGLE_BLUE,
    content: @Composable () -> Unit
) {
    val p = paletteFor(style)
    val colorScheme = darkColorScheme(
        primary = p.accent,
        onPrimary = Color(0xFF0A192F),
        secondary = p.activePill,
        onSecondary = p.activePillText,
        background = p.background,
        onBackground = p.textPrimary,
        surface = p.surfaceCard,
        onSurface = p.textPrimary,
        surfaceVariant = p.searchBar,
        onSurfaceVariant = p.textSecondary
    )
    CompositionLocalProvider(LocalDialerPalette provides p) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
