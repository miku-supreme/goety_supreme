package fuzs.mutantmonsters.world.entity.projectile;

import fuzs.mutantmonsters.world.entity.mutant.MutantSnowGolem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

public class ThrowableBlock extends ThrowableProjectile {
    public ThrowableBlock(EntityType<? extends ThrowableBlock> entityType, Level level) {
        super(entityType, level);
    }

    public ThrowableBlock(double x, double y, double z, LivingEntity owner) {
        this(null, owner.level());
    }

    public ThrowableBlock(MutantSnowGolem golem) {
        this(null, golem.level());
    }

    public ThrowableBlock(fuzs.mutantmonsters.world.entity.mutant.MutantEnderman enderman, int arm) {
        this(null, enderman.level());
    }

    public ThrowableBlock(net.minecraft.world.entity.player.Player player, BlockState state, BlockPos pos) {
        this(null, player.level());
    }

    public BlockState getBlockState() {
        return null;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    @Override
    protected void defineSynchedData() {
    }

    public boolean isHeld() {
        return false;
    }

    @Override
    protected void onHit(HitResult result) {
    }
}
