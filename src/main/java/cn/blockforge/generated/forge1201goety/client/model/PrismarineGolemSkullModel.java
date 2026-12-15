package cn.blockforge.generated.goetysupreme.client.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/** 原巨像 Head 子树原样复用，只将头底移到方块地面；破损/休眠由独立纹理表现。 */
public final class PrismarineGolemSkullModel extends SkullModelBase {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "prismarine_golem_skull"), "main");
    private final ModelPart head;

    public PrismarineGolemSkullModel(ModelPart root) {
        head = root.getChild("root").getChild("Waist").getChild("Head");
        // Head 外壳底部为 3 + 0.25 像素，负 Y 渲染后对齐 y=0。
        head.setPos(0.0F, -3.25F, 0.0F);
    }

    public static LayerDefinition createBodyLayer() {
        return PrismarineGolemModel.createBodyLayer();
    }

    @Override
    public void setupAnim(float animation, float yaw, float pitch) {
        head.yRot = yaw * ((float) Math.PI / 180.0F);
        head.xRot = pitch * ((float) Math.PI / 180.0F);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        head.render(pose, buffer, light, overlay, red, green, blue, alpha);
    }
}
