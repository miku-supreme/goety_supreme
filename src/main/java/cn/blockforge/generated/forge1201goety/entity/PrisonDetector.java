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
    public static final int RANGE=40, AIM=20, INTERVAL=20;
    private static final EntityDataAccessor<Boolean> PINK=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LOCK=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SHOT=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> FACE=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> RAY=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> OFFSET=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<net.minecraft.core.BlockPos> BASE=SynchedEntityData.defineId(PrisonDetector.class,EntityDataSerializers.BLOCK_POS);
    private UUID parent;
    private boolean built;
    public boolean built(){return built;}
    public void markBuilt(){built=true;setPlaySummonParticles(false);}
    @Override public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand hand){
        var stack=player.getItemInHand(hand);
        boolean ingot=stack.is(net.minecraft.world.item.Items.IRON_INGOT);
        if(isAlive() && (ingot||stack.is(net.minecraft.world.item.Items.IRON_NUGGET))
                && (player.getUUID().equals(getOwnerId()) || getTrueOwner() instanceof PrisonGolem golem && player.getUUID().equals(golem.getOwnerId()))){
            if(getHealth()>=getMaxHealth())return net.minecraft.world.InteractionResult.PASS;
            if(!level().isClientSide){
                float before=getHealth();heal(ingot?getMaxHealth():2F);
                if(getHealth()>before){
                    if(!player.getAbilities().instabuild)stack.shrink(1);
                    playSound(net.minecraft.sounds.SoundEvents.IRON_GOLEM_REPAIR,1F,1F);
                }
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player,hand);
    }
    public boolean independent(){return parent==null;}
    private LivingEntity watched;
    private void watch(LivingEntity next){
        if(next==watched)return;
        if(watched instanceof cn.blockforge.generated.goetysupreme.api.DetectorOutline old)old.goetySupreme$watch(false);
        watched=next;
        if(next instanceof cn.blockforge.generated.goetysupreme.api.DetectorOutline current)current.goetySupreme$watch(true);
    }
    @Override public void onRemovedFromWorld(){watch(null);super.onRemovedFromWorld();}
    private int aimTicks, rest;
    private boolean notified;
    // 只在客户端累加。每个实体独立保留相位，状态变化只影响角速度。
    private float ringAngle, ringSpeed=0.10F, ringStep;
    public float ringRotation(float partial) { return ringAngle+partial*ringStep; }
    private void advanceRing() {
        long elapsed=level().getGameTime()-shot();
        float wanted=shot()>=0 && elapsed>=0 && elapsed<15 ? 0.30F : lock()>=0 ? 0.20F : 0.10F;
        ringAngle=(ringAngle+ringStep)%(float)(Math.PI*2);
        ringSpeed=net.minecraft.util.Mth.approach(ringSpeed,wanted,0.10F/5F);
        ringStep=ringSpeed;
    }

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
        net.minecraft.world.entity.ai.goal.Goal cruise=new FloatAroundGoal<>(this,8F,4,0.25);
        goalSelector.addGoal(5,new net.minecraft.world.entity.ai.goal.Goal() {
            { setFlags(cruise.getFlags()); }
            @Override public boolean canUse() {
                return PrisonDetector.this.getTarget()==null && cruise.canUse();
            }
            @Override public boolean canContinueToUse(){return cruise.canContinueToUse();}
            @Override public void start(){cruise.start();}
        });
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
    // 两种机体发光纹理的亮色、深色，服务端出场粒子与客户端光束共用。
    public int energyColor(){return pink()?0xFF0DF6:0xFF0006;}
    public int rimColor(){return pink()?0xAD05A7:0xCC0106;}
    public int lock(){return entityData.get(LOCK);}
    public long shot(){return entityData.get(SHOT);}
    public Vec3 ray(){return new Vec3(entityData.get(RAY));}
    public Vec3 impactNormal(){
        int face=entityData.get(FACE);
        return face<0?null:Vec3.atLowerCornerOf(net.minecraft.core.Direction.from3DDataValue(face).getNormal());
    }
    public Vec3 shotOrigin(){return Vec3.atLowerCornerOf(entityData.get(BASE)).add(new Vec3(entityData.get(OFFSET)));}

    static Vec3 prepare(ServerLevel world, PrisonGolem golem) {
        var d=ModEntityTypes.PRISON_DETECTOR.get().create(world);
        if(d==null)return null;
        for(int i=0;i<16;i++) {
            double angle=golem.getRandom().nextDouble()*Math.PI*2;
            double r=golem.getBbWidth()+d.getBbWidth();
            Vec3 point=golem.getEyePosition().add(Math.cos(angle)*r,0,Math.sin(angle)*r);
            d.moveTo(point.x,point.y,point.z,golem.getYRot(),0);
            if(!world.hasChunkAt(d.blockPosition()) || !world.noCollision(d) || !golem.hasLineOfSight(d))continue;
            if(!golem.overlapsCircle(point,d.getBbWidth()))return point;
        }
        return null;
    }
    static PrisonDetector spawn(ServerLevel world, PrisonGolem golem,Vec3 point) {
            var d=ModEntityTypes.PRISON_DETECTOR.get().create(world);
            if(d==null)return null;
            d.moveTo(point.x,point.y,point.z,golem.getYRot(),0);
            if(!world.hasChunkAt(d.blockPosition()) || !world.noCollision(d) || !golem.hasLineOfSight(d))return null;
            d.parent=golem.getUUID();d.setTrueOwner(golem);d.setPersistenceRequired();
            d.entityData.set(PINK,golem.isPink());
            d.setPlaySummonParticles(false);
            d.finalizeSpawn(world,world.getCurrentDifficultyAt(d.blockPosition()),MobSpawnType.MOB_SUMMONED,null,null);
            d.setFollowing();
            if (d.valid(golem,golem.getTarget())) d.setTarget(golem.getTarget());
            if(!world.addFreshEntity(d))return null;
            com.Polarice3.Goety.utils.ServerParticleUtil.sendGodRay(world,point.x,point.y,point.z,
                    new com.Polarice3.Goety.utils.ColorUtil(d.energyColor()));
            // 复用 Goety 召唤粒子的数量区间与散布范围，整批只发送一次。
            var dust=new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(d.energyColor()).toVector3f(),1F);
            double spread=d.getBbWidth()*1.5D;
            world.sendParticles(dust,d.getX(),d.getY(0.5),d.getZ(),10+world.getRandom().nextInt(10),
                     spread,d.getBbHeight()*0.5,spread,0);
            return d;
    }
    @Override public net.minecraft.sounds.SoundEvent getDeathSound(){return cn.blockforge.generated.goetysupreme.GeneratedMod.DETECTOR_DEATH.get();}
    @Override public net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source){
        return net.minecraft.sounds.SoundEvents.ANVIL_LAND;
    }
    boolean captureKill(LivingEntity victim){
        return isAlive() && parent!=null && level() instanceof ServerLevel server
                && server.getEntity(parent) instanceof PrisonGolem golem && golem.isAlive()
                && golem.hasDetector(getUUID()) && golem.getTarget()==victim && !victim.isRemoved()
                && golem.tryCapture(victim,0,true);
    }
    // 独立敌对机须从未绑定宿主，不能在傀儡或玩家卸载时临时叛变。
    private boolean independentEnemy() {
        return parent == null && isHostile() && getOwnerId() == null && getTrueOwner() == null;
    }
    private boolean valid(PrisonGolem golem, LivingEntity victim) {
        if(victim==null || victim==this || victim==golem || victim==getTrueOwner() || !victim.isAlive()
                || victim.isSpectator() || isAlliedTo(victim) || !canAttack(victim))return false;
        if(golem==null && independentEnemy()) return !(victim instanceof net.minecraft.world.entity.monster.Enemy)
                && MobUtil.isOwnedTargetable(this,victim);
        if(golem==null)return parent==null && getTrueOwner() instanceof net.minecraft.world.entity.player.Player owner
                && !MobUtil.areAllies(owner,victim) && !MobUtil.areAllies(this,victim);
        return victim!=golem.getTrueOwner() && !golem.isAlliedTo(victim)
                && !MobUtil.areAllies(golem,victim) && golem.canAttack(victim);
    }
    public BlockHitResult trace(Vec3 start,Vec3 center) {
        Vec3 end=start.add(center.subtract(start).normalize().scale(RANGE));
        return level().clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
    }
    private LivingEntity scoutOwner() {
        LivingEntity owner = getTrueOwner();
        if (owner instanceof PrisonGolem golem && golem.getTrueOwner() != null) return golem.getTrueOwner();
        return owner;
    }

    // 只在锁定前及射击休整时分流。先扣除自己，平局保留原目标，避免来回抢占。
    private LivingEntity distribute(ServerLevel server, PrisonGolem golem, LivingEntity current) {
        LivingEntity owner = scoutOwner();
        if (owner == null) return current;
        var counts = new java.util.IdentityHashMap<LivingEntity,Integer>();
        for (var peer : server.getEntitiesOfClass(PrisonDetector.class, getBoundingBox().inflate(RANGE * 2))) {
            if (peer != this && peer.isAlive() && peer.watched != null && peer.scoutOwner() == owner)
                counts.merge(peer.watched, 1, Integer::sum);
        }
        if (counts.isEmpty()) return current;
        boolean visible = current != null && hasLineOfSight(current);
        int load = visible ? counts.getOrDefault(current, 0) : Integer.MAX_VALUE;
        if (load == 0) return current;
        LivingEntity best = current;
        double nearest = Double.MAX_VALUE;
        var conditions = net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat()
                .range(RANGE).selector(candidate -> MobUtil.isOwnedTargetable(this, candidate));
        for (var candidate : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RANGE))) {
            int taken = counts.getOrDefault(candidate, 0);
            double distance = distanceToSqr(candidate);
            if (taken > load || (taken == load && (best == current || distance >= nearest))
                    || distance > RANGE * RANGE || !valid(golem, candidate) || !conditions.test(this, candidate)) continue;
            best = candidate;
            nearest = distance;
            load = taken;
        }
        return best;
    }
    private void unlock(){aimTicks=0;if(lock()!=-1)entityData.set(LOCK,-1);}
    @Override public void tick() {
        super.tick();
        if (level().isClientSide) advanceRing();
        if (!(level() instanceof ServerLevel server) || !isAlive()){watch(null);return;}
        if (rest>0)--rest;
        PrisonGolem golem=parent!=null && server.getEntity(parent) instanceof PrisonGolem owner?owner:null;
        // 指令直接驯服的探测器没有傀儡名册。曾经隶属傀儡的个体不能在宿主卸载时转为独立模式。
        if (golem==null && !independentEnemy() && (parent!=null || !(getTrueOwner() instanceof net.minecraft.world.entity.player.Player))) {
            watch(null);unlock();if(getTarget()!=null)setTarget(null);
            if(parent!=null && DetectorLinks.get(server).take(getUUID()).contains(parent))retire();
            return;
        }
        if (golem!=null && (!golem.isAlive() || !golem.hasDetector(getUUID()))) {retire();return;}
        LivingEntity target=getTarget();
        if(!valid(golem,target) || distanceToSqr(target)>RANGE*RANGE) {
            target=golem==null?null:golem.getTarget();
            if(!valid(golem,target) || distanceToSqr(target)>RANGE*RANGE)target=null;
            if(getTarget()!=target)setTarget(target);
        }
        if ((target != null && lock() < 0 && rest == 0 && hasLineOfSight(target)) || rest == INTERVAL - 1
                || (lock() < 0 && Math.floorMod(tickCount + getId(), INTERVAL) == 0)) {
            LivingEntity next = distribute(server,golem,target);
            if (next != target) { setTarget(next); target = getTarget(); }
        }
        if(target==null || !hasLineOfSight(target)){watch(null);unlock();return;}
        watch(target);
        if(golem!=null && (golem.getTarget()==null || !golem.getTarget().isAlive()))golem.setTarget(target);
        lookAt(EntityAnchorArgument.Anchor.EYES,target.getBoundingBox().getCenter());
        setYBodyRot(getYRot());setYHeadRot(getYRot());
        if(rest>0)return;
        if(lock()!=target.getId()){
            entityData.set(LOCK,target.getId());aimTicks=0;
            playSound(cn.blockforge.generated.goetysupreme.GeneratedMod.DETECTOR_CHARGE.get(),1F,1F);
            return;
        }
        if(++aimTicks<AIM)return;
        Vec3 eye=getEyePosition();
        BlockHitResult impact=trace(eye,target.getBoundingBox().getCenter());
        Vec3 end=impact.getLocation();
        entityData.set(FACE,impact.getType()==HitResult.Type.BLOCK?impact.getDirection().get3DDataValue():-1);
        entityData.set(BASE,blockPosition());
        entityData.set(OFFSET,eye.subtract(Vec3.atLowerCornerOf(blockPosition())).toVector3f());
        entityData.set(RAY,end.subtract(eye).toVector3f());
        entityData.set(SHOT,server.getGameTime());
        playSound(cn.blockforge.generated.goetysupreme.GeneratedMod.DETECTOR_LASER.get(),1F,1F);
        unlock();rest=INTERVAL;
        float damage=(float)getAttributeValue(Attributes.ATTACK_DAMAGE);
        for(LivingEntity hit:server.getEntitiesOfClass(LivingEntity.class,new AABB(eye,end))) {
            if(!valid(golem,hit))continue;
            if(hit!=target && (golem==null || hit!=golem.getTarget()) && !MobUtil.isOwnedTargetable(this,hit))continue;
            AABB box=hit.getBoundingBox();
            if(box.contains(eye) || box.clip(eye,end).isPresent())hit.hurt(damageSources().mobAttack(this),damage);
        }
    }
    void retire(){notified=true;discard();}
    @Override public void remove(RemovalReason reason){
        watch(null);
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
        tag.putBoolean("DetectorBuilt",built);
        tag.putBoolean("DetectorPink",pink());tag.putInt("LaserRest",rest);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(RANGE);
        if(tag.hasUUID("DetectorGolem"))parent=tag.getUUID("DetectorGolem");
        built=tag.getBoolean("DetectorBuilt");
        entityData.set(PINK,tag.getBoolean("DetectorPink"));rest=tag.getInt("LaserRest");
    }
    private static final class DetectorFlight extends MoveControl {
        private final PrisonDetector detector;
        private int enemyId=-1;
        private Vec3 drift;
        private boolean retreating;
        DetectorFlight(PrisonDetector detector){super(detector);this.detector=detector;}
        @Override public void tick(){
            LivingEntity enemy=detector.getTarget();
            if(enemy!=null && enemy.isAlive() && !detector.isCommanded() && !detector.isStaying()) {
                // 不沿用 FloatAroundGoal 的敌人头顶落点；无目标时仍走原版巡航。
                operation=Operation.WAIT;
                combat(enemy);
                return;
            }
            drift=null;enemyId=-1;retreating=false;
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

        private void combat(LivingEntity enemy) {
            Vec3 here=mob.getBoundingBox().getCenter();
            AABB box=enemy.getBoundingBox().inflate(mob.getBbWidth()/2,mob.getBbHeight()/2,mob.getBbWidth()/2);
            Vec3 away=DetectorDrift.outward(here,box);
            double gap=away.length();
            if(gap==0)away=here.subtract(box.getCenter());
            if(away.lengthSqr()<1.0E-8)away=new Vec3(0,1,0);
            away=away.normalize();
            Vec3 velocity=mob.getDeltaMovement();
            boolean blocked=mob.horizontalCollision || mob.verticalCollision;
            boolean retreat=gap<10;
            if(enemyId!=enemy.getId() || retreating!=retreat || drift==null || blocked
                    || drift.distanceToSqr(here)<1 || !DetectorDrift.safe(here,drift,away,gap)) {
                enemyId=enemy.getId();retreating=retreat;
                var rng=mob.getRandom();
                drift=DetectorDrift.pick(here,away,gap,rng.nextDouble(),rng.nextDouble(),rng.nextDouble());
            }
            Vec3 heading=drift.subtract(here).normalize();
            // 只抵消逼近方向的惯性，不清零横向或上下漂移。过近时直接沿最近表面撤出。
            if(gap<6 && !blocked)heading=away;
            if(blocked)velocity=velocity.scale(0.5);
            mob.setDeltaMovement(DetectorDrift.steer(velocity,heading,away,gap));
        }
    }
}
