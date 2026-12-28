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
    private final PlayerMobCover cover=new PlayerMobCover();
    // 追杀者不随 Goal 切换而改变。只继承仍有出口、不会重新靠近射手的撤离路线。
    private LivingEntity runnerFrom;
    private LivingEntity circuitEnemy;
    private Vec3 circuitHeading=Vec3.ZERO;
    void circuitIntent(LivingEntity hunter,Vec3 heading){
        circuitEnemy=hunter;circuitHeading=heading.multiply(1,0,1).normalize();
    }
    public boolean keepCircuit(LivingEntity hunter,double pace){
        var p=(PlayerMobServant)mob;
        if(hunter==null || hunter!=circuitEnemy || hunter!=p.tactics.pursuingBoss() || p.isStaying() || p.isCommanded()
                || p.isPassenger() || p.pearlFlying() || trapped() || escapingFire() || isDone())return false;
        var next=getPath().getNextEntityPos(p);
        if(crosses(next.subtract(p.position())) || !p.isWithinRestriction(getPath().getTarget())
                || cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,p,next.x,next.y,next.z))return false;
        setSpeedModifier(pace);trace("进食牵制续路");return true;
    }
    // 飞行中只补空缺的输入，不改速度、不请求跳跃；按剩余重力轨迹检查方块和落点。
    Vec3 circuitAir(double speed){
        var p=(PlayerMobServant)mob;
        if(circuitEnemy==null || circuitEnemy!=p.tactics.pursuingBoss() || (!p.tactics.onCircuit() && !p.eatingBite)
                || p.onGround() || p.isInWater() || p.isInLava() || p.isNoGravity() || p.onClimbable() || p.isFallFlying()
                || p.isPassenger() || p.isCommanded() || p.horizontalCollision || p.hurtTime>0 || trapped() || escapingFire()
                || p.projectileDangerUntil>=p.tickCount)return Vec3.ZERO;
        Vec3 v=p.getDeltaMovement(),delta=Vec3.ZERO;
        Vec3 dir=circuitHeading.lengthSqr()>0?circuitHeading:v.multiply(1,0,1).normalize();
        if(dir.dot(v)<0)dir=v.multiply(1,0,1).normalize();
        if(dir.lengthSqr()==0)return Vec3.ZERO;
        double gravity=p.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
        for(int t=1;t<=20;t++){
            Vec3 step=v.add(dir.scale(.02F*.98F*speed));Vec3 next=delta.add(step);
            var box=p.getBoundingBox().move(next);var at=p.position().add(next);var pos=BlockPos.containing(at);
            if(!level.hasChunkAt(pos) || !p.isWithinRestriction(pos) || !level.getWorldBorder().isWithinBounds(box) || unsafe(box) || crosses(next))return Vec3.ZERO;
            if(!level.noCollision(p,box)){
                var feet=pos.above();
                if(step.y>=0 || !level.noCollision(p,p.getBoundingBox().move(next.x,delta.y,next.z)) || !PlayerMobCover.viable(p,this,feet))return Vec3.ZERO;
                if(BattleTrace.enabled(p))BattleTrace.note(p,"牵制腾空接续",circuitEnemy.getId(),dir.toString(),feet.toShortString(),t);
                return dir.scale(speed);
            }
            delta=next;v=new Vec3(step.x*.91F,(step.y-gravity)*.98F,step.z*.91F);
        }
        return Vec3.ZERO;
    }
    private LivingEntity returningFrom;
    private BlockPos rallyPoint;
    private int rallyReview;
    public boolean rallyAfterKite(double pace){
        var p=(PlayerMobServant)mob;var former=p.tactics.formerHunter();
        if(former==null || p.tactics.pursuingBoss()!=null || p.isStaying() || p.isPassenger() || p.isCommanded()
                || p.isLeashed() || p.pearlFlying() || trapped() || escapingFire() || p.isUnderPanicEscape())return false;
        if(returningFrom!=former){
            returningFrom=former;cover.release(former);rallyReview=0;rallyPoint=null;
            if(!isDone())stop();
        }
        // 只认实际追兵，不能把自己仍想攻击的首领作为继续逃跑的理由。
        if(p.nearestThreat(null,PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS)!=null){
            if(rallyPoint!=null && !isDone() && rallyPoint.equals(getPath().getTarget()))stop();
            rallyPoint=null;rallyReview=0;return false;
        }
        if(p.projectileDangerUntil>=p.tickCount || p.tactics.guardingShot()){
            if(!isDone())stop();rallyPoint=null;rallyReview=0;trace("归队让行残弹");return true;
        }
        var anchor=p.tactics.rallyAnchor();
        if(anchor==null || !anchor.isAlive() || anchor.level()!=level)return false;
        Vec3 home=anchor.position();double radius=PlayerMobServant.HAZARD_ESCAPE_MIN_RADIUS;
        double clearance=cn.blockforge.generated.goetysupreme.util.PlayerMobServantGoals.PlayerMobFleeEatGoal.ESCAPE_DISTANCE_SQR;
        if(former.isAlive() && home.distanceToSqr(former.position())<Math.pow(Math.sqrt(clearance)+radius,2)){
            // 队友贴脸时只回到靠近自己的安全后排，不穿过首领去找队友。
            Vec3 out=p.position().subtract(former.position()).multiply(1,0,1).normalize();
            home=former.position().add(out.scale(Math.sqrt(clearance)+radius));
        }
        double dist=home.subtract(p.position()).horizontalDistance();
        if(BattleTrace.enabled(p))BattleTrace.note(p,"恢复归队",former.getId(),anchor.getId(),dist,p.eatingBite,p.getHealth());
        if(dist<=radius && (!former.isAlive() || p.distanceToSqr(former)>=clearance)){
            if(!isDone())stop();rallyPoint=null;trace("已回安全后排");return true;
        }
        boolean continuing=rallyPoint!=null && !isDone() && rallyPoint.equals(getPath().getTarget())
                && !crosses(getPath().getNextEntityPos(p).subtract(p.position())) && Vec3.atBottomCenterOf(rallyPoint).subtract(home).horizontalDistance()<dist
                && (!former.isAlive() || getPath().getNextEntityPos(p).distanceToSqr(former.position())>=clearance);
        if(continuing){setSpeedModifier(pace);return true;}
        if(!isDone())stop();
        if(!p.onGround())return true;
        Vec3 dir=home.subtract(p.position()).multiply(1,0,1).normalize();
        if(former.isAlive() && p.distanceToSqr(former)<clearance)return escapeStep(p,former,pace);
        if(p.tickCount>=rallyReview){
            rallyReview=p.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            var goals=new java.util.LinkedHashSet<BlockPos>();
            for(int turn:new int[]{0,1,-1,2,-2,3,-3}){
                Vec3 at=p.position().add(dir.yRot((float)(turn*Math.PI/8)).scale(Math.min(dist,PlayerMobWandSpellGoal.THREAT_SCAN_RADIUS)));
                BlockPos base=BlockPos.containing(at);if(!level.hasChunkAt(base))continue;
                for(var pos:java.util.List.of(base,base.above(),base.below(),level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,base))){
                    if(Vec3.atBottomCenterOf(pos).subtract(home).horizontalDistance()>=dist || !PlayerMobCover.viable(p,this,pos))continue;
                    if(!former.isAlive() || Vec3.atBottomCenterOf(pos).distanceToSqr(former.position())>=clearance)goals.add(pos);
                }
            }
            Path path=goals.isEmpty()?null:createPath(goals,0);
            if(path!=null && !path.isDone() && path.canReach() && goals.contains(path.getTarget())){
                boolean ok=true;
                for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++){
                    var point=path.getEntityPosAtNode(p,i);
                    if(former.isAlive() && point.distanceToSqr(former.position())<clearance || unsafe(p.getBoundingBox().move(point.subtract(p.position())))
                            || cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,p,point.x,point.y,point.z)){ok=false;break;}
                }
                if(ok && moveTo(path,pace)){rallyPoint=path.getTarget();trace("边恢复边归队");return true;}
            }
        }
        for(int turn:new int[]{0,1,-1,2,-2,3,-3}){
            Vec3 delta=dir.yRot((float)(turn*Math.PI/8)).scale(p.getBbWidth()+p.getDeltaMovement().horizontalDistance());
            Vec3 end=p.position().add(delta);
            if(former.isAlive() && end.distanceToSqr(former.position())<clearance || !p.isWithinRestriction(BlockPos.containing(end)) || !safeStep(delta))continue;
            p.getMoveControl().setWantedPosition(end.x,end.y,end.z,pace);trace("归队短步");return true;
        }
        trace("归队无安全入口");return true;
    }
    private Vec3 escapeHeading=Vec3.ZERO;
    private int retryEscape,routeSince,stanceTick=-1,stepAttempt=-1;
    public boolean stanceControlsMovement(){return stanceTick==mob.tickCount;}
    public boolean followingIntercept(LivingEntity e){
        return mob.getTarget()==e && approachingEdge() && !crosses(getPath().getNextEntityPos(mob).subtract(mob.position()));
    }
    public boolean canIntercept(LivingEntity target){
        if(trapped() || escapingFire() || !needsStance(target))return false;
        Path route=alternativeAttackPath(target);
        return route!=null && route.canReach() && !route.isDone() && !crosses(route.getNextEntityPos(mob).subtract(mob.position()));
    }
    public boolean retainEscape(){
        var p=(PlayerMobServant)mob;LivingEntity hunter=p.tactics.pursuingBoss();
        if(hunter==null || !p.isAlive() || !p.recoveryActive() || p.isStaying() || p.isPassenger() || p.isCommanded()
                || p.pearlFlying() || trapped() || escapingFire() || isDone())return false;
        var path=getPath();Vec3 end=Vec3.atBottomCenterOf(path.getTarget());
        boolean ok=usableEscape(path,hunter) && (end.distanceToSqr(hunter.position())>=p.distanceToSqr(hunter)
                || cover.active(hunter,path.getTarget()));
        if(ok){
            runnerFrom=hunter;escapeHeading=end.subtract(p.position()).multiply(1,0,1).normalize();
            if(BattleTrace.enabled(p))BattleTrace.event(p,"继承撤离",hunter.getId(),path.getTarget().toShortString(),path.getNextNodeIndex());
        }
        return ok;
    }
    private boolean usableEscape(Path route,LivingEntity hunter){
        if(route==null || route.isDone() || !route.canReach())return false;
        var next=route.getNextEntityPos(mob);var end=Vec3.atBottomCenterOf(route.getTarget());
        return level.hasChunkAt(route.getTarget()) && mob.isWithinRestriction(route.getTarget()) && !crosses(next.subtract(mob.position()))
                && level.hasChunkAt(BlockPos.containing(next)) && level.getWorldBorder().isWithinBounds(route.getTarget())
                && !cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,mob,next.x,next.y,next.z)
                && !unsafe(mob.getBoundingBox().move(end.subtract(mob.position()))) && !cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousBlockLanding(level,mob,end.x,end.y,end.z)
                && (next.distanceToSqr(hunter.position())>=Math.pow(Math.max(0,mob.distanceTo(hunter)-mob.getBbWidth()),2) || cover.active(hunter,route.getTarget()));
    }
    public boolean escapePursuit(LivingEntity hunter,double pace){
        var p=(PlayerMobServant)mob;
        if(hunter==null || !hunter.isAlive() || hunter!=p.tactics.pursuingBoss() || !p.recoveryActive() || p.isStaying() || p.isPassenger()
                || p.isCommanded() || p.pearlFlying() || trapped() || escapingFire())return false;
        if(runnerFrom!=hunter){runnerFrom=hunter;retryEscape=0;escapeHeading=Vec3.ZERO;}
        Vec3 away=p.position().subtract(hunter.position()).multiply(1,0,1).normalize();
        if(away.lengthSqr()==0)return false;
        if(seekCover(hunter,away,pace,true))return true;
        if(!isDone() && usableEscape(getPath(),hunter) && (cover.active(hunter,getPath().getTarget())
                || Vec3.atBottomCenterOf(getPath().getTarget()).distanceToSqr(hunter.position())>=p.distanceToSqr(hunter))){
            setSpeedModifier(pace);escapeHeading=getPath().getNextEntityPos(p).subtract(p.position()).multiply(1,0,1).normalize();return true;
        }
        if(!isDone())stop();
        // 不在腾空时把临时不可寻路当成原目标失效；落地后再搜，搜不到也持续按安全短步脱离。
        if(!p.onGround()){
            if(escapeHeading.lengthSqr()>0){
                Vec3 aim=p.position().add(escapeHeading.scale(p.getBbWidth()+p.getDeltaMovement().horizontalDistance()));
                if(!crosses(aim.subtract(p.position())) && p.isWithinRestriction(BlockPos.containing(aim)))p.getMoveControl().setWantedPosition(aim.x,p.getY(),aim.z,pace);
            }
            return true;
        }
        int side=escapeHeading.lengthSqr()==0?((p.getId()&1)==0?1:-1):away.cross(escapeHeading).y>=0?1:-1;
        if(p.tickCount>=retryEscape){
            retryEscape=p.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            var goals=new java.util.LinkedHashSet<BlockPos>();
            for(int turn:new int[]{2,3,1,-2,-3,-1,0}){
                Vec3 delta=away.yRot((float)(side*turn*Math.PI/8)).scale(PlayerMobServant.HAZARD_ESCAPE_MIN_RADIUS);
                BlockPos base=BlockPos.containing(p.position().add(delta));
                for(int dy:new int[]{0,1,-1}){
                    var pos=base.offset(0,dy,0);
                    if(PlayerMobCover.viable(p,this,pos) && Vec3.atBottomCenterOf(pos).distanceToSqr(hunter.position())>p.distanceToSqr(hunter)){goals.add(pos);break;}
                }
            }
            Path candidate=goals.isEmpty()?null:createPath(goals,0);
            if(usableEscape(candidate,hunter) && goals.contains(candidate.getTarget()) && moveTo(candidate,pace)){
                escapeHeading=candidate.getNextEntityPos(p).subtract(p.position()).multiply(1,0,1).normalize();trace("接续追杀撤离");return true;
            }
        }
        escapeStep(p,hunter,pace);
        return true;
    }
    boolean escapeStep(PlayerMobServant p,LivingEntity hunter,double pace){
        if(hunter==null || stepAttempt==p.tickCount || !p.onGround() || p.isStaying() || p.pearlFlying() || p.isPassenger() || p.isCommanded() || trapped() || escapingFire())return false;
        stepAttempt=p.tickCount;
        Vec3 away=p.position().subtract(hunter.position()).multiply(1,0,1).normalize();
        if(away.lengthSqr()==0)return false;
        int side=escapeHeading.lengthSqr()==0?((p.getId()&1)==0?1:-1):away.cross(escapeHeading).y>=0?1:-1;
        for(int turn:new int[]{2,3,1,4,0,-2,-3,-1,-4}){
            Vec3 dir=away.yRot((float)(side*turn*Math.PI/8));Vec3 step=dir.scale(p.getBbWidth()+p.getDeltaMovement().horizontalDistance());
            Vec3 end=p.position().add(step);
            if(!p.isWithinRestriction(BlockPos.containing(end)) || !safeStep(step))continue;
            p.getMoveControl().setWantedPosition(end.x,end.y,end.z,pace);escapeHeading=dir;trace("追杀撤离短步");return true;
        }
        // 平地短步被台阶阻住时交回原生寻路；不拿直线移动强行越过地形或危险区。
        if(p.projectileDangerUntil<p.tickCount && p.tickCount>=detourReview){
            detourReview=p.tickCount+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;
            var exits=new java.util.LinkedHashSet<BlockPos>();
            for(var face:net.minecraft.core.Direction.Plane.HORIZONTAL){
                var base=p.blockPosition().relative(face);
                for(var pos:java.util.List.of(base.above(),base,base.below())){
                    var at=Vec3.atBottomCenterOf(pos);
                    if(at.subtract(p.position()).multiply(1,0,1).dot(away)<0 || crosses(at.subtract(p.position())) || !PlayerMobCover.viable(p,this,pos))continue;
                    exits.add(pos);break;
                }
            }
            Path path=exits.isEmpty()?null:createPath(exits,0);
            if(usableEscape(path,hunter) && exits.contains(path.getTarget()) && moveTo(path,pace)){trace("撤离地形绕步");return true;}
        }
        trace("无安全撤离短步");return false;
    }
    private int detourReview;
    public boolean seekCover(LivingEntity threat,Vec3 dir,double pace,boolean recovery){
        return !level.isClientSide && cover.use((PlayerMobServant)mob,this,threat,dir,pace,recovery);
    }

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
        boolean handled=mob.distanceToSqr(target) <= WATCH_RANGE_SQR && stance.position((PlayerMobServant)mob, target, zones, speed);
        if(handled && !stance.approachingEdge())stanceTick=mob.tickCount;
        return handled;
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

    @Override public void stop(){if(!isDone() && BattleTrace.enabled(mob))BattleTrace.event(mob,"停止导航",BattleTrace.caller(),getPath().getTarget().toShortString(),getPath().getNextNodeIndex(),mob.tickCount-routeSince);super.stop();}
    @Override public boolean moveTo(Path next,double pace){
        Path old=getPath();boolean active=!isDone();
        boolean ok=super.moveTo(next,pace);
        if(ok && (!active || getPath()!=old)){
            routeSince=mob.tickCount;
            if(BattleTrace.enabled(mob))BattleTrace.event(mob,"导航接续",active?old.getTarget().toShortString():"无",getPath().getTarget().toShortString(),BattleTrace.caller());
        }
        return ok;
    }
    @Override public void tick() {
        refresh();
        if(returningFrom!=null && ((PlayerMobServant)mob).tactics.formerHunter()!=returningFrom){
            if(rallyPoint!=null && !isDone() && rallyPoint.equals(getPath().getTarget()))stop();
            returningFrom=null;rallyPoint=null;
        }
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
        Path before=isDone()?null:getPath();super.tick();
        if(circuitEnemy!=null && ((PlayerMobServant)mob).tactics.pursuingBoss()!=circuitEnemy){circuitEnemy=null;circuitHeading=Vec3.ZERO;}
        if(before!=null && isDone()){
            retryEscape=0;
            if(BattleTrace.enabled(mob))BattleTrace.event(mob,"导航结束",before.getTarget().toShortString(),before.getNextNodeIndex(),before.getNodeCount(),mob.tickCount-routeSince);
        }
        if(runnerFrom!=null && ((PlayerMobServant)mob).tactics.pursuingBoss()!=runnerFrom){runnerFrom=null;escapeHeading=Vec3.ZERO;}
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
