package cn.blockforge.generated.goetysupreme.compat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 可选 Better-Mob-Combat 桥接。BetterCombat/BMC 类型只在可选模组存在后通过反射解析，
 * 不进入普通项目类的签名、字段或静态引用。
 */
public final class BetterMobCombatCompat {
    private static final String MOD_ID = "bettermobcombat";
    private static final Logger LOGGER = LoggerFactory.getLogger("goety_supreme/bettermobcombat");
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private static volatile Boolean loaded;
    private static volatile Api api;
    private static volatile boolean apiResolutionFailed;

    private BetterMobCombatCompat() {
    }

    public enum AttackResult {
        NO_BETTER_COMBAT_ATTACK,
        OUT_OF_REACH,
        HANDLED_BY_BETTER_COMBAT,
        QUEUED_BY_BETTER_COMBAT
    }

    public static boolean isLoaded() {
        Boolean current = loaded;
        if (current == null) {
            synchronized (BetterMobCombatCompat.class) {
                current = loaded;
                if (current == null) {
                    current = ModList.get().isLoaded(MOD_ID);
                    loaded = current;
                }
            }
        }
        return current;
    }

    /**
     * 请求 BMC 原生延迟起手。返回 HANDLED 时，调用方不能再执行原版命中或固定 goal 冷却。
     * customDamageApplicator 仍由 BMC processAttack 调用，只负责在本 goal 已失效时阻止旧攻击穿透。
     */
    public static AttackResult tryStartAttack(Mob mob, Entity target, BooleanSupplier stillValid,
            Runnable beforeStart, Runnable onUpswingStarted, Runnable onUpswingRejected,
            BiConsumer<Mob, Entity> customDamageApplicator) {
        if (!isLoaded()) {
            return AttackResult.NO_BETTER_COMBAT_ATTACK;
        }
        Api currentApi = api();
        if (currentApi == null) {
            return AttackResult.NO_BETTER_COMBAT_ATTACK;
        }

        try {
            // BMC 的 cancelUpswing 不清 upswingTicks；旧起手未结束时不能提交新回调或回退原版命中。
            if (currentApi.getUpswingTicks.invoke(mob) instanceof Number ticks && ticks.intValue() > 0) {
                return AttackResult.HANDLED_BY_BETTER_COMBAT;
            }

            Object attackHand = currentApi.getCurrentAttack.invoke(mob);
            if (attackHand == null) {
                return AttackResult.NO_BETTER_COMBAT_ATTACK;
            }

            Object attributes = attackHand.getClass().getMethod("attributes").invoke(attackHand);
            Object attack = attackHand.getClass().getMethod("attack").invoke(attackHand);
            if (attributes == null || attack == null) {
                return AttackResult.NO_BETTER_COMBAT_ATTACK;
            }

            Object attackReady = currentApi.isAttackReady.invoke(null, mob);
            if (!(attackReady instanceof Boolean ready) || !ready) {
                return AttackResult.HANDLED_BY_BETTER_COMBAT;
            }

            Object attackRangeValue = attributes.getClass().getMethod("attackRange").invoke(attributes);
            if (!(attackRangeValue instanceof Number attackRange)) {
                return AttackResult.NO_BETTER_COMBAT_ATTACK;
            }
            Object withinRange = currentApi.isWithinAttackRange.invoke(null, mob, target, attack,
                    attackRange.doubleValue());
            if (!(withinRange instanceof Boolean inRange) || !inRange) {
                return AttackResult.OUT_OF_REACH;
            }

            Runnable delayedUpswing = () -> {
                if (!stillValid.getAsBoolean()) {
                    onUpswingRejected.run();
                    return;
                }
                try {
                    beforeStart.run();
                    currentApi.startUpswing.invoke(mob, attributes, customDamageApplicator);
                    if (currentApi.getUpswingTicks.invoke(mob) instanceof Number ticks && ticks.intValue() > 0) {
                        onUpswingStarted.run();
                    } else {
                        onUpswingRejected.run();
                    }
                } catch (Throwable throwable) {
                    onUpswingRejected.run();
                    warnOnce("start_upswing", "调用 Better-Mob-Combat 起手失败；本次攻击已跳过", throwable);
                }
            };
            currentApi.setDelayedUpswing.invoke(null, mob, delayedUpswing);
            return AttackResult.QUEUED_BY_BETTER_COMBAT;
        } catch (InvocationTargetException exception) {
            warnOnce("attack_request", "查询 Better-Mob-Combat 攻击时发生异常", exception.getCause());
            return AttackResult.NO_BETTER_COMBAT_ATTACK;
        } catch (Throwable throwable) {
            warnOnce("attack_request", "查询 Better-Mob-Combat 攻击时发生异常", throwable);
            return AttackResult.NO_BETTER_COMBAT_ATTACK;
        }
    }

