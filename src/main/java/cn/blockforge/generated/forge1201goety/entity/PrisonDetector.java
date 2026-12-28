package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.common.entities.ai.FloatAroundGoal;
import com.Polarice3.Goety.common.entities.neutral.SummonedFlying;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;

/** 每只探测器只向自己的监狱傀儡报告。服务器只在发射刻结算一次射线伤害。 */
public final class PrisonDetector extends SummonedFlying {
    public static final int RANGE=32, AIM=20, INTERVAL=20;
    private static final EntityDataAccessor<Boolean> PINK=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LOCK=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SHOT=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> FACE=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> RAY=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> OFFSET=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<net.minecraft.core.BlockPos> BASE=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.BLOCK_POS);
    private UUID parent;
    private int aimTicks, rest;
    private boolean notified;

    public PrisonDetector(EntityType<? extends PrisonDetector> type, Level level) {
        super(type,level);
        setNoGravity(true);
        moveControl=new DetectorFlight(this);
        noCulling=true;
    }
    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,12).add(Attributes.ARMOR,2)
                .add(Attributes.ATTACK_DAMAGE,4).add(Attributes.FOLLOW_RANGE,RANGE);
    }
    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PINK,false);entityData.define(LOCK,-1);entityData.define(SHOT,-1L);
        entityData.define(RAY,new Vector3f());entityData.define(OFFSET,new Vector3f());
        entityData.define(BASE,net.minecraft.core.BlockPos.ZERO);
        entityData.define(FACE,-1);
    }
    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(5,new FloatAroundGoal<>(this,8F,4,0.25));
    }
    @Override public void followGoal() {} // 与迷你恶魂相同，由 FloatAroundGoal 跟随，不走地面寻路。
    @Override public void targetSelectGoal() {
        // 飞行单位不能沿用普通地面生物的狭窄纵向索敌范围。
        targetSelector.addGoal(1,new com.Polarice3.Goety.common.entities.ai.SummonTargetGoal(this) {
            @Override protected AABB getTargetSearchArea(double range) {
                return PrisonDetector.this.getBoundingBox().inflate(range);
            }
        });
    }
    @Override protected float getStandingEyeHeight(Pose pose, EntityDimensions size) { return 6F/16F; }
    public boolean pink(){return entityData.get(PINK);}
    public int lock(){return entityData.get(LOCK);}
    public long shot(){return entityData.get(SHOT);}
    public Vec3 ray(){return new Vec3(entityData.get(RAY));}
    public Vec3 impactNormal(){
        int face=entityData.get(FACE);
        return face<0?null:Vec3.atLowerCornerOf(net.minecraft.core.Direction.from3DDataValue(face).getNormal());
    }
    public Vec3 shotOrigin(){return Vec3.atLowerCornerOf(entityData.get(BASE)).add(new Vec3(entityData.get(OFFSET)));}

    static PrisonDetector spawn(ServerLevel world, PrisonGolem golem) {
        var d=ModEntityTypes.PRISON_DETECTOR.get().create(world);
        if(d==null)return null;
        for(int i=0;i<16;i++) {
            double angle=golem.getRandom().nextDouble()*Math.PI*2;
            double r=golem.getBbWidth()+d.getBbWidth();
            Vec3 point=golem.getEyePosition().add(Math.cos(angle)*r,0,Math.sin(angle)*r);
            d.moveTo(point.x,point.y,point.z,golem.getYRot(),0);
            if(!world.hasChunkAt(d.blockPosition()) || !world.noCollision(d) || !golem.hasLineOfSight(d))continue;
            d.parent=golem.getUUID();d.setTrueOwner(golem);d.setPersistenceRequired();
            d.finalizeSpawn(world,world.getCurrentDifficultyAt(d.blockPosition()),MobSpawnType.MOB_SUMMONED,null,null);
            d.entityData.set(PINK,golem.isPink());d.setFollowing();
            if (d.valid(golem,golem.getTarget())) d.setTarget(golem.getTarget());
            return world.addFreshEntity(d)?d:null;
        }
        return null;
    }
    private boolean valid(PrisonGolem golem, LivingEntity victim) {
        return victim!=null && victim!=this && victim!=golem && victim!=golem.getTrueOwner() && victim.isAlive()
                && !victim.isSpectator() && !isAlliedTo(victim) && !golem.isAlliedTo(victim)
                && !MobUtil.areAllies(golem,victim) && canAttack(victim) && golem.canAttack(victim);
    }
    public BlockHitResult trace(Vec3 start,Vec3 center) {
        Vec3 end=start.add(center.subtract(start).normalize().scale(RANGE));
        return level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
    }
    private void unlock(){aimTicks=0;if(lock()!=-1)entityData.set(LOCK,-1);}
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive())return;
        if (rest>0)--rest;
        PrisonGolem golem=parent!=null && server.getEntity(parent) instanceof PrisonGolem owner?owner:null;
        if (golem==null) {
            unlock();if(getTarget()!=null)setTarget(null);
            if(parent!=null && DetectorLinks.get(server).take(getUUID()).contains(parent))retire();
            return;
        }
        if (!golem.isAlive() || !golem.hasDetector(getUUID())) {retire();return;}
        LivingEntity target=getTarget();
        if(!valid(golem,target) || distanceToSqr(target)>RANGE*RANGE) {
            target=golem.getTarget();
            if(!valid(golem,target) || distanceToSqr(target)>RANGE*RANGE)target=null;
            if(getTarget()!=target)setTarget(target);
        }
        if(target==null || !hasLineOfSight(target)){unlock();return;}
        if(golem.getTarget()==null || !golem.getTarget().isAlive())golem.setTarget(target);
        lookAt(EntityAnchorArgument.Anchor.EYES,target.getBoundingBox().getCenter());
        setYBodyRot(getYRot());setYHeadRot(getYRot());
        if(rest>0)return;
        if(lock()!=target.getId()){entityData.set(LOCK,target.getId());aimTicks=0;return;}
        if(++aimTicks<AIM)return;
        Vec3 eye=getEyePosition();
        BlockHitResult impact=trace(eye,target.getBoundingBox().getCenter());
        Vec3 end=impact.getLocation();
        entityData.set(FACE,impact.getType()==HitResult.Type.BLOCK?impact.getDirection().get3DDataValue():-1);
        entityData.set(BASE,blockPosition());
        entityData.set(OFFSET,eye.subtract(Vec3.atLowerCornerOf(blockPosition())).toVector3f());
        entityData.set(RAY,end.subtract(eye).toVector3f());
        entityData.set(SHOT,server.getGameTime());
        unlock();rest=INTERVAL;
        for(LivingEntity hit:server.getEntitiesOfClass(LivingEntity.class,new AABB(eye,end))) {
            if(!valid(golem,hit))continue;
            if(hit!=target && hit!=golem.getTarget() && !MobUtil.isOwnedTargetable(this,hit))continue;
            AABB box=hit.getBoundingBox();
            if(box.contains(eye) || box.clip(eye,end).isPresent())hit.hurt(damageSources().mobAttack(this),4F);
        }
    }
    void retire(){notified=true;discard();}
    @Override public void remove(RemovalReason reason){
        if(!notified && reason.shouldDestroy() && parent!=null && level() instanceof ServerLevel server){
            notified=true;
            if(server.getEntity(parent) instanceof PrisonGolem owner)owner.forgetDetector(getUUID());
            else DetectorLinks.get(server).notify(parent,getUUID());
        }
        super.remove(reason);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);
        if(parent!=null)tag.putUUID("DetectorGolem",parent);
        tag.putBoolean("DetectorPink",pink());tag.putInt("LaserRest",rest);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        if(tag.hasUUID("DetectorGolem"))parent=tag.getUUID("DetectorGolem");
        entityData.set(PINK,tag.getBoolean("DetectorPink"));rest=tag.getInt("LaserRest");
    }
    private static final class DetectorFlight extends MoveControl {
        DetectorFlight(PrisonDetector detector){super(detector);}
        @Override public void tick(){
            if(operation!=Operation.MOVE_TO)return;
            Vec3 delta=new Vec3(wantedX,wantedY,wantedZ).subtract(mob.position());
            if(delta.length()<mob.getBoundingBox().getSize() || mob.horizontalCollision || mob.verticalCollision){
                operation=Operation.WAIT;mob.setDeltaMovement(mob.getDeltaMovement().scale(0.5));return;
            }
            // 恼鬼闲游 0.25、追击 1.0；保留实体碰撞，不开启穿墙。
            double speed=mob.getTarget()==null?speedModifier:1.0;
            mob.setDeltaMovement(mob.getDeltaMovement().add(delta.normalize().scale(speed*0.05)));
            if(mob.getTarget()==null){
                Vec3 motion=mob.getDeltaMovement();
                mob.setYRot((float)Math.toDegrees(Math.atan2(-motion.x,motion.z)));
                mob.setYBodyRot(mob.getYRot());mob.setYHeadRot(mob.getYRot());
            }
        }
    }
}
