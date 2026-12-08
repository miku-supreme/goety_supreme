package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.ReinforcedBlastFurnaceBlockEntity;

public class ReinforcedBlastFurnaceBlockEntity extends BlastFurnaceBlockEntity {
    public ReinforcedBlastFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return GeneratedMod.REINFORCED_BLAST_FURNACE_BLOCK_ENTITY.get();
    }

    @Override
    public Component getDefaultName() {
        return Component.translatable("block.goety_supreme.reinforced_blast_furnace");
    }

    /**
     * 燃料燃烧时间翻倍。
     *
     * <p>原版高炉的 {@code getBurnDuration} 是 {@code 熔炉燃料时长 / 2}（所以烧得快但总量一样），
     * 这里再 {@code × 2} 抵消回去 —— 强化高炉烧一块煤的时间是普通高炉的 2 倍，
     * 冶炼速度仍是高炉的 100 刻，等于同样燃料能炼两倍的量。
     */
    @Override
    public int getBurnDuration(ItemStack fuel) {
        return super.getBurnDuration(fuel) * 2;
    }
}
