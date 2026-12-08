package fuzs.mutantmonsters.client.renderer.entity;

import fuzs.mutantmonsters.world.entity.projectile.MutantArrow;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class MutantArrowRenderer extends EntityRenderer<MutantArrow> {
    public MutantArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(MutantArrow entity) {
        return new ResourceLocation("mutantmonsters", "textures/entity/mutant_arrow.png");
    }
}
