package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.mutantmonsters.world.entity.mutant.MutantEnderman;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import cn.blockforge.generated.goetysupreme.entity.MutantEndermanServantRenderState;
import cn.blockforge.generated.goetysupreme.renderer.MutantEndermanVoidEyeLayer;

public final class MutantEndermanVoidEyeLayer extends RenderLayer<MutantEnderman, EntityModel<MutantEnderman>> {
    private static final ResourceLocation GLINT =
            ResourceLocation.fromNamespaceAndPath("goety", "textures/entity/enderling/endersent_glint.png");
    private static final ResourceLocation EYE=ResourceLocation.fromNamespaceAndPath("goety_supreme","textures/entity/mutant_chest_void_eye.png");
    private final net.minecraft.client.model.geom.ModelPart eye;
    private net.minecraft.client.model.geom.ModelPart pelvis;
    private EntityModel<?> current;

    public MutantEndermanVoidEyeLayer(RenderLayerParent<MutantEnderman, EntityModel<MutantEnderman>> parent) {
        super(parent);
        eye=com.Polarice3.Goety.client.render.model.EndersentModel.createBodyLayer().bakeRoot()
                .getChild("endersent").getChild("upperBody").getChild("ender_eye");
        eye.setPos(0,-8,-3);
        eye.xScale=eye.yScale=eye.zScale=0.65F;
    }

    @Override
    public void render(PoseStack poses, MultiBufferSource buffers, int light, MutantEnderman entity,
            float swing, float amount, float partialTick, float age, float headYaw, float headPitch) {
        if (!(entity instanceof MutantEndermanServantRenderState state)
                || !state.hasVoidEyeUpgrade() || entity.isInvisible()) return;
        float time = entity.tickCount + partialTick;
        var swirl=RenderType.energySwirl(GLINT,Mth.cos(time * 0.02F) * 3.0F % 1.0F, time * 0.01F % 1.0F);
        getParentModel().renderToBuffer(poses, buffers.getBuffer(swirl), light,
                OverlayTexture.NO_OVERLAY, 0.5F, 0.5F, 0.5F, 1.0F);
        // 仅在突变模组的专属渲染器加载。委托模型可能临时换成分身，不能沿用上一次的骨架。
        if(current!=getParentModel()) {
            current=getParentModel();pelvis=null;
            if(current instanceof fuzs.mutantmonsters.client.model.MutantEndermanModel)try {
                var field=fuzs.mutantmonsters.client.model.MutantEndermanModel.class.getDeclaredField("pelvis");
                if(field.trySetAccessible())pelvis=(net.minecraft.client.model.geom.ModelPart)field.get(current);
            } catch(ReflectiveOperationException ignored) { }
        }
        if(pelvis==null || !pelvis.hasChild("abdomen"))return;
        var abdomen=pelvis.getChild("abdomen");
        if(!abdomen.hasChild("chest"))return;
        poses.pushPose();
        pelvis.translateAndRotate(poses);abdomen.translateAndRotate(poses);abdomen.getChild("chest").translateAndRotate(poses);
        eye.render(poses,buffers.getBuffer(RenderType.entityCutoutNoCull(EYE)),15728640,OverlayTexture.NO_OVERLAY);
        var eyeSwirl = DecalSwirl.layer(GLINT, Mth.cos(time * 0.02F) * 3.0F % 1.0F, time * 0.01F % 1.0F);
        eye.render(poses,MaskedSwirl.wrap(buffers.getBuffer(eyeSwirl),EYE),light,OverlayTexture.NO_OVERLAY,0.5F,0.5F,0.5F,1.0F);
        poses.popPose();
    }
}
