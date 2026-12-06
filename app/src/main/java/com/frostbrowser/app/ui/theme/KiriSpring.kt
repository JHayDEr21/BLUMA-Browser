package com.frostbrowser.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * Unified spring physics constants for Kiri UI.
 */
object KiriSpring {
    val Standard = SpringSpec<Float>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
    val Bouncy = SpringSpec<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    val Gentle = SpringSpec<Float>(dampingRatio = 0.9f, stiffness = 300f)
    val Tight = SpringSpec<Float>(dampingRatio = 0.75f, stiffness = 500f)

    fun <T> standard(): SpringSpec<T> = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
    fun <T> bouncy(): SpringSpec<T> = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    fun <T> gentle(): SpringSpec<T> = spring(dampingRatio = 0.9f, stiffness = 300f)
    fun <T> noBouncy(): SpringSpec<T> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 300f)
    fun <T> tight(): SpringSpec<T> = spring(dampingRatio = 0.75f, stiffness = 500f)
}
