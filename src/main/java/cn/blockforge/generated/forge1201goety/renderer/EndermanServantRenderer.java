package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.entity.EndermanServant;
import cn.blockforge.generated.goetysupreme.renderer.EndermanServantRenderer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.RagingStarChestLayer;
import cn.blockforge.generated.goetysupreme.entity.ServantEmissiveGlowLayer;

public final class EndermanServantRenderer
        extends MobRenderer<EndermanServant, EndermanModel<EndermanServant>> {

    private static final ResourceLocation VANILLA_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/enderman/enderman.png");

    private static final int FRAME_TICKS = 2;

    private static final int FRAME_COUNT = 24;
    private static final ResourceLocation[] VOID_FRAMES = buildVoidFrames();

    private static final ResourceLocation VOID_GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,
                    "textures/entity/enderman_servant_void_glow.png");

    private static final float ENDERMAN_STAR_HALF_PX = 2.0F;

    private final RandomSource random = RandomSource.create();
    private record Echo(Vec3 at,float yaw,int frame,long born,float phase) {}
    private static final java.util.List<Echo> echoes=new java.util.ArrayList<>();
    private static EndermanModel<EndermanServant> ghost;
    private static net.minecraft.client.multiplayer.ClientLevel scene;
    public static void trace(cn.blockforge.generated.goetysupreme.network.BlinkTrace trace){
        var level=net.minecraft.client.Minecraft.getInstance().level;
        if(level==null)return;
        if(scene!=level){echoes.clear();scene=level;}
        double distance=trace.from().distanceTo(trace.to());
        int n=Math.max(1,Math.min(48,(int)Math.ceil(distance/EndermanServant.starHeightScale()/2)));
        for(int i=0;i<n;i++) {
            float t=(float)i/n;
            echoes.add(new Echo(trace.from().lerp(trace.to(),t),trace.yaw(),trace.frame(),level.getGameTime(),t));
        }
    }
    public static void clearEchoes(){scene=null;echoes.clear();}
    public static void drawEchoes(PoseStack ps,MultiBufferSource buffers,float partial){
        if(scene==null || scene!=net.minecraft.client.Minecraft.getInstance().level){clearEchoes();return;}
        if(ghost==null)return;
        long now=scene.getGameTime();
        echoes.removeIf(e->now-e.born>MissilePath.LIMIT || now<e.born);
        for(var e:echoes){
            float t=(now-e.born+partial)/(MissilePath.FADE*(1+e.phase));
            if(t>=1)continue;
            ps.pushPose();ps.translate(e.at.x,e.at.y,e.at.z);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-e.yaw));
            ps.scale(-EndermanServant.starWidthScale(),-EndermanServant.starHeightScale(),EndermanServant.starWidthScale());
            ps.translate(0,-1.501,0);
            var tex=VOID_FRAMES[Math.floorMod(e.frame/FRAME_TICKS,FRAME_COUNT)];
            ghost.renderToBuffer(ps,buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(tex,false)),
                    15728880,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,0.65F,0.45F,1,(1-t)*0.65F);
            ps.popPose();
        }
    }

    public EndermanServantRenderer(EntityRendererProvider.Context context) {
        super(context, new EndermanModel<>(context.bakeLayer(ModelLayers.ENDERMAN)), 0.5F);
        ghost=new EndermanModel<>(context.bakeLayer(ModelLayers.ENDERMAN));
        addLayer(new EnderEyesLayer<>(this));
        addLayer(new ServantEmissiveGlowLayer<>(this, VOID_GLOW_TEXTURE));
        addLayer(new RagingStarChestLayer<>(this, ENDERMAN_STAR_HALF_PX));
    }

    private static ResourceLocation[] buildVoidFrames() {
        ResourceLocation[] frames = new ResourceLocation[FRAME_COUNT];
        for (int i = 0; i < FRAME_COUNT; i++) {
            frames[i] = ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,
                    "textures/entity/enderman_servant_void_" + i + ".png");
        }
        return frames;
    }

    @Override
    public void render(EndermanServant servant, float yaw, float partialTick, PoseStack poses,
            MultiBufferSource buffers, int light) {
        this.getModel().creepy = servant.isCreepy();
        super.render(servant, yaw, partialTick, poses, buffers, light);
    }

    @Override
    public Vec3 getRenderOffset(EndermanServant servant, float partialTick) {
        if (servant.isCreepy()) {
            double offset = 0.02D * (double) servant.getScale();
            return new Vec3(this.random.nextGaussian() * offset, 0.0D, this.random.nextGaussian() * offset);
        }
        return super.getRenderOffset(servant, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(EndermanServant servant) {
        if (!servant.isRagingStarred()) {
            return VANILLA_TEXTURE;
        }
        int frame = Math.floorMod(servant.tickCount, FRAME_TICKS * FRAME_COUNT) / FRAME_TICKS;
        return VOID_FRAMES[frame];
    }

    @Override
    public void scale(EndermanServant entity, PoseStack poseStack, float partialTick) {
        super.scale(entity, poseStack, partialTick);
        if (entity.isRagingStarred()) {
            float widthScale = EndermanServant.starWidthScale();
            poseStack.scale(widthScale, EndermanServant.starHeightScale(), widthScale);
            this.shadowRadius = 0.5F * widthScale;
        }
    }
}
