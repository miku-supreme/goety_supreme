package cn.blockforge.generated.goetysupreme.block;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.entity.PrismarineGolemSkullBlockEntity;
import com.Polarice3.Goety.common.blocks.WallRedstoneGolemSkullBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 海晶石巨像头骨（墙挂版）—— 照 {@link WallRedstoneGolemSkullBlock} 复制，
 * 破坏与放置时的处理转交给站立版 {@link PrismarineGolemSkullBlock}（这样召唤阵判定与掉落物都是海晶石版）。
 */
public class WallPrismarineGolemSkullBlock extends WallRedstoneGolemSkullBlock {

    @Override
    public void setOwner(ItemStack stack, BlockEntity blockEntity) {
        GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK.get().setOwner(stack, blockEntity);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PrismarineGolemSkullBlockEntity(pos, state);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack stack) {
        GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK.get().playerDestroy(level, player, pos, state, blockEntity, stack);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK.get().setPlacedBy(level, pos, state, placer, stack);
    }
}
