package cn.blockforge.generated.goetysupreme.magic.construct;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.CoalGolem;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.api.magic.IMold;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.common.research.ResearchList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * 煤炭傀儡的制作模具（照 Goety {@code RedstoneGolemMold} 1:1 改方块）。
 *
 * <p>相对红石版的三处改动：
 * <ul>
 *   <li><b>不要岩浆</b>：{@code LAVA_LOCATIONS} 整张表删掉，也不检查岩浆。</li>
 *   <li><b>钻石模具块换成铁块 / 深板岩砖</b>：
 *     底层 4 个全铁块；上层上下左右 4 个铁块、四个角 4 个深板岩砖。</li>
 *   <li><b>红石块换成高炉系</b>：中心 1 个强化高炉，它的上下左右 4 个高炉，其余 16 个煤炭块。</li>
 * </ul>
 *
 * <p>前置是战争卷轴（{@code ResearchList.WARRED}），和红石傀儡一致。
 */
public class CoalGolemMold implements IMold {

    // ===== 砖块（25 个，和红石版完全一致）=====
    private static final List<BlockPos> BOTTOM_STONE_LOCATIONS = List.of(
            new BlockPos(0, -1, 0),
            new BlockPos(0, -1, 1), new BlockPos(0, -1, -1),
            new BlockPos(1, -1, 0), new BlockPos(-1, -1, 0),
            new BlockPos(1, -1, 1), new BlockPos(1, -1, -1),
            new BlockPos(-1, -1, 1), new BlockPos(-1, -1, -1),
            new BlockPos(2, -1, 1), new BlockPos(2, -1, -1),
            new BlockPos(-2, -1, 1), new BlockPos(-2, -1, -1),
            new BlockPos(1, -1, 2), new BlockPos(-1, -1, 2),
            new BlockPos(1, -1, -2), new BlockPos(-1, -1, -2)
    );
    private static final List<BlockPos> ABOVE_STONE_LOCATIONS = List.of(
            new BlockPos(1, 0, 3), new BlockPos(-1, 0, 3),
            new BlockPos(1, 0, -3), new BlockPos(-1, 0, -3),
            new BlockPos(3, 0, 1), new BlockPos(3, 0, -1),
            new BlockPos(-3, 0, 1), new BlockPos(-3, 0, -1)
    );
    private static final List<BlockPos> STONE_LOCATIONS = concat(BOTTOM_STONE_LOCATIONS, ABOVE_STONE_LOCATIONS);

    // ===== 铁块：底层 4 个 + 上层上下左右 4 个 =====
    private static final List<BlockPos> IRON_LOCATIONS = List.of(
            // 底层 4 个（原 BOTTOM_DIAMOND_LOCATIONS）
            new BlockPos(2, -1, 0),
            new BlockPos(-2, -1, 0),
            new BlockPos(0, -1, 2),
            new BlockPos(0, -1, -2),
            // 上层上下左右 4 个
            new BlockPos(0, 0, 3),
            new BlockPos(0, 0, -3),
            new BlockPos(3, 0, 0),
            new BlockPos(-3, 0, 0)
    );

    // ===== 深板岩砖：上层四个角 =====
    private static final List<BlockPos> DEEPSLATE_TILE_LOCATIONS = List.of(
            new BlockPos(-2, 0, 2),
            new BlockPos(2, 0, 2),
            new BlockPos(2, 0, -2),
            new BlockPos(-2, 0, -2)
    );

    // ===== 强化高炉：正中心 =====
    private static final BlockPos CORE_POS = new BlockPos(0, 0, 0);

    // ===== 高炉：核心的上下左右 =====
    private static final List<BlockPos> FURNACE_LOCATIONS = List.of(
            new BlockPos(1, 0, 0),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(0, 0, -1)
    );

    // ===== 煤炭块：红石表里剩下的 16 个 =====
    private static final List<BlockPos> COAL_LOCATIONS = List.of(
            new BlockPos(1, 0, 1), new BlockPos(-1, 0, 1),
            new BlockPos(1, 0, -1), new BlockPos(-1, 0, -1),
            new BlockPos(0, 0, 2), new BlockPos(1, 0, 2), new BlockPos(-1, 0, 2),
            new BlockPos(0, 0, -2), new BlockPos(1, 0, -2), new BlockPos(-1, 0, -2),
            new BlockPos(2, 0, 0), new BlockPos(2, 0, 1), new BlockPos(2, 0, -1),
            new BlockPos(-2, 0, 0), new BlockPos(-2, 0, 1), new BlockPos(-2, 0, -1)
    );

