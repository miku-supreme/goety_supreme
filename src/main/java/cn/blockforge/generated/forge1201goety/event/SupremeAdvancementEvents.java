package cn.blockforge.generated.goetysupreme.event;

import com.Polarice3.Goety.api.entities.IOwned;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.AbstractSoulReaper;
import cn.blockforge.generated.goetysupreme.entity.CoalGolem;
import cn.blockforge.generated.goetysupreme.entity.CryptNecromancerServant;
import cn.blockforge.generated.goetysupreme.entity.DoomFiveHeadShark;
import cn.blockforge.generated.goetysupreme.entity.GreenSmith;
import cn.blockforge.generated.goetysupreme.entity.GreenSmithServant;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;
import cn.blockforge.generated.goetysupreme.entity.HeartlessBulwarkGuardServant;
import cn.blockforge.generated.goetysupreme.entity.NamelessWither;
import cn.blockforge.generated.goetysupreme.entity.PrismarineGolem;
import cn.blockforge.generated.goetysupreme.util.Ifrit;
import cn.blockforge.generated.goetysupreme.entity.ReaperNecromancer;
import cn.blockforge.generated.goetysupreme.entity.ReaperNecromancerServant;
import cn.blockforge.generated.goetysupreme.block.ScorchbackEggBlock;
import cn.blockforge.generated.goetysupreme.entity.SakuraSpiritServant;
import cn.blockforge.generated.goetysupreme.event.ServantAdvancementEvents;
import cn.blockforge.generated.goetysupreme.entity.SoulReaper;
import cn.blockforge.generated.goetysupreme.entity.SoulReaperServant;
import cn.blockforge.generated.goetysupreme.event.SupremeAdvancementEvents;
import cn.blockforge.generated.goetysupreme.entity.WitherServant;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlord;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlordServant;
import java.util.List;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class SupremeAdvancementEvents {

    private static final String MOD_ID = GeneratedMod.MOD_ID;

    private static final ResourceLocation WHY_RISK_YOUR_LIFE = id("why_risk_your_life");

    private static final ResourceLocation ZOMBIE_LORD = id("zombie_lord");
    private static final ResourceLocation METEOR_FOCUS = id("meteor_focus");

    private static final ResourceLocation BACK_FROM_EXTINCTION = id("back_from_extinction");

    private static final ResourceLocation INTERFERING_WITH_JUSTICE = id("interfering_with_justice");

    private static final ResourceLocation WAILING_ECHO = id("wailing_echo");

    private static final ResourceLocation TASTIER_PREY = id("tastier_prey");

    private static final ResourceLocation HUNTERS_END = id("hunters_end");

    private static final ResourceLocation NARROW_ENCOUNTER = id("narrow_encounter");

    private static final ResourceLocation LONELY_HEART = id("lonely_heart");

    private static final ResourceLocation APPLE_A_DAY = id("apple_a_day");

    private static final ResourceLocation CHILD_KING = id("child_king");

    private static final ResourceLocation PRISMARINE_COLOSSUS = id("prismarine_colossus");
    private static final ResourceLocation HEARTLESS_GUARD = id("heartless_bulwark_guard");
    private static final ResourceLocation REAPER_SERVANT = id("reaper_necromancer_servant");
    private static final ResourceLocation SOUL_REAPER_SERVANT = id("soul_reaper_servant");
    private static final ResourceLocation SOUL_REAPER_SERVANT_FULL = id("soul_reaper_servant_full");
    private static final ResourceLocation GREEN_SMITH_SERVANT = id("green_smith_servant");
    private static final ResourceLocation WARLORD_SERVANT = id("where_is_swagger");
    private static final ResourceLocation COAL_GOLEM_RESTART = id("coal_golem_restart");
    private static final ResourceLocation FIVE_HEAD_SHARK = id("doom_five_head_shark");
    private static final ResourceLocation SAKURA_SPIRIT = id("sakura_spirit_servant");
    private static final ResourceLocation WITHER_SERVANT = id("wither_servant");
    private static final ResourceLocation NAMELESS_WITHER = id("nameless_wither");
    private static final ResourceLocation CRYPT_NECROMANCER = id("crypt_necromancer_servant");
    private static final ResourceLocation SERPON_FIRE_APOSTLE = id("serpon_fire_apostle");
    private static final ResourceLocation SEA_WAVE = id("sea_wave_servant");
    private static final ResourceLocation DROUGHT_WILDFIRE = id("drought_wildfire_servant");

    private static final String SERPON_COMBAT_EXECUTER_CLASS =
            "cn.blockforge.generated.goetysupreme.entity.SerponCombatExecuter";
    private static final String SERPON_FIRE_APOSTLE_CLASS =
            "cn.blockforge.generated.goetysupreme.entity.SerponFireApostle";
    private static final String SEA_WAVE_SERVANT_CLASS =
            "cn.blockforge.generated.goetysupreme.entity.SeaWaveServant";
    private static final String DROUGHT_WILDFIRE_SERVANT_CLASS =
            "cn.blockforge.generated.goetysupreme.entity.DroughtWildfireServant";

    private static final double ENCOUNTER_RANGE = 32.0D;

    private static final double PAIR_SEARCH_RANGE = 48.0D;

    private static final double PAIR_DISTANCE = 12.0D;

    private SupremeAdvancementEvents() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead == null || dead.level().isClientSide()) {
            return;
        }
        ServerPlayer player = ServantAdvancementEvents.creditPlayer(event.getSource().getEntity());
        if (player == null) {
            player = ServantAdvancementEvents.creditPlayer(event.getSource().getDirectEntity());
        }
        if (player == null) {
            return;
        }
        if (isSerponCombatExecuter(dead)) {
            ServantAdvancementEvents.award(player, WHY_RISK_YOUR_LIFE, "execute_ally");
        } else if (dead instanceof WitherWarlord) {
            ServantAdvancementEvents.award(player, INTERFERING_WITH_JUSTICE, "defeat_warlord");
        } else if (dead instanceof ReaperNecromancer) {
            ServantAdvancementEvents.award(player, WAILING_ECHO, "kill_reaper");
        } else if (dead instanceof SoulReaper) {
            ServantAdvancementEvents.award(player, HUNTERS_END, "defeat_soul_reaper");
        } else if (dead instanceof Ifrit ifrit && !ifrit.isClone()) {
            ServantAdvancementEvents.award(player, LONELY_HEART, "defeat_ifrit");
        } else if (dead instanceof GreenSmith) {
            ServantAdvancementEvents.award(player, APPLE_A_DAY, "kill_smith_necromancer");
        }
        // 「你再也吓不到我了」：满级渡魂之镰仆从亲手斩除一只孤魂尸鬼（Goety Wight）。
        if (AbstractSoulReaper.isWight(dead)) {
            SoulReaperServant soulReaper = null;
            if (event.getSource().getEntity() instanceof SoulReaperServant servant) {
                soulReaper = servant;
            } else if (event.getSource().getDirectEntity() instanceof SoulReaperServant servant) {
                soulReaper = servant;
            }
            if (soulReaper != null && soulReaper.getGrowthLevel() >= AbstractSoulReaper.MAX_GROWTH_LEVEL) {
                awardOnce(player, SOUL_REAPER_SERVANT_FULL, "slay_wight_with_full_soul_reaper");
            }
        }
    }

    private static boolean isSerponCombatExecuter(LivingEntity entity) {
        return isExactClass(entity, SERPON_COMBAT_EXECUTER_CLASS);
    }

    /**
     * 仅按类名精确匹配，避免在未安装 J 村时解析其可选接口导致 NoClassDefFoundError。
     */
    private static boolean isExactClass(LivingEntity entity, String className) {
        return entity != null && className.equals(entity.getClass().getName());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 != 0 || player.isSpectator()) {
            return;
        }
        meetSoulReaper(player);
        pairServants(player);
        meetChildKing(player);
        awardOwnedPresence(player);
    }

    /**
     * 召唤/获得类成就统一兜底：每秒检查玩家附近的己方仆从。
     * 灵魂罐复活、仪式、刷怪蛋、结构建造等路径不一定触发原版 summoned_entity，
     * 统一按“在场且主人是当前玩家”判定，避免漏成就。
     */
    private static void awardOwnedPresence(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(ENCOUNTER_RANGE);
        List<LivingEntity> owned = player.level().getEntitiesOfClass(LivingEntity.class, area,
                servant -> servant.isAlive() && owns(servant, player));
        for (LivingEntity servant : owned) {
            if (servant instanceof PrismarineGolem) {
                awardOnce(player, PRISMARINE_COLOSSUS, "build_prismarine_colossus");
            } else if (servant instanceof HeartlessBulwarkGuardServant) {
                awardOnce(player, HEARTLESS_GUARD, "summon_heartless_guard");
            } else if (servant instanceof ReaperNecromancerServant) {
                awardOnce(player, REAPER_SERVANT, "obtain_reaper_servant");
            } else if (servant instanceof SoulReaperServant) {
                awardOnce(player, SOUL_REAPER_SERVANT, "obtain_soul_reaper_servant");
            } else if (servant instanceof GreenSmithServant) {
                awardOnce(player, GREEN_SMITH_SERVANT, "obtain_green_smith_servant");
            } else if (servant instanceof WitherWarlordServant) {
                awardOnce(player, WARLORD_SERVANT, "summon_warlord_servant");
            } else if (servant instanceof CoalGolem) {
                awardOnce(player, COAL_GOLEM_RESTART, "build_coal_golem");
            } else if (servant instanceof DoomFiveHeadShark) {
                awardOnce(player, FIVE_HEAD_SHARK, "summon_doom_five_head_shark");
            } else if (servant instanceof SakuraSpiritServant) {
                awardOnce(player, SAKURA_SPIRIT, "summon_sakura_spirit_servant");
            } else if (servant instanceof WitherServant) {
                awardOnce(player, WITHER_SERVANT, "summon_wither_servant");
            } else if (servant instanceof NamelessWither) {
                awardOnce(player, NAMELESS_WITHER, "summon_nameless_wither");
            } else if (isExactClass(servant, SERPON_FIRE_APOSTLE_CLASS)) {
                awardOnce(player, SERPON_FIRE_APOSTLE, "summon_fire_apostle");
            } else if (isExactClass(servant, SEA_WAVE_SERVANT_CLASS)) {
                awardOnce(player, SEA_WAVE, "summon_sea_wave_servant");
            } else if (isExactClass(servant, DROUGHT_WILDFIRE_SERVANT_CLASS)) {
                awardOnce(player, DROUGHT_WILDFIRE, "summon_drought_wildfire_servant");
            }
        }
    }

    private static void awardOnce(ServerPlayer player, ResourceLocation advancementId, String criterion) {
        if (!ServantAdvancementEvents.isDone(player, advancementId)) {
            ServantAdvancementEvents.award(player, advancementId, criterion);
        }
    }

    /**
     * 「孩子王！」：玩家身边出现自己的墓灵死灵法师仆从（孩子王模型）即达成。
     * 转化仪式不会触发原版 summoned_entity 判定，所以这里做服务端兜底判定。
     */
    private static void meetChildKing(ServerPlayer player) {
        if (ServantAdvancementEvents.isDone(player, CHILD_KING)) {
            return;
        }
        AABB area = player.getBoundingBox().inflate(ENCOUNTER_RANGE);
        if (!player.level().getEntitiesOfClass(GraveSoulNecromancerServant.class, area,
                servant -> servant.isAlive() && owns(servant, player)).isEmpty()) {
            ServantAdvancementEvents.award(player, CHILD_KING, "bind_child_king");
        }
    }

    private static void meetSoulReaper(ServerPlayer player) {
        if (ServantAdvancementEvents.isDone(player, TASTIER_PREY)) {
            return;
        }
        AABB area = player.getBoundingBox().inflate(ENCOUNTER_RANGE);
        if (!player.level().getEntitiesOfClass(SoulReaper.class, area, LivingEntity::isAlive).isEmpty()) {
            ServantAdvancementEvents.award(player, TASTIER_PREY, "meet_soul_reaper");
        }
    }

    private static void pairServants(ServerPlayer player) {
        if (ServantAdvancementEvents.isDone(player, NARROW_ENCOUNTER)) {
            return;
        }
        AABB area = player.getBoundingBox().inflate(PAIR_SEARCH_RANGE);
        var warlords = player.level().getEntitiesOfClass(WitherWarlordServant.class, area,
                servant -> servant.isAlive() && owns(servant, player));
        if (warlords.isEmpty()) {
            return;
        }
        var smiths = player.level().getEntitiesOfClass(GreenSmithServant.class, area,
                servant -> servant.isAlive() && owns(servant, player));
        for (WitherWarlordServant warlord : warlords) {
            for (GreenSmithServant smith : smiths) {
                if (warlord.distanceToSqr(smith) <= PAIR_DISTANCE * PAIR_DISTANCE) {
                    ServantAdvancementEvents.award(player, NARROW_ENCOUNTER, "servants_meet");
                    return;
                }
            }
        }
    }

    private static boolean owns(@Nullable LivingEntity servant, ServerPlayer player) {
        return servant instanceof IOwned owned && owned.getTrueOwner() == player;
    }

    public static void onSedimentLordSummoned(ServerPlayer player) {
        // 保留原判据名，避免旧存档中已完成的进度被重置。
        ServantAdvancementEvents.award(player, ZOMBIE_LORD, "revive_from_coffin");
    }

    public static void onMeteorCast(ServerPlayer player) {
        ServantAdvancementEvents.award(player, METEOR_FOCUS, "cast_meteor");
    }

    public static void onScorchbackEggHatched(@Nullable net.minecraft.world.entity.Entity owner) {
        if (owner instanceof ServerPlayer player) {
            ServantAdvancementEvents.award(player, BACK_FROM_EXTINCTION, "hatch_egg");
        }
    }
}
