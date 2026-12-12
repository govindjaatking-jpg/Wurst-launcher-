package com.endiq.turtlelauncher.ui.miuix

import android.content.Context
import androidx.annotation.ColorInt

/**
 * Miuix Design System theme tokens ported directly from
 * `top.yukonga.miuix.kmp.theme.Colors` and `top.yukonga.miuix.kmp.theme.TextStyles`
 * (https://github.com/compose-miuix-ui/miuix).
 */
data class MiuixColorScheme(
    @ColorInt val primary: Int,
    @ColorInt val onPrimary: Int,
    @ColorInt val primaryVariant: Int,
    @ColorInt val onPrimaryVariant: Int,
    @ColorInt val primaryContainer: Int,
    @ColorInt val onPrimaryContainer: Int,
    @ColorInt val disabledPrimary: Int,
    @ColorInt val disabledOnPrimary: Int,
    @ColorInt val disabledPrimaryButton: Int,
    @ColorInt val disabledOnPrimaryButton: Int,
    @ColorInt val disabledPrimarySlider: Int,
    @ColorInt val secondary: Int,
    @ColorInt val onSecondary: Int,
    @ColorInt val secondaryVariant: Int,
    @ColorInt val onSecondaryVariant: Int,
    @ColorInt val disabledSecondary: Int,
    @ColorInt val disabledOnSecondary: Int,
    @ColorInt val disabledSecondaryVariant: Int,
    @ColorInt val disabledOnSecondaryVariant: Int,
    @ColorInt val secondaryContainer: Int,
    @ColorInt val onSecondaryContainer: Int,
    @ColorInt val secondaryContainerVariant: Int,
    @ColorInt val onSecondaryContainerVariant: Int,
    @ColorInt val tertiaryContainer: Int,
    @ColorInt val onTertiaryContainer: Int,
    @ColorInt val tertiaryContainerVariant: Int,
    @ColorInt val background: Int,
    @ColorInt val onBackground: Int,
    @ColorInt val onBackgroundVariant: Int,
    @ColorInt val surface: Int,
    @ColorInt val onSurface: Int,
    @ColorInt val surfaceVariant: Int,
    @ColorInt val onSurfaceSecondary: Int,
    @ColorInt val onSurfaceVariantSummary: Int,
    @ColorInt val onSurfaceVariantActions: Int,
    @ColorInt val disabledOnSurface: Int,
    @ColorInt val surfaceContainer: Int,
    @ColorInt val onSurfaceContainer: Int,
    @ColorInt val surfaceContainerHigh: Int,
    @ColorInt val onSurfaceContainerHigh: Int,
    @ColorInt val surfaceContainerHighest: Int,
    @ColorInt val onSurfaceContainerHighest: Int,
    @ColorInt val outline: Int,
    @ColorInt val dividerLine: Int,
    @ColorInt val windowDimming: Int,
    @ColorInt val error: Int,
    @ColorInt val onError: Int,
    @ColorInt val errorContainer: Int,
    @ColorInt val onErrorContainer: Int,
    @ColorInt val sliderKeyPoint: Int,
    @ColorInt val sliderKeyPointForeground: Int,
    @ColorInt val sliderBackground: Int
)

