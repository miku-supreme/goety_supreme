package com.jerotes.jerotes.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class JerotesFlyingRandomStrollGoal extends Goal {

    protected final PathfinderMob mob;
    protected final double speedModifier;
    protected int interval;
    protected boolean forceTrigger;

    public JerotesFlyingRandomStrollGoal(PathfinderMob mob, double speedModifier) {
        this(mob, speedModifier, 120);
    }

    public JerotesFlyingRandomStrollGoal(PathfinderMob mob, double speedModifier, int interval) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.interval = interval;
    }

    public JerotesFlyingRandomStrollGoal(PathfinderMob mob, double speedModifier, int interval,
            boolean checkNoActionTime) {
        this(mob, speedModifier, interval);
    }

    protected Vec3 getPosition() {
        return Vec3.ZERO;
    }

    public void trigger() {
        this.forceTrigger = true;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    @Override
    public boolean canUse() {
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
    }
}
