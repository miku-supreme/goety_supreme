package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.ConvertRitual;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 凌翅转化仪式：把幻翼仆从转成凌翅仆从。
 * 用户口径「幻翼爪和巫婆帽一样常态不消耗」——仪式结束后把幻翼爪还回祭坛上方。
 */
public class SoarWingConvertRitual extends ConvertRitual {

    public SoarWingConvertRitual(RitualRecipe recipe) {
        super(recipe, true, false);
    }

    @Override
    public void finish(Level world, BlockPos darkAltarPos, DarkAltarBlockEntity tileEntity,
            Player castingPlayer, ItemStack activationItem) {
        super.finish(world, darkAltarPos, tileEntity, castingPlayer, activationItem);
        if (!world.isClientSide && castingPlayer != null) {
            ItemHelper.addItemEntity(world, darkAltarPos.above(),
                    new ItemStack(GeneratedMod.SOAR_WING_FANG.get()));
        }
    }
}
