package com.duuberian.elspeedreader.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

// Colors matching the website
val BgColor = Color(0xFF0A0A0A)
val TextColor = Color(0xFFF5F5F5)
val TextMuted = Color(0xFF555555)
val TextSecondary = Color(0xFF888888)
val UiBorder = Color(0xFF1A1A1A)
val HighlightRed = Color(0xFFFF3333)
val HighlightBlue = Color(0xFF3B82F6)
val HighlightGreen = Color(0xFF22C55E)
val HighlightAmber = Color(0xFFF59E0B)
val HighlightPurple = Color(0xFFA855F7)

val AccentColors = listOf(HighlightRed, HighlightBlue, HighlightGreen, HighlightAmber, HighlightPurple)

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = com.duuberian.elspeedreader.R.array.com_google_android_gms_fonts_certs
)

val JetBrainsMonoFont = FontFamily(
    Font(
        googleFont = GoogleFont("JetBrains Mono"),
        fontProvider = provider,
        weight = FontWeight.Normal,
    ),
    Font(
        googleFont = GoogleFont("JetBrains Mono"),
        fontProvider = provider,
        weight = FontWeight.Bold,
    ),
)

val ELTypography = Typography(
    displayLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
    ),
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
    ),
    labelLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
    ),
    labelSmall = androidx.compose.ui.text.TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
    ),
)

private val DarkColorScheme = darkColorScheme(
    background = BgColor,
    surface = BgColor,
    onBackground = TextColor,
    onSurface = TextColor,
    primary = TextColor,
    onPrimary = BgColor,
    secondary = TextSecondary,
    outline = UiBorder,
)

@Composable
fun ELSpeedReaderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = ELTypography,
        content = content,
    )
}
