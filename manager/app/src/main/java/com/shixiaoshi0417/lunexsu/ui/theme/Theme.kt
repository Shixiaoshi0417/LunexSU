package com.shixiaoshi0417.lunexsu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.materialkolor.dynamiccolor.ColorSpec
import com.shixiaoshi0417.lunexsu.data.repository.SettingsRepository
import com.shixiaoshi0417.lunexsu.data.repository.SettingsRepositoryImpl
import com.shixiaoshi0417.lunexsu.ui.LocalUiMode
import com.shixiaoshi0417.lunexsu.ui.UiMode
import com.shixiaoshi0417.lunexsu.ui.theme.pack.FinaTheme
import com.shixiaoshi0417.lunexsu.ui.theme.pack.LocalFinaThemeUi

enum class ColorMode(val value: Int) {
    SYSTEM(0),
    LIGHT(1),
    DARK(2),
    MONET_SYSTEM(3),
    MONET_LIGHT(4),
    MONET_DARK(5),

    /** Legacy value: AMOLED is now a separate switch, see [ThemePreferenceMigration]. */
    DARK_AMOLED(6);

    companion object {
        fun fromValue(value: Int) = entries.find { it.value == value } ?: SYSTEM
    }

    val isSystem: Boolean get() = value == 0 || value == 3
    val isDark: Boolean get() = value == 2 || value == 5 || value == 6
    val isAmoled: Boolean get() = value == 6
    val isMonet: Boolean get() = value >= 3

    /** The light/dark/system choice without the MIUIX Monet flag: 0 system, 1 light, 2 dark. */
    val baseIndex: Int
        get() = when (this) {
            SYSTEM, MONET_SYSTEM -> 0
            LIGHT, MONET_LIGHT -> 1
            DARK, MONET_DARK, DARK_AMOLED -> 2
        }

    fun toNonMonetMode(): Int = when (this) {
        MONET_SYSTEM -> 0
        MONET_LIGHT -> 1
        MONET_DARK, DARK_AMOLED -> 2
        else -> value
    }

    fun toMonetMode(): Int = when (this) {
        SYSTEM -> 3
        LIGHT -> 4
        DARK -> 5
        else -> value
    }
}

enum class PaletteStyle {
    TonalSpot,
    Neutral,
    Vibrant,
    Expressive,
    Rainbow,
    FruitSalad,
    Monochrome,
    Fidelity,
    Content,
    Cmf,
}

/** The contrast level of the generated scheme, persisted by name. */
enum class ColorContrast(val level: Double) {
    STANDARD(0.0),
    MEDIUM(0.5),
    HIGH(1.0);

    companion object {
        fun fromName(name: String?): ColorContrast = entries.firstOrNull { it.name == name } ?: STANDARD
    }
}

/**
 * How the color scheme is produced, persisted as `color_generation_mode` (FinaSU protocol values).
 *
 * [CLASSIC] keeps the palette a theme pack was designed with: the system Monet scheme unchanged,
 * FolkPatch's fixed table for a catalog seed, and no contrast boost. It is what an imported pack
 * gets unless it says otherwise, so a pack cannot be pushed into a high-contrast regeneration it
 * was never designed for. [CUSTOM] (the default) regenerates the scheme with the chosen palette
 * style, spec and contrast; changing any of those switches back to it.
 */
object ColorGenerationMode {
    const val CLASSIC = "classic"
    const val CUSTOM = "custom"

    fun fromValue(value: String?): String = if (value == CLASSIC) CLASSIC else CUSTOM

    /** Contrast only applies to schemes the user regenerates; a classic scheme keeps its own. */
    fun contrastLevel(mode: String, requested: Double): Double = if (mode == CUSTOM) requested else 0.0
}

/** The seed used when Monet is off and no key color was picked. */
val DefaultKeyColor = Color(0xFF6750A4)

data class AppSettings(
    val colorMode: ColorMode,
    val keyColor: Int,
    val paletteStyle: PaletteStyle,
    val colorSpec: ColorSpec.SpecVersion,
    /** Material: seed the palette from the system wallpaper colors instead of [keyColor]. */
    val useDynamicColor: Boolean = keyColor == 0,
    /** Pure black surfaces, applied whenever the effective theme is dark. */
    val amoled: Boolean = colorMode.isAmoled,
    val contrast: ColorContrast = ColorContrast.STANDARD,
    val colorGenerationMode: String = ColorGenerationMode.CUSTOM,
)

