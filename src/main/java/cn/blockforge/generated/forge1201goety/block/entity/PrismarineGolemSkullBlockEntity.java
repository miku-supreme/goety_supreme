package cn.blockforge.generated.goetysupreme.block.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.common.blocks.entities.RedstoneGolemSkullBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 复用已有头骨的主人、自定义名和网络同步，另存主人显示名供离线掉落。 */
public class PrismarineGolemSkullBlockEntity extends RedstoneGolemSkullBlockEntity {
    private String ownerName = "";

    public PrismarineGolemSkullBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK_ENTITY.get();
    }

    @Override
    public ResourceLocation getNoteBlockSound() {
        return GeneratedMod.PRISMARINE_GOLEM_ROAR.get().getLocation();
    }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String name) { ownerName = name == null ? "" : name; }

    @Override
    public CompoundTag writeNetwork(CompoundTag tag) {
        super.writeNetwork(tag);
        if (!ownerName.isEmpty()) tag.putString("owner_name", ownerName);
        return tag;
    }

    @Override
    public void readNetwork(CompoundTag tag) {
        super.readNetwork(tag);
        setOwnerName(tag.getString("owner_name"));
    }
}
