package cn.blockforge.generated.goetysupreme.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import cn.blockforge.generated.goetysupreme.util.VitalityPumpkinConstructions;
import cn.blockforge.generated.goetysupreme.api.VitalityPumpkinHead;
import cn.blockforge.generated.goetysupreme.block.VitalityPumpkinLanternBlock;

public final class VitalityPumpkinLanternBlock extends CarvedPumpkinBlock implements VitalityPumpkinHead {
    public VitalityPumpkinLanternBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.JACK_O_LANTERN));
    }

    /**
     * 照 Goety RedstoneGolemSkullBlock#setPlacedBy：主人就是放南瓜的人，不搜周围玩家。
     */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
            net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        VitalityPumpkinConstructions.trySummonServant(level, pos, placer);
    }
}
