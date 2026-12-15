package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

import cn.blockforge.generated.goetysupreme.entity.SerponChariotServant;

/**
 * 蛇龙战车模型：逐件照抄 J 村 1.1.6 {@code Modelserpon_chariot}（{@code client/model/Modelserpon_chariot.java}），
 * 只把实体泛型换成 {@link SerponChariotServant}、命名空间换成本模组。
 */
public class SerponChariotModel<T extends SerponChariotServant> extends EntityModel<T> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("goety_supreme", "serpon_chariot_servant"), "main");

    private final ModelPart main;
    private final ModelPart leash;
    private final ModelPart rightRoll;
    private final ModelPart leftRoll;
    private final ModelPart leashRightRoll;
    private final ModelPart leashLeftRoll;
    private final float mainPitchBase;
    private final float mainRollBase;
    private final float mainYBase;

    public SerponChariotModel(ModelPart root) {
        this.main = root.getChild("main");
        ModelPart wheel = this.main.getChild("wheel");
        ModelPart rightWheel = wheel.getChild("right_wheel");
        ModelPart leftWheel = wheel.getChild("left_wheel");
        this.rightRoll = rightWheel.getChild("right_roll");
        this.leftRoll = leftWheel.getChild("left_roll");
        this.leash = this.main.getChild("leash");
        ModelPart leashWheel = this.leash.getChild("leash_wheel");
        this.leashRightRoll = leashWheel.getChild("leash_right_roll");
        this.leashLeftRoll = leashWheel.getChild("leash_left_roll");
        this.mainPitchBase = this.main.xRot;
        this.mainRollBase = this.main.zRot;
        this.mainYBase = this.main.y;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition main = root.addOrReplaceChild("main", CubeListBuilder.create(),
                PartPose.offset(1.0F, 21.0F, 0.0F));

        PartDefinition bottom = main.addOrReplaceChild("bottom", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20.0F, -18.0F, 0.0F, 42.0F, 36.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(90, 0).addBox(-20.0F, -18.0F, -3.0F, 38.0F, 36.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(172, 0).addBox(-14.0F, -14.0F, 3.1F, 28.0F, 28.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.0F, 3.0F, 2.0F, 0.0F, 1.5708F, -1.5708F));

        PartDefinition chair = bottom.addOrReplaceChild("chair", CubeListBuilder.create()
                .texOffs(54, 92).addBox(1.0F, -8.0F, 1.9F, 11.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.0F, 0.0F, 0.6F));
        chair.addOrReplaceChild("chair_r1", CubeListBuilder.create()
                .texOffs(54, 92).addBox(-5.5F, -8.0F, -3.0F, 11.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8.5F, -9.0F, 4.9F, 0.0F, 0.0F, 1.5708F));
        chair.addOrReplaceChild("chair_r2", CubeListBuilder.create()
                .texOffs(54, 92).addBox(-5.5F, -8.0F, -3.0F, 11.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8.5F, 9.0F, 4.9F, 0.0F, 0.0F, 1.5708F));

        PartDefinition right = main.addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-8.0F, -4.5F, -2.25F, 25.0F, 16.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 100).addBox(-8.0F, -4.5F, 0.75F, 25.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(54, 74).addBox(-19.0F, -4.5F, -2.25F, 11.0F, 16.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-19.25F, -11.5F, 5.0F, 0.0F, -1.5708F, 0.0F));
        right.addOrReplaceChild("right_r1", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-12.5F, -3.0F, -1.0F, 25.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.5F, -5.5F, 0.75F, -1.5708F, 0.0F, 0.0F));

        PartDefinition left = main.addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-17.0F, -4.5F, -2.25F, 25.0F, 16.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 100).addBox(-17.0F, -4.5F, 0.75F, 25.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(54, 74).addBox(8.0F, -4.5F, -2.25F, 11.0F, 16.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(17.25F, -11.5F, 5.0F, 0.0F, 1.5708F, 0.0F));
        left.addOrReplaceChild("left_r1", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-12.5F, -3.0F, -1.0F, 25.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.5F, -5.5F, 0.75F, 1.5708F, 0.0F, 0.0F));

        main.addOrReplaceChild("back", CubeListBuilder.create()
                .texOffs(0, 39).mirror().addBox(6.0F, -5.5F, -1.0F, 10.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 39).addBox(-16.0F, -5.5F, -1.0F, 10.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-1.0F, -5.5F, 21.0F));

        main.addOrReplaceChild("front", CubeListBuilder.create()
                .texOffs(0, 52).addBox(-18.0F, -2.0F, 0.0F, 36.0F, 11.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 65).addBox(-16.0F, -5.0F, -4.0F, 32.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.0F, -9.0F, -14.0F, 0.0F, -3.1416F, 0.0F));

        PartDefinition wheel = main.addOrReplaceChild("wheel", CubeListBuilder.create(),
                PartPose.offset(-1.0F, 3.0F, 0.0F));

        PartDefinition rightWheel = wheel.addOrReplaceChild("right_wheel", CubeListBuilder.create()
                .texOffs(24, 39).addBox(-6.5F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(70, 39).addBox(-3.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.25F)),
                PartPose.offset(-29.5F, -2.5F, 4.5F));
        rightWheel.addOrReplaceChild("right_wheel_r1", CubeListBuilder.create()
                .texOffs(-11, 140).addBox(-5.5F, 0.0F, -5.5F, 11.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.7854F, -3.1416F));
        PartDefinition rightRoll = rightWheel.addOrReplaceChild("right_roll", CubeListBuilder.create()
                .texOffs(82, 39).addBox(-4.5F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(76, 47).addBox(0.5F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.0F, 0.0F, 0.0F));
        addBlades(rightRoll, 92, 1.5F, false);

        PartDefinition leftWheel = wheel.addOrReplaceChild("left_wheel", CubeListBuilder.create()
                .texOffs(24, 39).mirror().addBox(-13.5F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(70, 39).mirror().addBox(0.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.25F)).mirror(false),
                PartPose.offset(29.5F, -2.5F, 4.5F));
        leftWheel.addOrReplaceChild("right_wheel_r2", CubeListBuilder.create()
                .texOffs(-11, 140).mirror().addBox(-5.5F, 0.0F, -5.5F, 11.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, -0.7854F, -3.1416F));
        PartDefinition leftRoll = leftWheel.addOrReplaceChild("left_roll", CubeListBuilder.create()
                .texOffs(82, 39).mirror().addBox(-5.5F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(76, 47).mirror().addBox(-2.5F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-3.0F, 0.0F, 0.0F));
        addBlades(leftRoll, 92, -1.5F, true);

        PartDefinition leash = main.addOrReplaceChild("leash", CubeListBuilder.create(),
                PartPose.offset(-1.0F, -1.0F, -15.0F));
        leash.addOrReplaceChild("left_leash_r1", CubeListBuilder.create()
                .texOffs(180, 39).mirror().addBox(-1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 10.0F, new CubeDeformation(-0.2F)).mirror(false),
                PartPose.offsetAndRotation(7.5F, -14.5F, -19.4F, 0.0F, 1.5708F, 1.5708F));
        leash.addOrReplaceChild("right_leash_r1", CubeListBuilder.create()
                .texOffs(180, 39).addBox(-1.5F, -1.5F, -6.5F, 3.0F, 3.0F, 10.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(-7.0F, -13.5F, -19.4F, 0.0F, 1.5708F, 1.5708F));
        leash.addOrReplaceChild("leash_r1", CubeListBuilder.create()
                .texOffs(172, 21).addBox(-1.5F, -1.5F, -9.5F, 0.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(12.0F, -11.5F, -22.6F, -1.5708F, 1.309F, -1.5708F));
        leash.addOrReplaceChild("leash_r2", CubeListBuilder.create()
                .texOffs(172, 21).addBox(-1.5F, -1.5F, -9.5F, 0.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -11.5F, -22.6F, -1.5708F, 1.309F, -1.5708F));
        leash.addOrReplaceChild("leash_r3", CubeListBuilder.create()
                .texOffs(153, 39).addBox(-1.5F, -1.5F, -10.5F, 3.0F, 3.0F, 21.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -11.5F, -19.4F, 0.0F, 1.5708F, 0.0F));
        leash.addOrReplaceChild("leash_r4", CubeListBuilder.create()
                .texOffs(132, 39).addBox(-1.5F, -1.5F, -3.5F, 3.0F, 3.0F, 14.0F, new CubeDeformation(-0.1F)),
                PartPose.offsetAndRotation(0.0F, -8.5F, -19.0F, -1.0908F, 0.0F, 0.0F));
        leash.addOrReplaceChild("leash_r5", CubeListBuilder.create()
                .texOffs(186, 28).addBox(-1.5F, -1.5F, 0.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, -3.4F, -23.3F, 0.5672F, 0.0F, 0.0F));
        leash.addOrReplaceChild("leash_r6", CubeListBuilder.create()
                .texOffs(100, 39).addBox(-1.5F, -1.5F, 0.5F, 3.0F, 3.0F, 10.0F, new CubeDeformation(-0.2F)),
                PartPose.offsetAndRotation(0.0F, 3.5F, -9.0F, 0.5672F, 0.0F, 0.0F));
        leash.addOrReplaceChild("leash_r7", CubeListBuilder.create()
                .texOffs(105, 39).addBox(-1.5F, -1.5F, -10.5F, 3.0F, 3.0F, 21.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -4.5F, -10.0F, -0.2618F, 0.0F, 0.0F));
        leash.addOrReplaceChild("leash_r8", CubeListBuilder.create()
                .texOffs(105, 39).addBox(-1.5F, -1.5F, -10.5F, 3.0F, 3.0F, 21.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 2.5F, -6.0F, -0.2618F, 0.0F, 0.0F));

        PartDefinition leashWheel = leash.addOrReplaceChild("leash_wheel", CubeListBuilder.create(),
                PartPose.offset(0.0F, -3.5F, -22.9F));
        leashWheel.addOrReplaceChild("leash_wheel_r1", CubeListBuilder.create()
                .texOffs(180, 28).addBox(-1.0F, -1.5F, -13.5F, 2.0F, 3.0F, 27.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        PartDefinition leashRightRoll = leashWheel.addOrReplaceChild("leash_right_roll", CubeListBuilder.create()
                .texOffs(76, 47).addBox(-1.0F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-12.0F, 0.0F, -0.1F));
        addBlades(leashRightRoll, 108, 0.0F, false);
        PartDefinition leashLeftRoll = leashWheel.addOrReplaceChild("leash_left_roll", CubeListBuilder.create()
                .texOffs(76, 47).mirror().addBox(-1.0F, -4.0F, -4.0F, 2.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(12.0F, 0.0F, -0.1F));
        addBlades(leashLeftRoll, 108, 0.0F, true);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addBlades(PartDefinition roll, int vOffset, float x, boolean mirror) {
        CubeListBuilder blade;
        if (mirror) {
            blade = CubeListBuilder.create().texOffs(0, vOffset).mirror()
                    .addBox(0.0F, -8.0F, -8.0F, 0.0F, 16.0F, 16.0F, new CubeDeformation(0.0F))
                    .mirror(false);
        } else {
            blade = CubeListBuilder.create().texOffs(0, vOffset)
                    .addBox(0.0F, -8.0F, -8.0F, 0.0F, 16.0F, 16.0F, new CubeDeformation(0.0F));
        }
        roll.addOrReplaceChild("blade_1", blade, PartPose.offsetAndRotation(x, -3.7082F, -11.4127F, 0.4712F, 0.0F, 0.0F));
        roll.addOrReplaceChild("blade_2", blade, PartPose.offsetAndRotation(x, 9.7082F, -7.0534F, 1.7279F, 0.0F, 0.0F));
        roll.addOrReplaceChild("blade_3", blade, PartPose.offsetAndRotation(x, 9.7082F, 7.0534F, 2.9845F, 0.0F, 0.0F));
        roll.addOrReplaceChild("blade_4", blade, PartPose.offsetAndRotation(x, -3.7082F, 11.4127F, -2.042F, 0.0F, 0.0F));
        roll.addOrReplaceChild("blade_5", blade, PartPose.offsetAndRotation(x, -12.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        this.main.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        this.leash.yRot = netHeadYaw / (180.0F / (float) Math.PI);
        this.leash.xRot = headPitch / (180.0F / (float) Math.PI);
        float wheelSwing = limbSwing;
        if (entity.isAutoPilot()) {
            float horizontalSpeed = (float) entity.getDeltaMovement().horizontalDistance();
            wheelSwing = horizontalSpeed > 0.005F ? ageInTicks * horizontalSpeed * 1.5F : 0.0F;
        }
        this.rightRoll.xRot = wheelSwing;
        this.leftRoll.xRot = wheelSwing;
        this.leashRightRoll.xRot = wheelSwing;
        this.leashLeftRoll.xRot = wheelSwing;

        // 自主飞行时的姿态：车身轻微俯仰 + 上下浮动 + 左右摆，让它看起来在飞而不是平移。
        // 基准姿态在构造器里存好了，这里只叠增量，落地/待命时原样归位。
        if (entity.isAutoPilot() && !entity.onGround()) {
            this.main.xRot = this.mainPitchBase + net.minecraft.util.Mth.sin(ageInTicks * 0.12F) * 0.05F;
            this.main.zRot = this.mainRollBase + net.minecraft.util.Mth.cos(ageInTicks * 0.18F) * 0.03F;
            this.main.y = this.mainYBase + net.minecraft.util.Mth.sin(ageInTicks * 0.10F) * 0.8F;
            this.leash.xRot += net.minecraft.util.Mth.sin(ageInTicks * 0.12F) * 0.08F;
        } else {
            this.main.xRot = this.mainPitchBase;
            this.main.zRot = this.mainRollBase;
            this.main.y = this.mainYBase;
        }
    }
}
