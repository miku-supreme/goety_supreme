package fuzs.mutantmonsters.client.renderer.entity;

import fuzs.mutantmonsters.world.entity.projectile.ThrowableBlock;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ThrowableBlockRenderer extends EntityRenderer<ThrowableBlock> {
    public ThrowableBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrowableBlock entity) {
        throw new IllegalStateException("Replaced by Mutant Monsters at runtime");
    }
}
