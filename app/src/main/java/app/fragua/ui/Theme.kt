package app.fragua.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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
import app.fragua.R

// Barlow (texto) y Barlow Condensed (números y títulos): rotulación industrial. Licencia OFL.
val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold),
)

val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_bold, FontWeight.Bold),
    Font(R.font.barlow_condensed_extrabold, FontWeight.ExtraBold),
)

/** Noche de fragua: acero azulado, ceniza como texto y brasa como único acento. */
private val IronDark = darkColorScheme(
    primary = Color(0xFFFF6B2C),
    onPrimary = Color(0xFF2A0F00),
    primaryContainer = Color(0xFF5A2410),
    onPrimaryContainer = Color(0xFFFFD9C7),
    inversePrimary = Color(0xFFC93C0A),
    secondary = Color(0xFFF2B84B),
    onSecondary = Color(0xFF2B1F00),
    secondaryContainer = Color(0xFF4A3A12),
    onSecondaryContainer = Color(0xFFFFE7AE),
    tertiary = Color(0xFF7FB2FF),
    onTertiary = Color(0xFF00203F),
    tertiaryContainer = Color(0xFF1F3A5F),
    onTertiaryContainer = Color(0xFFD2E4FF),
    background = Color(0xFF121821),
    onBackground = Color(0xFFE9E6DF),
    surface = Color(0xFF121821),
    onSurface = Color(0xFFE9E6DF),
    surfaceVariant = Color(0xFF1B2430),
    onSurfaceVariant = Color(0xFF9AA6B5),
    surfaceTint = Color(0xFFFF6B2C),
    inverseSurface = Color(0xFFE9E6DF),
    inverseOnSurface = Color(0xFF1B2430),
    error = Color(0xFFFF7B72),
    onError = Color(0xFF2B0300),
    errorContainer = Color(0xFF5A1814),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF566377),
    outlineVariant = Color(0xFF2B3646),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF273245),
    surfaceDim = Color(0xFF0E131B),
    surfaceContainerLowest = Color(0xFF0E131B),
    surfaceContainerLow = Color(0xFF151D28),
    surfaceContainer = Color(0xFF1B2430),
    surfaceContainerHigh = Color(0xFF222D3B),
    surfaceContainerHighest = Color(0xFF2A3647),
)

/** Día de ceniza: piedra clara, hierro como texto y brasa oscura como acento. */
private val AshLight = lightColorScheme(
    primary = Color(0xFFC93C0A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDACB),
    onPrimaryContainer = Color(0xFF3A1100),
    inversePrimary = Color(0xFFFF9A6B),
    secondary = Color(0xFF7A5200),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE2A8),
    onSecondaryContainer = Color(0xFF2B1D00),
    tertiary = Color(0xFF1F5FBF),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD6E4FF),
    onTertiaryContainer = Color(0xFF001B3E),
    background = Color(0xFFE9E7E2),
    onBackground = Color(0xFF161B22),
    surface = Color(0xFFE9E7E2),
    onSurface = Color(0xFF161B22),
    surfaceVariant = Color(0xFFF7F6F2),
    onSurfaceVariant = Color(0xFF4F5B6B),
    surfaceTint = Color(0xFFC93C0A),
    inverseSurface = Color(0xFF1B2430),
    inverseOnSurface = Color(0xFFE9E6DF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF7A8696),
    outlineVariant = Color(0xFFC9CCD2),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF1EFEA),
    surfaceDim = Color(0xFFDAD8D3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1EFEA),
    surfaceContainer = Color(0xFFEDEBE6),
    surfaceContainerHigh = Color(0xFFE7E5E0),
    surfaceContainerHighest = Color(0xFFE1DFDA),
)

private val FraguaTypography = Typography(
    displayLarge = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.ExtraBold, fontSize = 76.sp, lineHeight = 78.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.ExtraBold, fontSize = 56.sp, lineHeight = 58.sp),
    displaySmall = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.ExtraBold, fontSize = 44.sp, lineHeight = 46.sp),
    headlineLarge = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Barlow, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)

private val FraguaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FraguaTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) IronDark else AshLight,
        typography = FraguaTypography,
        shapes = FraguaShapes,
        content = content,
    )
}
