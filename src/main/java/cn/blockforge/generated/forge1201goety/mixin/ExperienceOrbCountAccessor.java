package cn.blockforge.generated.goetysupreme.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ExperienceOrb.class, remap = false)
public interface ExperienceOrbCountAccessor {
    @Accessor(value = "f_147072_", remap = false)
    int goetySupreme$getCount();

    @Accessor(value = "f_147072_", remap = false)
    void goetySupreme$setCount(int count);
}
