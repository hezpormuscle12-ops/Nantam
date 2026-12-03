package com.mousesnap;

interface IMouseSnapService {
    void startEngine();
    void stopEngine();
    void update(float angleStep, float stickRadius, float stickStrength,
                float accelCurve, float smoothing, boolean enabled);
    void injectMove(float dx, float dy);
    void hideCursor(boolean hide);
}
