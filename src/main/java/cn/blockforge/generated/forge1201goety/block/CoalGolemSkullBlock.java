package cn.blockforge.generated.goetysupreme.block;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.entity.CoalGolemSkullBlockEntity;
import cn.blockforge.generated.goetysupreme.entity.CoalGolem;
import cn.blockforge.generated.goetysupreme.item.CoalGolemSkullItem;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.RedstoneGolemSkullBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import org.jetbrains.annotations.Nullable;

/**
 * 煤炭傀儡头骨 —— 整套照 Goety 的 {@link RedstoneGolemSkullBlock}（站立版）1:1 复制，
 * 只改两处：① 方块的 BlockEntity 换成 {@link CoalGolemSkullBlockEntity}；
 * ② 摆出召唤阵时生成的是<b>煤炭傀儡</b>（{@code ModEntityTypes.COAL_GOLEM}）而不是红石傀儡。
 * <p>
 * 之所以继承而不是重写，是因为 Goety 的 {@code ModISTER} 和
 * {@code RedstoneGolemSkullBlockEntityRenderer} 都按 {@code instanceof RedstoneGolemSkullBlock} 判断，
 * 继承后物品手持渲染 / 方块 BER 会自动套用，模型与 layer 都不用重做。
 * <p>
 * 召唤阵（与红石傀儡完全一致）：4 层，最底一层中间是钻石模具方块，上面三层红石块，最顶中间放头骨。
 */
public class CoalGolemSkullBlock extends RedstoneGolemSkullBlock {

    @Nullable
    private BlockPattern coalGolemBase;
    @Nullable
    private BlockPattern coalGolemFull;

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoalGolemSkullBlockEntity(pos, state);
    }

    @Override
    public boolean canSpawnGolem(LevelReader level, BlockPos pos) {
        return this.getOrCreateCoalGolemBase().find(level, pos) != null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        boolean failed = true;
        if (this.canSpawnGolem(level, pos)) {
            failed = !this.trySpawnCoalGolem(placer, level, pos, stack);
        }
        if (failed) {
            BlockEntity tileEntity = level.getBlockEntity(pos);
            if (tileEntity instanceof CoalGolemSkullBlockEntity blockEntity) {
                blockEntity.setOwnerId(CoalGolemSkullItem.getOwnerID(stack));
                String customName = CoalGolemSkullItem.getCustomName(stack);
                if (customName != null) {
                    blockEntity.setCustomName(customName);
                }
            }
        }
    }

    /** 照 {@code RedstoneGolemSkullBlock#trySpawnGolem}，把生成物换成煤炭傀儡。 */
    private boolean trySpawnCoalGolem(@Nullable LivingEntity placer, Level level, BlockPos pos, ItemStack stack) {
        BlockPattern.BlockPatternMatch match = this.getOrCreateCoalGolemFull().find(level, pos);
        if (match == null) {
            return false;
        }
        for (int width = 0; width < this.getOrCreateCoalGolemFull().getWidth(); ++width) {
            for (int height = 0; height < this.getOrCreateCoalGolemFull().getHeight(); ++height) {
                BlockInWorld blockInWorld = match.getBlock(width, height, 0);
                level.setBlock(blockInWorld.getPos(), Blocks.AIR.defaultBlockState(), 2);
                level.levelEvent(2001, blockInWorld.getPos(), Block.getId(blockInWorld.getState()));
            }
        }
        BlockPos spawnPos = match.getBlock(1, 2, 0).getPos();
        // 仆从数量上限：和模具走同一份配置（ServantCapConfig.coal_golem）
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel
                && placer instanceof net.minecraft.world.entity.player.Player ownerPlayer
                && !cn.blockforge.generated.goetysupreme.util.ServantLimits.hasRoom(
                        serverLevel, ownerPlayer, ModEntityTypes.COAL_GOLEM.get())) {
            return false;
        }
        CoalGolem golem = ModEntityTypes.COAL_GOLEM.get().create(level);
        if (golem == null) {
            return false;
        }
        if (CoalGolemSkullItem.getOwnerID(stack) != null) {
            golem.setOwnerId(CoalGolemSkullItem.getOwnerID(stack));
        } else if (placer != null) {
            golem.setTrueOwner(placer);
        }
        String customName = CoalGolemSkullItem.getCustomName(stack);
        if (customName != null) {
            golem.setCustomName(Component.literal(customName));
        }
        golem.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY() + 0.05D, spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
        if (level instanceof ServerLevel serverLevel) {
            golem.finalizeSpawn(serverLevel, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
        }
        level.addFreshEntity(golem);
        for (int width = 0; width < this.getOrCreateCoalGolemFull().getWidth(); ++width) {
            for (int height = 0; height < this.getOrCreateCoalGolemFull().getHeight(); ++height) {
                BlockInWorld blockInWorld = match.getBlock(width, height, 0);
                level.blockUpdated(blockInWorld.getPos(), Blocks.AIR);
            }
        }
        return true;
    }

    private BlockPattern getOrCreateCoalGolemBase() {
        if (this.coalGolemBase == null) {
            this.coalGolemBase = BlockPatternBuilder.start()
                    .aisle("~~ ~~", "#####", "~###~", "~~D~~")
                    .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.COAL_BLOCK)))
                    .where('D', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.BLAST_FURNACE)))
                    .where('~', blockInWorld -> blockInWorld.getState().isAir())
                    .build();
        }
        return this.coalGolemBase;
    }

    private BlockPattern getOrCreateCoalGolemFull() {
        if (this.coalGolemFull == null) {
            this.coalGolemFull = BlockPatternBuilder.start()
                    .aisle("~~^~~", "#####", "~###~", "~~D~~")
                    .where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(GeneratedMod.COAL_GOLEM_SKULL_BLOCK.get())
                            .or(BlockStatePredicate.forBlock(GeneratedMod.WALL_COAL_GOLEM_SKULL_BLOCK.get()))))
                    .where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.COAL_BLOCK)))
                    .where('D', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.BLAST_FURNACE)))
                    .where('~', blockInWorld -> blockInWorld.getState().isAir())
                    .build();
        }
        return this.coalGolemFull;
    }
}
