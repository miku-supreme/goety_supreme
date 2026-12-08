package com.Polarice3.Goety.common.entities.ally;

import com.Polarice3.Goety.api.entities.ally.IServant;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Summoned extends PathfinderMob implements IServant, net.minecraft.world.entity.OwnableEntity {
    private LivingEntity owner;
    private UUID ownerId;
    private boolean wandering;
    private boolean staying;
    private boolean hostile;
    private boolean hasLifespan;
    private int lifespan;
    public BlockPos commandPos;
    public LivingEntity commandPosEntity;
    public int commandTick;
    public BlockPos boundPos;
    public String boundDim = Level.OVERWORLD.location().toString();

    protected Summoned(EntityType<? extends Summoned> entityType, Level level) {
        super(entityType, level);
    }

    public void setConfigurableAttributes() {
    }

    public boolean canSpawnArmor() {
        return false;
    }

    public void spawnArmor(net.minecraft.util.RandomSource random) {
    }

    protected boolean isSunSensitive() {
        return false;
    }

    public void followGoal() {
    }

    public void targetRetaliateGoal() {
    }

    public void targetSelectGoal() {
    }

    public void ownerHurtGoals() {
    }

    public void setNatural(boolean natural) {
    }

    public boolean isNatural() {
        return false;
    }

    @Override
    public LivingEntity getTrueOwner() {
        return owner;
    }

    @Override
    public UUID getOwnerId() {
        return ownerId;
    }

    @Override
    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    @Override
    public UUID getOwnerUUID() {
        return ownerId;
    }

    @Override
    public void setTrueOwner(LivingEntity owner) {
        this.owner = owner;
        this.ownerId = owner == null ? null : owner.getUUID();
    }

    @Override
    public void setHostile(boolean hostile) {
        this.hostile = hostile;
    }

    @Override
    public boolean isHostile() {
        return hostile;
    }

    @Override
    public void setHasLifespan(boolean hasLifespan) {
        this.hasLifespan = hasLifespan;
    }

    @Override
    public boolean hasLifespan() {
        return hasLifespan;
    }

    @Override
    public void setLifespan(int ticks) {
        this.lifespan = Math.max(0, ticks);
        this.hasLifespan = true;
    }

    @Override
    public int getLifespan() {
        return lifespan;
    }

    @Override
    public void setLimitedLife(int ticks) {
        setLifespan(ticks);
    }

    @Override
    public boolean isLimitedLife() {
        return hasLifespan;
    }

    public void lifeSpanDamage() {
        this.setLifespan(20);
        this.hurt(this.damageSources().genericKill(), 1.0F);
    }

    @Override
    public void aiStep() {
        if (!level().isClientSide && hasLifespan && lifespan-- <= 0) {
            discard();
            return;
        }
        super.aiStep();
    }

    @Override
    public boolean isWandering() {
        return wandering;
    }

    @Override
    public void setWandering(boolean wandering) {
        this.wandering = wandering;
    }

    @Override
    public boolean isStaying() {
        return staying;
    }

    @Override
    public void setStaying(boolean staying) {
        this.staying = staying;
    }

    @Override
    public boolean canUpdateMove() {
        return true;
    }

    @Override
    public void updateMoveMode(Player player) {
    }

    @Override
    public boolean isCommanded() {
        return commandPos != null || commandPosEntity != null;
    }

    @Override
    public void setCommandPos(BlockPos pos) {
        setCommandPos(pos, true);
    }

    @Override
    public void setCommandPos(BlockPos pos, boolean removeEntity) {
        if (removeEntity) {
            commandPosEntity = null;
        }
        commandPos = pos;
    }

    @Override
    public BlockPos getCommandPos() {
        return commandPos;
    }

    @Override
    public void setCommandPosEntity(LivingEntity entity) {
        commandPosEntity = entity;
        commandPos = entity == null ? null : entity.blockPosition();
    }

    @Override
    public LivingEntity getCommandPosEntity() {
        return commandPosEntity;
    }

    @Override
    public int getCommandTick() {
        return commandTick;
    }

    @Override
    public void setCommandTick(int ticks) {
        commandTick = ticks;
    }

    @Override
    public BlockPos getBoundPos() {
        return boundPos;
    }

    @Override
    public void setBoundPos(BlockPos pos) {
        boundPos = pos;
    }

    @Override
    public String getBoundDim() {
        return boundDim;
    }

    @Override
    public void setBoundDim(String dimension) {
        boundDim = dimension;
    }

    public int killChance;

    @Override
    public int getKillChance() {
        return killChance;
    }

    @Override
    public void setKillChance(int ticks) {
        this.killChance = ticks;
    }

    public void warnKill(Player player) {
        killChance = 60;
        player.displayClientMessage(net.minecraft.network.chat.Component
                .translatable("info.goety.servant.tryKill", getDisplayName()), true);
    }

    @Override
    public void tryKill(Player player) {
        discard();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return entity == owner || super.isAlliedTo(entity);
    }

    public ItemStack getProjectile(ItemStack shootable) {
        return ItemStack.EMPTY;
    }

    public net.minecraft.world.damagesource.DamageSource getServantAttack() {
        return null;
    }
}
