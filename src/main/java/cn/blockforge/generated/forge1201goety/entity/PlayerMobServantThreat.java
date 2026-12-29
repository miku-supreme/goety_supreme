package cn.blockforge.generated.goetysupreme.entity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

final class PlayerMobServantThreat {

    private static final int FOCUS_FIRE_LONG_WINDOW_TICKS = 40;
    private final PlayerMobRisk risk=new PlayerMobRisk();
    int danger(){return risk.level(mob.tickCount,mob.getMaxHealth(),mob.getHealth()+mob.getAbsorptionAmount());}
    boolean lethalRepeat(){return risk.lethalRepeat(mob.tickCount,mob.getHealth()+mob.getAbsorptionAmount());}
    private static final int FOCUS_FIRE_COOLDOWN_TICKS = 60;
    private static final int PARTING_SHOT_COOLDOWN_TICKS = 40;
    private static final double ATTACKER_SCAN_RADIUS = 16.0D;

    private final PlayerMobServant mob;

    PlayerMobServantThreat(PlayerMobServant mob) {
        this.mob = mob;
    }

    public boolean isHostile() {
        return false;
    }

    public void setHostile(boolean hostile) {
    }

    public void checkHostility() {
    }

    public boolean isValidCombatTargetForGoal(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living == mob || !living.isAlive()) {
            return false;
        }
        if (living == mob.getTrueOwner() || mob.isAllyWith(living)) {
            return false;
        }
        if (living instanceof Player player && player.isCreative()) {
            return false;
        }
        return !mob.isAlliedTo(living);
    }

    public boolean isHostileTowardServant(LivingEntity entity) {
        if (entity == null || entity == mob || !entity.isAlive()) return false;
        // 只有攻击自己或正对自己愤怒的单位才需解析主人及阵营。
        return ((entity instanceof Mob attacker && attacker.getTarget()==mob)
                || (entity instanceof NeutralMob neutral && neutral.isAngryAt(mob)))
                && isValidCombatTargetForGoal(entity);
    }

    public List<LivingEntity> nearbyAttackers(double radius) {
        if (mob.tickCount != mob.attackerCacheTick) {
            mob.attackerCacheTick = mob.tickCount;
            List<LivingEntity> scanned = new ArrayList<>();
            for (LivingEntity entity : mob.level().getEntitiesOfClass(LivingEntity.class,
                    mob.getBoundingBox().inflate(ATTACKER_SCAN_RADIUS))) {
                if (this.isHostileTowardServant(entity)) {
                    scanned.add(entity);
                }
            }
            scanned.sort(java.util.Comparator.comparingDouble(mob::distanceTo));
            mob.attackerCache = scanned;
        }
        if (radius >= ATTACKER_SCAN_RADIUS) {
            return mob.attackerCache;
        }
        double sqr = radius * radius;
        List<LivingEntity> filtered = new ArrayList<>();
        for (LivingEntity entity : mob.attackerCache) {
            if (mob.distanceToSqr(entity) <= sqr) {
                filtered.add(entity);
            }
        }
        return filtered;
    }

    @Nullable
    public LivingEntity nearestThreat(@Nullable LivingEntity target, double radius) {
        LivingEntity nearest = target != null && target.isAlive() ? target : null;
        double best = nearest == null ? Double.MAX_VALUE : mob.distanceTo(nearest);
        // 使用本刻已排序的全量缓存并就地过滤，避免每个施法分支另建列表。
        double limit=radius*radius;
        for (LivingEntity attacker : this.nearbyAttackers(ATTACKER_SCAN_RADIUS)) {
            if (radius<ATTACKER_SCAN_RADIUS && mob.distanceToSqr(attacker)>limit) continue;
            double distance = mob.distanceTo(attacker);
            if (distance < best) {
                best = distance;
                nearest = attacker;
            }
        }
        return nearest;
    }

    void recordHurt(float damage) {
        if(damage<=0)return;
        risk.add(mob.tickCount,damage);
        mob.recentHurtTicks.addLast(mob.tickCount);
        this.pruneHurtTicks();
    }

    private void pruneHurtTicks() {
        while (!mob.recentHurtTicks.isEmpty()
                && mob.tickCount - mob.recentHurtTicks.peekFirst() > FOCUS_FIRE_LONG_WINDOW_TICKS) {
            mob.recentHurtTicks.pollFirst();
        }
    }

    public boolean isUnderFocusFire() {
        return danger()>=2 || controlEmergency();
    }

    private boolean controlEmergency(){
        return PlayerMobAttackValue.controlled(mob) && mob.tactics.pursuingBoss()!=null
                && (danger()>=1 || mob.recoveryActive()) && mob.tactics.pursuingBoss().hasLineOfSight(mob);
    }

    public boolean isUnderPanicEscape() {
        return danger()==3;
    }

    /**
     * 最近 {@code windowTicks} 刻内的受伤次数。
     *
     * <p>按真实命中次数计数（帧伤吃满就算满），窗口用严格 {@code <}：
     * 只覆盖刚过去的那一秒，20 刻前的那一次不算，避免延续到下一秒。</p>
     */
    private int hurtCountWithin(int windowTicks) {
        this.pruneHurtTicks();
        int count = 0;
        for (int tick : mob.recentHurtTicks) {
            if (mob.tickCount - tick < windowTicks) {
                count++;
            }
        }
        return count;
    }

    public boolean isFocusFireEscapeReady() {
        return mob.focusFireEscapeCooldown <= 0;
    }

    public void markFocusFireEscaped() {
        risk.clear();
        mob.focusFireEscapeCooldown = FOCUS_FIRE_COOLDOWN_TICKS;
        mob.recentHurtTicks.clear();
    }

    public boolean isPartingShotReady() {
        return mob.partingShotCooldown <= 0;
    }

    public void markPartingShotUsed() {
        mob.partingShotCooldown = PARTING_SHOT_COOLDOWN_TICKS;
    }
}
