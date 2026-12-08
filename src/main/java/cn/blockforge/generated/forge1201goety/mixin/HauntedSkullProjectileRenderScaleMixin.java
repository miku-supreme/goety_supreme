package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import com.Polarice3.Goety.client.render.HauntedSkullProjectileRenderer;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 缠魂飞颅的视觉体型缩放。
 *
 * <p>客户端的投射物实例由网络用 Goety 的 EntityType 工厂创建，不会是我们的子类，
 * 所以服务端 {@code SupremeHauntedSkullProjectile.getDimensions} 只影响碰撞箱；
 * 视觉放大必须在渲染层做。这里在 render 开头乘上 owner 强化倍率。
 */
@Mixin(value = HauntedSkullProjectileRenderer.class, remap = false)
public abstract class HauntedSkullProjectileRenderScaleMixin {

    /** 每级体型 +15%（用户 2026-12-08 口径）。 */
    private static final double SIZE_PER_STAGE = 0.15D;

    @Inject(
            method = "render(Lcom/Polarice3/Goety/common/entities/projectiles/HauntedSkullProjectile;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"),
            require = 0,
            remap = false)
    private void goetySupreme$scaleSkull(HauntedSkullProjectile entity, float yaw, float partialTicks,
            PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        Entity owner = entity.getOwner();
        int stages = owner == null ? 0 : GraveSoulBoundEnhancements.stages(owner);
        if (stages > 0) {
            float scale = (float) (1.0D + SIZE_PER_STAGE * stages);
            poseStack.scale(scale, scale, scale);
        }
    }
}
