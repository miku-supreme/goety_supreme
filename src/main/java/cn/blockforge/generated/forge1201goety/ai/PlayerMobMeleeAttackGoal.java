package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;

public class PlayerMobMeleeAttackGoal extends Goal {

    public static final int CAN_USE_CHECK_INTERVAL = 20;

    private static final float SPACING_BACKSTEP = -0.6F;

    private static final double CLOSE_CHASE_SQR = 16.0D;

    private static final double CHASE_DETOUR_STEP = 4.0D;

    public final PathfinderMob mob;
    private final double speedModifier;
    private final boolean followingTargetEvenIfNotSeen;
    private Path path;
    private double pathedTargetX;
    private double pathedTargetY;
    private double pathedTargetZ;
    private int ticksUntilNextPathRecalculation;
    // Mob 构造期间已经注册目标，子类字段此时还没初始化，实际出手时再取。
    protected final MeleeTiming timing(){return ((PlayerMobServant)mob).meleeTiming;}
    private long lastCanUseCheck;
    private LivingEntity lastCandidate;
    private Vec3 rejectedAt;
    private int retrySide;
    private int alternativeAt;

    public PlayerMobMeleeAttackGoal(PathfinderMob mob, double speedModifier,
            boolean followingTargetEvenIfNotSeen) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        long now = this.mob.level().getGameTime();
        LivingEntity target = this.mob.getTarget();
        if(target==null || !target.isAlive())return false;
        if (target==lastCandidate && now - this.lastCanUseCheck < CAN_USE_CHECK_INTERVAL) {
            if(gapDistanceSqr(mob,target)<=getAttackReachSqr(target) && visible(mob,target)){path=null;return true;}
            return false;
        }
        if(target!=lastCandidate)alternativeAt=0;
        lastCandidate=target;
        this.lastCanUseCheck = now;
        this.path = this.mob.getNavigation().createPath(target, 0);
        if(path==null && mob.getNavigation() instanceof PlayerMobHazards nav && !nav.trapped()){
            path=nav.alternativeAttackPath(target);alternativeAt=mob.tickCount+CAN_USE_CHECK_INTERVAL;
        }
        if (this.path != null) {
            return true;
        }
        return this.getAttackReachSqr(target) >= gapDistanceSqr(this.mob, target)
                || mob.getNavigation() instanceof PlayerMobHazards hazards && hazards.needsStance(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!this.followingTargetEvenIfNotSeen) {
            return !this.mob.getNavigation().isDone();
        }
        if (!this.mob.isWithinRestriction(target.blockPosition())) {
            return false;
        }
        return !(target instanceof Player player) || !player.isSpectator() && !player.isCreative();
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.path, this.speedModifier);
        this.mob.setAggressive(true);
        this.ticksUntilNextPathRecalculation = 0;
    }

    @Override
    public void stop() {
        accepted();
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
        this.lastCanUseCheck = this.mob.level().getGameTime() - CAN_USE_CHECK_INTERVAL;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        if(lastCandidate!=target){
            accepted();lastCandidate=target;alternativeAt=0;ticksUntilNextPathRecalculation=0;
            // 不让上一个首领路径的终点和冷却阻塞新选中的拦截目标。
            pathedTargetX=pathedTargetY=pathedTargetZ=0;
            if(mob.getNavigation() instanceof PlayerMobHazards nav && !nav.isDone() && !nav.trapped() && !nav.escapingFire())nav.stop();
        }
        Entity part=nearest(mob,target);
        if(part==target && target.getBbWidth()<=mob.getBbWidth())mob.getLookControl().setLookAt(target,30,30);
        else aim(mob,part);
        double distance = gapDistanceSqr(this.mob, target);
        var p=(PlayerMobServant)mob;
        if(!p.skills.active() && !p.tactics.guardingShot() && (distance<=getAttackReachSqr(target) || p.meleeTiming.waiting() || p.isCrouchGuarding()))p.faceCombat(part);
        boolean adjust=rejectedAt!=null && rejectedAt.distanceToSqr(mob.position())<mob.getBbWidth()*mob.getBbWidth();
        if(!adjust)rejectedAt=null;
        p.repositionGuard=adjust;
        this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
        boolean guarded = mob.getNavigation() instanceof PlayerMobHazards hazards && hazards.positionForAttack(target, speedModifier);
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"近战",distance,getAttackReachSqr(target),guarded,adjust,ticksUntilNextPathRecalculation,part.getId());
        if(adjust && mob.onGround() && !p.isStaying() && mob.getNavigation() instanceof PlayerMobHazards nav
                && !nav.trapped() && !nav.escapingFire()){
            Vec3 toward=part.getBoundingBox().getCenter().subtract(mob.position()).multiply(1,0,1).normalize();
            Vec3 side=new Vec3(-toward.z,0,toward.x).scale((retrySide&1)==0?1:-1);
            for(Vec3 dir:new Vec3[]{distance>0?toward:side,side,side.reverse()}){
                Vec3 step=dir.scale(mob.getBbWidth());Vec3 end=mob.position().add(step);
                if(dir.lengthSqr()==0 || !mob.isWithinRestriction(net.minecraft.core.BlockPos.containing(end)) || !nav.safeStep(step))continue;
                nav.stop();mob.getMoveControl().setWantedPosition(end.x,end.y,end.z,speedModifier);break;
            }
        }else if (!guarded && !tickSpacingHold(target, distance)) {
            tickChase(target, distance);
        }
        if (visible(mob,target))this.checkAndPerformAttack(target, distance);
        else if(distance<=getAttackReachSqr(target))reposition();
    }

    protected void reposition(){
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"重选攻击位",true);if(rejectedAt==null){rejectedAt=mob.position();retrySide++;}}
    protected void accepted(){rejectedAt=null;((PlayerMobServant)mob).repositionGuard=false;}

    private void tickChase(LivingEntity target, double distanceSqr) {
        boolean canSee = this.mob.getSensing().hasLineOfSight(target);
        if(mob.getNavigation() instanceof PlayerMobHazards nav && nav.isDone() && mob.onGround()
                && (!canSee || distanceSqr>getAttackReachSqr(target)) && !nav.trapped() && !nav.escapingFire()){
            if(mob.tickCount>=alternativeAt && (nav.getPath()==null || !nav.getPath().canReach() || !canSee)){
                alternativeAt=mob.tickCount+CAN_USE_CHECK_INTERVAL;
                Path alternative=nav.alternativeAttackPath(target);
                if(BattleTrace.enabled(mob))BattleTrace.event(mob,"替代路径",target.getId(),alternative==null?"无可达点":alternative.getTarget().toShortString());
                if(alternative!=null && nav.moveTo(alternative,speedModifier)){
                    ticksUntilNextPathRecalculation=CAN_USE_CHECK_INTERVAL;return;
                }
            }
        }
        if (!this.followingTargetEvenIfNotSeen && !canSee) {
            return;
        }
        // 新导航已经检查整段路径；旧的左右推力会把安全站位重新推回雷区。
        Vec3 detour = mob.getNavigation() instanceof PlayerMobHazards ? null
                : ServantMineAvoidance.chaseWaypoint(this.mob, target.position(), CHASE_DETOUR_STEP);
        if (canSee && mob instanceof PlayerMobServant p && p.tactics.spread() && distanceSqr > getAttackReachSqr(target)
                && mob.getNavigation() instanceof PlayerMobHazards nav && !nav.needsStance(target)) {
            double angle=p.tactics.flank();
            double radius=Math.sqrt(getAttackReachSqr(target))+target.getBbWidth()/2;
            if(target instanceof net.minecraft.world.entity.Mob boss && boss.getTarget()!=null && boss.getTarget()!=p
                    && cn.blockforge.generated.goetysupreme.entity.PlayerMobBattlefield.heavy(target)){
                Vec3 front=boss.getTarget().position().subtract(target.position());
                angle=Math.atan2(front.z,front.x)+((p.getId()&1)==0?Math.PI/2:-Math.PI/2);
            }
            Vec3 point=target.position().add(radius*Math.cos(angle),0,radius*Math.sin(angle));
            if (p.distanceToSqr(point)<p.distanceToSqr(target) && !nav.crosses(point.subtract(p.position()))
                    && !cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper.isDangerousLanding(p.level(),p,point.x,point.y,point.z)) detour=point;
        }
        if (this.ticksUntilNextPathRecalculation <= 0
                && (mob.getNavigation().isDone() || this.pathedTargetX == 0.0D && this.pathedTargetY == 0.0D && this.pathedTargetZ == 0.0D
                        || target.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0D
                        || this.mob.getRandom().nextFloat() < 0.05F)) {
            this.pathedTargetX = target.getX();
            this.pathedTargetY = target.getY();
            this.pathedTargetZ = target.getZ();
            this.ticksUntilNextPathRecalculation = 4 + this.mob.getRandom().nextInt(7);
            if (distanceSqr > 1024.0D) {
                this.ticksUntilNextPathRecalculation += 10;
            } else if (distanceSqr > 256.0D) {
                this.ticksUntilNextPathRecalculation += 5;
            }
            boolean pathed = detour != null
                    ? this.mob.getNavigation().moveTo(detour.x, detour.y, detour.z, this.speedModifier)
                    : this.mob.getNavigation().moveTo(target, this.speedModifier);
            if (!pathed) {
                if (isAirborne()) {
                    this.ticksUntilNextPathRecalculation = 0;
                    this.pathedTargetX = 0.0D;
                    this.pathedTargetY = 0.0D;
                    this.pathedTargetZ = 0.0D;
                } else {
                    this.ticksUntilNextPathRecalculation += 15;
                }
            }
            this.ticksUntilNextPathRecalculation = this.adjustedTickDelay(this.ticksUntilNextPathRecalculation);
        }
        if (this.mob.getNavigation().isDone() && canSee) {
            if (detour != null) {
                this.mob.getMoveControl().setWantedPosition(detour.x, detour.y, detour.z,
                        this.speedModifier);
            } else if (distanceSqr <= CLOSE_CHASE_SQR) {
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(),
                        this.speedModifier);
            }
        }
    }

    private boolean isAirborne() {
        return !this.mob.onGround() && !this.mob.isInWater() && !this.mob.isPassenger();
    }

    private boolean tickSpacingHold(LivingEntity target, double distanceSqr) {
        double bandMax = spacingBandMax(target);
        if (bandMax <= 0.0D || distanceSqr > bandMax * bandMax) {
            return false;
        }
        if (!this.mob.getSensing().hasLineOfSight(target)) {
            return false;
        }
        this.mob.getNavigation().stop();
        this.ticksUntilNextPathRecalculation = 0;
        this.pathedTargetX = 0.0D;
        this.pathedTargetY = 0.0D;
        this.pathedTargetZ = 0.0D;
        double bandMin = spacingBandMin(bandMax);
        if (distanceSqr < bandMin * bandMin) {
            this.mob.getMoveControl().strafe(SPACING_BACKSTEP, 0.0F);
        } else {
            this.mob.getMoveControl().strafe(0.0F, 0.0F);
        }
        return true;
    }

    private double spacingBandMax(LivingEntity target) {
        double reach = Math.sqrt(Math.max(0.0D, this.getAttackReachSqr(target)));
        double max = PlayerMobServantConfig.MELEE_KEEP_DISTANCE_MAX.get();
        return Math.max(0.0D, Math.min(max, reach));
    }

    private double spacingBandMin(double bandMax) {
        double min = PlayerMobServantConfig.MELEE_KEEP_DISTANCE_MIN.get();
        return Math.max(0.0D, Math.min(min, bandMax));
    }

    public void checkAndPerformAttack(LivingEntity target, double distanceSqr) {
        double reachSqr = this.getAttackReachSqr(target);
        if (distanceSqr <= reachSqr && this.isTimeToAttack()) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(target);
        }
    }

    public void resetAttackCooldown() {
        timing().swing(mob.level().getGameTime(),timing().waiting() && !mob.onGround() && mob.fallDistance>0);
    }

    public boolean isTimeToAttack() {
        return (!timing().waiting() || mob.onGround() || mob.fallDistance>0) && getTicksUntilNextAttack()==0;
    }

    public int getTicksUntilNextAttack() {
        var target=mob.getTarget();
        return Math.max(timing().remaining(mob.level().getGameTime(),getAttackInterval()),
                target==null?0:mob instanceof PlayerMobServant p ? cn.blockforge.generated.goetysupreme.entity.PlayerMobAttackValue.meleeWait(p,target)
                        :MeleeTiming.protection(target.invulnerableTime));
    }

    public int getAttackInterval() {
        return MeleeTiming.interval(mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED));
    }

    public double getAttackReachSqr(LivingEntity target) {
        if (this.mob instanceof PlayerMobServant servant) {
            return servant.meleeAttackReachSqr();
        }
        double reach = Math.max(0.5D, PlayerMobServantConfig.MELEE_ATTACK_RANGE.get());
        return reach * reach;
    }

    public static double gapDistanceSqr(Entity attacker, Entity target) {
        return gapDistanceSqr(attacker.getBoundingBox(),nearestBox(attacker,target));
    }
    public static AABB nearestBox(Entity attacker,Entity target){return nearest(attacker,target).getBoundingBox();}
    public static Vec3 contact(Vec3 eye,AABB box){
        return new Vec3(Math.max(box.minX,Math.min(eye.x,box.maxX)),Math.max(box.minY,Math.min(eye.y,box.maxY)),Math.max(box.minZ,Math.min(eye.z,box.maxZ)));
    }
    private static boolean clear(Entity attacker,Entity part){
        Vec3 eye=attacker.getEyePosition(),end=contact(eye,part.getBoundingBox());
        return attacker.level().clip(new net.minecraft.world.level.ClipContext(eye,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,attacker)).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }
    public static Entity nearest(Entity attacker,Entity target){
        if(!(attacker instanceof PlayerMobServant) || !target.isMultipartEntity())return target;
        var parts=target.getParts();if(parts==null)return target;
        Entity result=target;
        double best=gapDistanceSqr(attacker.getBoundingBox(),target.getBoundingBox());
        for(var part:parts){
            if(part==null || part.getParent()!=target || part.isRemoved() || !part.isPickable() || part.level()!=attacker.level())continue;
            double d=gapDistanceSqr(attacker.getBoundingBox(),part.getBoundingBox());
            if(d<best && clear(attacker,part)){best=d;result=part;}
        }
        return result;
    }
    public static boolean visible(PathfinderMob attacker,LivingEntity target){
        if(attacker.getSensing().hasLineOfSight(target))return true;
        if(!(attacker instanceof PlayerMobServant p) || !target.isMultipartEntity() && target.getBbWidth()<=attacker.getBbWidth())return false;
        Entity hit=nearest(attacker,target);
        return gapDistanceSqr(attacker.getBoundingBox(),hit.getBoundingBox())<=p.meleeAttackReachSqr() && clear(attacker,hit);
    }
    public static void aim(PathfinderMob mob,Entity part){
        Vec3 eye=mob.getEyePosition(),point=contact(eye,part.getBoundingBox());
        if(point.distanceToSqr(eye)<1.0E-6)point=part.getBoundingBox().getCenter();
        mob.getLookControl().setLookAt(point.x,point.y,point.z,30,30);
    }

    public static double gapDistanceSqr(AABB own, AABB other) {
        double dx = Math.max(Math.max(own.minX - other.maxX, other.minX - own.maxX), 0.0D);
        double dy = Math.max(Math.max(own.minY - other.maxY, other.minY - own.maxY), 0.0D);
        double dz = Math.max(Math.max(own.minZ - other.maxZ, other.minZ - own.maxZ), 0.0D);
        return dx * dx + dy * dy + dz * dz;
    }
}
