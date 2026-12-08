package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.HostileCoalGolem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 敌对煤炭傀儡的 BGM —— 照红石傀儡同款（Goety {@code ClientEvents} line 310 的参数：
 * {@code RM_THEME} + {@code BOSS_POST_2}，音量 0.75、音调 1.0）。
 *
 * <p><b>为什么单独一个类</b>：{@link ClientModEvents} 是 {@code Bus.MOD} 的订阅者，
 * 只能收 {@code IModBusEvent}；而 {@code TickEvent.ClientTickEvent} 属于 forge 总线，
 * 混在一起会在启动时抛
 * {@code IllegalArgumentException: ... not a subtype of IModBusEvent} 直接崩游戏。
 *
 * <p>Goety 自带的 boss 音乐 tick 只认它自己的实体，所以这里单独扫一遍附近的
 * {@link HostileCoalGolem}，只对「已激活」的（休眠和苏醒动画中都不算）播音乐。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class CoalGolemBossMusic {

    private CoalGolemBossMusic() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        if (minecraft.player.tickCount % 20 != 0) {
            return;
        }
        HostileCoalGolem golem = minecraft.level
                .getEntitiesOfClass(HostileCoalGolem.class,
                        minecraft.player.getBoundingBox().inflate(64.0D),
                        g -> g.isAlive() && g.isActiveBoss())
                .stream().findFirst().orElse(null);
        if (golem == null) {
            return;
        }
        com.Polarice3.Goety.client.events.ClientEvents.playBossMusic(
                com.Polarice3.Goety.init.ModSounds.RM_THEME.get(),
                com.Polarice3.Goety.init.ModSounds.BOSS_POST_2.get(),
                golem, 0.75F, 1.0F);
    }
}
