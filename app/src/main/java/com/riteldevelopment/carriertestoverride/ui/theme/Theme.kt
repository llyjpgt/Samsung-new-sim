package com.riteldevelopment.carriertestoverride.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Apple Design Language token system (DESIGN-apple).
 *
 * A gallery-first, low-chrome visual system:
 *  - Single interactive accent: Action Blue (#0066CC), Focus Blue (#0071E3), Sky Link Blue (#2997FF on dark).
 *  - Edge-to-edge alternating tile surfaces: Pure White (#FFFFFF) ↔ Parchment (#F5F5F7) ↔ Near-Black
 *    tiles (#272729 / #2A2A2C / #252527), with True Black (#000000) reserved for the global nav bar.
 *  - Zero decorative gradients and zero card/button drop shadows; depth comes strictly from surface
 *    alternation, 1dp hairlines (#E0E0E0), and translucent sticky bars.
 *  - Weight ladder 300 / 400 / 600 / 700 (weight 500 deliberately absent), 17sp body copy, and
 *    negative letter-spacing at display and body sizes for the tight Apple editorial cadence.
 */

object AppleTokens {
    // Brand & Interactive Accent — single blue accent across the entire app
    val Primary = Color(0xFF0066CC)            // Action Blue
    val PrimaryFocus = Color(0xFF0071E3)       // Focus / Selected Blue
    val PrimaryOnDark = Color(0xFF2997FF)      // Sky Link Blue (dark-tile links & accents)
    val OnPrimary = Color(0xFFFFFFFF)

    // Light Surfaces
    val Canvas = Color(0xFFFFFFFF)             // Pure White
    val CanvasParchment = Color(0xFFF5F5F7)    // Signature Apple Parchment
    val SurfacePearl = Color(0xFFFAFAFC)       // Pearl secondary capsule fill

    // Dark Tile Surfaces (alternating micro-steps + true void black for global nav)
    val SurfaceTile1 = Color(0xFF272729)       // Primary dark tile
    val SurfaceTile2 = Color(0xFF2A2A2C)       // Micro-step lighter dark tile
    val SurfaceTile3 = Color(0xFF252527)       // Micro-step darker dark tile / dark footer
    val SurfaceCardDark = Color(0xFF1C1C1E)    // Elevated utility card on dark canvas
    val SurfaceBlack = Color(0xFF000000)       // Global nav bar / true void
    val SurfaceChipTranslucent = Color(0xFFD2D2D7)

    // Ink & Text Hierarchy
    val Ink = Color(0xFF1D1D1F)                // Primary text on light (near-black, never pure black)
    val BodyOnDark = Color(0xFFFFFFFF)         // Primary text on dark
    val BodyMuted = Color(0xFFCCCCCC)          // Secondary text on dark
    val InkMuted80 = Color(0xFF333333)         // Soft body text on Pearl / Footer
    val InkMuted48 = Color(0xFF6E6E73)         // WCAG-safe secondary muted caption on light (was #7A7A7A; darkened slightly for AA contrast on #F5F5F7)
    val InkMutedFine = Color(0xFF7A7A7A)       // Disabled / legal fine-print on white

    // Hairlines & Borders
    val DividerSoft = Color(0xFFF0F0F0)        // Soft ring on Pearl capsule buttons
    val Hairline = Color(0xFFE0E0E0)           // 1dp hairline on light utility cards & chips
    val HairlineDark = Color(0xFF3A3A3C)       // 1dp hairline on dark cards & chips

    // Semantic Outcome Roles (used strictly for live/partial/error telemetry — never as brand accents)
    val SuccessLight = Color(0xFF1E7E34)       // High-contrast Apple Green on light (>= 4.5:1)
    val SuccessContainerLight = Color(0xFFEAF7EE)
    val OnSuccessContainerLight = Color(0xFF0F3D1A)

    val SuccessDark = Color(0xFF30D158)        // Apple System Green on dark
    val OnSuccessDark = Color(0xFF00210B)
    val SuccessContainerDark = Color(0xFF132E1C)
    val OnSuccessContainerDark = Color(0xFFD1F7DC)

    val WarningLight = Color(0xFF9A4400)       // High-contrast Amber on light
    val WarningContainerLight = Color(0xFFFFF4E5)
    val OnWarningContainerLight = Color(0xFF4A2100)

    val WarningDark = Color(0xFFFF9F0A)        // Apple System Orange/Amber on dark
    val OnWarningDark = Color(0xFF331900)
    val WarningContainerDark = Color(0xFF33240D)
    val OnWarningContainerDark = Color(0xFFFFE4BA)

    val ErrorLight = Color(0xFFC41220)         // High-contrast Apple Red on light
    val ErrorContainerLight = Color(0xFFFFECEE)
    val OnErrorContainerLight = Color(0xFF5A060D)

    val ErrorDark = Color(0xFFFF453A)          // Apple System Red on dark
    val OnErrorDark = Color(0xFF3A0400)
    val ErrorContainerDark = Color(0xFF3A1618)
    val OnErrorContainerDark = Color(0xFFFFD6D3)

    // Shape Radius Grammar (DESIGN-apple `rounded:` scale)
    val RadiusNone = 0.dp
    val RadiusXs = 5.dp
    val RadiusSm = 8.dp
    val RadiusMd = 11.dp
    val RadiusLg = 18.dp
}

/**
 * Extended Apple surface & ink palette available everywhere via [LocalApplePalette].
 *
 * Allows full-bleed section tiles, frosted sticky bars, and utility cards to speak in exact
 * DESIGN-apple tokens while staying dark-mode aware.
 */
@Immutable
data class ApplePalette(
    val isDark: Boolean,
    val primary: Color,
    val primaryFocus: Color,
    val primaryOnDark: Color,
    val onPrimary: Color,
    val globalNavBackground: Color,
    val globalNavContent: Color,
    val subNavBackground: Color,
    val subNavContent: Color,
    val stickyBarBackground: Color,
    val tileLight: Color,
    val tileParchment: Color,
    val tileDark1: Color,
    val tileDark2: Color,
    val tileDark3: Color,
    val cardBackground: Color,
    val cardBackgroundAlt: Color,
    val pearlBackground: Color,
    val pearlRing: Color,
    val pearlInk: Color,
    val darkUtilityBackground: Color,
    val darkUtilityInk: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val onDark: Color,
    val onDarkMuted: Color,
    val hairline: Color,
    val hairlineOnDark: Color,
    val footerBackground: Color,
    val footerInk: Color,
)

private val LightApplePalette = ApplePalette(
    isDark = false,
    primary = AppleTokens.Primary,
    primaryFocus = AppleTokens.PrimaryFocus,
    primaryOnDark = AppleTokens.PrimaryOnDark,
    onPrimary = AppleTokens.OnPrimary,
    globalNavBackground = AppleTokens.SurfaceBlack,
    globalNavContent = AppleTokens.BodyOnDark,
    subNavBackground = AppleTokens.CanvasParchment.copy(alpha = 0.94f),
    subNavContent = AppleTokens.Ink,
    stickyBarBackground = AppleTokens.CanvasParchment.copy(alpha = 0.96f),
    tileLight = AppleTokens.Canvas,
    tileParchment = AppleTokens.CanvasParchment,
    tileDark1 = AppleTokens.SurfaceTile1,
    tileDark2 = AppleTokens.SurfaceTile2,
    tileDark3 = AppleTokens.SurfaceTile3,
    cardBackground = AppleTokens.Canvas,
    cardBackgroundAlt = AppleTokens.CanvasParchment,
    pearlBackground = AppleTokens.SurfacePearl,
    pearlRing = AppleTokens.DividerSoft,
    pearlInk = AppleTokens.InkMuted80,
    darkUtilityBackground = AppleTokens.Ink,
    darkUtilityInk = AppleTokens.BodyOnDark,
    ink = AppleTokens.Ink,
    inkSecondary = AppleTokens.InkMuted80,
    inkMuted = AppleTokens.InkMuted48,
    onDark = AppleTokens.BodyOnDark,
    onDarkMuted = AppleTokens.BodyMuted,
    hairline = AppleTokens.Hairline,
    hairlineOnDark = AppleTokens.HairlineDark,
    footerBackground = AppleTokens.CanvasParchment,
    footerInk = AppleTokens.InkMuted48,
)

private val DarkApplePalette = ApplePalette(
    isDark = true,
    primary = AppleTokens.Primary,
    primaryFocus = AppleTokens.PrimaryFocus,
    primaryOnDark = AppleTokens.PrimaryOnDark,
    onPrimary = AppleTokens.OnPrimary,
    globalNavBackground = AppleTokens.SurfaceBlack,
    globalNavContent = AppleTokens.BodyOnDark,
    subNavBackground = AppleTokens.SurfaceTile3.copy(alpha = 0.94f),
    subNavContent = AppleTokens.BodyOnDark,
    stickyBarBackground = AppleTokens.SurfaceTile3.copy(alpha = 0.96f),
    tileLight = AppleTokens.SurfaceTile1,
    tileParchment = AppleTokens.SurfaceTile3,
    tileDark1 = AppleTokens.SurfaceBlack,
    tileDark2 = AppleTokens.SurfaceTile2,
    tileDark3 = AppleTokens.SurfaceTile3,
    cardBackground = AppleTokens.SurfaceCardDark,
    cardBackgroundAlt = AppleTokens.SurfaceTile2,
    pearlBackground = AppleTokens.SurfaceTile2,
    pearlRing = AppleTokens.HairlineDark,
    pearlInk = AppleTokens.BodyOnDark,
    darkUtilityBackground = AppleTokens.SurfaceTile2,
    darkUtilityInk = AppleTokens.BodyOnDark,
    ink = AppleTokens.BodyOnDark,
    inkSecondary = AppleTokens.BodyMuted,
    inkMuted = AppleTokens.BodyMuted,
    onDark = AppleTokens.BodyOnDark,
    onDarkMuted = AppleTokens.BodyMuted,
    hairline = AppleTokens.HairlineDark,
    hairlineOnDark = AppleTokens.HairlineDark,
    footerBackground = AppleTokens.SurfaceBlack,
    footerInk = AppleTokens.BodyMuted,
)

val LocalApplePalette: ProvidableCompositionLocal<ApplePalette> =
    staticCompositionLocalOf { LightApplePalette }

private val AppleLightColorScheme = lightColorScheme(
    primary = AppleTokens.Primary,
    onPrimary = AppleTokens.OnPrimary,
    primaryContainer = Color(0xFFE5F1FC),
    onPrimaryContainer = Color(0xFF003366),
    secondary = AppleTokens.Primary,
    onSecondary = AppleTokens.OnPrimary,
    secondaryContainer = Color(0xFFE8EEF5),
    onSecondaryContainer = AppleTokens.Ink,
    tertiary = AppleTokens.WarningLight,
    onTertiary = Color.White,
    tertiaryContainer = AppleTokens.WarningContainerLight,
    onTertiaryContainer = AppleTokens.OnWarningContainerLight,
    error = AppleTokens.ErrorLight,
    onError = Color.White,
    errorContainer = AppleTokens.ErrorContainerLight,
    onErrorContainer = AppleTokens.OnErrorContainerLight,
    background = AppleTokens.CanvasParchment,
    onBackground = AppleTokens.Ink,
    surface = AppleTokens.Canvas,
    onSurface = AppleTokens.Ink,
    surfaceVariant = AppleTokens.CanvasParchment,
    onSurfaceVariant = AppleTokens.InkMuted48,
    outline = AppleTokens.InkMuted48,
    outlineVariant = AppleTokens.Hairline,
    surfaceContainerLowest = AppleTokens.Canvas,
    surfaceContainerLow = AppleTokens.Canvas,
    surfaceContainer = AppleTokens.CanvasParchment,
    surfaceContainerHigh = AppleTokens.SurfacePearl,
    surfaceContainerHighest = AppleTokens.DividerSoft,
    surfaceBright = AppleTokens.Canvas,
    surfaceDim = AppleTokens.CanvasParchment,
)

private val AppleDarkColorScheme = darkColorScheme(
    primary = AppleTokens.PrimaryOnDark,
    onPrimary = Color(0xFF001E3C),
    primaryContainer = Color(0xFF003A70),
    onPrimaryContainer = Color(0xFFD6EAFF),
    secondary = AppleTokens.PrimaryOnDark,
    onSecondary = Color(0xFF001E3C),
    secondaryContainer = AppleTokens.SurfaceTile2,
    onSecondaryContainer = AppleTokens.BodyOnDark,
    tertiary = AppleTokens.WarningDark,
    onTertiary = AppleTokens.OnWarningDark,
    tertiaryContainer = AppleTokens.WarningContainerDark,
    onTertiaryContainer = AppleTokens.OnWarningContainerDark,
    error = AppleTokens.ErrorDark,
    onError = AppleTokens.OnErrorDark,
    errorContainer = AppleTokens.ErrorContainerDark,
    onErrorContainer = AppleTokens.OnErrorContainerDark,
    background = AppleTokens.SurfaceTile1,
    onBackground = AppleTokens.BodyOnDark,
    surface = AppleTokens.SurfaceTile1,
    onSurface = AppleTokens.BodyOnDark,
    surfaceVariant = AppleTokens.SurfaceTile2,
    onSurfaceVariant = AppleTokens.BodyMuted,
    outline = AppleTokens.BodyMuted,
    outlineVariant = AppleTokens.HairlineDark,
    surfaceContainerLowest = AppleTokens.SurfaceBlack,
    surfaceContainerLow = AppleTokens.SurfaceCardDark,
    surfaceContainer = AppleTokens.SurfaceTile1,
    surfaceContainerHigh = AppleTokens.SurfaceTile2,
    surfaceContainerHighest = AppleTokens.SurfaceTile3,
    surfaceBright = AppleTokens.SurfaceTile2,
    surfaceDim = AppleTokens.SurfaceBlack,
)

/**
 * Semantic outcome roles outside Material's standard slots.
 */
@Immutable
data class OverrideColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    /** Accent edge for caution callouts. */
    val hazardStripe: Color,
)

private val LightOverrideColors = OverrideColors(
    success = AppleTokens.SuccessLight,
    onSuccess = Color.White,
    successContainer = AppleTokens.SuccessContainerLight,
    onSuccessContainer = AppleTokens.OnSuccessContainerLight,
    hazardStripe = AppleTokens.WarningLight,
)

private val DarkOverrideColors = OverrideColors(
    success = AppleTokens.SuccessDark,
    onSuccess = AppleTokens.OnSuccessDark,
    successContainer = AppleTokens.SuccessContainerDark,
    onSuccessContainer = AppleTokens.OnSuccessContainerDark,
    hazardStripe = AppleTokens.WarningDark,
)

val LocalOverrideColors: ProvidableCompositionLocal<OverrideColors> =
    staticCompositionLocalOf { LightOverrideColors }

/*
 * Apple SF Pro typographic rhythm.
 *
 * Weight ladder strictly 300 / 400 / 600 / 700 (weight 500 deliberately absent).
 * Body copy runs at 17sp / 1.47 line-height / -0.37sp tracking; display headlines sit at
 * SemiBold (600) with tight negative letter-spacing.
 */
internal val OverrideTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.28).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.37).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.19.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.34).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.30).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.26).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.23.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.37).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.24).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.37).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.22).sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.16).sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.22).sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = (-0.12).sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = (-0.12).sp,
    ),
)