object MiuixTheme {
    /**
     * Wurst Ember: warm charcoal, vivid orange and amber. These roles match the
     * Android resources so custom Miuix controls and XML layouts share one theme.
     */
    @JvmField
    val DarkColorScheme = MiuixColorScheme(
        primary = 0xFFFF6B35.toInt(),
        onPrimary = 0xFF1A100D.toInt(),
        primaryVariant = 0xFFD94822.toInt(),
        onPrimaryVariant = 0xFFFFE0BA.toInt(),
        primaryContainer = 0xFF48251D.toInt(),
        onPrimaryContainer = 0xFFFFE0BA.toInt(),
        disabledPrimary = 0x66FF6B35.toInt(),
        disabledOnPrimary = 0xFF80696F.toInt(),
        disabledPrimaryButton = 0x66FF6B35.toInt(),
        disabledOnPrimaryButton = 0xFF80696F.toInt(),
        disabledPrimarySlider = 0x4DFF6B35.toInt(),
        secondary = 0xFFFFBF69.toInt(),
        onSecondary = 0xFF2C180F.toInt(),
        secondaryVariant = 0xFF2A2028.toInt(),
        onSecondaryVariant = 0xFFC2A6A3.toInt(),
        disabledSecondary = 0xFF2A2028.toInt(),
        disabledOnSecondary = 0xFF80696F.toInt(),
        disabledSecondaryVariant = 0xFF2A2028.toInt(),
        disabledOnSecondaryVariant = 0xFF80696F.toInt(),
        secondaryContainer = 0xFF48291F.toInt(),
        onSecondaryContainer = 0xFFFFD99A.toInt(),
        secondaryContainerVariant = 0xFF2A2028.toInt(),
        onSecondaryContainerVariant = 0xFFC2A6A3.toInt(),
        tertiaryContainer = 0xFF36232A.toInt(),
        onTertiaryContainer = 0xFFFFD99A.toInt(),
        tertiaryContainerVariant = 0xFF2A2028.toInt(),
        background = 0xFF111014.toInt(),
        onBackground = 0xE6FFF4E8.toInt(),
        onBackgroundVariant = 0xFFC2A6A3.toInt(),
        surface = 0xFF201820.toInt(),
        onSurface = 0xFFFFF4E8.toInt(),
        surfaceVariant = 0xFF2A2028.toInt(),
        onSurfaceSecondary = 0xCCFFF4E8.toInt(),
        onSurfaceVariantSummary = 0x80C2A6A3.toInt(),
        onSurfaceVariantActions = 0x66C2A6A3.toInt(),
        disabledOnSurface = 0xFF80696F.toInt(),
        surfaceContainer = 0xFF201820.toInt(),
        onSurfaceContainer = 0xE6FFF4E8.toInt(),
        surfaceContainerHigh = 0xFF281E26.toInt(),
        onSurfaceContainerHigh = 0xFF80696F.toInt(),
        surfaceContainerHighest = 0xFF2A2028.toInt(),
        onSurfaceContainerHighest = 0xFFFFF4E8.toInt(),
        outline = 0xFF493039.toInt(),
        dividerLine = 0xFF493039.toInt(),
        windowDimming = 0x99000000.toInt(),
        error = 0xFFFF6B72.toInt(),
        onError = 0xFF111014.toInt(),
        errorContainer = 0xFF3A1520.toInt(),
        onErrorContainer = 0xFFFFD5D9.toInt(),
        sliderKeyPoint = 0x4DFF6B35,
        sliderKeyPointForeground = 0xFFFFFFFF.toInt(),
        sliderBackground = 0x26C2A6A3
    )

    /**
     * Typography sizes in sp from `top.yukonga.miuix.kmp.theme.TextStyles`.
     */
    object TextSizesSp {
        const val MAIN = 17f
        const val PARAGRAPH = 17f
        const val BODY1 = 16f
        const val BODY2 = 14f
        const val BUTTON = 17f
        const val FOOTNOTE1 = 13f
        const val FOOTNOTE2 = 11f
        const val HEADLINE1 = 17f
        const val HEADLINE2 = 16f
        const val SUBTITLE = 14f
        const val TITLE1 = 32f
        const val TITLE2 = 24f
        const val TITLE3 = 20f
        const val TITLE4 = 18f
    }

    /**
     * Standard Miuix component corner radii in dp.
     */
    object CornerRadiiDp {
        const val CARD = 8f
        const val BUTTON = 8f
        const val TEXT_FIELD = 8f
        const val TAB_ROW = 8f
        const val TAB_INDICATOR = 6f
        const val DIALOG = 14f
        const val POPUP = 12f
    }

    /**
     * Standard Miuix indication overlay alphas from `MiuixIndication.kt`.
     */
    object IndicationAlpha {
        const val HOVER = 0.06f
        const val FOCUS = 0.08f
        const val PRESS = 0.10f
        const val HOLD_DOWN = 0.10f
    }

    /**
     * The launcher is a dark-only app (see `TurtleApplication` /
     * `TurtleStartupInitializer`: `MODE_NIGHT_YES` is forced before any Activity is
     * created). This answers `true` unconditionally so programmatically drawn Miuix
     * surfaces never fall back to the light scheme on a light-mode device or under an
     * OEM "force light" setting.
     */
    @JvmStatic
    @Suppress("UNUSED_PARAMETER")
    fun isDarkMode(context: Context?): Boolean = true

    /** Always the dark scheme - the app has no light palette at runtime. */
    @JvmStatic
    @Suppress("UNUSED_PARAMETER")
    fun colors(context: Context?): MiuixColorScheme = DarkColorScheme

    @JvmStatic
    fun dpToPx(context: Context, dp: Float): Float {
        return dp * context.resources.displayMetrics.density
    }
}
