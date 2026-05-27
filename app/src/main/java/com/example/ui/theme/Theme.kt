package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class VeloraTheme(val displayName: String, val primaryColorPreview: Color, val isDarkOnly: Boolean = false) {
    LAVENDER_DREAM("Lavender Dream", Color(0xFF8B5FBF)),
    SAKURA_PINK("Sakura Pink", Color(0xFFE07A8A)),
    MINT_GREEN("Mint Green", Color(0xFF4E9E87)),
    OCEAN_BLUE("Ocean Blue", Color(0xFF4F86C6)),
    PEACH_CREAM("Peach Cream", Color(0xFFE58F65)),
    ARCTIC_WHITE("Arctic White", Color(0xFF5D6D7E)),
    SUNSET_ORANGE("Sunset Orange", Color(0xFFE65F2B)),
    AMOLED_BLACK("AMOLED Dark", Color(0xFFBB86FC), isDarkOnly = true)
}

private val LavenderLight = lightColorScheme(
    primary = LavenderPrimaryLight,
    onPrimary = Color.White,
    secondary = LavenderSecondaryLight,
    onSecondary = Color(0xFF321A53),
    tertiary = LavenderTertiaryLight,
    background = LavenderBackgroundLight,
    surface = LavenderSurfaceLight,
    onBackground = Color(0xFF140F21),
    onSurface = Color(0xFF140F21)
)

private val LavenderDark = darkColorScheme(
    primary = LavenderPrimaryDark,
    onPrimary = Color(0xFF321A53),
    secondary = LavenderSecondaryDark,
    onSecondary = Color.White,
    background = LavenderBackgroundDark,
    surface = LavenderSurfaceDark,
    onBackground = Color(0xFFF9F7FC),
    onSurface = Color(0xFFF9F7FC)
)

private val SakuraLight = lightColorScheme(
    primary = SakuraPrimaryLight,
    onPrimary = Color.White,
    secondary = SakuraSecondaryLight,
    onSecondary = Color(0xFF54121B),
    background = SakuraBackgroundLight,
    surface = SakuraSurfaceLight,
    onBackground = Color(0xFF221113),
    onSurface = Color(0xFF221113)
)

private val SakuraDark = darkColorScheme(
    primary = SakuraPrimaryDark,
    onPrimary = Color(0xFF54121B),
    secondary = SakuraSecondaryDark,
    onSecondary = Color.White,
    background = SakuraBackgroundDark,
    surface = SakuraSurfaceDark,
    onBackground = Color(0xFFFFF5F6),
    onSurface = Color(0xFFFFF5F6)
)

private val MintLight = lightColorScheme(
    primary = MintPrimaryLight,
    onPrimary = Color.White,
    secondary = MintSecondaryLight,
    onSecondary = Color(0xFF0F1B17),
    background = MintBackgroundLight,
    surface = MintSurfaceLight,
    onBackground = Color(0xFF0F1B17),
    onSurface = Color(0xFF0F1B17)
)

private val MintDark = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = Color(0xFF0F1B17),
    secondary = MintSecondaryDark,
    onSecondary = Color.White,
    background = MintBackgroundDark,
    surface = MintSurfaceDark,
    onBackground = Color(0xFFF4FAF7),
    onSurface = Color(0xFFF4FAF7)
)

private val OceanLight = lightColorScheme(
    primary = OceanPrimaryLight,
    onPrimary = Color.White,
    secondary = OceanSecondaryLight,
    onSecondary = Color(0xFF0D141C),
    background = OceanBackgroundLight,
    surface = OceanSurfaceLight,
    onBackground = Color(0xFF0D141C),
    onSurface = Color(0xFF0D141C)
)

private val OceanDark = darkColorScheme(
    primary = OceanPrimaryDark,
    onPrimary = Color(0xFF0D141C),
    secondary = OceanSecondaryDark,
    onSecondary = Color.White,
    background = OceanBackgroundDark,
    surface = OceanSurfaceDark,
    onBackground = Color(0xFFF5FAFF),
    onSurface = Color(0xFFF5FAFF)
)

