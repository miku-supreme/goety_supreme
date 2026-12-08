package com.jerotes.jerotes.goal;

import com.jerotes.jerotes.entity.Interface.UseThrownJavelinEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class JerotesRangedJavelinAttackGoal<T extends Mob & UseThrownJavelinEntity>
        extends JerotesCanMoveRangedAttackGoal {

    public JerotesRangedJavelinAttackGoal(RangedAttackMob mob, double speedModifier,
            int attackInterval, float damage, float reach) {
        super(mob, speedModifier, attackInterval, reach);
    }

    public static boolean isHoldingRangedJavelin(Mob mob, float reach) {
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
}
