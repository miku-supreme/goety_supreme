package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.AbstractReaperNecromancer;
import cn.blockforge.generated.goetysupreme.util.SupremeRituals;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import com.Polarice3.Goety.common.ritual.ConvertRitual;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 只处理本次 MobUtil.convertTo 的返回值，不搜索祭坛附近的其他仆从。 */
@Mixin(value=ConvertRitual.class,remap=false)
public abstract class MaxNecromancerRitualMixin {
    @ModifyVariable(method="finish",at=@At("STORE"),ordinal=0,remap=false)
    private Entity supreme$promote(Entity result){
        if(result==null)return null;
        if((Object)this instanceof cn.blockforge.generated.goetysupreme.entity.NamelessWitherRitual ritual
                && result instanceof cn.blockforge.generated.goetysupreme.entity.NamelessWither wither)ritual.recordConversion(wither);
        var recipe=((ConvertRitual)(Object)this).getRecipe();
        if(recipe!=null)cn.blockforge.generated.goetysupreme.util.RitualGear.record(result,recipe.getId());
        if(!SupremeRituals.MAX_NECROMANCER.getId().equals(recipe.getRitualType())
                || result.getType()!=recipe.getEntityToConvertInto())return result;
        if(result instanceof AbstractReaperNecromancer reaper){
            for(int i=reaper.getSoulJarUpgrades();i<AbstractReaperNecromancer.MAX_SOUL_JAR_UPGRADES;i++)reaper.upgradeSoulJar();
            reaper.setHealth(reaper.getMaxHealth());
        }else if(result instanceof AbstractNecromancer necro){
            necro.setNecroLevel(2);
            necro.setHealth(necro.getMaxHealth());
        }
        return result;
    }
}
