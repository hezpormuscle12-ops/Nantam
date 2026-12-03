package com.mousesnap

import android.hardware.input.InputManager
import android.os.IBinder
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent

/**
 * Chạy trong process của Shizuku (uid shell) → có INJECT_EVENTS thật.
 */
class MouseSnapUserService : IMouseSnapService.Stub() {

    private val im: InputManager = InputManager.getInstance()

    override fun startEngine() { Engine.enabled = true }
    override fun stopEngine() { Engine.enabled = false; Engine.reset() }

    override fun update(
        angleStep: Float, stickRadius: Float, stickStrength: Float,
        accelCurve: Float, smoothing: Float, enabled: Boolean
    ) {
        Engine.angleStep = angleStep
        Engine.stickRadius = stickRadius
        Engine.stickStrength = stickStrength
        Engine.accelCurve = accelCurve
        Engine.smoothing = smoothing
        Engine.enabled = enabled
    }

    override fun injectMove(dx: Float, dy: Float) {
        val now = SystemClock.uptimeMillis()
        val ev = MotionEvent.obtain(now, now, MotionEvent.ACTION_MOVE, dx, dy, 0)
        ev.source = InputDevice.SOURCE_MOUSE
        im.injectInputEvent(ev, InputManager.INJECT_INPUT_EVENT_MODE_ASYNC)
        ev.recycle()
    }

    override fun hideCursor(hide: Boolean) {
        // Ẩn con trỏ hệ thống bằng shell (Settings)
        val v = if (hide) "0" else "1"
        Runtime.getRuntime().exec(arrayOf("settings", "put", "system", "pointer_speed", v))
    }
}
