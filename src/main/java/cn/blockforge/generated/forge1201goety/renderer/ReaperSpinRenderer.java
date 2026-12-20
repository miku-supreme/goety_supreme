package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.renderer.ReaperBladeRenderer;
import cn.blockforge.generated.goetysupreme.model.ReaperScytheModel;
import cn.blockforge.generated.goetysupreme.entity.ReaperSpinEntity;
import cn.blockforge.generated.goetysupreme.renderer.ReaperSpinRenderer;

public class ReaperSpinRenderer extends EntityRenderer<ReaperSpinEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/reaper_necromancer.png");

    private static final float ALPHA = 0.4F;

    private static final float GLOW_R = 0x57 / 255F;
    private static final float GLOW_G = 1.0F;
    private static final float GLOW_B = 1.0F;

    private static final float ROOT_X = 0.309F;
    private static final float ROOT_Y = 0.736F;
    private static final float ROOT_Z = -0.020F;

    private static final float PIVOT_X = 0.00337F;
    private static final float PIVOT_Y = 0.44796F;
    private static final float PIVOT_Z = 0.13524F;

    private static final float FLATTEN_DEGREES = 90.0F;

    private final ReaperScytheModel model;
    private final double bladeRadius, bladeAngle;

    public ReaperSpinRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ReaperScytheModel(context.bakeLayer(ReaperScytheModel.LAYER_LOCATION));
        // 从实际烘焙后的方块角点计算扫掠半径和刀头相位，只在资源加载时执行一次。
        PoseStack local=new PoseStack();
        local.mulPose(Axis.ZP.rotationDegrees(FLATTEN_DEGREES));
        local.translate(-ROOT_X-PIVOT_X,-ROOT_Y-PIVOT_Y,-ROOT_Z-PIVOT_Z);
        double[] bounds=new double[3];
        model.root().visit(local,(pose,path,index,cube)->{
            for(int i=0;i<8;i++) {
                var point=pose.pose().transformPosition((i%2==0?cube.minX:cube.maxX)/16,
                        ((i&2)==0?cube.minY:cube.maxY)/16,((i&4)==0?cube.minZ:cube.maxZ)/16,new org.joml.Vector3f());
                double r=Math.hypot(point.x,point.z);
                bounds[0]=Math.max(bounds[0],r);
                if(path.contains("镰刀头") && r>bounds[1]) {
                    bounds[1]=r;bounds[2]=Math.atan2(point.x,point.z);
                }
            }
        });
        bladeRadius=bounds[0];bladeAngle=bounds[2];
    }

    @Override
    public void render(ReaperSpinEntity spin, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        orient(spin,partialTick,poseStack);
        if (spin.level() instanceof net.minecraft.client.multiplayer.ClientLevel level
                && level==net.minecraft.client.Minecraft.getInstance().level && !spin.isInvisible()) {
            var camera=new net.minecraft.world.phys.Vec3(new org.joml.Matrix4f(poseStack.last().pose()).invert()
                .transformPosition(new org.joml.Vector3f()));
            PoseStack local=new PoseStack();
            orient(spin,partialTick,local);
            // 与 LevelRenderer.renderEntity 使用同一对位置，避免网络校正时 xo 与 xOld 不一致。
            Vec3 origin=new Vec3(Mth.lerp(partialTick,spin.xOld,spin.getX()),
                    Mth.lerp(partialTick,spin.yOld,spin.getY()),Mth.lerp(partialTick,spin.zOld,spin.getZ()));
            AttackTrails.captureSpin(level,spin,this,local.last().pose(),camera,origin);
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(FLATTEN_DEGREES));
        poseStack.translate(-ROOT_X-PIVOT_X,-ROOT_Y-PIVOT_Y,-ROOT_Z-PIVOT_Z);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE,false));
        this.model.setupAnim(spin, 0.0F, 0.0F, spin.tickCount + partialTick, 0.0F, 0.0F);
        this.model.renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, ALPHA);
        VertexConsumer glow = bufferSource.getBuffer(RenderType.eyes(TEXTURE));
        this.model.renderToBuffer(poseStack, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                GLOW_R, GLOW_G, GLOW_B, 1.0F);
        poseStack.popPose();
        super.render(spin, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void orient(ReaperSpinEntity spin,float partialTick,PoseStack poseStack) {
        float yaw = 180.0F - Mth.lerp(partialTick, spin.yRotO, spin.getYRot());
        float pitch = Mth.lerp(partialTick, spin.xRotO, spin.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0,-0.5,0);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin.spinDegrees(partialTick)));
        float widthScale = spin.getWidthScale();
        if (widthScale != 1.0F) {
            poseStack.scale(widthScale, 1.0F, widthScale);
        }
    }

    // 局部变换仅作用于位置；颜色和法线与渡魂之镰共用世界阶段的 Pose。
    private static Vec3 relative(org.joml.Matrix4f local,Vec3 point,Vec3 origin) {
        return new Vec3(local.transformPosition(point.toVector3f())).add(origin);
    }

    void drawEdges(PoseStack.Pose world,VertexConsumer fx,org.joml.Matrix4f local,Vec3 camera,Vec3 origin) {
        for(int i=0;i<2;i++) {
            var last=CombatEdges.Z;
            net.minecraft.world.phys.Vec3 normal=null;
            double previous=0;
            for(int j=0;j<=32;j++) {
                double t=j/32.0,angle=bladeAngle+i*Math.PI+Math.PI*0.85*(t-1);
                var radial=new net.minecraft.world.phys.Vec3(Math.sin(angle),0,Math.cos(angle));
                double width=bladeRadius*0.2*Math.sin(Math.PI*t);
                var center=radial.scale(bladeRadius);
                var tangent=new net.minecraft.world.phys.Vec3(radial.z,0,-radial.x);
                var side=MissilePath.side(tangent,center.subtract(camera),normal);
                if(j>0){
                    var left=normal.scale(previous);var right=side.scale(width);
                    SwingHistory.soulBlade(world,fx,
                            relative(local,last.subtract(left),origin),relative(local,last.add(left),origin),
                            relative(local,center.subtract(right),origin),relative(local,center.add(right),origin),1F,1F);
                }
                last=center;normal=side;previous=width;
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ReaperSpinEntity spin) {
        return TEXTURE;
    }
}
