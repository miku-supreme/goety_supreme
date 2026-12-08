package cn.blockforge.generated.goetysupreme.block.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.common.blocks.entities.RedstoneGolemSkullBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 煤炭傀儡头骨的方块实体 —— 直接继承 Goety 的 {@code RedstoneGolemSkullBlockEntity}，
 * owner / 自定义名 / 同步逻辑全部原样复用，只把注册类型换成我们自己的。
 */
public class CoalGolemSkullBlockEntity extends RedstoneGolemSkullBlockEntity {

    public CoalGolemSkullBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return GeneratedMod.COAL_GOLEM_SKULL_BLOCK_ENTITY.get();
    }
}
