package cn.blockforge.generated.goetysupreme.block.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 青苹果宝箱的方块实体。
 *
 * <p>照 Goety 的 {@code LoftyChestBlockEntity} 原样复制，只把方块实体类型换成我们自己的。
 */
public class GreenSmithChestBlockEntity extends ChestBlockEntity {

    protected GreenSmithChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public GreenSmithChestBlockEntity(BlockPos pos, BlockState state) {
        super(GeneratedMod.GREEN_SMITH_CHEST_BLOCK_ENTITY.get(), pos, state);
    }
}
