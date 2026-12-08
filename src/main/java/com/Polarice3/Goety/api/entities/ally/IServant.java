package com.Polarice3.Goety.api.entities.ally;

import com.Polarice3.Goety.api.entities.IOwned;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IServant extends IOwned {
    int GUARDING_RANGE = 32;

    default boolean canWearArmor() {
        return false;
    }

    default boolean canWearArmorSlot(EquipmentSlot slot) {
        return canWearArmor();
    }

    default boolean canHaveWeapon() {
        return false;
    }

    boolean isWandering();
    void setWandering(boolean wandering);
    boolean isStaying();
    void setStaying(boolean staying);
    boolean canUpdateMove();
    void updateMoveMode(Player player);
    boolean isCommanded();
    void setCommandPos(BlockPos pos);
    BlockPos getCommandPos();
    void setCommandPos(BlockPos pos, boolean removeEntity);
    void setCommandPosEntity(LivingEntity entity);
    LivingEntity getCommandPosEntity();
    int getCommandTick();
    void setCommandTick(int ticks);

    default boolean canWander() {
        return true;
    }

    default boolean canStay() {
        return true;
    }

    default boolean canFollow() {
        return true;
    }

    default boolean canGuardArea() {
        return true;
    }

    default BlockPos getBoundPos() {
        return null;
    }

    default void setBoundPos(BlockPos pos) {
    }

    default String getBoundDim() {
        return Level.OVERWORLD.location().toString();
    }

    default void setBoundDim(String dimension) {
    }

    default boolean isGuardingArea() {
        return getBoundPos() != null;
    }

    default boolean isFollowing() {
        return !isWandering() && !isStaying() && !isGuardingArea() && canFollow();
    }

    default void setWandering() {
        setBoundPos(null);
        setWandering(true);
        setStaying(false);
    }

    default void setStaying() {
        setBoundPos(null);
        setWandering(false);
        setStaying(true);
    }

    default void setGuarding() {
        if (this instanceof LivingEntity living) {
            setBoundPos(living.blockPosition());
            setWandering(false);
            setStaying(false);
        }
    }

    default void setFollowing() {
        setBoundPos(null);
        setWandering(false);
        setStaying(false);
    }

    default void setCommandPosEntityOrder(LivingEntity entity) {
        setCommandPosEntity(entity);
    }

    default int getNoHealTime() {
        return 0;
    }

    default void setNoHealTime(int ticks) {
    }

    default int getKillChance() {
        return 0;
    }

    default void setKillChance(int ticks) {
    }

    void tryKill(Player player);

    default boolean isUpgraded() {
        return false;
    }

    default void setUpgraded(boolean upgraded) {
    }

    default void servantTick() {
    }

    default void healServant() {
    }

    default void commandMode() {
    }

    default void stayingMode() {
    }

    default void stayingPosition() {
    }

    default void readServantData(net.minecraft.nbt.CompoundTag tag) {
    }

    default void saveServantData(net.minecraft.nbt.CompoundTag tag) {
    }
}
