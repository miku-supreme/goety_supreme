package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import org.joml.Vector3f;

import cn.blockforge.generated.goetysupreme.client.model.SerponCrossbowTurretAnimations;
import cn.blockforge.generated.goetysupreme.entity.SerponCrossbowTurretServant;

/**
 * 蛇龙弩台模型：逐件照抄 J 村 1.1.6 {@code Modelserpon_crossbow_turret}
 * （{@code client/model/Modelserpon_crossbow_turret.java}），几何与 UV 一个数值都没改。
 *
 * <p>动画只保留「弩臂朝向 = 头部偏航/俯仰」与「蓄力时弩机后坐」，不引入 J 村的
 * {@code SerponCrossbowTurretAnimation} 关键帧（那套要额外的 AnimationDefinition 文件）。
 */
public class SerponCrossbowTurretModel<T extends SerponCrossbowTurretServant> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "serpon_crossbow_turret_servant"), "main");

    private final ModelPart root;
    private final ModelPart base;
    private final ModelPart add;
    private final ModelPart crossbow;
    private final ModelPart shoot;
    private final ModelPart arrow;
    private final ModelPart winch;
    private final ModelPart winch3;
    private final ModelPart winch2;
    private final ModelPart winch1;
    private final ModelPart left1;
    private final ModelPart left2;
    private final ModelPart left3;
    private final ModelPart right1;
    private final ModelPart right2;
    private final ModelPart right3;

    public SerponCrossbowTurretModel(ModelPart root) {
        this.root = root;
        this.base = root.getChild("base");
        this.add = root.getChild("add");
        this.crossbow = this.add.getChild("crossbow");
        this.shoot = this.crossbow.getChild("shoot");
        this.arrow = this.shoot.getChild("arrow");
        this.winch = this.crossbow.getChild("winch");
        this.winch3 = this.winch.getChild("winch_3");
        this.winch2 = this.winch.getChild("winch_2");
        this.winch1 = this.winch.getChild("winch_1");
        this.left1 = this.crossbow.getChild("left_1");
        this.left2 = this.left1.getChild("left_2");
        this.left3 = this.left2.getChild("left_3");
        this.right1 = this.crossbow.getChild("right_1");
        this.right2 = this.right1.getChild("right_2");
        this.right3 = this.right2.getChild("right_3");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition base = root.addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-16.0F, 1.6111F, -16.0F, 32.0F, 2.0F, 32.0F, new CubeDeformation(0.0F))
                .texOffs(34, 34).addBox(-4.0F, -0.3889F, -15.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 20.3889F, 0.0F));
        base.addOrReplaceChild("base_r1", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-3.0F, -1.5F, -4.5F, 6.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(7.5F, 0.1111F, 0.0F, 0.0F, 1.5708F, 0.0F));
        base.addOrReplaceChild("base_r2", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-3.0F, -1.5F, -4.5F, 6.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-7.5F, 0.1111F, 0.0F, 0.0F, -1.5708F, 0.0F));
        base.addOrReplaceChild("base_r3", CubeListBuilder.create()
                .texOffs(52, 34).addBox(-3.0F, -10.0F, 6.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.6111F, 9.0F, 0.0F, 3.1416F, 0.0F));
        base.addOrReplaceChild("base_r4", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-3.0F, -1.5F, -11.0F, 6.0F, 3.0F, 22.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.1111F, 0.0F, 0.0F, 3.1416F, 0.0F));
        base.addOrReplaceChild("base_r5", CubeListBuilder.create()
                .texOffs(34, 34).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.6111F, 13.0F, 0.0F, 3.1416F, 0.0F));
        base.addOrReplaceChild("base_r6", CubeListBuilder.create()
                .texOffs(34, 34).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-14.0F, 0.6111F, 0.0F, 0.0F, 1.5708F, 0.0F));
        base.addOrReplaceChild("base_r7", CubeListBuilder.create()
                .texOffs(34, 34).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(14.0F, 0.6111F, 0.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition add = root.addOrReplaceChild("add", CubeListBuilder.create()
                .texOffs(30, 96).addBox(-2.0F, -5.875F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 34).addBox(-2.5F, -6.875F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 10.875F, 0.0F));
        add.addOrReplaceChild("add_r1", CubeListBuilder.create()
                .texOffs(0, 108).addBox(-4.0F, -0.5F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.0F, -0.375F, 0.0F, 0.0F, 2.3562F, 0.0F));

        PartDefinition crossbow = add.addOrReplaceChild("crossbow", CubeListBuilder.create()
                .texOffs(84, 232).addBox(-3.0F, -1.5F, -6.5F, 6.0F, 3.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(0, 59).addBox(-4.0F, -6.5F, -16.0F, 8.0F, 5.0F, 32.0F, new CubeDeformation(0.0F))
                .texOffs(32, 232).addBox(-4.0F, -7.5F, -16.0F, 3.0F, 1.0F, 23.0F, new CubeDeformation(0.0F))
                .texOffs(24, 250).addBox(-4.0F, -8.5F, -19.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(24, 247).addBox(2.0F, -8.5F, -19.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(164, 253).addBox(-2.0F, -9.5F, -19.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(12, 253).addBox(-2.0F, -8.5F, 5.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(32, 232).mirror().addBox(1.0F, -7.5F, -16.0F, 3.0F, 1.0F, 23.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(84, 248).addBox(-8.0F, -6.5F, -19.0F, 16.0F, 5.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(176, 252).addBox(-8.0F, -7.5F, -19.0F, 7.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(176, 252).mirror().addBox(1.0F, -7.5F, -19.0F, 7.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, -7.375F, 0.0F));

        PartDefinition shoot = crossbow.addOrReplaceChild("shoot", CubeListBuilder.create()
                .texOffs(24, 244).addBox(-1.0F, -0.25F, 0.3333F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(24, 238).addBox(-1.0F, -1.25F, -1.6667F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(24, 235).addBox(-2.0F, -1.0F, -1.1667F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -7.25F, -9.8333F));

        PartDefinition arrow = shoot.addOrReplaceChild("arrow", CubeListBuilder.create()
                .texOffs(122, 235).addBox(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 20.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 2.25F, 1.3333F));
        arrow.addOrReplaceChild("arrow_r1", CubeListBuilder.create()
                .texOffs(24, 253).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition winch = crossbow.addOrReplaceChild("winch", CubeListBuilder.create(),
                PartPose.offset(0.0F, -7.0F, 8.5F));
        PartDefinition winch3 = winch.addOrReplaceChild("winch_3", CubeListBuilder.create(),
                PartPose.offset(-4.5F, 0.0F, 0.0F));
        winch3.addOrReplaceChild("winch_r1", CubeListBuilder.create()
                .texOffs(0, 236).mirror().addBox(-0.5F, -0.5F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.1F)).mirror(false)
                .texOffs(0, 246).mirror().addBox(-0.5F, -2.5F, -2.5F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 236).addBox(-9.5F, -0.5F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.1F))
                .texOffs(61, 245).addBox(-8.5F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 246).addBox(-9.5F, -2.5F, -2.5F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 2.3562F, 0.0F, 0.0F));
        winch3.addOrReplaceChild("winch_r2", CubeListBuilder.create()
                .texOffs(0, 236).mirror().addBox(-0.5F, -0.5F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.15F)).mirror(false)
                .texOffs(0, 236).addBox(-9.5F, -0.5F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, -2.3562F, 0.0F, 0.0F));
        winch.addOrReplaceChild("winch_2", CubeListBuilder.create()
                .texOffs(24, 215).addBox(-0.5F, -0.5F, -16.0F, 1.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition winch1 = winch.addOrReplaceChild("winch_1", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        winch1.addOrReplaceChild("winch_1_r1", CubeListBuilder.create()
                .texOffs(24, 242).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.3562F, 0.0F, 0.0F));

        PartDefinition right1 = crossbow.addOrReplaceChild("right_1", CubeListBuilder.create()
                .texOffs(196, 252).addBox(-7.0F, -0.5F, -1.5F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(61, 247).addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8.0F, -7.0F, -17.5F, 0.0F, 0.5236F, 0.0F));
        PartDefinition right2 = right1.addOrReplaceChild("right_2", CubeListBuilder.create()
                .texOffs(214, 252).addBox(-8.0F, -0.5F, -1.5F, 7.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(61, 247).addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, -0.1309F, 0.0F));
        right2.addOrReplaceChild("right_3", CubeListBuilder.create()
                .texOffs(0, 212).addBox(-0.5F, -0.75F, -0.75F, 1.0F, 1.0F, 22.0F, new CubeDeformation(0.0F))
                .texOffs(61, 247).addBox(-1.0F, -1.5F, -2.75F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.25F, 0.0F, 1.1781F, 0.0F));

        PartDefinition left1 = crossbow.addOrReplaceChild("left_1", CubeListBuilder.create()
                .texOffs(196, 252).mirror().addBox(1.0F, -0.5F, -1.5F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(61, 247).mirror().addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(8.0F, -7.0F, -17.5F, 0.0F, -0.5236F, 0.0F));
        PartDefinition left2 = left1.addOrReplaceChild("left_2", CubeListBuilder.create()
                .texOffs(214, 252).mirror().addBox(1.0F, -0.5F, -1.5F, 7.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(61, 247).mirror().addBox(-1.0F, -1.5F, -2.5F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.1309F, 0.0F));
        left2.addOrReplaceChild("left_3", CubeListBuilder.create()
                .texOffs(0, 212).mirror().addBox(-0.5F, -0.75F, -0.75F, 1.0F, 1.0F, 22.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(61, 247).mirror().addBox(-1.0F, -1.5F, -2.75F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.25F, 0.0F, -1.1781F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.add.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.crossbow.xRot = headPitch * ((float) Math.PI / 180.0F);
        this.animate(entity.fireAnimationState, SerponCrossbowTurretAnimations.FIRE, ageInTicks);
        animateCharge(entity, entity.chargeAnimationState, SerponCrossbowTurretAnimations.CHARGE, ageInTicks);
    }

    /** 照 J 村 {@code Modelserpon_crossbow_turret#animateIdle2}：蓄力动画按 attackAnimProgress 定帧。 */
    private void animateCharge(T turret, AnimationState state, net.minecraft.client.animation.AnimationDefinition animation,
            float ageInTicks) {
        state.updateTime(ageInTicks, 1.0F);
        state.ifStarted(started -> net.minecraft.client.animation.KeyframeAnimations.animate(this, animation,
                (long) (Math.min(1.0F, Math.min(turret.attackAnimProgress, 30.0F) / 30.0F)
                        * animation.lengthInSeconds() * 999.0F),
                1.0F, new Vector3f()));
    }
}
