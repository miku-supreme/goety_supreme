package com.Polarice3.Goety.common.magic;

public class SpellStat {
    private int potency;
    private int duration;
    private int range;
    private double radius;
    private int burning;
    private float velocity;

    public SpellStat(int potency, int duration, int range, double radius, int burning, float velocity) {
        this.potency = potency;
        this.duration = duration;
        this.range = range;
        this.radius = radius;
        this.burning = burning;
        this.velocity = velocity;
    }

    public int getPotency() { return potency; }
    public int getDuration() { return duration; }
    public int getRange() { return range; }
    public double getRadius() { return radius; }
    public int getBurning() { return burning; }
    public float getVelocity() { return velocity; }
    public SpellStat setPotency(int value) { potency = value; return this; }
    public SpellStat setDuration(int value) { duration = value; return this; }
    public SpellStat setRange(int value) { range = value; return this; }
    public SpellStat setRadius(double value) { radius = value; return this; }
    public SpellStat setBurning(int value) { burning = value; return this; }
    public SpellStat setVelocity(float value) { velocity = value; return this; }
    public SpellStat increasePotency(int value) { potency += value; return this; }
    public SpellStat increaseDuration(int value) { duration += value; return this; }
    public SpellStat increaseRange(int value) { range += value; return this; }
    public SpellStat increaseRadius(double value) { radius += value; return this; }
    public SpellStat increaseBurning(int value) { burning += value; return this; }
    public SpellStat increaseVelocity(float value) { velocity += value; return this; }
}
