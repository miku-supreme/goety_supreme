package cn.blockforge.generated.goetysupreme.block;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.block.entity.CoalGolemSkullBlockEntity;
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
 * 煤炭傀儡头骨（墙挂版）—— 照 {@link WallRedstoneGolemSkullBlock} 复制，
 * 破坏与放置时的处理转交给站立版 {@link CoalGolemSkullBlock}（这样召唤阵判定与掉落物都是煤炭版）。
 */
public class WallCoalGolemSkullBlock extends WallRedstoneGolemSkullBlock {

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoalGolemSkullBlockEntity(pos, state);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack stack) {
        GeneratedMod.COAL_GOLEM_SKULL_BLOCK.get().playerDestroy(level, player, pos, state, blockEntity, stack);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        GeneratedMod.COAL_GOLEM_SKULL_BLOCK.get().setPlacedBy(level, pos, state, placer, stack);
    }
}
