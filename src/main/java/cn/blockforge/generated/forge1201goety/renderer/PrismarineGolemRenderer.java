package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemModel;
import cn.blockforge.generated.goetysupreme.entity.EntityEmissiveMaskLayer;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 海晶石巨像渲染器。
 *
 * <p>三张纹理：常态（无眉毛）/ 战斗态（有眉毛，有目标时切）/ 发光层。
 * 体型按监狱傀儡的方式：碰撞箱由 {@code ModEntityTypes} 的 {@code sized} 拉到 5.5 格，
 * 渲染端再按 {@link #SCALE} 把模型（像素高约 3.44 格）放大到同一高度。
 */
public final class PrismarineGolemRenderer
        extends MobRenderer<PrismarineGolem, PrismarineGolemModel<PrismarineGolem>> {

    /** 模型原始高度约 3.44 格，放大到 6.5 格。 */
    public static final float SCALE = 1.89F;

    private static final ResourceLocation NORMAL = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_normal.png");
    private static final ResourceLocation COMBAT = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_combat.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(
            GeneratedMod.MOD_ID, "textures/entity/prismarine_golem_glow.png");

    public PrismarineGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new PrismarineGolemModel<>(context.bakeLayer(PrismarineGolemModel.LAYER_LOCATION)), 1.2F);
        this.addLayer(new EntityEmissiveMaskLayer<>(this, entity -> GLOW));
    }

    @Override
    public void scale(PrismarineGolem entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(SCALE, SCALE, SCALE);
        super.scale(entity, poseStack, partialTickTime);
    }

    @Override
    public ResourceLocation getTextureLocation(PrismarineGolem entity) {
        return entity.isCombatTexture() ? COMBAT : NORMAL;
    }
}
