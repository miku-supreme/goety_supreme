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
            PoseStack local=new PoseStack();
            orient(spin,partialTick,local);
            // 与 LevelRenderer.renderEntity 使用同一对位置，避免网络校正时 xo 与 xOld 不一致。
            Vec3 origin=new Vec3(Mth.lerp(partialTick,spin.xOld,spin.getX()),
                    Mth.lerp(partialTick,spin.yOld,spin.getY()),Mth.lerp(partialTick,spin.zOld,spin.getZ()));
            AttackTrails.captureSpin(level,spin,this,local.last().pose(),origin);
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

    private static final ResourceLocation SLASH_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID,"textures/entity/projectiles/slash/1.png");
    static RenderType slashLayer() {
        return RenderType.entityTranslucentEmissive(SLASH_TEXTURE,false);
    }

    void drawEdges(PoseStack.Pose world,VertexConsumer fx,org.joml.Matrix4f local,Vec3 origin,boolean texture) {
        // 一整圈只采样一次原剑气，保留原双弧的总细分数和最大内外半径。
        final int segments=2*32, cyan=0x57FFFF;
        Vec3 inner=null, shoulder=null, edge=null;
        for(int j=0;j<=segments;j++) {
            double t=(double)j/segments;
            double angle=bladeAngle+2*Math.PI*(j==segments ? 0 : t);
            Vec3 radial=new Vec3(Math.sin(angle),0,Math.cos(angle));
            // 外锋闭合，内侧随刀尖相位向后拉长。法线仍用世界空间，不跟着镰刀翻转。
            double width=bladeRadius*0.2;
            double depth=width*(1+Math.sin(Math.PI*t));
            Vec3 tip=radial.scale(bladeRadius+width);
            Vec3 root=relative(local,tip.subtract(radial.scale(depth)),origin);
            Vec3 outer=relative(local,tip,origin);
            Vec3 mid=root.lerp(outer,0.8);
            if(j>0) {
                if(!texture) {
                    CombatEdges.band(world,fx,inner,root,shoulder,mid,cyan,cyan,0,1);
                    CombatEdges.band(world,fx,shoulder,mid,edge,outer,cyan,0xFFFFFF,1,1);
                } else {
                    // 贴图第 11～21 行是剑气有效区，原图两侧透明列在刀尖处合缝。
                    float u=(j-1)/(float)segments,v=(float)t;
                    ClientMissileEffects.vertex(world,fx,inner,u,22F/32,cyan,0);
                    ClientMissileEffects.vertex(world,fx,shoulder,u,11F/32,0xFFFFFF,u);
                    ClientMissileEffects.vertex(world,fx,mid,v,11F/32,0xFFFFFF,v);
                    ClientMissileEffects.vertex(world,fx,root,v,22F/32,cyan,0);
                }
            }
            inner=root;shoulder=mid;edge=outer;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ReaperSpinEntity spin) {
        return TEXTURE;
    }
}
