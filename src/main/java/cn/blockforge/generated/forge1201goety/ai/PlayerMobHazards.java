package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import com.Polarice3.Goety.common.entities.projectiles.GroundProjectile;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.common.entities.projectiles.ScatterMine;
import com.Polarice3.Goety.common.entities.util.CastSpellTrap;
import com.Polarice3.Goety.common.entities.util.FirePillar;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 每个仆从的局部导航快照。共享记忆只存位置和标识，不持有世界或实体引用。 */
public final class PlayerMobHazards extends GroundPathNavigation {
    private record Warning(UUID owner, BlockPos pos, UUID source, long until) {}
    private static final Map<Level, List<Warning>> WARNINGS = new WeakHashMap<>();
    private List<AABB> zones = List.of();
    private long sampled = Long.MIN_VALUE;
    private final PlayerMobHazardStance stance = new PlayerMobHazardStance(this);
    final PlayerMobHazardEscape escape;
    private static final boolean DEBUG = Boolean.getBoolean("goety_supreme.hazardDebug");
    private static final double WATCH_RANGE_SQR = cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals.PlayerMobTridentAttackGoal.MAX_THROW_RANGE_SQR;
    private String lastAction = "";

    void trace(String action) {
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"导航行为",action,zones.size());
        if (DEBUG && !action.equals(lastAction)) {
            lastAction = action;
            com.mojang.logging.LogUtils.getLogger().info("[仆从避险] id={} pos={} zones={} action={}",
                    mob.getId(), mob.blockPosition(), zones.size(), action);
        }
    }

    public PlayerMobHazards(PlayerMobServant servant, Level level) {
        super(servant, level);
        escape = new PlayerMobHazardEscape(servant,this);
    }

    static boolean friendly(PlayerMobServant self, Entity caster) {
        return caster != null && (caster == self || caster == self.getTrueOwner()
                || caster == self.getMasterOwner() || caster instanceof LivingEntity living && MobUtil.areAllies(living, self));
    }

    static AABB danger(PlayerMobServant self, Entity e) {
        if (!e.isAlive()) return null;
        // 凋灵死灵法师生成的是 FirePillar，使用狱火伤害，但并非 Hellfire 实体。
        if (e instanceof CastSpellTrap trap) {
            if (friendly(self, trap.getOwner())) return null;
            return trap instanceof FirePillar ? trap.getBoundingBox().inflate(self.getBbWidth(), 8, self.getBbWidth()) : trap.getBoundingBox();
        }
        if (e instanceof ScatterMine mine) {
            if (friendly(self, mine.getOwner())) return null;
            // Goety ScatterMine.trigger 使用的实际触发箱。
            double r = 0.6D + mine.getExtraRadius();
            return mine.getBoundingBox().inflate(r, r / 2, r);
        }
        if (e instanceof GroundProjectile ground) {
            if (friendly(self, ground.getOwner()) || ground instanceof Hellfire && ground.lifeTicks <= 13) return null;
            return e.getBoundingBox();
        }
        if (e instanceof AreaEffectCloud cloud && !friendly(self, cloud.getOwner())
                && cloud.getPotion().getEffects().stream().anyMatch(effect -> effect.getEffect().getCategory() == MobEffectCategory.HARMFUL)) {
            return cloud.getBoundingBox();
        }
        // 飞行中的弹体由限频侧闪处理，不能把整片弹幕当成不可通行的地面障碍。
        return null;
    }

    public static void remember(PlayerMobServant self, DamageSource damage, int duration) {
        if (self.level().isClientSide || !self.isAlive()) return;
        Entity direct = damage.getDirectEntity();
        // 火柱由实际实体和预热时钟追踪。不能再把同一火柱记作不可穿越的普通伤害区。
        if (direct instanceof FirePillar) return;
        if (friendly(self, damage.getEntity())) return;
        // 近战、摔落、饥饿和持续燃烧不是地面法术；爆炸的直接来源可能是远处施法者。
        boolean blast = damage.is(DamageTypeTags.IS_EXPLOSION);
        if (direct instanceof LivingEntity && !blast) return;
        if (direct instanceof AbstractArrow || damage.is(DamageTypeTags.IS_FALL)) return;
        Entity local = direct != null && !(direct instanceof LivingEntity)
                && direct.getBoundingBox().intersects(self.getBoundingBox()) ? direct : null;
        if (!blast && local == null) {
            // 无直接来源的持续药效不能作为陷阱。只在脚边有法术实体时记录位置。
            boolean spell = !self.level().getEntities(self, self.getBoundingBox(), e ->
                    e instanceof com.Polarice3.Goety.api.entities.ISpellEntity || e instanceof AreaEffectCloud).isEmpty();
            if (!spell || damage.typeHolder().unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(true)) return;
        }
        if (local instanceof Projectile
                && local.getDeltaMovement().lengthSqr() > self.getSpeed() * self.getSpeed()) return;
        UUID group = group(self);
        var list = WARNINGS.computeIfAbsent(self.level(), ignored -> new ArrayList<>());
        BlockPos pos = self.blockPosition();
        long now = self.level().getGameTime();
        list.removeIf(w -> w.until <= now || w.owner.equals(group) && w.pos.equals(pos));
        list.add(new Warning(group, pos, local == null || blast ? null : local.getUUID(), now + duration));
    }

    private static UUID group(PlayerMobServant self) {
        return self.getOwnerId() == null ? self.getUUID() : self.getOwnerId();
    }

    private static List<AABB> scan(Level level, PlayerMobServant self, AABB box) {
        return scan(level,self,box,false);
    }

    static List<AABB> nonFire(PlayerMobServant self,AABB box) {
        return scan(self.level(),self,box,true);
    }

    private static List<AABB> scan(Level level, PlayerMobServant self, AABB box, boolean skipFire) {
        List<AABB> areas = new ArrayList<>();
        for (Entity e : cn.blockforge.generated.goetysupreme.entity.PlayerMobBattlefield.traps(level,box.inflate(0,8,0))) {
            if (skipFire && e instanceof FirePillar) continue;
            AABB area = danger(self, e);
            if (area != null && area.intersects(box)) areas.add(area);
        }
        var warnings = WARNINGS.get(level);
        if (warnings != null && level instanceof net.minecraft.server.level.ServerLevel server) {
            UUID owner = group(self);
            warnings.removeIf(w -> w.until <= level.getGameTime() || w.source != null && server.getEntity(w.source) == null);
            for (Warning w : warnings) {
                if (!w.owner.equals(owner)) continue;
                Entity source = w.source == null ? null : server.getEntity(w.source);
                AABB area = source == null ? new AABB(w.pos) : source.getBoundingBox();
                if (area.intersects(box)) areas.add(area);
            }
        }
        return areas;
    }

    private void refresh() {
        if (sampled == mob.tickCount || level.isClientSide) return;
        sampled = mob.tickCount;
        boolean empty = zones.isEmpty();
        AABB search = mob.getBoundingBox().inflate(ServantMineAvoidance.SCAN_RADIUS);
        LivingEntity enemy = mob.getTarget();
        // 后撤时仍追踪目标脚下的柱子，避免刚离开扫描半径就误判为安全。
        if (enemy != null && enemy.isAlive() && mob.distanceToSqr(enemy) <= WATCH_RANGE_SQR) {
            search = search.minmax(enemy.getBoundingBox().inflate(ServantMineAvoidance.DESTINATION_CLEARANCE));
        }
        zones = scan(level, (PlayerMobServant)mob, search);
        if (sampled == 1 || empty != zones.isEmpty()) trace(zones.isEmpty() ? "导航启用/解除警戒" : "发现危险区域");
    }

    boolean unsafe(AABB box) {
        for (AABB zone : zones) if (zone.intersects(box)) return true;
        return false;
    }

    public static boolean landing(Level level, PlayerMobServant self, AABB box) {
        if (level.isClientSide) return false;
        for (var zone : scan(level, self, box.inflate(ServantMineAvoidance.DESTINATION_CLEARANCE))) {
            if (zone.intersects(box)) return true;
        }
        return false;
    }

    public boolean trapped() {
        refresh();
        return unsafe(mob.getBoundingBox());
    }

    public boolean escapingFire() { return escape.update(); }

    public boolean crosses(Vec3 step) {
        refresh();
        return escape.enters(mob.position().add(step)) || blocked(mob.getBoundingBox(), step);
    }

    boolean crossesOther(Vec3 step) {
        return blocked(nonFire((PlayerMobServant)mob,mob.getBoundingBox().inflate(ServantMineAvoidance.SCAN_RADIUS)),mob.getBoundingBox(),step);
    }

    // 以仆从整个身体扫过的线段为准，避免只检查终点而跨过地雷，也避免斜走误判整个矩形。
    private boolean blocked(AABB body, Vec3 step) {
        return blocked(zones,body,step);
    }

    static boolean blocked(List<AABB> zones,AABB body, Vec3 step) {
        if (zones.isEmpty()) return false;
        Vec3 start = body.getCenter();
        Vec3 end = start.add(step);
        for (AABB area : zones) {
            AABB expanded = area.inflate(body.getXsize()/2, body.getYsize()/2, body.getZsize()/2);
            if (body.intersects(area)) {
                // 已在危险内部时允许横向退出，不允许向中心钻得更深。
                if (body.move(step).intersects(area) && depth(expanded, end) > depth(expanded, start)) return true;
            } else if (body.move(step).intersects(area) || expanded.clip(start, end).isPresent()) return true;
        }
        return false;
    }

    private static double depth(AABB zone, Vec3 pos) {
        return Math.min(Math.min(pos.x-zone.minX, zone.maxX-pos.x), Math.min(pos.z-zone.minZ, zone.maxZ-pos.z));
    }

    public boolean preferRange(LivingEntity target) {
        // 先决定武器，不依赖寻路器声称某个理论近战点可达。
        return target != null && needsStance(target) && !trapped()
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target) > ((PlayerMobServant)mob).meleeAttackReachSqr();
    }

    public boolean holdRanged(LivingEntity target) {
        if (!mob.getSensing().hasLineOfSight(target) || !preferRange(target)) return false;
        stop();
        stance.circle((PlayerMobServant)mob, target);
        ((PlayerMobServant)mob).setCombatChaseSprint(false);
        trace("危险区域外远攻");
        return true;
    }

    public boolean positionForAttack(LivingEntity target, double speed) {
        refresh();
        return mob.distanceToSqr(target) <= WATCH_RANGE_SQR && stance.position((PlayerMobServant)mob, target, zones, speed);
    }

    void obstructed() { stance.obstructed(); }

    boolean approachingEdge() { return stance.approachingEdge(); }
    net.minecraft.world.level.pathfinder.Path alternativeAttackPath(LivingEntity target){
        refresh();return stance.attackPath((PlayerMobServant)mob,target);
    }

    public boolean safeStep(Vec3 step) {
        if (crosses(step)) return false;
        var body = mob.getBoundingBox();
        int parts = Math.max(1, (int)Math.ceil(step.length()/mob.getBbWidth()));
        for (int i=1; i<=parts; i++) {
            Vec3 offset = step.scale((double)i/parts);
            Vec3 pos = mob.position().add(offset);
            if (!level.noCollision(mob, body.move(offset)) || !level.getWorldBorder().isWithinBounds(body.move(offset))
                    || !level.loadedAndEntityCanStandOn(BlockPos.containing(pos.x,pos.y - 0.5D,pos.z),mob)
                    || cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,mob,pos.x,pos.y,pos.z)) return false;
        }
        return true;
    }

    boolean needsStance(LivingEntity target) {
        refresh();
        if (mob.distanceToSqr(target)>WATCH_RANGE_SQR) return false;
        Vec3 delta=target.position().subtract(mob.position());
        if(unsafe(target.getBoundingBox())){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"外围原因","敌人碰撞箱危险",zones.size());return true;}
        if(crosses(delta)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"外围原因","到中心的线穿越危险区",zones.size());return true;}
        if(Math.abs(delta.y)>mob.getBbHeight())return false;
        int count=(int)Math.ceil(delta.horizontalDistance()/mob.getBbWidth());
        for(int i=1;i<=count;i++) {
            Vec3 point=mob.position().add(delta.scale((double)i/count));
            if(cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,mob,point.x,point.y,point.z))return true;
        }
        return false;
    }

    Vec3 contour(LivingEntity target,Vec3 previous,int side,double step) {
        return contour(target,previous,side,step,false);
    }

    Vec3 contour(LivingEntity target,Vec3 previous,int side,double step,boolean usePath) {
        refresh();
        Vec3 delta=target.position().subtract(mob.position());
        List<AABB> edges=zones;
        if(Math.abs(delta.y)<=mob.getBbHeight()) {
            int count=(int)Math.ceil(delta.horizontalDistance()/mob.getBbWidth());
            for(int i=1;i<=count;i++) {
                Vec3 p=mob.position().add(delta.scale((double)i/count));
                if(!cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,mob,p.x,p.y,p.z))continue;
                edges=new ArrayList<>(zones);
                BlockPos center=BlockPos.containing(p);
                int radius=(int)Math.ceil(ServantMineAvoidance.DESTINATION_CLEARANCE);
                for(BlockPos pos:BlockPos.betweenClosed(center.offset(-radius,0,-radius),center.offset(radius,0,radius))) {
                    if(cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,mob,pos.getX()+0.5,p.y,pos.getZ()+0.5))
                        edges.add(new AABB(pos).inflate(0,mob.getBbHeight(),0));
                }
                break;
            }
        }
        return HazardContour.steer(edges,mob.getBoundingBox(),target.position(),previous,side,step,
                usePath ? offset->!crosses(offset) : this::safeStep);
    }

    @Override public void stop(){if(!isDone())if(BattleTrace.enabled(mob))BattleTrace.event(mob,"停止导航",BattleTrace.caller());super.stop();}
    @Override public void tick() {
        refresh();
        if (!isDone() && crosses(getPath().getNextEntityPos(mob).subtract(mob.position()))) {
            // 先抛弃危险路径，不能在原版重算延迟期间继续前进。
            BlockPos destination = getPath().getTarget();
            stop();
            Path replacement = createPath(destination, 0);
            if (replacement != null && !replacement.isDone()
                    && !crosses(replacement.getNextEntityPos(mob).subtract(mob.position()))) {
                moveTo(replacement, speedModifier);
                trace("绕行重算");
            } else {
                obstructed();
                trace("停止危险路径");
            }
        }
        super.tick();
    }

    @Override protected PathFinder createPathFinder(int limit) {
        nodeEvaluator = new WalkNodeEvaluator() {
            @Override public int getNeighbors(Node[] nodes, Node current) {
                int count = super.getNeighbors(nodes, current);
                refresh();
                if (zones.isEmpty() && !escape.hasFormation()) return count;
                int accepted = 0;
                AABB start = mob.getDimensions(mob.getPose()).makeBoundingBox(current.x + 0.5, current.y, current.z + 0.5);
                for (int i = 0; i < count; i++) {
                    Node n = nodes[i];
                    if (!escape.enters(new Vec3(n.x+.5,n.y,n.z+.5)) && !blocked(start, new Vec3(n.x-current.x, n.y-current.y, n.z-current.z))) nodes[accepted++] = n;
                }
                return accepted;
            }
        };
        nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(nodeEvaluator, limit);
    }
}
