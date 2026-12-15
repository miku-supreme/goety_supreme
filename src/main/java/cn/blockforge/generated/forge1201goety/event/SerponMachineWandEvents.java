package cn.blockforge.generated.goetysupreme.event;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.magic.IWand;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

/** Provides the wand-left-click autonomous-mode toggle without eagerly linking optional JV entity classes. */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class SerponMachineWandEvents {

    private static final ResourceLocation CHARIOT_ID =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "serpon_chariot_servant");
    private static final ResourceLocation TURRET_ID =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "serpon_crossbow_turret_servant");

    private SerponMachineWandEvents() {
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(player.getMainHandItem().getItem() instanceof IWand)) {
            return;
        }
        Entity target = event.getTarget();
        if (!(target instanceof IServant servant)) {
            return;
        }
        ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        if ((!CHARIOT_ID.equals(typeId) && !TURRET_ID.equals(typeId))
                || servant.getTrueOwner() != player) {
            return;
        }
        servant.updateMoveMode(player);
        event.setCanceled(true);
    }
}