/**
 * DESIGN-apple border-radius ladder:
 *  - extraSmall: 5dp (`rounded.xs`)
 *  - small: 8dp (`rounded.sm` — dark utility buttons, inline icons)
 *  - medium: 11dp (`rounded.md` — Pearl capsules)
 *  - large: 18dp (`rounded.lg` — utility cards, configurator cards, modals)
 *  - extraLarge: 18dp (modals stay crisp at 18dp; full pills use CircleShape explicitly)
 */
private val AppleShapes = Shapes(
    extraSmall = RoundedCornerShape(AppleTokens.RadiusXs),
    small = RoundedCornerShape(AppleTokens.RadiusSm),
    medium = RoundedCornerShape(AppleTokens.RadiusMd),
    large = RoundedCornerShape(AppleTokens.RadiusLg),
    extraLarge = RoundedCornerShape(AppleTokens.RadiusLg),
)

/**
 * Lining, fixed-width digits so MCC/MNC codes align digit by digit without dropping to monospace.
 */
val TabularFigures: TextStyle = TextStyle(
    fontFeatureSettings = "tnum, lnum",
    letterSpacing = 0.sp,
)

@Composable
fun CarrierOverrideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    /** Kept for call-site & test compatibility; DESIGN-apple enforces Action Blue (#0066CC) as the single accent. */
    @Suppress("UNUSED_PARAMETER")
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AppleDarkColorScheme else AppleLightColorScheme
    val applePalette = if (darkTheme) DarkApplePalette else LightApplePalette
    val overrideColors = if (darkTheme) DarkOverrideColors else LightOverrideColors

    CompositionLocalProvider(
        LocalApplePalette provides applePalette,
        LocalOverrideColors provides overrideColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = AppleShapes,
            typography = OverrideTypography,
            content = content,
        )
    }
}