private val PeachLight = lightColorScheme(
    primary = PeachPrimaryLight,
    onPrimary = Color.White,
    secondary = PeachSecondaryLight,
    onSecondary = Color(0xFF1C130E),
    background = PeachBackgroundLight,
    surface = PeachSurfaceLight,
    onBackground = Color(0xFF1C130E),
    onSurface = Color(0xFF1C130E)
)

private val PeachDark = darkColorScheme(
    primary = PeachPrimaryDark,
    onPrimary = Color(0xFF1C130E),
    secondary = PeachSecondaryDark,
    onSecondary = Color.White,
    background = PeachBackgroundDark,
    surface = PeachSurfaceDark,
    onBackground = Color(0xFFFAEDE3),
    onSurface = Color(0xFFFAEDE3)
)

private val ArcticLight = lightColorScheme(
    primary = ArcticPrimaryLight,
    onPrimary = Color.White,
    secondary = ArcticSecondaryLight,
    onSecondary = Color(0xFF1C2833),
    background = ArcticBackgroundLight,
    surface = ArcticSurfaceLight,
    onBackground = Color(0xFF1C2833),
    onSurface = Color(0xFF1C2833)
)

private val ArcticDark = darkColorScheme(
    primary = ArcticPrimaryDark,
    onPrimary = Color(0xFF1C2833),
    secondary = ArcticSecondaryDark,
    onSecondary = Color.White,
    background = ArcticBackgroundDark,
    surface = ArcticSurfaceDark,
    onBackground = Color(0xFFF4F6F7),
    onSurface = Color(0xFFF4F6F7)
)

private val SunsetLight = lightColorScheme(
    primary = SunsetPrimaryLight,
    onPrimary = Color.White,
    secondary = SunsetSecondaryLight,
    onSecondary = Color(0xFF1F0D06),
    background = SunsetBackgroundLight,
    surface = SunsetSurfaceLight,
    onBackground = Color(0xFF1F0D06),
    onSurface = Color(0xFF1F0D06)
)

private val SunsetDark = darkColorScheme(
    primary = SunsetPrimaryDark,
    onPrimary = Color(0xFF1F0D06),
    secondary = SunsetSecondaryDark,
    onSecondary = Color.White,
    background = SunsetBackgroundDark,
    surface = SunsetSurfaceDark,
    onBackground = Color(0xFFFFF8F7),
    onSurface = Color(0xFFFFF8F7)
)

private val AmoledDarkScheme = darkColorScheme(
    primary = AmoledPrimary,
    onPrimary = Color.Black,
    secondary = AmoledSecondary,
    onSecondary = Color.Black,
    background = AmoledBackground,
    surface = AmoledSurface,
    onBackground = AmoledText,
    onSurface = AmoledText
)

@Composable
fun VeloraTasksTheme(
    selectedTheme: VeloraTheme = VeloraTheme.LAVENDER_DREAM,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when (selectedTheme) {
        VeloraTheme.LAVENDER_DREAM -> if (darkTheme) LavenderDark else LavenderLight
        VeloraTheme.SAKURA_PINK -> if (darkTheme) SakuraDark else SakuraLight
        VeloraTheme.MINT_GREEN -> if (darkTheme) MintDark else MintLight
        VeloraTheme.OCEAN_BLUE -> if (darkTheme) OceanDark else OceanLight
        VeloraTheme.PEACH_CREAM -> if (darkTheme) PeachDark else PeachLight
        VeloraTheme.ARCTIC_WHITE -> if (darkTheme) ArcticDark else ArcticLight
        VeloraTheme.SUNSET_ORANGE -> if (darkTheme) SunsetDark else SunsetLight
        VeloraTheme.AMOLED_BLACK -> AmoledDarkScheme
    }

    // Apply the standard baseline typography
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
