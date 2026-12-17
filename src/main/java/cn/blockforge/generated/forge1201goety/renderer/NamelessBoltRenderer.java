package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.entity.NamelessBeam;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 只绘制无名束的三层弹头；不叠加 Goety 通用死灵弹的直线尾迹。 */
public final class NamelessBoltRenderer extends EntityRenderer<NamelessBeam> {
    private static final ResourceLocation BASE = texture("base"), MID = texture("mid"), TOP = texture("top");
    private static ResourceLocation texture(String layer) {
        return ResourceLocation.fromNamespaceAndPath("goety", "textures/particle/necro_bolt_" + layer + ".png");
    }
    public NamelessBoltRenderer(EntityRendererProvider.Context ctx) { super(ctx); }
    @Override public ResourceLocation getTextureLocation(NamelessBeam bolt) { return BASE; }
    @Override public void render(NamelessBeam bolt, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        drawHead(bolt,partial,pose,buffers);
        super.render(bolt,yaw,partial,pose,buffers,light);
    }
    public static void drawHead(com.Polarice3.Goety.common.entities.projectiles.NecroBolt bolt,float partial,PoseStack pose,MultiBufferSource buffers) {
        float rotation = Mth.lerp(partial, bolt.oRoll, bolt.roll);
        pose.pushPose();
        pose.translate(0,bolt.getBbHeight()*0.5,0);
        pose.mulPose(net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        pose.mulPose(Axis.ZP.rotation(rotation));
        ClientMissileEffects.head(pose,buffers,BASE,0.75F);
        ClientMissileEffects.head(pose,buffers,MID,0.75F);
        pose.mulPose(Axis.ZP.rotation(-rotation*0.5F));
        ClientMissileEffects.head(pose,buffers,TOP,Math.max(1F,bolt.getGlow)*0.75F);
        pose.popPose();
    }
}
