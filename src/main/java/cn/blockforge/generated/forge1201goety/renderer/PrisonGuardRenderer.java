package cn.blockforge.generated.goetysupreme.renderer;
import cn.blockforge.generated.goetysupreme.entity.PrisonGuard;
import cn.blockforge.generated.goetysupreme.model.PrisonGuardModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public final class PrisonGuardRenderer extends MobRenderer<PrisonGuard,PrisonGuardModel> {
    private static final ResourceLocation BASE=ResourceLocation.fromNamespaceAndPath("goety_supreme","textures/entity/prison_guard.png");
    private static final RenderType GLOW=RenderType.eyes(ResourceLocation.fromNamespaceAndPath("goety_supreme","textures/entity/prison_guard_glow.png"));
    public PrisonGuardRenderer(EntityRendererProvider.Context context){
        super(context,new PrisonGuardModel(),.5F);
        addLayer(new net.minecraft.client.renderer.entity.layers.CustomHeadLayer<PrisonGuard,PrisonGuardModel>(this,context.getModelSet(),context.getItemInHandRenderer()){
            @Override public void render(com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light,
                    PrisonGuard guard,float swing,float amount,float partial,float age,float yaw,float pitch){
                if(guard.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty())return;
                pose.pushPose();getParentModel().root().getChild("body").translateAndRotate(pose);
                super.render(pose,buffers,light,guard,swing,amount,partial,age,yaw,pitch);pose.popPose();
            }
        });
        addLayer(new EyesLayer<PrisonGuard,PrisonGuardModel>(this){
            @Override public RenderType renderType(){return GLOW;}
        });
    }
    @Override protected void scale(PrisonGuard guard,com.mojang.blaze3d.vertex.PoseStack pose,float delta){
        pose.scale(1.265F,1.265F,1.265F);
        super.scale(guard,pose,delta);
    }
    @Override public ResourceLocation getTextureLocation(PrisonGuard guard){return BASE;}
}
