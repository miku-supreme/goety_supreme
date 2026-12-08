package cn.blockforge.generated.goetysupreme.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 使用原版 ShieldModel 几何显示堕落之盾。
 *
 * 直接照搬 sakura_sword 的 {@code CrystalShieldRenderer}：
 * 只有在模型 json 里把 parent 写成 {@code builtin/entity} 时，
 * ItemRenderer 才会走 BlockEntityWithoutLevelRenderer 这条路，
 * 于是第一人称/第三人称的变换完全由重写后的 display 控制，
 * 不会再像普通 JSON 模型那样被 ArmPose.BLOCK 的手臂姿势带着转 90°。
 */
public final class FellShieldRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/fell_shield.png");

    private static FellShieldRenderer INSTANCE;

    private final EntityModelSet entityModelSet;
    private ShieldModel shieldModel;

    private FellShieldRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet entityModelSet) {
        super(dispatcher, entityModelSet);
        this.entityModelSet = entityModelSet;
    }

    public static FellShieldRenderer getInstance() {
        if (INSTANCE == null) {
            Minecraft minecraft = Minecraft.getInstance();
            INSTANCE = new FellShieldRenderer(minecraft.getBlockEntityRenderDispatcher(),
                    minecraft.getEntityModels());
        }
        return INSTANCE;
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        shieldModel = null;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (shieldModel == null) {
            shieldModel = new ShieldModel(entityModelSet.bakeLayer(ModelLayers.SHIELD));
        }

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        RenderType renderType = RenderType.entityCutoutNoCull(TEXTURE);
        VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(buffer, renderType,
                true, stack.hasFoil());
        shieldModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