val PaletteStyle.supportsSpec2025: Boolean
    get() = this == PaletteStyle.TonalSpot ||
            this == PaletteStyle.Neutral ||
            this == PaletteStyle.Vibrant ||
            this == PaletteStyle.Expressive

fun ColorSpec.SpecVersion.effectiveFor(style: PaletteStyle): ColorSpec.SpecVersion =
    when {
        style == PaletteStyle.Cmf -> ColorSpec.SpecVersion.SPEC_2026
        this == ColorSpec.SpecVersion.SPEC_2026 -> ColorSpec.SpecVersion.SPEC_2021
        this == ColorSpec.SpecVersion.SPEC_2025 && !style.supportsSpec2025 -> ColorSpec.SpecVersion.SPEC_2021
        else -> this
    }

object ThemePreferenceMigration {
    /**
     * Older builds stored AMOLED as its own color mode (dark only). It is now a switch on top of any
     * dark theme, so the legacy mode splits into plain dark plus the switch.
     */
    fun splitAmoled(themeMode: Int, amoled: Boolean): Pair<Int, Boolean> =
        if (themeMode == ColorMode.DARK_AMOLED.value) ColorMode.DARK.value to true else themeMode to amoled

    /** Monet is on by default only for users who never picked a key color. */
    fun defaultUseDynamicColor(keyColor: Int): Boolean = keyColor == 0
}

object ThemeController {
    fun getAppSettings(repo: SettingsRepository = SettingsRepositoryImpl()): AppSettings {
        val (storedMode, storedAmoled) = ThemePreferenceMigration.splitAmoled(repo.themeMode, repo.amoledBlack)
        if (storedMode != repo.themeMode) {
            repo.amoledBlack = storedAmoled
            repo.themeMode = storedMode
        }

        val uiMode = repo.uiMode
        var colorModeValue = storedMode

        if (uiMode == "miuix") {
            val miuixMonet = repo.miuixMonet
            val colorMode = ColorMode.fromValue(colorModeValue)
            colorModeValue = if (!miuixMonet && colorMode.isMonet) {
                colorMode.toNonMonetMode()
            } else if (miuixMonet && !colorMode.isMonet) {
                colorMode.toMonetMode()
            } else {
                colorModeValue
            }
        }

        val colorMode = ColorMode.fromValue(colorModeValue)
        val keyColor = repo.keyColor
        val paletteStyleStr = repo.colorStyle
        val paletteStyle = try {
            PaletteStyle.valueOf(paletteStyleStr)
        } catch (_: Exception) {
            PaletteStyle.TonalSpot
        }
        val colorSpecStr = repo.colorSpec
        val colorSpec = try {
            ColorSpec.SpecVersion.valueOf(colorSpecStr)
        } catch (_: Exception) {
            ColorSpec.SpecVersion.SPEC_2025
        }

        return AppSettings(
            colorMode = colorMode,
            keyColor = keyColor,
            paletteStyle = paletteStyle,
            colorSpec = colorSpec,
            useDynamicColor = repo.useDynamicColor,
            amoled = storedAmoled,
            contrast = ColorContrast.fromName(repo.colorContrast),
            colorGenerationMode = ColorGenerationMode.fromValue(repo.colorGenerationMode),
        )
    }
}

@Composable
fun LunexSUTheme(
    appSettings: AppSettings = ThemeController.getAppSettings(),
    uiMode: UiMode = LocalUiMode.current,
    content: @Composable () -> Unit
) {
    if (LocalFinaThemeUi.current) {
        FinaTheme(appSettings, content)
        return
    }
    when (uiMode) {
        UiMode.Miuix -> MiuixLunexSUTheme(
            appSettings = appSettings,
            content = content
        )

        UiMode.Material -> MaterialLunexSUTheme(
            appSettings = appSettings,
            content = content
        )
    }
}

@Composable
@ReadOnlyComposable
fun isInDarkTheme(): Boolean {
    return when (LocalColorMode.current) {
        1, 4 -> false  // Force light mode
        2, 5, 6 -> true   // Force dark mode
        else -> isSystemInDarkTheme()  // Follow system (0 or default)
    }
}

val LocalColorMode = staticCompositionLocalOf { 0 }

val LocalEnableBlur = staticCompositionLocalOf { false }

val LocalEnableFloatingBottomBar = staticCompositionLocalOf { false }


val LocalEnableNavigationBadge = staticCompositionLocalOf { true }

val LocalModuleDescriptionMaxLines = staticCompositionLocalOf { 4 }
