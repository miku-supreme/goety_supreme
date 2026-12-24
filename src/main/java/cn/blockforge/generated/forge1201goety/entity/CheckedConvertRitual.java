package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.ConvertRitual;
import com.Polarice3.Goety.common.ritual.RitualRequirements;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/**
 * 带「转换目标必须在场」前置检查的转换仪式。
 *
 * <p>背景：Goety 的 {@code DarkAltarBlockEntity.activate()} 里确实有
 * {@code isConversion() && noConvertEntity(...)} 的拦截（:419-421），但它排在
 * {@code research == forbidden} 分支（:408）<b>之后</b>——research 为 forbidden 的转换仪式
 * （本模组的绿豆、灵魂收割者）会直接 {@code startRitual}，跳过这条检查，于是仪式照常开局、
 * 材料被 {@code consumeAdditionalIngredients} 吃掉，跑满 60 刻才报 {@code convert.fail}。</p>
 *
 * <p>这里把同一套检查搬进 {@link #isValid}：{@code activate()} 在开始前一定会调用它，
 * 目标不在场时直接返回 false，材料一点不碰。检查通过后其余流程与原版
 * {@link ConvertRitual} 完全一致。</p>
 */
public class CheckedConvertRitual extends ConvertRitual {

    public CheckedConvertRitual(RitualRecipe recipe, boolean tame, boolean newEquip) {
        super(recipe, tame, newEquip);
    }

    @Override public void finish(Level world, BlockPos pos,DarkAltarBlockEntity altar,Player caster,ItemStack item){
        if(recipe.getEntityToConvertInto()==cn.blockforge.generated.goetysupreme.util.ModEntityTypes.PRISON_GUARD.get()
                && (!(world instanceof net.minecraft.server.level.ServerLevel server) || caster==null || altar.getConvertEntity==null
                || !altar.getConvertEntity.isAlive() || !(altar.getConvertEntity instanceof com.Polarice3.Goety.api.entities.IOwned unit)
                || !caster.getUUID().equals(unit.getOwnerId())
                || !cn.blockforge.generated.goetysupreme.util.ServantLimits.hasRoom(server,caster,recipe.getEntityToConvertInto())))return;
        super.finish(world,pos,altar,caster,item);
    }

    @Override
    public boolean isValid(Level world, BlockPos darkAltarPos, DarkAltarBlockEntity tileEntity,
            Player castingPlayer, ItemStack activationItem,
            List<Ingredient> remainingAdditionalIngredients) {
        if (!super.isValid(world, darkAltarPos, tileEntity, castingPlayer, activationItem,
                remainingAdditionalIngredients)) {
            return false;
        }
        if (this.recipe.isConversion()
                && RitualRequirements.noConvertEntity(this.recipe.getEntityToConvert(),
                        darkAltarPos, world)) {
            return false;
        }
        if(recipe.getEntityToConvertInto()==cn.blockforge.generated.goetysupreme.util.ModEntityTypes.PRISON_GUARD.get()) {
            var source=RitualRequirements.getConvertEntity(recipe.getEntityToConvert(),darkAltarPos,world);
            return castingPlayer!=null && source instanceof com.Polarice3.Goety.api.entities.IOwned unit && castingPlayer.getUUID().equals(unit.getOwnerId())
                    && com.Polarice3.Goety.utils.SEHelper.getResearch(castingPlayer).contains(cn.blockforge.generated.goetysupreme.SupremeResearch.INTERDIMENSIONAL)
                    && (!(world instanceof net.minecraft.server.level.ServerLevel server) || cn.blockforge.generated.goetysupreme.util.ServantLimits.hasRoom(server,castingPlayer,recipe.getEntityToConvertInto()));
        }
        return true;
    }
}
