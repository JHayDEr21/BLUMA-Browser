package com.frostbrowser.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec

/**
 * Unified spring physics constants for Kiri UI.
 * Use these everywhere instead of inline spring() literals to ensure
 * consistent feel across transitions (toolbar, menus, gestures, onboarding).
 */
object KiriSpring {
    /** Standard screen/card transitions */
    val Standard = SpringSpec<Float>(
        dampingRatio = 0.82f,
        stiffness = 380f
    )

    /** Bouncy pill/indicator animations */
    val Bouncy = SpringSpec<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    /** Gentle, slightly snappy slide (toolbar hide/show) */
    val Gentle = SpringSpec<Float>(
        dampingRatio = 0.9f,
        stiffness = 300f
    )

    /** Tight for size/opacity micro-animations */
    val Tight = SpringSpec<Float>(
        dampingRatio = 0.75f,
        stiffness = 500f
    )
}
