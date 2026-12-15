package cn.blockforge.generated.goetysupreme.magic.construct;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.api.magic.IMold;
import com.Polarice3.Goety.common.research.ResearchList;
import com.Polarice3.Goety.utils.SEHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 海晶石巨像的制作模具（照 Goety {@code RedstoneGolemMold} / 本工程 {@code CoalGolemMold} 1:1 改方块）。
 *
 * <p>结构来自用户 2026-12-09 提供的 {@code golem2.nbt}（核心在正中心，坐标为相对核心的偏移）：
 * <ul>
 *   <li>16 个 {@code goety:diamond_mold_block}（钻石模具标记，保留不消耗）；</li>
 *   <li>16 个暗海晶石（保留不消耗）；</li>
 *   <li>60 个海晶石 + 32 个海晶石砖 + 4 个海晶灯 + 1 个海晶核心（上层填料，召唤时消耗）；</li>
 *   <li>下层底座另有 24 个钻石模具块、40 个暗海晶石、32 个海晶石砖、1 个海晶灯（保留）。</li>
 * </ul>
 *
 * <p>前置是终结卷轴（{@code ResearchList.TERMINUS}），触发是右键海晶核心 + 活力核心。
 */
public class PrismarineGolemMold implements IMold {

    private static final ResourceLocation DIAMOND_MOLD_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "diamond_mold_block");

    // ===== 钻石模具标记（16 个，保留）=====
    private static final List<BlockPos> DIAMOND_MOLD_LOCATIONS = List.of(
            new BlockPos(-6, 0, -2), new BlockPos(-6, 0, 0), new BlockPos(-6, 0, 2),
            new BlockPos(-4, 0, -4), new BlockPos(-4, 0, 4),
            new BlockPos(-2, 0, -6), new BlockPos(-2, 0, 6),
            new BlockPos(0, 0, -6), new BlockPos(0, 0, 6),
            new BlockPos(2, 0, -6), new BlockPos(2, 0, 6),
            new BlockPos(4, 0, -4), new BlockPos(4, 0, 4),
            new BlockPos(6, 0, -2), new BlockPos(6, 0, 0), new BlockPos(6, 0, 2)
    );

    // ===== 暗海晶石（16 个，保留）=====
    private static final List<BlockPos> DARK_PRISMARINE_LOCATIONS = List.of(
            new BlockPos(-6, 0, -1), new BlockPos(-6, 0, 1),
            new BlockPos(-5, 0, -3), new BlockPos(-5, 0, 3),
            new BlockPos(-3, 0, -5), new BlockPos(-3, 0, 5),
            new BlockPos(-1, 0, -6), new BlockPos(-1, 0, 6),
            new BlockPos(1, 0, -6), new BlockPos(1, 0, 6),
            new BlockPos(3, 0, -5), new BlockPos(3, 0, 5),
            new BlockPos(5, 0, -3), new BlockPos(5, 0, 3),
            new BlockPos(6, 0, -1), new BlockPos(6, 0, 1)
    );

    // ===== 海晶石（60 个，消耗）=====
    private static final List<BlockPos> PRISMARINE_LOCATIONS = List.of(
            new BlockPos(-5, 0, -2), new BlockPos(-5, 0, -1), new BlockPos(-5, 0, 0),
            new BlockPos(-5, 0, 1), new BlockPos(-5, 0, 2),
            new BlockPos(-4, 0, -3), new BlockPos(-4, 0, -2), new BlockPos(-4, 0, -1),
            new BlockPos(-4, 0, 0), new BlockPos(-4, 0, 1), new BlockPos(-4, 0, 2),
            new BlockPos(-4, 0, 3),
            new BlockPos(-3, 0, -4), new BlockPos(-3, 0, -3), new BlockPos(-3, 0, -2),
            new BlockPos(-3, 0, 2), new BlockPos(-3, 0, 3), new BlockPos(-3, 0, 4),
            new BlockPos(-2, 0, -5), new BlockPos(-2, 0, -4), new BlockPos(-2, 0, -3),
            new BlockPos(-2, 0, 3), new BlockPos(-2, 0, 4), new BlockPos(-2, 0, 5),
            new BlockPos(-1, 0, -5), new BlockPos(-1, 0, -4),
            new BlockPos(-1, 0, 4), new BlockPos(-1, 0, 5),
            new BlockPos(0, 0, -5), new BlockPos(0, 0, -4),
            new BlockPos(0, 0, 4), new BlockPos(0, 0, 5),
            new BlockPos(1, 0, -5), new BlockPos(1, 0, -4),
            new BlockPos(1, 0, 4), new BlockPos(1, 0, 5),
            new BlockPos(2, 0, -5), new BlockPos(2, 0, -4), new BlockPos(2, 0, -3),
            new BlockPos(2, 0, 3), new BlockPos(2, 0, 4), new BlockPos(2, 0, 5),
            new BlockPos(3, 0, -4), new BlockPos(3, 0, -3), new BlockPos(3, 0, -2),
            new BlockPos(3, 0, 2), new BlockPos(3, 0, 3), new BlockPos(3, 0, 4),
            new BlockPos(4, 0, -3), new BlockPos(4, 0, -2), new BlockPos(4, 0, -1),
            new BlockPos(4, 0, 0), new BlockPos(4, 0, 1), new BlockPos(4, 0, 2),
            new BlockPos(4, 0, 3),
            new BlockPos(5, 0, -2), new BlockPos(5, 0, -1), new BlockPos(5, 0, 0),
            new BlockPos(5, 0, 1), new BlockPos(5, 0, 2)
    );

    // ===== 海晶石砖（32 个，消耗）=====
    private static final List<BlockPos> PRISMARINE_BRICKS_LOCATIONS = List.of(
            new BlockPos(-3, 0, -1), new BlockPos(-3, 0, 0), new BlockPos(-3, 0, 1),
            new BlockPos(-2, 0, -2), new BlockPos(-2, 0, -1), new BlockPos(-2, 0, 0),
            new BlockPos(-2, 0, 1), new BlockPos(-2, 0, 2),
            new BlockPos(-1, 0, -3), new BlockPos(-1, 0, -2), new BlockPos(-1, 0, -1),
            new BlockPos(-1, 0, 1), new BlockPos(-1, 0, 2), new BlockPos(-1, 0, 3),
            new BlockPos(0, 0, -3), new BlockPos(0, 0, -2),
            new BlockPos(0, 0, 2), new BlockPos(0, 0, 3),
            new BlockPos(1, 0, -3), new BlockPos(1, 0, -2), new BlockPos(1, 0, -1),
            new BlockPos(1, 0, 1), new BlockPos(1, 0, 2), new BlockPos(1, 0, 3),
            new BlockPos(2, 0, -2), new BlockPos(2, 0, -1), new BlockPos(2, 0, 0),
            new BlockPos(2, 0, 1), new BlockPos(2, 0, 2),
            new BlockPos(3, 0, -1), new BlockPos(3, 0, 0), new BlockPos(3, 0, 1)
    );

    // ===== 海晶灯（4 个，消耗）=====
    private static final List<BlockPos> SEA_LANTERN_LOCATIONS = List.of(
            new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1),
            new BlockPos(0, 0, 1), new BlockPos(1, 0, 0)
    );

    // 完整 NBT 补全的下层底座（相对上层海晶核心 y=-1），唤醒后整层保留。
    private static final List<BlockPos> FOUNDATION_MOLD_LOCATIONS = List.of(
            new BlockPos(-5, -1, -2), new BlockPos(-5, -1, 0), new BlockPos(-5, -1, 2),
            new BlockPos(-4, -1, -1), new BlockPos(-4, -1, 1), new BlockPos(-2, -1, -5),
            new BlockPos(-2, -1, 5), new BlockPos(-1, -1, -4), new BlockPos(-1, -1, 0),
            new BlockPos(-1, -1, 4), new BlockPos(0, -1, -5), new BlockPos(0, -1, -1),
            new BlockPos(0, -1, 1), new BlockPos(0, -1, 5), new BlockPos(1, -1, -4),
            new BlockPos(1, -1, 0), new BlockPos(1, -1, 4), new BlockPos(2, -1, -5),
            new BlockPos(2, -1, 5), new BlockPos(4, -1, -1), new BlockPos(4, -1, 1),
            new BlockPos(5, -1, -2), new BlockPos(5, -1, 0), new BlockPos(5, -1, 2)
    );

    private static final List<BlockPos> FOUNDATION_DARK_LOCATIONS = List.of(
            new BlockPos(-5, -1, -1), new BlockPos(-5, -1, 1), new BlockPos(-4, -1, -3),
            new BlockPos(-4, -1, -2), new BlockPos(-4, -1, 2), new BlockPos(-4, -1, 3),
            new BlockPos(-3, -1, -4), new BlockPos(-3, -1, -3), new BlockPos(-3, -1, 3),
            new BlockPos(-3, -1, 4), new BlockPos(-2, -1, -4), new BlockPos(-2, -1, -1),
            new BlockPos(-2, -1, 1), new BlockPos(-2, -1, 4), new BlockPos(-1, -1, -5),
            new BlockPos(-1, -1, -2), new BlockPos(-1, -1, -1), new BlockPos(-1, -1, 1),
            new BlockPos(-1, -1, 2), new BlockPos(-1, -1, 5), new BlockPos(1, -1, -5),
            new BlockPos(1, -1, -2), new BlockPos(1, -1, -1), new BlockPos(1, -1, 1),
            new BlockPos(1, -1, 2), new BlockPos(1, -1, 5), new BlockPos(2, -1, -4),
            new BlockPos(2, -1, -1), new BlockPos(2, -1, 1), new BlockPos(2, -1, 4),
            new BlockPos(3, -1, -4), new BlockPos(3, -1, -3), new BlockPos(3, -1, 3),
            new BlockPos(3, -1, 4), new BlockPos(4, -1, -3), new BlockPos(4, -1, -2),
            new BlockPos(4, -1, 2), new BlockPos(4, -1, 3), new BlockPos(5, -1, -1),
            new BlockPos(5, -1, 1)
    );

    private static final List<BlockPos> FOUNDATION_BRICKS_LOCATIONS = List.of(
            new BlockPos(-4, -1, 0), new BlockPos(-3, -1, -2), new BlockPos(-3, -1, -1),
            new BlockPos(-3, -1, 0), new BlockPos(-3, -1, 1), new BlockPos(-3, -1, 2),
            new BlockPos(-2, -1, -3), new BlockPos(-2, -1, -2), new BlockPos(-2, -1, 0),
            new BlockPos(-2, -1, 2), new BlockPos(-2, -1, 3), new BlockPos(-1, -1, -3),
            new BlockPos(-1, -1, 3), new BlockPos(0, -1, -4), new BlockPos(0, -1, -3),
            new BlockPos(0, -1, -2), new BlockPos(0, -1, 2), new BlockPos(0, -1, 3),
            new BlockPos(0, -1, 4), new BlockPos(1, -1, -3), new BlockPos(1, -1, 3),
            new BlockPos(2, -1, -3), new BlockPos(2, -1, -2), new BlockPos(2, -1, 0),
            new BlockPos(2, -1, 2), new BlockPos(2, -1, 3), new BlockPos(3, -1, -2),
            new BlockPos(3, -1, -1), new BlockPos(3, -1, 0), new BlockPos(3, -1, 1),
            new BlockPos(3, -1, 2), new BlockPos(4, -1, 0)
    );

    private static final List<BlockPos> FOUNDATION_LANTERN_LOCATIONS = List.of(
            new BlockPos(0, -1, 0)
    );

    private static Block diamondMoldBlock() {
        return ForgeRegistries.BLOCKS.getValue(DIAMOND_MOLD_BLOCK_ID);
    }

    // ================= 校验 =================

    private static boolean checkDiamondMold(Level level, BlockPos base) {
        Block mold = diamondMoldBlock();
        if (mold == null) {
            return false;
        }
        for (BlockPos rel : DIAMOND_MOLD_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(mold)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkDarkPrismarine(Level level, BlockPos base) {
        for (BlockPos rel : DARK_PRISMARINE_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.DARK_PRISMARINE)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkPrismarine(Level level, BlockPos base) {
        for (BlockPos rel : PRISMARINE_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.PRISMARINE)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkPrismarineBricks(Level level, BlockPos base) {
        for (BlockPos rel : PRISMARINE_BRICKS_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.PRISMARINE_BRICKS)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkSeaLantern(Level level, BlockPos base) {
        for (BlockPos rel : SEA_LANTERN_LOCATIONS) {
            if (!level.getBlockState(base.offset(rel)).is(Blocks.SEA_LANTERN)) {
                return false;
            }
        }
        return true;
    }

    private static boolean checkFoundation(Level level, BlockPos base) {
        Block mold = diamondMoldBlock();
        return mold != null
                && checkFoundationMaterial(level, base, FOUNDATION_MOLD_LOCATIONS, mold)
                && checkFoundationMaterial(level, base, FOUNDATION_DARK_LOCATIONS, Blocks.DARK_PRISMARINE)
                && checkFoundationMaterial(level, base, FOUNDATION_BRICKS_LOCATIONS, Blocks.PRISMARINE_BRICKS)
                && checkFoundationMaterial(level, base, FOUNDATION_LANTERN_LOCATIONS, Blocks.SEA_LANTERN);
    }

    private static boolean checkFoundationMaterial(Level level, BlockPos base, List<BlockPos> positions, Block block) {
        for (BlockPos rel : positions) {
            if (!level.getBlockState(base.offset(rel)).is(block)) {
                return false;
            }
        }
        return true;
    }

    public static boolean checkBlocks(Level level, BlockPos base) {
        return level.getBlockState(base).is(GeneratedMod.PRISMARINE_CORE_BLOCK.get())
                && checkDiamondMold(level, base)
                && checkDarkPrismarine(level, base)
                && checkPrismarine(level, base)
                && checkPrismarineBricks(level, base)
                && checkSeaLantern(level, base)
                && checkFoundation(level, base);
    }

    @Override
    public boolean isStructureValid(Level level, BlockPos base) {
        return checkBlocks(level, base);
    }

    /** 每个玩家能拥有的海晶石巨像上限，读 ServantCapConfig.prismarine_golem。 */
    public static boolean conditionsMet(Level level, Player player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return true;
        }
        return ServantLimits.hasRoom(serverLevel, player, ModEntityTypes.PRISMARINE_GOLEM.get());
    }

    // ================= 生成 =================

    @Override
    public boolean spawnServant(Player player, ItemStack stack, Level level, BlockPos base) {
        if (level.isClientSide) {
            return false;
        }
        if (!level.getBlockState(base).is(GeneratedMod.PRISMARINE_CORE_BLOCK.get())) {
            return false;
        }
        if (!checkBlocks(level, base)) {
            return false;
        }
        if (!SEHelper.hasResearch(player, ResearchList.TERMINUS)) {
            player.displayClientMessage(Component.translatable("info.goety.research.fail"), true);
            return false;
        }
        if (!conditionsMet(level, player)) {
            player.displayClientMessage(Component.translatable("info.goety.summon.limit"), true);
            return false;
        }
        PrismarineGolem golem = ModEntityTypes.PRISMARINE_GOLEM.get().create(level);
        if (golem == null) {
            return false;
        }
        golem.setTrueOwner(player);
        // 结构为上层填料与下层底座；底座和上层外圈保留，巨像生成在上层正上方。
        golem.moveTo(base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D, 0.0F, 0.0F);
        if (level instanceof ServerLevelAccessor accessor) {
            golem.finalizeSpawn(accessor, level.getCurrentDifficultyAt(base), MobSpawnType.MOB_SUMMONED, null, null);
        }
        golem.beginActivation();
        if (!level.addFreshEntity(golem)) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, golem);
        }
        level.playSound(null, base, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.NAUTILUS,
                    base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D, 24, 0.8D, 0.8D, 0.8D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP,
                    base.getX() + 0.5D, base.getY() + 0.6D, base.getZ() + 0.5D, 16, 0.4D, 0.4D, 0.4D, 0.01D);
        }
        removeBlocks(level, base);
        stack.shrink(1);
        return true;
    }

    /** 消耗海晶石 + 海晶石砖 + 海晶灯 + 海晶核心；保留上层外圈与完整下层底座。 */
    public static void removeBlocks(Level level, BlockPos base) {
        if (level.isClientSide) {
            return;
        }
        for (BlockPos rel : PRISMARINE_LOCATIONS) {
            clearIf(level, base.offset(rel), Blocks.PRISMARINE);
        }
        for (BlockPos rel : PRISMARINE_BRICKS_LOCATIONS) {
            clearIf(level, base.offset(rel), Blocks.PRISMARINE_BRICKS);
        }
        for (BlockPos rel : SEA_LANTERN_LOCATIONS) {
            clearIf(level, base.offset(rel), Blocks.SEA_LANTERN);
        }
        clearIf(level, base, GeneratedMod.PRISMARINE_CORE_BLOCK.get());
    }

    private static void clearIf(Level level, BlockPos pos, Block expected) {
        BlockState state = level.getBlockState(pos);
        if (state.is(expected)) {
            level.levelEvent(2001, pos, Block.getId(state));
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }
}
