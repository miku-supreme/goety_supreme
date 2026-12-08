package com.jerotes.jerotes.goal;

import com.jerotes.jerotes.entity.Interface.UseThrowEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class JerotesRangedThrowAttackGoal<T extends Mob & UseThrowEntity>
        extends JerotesCanMoveRangedAttackGoal {

    public JerotesRangedThrowAttackGoal(RangedAttackMob mob, double speedModifier,
            int attackInterval, float damage) {
        super(mob, speedModifier, attackInterval, Float.MAX_VALUE);
    }

    public static boolean isHoldingThrow(Mob mob) {
        return false;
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
