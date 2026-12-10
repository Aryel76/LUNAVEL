package com.simohypers.limusic.ui.theme

import androidx.compose.ui.graphics.Color

// ===== Brand =====

/**
 * Seed for the generated schemes (a custom colour the user has not picked yet). Limusic's crimson,
 * the desktop app's `--primary` in its dark palette.
 */
val seed = Color(0xFF534595)

// ===== Limusic palette =====
// Converted from the desktop app's default theme tokens (ui/src/routes/layout.css, oklch with the
// neutral hue 326). The neutrals carry a faint magenta tint; the accent is a crimson.

internal object LimusicDark {
    val background = Color(0xFF111523)
    val foreground = Color(0xFFF3F4F9)
    val card = Color(0xFF20263A)
    val primary = Color(0xFFB6A4F3) // the desktop's sidebar-primary: bright enough for text and icons
    val onPrimary = Color(0xFF17142B)
    val primaryContainer = Color(0xFF534595) // the desktop's --primary, used as a fill
    val onPrimaryContainer = Color(0xFFF3EFFF)
    val secondary = Color(0xFF293047)
    val muted = Color(0xFF30374B)
    val mutedForeground = Color(0xFFB3BED3)
    val ring = Color(0xFF8490AA)
    val border = Color(0x1AFFFFFF)
    val destructive = Color(0xFFFF6467)

    // Surface ramp at the card's hue, darkest to lightest.
    val surfaceLowest = Color(0xFF0C101B)
    val surfaceLow = Color(0xFF171D2D)
    val surface = Color(0xFF1B2334)
    val surfaceHigh = Color(0xFF242D40)
    val surfaceHighest = Color(0xFF303A50)
}

internal object LimusicLight {
    val background = Color(0xFFF4F5FA)
    val foreground = Color(0xFF111523)
    val primary = Color(0xFF5943A3)
    val onPrimary = Color(0xFFF3EFFF)
    val primaryContainer = Color(0xFFE7E0FA)
    val onPrimaryContainer = Color(0xFF534595)
    val secondary = Color(0xFFECEEF5)
    val onSecondary = Color(0xFF202638)
    val muted = Color(0xFFE8EBF3)
    val mutedForeground = Color(0xFF53617B)
    val border = Color(0xFFD4DAE8)
    val ring = Color(0xFFB3BED3)
    val destructive = Color(0xFFE7000B)
}

// ===== Preset palettes =====
// Desktop's preset themes (layout.css), oklch converted to sRGB, translucent borders flattened onto
// the background. One mode each, as its shadcn tokens; [Palette.scheme] maps them onto Material roles.

internal class Palette(
    val background: Long,
    val foreground: Long,
    val card: Long,
    val primary: Long,
    val onPrimary: Long,
    val secondary: Long,
    val onSecondary: Long,
    val muted: Long,
    val mutedForeground: Long,
    val border: Long,
    val ring: Long,
    val destructive: Long,
)

internal val CatppuccinLight =
    Palette(0xFFEFF1F5, 0xFF4C4F69, 0xFFFFFFFF, 0xFF8839EF, 0xFFFFFFFF, 0xFFCCD0DA, 0xFF4C4F69, 0xFFDCE0E8, 0xFF6C6F85, 0xFFBCC0CC, 0xFF8839EF, 0xFFD20F39)
internal val CatppuccinDark =
    Palette(0xFF181825, 0xFFCDD6F4, 0xFF1E1E2E, 0xFFCBA6F7, 0xFF1E1E2E, 0xFF585B70, 0xFFCDD6F4, 0xFF292C3C, 0xFFA6ADC8, 0xFF313244, 0xFFCBA6F7, 0xFFF38BA8)
internal val TokyoNightLight =
    Palette(0xFFF2F4F8, 0xFF343B58, 0xFFE1E2E7, 0xFF3D59A1, 0xFFFFFFFF, 0xFF414868, 0xFFF2F4F8, 0xFFCFC9C2, 0xFF565A6E, 0xFFCFC9C2, 0xFF3D59A1, 0xFFF7768E)
