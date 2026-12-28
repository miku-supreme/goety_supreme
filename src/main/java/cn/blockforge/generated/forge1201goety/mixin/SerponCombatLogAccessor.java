package cn.blockforge.generated.goetysupreme.mixin;

import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.CombatEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

@Mixin(value=CombatTracker.class,remap=false)
public interface SerponCombatLogAccessor {
    @Accessor(value="f_19276_",remap=false)
    List<CombatEntry> supreme$serponEntries();
}
