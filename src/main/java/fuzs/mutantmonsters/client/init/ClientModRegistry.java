package fuzs.mutantmonsters.client.init;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class ClientModRegistry {
    public static final ModelLayerLocation MUTANT_ZOMBIE = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_zombie"), "main");
    public static final ModelLayerLocation MUTANT_SNOW_GOLEM = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_snow_golem"), "main");
    public static final ModelLayerLocation MUTANT_SNOW_GOLEM_HEAD = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_snow_golem_head"), "main");
    public static final ModelLayerLocation MUTANT_SKELETON = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_skeleton"), "main");
    public static final ModelLayerLocation MUTANT_CROSSBOW = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_crossbow"), "main");
    public static final ModelLayerLocation MUTANT_ENDERMAN = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_enderman"), "main");
    public static final ModelLayerLocation MUTANT_ARROW = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "mutant_arrow"), "main");

    public static final ModelLayerLocation ENDERSOUL_CLONE = new ModelLayerLocation(
            new ResourceLocation("mutantmonsters", "endersoul_clone"), "main");

    private ClientModRegistry() {
    }
}
