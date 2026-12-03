package com.mousesnap

import kotlin.math.*

/**
 * Bộ nắn tâm 100%:
 * - Snap góc tuyệt đối (Angel Snapping)
 * - Sticky trong bán kính tâm
 * - Đường cong gia tốc khử rung
 */
object Engine {

    @Volatile var angleStep = 45f        // 0 tắt / 15 / 30 / 45
    @Volatile var stickRadius = 10f      // px hít tâm
    @Volatile var stickStrength = 0.85f  // 0..1 càng cao càng thẳng tuyệt đối
    @Volatile var accelCurve = 0.20f
    @Volatile var smoothing = 0.35f      // EMA
    @Volatile var enabled = false

    private var emaX = 0f
    private var emaY = 0f

    fun reset() { emaX = 0f; emaY = 0f }

    fun process(rawDx: Float, rawDy: Float): Pair<Float, Float> {
        if (!enabled) return rawDx to rawDy

        // EMA khử jitter
        emaX = emaX * (1 - smoothing) + rawDx * smoothing
        emaY = emaY * (1 - smoothing) + rawDy * smoothing
        val dx = emaX; val dy = emaY

        val mag = hypot(dx, dy)
        if (mag < 0.0001f) return 0f to 0f

        // 1) Nắn góc tuyệt đối → vector thẳng hàng 100%
        var angle = atan2(dy, dx)
        if (angleStep > 0f) {
            val step = Math.toRadians(angleStep.toDouble()).toFloat()
            angle = round(angle / step) * step
        }

        // 2) Hít tâm: trong bán kính nhỏ, bơm thêm lực để hướng vector chạm trục
        val inStick = mag < stickRadius
        val outMag = if (inStick) mag * (1f + stickStrength * 2f) else mag

        // 3) Khử gia tốc khi chậm
        val accel = 1f - accelCurve * (1f - (mag / 600f).coerceIn(0f, 1f))

        val finalMag = outMag * accel
        return (cos(angle) * finalMag) to (sin(angle) * finalMag)
    }
}
