package com.endiq.turtlelauncher.ui.miuix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MiuixThemeAndSpringTest {

    @Test
    fun darkColorSchemeMatchesWurstEmberPalette() {
        val dark = MiuixTheme.DarkColorScheme

        // Wurst Ember: vivid orange primary, neutral unchecked controls and warm charcoal surfaces.
        assertEquals(0xFFFF6B35.toInt(), dark.primary)
        assertEquals(0xFF1A100D.toInt(), dark.onPrimary)
        assertEquals(0xFF2A2028.toInt(), dark.secondary)
        assertEquals(0xFFFFF4E8.toInt(), dark.onSecondary)
        assertEquals(0xFF201820.toInt(), dark.surface)
        assertEquals(0xFF201820.toInt(), dark.surfaceContainer)
        assertEquals(0xFF201820.toInt(), dark.secondaryContainer)
        assertEquals(0xFF493039.toInt(), dark.tertiaryContainer)
        assertEquals(0xFFFFD19A.toInt(), dark.onTertiaryContainer)
        assertEquals(0xFFC2A6A3.toInt(), dark.onBackgroundVariant)

        // Dark-only launcher: the scheme is dark regardless of the device configuration,
        // so programmatically drawn surfaces can never fall back to a light palette.
        assertTrue(MiuixTheme.isDarkMode(null))
        assertEquals(dark, MiuixTheme.colors(null))
    }

    @Test
    fun folmeSpringPhysicsConvergesToTarget() {
        val stiffness = MiuixSpring.stiffnessFromResponse(0.3f)
        // (2 * PI / 0.3)^2 ~= 438.65
        assertEquals(438.65f, stiffness, 0.5f)

        assertEquals(0f, MiuixSpring.evaluateSpring(0f, 0.85f, stiffness), 0.0001f)
        val mid = MiuixSpring.evaluateSpring(0.12f, 0.85f, stiffness)
        assertTrue(mid > 0.5f)
        val settled = MiuixSpring.evaluateSpring(0.5f, 0.85f, stiffness)
        assertEquals(1f, settled, 0.02f)
    }

    @Test
    fun squircleAndIndicationConstantsMatchMiuixSpecs() {
        assertEquals(0.643f, MiuixSquircle.SQUIRCLE_CONTROL, 0.0001f)
        assertEquals(1.1f, MiuixSquircle.SQUIRCLE_EXTENSION, 0.0001f)
        assertEquals(0.06f, MiuixTheme.IndicationAlpha.HOVER, 0.0001f)
        assertEquals(0.08f, MiuixTheme.IndicationAlpha.FOCUS, 0.0001f)
        assertEquals(0.10f, MiuixTheme.IndicationAlpha.PRESS, 0.0001f)
    }
}
