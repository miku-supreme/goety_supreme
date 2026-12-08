package cn.blockforge.generated.goetysupreme.block;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.spell.EndermanHandFocusSpell;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class EndermanHandCarriedBlock {

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getPersistentData().remove(EndermanHandFocusSpell.HELD_BLOCK_TAG);
            player.getPersistentData().remove(EndermanHandHeldBlockLogic.HELD_POS_TAG);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        EndermanHandHeldBlockLogic.sweepLegacyDisplay(event.getEntity());
        EndermanHandHeldBlockLogic.ensureDisplay(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        EndermanHandHeldBlockLogic.ensureDisplay(event.getEntity());
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        EndermanHandHeldBlockLogic.ensureDisplay(event.getEntity());
    }

    private EndermanHandCarriedBlock() {
    }
}
