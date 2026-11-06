package com.chuckegg.hytrackhud;

public final class TimerManager {

    public static float timerSpeed = 1.0f;

    public static void setSpeed(float speed) {
        timerSpeed = speed;
    }

    public static void reset() {
        timerSpeed = 1.0f;
    }
}