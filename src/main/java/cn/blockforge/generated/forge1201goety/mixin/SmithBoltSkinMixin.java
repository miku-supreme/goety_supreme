package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import cn.blockforge.generated.goetysupreme.renderer.NamelessBoltRenderer;
import com.Polarice3.Goety.client.render.NecroBoltRenderer;
import com.Polarice3.Goety.common.entities.projectiles.NecroBolt;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=NecroBoltRenderer.class,remap=false)
public abstract class SmithBoltSkinMixin {
    @Inject(method="render(Lcom/Polarice3/Goety/common/entities/projectiles/NecroBolt;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void supreme$smith(NecroBolt bolt,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci) {
        if(bolt.getClass()==NecroBolt.class && (bolt.getOwner() instanceof AbstractGreenSmith
                || cn.blockforge.generated.goetysupreme.network.ShotStyle.is(bolt,1))) {
            NamelessBoltRenderer.drawHead(bolt,partial,pose,buffers);
            ci.cancel();
        }
    }
}
