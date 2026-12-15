package cn.blockforge.generated.goetysupreme.event;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.util.SerponMachineSummons;
import cn.blockforge.generated.goetysupreme.util.SerponMachineSummons.Kind;

/**
 * 带标记的 J 村原版机器物品（{@code jerotesvillage:serpon_chariot_item} /
 * {@code serpon_crossbow_turret_item}）的右键生成逻辑。
 *
 * <p>物品上的标记就是 {@link SerponMachineSummons#MARKER_NBT} 这个布尔 NBT：
 * <ul>
 *   <li><b>有标记</b>：右键方块时<span>由本模组</span>生成<b>仆从版</b>战车 / 弩台；</li>
 *   <li><b>没标记</b>：本事件直接放行，完全走 J 村原版 {@code SerponChariotItem#useOn}。</li>
 * </ul>
 *
 * <p>名额满了的处理照 Goety {@code Summoned#tryKill / warnKill} 的两段式（60 tick 窗口）：
 * 第一次点击只警告并拦下；<b>60 tick 内再点一次</b>则放行事件，让原版物品自己执行——
 * 我们不自己调 {@code useOn}，也就不存在递归，标记也不会被剥掉。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class SerponMachineItemEvents {

    /** 玩家持久化 NBT 前缀（玩家身上不与其他系统冲突）。 */
    private static final String NBT_PREFIX = "GoetySupremeSerponMachine.";
    /** 「上一次已经在某 tick 处理过」——保证一次点击不会被双手各触发一次。 */
    private static final String LAST_CLICK_KEY = NBT_PREFIX + "lastClick";
    /** 每种机器各自的警告时间戳。 */
    private static final String WARN_TICK_KEY = NBT_PREFIX + "warnTick.";

    /** 警告窗口：照 Goety {@code Summoned#warnKill} 的 {@code killChance = 60}。 */
    public static final long WARN_WINDOW_TICKS = 60L;

    private SerponMachineItemEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!isMarked(stack)) {
            return;
        }
        Kind kind = Kind.byOriginalItem(stack);
        if (kind == null || !SerponMachineSummons.isAvailable()) {
            return;
        }

        Level level = event.getLevel();
        Player player = event.getEntity();
        long now = level.getGameTime();
        CompoundTag data = player.getPersistentData();

        // 同一 tick 只处理一次：防止主手 / 副手各触发一遍（第二只手也要拦掉，
        // 否则那一只手会掉进原版 useOn，等于一次点击生成两台）。
        if (data.contains(LAST_CLICK_KEY) && data.getLong(LAST_CLICK_KEY) == now) {
            cancel(event);
            return;
        }

        if (level.isClientSide) {
            // 客户端统一拦下预测；真正生成 / 放行由服务端决定。
            cancel(event);
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        data.putLong(LAST_CLICK_KEY, now);

        BlockPos clicked = event.getPos();
        if (SerponMachineSummons.remainingSlots(serverLevel, player.getUUID(), kind) <= 0) {
            warnOrPassThrough(event, level, player, kind, now);
            return;
        }

        data.remove(WARN_TICK_KEY + kind.name());
        AbstractJerotesServant servant = SerponMachineSummons.spawn(serverLevel, kind,
                clicked.getX() + 0.5D, clicked.getY() + 1.0D, clicked.getZ() + 0.5D,
                player.getRandom().nextFloat() * 360.0F, player, stack, false);
        if (servant == null) {
            // 生成失败：不拦，让原版物品照常执行。
            return;
        }

        cancel(event);
        // 只有真正生成成功才消耗（照 SerponChariotItem#useOn 的成功分支）。
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        serverLevel.gameEvent(player, GameEvent.ENTITY_PLACE, clicked);
    }

    /**
     * 名额已满时的两段式：第一次点击警告并拦下，60 tick 内第二次点击放行原版物品。
     *
     * <p>放行就是「什么都不做」——不取消事件、不去调 {@code useOn}，原版 {@code SerponChariotItem}
     * 自己会生成 J 村原版实体，物品上的标记原样保留。
     */
    private static void warnOrPassThrough(PlayerInteractEvent.RightClickBlock event, Level level,
            Player player, Kind kind, long now) {
        CompoundTag data = player.getPersistentData();
        String key = WARN_TICK_KEY + kind.name();
        long lastWarn = data.getLong(key);
        if (data.contains(key) && now - lastWarn <= WARN_WINDOW_TICKS) {
            // 二段确认：放行，原版 useOn 执行。
            data.remove(key);
            return;
        }
        data.putLong(key, now);
        player.displayClientMessage(
                Component.translatable(SerponMachineSummons.LIMIT_MESSAGE_KEY), true);
        cancel(event);
    }

    /** 带标记的原版机器物品的说明行。 */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!isMarked(stack) || Kind.byOriginalItem(stack) == null) {
            return;
        }
        event.getToolTip().add(Component.translatable(SerponMachineSummons.TOOLTIP_KEY)
                .withStyle(ChatFormatting.GRAY));
    }

    /** 物品上是否带 {@link SerponMachineSummons#MARKER_NBT} 布尔标记。 */
    public static boolean isMarked(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(SerponMachineSummons.MARKER_NBT);
    }

    private static void cancel(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setUseItem(Event.Result.DENY);
        event.setUseBlock(Event.Result.DENY);
    }
}
