package com.jarves.mh.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PageTransitionMotionTest {

    @Test
    fun balancedDurationsMatchHumanPerceivableSpecs() {
        assertEquals(380, PageTransitionMotion.durationMillisFor(PageTransitionStyle.CLASSIC_FADE, isWorkspace = false))
        assertEquals(480, PageTransitionMotion.durationMillisFor(PageTransitionStyle.DEPTH_DECK, isWorkspace = false))
        assertEquals(450, PageTransitionMotion.durationMillisFor(PageTransitionStyle.PARALLAX_SHUTTER, isWorkspace = false))

        // MIXED routes root -> DEPTH_DECK, workspace -> PARALLAX_SHUTTER
        assertEquals(PageTransitionStyle.DEPTH_DECK, PageTransitionMotion.resolveEffectiveStyle(PageTransitionStyle.MIXED, isWorkspace = false))
        assertEquals(PageTransitionStyle.PARALLAX_SHUTTER, PageTransitionMotion.resolveEffectiveStyle(PageTransitionStyle.MIXED, isWorkspace = true))
        assertEquals(480, PageTransitionMotion.durationMillisFor(PageTransitionStyle.MIXED, isWorkspace = false))
        assertEquals(450, PageTransitionMotion.durationMillisFor(PageTransitionStyle.MIXED, isWorkspace = true))
    }

    @Test
    fun speedEnumFromIdDefaultsToBalancedAndMatchesAllKnownIds() {
        assertEquals(PageTransitionSpeed.BALANCED, PageTransitionSpeed.fromId(null))
        assertEquals(PageTransitionSpeed.BALANCED, PageTransitionSpeed.fromId(""))
        assertEquals(PageTransitionSpeed.BALANCED, PageTransitionSpeed.fromId("unknown_preset"))
        assertEquals(PageTransitionSpeed.CRISP, PageTransitionSpeed.fromId("crisp"))
        assertEquals(PageTransitionSpeed.CRISP, PageTransitionSpeed.fromId("CRISP"))
        assertEquals(PageTransitionSpeed.BALANCED, PageTransitionSpeed.fromId("balanced"))
        assertEquals(PageTransitionSpeed.RELAXED, PageTransitionSpeed.fromId("relaxed"))
    }

    @Test
    fun speedScalingRoundsAccuratelyAndClampsMinimumToOneMs() {
        // Classic Fade (380ms)
        assertEquals(285, PageTransitionMotion.durationMillisFor(PageTransitionStyle.CLASSIC_FADE, false, PageTransitionSpeed.CRISP))
        assertEquals(380, PageTransitionMotion.durationMillisFor(PageTransitionStyle.CLASSIC_FADE, false, PageTransitionSpeed.BALANCED))
        assertEquals(475, PageTransitionMotion.durationMillisFor(PageTransitionStyle.CLASSIC_FADE, false, PageTransitionSpeed.RELAXED))

        // Depth Deck (480ms)
        assertEquals(360, PageTransitionMotion.durationMillisFor(PageTransitionStyle.DEPTH_DECK, false, PageTransitionSpeed.CRISP))
        assertEquals(600, PageTransitionMotion.durationMillisFor(PageTransitionStyle.DEPTH_DECK, false, PageTransitionSpeed.RELAXED))

        // Parallax Shutter (450ms -> 337.5 rounds to 338, 562.5 rounds to 563)
        assertEquals(338, PageTransitionMotion.durationMillisFor(PageTransitionStyle.PARALLAX_SHUTTER, false, PageTransitionSpeed.CRISP))
        assertEquals(563, PageTransitionMotion.durationMillisFor(PageTransitionStyle.PARALLAX_SHUTTER, false, PageTransitionSpeed.RELAXED))

        // Removed styles fall back cleanly to DEPTH_DECK
        assertEquals(PageTransitionStyle.DEPTH_DECK, PageTransitionStyle.fromId("liquid_aperture"))
        assertEquals(PageTransitionStyle.DEPTH_DECK, PageTransitionStyle.fromId("kinetic_focus"))

        // Physical Spring Slide lookup & inverse-square stiffness scaling
        assertEquals(PageTransitionStyle.SPRING_SLIDE, PageTransitionStyle.fromId("spring_slide"))
        assertEquals(0.80f, PageTransitionMotion.SPRING_SLIDE_DAMPING_RATIO, 0.0001f)
        assertTrue(
            PageTransitionMotion.springStiffnessFor(PageTransitionSpeed.CRISP) >
                PageTransitionMotion.springStiffnessFor(PageTransitionSpeed.BALANCED),
        )
        assertTrue(
            PageTransitionMotion.springStiffnessFor(PageTransitionSpeed.BALANCED) >
                PageTransitionMotion.springStiffnessFor(PageTransitionSpeed.RELAXED),
        )
        assertEquals(220f, PageTransitionMotion.springStiffnessFor(PageTransitionSpeed.BALANCED), 0.01f)

        // Minimum clamp safety
        assertEquals(1, PageTransitionSpeed.CRISP.scaleDuration(0))
        assertEquals(1, PageTransitionSpeed.BALANCED.scaleDuration(-50))
        assertEquals(1, PageTransitionSpeed.RELAXED.scaleDuration(0))
    }

    @Test
    fun allBezierControlPointsUseGentleOnsetAndDoNotFrontLoadExcessively() {
        val coreStyles = listOf(
            PageTransitionStyle.CLASSIC_FADE,
            PageTransitionStyle.DEPTH_DECK,
            PageTransitionStyle.PARALLAX_SHUTTER,
        )

        for (style in coreStyles) {
            val spec = PageTransitionMotion.easingSpecFor(style, isWorkspace = false)
            val durationMs = PageTransitionMotion.durationMillisFor(style, isWorkspace = false)

            assertTrue("$style x1 out of [0, 1]: ${spec.x1}", spec.x1 in 0f..1f)
            assertTrue("$style y1 out of [0, 1]: ${spec.y1}", spec.y1 in 0f..1f)
            assertTrue("$style x2 out of [0, 1]: ${spec.x2}", spec.x2 in 0f..1f)
            assertTrue("$style y2 out of [0, 1]: ${spec.y2}", spec.y2 in 0f..1f)
            assertEquals("$style should keep y1 = 0f to prevent front-loaded teleport", 0f, spec.y1, 0.0001f)
            assertEquals("$style should land smoothly at y2 = 1f", 1f, spec.y2, 0.0001f)

            val progressAt100ms = evaluateCubicBezier(spec, 100.0 / durationMs.toDouble())
            assertTrue(
                "$style progress at 100ms should stay < 0.50 (was $progressAt100ms)",
                progressAt100ms < 0.50,
            )

            val t25 = invertCubicBezier(spec, 0.25) * durationMs
            val t85 = invertCubicBezier(spec, 0.85) * durationMs
            val midGlideMs = t85 - t25
            assertTrue(
                "$style mid-glide (25%->85%) should be >= 120ms (was ${midGlideMs}ms)",
                midGlideMs >= 120.0,
            )
        }
    }

    @Test
    fun secondaryMotionSpecsAndAlphaFactorMatchDesign() {
        assertEquals(0.30f, PageTransitionMotion.PARALLAX_SHUTTER_OUTGOING_OFFSET_FACTOR, 0.0001f)
        assertEquals(360, PageTransitionMotion.NAV_INDICATOR_MS)
        assertEquals(260, PageTransitionMotion.NAV_ICON_TINT_MS)
        assertEquals(380, PageTransitionMotion.FILES_DRAWER_MS)
        assertEquals(420, PageTransitionMotion.ONBOARDING_STEP_MS)
        assertEquals(380, PageTransitionMotion.DASHBOARD_TAB_MS)
        assertEquals(380, PageTransitionMotion.QUICK_TERMINAL_SHEET_MS)

        val secondaryCurves = listOf(
            PageTransitionMotion.NAV_EASING,
            PageTransitionMotion.FILES_DRAWER_EASING,
            PageTransitionMotion.ONBOARDING_STEP_EASING,
            PageTransitionMotion.DASHBOARD_TAB_EASING,
            PageTransitionMotion.QUICK_TERMINAL_EASING,
        )
        for (spec in secondaryCurves) {
            assertTrue(spec.x1 in 0f..1f && spec.y1 in 0f..1f)
            assertTrue(spec.x2 in 0f..1f && spec.y2 in 0f..1f)
        }
    }

    @Test
    fun classicFadeDescriptionHasNoStale180msCopy() {
        assertFalse(
            "CLASSIC_FADE.shortDescription must not reference stale 180ms timing",
            PageTransitionStyle.CLASSIC_FADE.shortDescription.contains("180ms", ignoreCase = true),
        )
        assertTrue(
            "All style descriptions should remain non-blank",
            PageTransitionStyle.entries.all { it.shortDescription.isNotBlank() },
        )
    }

    private fun bezierCoordinate(u: Double, p1: Double, p2: Double): Double {
        val inv = 1.0 - u
        return 3.0 * inv * inv * u * p1 + 3.0 * inv * u * u * p2 + u * u * u
    }

    private fun evaluateCubicBezier(spec: CubicBezierSpec, xTarget: Double): Double {
        if (xTarget <= 0.0) return 0.0
        if (xTarget >= 1.0) return 1.0
        var low = 0.0
        var high = 1.0
        repeat(60) {
            val mid = (low + high) / 2.0
            val x = bezierCoordinate(mid, spec.x1.toDouble(), spec.x2.toDouble())
            if (x < xTarget) low = mid else high = mid
            if (abs(x - xTarget) < 1e-9) return bezierCoordinate(mid, spec.y1.toDouble(), spec.y2.toDouble())
        }
        return bezierCoordinate((low + high) / 2.0, spec.y1.toDouble(), spec.y2.toDouble())
    }

    private fun invertCubicBezier(spec: CubicBezierSpec, yTarget: Double): Double {
        if (yTarget <= 0.0) return 0.0
        if (yTarget >= 1.0) return 1.0
        var low = 0.0
        var high = 1.0
        repeat(60) {
            val mid = (low + high) / 2.0
            val y = bezierCoordinate(mid, spec.y1.toDouble(), spec.y2.toDouble())
            if (y < yTarget) low = mid else high = mid
            if (abs(y - yTarget) < 1e-9) return bezierCoordinate(mid, spec.x1.toDouble(), spec.x2.toDouble())
        }
        return bezierCoordinate((low + high) / 2.0, spec.x1.toDouble(), spec.x2.toDouble())
    }
}