    public static boolean windingUp(Mob mob){
        if(!isLoaded())return false;
        Api a=api();
        try{return a!=null && a.getUpswingTicks.invoke(mob) instanceof Number n && n.intValue()>0;}
        catch(ReflectiveOperationException | LinkageError e){warnOnce("upswing_time","读取武器起手状态失败",e);return false;}
    }

    /** 取消本桥接已启动的 BMC 起手；排队回调另外由 goal token 守卫失效。 */
    public static void cancelUpswing(Mob mob) {
        if (!isLoaded()) {
            return;
        }
        Api currentApi = api();
        if (currentApi == null) {
            return;
        }
        try {
            currentApi.cancelUpswing.invoke(mob);
        } catch (Throwable throwable) {
            warnOnce("cancel_upswing", "取消 Better-Mob-Combat 起手失败", throwable);
        }
    }

    private static Api api() {
        Api current = api;
        if (current != null || apiResolutionFailed) {
            return current;
        }
        synchronized (BetterMobCombatCompat.class) {
            current = api;
            if (current != null || apiResolutionFailed) {
                return current;
            }
            try {
                ClassLoader loader = BetterMobCombatCompat.class.getClassLoader();
                Class<?> bcEntityApi = Class.forName("net.bettercombat.api.EntityPlayer_BetterCombat", false, loader);
                Class<?> mobCombatHelper = Class.forName(
                        "me.Thelnfamous1.bettermobcombat.logic.MobCombatHelper", false, loader);
                Class<?> windupApi = Class.forName(
                        "me.Thelnfamous1.bettermobcombat.api.MobAttackWindup", false, loader);

                Method getCurrentAttack = bcEntityApi.getMethod("getCurrentAttack");
                Method isAttackReady = findStaticMethod(mobCombatHelper, "isAttackReady", 1);
                Method isWithinAttackRange = findStaticMethod(mobCombatHelper, "isWithinAttackRange", 4);
                Method setDelayedUpswing = findStaticMethod(mobCombatHelper, "setDelayedUpswing", 2);
                Method startUpswing = findInstanceMethod(windupApi, "bettermobcombat$startUpswing", 2);
                Method getUpswingTicks = windupApi.getMethod("bettermobcombat$getUpswingTicks");
                Method cancelUpswing = windupApi.getMethod("bettermobcombat$cancelUpswing");
                current = new Api(getCurrentAttack, isAttackReady, isWithinAttackRange,
                        setDelayedUpswing, startUpswing, getUpswingTicks, cancelUpswing);
                api = current;
            } catch (Throwable throwable) {
                apiResolutionFailed = true;
                warnOnce("api_resolution", "Better-Mob-Combat API 不可用；保留普通近战兜底", throwable);
                return null;
            }
        }
        return current;
    }

    private static Method findStaticMethod(Class<?> owner, String name, int parameterCount)
            throws NoSuchMethodException {
        for (Method method : owner.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount
                    && Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        throw new NoSuchMethodException(owner.getName() + "." + name + "/" + parameterCount);
    }

    private static Method findInstanceMethod(Class<?> owner, String name, int parameterCount)
            throws NoSuchMethodException {
        for (Method method : owner.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount
                    && !Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        throw new NoSuchMethodException(owner.getName() + "." + name + "/" + parameterCount);
    }

    private static void warnOnce(String key, String message, Throwable throwable) {
        if (WARNED.add(key)) {
            LOGGER.warn("{}（{}）", message, throwable == null ? "unknown" : throwable.toString());
        }
    }

    private record Api(Method getCurrentAttack, Method isAttackReady, Method isWithinAttackRange,
            Method setDelayedUpswing, Method startUpswing, Method getUpswingTicks, Method cancelUpswing) {
    }
}
