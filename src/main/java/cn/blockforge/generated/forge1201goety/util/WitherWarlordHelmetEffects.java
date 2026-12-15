package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.utils.CuriosFinder;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import cn.blockforge.generated.goetysupreme.util.WitherWarlordHelmetEffects;
import cn.blockforge.generated.goetysupreme.mixin.CuriosFinderNetherCrownMixin;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class WitherWarlordHelmetEffects {

    private static final int WINDOW_TICKS = 40;

    private static final float RAW_THRESHOLD = 60.0F;

    private static final int EXTRA_IFRAME_TICKS = 10;

    private static final int MAX_EXTRA_IFRAME_TICKS = 100;

    private static final Map<Player, Blessing> BLESSINGS = new WeakHashMap<>();

    private WitherWarlordHelmetEffects() {
    }

    public static boolean wearingHelmInHeadSlot(LivingEntity entity) {
        if (!(entity instanceof Player player) || !GeneratedMod.WITHER_WARLORD_HELMET.isPresent()) {
            return false;
        }
        return player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)
                .is(GeneratedMod.WITHER_WARLORD_HELMET.get())
                || !CuriosFinder.findCurio(player, GeneratedMod.WITHER_WARLORD_HELMET.get()).isEmpty();
    }

    public static boolean countsAsNetherCrown(LivingEntity entity) {
        return wearingHelmInHeadSlot(entity);
    }

    /** 杖是不是下界魔杖（NETHER 类型杖，能承载 NETHER 系聚晶）。 */
    public static boolean isNetherWand(ItemStack staff) {
        if (staff == null || staff.isEmpty() || !(staff.getItem() instanceof IWand wand)) {
            return false;
        }
        return wand.getSpellTypes().contains(SpellType.NETHER);
    }

    /** 凋灵战盔 + （淬炼之戒 或 熔铸不渝之戒）都穿戴着（骨质/风刃聚晶的组合加成前提，用户 2026-12-09）。 */
    public static boolean wearsHelmetAndTemperedRing(LivingEntity entity) {
        return wearingHelmInHeadSlot(entity)
                && entity instanceof Player player
                && (RingServantGear.ownerHas(player, GeneratedMod.IMMUTABLE_RING.get())
                    || RingServantGear.ownerHas(player, GeneratedMod.TEMPERED_RING.get()));
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Player player)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !wearingHelmInHeadSlot(player)) {
            return;
        }
        Blessing blessing = BLESSINGS.get(player);
        if (blessing != null && blessing.extraIframes > 0) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)
                || player.level().isClientSide
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !wearingHelmInHeadSlot(player)) {
            return;
        }
        Blessing blessing = BLESSINGS.computeIfAbsent(player, ignored -> new Blessing());
        long now = player.level().getGameTime();
        if (now - blessing.windowStart > WINDOW_TICKS) {
            blessing.windowStart = now;
            blessing.accumulated = 0.0F;
        }
        blessing.accumulated += event.getAmount();
        if (blessing.accumulated > RAW_THRESHOLD) {
            blessing.accumulated = 0.0F;
            blessing.windowStart = now;
            blessing.extraIframes = Math.min(MAX_EXTRA_IFRAME_TICKS,
                    blessing.extraIframes + EXTRA_IFRAME_TICKS);
        }
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide) {
            Blessing blessing = BLESSINGS.get(player);
            if (blessing != null && blessing.extraIframes > 0) {
                blessing.extraIframes--;
            }
        }
    }

    private static final class Blessing {
        private long windowStart;
        private float accumulated;
        private int extraIframes;
    }
}
