package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Mirrors J Village's rider interaction without eagerly linking its optional entity class. */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class SerponTurretRiderControl {

    private static final ResourceLocation TURRET_ID =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "serpon_crossbow_turret_servant");

    private SerponTurretRiderControl() {
    }

    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getEntity();
        Entity vehicle = player.getVehicle();
        if (vehicle == null || vehicle.getPassengers().isEmpty()
                || vehicle.getPassengers().get(0) != player
                || !TURRET_ID.equals(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType()))) {
            return;
        }
        // Includes RightClickEmpty and entity interactions, which are missed by item/block-only hooks.
        player.swing(InteractionHand.MAIN_HAND);
    }
}
