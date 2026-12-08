package fuzs.mutantmonsters.client.renderer.entity;

import fuzs.mutantmonsters.world.entity.mutant.MutantEnderman;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class MutantEndermanRenderer extends AlternateMobRenderer<MutantEnderman, EntityModel<MutantEnderman>> {
    public MutantEndermanRenderer(EntityRendererProvider.Context context) {
        super(context, null, 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(MutantEnderman entity) {
        throw new IllegalStateException("Replaced by Mutant Monsters at runtime");
    }
}
