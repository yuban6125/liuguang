package com.shiningmemory.cards.ui.theme

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min

/**
 * Apple iOS / macOS G2 curvature-continuous rounded rectangle ("Squircle" / CALayerCornerCurve.continuous).
 * Smoothly blends straight edges into corners using Apple's continuous corner cubic Bezier coefficients,
 * eliminating the visible tangent kink of standard circular-arc RoundedCornerShape.
 */
class AppleContinuousCornerShape(private val radius: Dp) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val maxR = min(w, h) * 0.5f
        val r = with(density) { radius.toPx() }.coerceIn(0f, maxR)

        if (r <= 0.5f) {
            return Outline.Rectangle(Rect(0f, 0f, w, h))
        }

        // Apple UIKit continuous corner curve constants (smoothing ~ 0.6)
        val p = min(r * 1.528665f, maxR)
        val a = r * 1.088493f
        val b = r * 0.868407f
        val c = r * 0.631494f
        val d = r * 0.372824f
        val k = r * 0.169060f
        val s = r * 0.074911f

        // If corner tangent length reaches half-side (capsule/pill limit), fall back to smooth superellipse
        val path = Path()
        if (r >= maxR * 0.92f) {
            // Capsule / near-circle smooth cubic approximation
            val cr = maxR
            val cp = cr * 0.5522848f
            path.moveTo(cr, 0f)
            path.lineTo(w - cr, 0f)
            path.cubicTo(w - cr + cp, 0f, w, cr - cp, w, cr)
            path.lineTo(w, h - cr)
            path.cubicTo(w, h - cr + cp, w - cr + cp, h, w - cr, h)
            path.lineTo(cr, h)
            path.cubicTo(cr - cp, h, 0f, h - cr + cp, 0f, h - cr)
            path.lineTo(0f, cr)
            path.cubicTo(0f, cr - cp, cr - cp, 0f, cr, 0f)
            path.close()
            return Outline.Generic(path)
        }

        val effA = min(a, p)
        val effB = min(b, p)

        // Start on top edge after top-left continuous transition
        path.moveTo(p, 0f)
        // Top edge -> Top-Right corner
        path.lineTo(w - p, 0f)
        path.cubicTo(w - effA, 0f, w - effB, 0f, w - c, s)
        path.cubicTo(w - d, k, w - k, d, w - s, c)
        path.cubicTo(w, effB, w, effA, w, p)

        // Right edge -> Bottom-Right corner
        path.lineTo(w, h - p)
        path.cubicTo(w, h - effA, w, h - effB, w - s, h - c)
        path.cubicTo(w - k, h - d, w - d, h - k, w - c, h - s)
        path.cubicTo(w - effB, h, w - effA, h, w - p, h)

        // Bottom edge -> Bottom-Left corner
        path.lineTo(p, h)
        path.cubicTo(effA, h, effB, h, c, h - s)
        path.cubicTo(d, h - k, k, h - d, s, h - c)
        path.cubicTo(0f, h - effB, 0f, h - effA, 0f, h - p)

        // Left edge -> Top-Left corner
        path.lineTo(0f, p)
        path.cubicTo(0f, effA, 0f, effB, s, c)
        path.cubicTo(k, d, d, k, c, s)
        path.cubicTo(effB, 0f, effA, 0f, p, 0f)

        path.close()
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AppleContinuousCornerShape) return false
        return radius == other.radius
    }

    override fun hashCode(): Int = radius.hashCode()
}

fun appleCorner(radius: Dp): Shape = AppleContinuousCornerShape(radius)
