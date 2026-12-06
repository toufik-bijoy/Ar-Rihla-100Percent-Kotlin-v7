package com.arrihla.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = emptyList()
)

val HindSiliguriFont = GoogleFont("Hind Siliguri")

val HindSiliguriFamily = FontFamily(
    Font(googleFont = HindSiliguriFont, fontProvider = fontProvider, weight = FontWeight.Light),
    Font(googleFont = HindSiliguriFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = HindSiliguriFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = HindSiliguriFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = HindSiliguriFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp),
    headlineMedium = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Normal, fontSize = 13.5.sp),
    labelMedium = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp)
)

fun styledBnText(text: String): AnnotatedString = buildAnnotatedString {
    val sb = StringBuilder()
    var inNum = false
    for (ch in text) {
        val isDigit = (ch in '০'..'৯') || (ch in '0'..'9')
        if (isDigit != inNum) {
            if (sb.isNotEmpty()) {
                if (inNum) {
                    withStyle(SpanStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Light)) {
                        append(sb.toString())
                    }
                } else {
                    append(sb.toString())
                }
                sb.clear()
            }
            inNum = isDigit
        }
        sb.append(ch)
    }
    if (sb.isNotEmpty()) {
        if (inNum) {
            withStyle(SpanStyle(fontFamily = HindSiliguriFamily, fontWeight = FontWeight.Light)) {
                append(sb.toString())
            }
        } else {
            append(sb.toString())
        }
    }
}

data class AccentTheme(
    val name: String,
    val primaryLight: Color,
    val oliveLight: Color,
    val primaryDark: Color,
    val oliveDark: Color
)

val ACCENT_THEMES = listOf(
    AccentTheme("টিল-অলিভ", Color(0xFF175C4E), Color(0xFF3E6B48), Color(0xFF34B393), Color(0xFF68A36D)),
    AccentTheme("অলিভ গ্রিন", Color(0xFF3F6212), Color(0xFF4D7C0F), Color(0xFF84CC16), Color(0xFFA3E635)),
    AccentTheme("ওশান টিল", Color(0xFF0F766E), Color(0xFF115E59), Color(0xFF2DD4BF), Color(0xFF5EEAD4)),
    AccentTheme("রয়্যাল নীল", Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFF93C5FD)),
    AccentTheme("অ্যাম্বার গোল্ড", Color(0xFFB45309), Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFFCD34D)),
    AccentTheme("রোজ প্লাম", Color(0xFFBE185D), Color(0xFF9D174D), Color(0xFFF472B6), Color(0xFFF9A8D4))
)

@Composable
fun ArRihlaTheme(
    themeMode: String,
    accentIndex: Int,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val accent = ACCENT_THEMES.getOrElse(accentIndex) { ACCENT_THEMES[0] }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent.primaryDark,
            secondary = accent.oliveDark,
            background = Color(0xFF0B1714),
            surface = Color(0xFF162520),
            onPrimary = Color.White,
            onBackground = Color(0xFFECF5F1),
            onSurface = Color(0xFFECF5F1)
        )
    } else {
        lightColorScheme(
            primary = accent.primaryLight,
            secondary = accent.oliveLight,
            background = Color(0xFFE7EFE9),
            surface = Color(0xFFFFFFFF),
            onPrimary = Color.White,
            onBackground = Color(0xFF13241F),
            onSurface = Color(0xFF13241F)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
