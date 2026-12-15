package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 蓄力期间保留同一个空间声源，避免服务器每秒重发造成间隙、叠音和尾音越过下砸。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PrismarineGolemChargeSound extends AbstractTickableSoundInstance {
    private static final java.util.Map<PrismarineGolem, PrismarineGolemChargeSound> SOUNDS =
            new java.util.HashMap<>();
    private final PrismarineGolem golem;

    private PrismarineGolemChargeSound(PrismarineGolem golem) {
        super(GeneratedMod.PRISMARINE_GOLEM_THUNDER_CHARGE.get(), SoundSource.HOSTILE,
                SoundInstance.createUnseededRandom());
        this.golem = golem;
        // 沿用 SupremeBossLoopMusic 的原生零延迟循环方式；距离由 sounds.json 的 48 控制。
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.updatePosition();
    }

    private void updatePosition() {
        this.x = this.golem.getX();
        this.y = this.golem.getY();
        this.z = this.golem.getZ();
    }

    @Override
    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.golem.isRemoved() || minecraft.level != this.golem.level()
                || !this.golem.isChargingThunder()) {
            this.stop();
            return;
        }
        this.updatePosition();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isPaused()) return;
        SOUNDS.entrySet().removeIf(entry -> {
            PrismarineGolem golem = entry.getKey();
            if (minecraft.level != golem.level() || golem.isRemoved() || !golem.isChargingThunder()
                    || entry.getValue().isStopped()) {
                minecraft.getSoundManager().stop(entry.getValue());
                return true;
            }
            return false;
        });
        if (minecraft.level == null || minecraft.player == null) return;
        for (net.minecraft.world.entity.Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof PrismarineGolem golem && golem.isChargingThunder()
                    && golem.distanceToSqr(minecraft.player) < PrismarineGolem.THUNDER_CHARGE_SOUND_RANGE
                            * PrismarineGolem.THUNDER_CHARGE_SOUND_RANGE
                    && !SOUNDS.containsKey(golem)) {
                PrismarineGolemChargeSound sound = new PrismarineGolemChargeSound(golem);
                SOUNDS.put(golem, sound);
                minecraft.getSoundManager().play(sound);
            }
        }
    }
}
