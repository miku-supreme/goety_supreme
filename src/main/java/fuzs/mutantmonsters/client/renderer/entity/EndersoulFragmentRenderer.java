package fuzs.mutantmonsters.client.renderer.entity;

import fuzs.mutantmonsters.world.entity.EndersoulFragment;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class EndersoulFragmentRenderer extends EntityRenderer<EndersoulFragment> {
    public EndersoulFragmentRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EndersoulFragment entity) {
        throw new IllegalStateException("Replaced by Mutant Monsters at runtime");
    }
}
