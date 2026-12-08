package com.Polarice3.Goety.common.entities.neutral;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class AbstractNecromancer extends Summoned {

    public static int MAX_LEVEL = 2;

    public static final EntityDataAccessor<Integer> LEVEL =
            SynchedEntityData.defineId(AbstractNecromancer.class, EntityDataSerializers.INT);

    public static String IDLE = "idle";
    public static String ATTACK = "attack";
    public static String SUMMON = "summon";
    public static String SPELL_ANIM = "spell";

    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState walkAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();
    public AnimationState summonAnimationState = new AnimationState();
    public AnimationState spellAnimationState = new AnimationState();

    protected AbstractNecromancer(EntityType<? extends Summoned> entityType, Level level) {
        super(entityType, level);
    }

    public void projectileGoal(int priority) { }

    public void avoidGoal(int priority) { }

    public static class NecromancerRangedGoal extends net.minecraft.world.entity.ai.goal.Goal {
        public NecromancerRangedGoal(AbstractNecromancer mob, double speed, int interval, float radius) { }
        @Override
        public boolean canUse() { return false; }
    }

    public enum NecromancerSpellType {
        NONE, ZOMBIE, CLOUD
    }

    public void addSummon(EntityType<?> type) {
    }

    public java.util.List<EntityType<?>> getSummonList() {
        return java.util.List.of();
    }

    public int getNecroLevel() {
        return 0;
    }

    public void setNecroLevel(int level) {
    }

    public void playLaughSound() {
    }

    public boolean isSpellCasting() {
        return false;
    }

    public void setSpellCasting(boolean casting) {
    }

    public float getAttackSpeed() {
        return 1.0F;
    }

    public void setNecromancerSpellType(NecromancerSpellType type) {
    }

    public void setAnimationState(String animation) {
    }

    public void setAnimationState(int id) {
    }

    public boolean isCurrentAnimation(String animation) {
        return false;
    }

    public void soulJar() {
    }
}
