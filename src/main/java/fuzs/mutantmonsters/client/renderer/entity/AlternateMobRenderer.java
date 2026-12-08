package fuzs.mutantmonsters.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;

public abstract class AlternateMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
    public AlternateMobRenderer(EntityRendererProvider.Context context, M entityModelIn, float shadowSizeIn) {
        super(context, entityModelIn, shadowSizeIn);
    }

    public void render(T entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn,
            MultiBufferSource bufferIn, int packedLightIn) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    protected boolean hasAlternateRender(T mob, float partialTicks, PoseStack matrixStackIn,
            MultiBufferSource bufferIn, int packedLightIn) {
        return false;
    }

    protected float getAlpha(T mob, float partialTicks) {
        return 1.0F;
    }

    protected boolean showsHurtColor(T mob) {
        return mob.hurtTime > 0;
    }
}
