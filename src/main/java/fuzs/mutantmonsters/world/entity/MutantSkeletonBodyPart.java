package fuzs.mutantmonsters.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public class MutantSkeletonBodyPart extends Entity {
    public MutantSkeletonBodyPart(EntityType<? extends MutantSkeletonBodyPart> entityType, Level level) {
        super(entityType, level);
    }

    public MutantSkeletonBodyPart(Level level, Mob owner, int part) {
        super(null, level);
    }

    public int getPart() {
        return 0;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
