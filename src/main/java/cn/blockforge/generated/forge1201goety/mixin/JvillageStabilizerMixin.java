package cn.blockforge.generated.goetysupreme.mixin;

import com.jerotes.jerotes.entity.Interface.SpellUseEntity;
import com.jerotes.jerotes.entity.Interface.WizardEntity;
import com.jerotes.jerotes.spell.MagicType;
import com.jerotes.jerotes.spell.SpellTypeInterface;
import com.jerotes.jerotesvillage.spell.OtherSpellType;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import cn.blockforge.generated.goetysupreme.entity.SedimentSoulStabilizerServant;

@Mixin(value=SedimentSoulStabilizerServant.class,remap=false)
public abstract class JvillageStabilizerMixin implements WizardEntity, SpellUseEntity {
    @Override public int getCombatStyle() { return 2; }
    @Override public int getSpellLevel() { return 3; }
    @Override public boolean isSpellHumanoid() { return true; }
    @Override public boolean isMagicUseStyle() { return ((SedimentSoulStabilizerServant)(Object)this).isCasting(); }
    @Override public List<SpellTypeInterface> SelfMainSpellList() {
        return new ArrayList<>(List.of(OtherSpellType.JEROTESVILLAGE_SEDIMENT_MISSILE));
    }
    @Override public void SpellUseAfterAttack(String id, MagicType type, MagicType slot) {
        var unit=(SedimentSoulStabilizerServant)(Object)this;
        if (!unit.level().isClientSide) unit.setCastTicks(10);
    }
}
