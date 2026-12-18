package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.Scorchback;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackChargeSpinLayer;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackGlowLayer;
import cn.blockforge.generated.goetysupreme.model.ScorchbackModel;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SupremeChargeAuraRenderer;

public class ScorchbackRenderer extends MobRenderer<Scorchback, ScorchbackModel> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/scorchback/scorchback.png");

    public ScorchbackRenderer(EntityRendererProvider.Context context) {
        super(context, new ScorchbackModel(context.bakeLayer(ScorchbackModel.LAYER)), 1.0F);
        this.addLayer(new ScorchbackGlowLayer(this));
        this.addLayer(new ScorchbackChargeSpinLayer(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(Scorchback entity) {
        return TEXTURE;
    }

    @Override
    public void render(Scorchback entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        if(!entity.isInvisible() && "combo".equals(entity.currentClipKey())) {
            float tick=entity.getActionTick()-1+partialTicks;
            sweep(entity,poseStack,buffer,tick,cn.blockforge.generated.goetysupreme.util.ScorchbackCombatMath.COMBO_HIT_1);
            sweep(entity,poseStack,buffer,tick,cn.blockforge.generated.goetysupreme.util.ScorchbackCombatMath.COMBO_HIT_2);
        }
        SupremeChargeAuraRenderer.render(entity, entity.supremeChargeAura(), partialTicks, poseStack, buffer);
    }

    private static void sweep(Scorchback beast,PoseStack ps,MultiBufferSource buffers,float tick,int impact) {
        float age=tick-impact;
        if(age< -1 || age>5)return;
        var out=ClientMissileEffects.effects(buffers);
        double scale=beast.isBaby()?0.5:1;
        float opacity=Math.min(1,Math.max(0,(5-age)/3));
        net.minecraft.world.phys.Vec3 prev=null,normal=null;
        double lastWidth=0;
        float lastAlpha=0;
        for(int i=0;i<=24;i++) {
            float w=i/24F;
            float at=net.minecraft.util.Mth.lerp(w,Math.max(impact-2,tick-3),tick);
            var point=cn.blockforge.generated.goetysupreme.util.ScorchbackCombatMath.localToWorld(
                    cn.blockforge.generated.goetysupreme.util.ScorchbackComboSweep.localPosition(at),
                    net.minecraft.world.phys.Vec3.ZERO,beast.getActionYaw(),scale);
            // 沿头尖历史位置拖出气流，最宽处贴住头部，旧位置逐渐散开。
            var outward=point.multiply(1,0,1).normalize();
            double envelope=Math.sqrt(w);
            double width=scale*1.5*envelope;
            float alpha=opacity*w;
            if(prev!=null) {
                for(int sign=-1;sign<=1;sign+=2) {
                    var left=prev.add(normal.scale(sign*lastWidth));
                    var right=point.add(outward.scale(sign*width));
                    int edge=sign>0?0xFFAE65:0xD25A00;
                    ClientMissileEffects.vertex(ps.last(),out,prev,0.75F,0.5F,0xFF8A00,lastAlpha);
                    ClientMissileEffects.vertex(ps.last(),out,left,0.75F,0.5F,edge,0);
                    ClientMissileEffects.vertex(ps.last(),out,right,0.75F,0.5F,edge,0);
                    ClientMissileEffects.vertex(ps.last(),out,point,0.75F,0.5F,0xFF8A00,alpha);
                }
                // 气流内部的浅色亮纹与头部共用局部坐标，不在前方生成独立刀光。
                ClientMissileEffects.strip(ps.last(),out,prev,point,normal,outward,
                        lastWidth*0.15,width*0.15,lastAlpha,alpha,0xFFAE65,2,0.5F,0.5F);
                ClientMissileEffects.strip(ps.last(),out,prev,point,CombatEdges.Y,CombatEdges.Y,
                        lastWidth*0.35,width*0.35,lastAlpha,alpha,0xFFAE65,4,0.5F,0.5F);
            }
            prev=point;normal=outward;lastWidth=width;lastAlpha=alpha;
        }
    }

    @Override
    public void setupRotations(Scorchback entity, com.mojang.blaze3d.vertex.PoseStack poses,
            float ageInTicks, float bodyYaw, float partialTick) {
        super.setupRotations(entity, poses, ageInTicks,
                entity.hasActionFacing() && entity.isAlive() ? entity.getActionYaw() : bodyYaw, partialTick);
    }

    @Override
    public float getFlipDegrees(Scorchback entity) {
        return 0.0F;
    }

    @Override
    public void scale(Scorchback entity, com.mojang.blaze3d.vertex.PoseStack poseStack,
            float partialTick) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
    }
}
