package cn.blockforge.generated.goetysupreme.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.entity.SoarWing;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;

/**
 * 夜嚎之笛：夜晚且玩家超过三天没睡觉时，吹响后在头顶空中召唤凌翅（小 boss）。
 *
 * <p>限制照用户 2026-11-27 口径；蓄力/召唤手感照 {@code GhostNecromancerHornItem}。
 */
public class NightHowlFluteItem extends Item {

    /** 蓄力时长，和幽灵死灵法师号角一致。 */
    private static final int CHARGE_TICKS = 25;

    /** 原版幻翼的「三天没睡」阈值：72000 刻。 */
    public static final int NO_SLEEP_TICKS = 72000;

    /** 召唤高度：玩家头顶 8 格（用户：凌翅初始在空中召唤）。 */
    private static final double SPAWN_HEIGHT = 8.0D;

    public NightHowlFluteItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return CHARGE_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                living.getX(), living.getY(0.7D), living.getZ(),
                6, 0.45D, 0.7D, 0.45D, 0.01D);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) {
            return stack;
        }
        if(server.dimension()!=Level.OVERWORLD){
            player.displayClientMessage(Component.translatable("item.goety_supreme.summon.overworld_only"),true);
            return stack;
        }
        int rest = sinceRest(player);
        String failure = failure(server.dimensionType().hasSkyLight(), server.getSkyDarken(), rest);
        Vec3 spawn = player.position().add(0.0D, SPAWN_HEIGHT, 0.0D);
        if (failure == null && !summonSoarWing(server, player, spawn)) failure = "spawn";
        if (failure == null) {
            server.playSound(null, player.blockPosition(), GeneratedMod.NIGHT_HOWL_FLUTE_SOUND.get(),
                    SoundSource.NEUTRAL, 16.0F, 0.7F);
            server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    spawn.x, spawn.y + 0.5D, spawn.z,
                    64, 1.6D, 0.9D, 1.6D, 0.04D);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        } else {
            player.displayClientMessage(
                    Component.translatable("item.goety_supreme.night_howl_flute.failure." + failure,
                            Math.max(0, rest), NO_SLEEP_TICKS), true);
            server.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        return stack;
    }

    /** 普通玩家使用原版统计；巫妖沿用转化前记录，避免 Goety 每刻清空未眠进度。 */
    public static boolean canSummonHere(ServerLevel level, Player player) {
        return level.dimension()==Level.OVERWORLD && failure(level.dimensionType().hasSkyLight(), level.getSkyDarken(), sinceRest(player)) == null;
    }

    private static int sinceRest(Player player) {
        if(!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer))return -1;
        return com.Polarice3.Goety.utils.LichdomHelper.isLich(serverPlayer)
                ? serverPlayer.getPersistentData().getInt(RestClock.KEY)
                : serverPlayer.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
    }

    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
    public static final class RestClock {
        private static final String KEY="goety_supreme:soar_wing_awake";
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void tick(net.minecraftforge.event.TickEvent.PlayerTickEvent event){
            if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END
                    || !(event.player instanceof net.minecraft.server.level.ServerPlayer player) || !player.isAlive())return;
            var data=player.getPersistentData();
            if(!com.Polarice3.Goety.utils.LichdomHelper.isLich(player)){
                data.putInt(KEY,player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)));
            }else if(!player.isSleeping() && data.getInt(KEY)<NO_SLEEP_TICKS){
                data.putInt(KEY,data.getInt(KEY)+1);
            }
        }
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void wake(net.minecraftforge.event.entity.player.PlayerWakeUpEvent event){
            if(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player && player.isSleepingLongEnough())
                player.getPersistentData().putInt(KEY,0);
        }
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void clone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event){
            if(!event.isWasDeath())event.getEntity().getPersistentData().putInt(KEY,event.getOriginal().getPersistentData().getInt(KEY));
        }
    }

    static String failure(boolean skylight, int darkness, int rest) {
        if (rest < 0) return "stats";
        if (skylight && darkness < 5) return "night";
        return rest < NO_SLEEP_TICKS ? "rest" : null;
    }

    private static boolean summonSoarWing(ServerLevel level, Player player, Vec3 spawn) {
        SoarWing soar = ModEntityTypes.SOAR_WING.get().create(level);
        if (soar == null) {
            return false;
        }
        soar.moveTo(spawn.x, spawn.y, spawn.z, player.getYRot(), 0.0F);
        soar.finalizeSpawn(level, level.getCurrentDifficultyAt(player.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null, null);
        return level.addFreshEntity(soar) && !soar.isRemoved();
    }
}
