package com.mousesnap

import android.accessibilityservice.AccessibilityService
import android.os.IBinder
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import com.mousesnap.IMouseSnapService

class PointerAccessibilityService : AccessibilityService() {

    companion object { var instance: PointerAccessibilityService? = null }

    private var svc: IMouseSnapService? = null

    override fun onServiceConnected() { instance = this }

    fun bindUserService(s: IMouseSnapService?) { svc = s }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onMotionEvent(event: MotionEvent) {
        super.onMotionEvent(event)
        val src = event.source
        if (src and InputDevice.SOURCE_MOUSE != InputDevice.SOURCE_MOUSE) return
        if (event.action != MotionEvent.ACTION_MOVE) return

        val dx = event.getAxisValue(MotionEvent.AXIS_RELATIVE_X)
        val dy = event.getAxisValue(MotionEvent.AXIS_RELATIVE_Y)
        if (dx == 0f && dy == 0f) return

        val (nx, ny) = Engine.process(dx, dy)
        svc?.injectMove(nx, ny)
    }
}
