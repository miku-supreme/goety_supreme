package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.SpellLineage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import java.util.function.Consumer;

@Mixin(Level.class)
public abstract class SpellTickScopeMixin {
    @ModifyVariable(method={"guardEntityTick","m_46653_"},at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private <T extends Entity> Consumer<T> supreme$spellTick(Consumer<T> tick,Consumer<T> original,T entity){
        return SpellLineage.scope(tick,entity);
    }
}
