package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public final class PrisonZombieRenderer<T extends Mob> extends HumanoidMobRenderer<T,PrisonZombieRenderer.Model<T>> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("goety_supreme","textures/entity/prison_zombie.png");
    public PrisonZombieRenderer(EntityRendererProvider.Context context){
        super(context,new Model<>(layer().bakeRoot()),.5F);
        addLayer(new HumanoidArmorLayer<>(this,new HumanoidArmorModel<T>(context.bakeLayer(ModelLayers.HUSK_INNER_ARMOR)),
                new HumanoidArmorModel<T>(context.bakeLayer(ModelLayers.HUSK_OUTER_ARMOR)),context.getModelManager()));
    }
    @Override public ResourceLocation getTextureLocation(T entity){return TEXTURE;}
    @Override protected void scale(T entity,PoseStack pose,float delta){pose.scale(1.0625F,1.0625F,1.0625F);super.scale(entity,pose,delta);}
    public static final class Model<T extends Mob> extends HumanoidModel<T>{
        Model(ModelPart root){super(root);}
        @Override public void setupAnim(T mob,float swing,float amount,float age,float yaw,float pitch){
            super.setupAnim(mob,swing,amount,age,yaw,pitch);
            AnimationUtils.animateZombieArms(leftArm,rightArm,mob.isAggressive(),attackTime,age);
        }
    }
    // 原始 Blockbench 模型；仅适配 HumanoidModel 节点名并添加空帽层。
    public static LayerDefinition layer(){
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition Body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition Head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition RightArm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition LeftArm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition RightLeg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.9F, 12.0F, 0.0F));

		PartDefinition LeftLeg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(1.9F, 12.0F, 0.0F));

		PartDefinition 锁链 = LeftLeg.addOrReplaceChild("锁链", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 11.5F, 2.0F, -0.0873F, 0.0F, 0.0F));

		partdefinition.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
