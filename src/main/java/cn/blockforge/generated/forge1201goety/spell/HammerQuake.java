package cn.blockforge.generated.goetysupreme.spell;

import cn.blockforge.generated.goetysupreme.compat.JerotesFocusBurst;
import cn.blockforge.generated.goetysupreme.mixin.QuakeHurtAccess;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.geomancy.QuakingSpell;
import com.Polarice3.Goety.utils.WandUtil;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class HammerQuake {
    private static final ThreadLocal<HammerQuake> ACTIVE = new ThreadLocal<>();
    private final Map<LivingEntity, Hit> hits = new HashMap<>();
    private final LivingEntity owner;
    private HammerQuake(LivingEntity owner) { this.owner = owner; }
    private record Hit(long tick, int time, float damage) {}

    public static void start(ServerLevel world, LivingEntity caster, SpellStat stats) {
        HammerQuake cast = new HammerQuake(caster);
        boolean ring = caster.isShiftKeyDown();
        QuakingSpell quake = new QuakingSpell() {
            @Override public boolean isShifting(LivingEntity entity) { return ring; }
        };
        SpellStat state = quake.defaultStats();
        if (stats != null) state.setPotency(stats.getPotency());
        ItemStack geo = new ItemStack(ModItems.GEO_STAFF.get());
        int steps = ring ? (int)state.getRadius() + 1 : state.getRange();
        if (WandUtil.enchantedFocus(caster)) steps += WandUtil.getLevels(
                ring ? ModEnchantments.RADIUS.get() : ModEnchantments.RANGE.get(), caster);
        for (int i=1; i<=steps; i++) {
            int time = quake.defaultCastDuration() + i;
            JerotesFocusBurst.scheduleShot(i, () -> {
                if (!caster.isAlive() || caster.level()!=world) return;
                HammerQuake previous = ACTIVE.get();
                ACTIVE.set(cast);
                try { quake.useSpell(world, caster, geo, time, state); }
                finally { if (previous==null) ACTIVE.remove(); else ACTIVE.set(previous); }
            });
        }
    }

    // 附加波独立维护原版受伤窗口，防止同一波多个方块重复命中，也不吞掉巨锤本体的伤害。
    public static boolean hit(LivingEntity target, DamageSource source, float amount) {
        HammerQuake cast = ACTIVE.get();
        if (cast == null) return target.hurt(source, amount);
        QuakeHurtAccess access = (QuakeHurtAccess)target;
        int oldTime = target.invulnerableTime;
        float oldHit = access.supreme$lastHit();
        long now = target.level().getGameTime();
        Hit last = cast.hits.get(target);
        var previous = target.getLastDamageSource();
        if (oldTime > 0 && previous != null && !(previous.getEntity() == cast.owner
                && previous.is(cn.blockforge.generated.goetysupreme.util.GiantHammerWaveDamage.PLAYER_SEISMIC_WAVE))
                && oldTime > (last == null ? 0 : last.time - (now-last.tick))) {
            last = new Hit(now, oldTime, oldHit);
        }
        target.invulnerableTime = last == null ? 0 : (int)Math.max(0, last.time - (now-last.tick));
        access.supreme$lastHit(last==null ? 0 : last.damage);
        ACTIVE.remove();
        try {
            boolean result = target.hurt(source, amount);
            cast.hits.put(target, new Hit(now,target.invulnerableTime,access.supreme$lastHit()));
            return result;
        } finally {
            target.invulnerableTime = oldTime;
            access.supreme$lastHit(oldHit);
            ACTIVE.set(cast);
        }
    }
}
