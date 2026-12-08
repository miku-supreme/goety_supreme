package fuzs.mutantmonsters.init;

import fuzs.mutantmonsters.capability.SeismicWavesCapability;
import fuzs.puzzleslib.api.capability.v2.data.PlayerCapabilityKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;

public final class ModRegistry {

    public static final ResourceKey<DamageType> PIERCING_MOB_ATTACK_DAMAGE_TYPE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("mutantmonsters", "piercing_mob_attack"));

    public static final ResourceKey<DamageType> EFFECTS_BYPASSING_MOB_ATTACK_DAMAGE_TYPE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    new ResourceLocation("mutantmonsters", "effects_bypassing_mob_attack"));

    public static final PlayerCapabilityKey<SeismicWavesCapability> SEISMIC_WAVES_CAPABILITY = null;

    private ModRegistry() {
    }
}
