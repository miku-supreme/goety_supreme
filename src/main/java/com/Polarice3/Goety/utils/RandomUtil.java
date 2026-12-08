package com.Polarice3.Goety.utils;

import net.minecraft.util.RandomSource;

public final class RandomUtil {
    private RandomUtil() {
    }

    public static int nextInt(RandomSource random, int bound) {
        return bound <= 0 ? 0 : random.nextInt(bound);
    }
}
