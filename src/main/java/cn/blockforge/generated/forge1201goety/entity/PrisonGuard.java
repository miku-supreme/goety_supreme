package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.*;
import static cn.blockforge.generated.goetysupreme.config.PrisonGuardConfig.*;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.*;
import java.util.EnumSet;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class PrisonGuard extends AbstractIllagerServant {
    @Override public boolean canBreed(){return false;}
    // 编译依赖是 SRG 的刌民基类，直接返回父类的同一个库存，不另存第二份。
    @Override public net.minecraft.world.SimpleContainer getInventory(){return super.m_35311_();}
    public static final int SWING=1,WHISTLE=2,COMBO=3,READY=4,RUSH=5,FINISH=6;
    public int action(){return entityData.get(ACTION);}
    private int misses,rushCooldown;
    private float rushYaw;
    private double remaining;
    private LivingEntity pushed;
    private LivingEntity rushVictim;
    private Vec3 rushDirection;
    private Vec3 pushDir;
    private int hitTick;
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(PrisonGuard.class,EntityDataSerializers.INT);
    public final AnimationState attackAnimationState=new AnimationState(),whistleAnimationState=new AnimationState();
    public final AnimationState idleAnimation=new AnimationState(),lookAroundAnimation=new AnimationState();
    private int neutralTicks,lookAroundTicks;
    private int combatWalk,oldCombatWalk;
    public float combatBlend(float partial){return net.minecraft.util.Mth.lerp(partial,(float)oldCombatWalk,(float)combatWalk)/10F;}
    private int cooldown,elapsed;
    private BlockPos prison;
    private String dimension="";
    public PrisonGuard(EntityType<? extends PrisonGuard> type,Level level){super(type,level);setMaxUpStep(1F);}
    public static final int IMPACT=12;
    private boolean supervising;
    private boolean prisoner(LivingEntity e){return e instanceof com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;}
    private boolean tooClose(LivingEntity target){
        if(target!=null && target.isAlive() && (distanceToSqr(target)<=4 || isWithinMeleeAttackRange(target)))return true;
        for(var enemy:level().getEntitiesOfClass(Mob.class,getBoundingBox().inflate(2),m->m.getTarget()==this && m.isAlive()))
            if(!ally(enemy) && canAttack(enemy))return true;
        return false;
    }
    private boolean canWhistle(LivingEntity target){
        if(cooldown>0 || action()!=0 || tooClose(target))return false;
        boolean fighting=target!=null && target.isAlive() && canAttack(target) && hasLineOfSight(target);
        if(!fighting && isFollowing())return false;
        var group=allies();
        return !group.isEmpty() && (fighting || !isFollowing() && group.stream().anyMatch(this::prisoner));
    }
    @Override protected SoundEvent getAmbientSound(){return SoundEvents.VINDICATOR_AMBIENT;}
    @Override protected SoundEvent getHurtSound(DamageSource source){return SoundEvents.VINDICATOR_HURT;}
    @Override protected void playHurtSound(DamageSource source){
        super.playHurtSound(source);
        playSound(com.Polarice3.Goety.init.ModSounds.DOUBLE_AXE_IMPACT_SHING.get(),.8F*.5F,getRandom().nextIntBetweenInclusive(5,7)*.1F);
        playSound(com.Polarice3.Goety.init.ModSounds.HAMMER_SHIMMER_IMPACT_FOUR.get(),.8F*.4F*(getRandom().nextIntBetweenInclusive(5,10)*.1F),getRandom().nextIntBetweenInclusive(5,7)*.1F);
        playSound(com.Polarice3.Goety.init.ModSounds.PLATE.get(),getSoundVolume(),getVoicePitch());
    }
    @Override protected SoundEvent getDeathSound(){return SoundEvents.VINDICATOR_DEATH;}
    @Override public void die(DamageSource cause){
        boolean first=!dead && !level().isClientSide;
        super.die(cause);
        if(!first || !dead)return;
        // 暗卫死亡的金属三层，保留卫道士原声，排除碎土。
        playSound(com.Polarice3.Goety.init.ModSounds.DOUBLE_AXE_IMPACT_SHING.get(),1.5F*.5F*(getRandom().nextIntBetweenInclusive(5,10)*.1F),
                (getRandom().nextBoolean()?.65F:.6F)*(getRandom().nextIntBetweenInclusive(5,7)*.1F));
        playSound(com.Polarice3.Goety.init.ModSounds.HAMMER_SHIMMER_IMPACT_FOUR.get(),1.5F*.4F*(getRandom().nextIntBetweenInclusive(5,10)*.1F),
                (getRandom().nextBoolean()?.65F:.6F)*(getRandom().nextIntBetweenInclusive(5,7)*.1F));
        playSound(com.Polarice3.Goety.init.ModSounds.PLATE_DROP.get(),getSoundVolume(),getVoicePitch());
    }
    @Override protected void playStepSound(BlockPos pos,BlockState state){
        playSound(com.Polarice3.Goety.init.ModSounds.BLACKGUARD_STEP.get(),0.15F,1.0F);
    }
    public static AttributeSupplier.Builder createAttributes(){
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,60).add(Attributes.ARMOR,15)
                .add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,1)
                .add(Attributes.ATTACK_DAMAGE,12).add(Attributes.MOVEMENT_SPEED,.33).add(Attributes.FOLLOW_RANGE,28.0D);
    }
    @Override public void onAddedToWorld(){
        super.onAddedToWorld();
        if(level().isClientSide)return;
        boolean full=getHealth()==getMaxHealth();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH.get());
        getAttribute(Attributes.ARMOR).setBaseValue(ARMOR.get());
        getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(TOUGHNESS.get());
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(RESISTANCE.get());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(DAMAGE.get());
        getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(28.0D);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(SPEED.get());
        setHealth(full?getMaxHealth():Math.min(getHealth(),getMaxHealth()));
    }
    @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(ACTION,0);}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){
        super.onSyncedDataUpdated(key);
        if(ACTION.equals(key) && level().isClientSide){
            if(entityData.get(ACTION)!=0){
                neutralTicks=lookAroundTicks=0;
                idleAnimation.stop();lookAroundAnimation.stop();
            }
            if(action()!=0 && action()!=WHISTLE)attackAnimationState.start(tickCount);
            else attackAnimationState.stop();
            whistleAnimationState.animateWhen(entityData.get(ACTION)==2,tickCount);
        }
    }
    public boolean hasCombatTarget(){return isAggressive();}
    // 与盾卫相同，每轮普通待机结束才判一次；警卫原片长分别是 2.25 秒和 3 秒。
    private void tickIdleAnimations(){
        oldCombatWalk=combatWalk;
        combatWalk=hasCombatTarget()?Math.min(10,combatWalk+1):Math.max(0,combatWalk-1);
        boolean still=isAlive() && entityData.get(ACTION)==0 && !isMoving();
        if(!still || hasCombatTarget() || isStaying() || isPassenger()){
            neutralTicks=lookAroundTicks=0;
        }else if(lookAroundTicks>0){
            --lookAroundTicks;
        }else if(++neutralTicks>=45){
            neutralTicks=0;
            if(getRandom().nextInt(10)==0)lookAroundTicks=60;
        }
        idleAnimation.animateWhen(isAlive() && lookAroundTicks==0,tickCount);
        lookAroundAnimation.animateWhen(still && lookAroundTicks>0,tickCount);
    }
    public void bindMobilePrison(BlockPos anchor){prison=anchor.immutable();dimension=level().dimension().location().toString();}
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("GuardCooldown",cooldown);
        tag.putInt("GuardMisses",misses);tag.putInt("GuardRush",rushCooldown);
        if(prison!=null){tag.putLong("GuardCell",prison.asLong());tag.putString("GuardDim",dimension);}
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);cooldown=tag.getInt("GuardCooldown");
        misses=net.minecraft.util.Mth.clamp(tag.getInt("GuardMisses"),0,3);rushCooldown=Math.max(0,tag.getInt("GuardRush"));
        prison=tag.contains("GuardCell")?BlockPos.of(tag.getLong("GuardCell")):null;dimension=tag.getString("GuardDim");
    }
    @Override public void registerGoals(){
        super.registerGoals();goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(1,new Goal(){
            {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
            @Override public boolean requiresUpdateEveryTick(){return true;}
            @Override public boolean canUse(){return entityData.get(ACTION)!=0 || getTarget()!=null && getTarget().isAlive() && canAttack(getTarget())
                    || canWhistle(getTarget());}
            @Override public void start(){setAggressive(true);}
            @Override public void stop(){getNavigation().stop();setAggressive(false);}
            @Override public void tick(){
                LivingEntity target=getTarget();
                if(action()!=0){
                    if(action()==RUSH)rush(target);
                    else if(action()==FINISH && elapsed<IMPACT && rushVictim!=null)rush(rushVictim);
                    else if(action()==SWING || action()==COMBO || action()==READY)track(target);
                    else getNavigation().stop();
                    return;
                }
                if(canWhistle(target)){
                    supervising=!isFollowing() && allies().stream().anyMatch(PrisonGuard.this::prisoner);
                    begin(WHISTLE);cooldown=COOLDOWN.get();
                    return;
                }
                if(target==null || !target.isAlive())return;
                getLookControl().setLookAt(target,30,30);lookAt(target,30,30);
                if(inSwing(target) && hasLineOfSight(target)){
                    boolean combo=misses>=3 || random.nextFloat()<0.30F;
                    misses=combo?0:misses+1;begin(combo?COMBO:SWING);
                }else if(!isStaying() && onGround() && rushCooldown==0 && distanceToSqr(target)>=8.0D*8.0D && hasLineOfSight(target)){
                    begin(READY);rushCooldown=200;
                }
                else if(!isStaying())getNavigation().moveTo(target,1);
            }
        });
        goalSelector.addGoal(8,new WaterAvoidingRandomStrollGoal(this,1){@Override public boolean canUse(){return isWandering() && super.canUse();}});
        goalSelector.addGoal(9,new LookAtPlayerGoal(this,Player.class,8));
    }
    private void begin(int id){
        rushVictim=null;rushDirection=null;
        if(id!=SWING && id!=COMBO)getNavigation().stop();
        elapsed=0;entityData.set(ACTION,id);
    }
    private void track(LivingEntity target){
        if(target==null || !target.isAlive() || !canAttack(target)){getNavigation().stop();return;}
        getLookControl().setLookAt(target,30,30);lookAt(target,30,30);
        if(isStaying() || action()==READY || getBoundingBox().intersects(target.getBoundingBox()))getNavigation().stop();
        else getNavigation().moveTo(target,1);
    }
    private void stopRush(){
        if(action()!=FINISH)begin(FINISH);
        setDeltaMovement(0,getDeltaMovement().y,0);
    }
    private void rush(LivingEntity target){
        boolean finishing=action()==FINISH;
        if(finishing && elapsed>=IMPACT-1){stopRush();return;}
        if(isStaying() || target==null || !target.isAlive() || !canAttack(target) || ally(target) || target.level()!=level()){stopRush();return;}
        var delta=target.position().subtract(position());
        float desired=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
        rushYaw=net.minecraft.util.Mth.approachDegrees(rushYaw,desired,getMaxHeadYRot()/Math.max(1F,18F));
        setYRot(rushYaw);setYBodyRot(rushYaw);setYHeadRot(rushYaw);
        Vec3 dir=Vec3.directionFromRotation(0,rushYaw);
        double step=getAttributeValue(Attributes.MOVEMENT_SPEED)*1.4D;
        if(step<=0){stopRush();return;}
        double gap=Math.max(0,delta.horizontalDistance()-(target.getBbWidth()+getBbWidth())/2D);
        double closing=step-target.getDeltaMovement().dot(dir);
        if(!finishing && hasLineOfSight(target) && (gap<=Math.max(step,closing*(IMPACT-1))
                || remaining<=0 && gap<=step*(IMPACT-1))){
            begin(FINISH);rushVictim=target;finishing=true;
        }
        if(!finishing && remaining<=0){stopRush();return;}
        if(finishing){
            rushDirection=dir;
            if(gap<=0 || inSwing(target) && target.getDeltaMovement().horizontalDistanceSqr()==0){stopRush();return;}
        }
        var move=dir.scale(Math.min(step,finishing?gap:remaining));
        var next=getBoundingBox().move(move);
        // 只检验跨步可行性，真实抬升由原版 Entity.move 处理，不瞬移。
        double up=getStepHeight();
        if(level().getBlockCollisions(this,next).iterator().hasNext()){
            if(!onGround() || level().getBlockCollisions(this,getBoundingBox().expandTowards(0,up,0)).iterator().hasNext()
                    || level().getBlockCollisions(this,next.move(0,up,0)).iterator().hasNext()){stopRush();return;}
            next=next.move(0,up,0);
        }
        if(!level().getBlockCollisions(this,next.move(0,-up,0)).iterator().hasNext()){stopRush();return;}
        LivingEntity first=null;double best=Double.POSITIVE_INFINITY;
        for(var e:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().expandTowards(move))){
            if(e==this || !e.isAlive() || ally(e) || !canAttack(e) || !hasLineOfSight(e)
                    || !(e==target || MobUtil.isOwnedTargetable(this,e) || e instanceof Mob m && m.getTarget()!=null && ally(m.getTarget())))continue;
            double ahead=e.position().subtract(position()).dot(dir);
            var expanded=e.getBoundingBox().inflate(getBbWidth()/2D,0,getBbWidth()/2D);
            var origin=new Vec3(getX(),Math.max(e.getY(),getY()),getZ());
            if(!expanded.contains(origin) && expanded.clip(origin,origin.add(move)).isEmpty())continue;
            if(ahead>=0 && ahead<best){first=e;best=ahead;}
        }
        if(first!=null){
            stopRush();
            rushVictim=first; rushDirection=dir;
            return;
        }
        remaining-=move.length();setDeltaMovement(move.x,getDeltaMovement().y,move.z);
    }
    private void finishImpact(){
        var first=rushVictim;var dir=rushDirection;
        rushVictim=null;rushDirection=null;
        if(first==null || dir==null || !first.isAlive() || first.isRemoved() || first.level()!=level() || ally(first)
                || !canAttack(first) || !hasLineOfSight(first) || !inSwing(first))return;
        if(!first.hurt(damageSources().mobAttack(this),(float)(getAttributeValue(Attributes.ATTACK_DAMAGE)*2D/3D)))return;
        playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK,1F,1F);
        playSound(GeneratedMod.GUARD_HIT.get(),1,1);
        if(!first.isAlive())return;
        first.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),this);
        Vec3 before=first.getDeltaMovement();first.knockback(2D,-dir.x,-dir.z);
        if(first.getDeltaMovement().subtract(before).dot(dir)>0){pushed=first;pushDir=dir;hitTick=first.tickCount;}
    }
    private void wallImpact(){
        if(pushed==null || pushed.tickCount==hitTick)return;
        if(!pushed.isAlive() || pushed.level()!=level() || pushed.getLastHurtByMob()!=this){pushed=null;return;}
        if(pushed.horizontalCollision && level().getBlockCollisions(pushed,pushed.getBoundingBox().move(pushDir.scale(pushed.getBbWidth()/2D))).iterator().hasNext()){
            if(pushed.addEffect(new MobEffectInstance(GoetyEffects.STUNNED.get(),60,0),this))
                level().playSound(null,pushed.getX(),pushed.getY(),pushed.getZ(),SoundEvents.ANVIL_LAND,getSoundSource(),1.4F,.7F);
            pushed=null;
        }else if(pushed.getDeltaMovement().dot(pushDir)<=0 || pushed.hurtTime<=0)pushed=null;
    }
    private boolean ally(LivingEntity e){return e==getTrueOwner() || e.isAlliedTo(this) || MobUtil.areAllies(this,e) || e instanceof IOwned o && o.getTrueOwner()==this;}
    private java.util.List<LivingEntity> allies(){return level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(8),
            e->e!=this && e.isAlive() && !e.isSpectator() && distanceToSqr(e)<=64 && ally(e));}
    private boolean inSwing(LivingEntity e){
        Vec3 d=e.position().subtract(position());Vec3 f=Vec3.directionFromRotation(0,getYRot());
        double forward=d.dot(f),side=d.x*f.z-d.z*f.x;
        return forward>=0 && forward<=2 && Math.abs(side)<=1.5 && e.getBoundingBox().maxY>getY() && e.getY()<getBoundingBox().maxY;
    }
    private boolean inThrust(LivingEntity e){
        Vec3 d=e.position().subtract(position()),f=Vec3.directionFromRotation(0,getYRot());
        return d.dot(f)>=0 && d.dot(f)<=3 && Math.abs(d.x*f.z-d.z*f.x)<=0.5
                && e.getBoundingBox().maxY>getY() && e.getY()<getBoundingBox().maxY;
    }
    private void strike(boolean thrust){
        boolean hit=false;
        for(LivingEntity e:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(thrust?3D:2.5D),
                e->e!=this && e.isAlive() && !ally(e) && canAttack(e) && (thrust?inThrust(e):inSwing(e)) && hasLineOfSight(e)
                        && (e==getTarget() || MobUtil.isOwnedTargetable(this,e) || e instanceof Mob m && m.getTarget()!=null && ally(m.getTarget())))) {
            if(e.hurt(damageSources().mobAttack(this),(float)getAttributeValue(Attributes.ATTACK_DAMAGE)+(thrust?5:0))){
                hit=true;
                if(e.isAlive())e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,0),this);
            }
        }
        if(hit)playSound(GeneratedMod.GUARD_HIT.get(),1,1);
    }
    private void inspire(LivingEntity e){
        boolean prisonUnit=e instanceof PrisonGuard || e instanceof PrisonZombieServant || e instanceof PrisonGolem || e instanceof PrisonZombie;
        int duration=prisonUnit?560:400;
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,duration,1),this);
        e.addEffect(new MobEffectInstance(prisonUnit?GoetyEffects.RALLIED.get():MobEffects.DAMAGE_BOOST,duration,prisonUnit?1:0),this);
        if(!isFollowing() && prisoner(e))e.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,duration,1),this);
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){tickIdleAnimations();return;}
        if(!isAlive())return;
        if(cooldown>0)--cooldown;
        if(rushCooldown>0)--rushCooldown;
        wallImpact();
        int action=entityData.get(ACTION);if(action==0)return;
        ++elapsed;
        // 原模型棍击 0.45833 秒，左手到嘴 0.75 秒，挥棍强化 2 秒。
        // 原片起挥 0.29167 秒，破空录音约 0.13 秒后达到峰值。
        if(action==1 && elapsed==6)playSound(GeneratedMod.GUARD_SWING.get(),1,1);
        if(action==SWING && elapsed==9)strike(false);
        if(action==COMBO){
            if(elapsed==8 || elapsed==19 || elapsed==31)playSound(GeneratedMod.GUARD_SWING.get(),1,1);
            if(elapsed==11 || elapsed==22 || elapsed==34)strike(elapsed==34);
        }
        if(action==READY){
            var target=getTarget();
            if(isStaying() || target==null || !target.isAlive() || !hasLineOfSight(target)){begin(FINISH);return;}
            if(elapsed>=18){rushYaw=getYRot();remaining=distanceTo(target);begin(RUSH);}
            return;
        }
        if(action==RUSH || action==FINISH){
            if(action==FINISH && elapsed==9 && rushVictim!=null)playSound(GeneratedMod.GUARD_SWING.get(),1,1);
            if(action==FINISH && elapsed==IMPACT)finishImpact();
            if(action==FINISH && (elapsed>=IMPACT || rushVictim==null) || isStaying())setDeltaMovement(0,getDeltaMovement().y,0);
            if(action==RUSH && isStaying())begin(FINISH);
            if(action==FINISH && elapsed>=24)begin(0);
            return;
        }
        if(action==WHISTLE && elapsed<=40 && (tooClose(getTarget()) || supervising && isFollowing()
                || !supervising && (getTarget()==null || !getTarget().isAlive()))){begin(0);return;}
        if(action==WHISTLE && elapsed==15){
            playSound(GeneratedMod.GUARD_WHISTLE.get(),1,1);
            if(!supervising)for(var e:allies())if(!prisoner(e) && e instanceof Mob m && m instanceof IServant s && !s.isStaying() && !s.isCommanded()
                    && !(m instanceof PlayerMobServant p && (p.tactics.kiting() || p.tactics.striker() || p.tactics.retreating()
                    || p.isCastingWand() || p.recoveryActive() || p.isTrappedInHazard())))m.getNavigation().moveTo(this,1);
        }
        if(action==2 && elapsed==40){inspire(this);allies().forEach(this::inspire);}
        if(elapsed>=(action==SWING?20:action==COMBO?45:50))entityData.set(ACTION,0);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void capture(LivingDeathEvent event){
        if(event.getSource().getDirectEntity() instanceof PrisonDetector detector
                && event.getSource().getEntity()==detector){
            if(detector.captureKill(event.getEntity())) event.setCanceled(true);
            return;
        }
        if(!(event.getSource().getEntity() instanceof PrisonGuard guard) || !(guard.level() instanceof ServerLevel level))return;
        LivingEntity victim=event.getEntity();
        if(victim instanceof Player || victim.isRemoved() || victim==guard || guard.ally(victim) || (guard.prison==null && guard.getTrueOwner()==null)
                || victim.getMaxHealth()>=LIMIT.get() || RagingStarSupport.isBossLike(victim) || guard.random.nextInt(100)>=CHANCE.get())return;
        var ownerId=cn.blockforge.generated.goetysupreme.util.ServantFaction.ownerId(guard);
        var master=ownerId==null?null:level.getServer().getPlayerList().getPlayer(ownerId);
        if(guard.prison==null && master==null)return;
        Mob captured = PrisonCapture.convert(level, victim, guard.prison != null ? guard : master, LIFE.get().floatValue(), 0.0F, servant -> {
            if (guard.prison != null && guard.dimension.equals(level.dimension().location().toString()) && level.hasChunkAt(guard.prison)) {
                var anchor = MobilePrisonBlockEntity.findAnchor(level, guard.prison);
                if (anchor != null) servant.moveTo(MobilePrisonBlockEntity.interiorOf(anchor), victim.getYRot(), victim.getXRot());
            }
        });
        if (captured != null) event.setCanceled(true);
    }
}
