package cn.blockforge.generated.goetysupreme.block;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.entity.PrismarineGolemSkullBlockEntity;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import cn.blockforge.generated.goetysupreme.item.PrismarineGolemSkullItem;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.RedstoneGolemSkullBlock;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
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

/** 头骨行为复用现有傀儡头骨；复活阵按红石巨兽的五层七列结构替换材料。 */
public class PrismarineGolemSkullBlock extends RedstoneGolemSkullBlock {
    @Nullable private BlockPattern resurrection;

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PrismarineGolemSkullBlockEntity(pos, state);
    }

    @Override
    public void setOwner(ItemStack stack, BlockEntity blockEntity) {
        if (blockEntity instanceof PrismarineGolemSkullBlockEntity skull) {
            // 直接保留 UUID，主人离线时挖掉头骨也不能丢失归属。
            PrismarineGolemSkullItem.setOwnerData(stack, skull.getOwnerId(), skull.getOwnerName());
        }
    }

    @Override
    public boolean canSpawnGolem(LevelReader level, BlockPos pos) {
        return getResurrectionPattern().find(level, pos) != null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof PrismarineGolemSkullBlockEntity skull) {
            skull.setOwnerId(PrismarineGolemSkullItem.getOwnerID(stack));
            skull.setOwnerName(PrismarineGolemSkullItem.getOwnerName(stack));
            skull.setCustomName(PrismarineGolemSkullItem.getCustomName(stack));
            skull.setChanged();
        }
        if (level instanceof ServerLevel server) {
            tryResurrect(server, pos, placer, stack);
        }
    }

    /** 先核验主人上限、创建和加入实体成功，最后才消耗阵列，失败保留全部材料。 */
    private void tryResurrect(ServerLevel level, BlockPos pos,
                              @Nullable LivingEntity placer, ItemStack stack) {
        BlockPattern.BlockPatternMatch match = getResurrectionPattern().find(level, pos);
        if (match == null || match.getUp() != Direction.UP
                || !match.getForwards().getAxis().isHorizontal()) {
            return;
        }
        UUID ownerId = PrismarineGolemSkullItem.getOwnerID(stack);
        if (ownerId == null && placer != null) {
            ownerId = placer.getUUID();
        }
        if (ownerId != null) {
            int owned = 0;
            int limit = ServantLimits.limitFor(ModEntityTypes.PRISMARINE_GOLEM.get());
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof PrismarineGolem golem && golem.isAlive()
                        && ownerId.equals(golem.getOwnerId())) {
                    ++owned;
                }
            }
            if (owned >= limit) {
                if (placer instanceof Player player) {
                    player.displayClientMessage(Component.translatable("info.goety.summon.limit"), true);
                }
                return;
            }
        }
        PrismarineGolem golem = ModEntityTypes.PRISMARINE_GOLEM.get().create(level);
        if (golem == null) {
            return;
        }
        golem.setOwnerId(ownerId);
        String name = PrismarineGolemSkullItem.getCustomName(stack);
        if (name != null) {
            golem.setCustomName(Component.literal(name));
        }
        BlockPos base = match.getBlock(3, 4, 0).getPos();
        // 与头骨复活的既有 moveTo 偏移一致，水平位置取七列阵列正中。
        golem.moveTo(base.getX() + 0.5D, base.getY() + 0.05D, base.getZ() + 0.5D, 0.0F, 0.0F);
        golem.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
        golem.beginActivation();
        if (!level.addFreshEntity(golem)) {
            return;
        }
        // 与红石巨兽头颅复活一致：五层阵列（包括三块模具）全部消耗。
        for (int x = 0; x < getResurrectionPattern().getWidth(); ++x) {
            for (int y = 0; y < getResurrectionPattern().getHeight(); ++y) {
                BlockInWorld block = match.getBlock(x, y, 0);
                BlockState previous = block.getState();
                if (!previous.isAir()) {
                    level.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), 2);
                    level.levelEvent(2001, block.getPos(), Block.getId(previous));
                }
            }
        }
        for (int x = 0; x < getResurrectionPattern().getWidth(); ++x) {
            for (int y = 0; y < getResurrectionPattern().getHeight(); ++y) {
                level.blockUpdated(match.getBlock(x, y, 0).getPos(), Blocks.AIR);
            }
        }
    }

    public BlockPattern getResurrectionPattern() {
        if (resurrection == null) {
            resurrection = BlockPatternBuilder.start()
                    .aisle("~~~H~~~", "DPBLBPD", "PBLCLBP", "~PBLBP~", "~PPDPP~")
                    .where('H', BlockInWorld.hasState(state ->
                            state.is(GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK.get())
                                    || state.is(GeneratedMod.WALL_PRISMARINE_GOLEM_SKULL_BLOCK.get())))
                    .where('P', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.PRISMARINE)))
                    .where('B', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.PRISMARINE_BRICKS)))
                    .where('L', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SEA_LANTERN)))
                    .where('C', BlockInWorld.hasState(BlockStatePredicate.forBlock(GeneratedMod.PRISMARINE_CORE_BLOCK.get())))
                    .where('D', BlockInWorld.hasState(BlockStatePredicate.forBlock(ModBlocks.DIAMOND_MOLD_BLOCK.get())))
                    .where('~', block -> block.getState().isAir())
                    .build();
        }
        return resurrection;
    }
}