internal val TokyoNightDark =
    Palette(0xFF1A1B26, 0xFFC0CAF5, 0xFF16161E, 0xFF7AA2F7, 0xFF1A1B26, 0xFF24283B, 0xFFC0CAF5, 0xFF292E42, 0xFF565F89, 0xFF292E42, 0xFF7AA2F7, 0xFFF7768E)
internal val CaffeineLight =
    Palette(0xFFF9F9F9, 0xFF202020, 0xFFFCFCFC, 0xFF644A40, 0xFFFFFFFF, 0xFFFFDFB5, 0xFF582D1D, 0xFFEFEFEF, 0xFF646464, 0xFFD8D8D8, 0xFF644A40, 0xFFE54D2E)
internal val CaffeineDark =
    Palette(0xFF111111, 0xFFEEEEEE, 0xFF191919, 0xFFFFE0C2, 0xFF081A1B, 0xFF393028, 0xFFFFE0C2, 0xFF222222, 0xFFB4B4B4, 0xFF201E18, 0xFFFFE0C2, 0xFFE54D2E)
internal val NeonLight =
    Palette(0xFFF8F9FA, 0xFF0C0C1D, 0xFFFFFFFF, 0xFFFF00C8, 0xFFFFFFFF, 0xFFF0F0FF, 0xFF0C0C1D, 0xFFF0F0FF, 0xFF0C0C1D, 0xFFDFE6E9, 0xFFFF00C8, 0xFFFF3D00)
internal val NeonDark =
    Palette(0xFF0C0C1D, 0xFFECEFF4, 0xFF1E1E3F, 0xFFFF00C8, 0xFFFFFFFF, 0xFF1E1E3F, 0xFFECEFF4, 0xFF151530, 0xFF8085A6, 0xFF2E2E5E, 0xFFFF00C8, 0xFFFF3D00)
internal val BreezeLight =
    Palette(0xFFF0F8FF, 0xFF374151, 0xFFFFFFFF, 0xFF22C55E, 0xFFFFFFFF, 0xFFE0F2FE, 0xFF4B5563, 0xFFF3F4F6, 0xFF6B7280, 0xFFE5E7EB, 0xFF22C55E, 0xFFEF4444)

// Dark Breeze keeps light Breeze's muted text and destructive red, as desktop's cascade does.
internal val BreezeDark =
    Palette(0xFF0F172A, 0xFFD1D5DB, 0xFF1E293B, 0xFF34D399, 0xFF0F172A, 0xFF2D3748, 0xFFA1A1AA, 0xFF19212E, 0xFF6B7280, 0xFF4B5563, 0xFF34D399, 0xFFEF4444)

// ponytail: desktop's AMOLED cards are black and set apart by borders. Phone cards have no border,
// so the card takes AMOLED's secondary grey (#171717) instead; the page stays #000000.
internal val AmoledDark =
    Palette(0xFF000000, 0xFFFAFAFA, 0xFF171717, 0xFFFAFAFA, 0xFF0A0A0A, 0xFF171717, 0xFFFAFAFA, 0xFF0F0F0F, 0xFFA1A1A1, 0xFF242424, 0xFF737373, 0xFFFF6467)

/** Desktop's eight accent swatches, mid-tones that read as a fill under white text in both modes. */
val AccentSwatches = listOf("A995E8", "E59CA7", "E7BA82", "8AC7B5", "6CC6D5", "87A7E8", "B6A4F3", "DA9BC9")

/** Material You's seed where there is no wallpaper colour (below Android 12): desktop's purple. */
internal val MaterialYouSeed = Color(0xFF6750A4)

// ===== Semantic colors (not derivable from the color scheme) =====

/** Liked/favorite state (heart buttons, favorite tiles). */
val favoriteColor = Color(0xFFFF2056)

/** Currently playing lyric line: plain white, as on the desktop app. */
val lyricActiveColor = Color(0xFFFFFFFF)

