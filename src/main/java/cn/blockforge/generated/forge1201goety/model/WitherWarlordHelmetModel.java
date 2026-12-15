package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

/** 护甲接口的姿态适配器；几何和逐面 UV 始终使用作者原始 JSON 烘焙结果。 */
public final class WitherWarlordHelmetModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "wither_warlord_helmet"), "main");
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "armor/wither_warlord_helmet");
    public static final ResourceLocation TEXTURE = TextureAtlas.LOCATION_BLOCKS;

    public WitherWarlordHelmetModel(ModelPart root) {
        super(root, RenderType::entityCutoutNoCull);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        for (String name : new String[]{"head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"}) {
            mesh.getRoot().addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createOuterLayer() { return createBodyLayer(); }
    public static LayerDefinition createInnerLayer() { return createBodyLayer(); }
    public static LayerDefinition createBodyLayer(CubeDeformation deformation) { return createBodyLayer(); }

    @Override
    public void renderToBuffer(PoseStack poses, VertexConsumer vertices, int light, int overlay,
            float red, float green, float blue, float alpha) {
        if (!this.head.visible) return;
        poses.pushPose();
        // 与 HumanoidModel 的 AgeableListModel 头部路径保持一致。
        if (this.young) {
            poses.scale(0.75F, 0.75F, 0.75F);
            poses.translate(0.0D, 1.0D, 0.0D);
        }
        this.head.translateAndRotate(poses);
        renderAtHead(poses, vertices, light, overlay, red, green, blue, alpha);
        poses.popPose();
    }

    /** 输入已经位于佩戴者 head 原点；不应用物品展示用的 display.head。 */
    public static void renderAtHead(PoseStack poses, VertexConsumer vertices, int light, int overlay,
            float red, float green, float blue, float alpha) {
        var model = Minecraft.getInstance().getModelManager().getModel(MODEL);
        poses.pushPose();
        // 源 JSON 的底部原点为 (8,0,8)；照 Blockbench 实体导出同时翻转 X/Y。
        // 两轴翻转保持面片绕序，1 单位仍为 1 像素。
        poses.scale(-1.0F, -1.0F, 1.0F);
        poses.translate(-0.5D, 0.0D, -0.5D);
        var random = RandomSource.create(0L);
        for (var quad : model.getQuads(null, null, random)) {
            vertices.putBulkData(poses.last(), quad, new float[]{1, 1, 1, 1}, red, green, blue, alpha,
                    new int[]{light, light, light, light}, overlay, true);
        }
        poses.popPose();
    }
}
