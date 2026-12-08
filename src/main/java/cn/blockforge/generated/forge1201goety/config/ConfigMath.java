package cn.blockforge.generated.goetysupreme.config;

import net.minecraft.util.RandomSource;

public final class ConfigMath {

    /**
     * 在 [min, max] 闭区间内取一个随机整数（含两端）。
     * 边界语义取原先三份实现里最保守的那份：下界先按 {@code Math.max(1, min)} 抬到 1，
     * 上界再按 {@code Math.max(low, max)} 抬到下界，所以 min 与 max 传反、或下界小于 1
     * 都不会抛异常，结果必定落在 [max(1, min), max(max(1, min), max)] 内；
     * 下界等于上界时直接返回该边界值，不消耗随机数。
     */
    public static int randomBetween(RandomSource random, int min, int max) {
        int low = Math.max(1, min);
        int high = Math.max(low, max);
        return high == low ? low : low + random.nextInt(high - low + 1);
    }

    /**
     * 在 [min, max] 闭区间内取一个随机浮点数（含两端附近的连续取值）。
     * 边界语义与整数版一致：上界按 {@code Math.max(low, max)} 抬到下界，min 与 max 传反不抛异常，
     * 下界等于上界时直接返回该边界值、不消耗随机数。
     * 与整数版的唯一区别是不做 {@code Math.max(1, min)} 的抬升——那条保护只针对召唤数量这类
     * 「至少一个」的整数语义，浮点参数（伤害、倍率、概率一类）本来就允许落在 (0, 1) 区间。
     */
    public static double randomBetween(RandomSource random, double min, double max) {
        double low = min;
        double high = Math.max(low, max);
        return high <= low ? low : low + random.nextDouble() * (high - low);
    }

    private ConfigMath() {
    }
}