val shimmerBackground = Color(0x7E383737)
val shimmerLine = Color(0xFF4D4848)

// Light-theme counterparts of the shimmer tokens.
val shimmerBackgroundLight = Color(0x7EDCD8D8)
val shimmerLineLight = Color(0xFFCFC8C8)

val overlay = Color(0x32242424)
val blackMoreOverlay = Color(0x8f242424)

// ===== Desktop shell =====
// Spotify-style layering for the desktop window: the window itself takes the extreme, panels
// step one shade back towards the middle so they read as raised. The light panel is not here —
// it comes from colorScheme.surfaceContainer, which already sits at the right distance.

val desktopWindowDark = Color(0xFF000000)
val desktopWindowLight = Color(0xFFFFFFFF)
val desktopPanelDark = Color(0xFF121212)

// ===== Desktop window controls =====
// The macOS traffic lights. Fixed by convention rather than by theme — users read these by
// colour, so they stay the same in light and dark.

val windowCloseButton = Color(0xFFFF605C)
val windowCloseButtonHover = Color(0xFFE54942)
val windowMinimiseButton = Color(0xFFFFBD44)
val windowMinimiseButtonHover = Color(0xFFE5A93D)
val windowMaximiseButton = Color(0xFF00CA4E)
val windowMaximiseButtonHover = Color(0xFF00B344)

// ===== Legacy — do not add new usages =====

/**
 * Old M3 primary (lavender). Kept only for the SettingScreen storage bar,
 * which stays untouched by owner's decision.
 */
@Deprecated("Legacy storage bar color only — use MaterialTheme.colorScheme.primary in new code")
val md_theme_dark_primary = Color(0xFFB2C5FF)


// LUNAVEL 2.0: full-skin palette pairs. Existing themes remain available.
internal val AuroraSkinDark = Palette(0xFF14162A,0xFFF4EFFF,0xFF2C3152,0xFFC4B5FD,0xFF20173C,0xFF394261,0xFFF4EFFF,0xFF282D49,0xFFB8C7E6,0xFF555A83,0xFF9B91CC,0xFFFF829D)
internal val AuroraSkinLight = Palette(0xFFF2EFFB,0xFF27223C,0xFFE4E2FA,0xFF5944A1,0xFFFFFFFF,0xFFD7EAF2,0xFF27223C,0xFFE4E4F5,0xFF535875,0xFFC2C7E0,0xFF6856A8,0xFFB42D52)
internal val PulseSkin = Palette(0xFF090C1C,0xFFF5F2FF,0xFF192039,0xFF72E5F2,0xFF071B22,0xFF41204C,0xFFF5F2FF,0xFF1B1933,0xFFBFB4DA,0xFF733C91,0xFFE28CFA,0xFFFF597F)
internal val CassetteSkin = Palette(0xFF211C19,0xFFF4E5CE,0xFF3E332B,0xFFFFC481,0xFF301C10,0xFF544238,0xFFFFE8C4,0xFF352D27,0xFFC8B49E,0xFF78604D,0xFFE3A165,0xFFFF756F)
internal val VinylSkin = Palette(0xFF171717,0xFFF3E8D9,0xFF292929,0xFFFF8C77,0xFF31100D,0xFF3B2D25,0xFFFFE7CC,0xFF222222,0xFFC9B9AA,0xFF61554B,0xFFE6A260,0xFFFF6E66)
internal val EditorialSkinLight = Palette(0xFFF4EFE7,0xFF25221F,0xFFE9E0D4,0xFF963E2B,0xFFFFFFFF,0xFFE7D8C8,0xFF32251E,0xFFEBE4D9,0xFF625950,0xFFCFC0AD,0xFF966A58,0xFFB52D39)
internal val EditorialSkinDark = Palette(0xFF25221F,0xFFF2E9DC,0xFF39332D,0xFFF0B49A,0xFF302019,0xFF514238,0xFFF2E9DC,0xFF342D27,0xFFCBBDAE,0xFF726357,0xFFBB937C,0xFFFF8A86)