    private static List<BlockPos> concat(List<BlockPos> a, List<BlockPos> b) {
        List<BlockPos> out = new ArrayList<>(a);
        out.addAll(b);
        return List.copyOf(out);
    }

    // ================= 校验 =================

    private static boolean checkStones(Level level, BlockPos base) {
        for (BlockPos rel : STONE_LOCATIONS) {
            BlockPos p = base.offset(rel);
            BlockState state = level.getBlockState(p);
            if (!state.getBlock().getDescriptionId().contains("bricks")) {
                return false;
            }
            if (!state.isCollisionShapeFullBlock(level, p)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkIron(Level level, BlockPos base) {
        for (BlockPos rel : IRON_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.IRON_BLOCK)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkDeepslateTiles(Level level, BlockPos base) {
        for (BlockPos rel : DEEPSLATE_TILE_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.DEEPSLATE_TILES)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkFurnaces(Level level, BlockPos base) {
        for (BlockPos rel : FURNACE_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.BLAST_FURNACE)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkCoal(Level level, BlockPos base) {
        for (BlockPos rel : COAL_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.COAL_BLOCK)) {
                return false;
            }
        }
        return true;
    }

    public static boolean checkBlocks(Level level, BlockPos base) {
        return level.getBlockState(base.offset(CORE_POS)).is(GeneratedMod.REINFORCED_BLAST_FURNACE_BLOCK.get())
                && checkStones(level, base)
                && checkIron(level, base)
                && checkDeepslateTiles(level, base)
                && checkFurnaces(level, base)
                && checkCoal(level, base);
    }

    @Override
    public boolean isStructureValid(Level level, BlockPos base) {
        return checkBlocks(level, base);
    }

    /** 每个玩家能拥有的煤炭傀儡上限，读 ServantCapConfig.coal_golem。 */
    public static boolean conditionsMet(Level level, Player player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return true;
        }
        return cn.blockforge.generated.goetysupreme.util.ServantLimits.hasRoom(
                serverLevel, player, ModEntityTypes.COAL_GOLEM.get());
    }

    // ================= 生成 =================

    @Override
    public boolean spawnServant(Player player, ItemStack stack, Level level, BlockPos base) {
        if (level.isClientSide) {
            return false;
        }
        if (!level.getBlockState(base.offset(CORE_POS)).is(GeneratedMod.REINFORCED_BLAST_FURNACE_BLOCK.get())) {
            return false;
        }
        if (!checkBlocks(level, base)) {
            return false;
        }
        if (!SEHelper.hasResearch(player, ResearchList.WARRED)) {
            player.displayClientMessage(Component.translatable("info.goety.research.fail"), true);
            return false;
        }
        if (!conditionsMet(level, player)) {
            player.displayClientMessage(Component.translatable("info.goety.summon.limit"), true);
            return false;
        }
        CoalGolem golem = ModEntityTypes.COAL_GOLEM.get().create(level);
        if (golem == null) {
            return false;
        }
        golem.setTrueOwner(player);
        golem.moveTo(base.getX() + 0.5D, base.getY() + 0.05D, base.getZ() + 0.5D, 0.0F, 0.0F);
        if (level instanceof ServerLevelAccessor accessor) {
            golem.finalizeSpawn(accessor, level.getCurrentDifficultyAt(base), MobSpawnType.MOB_SUMMONED, null, null);
        }
        if (!level.addFreshEntity(golem)) {
            return false;
        }
        // 成就「往日种种。。。」：只有通过模具（不是头骨复活）造出来才触发
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, golem);
        }
        level.playSound(null, base, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                    base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D, 24, 0.5D, 0.8D, 0.5D, 0.02D);
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                    base.getX() + 0.5D, base.getY() + 0.6D, base.getZ() + 0.5D, 16, 0.4D, 0.4D, 0.4D, 0.01D);
        }
        removeBlocks(level, base);
        stack.shrink(1);
        return true;
    }

    /** 清掉高炉系方块（强化高炉 + 4 高炉 + 16 煤炭块）。 */
    public static void removeBlocks(Level level, BlockPos base) {
        if (level.isClientSide) {
            return;
        }
        for (BlockPos rel : concat(List.of(CORE_POS), concat(FURNACE_LOCATIONS, COAL_LOCATIONS))) {
            BlockPos p = base.offset(rel);
            BlockState state = level.getBlockState(p);
            if (state.is(GeneratedMod.REINFORCED_BLAST_FURNACE_BLOCK.get())
                    || state.is(Blocks.BLAST_FURNACE)
                    || state.is(Blocks.COAL_BLOCK)) {
                level.levelEvent(2001, p, Block.getId(state));
                level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
            }
        }
    }
}
