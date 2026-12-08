package com.Polarice3.Goety.utils;

public final class MathHelper {
    private MathHelper() {
    }

    public static int secondsToTicks(int seconds) {
        return Math.max(0, seconds) * 20;
    }

    public static int secondsToTicks(float seconds) {
        return Math.round(Math.max(0.0F, seconds) * 20.0F);
    }
}
