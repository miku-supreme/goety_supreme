package fuzs.mutantmonsters.world.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public class SkullSpirit extends Entity {
    public SkullSpirit(EntityType<? extends SkullSpirit> type, Level level) {
        super(type, level);
    }

    public SkullSpirit(Level level, Mob target) {
        this((EntityType<? extends SkullSpirit>) target.getType(), level);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }
}
