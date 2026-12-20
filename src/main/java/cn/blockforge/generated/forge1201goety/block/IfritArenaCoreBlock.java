package cn.blockforge.generated.goetysupreme.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.IfritArenaCoreBlock;
import cn.blockforge.generated.goetysupreme.entity.IfritArenaCoreBlockEntity;

public final class IfritArenaCoreBlock extends BaseEntityBlock {

    public IfritArenaCoreBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .noCollission()
                .noOcclusion()
                .strength(-1.0F, 3600000.0F)
                .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                .sound(SoundType.STONE)
                .noLootTable());
    }

    @Override
    public boolean canEntityDestroy(BlockState state, net.minecraft.world.level.BlockGetter level,
                                    BlockPos pos, net.minecraft.world.entity.Entity entity) {
        return false;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof IfritArenaCoreBlockEntity core) {
            core.cancelEffect();
        }
        super.onRemove(state,level,pos,next,moving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IfritArenaCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        if (type == GeneratedMod.IFRIT_ARENA_CORE_ENTITY.get()) {
            BlockEntityTicker<IfritArenaCoreBlockEntity> ticker = IfritArenaCoreBlockEntity::serverTick;
            return castTicker(ticker);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> BlockEntityTicker<T> castTicker(BlockEntityTicker<?> ticker) {
        return (BlockEntityTicker<T>) ticker;
    }
}
