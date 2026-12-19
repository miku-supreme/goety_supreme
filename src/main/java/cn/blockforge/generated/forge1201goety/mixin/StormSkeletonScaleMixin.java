package cn.blockforge.generated.goetysupreme.mixin;

import com.Polarice3.Goety.client.render.WitherSkeletonServantRenderer;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.AbstractSkeletonServant;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=WitherSkeletonServantRenderer.class,remap=false)
public abstract class StormSkeletonScaleMixin {
    @Inject(method="scale(Lcom/Polarice3/Goety/common/entities/ally/undead/skeleton/AbstractSkeletonServant;Lcom/mojang/blaze3d/vertex/PoseStack;F)V",at=@At("RETURN"),remap=false)
    private void supreme$stormSize(AbstractSkeletonServant mob,PoseStack pose,float partial,CallbackInfo ci){
        var data=mob.getPersistentData();
        if(data.getBoolean("goety_storm:large") && "skeleton".equals(data.getString("goety_storm:minion")))
            pose.scale(1.2F,1.2F,1.2F);
    }
}
