package dev.firetvlite.iptv.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Colour tokens. Only a dark palette exists: a TV is watched in a dim room. */
@Immutable
class FireLiteColors(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val rail: Color,
    /** Panel drawn over live video; opaque enough that secondary text stays readable on a white picture. */
    val scrim: Color,
    val accent: Color,
    val onAccent: Color,
    val focusRing: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    /** On air right now: the live icon and the "now" line of the guide. */
    val live: Color,
    /** Something is broken or gone, e.g. a dead channel. */
    val danger: Color,
    /** A failed refresh, import or update. */
    val warning: Color,
    /** IMDb's own yellow, for trusted ratings. */
    val rating: Color,
    /** Empty part of a progress bar, and the part that is already recorded. */
    val track: Color,
    val trackFilled: Color,
)

/** Text styles, sized for the 960 dp reference canvas (see [ReferenceDensity]). */
@Immutable
class FireLiteTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
)

@Immutable
class FireLiteShapes(
    val small: RoundedCornerShape,
    val medium: RoundedCornerShape,
    val large: RoundedCornerShape,
    /** Fully rounded ends: pills, chips and bars. */
    val pill: RoundedCornerShape,
)

/** Durations shared by every animation, so the whole app moves at one pace. */
object FireLiteMotion {
    /** Focus and colour changes. */
    const val QUICK_MS = 150
    /** Panels, banners and screens appearing or leaving. */
    const val STANDARD_MS = 200
    const val RISE_DP = 8
}

private val DarkColors = FireLiteColors(
    background = Color(0xFF0B0F14),
    surface = Color(0xFF121922),
    surfaceHigh = Color(0xFF1A2430),
    rail = Color(0xFF0E141B),
    scrim = Color(0xE60C1219),
    accent = Color(0xFF4FC3F7),
    onAccent = Color(0xFF06222E),
    focusRing = Color(0xF2FFFFFF),
    textPrimary = Color(0xFFF2F5F8),
    textSecondary = Color(0xFF9AA7B4),
    live = Color(0xFFFF4D4D),
    danger = Color(0xFFFF7A7A),
    warning = Color(0xFFFFB74D),
    rating = Color(0xFFF5C518),
    track = Color(0x33FFFFFF),
    trackFilled = Color(0x99FFFFFF),
)

private val DefaultTypography = FireLiteTypography(
    display = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp,
        color = DarkColors.textPrimary,
    ),
    headline = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = DarkColors.textPrimary,
    ),
    title = TextStyle(
        fontSize = 16.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Medium,
        color = DarkColors.textPrimary,
    ),
    body = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = DarkColors.textSecondary,
    ),
    label = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
        color = DarkColors.textSecondary,
    ),
)

private val DefaultShapes = FireLiteShapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    pill = RoundedCornerShape(percent = 50),
)

private val LocalColors = staticCompositionLocalOf { DarkColors }
private val LocalTypography = staticCompositionLocalOf { DefaultTypography }
private val LocalShapes = staticCompositionLocalOf { DefaultShapes }

/** Accessor for the current theme tokens, e.g. `FireLiteTheme.colors.accent`. */
object FireLiteTheme {
    val colors: FireLiteColors
        @Composable @ReadOnlyComposable get() = LocalColors.current

    val typography: FireLiteTypography
        @Composable @ReadOnlyComposable get() = LocalTypography.current

    val shapes: FireLiteShapes
        @Composable @ReadOnlyComposable get() = LocalShapes.current
}

@Composable
fun FireLiteTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalColors provides DarkColors,
        LocalTypography provides DefaultTypography,
        LocalShapes provides DefaultShapes,
        content = content,
    )
}
