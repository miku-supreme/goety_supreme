package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.*;
import static cn.blockforge.generated.goetysupreme.config.PrisonGuardConfig.*;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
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
public final class PrisonGuard extends Summoned {
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(PrisonGuard.class,EntityDataSerializers.INT);
    public final AnimationState attackAnimationState=new AnimationState(),whistleAnimationState=new AnimationState();
    public final AnimationState idleAnimation=new AnimationState(),lookAroundAnimation=new AnimationState();
    private int neutralTicks,lookAroundTicks;
    private int combatWalk,oldCombatWalk;
    public float combatBlend(float partial){return net.minecraft.util.Mth.lerp(partial,(float)oldCombatWalk,(float)combatWalk)/10F;}
    private int cooldown,elapsed;
    private BlockPos prison;
    private String dimension="";
    public PrisonGuard(EntityType<? extends PrisonGuard> type,Level level){super(type,level);}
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
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,48).add(Attributes.ARMOR,15)
                .add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,1)
                .add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,.33);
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
            attackAnimationState.animateWhen(entityData.get(ACTION)==1,tickCount);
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
        if(prison!=null){tag.putLong("GuardCell",prison.asLong());tag.putString("GuardDim",dimension);}
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);cooldown=tag.getInt("GuardCooldown");
        prison=tag.contains("GuardCell")?BlockPos.of(tag.getLong("GuardCell")):null;dimension=tag.getString("GuardDim");
    }
    @Override public void registerGoals(){
        super.registerGoals();goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(1,new Goal(){
            {setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
            @Override public boolean requiresUpdateEveryTick(){return true;}
            @Override public boolean canUse(){return entityData.get(ACTION)!=0 || getTarget()!=null && getTarget().isAlive() && canAttack(getTarget())
                    || cooldown==0 && !allies().isEmpty();}
            @Override public void start(){setAggressive(true);}
            @Override public void stop(){getNavigation().stop();setAggressive(false);}
            @Override public void tick(){
                LivingEntity target=getTarget();
                if(entityData.get(ACTION)!=0){getNavigation().stop();return;}
                if(cooldown<=0 && !allies().isEmpty()){
                    begin(2);cooldown=COOLDOWN.get();
                    return;
                }
                if(target==null || !target.isAlive())return;
                getLookControl().setLookAt(target,30,30);lookAt(target,30,30);
                if(inSwing(target) && hasLineOfSight(target))begin(1);
                else if(!isStaying())getNavigation().moveTo(target,1);
            }
        });
        goalSelector.addGoal(8,new WaterAvoidingRandomStrollGoal(this,1){@Override public boolean canUse(){return isWandering() && super.canUse();}});
        goalSelector.addGoal(9,new LookAtPlayerGoal(this,Player.class,8));
    }
    private void begin(int id){getNavigation().stop();elapsed=0;entityData.set(ACTION,id);}
    private boolean ally(LivingEntity e){return e==getTrueOwner() || e.isAlliedTo(this) || MobUtil.areAllies(this,e) || e instanceof IOwned o && o.getTrueOwner()==this;}
    private java.util.List<LivingEntity> allies(){return level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(8),
            e->e!=this && e.isAlive() && !e.isSpectator() && distanceToSqr(e)<=64 && ally(e));}
    private boolean inSwing(LivingEntity e){
        Vec3 d=e.position().subtract(position());Vec3 f=Vec3.directionFromRotation(0,getYRot());
        double forward=d.dot(f),side=d.x*f.z-d.z*f.x;
        return forward>=0 && forward<=2 && Math.abs(side)<=1.5 && e.getBoundingBox().maxY>getY() && e.getY()<getBoundingBox().maxY;
    }
    private void strike(){
        boolean hit=false;
        for(LivingEntity e:level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(2.5D),
                e->e!=this && e.isAlive() && !ally(e) && canAttack(e) && inSwing(e) && hasLineOfSight(e)
                        && (e==getTarget() || MobUtil.isOwnedTargetable(this,e) || e instanceof Mob m && m.getTarget()!=null && ally(m.getTarget())))) {
            if(e.hurt(damageSources().mobAttack(this),DAMAGE.get().floatValue())){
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
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){tickIdleAnimations();return;}
        if(!isAlive())return;
        if(cooldown>0)--cooldown;
        int action=entityData.get(ACTION);if(action==0)return;
        ++elapsed;
        // 原模型棍击 0.45833 秒，左手到嘴 0.75 秒，挥棍强化 2 秒。
        // 原片起挥 0.29167 秒，破空录音约 0.13 秒后达到峰值。
        if(action==1 && elapsed==6)playSound(GeneratedMod.GUARD_SWING.get(),1,1);
        if(action==1 && elapsed==9)strike();
        if(action==2 && elapsed==15){
            playSound(GeneratedMod.GUARD_WHISTLE.get(),1,1);
            for(var e:allies())if(e instanceof Mob m && m instanceof IServant s && !s.isStaying() && !s.isCommanded()
                    && !(m instanceof PlayerMobServant p && (p.tactics.kiting() || p.tactics.striker() || p.tactics.retreating()
                    || p.isCastingWand() || p.recoveryActive() || p.isTrappedInHazard())))m.getNavigation().moveTo(this,1);
        }
        if(action==2 && elapsed==40){inspire(this);allies().forEach(this::inspire);}
        if(elapsed>=(action==1?20:50))entityData.set(ACTION,0);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void capture(LivingDeathEvent event){
        if(!(event.getSource().getEntity() instanceof PrisonGuard guard) || !(guard.level() instanceof ServerLevel level))return;
        LivingEntity victim=event.getEntity();
        if(victim instanceof Player || victim.isRemoved() || victim==guard || guard.ally(victim) || guard.getTrueOwner()==null
                || victim.getMaxHealth()>=LIMIT.get() || RagingStarSupport.isBossLike(victim) || guard.random.nextInt(100)>=CHANCE.get())return;
        var ownerId=cn.blockforge.generated.goetysupreme.util.ServantFaction.ownerId(guard);
        var master=ownerId==null?null:level.getServer().getPlayerList().getPlayer(ownerId);
        if(master==null)return;
        var id=BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());if(PrisonGolem.isCaptureBanned(id))return;
        EntityType<?> type=victim.getType()==EntityType.ZOMBIE || victim instanceof PrisonZombie ? ModEntityTypes.PRISON_ZOMBIE_SERVANT.get():
                PrisonServantResolver.resolve(level,id,victim.getMaxHealth());
        if(type==null || !(type.create(level) instanceof Mob servant) || !(servant instanceof IOwned owned))return;
        servant.moveTo(victim.getX(),victim.getY(),victim.getZ(),victim.getYRot(),victim.getXRot());
        owned.setTrueOwner(master);owned.setOwnerId(master.getUUID());
        servant.finalizeSpawn(level,level.getCurrentDifficultyAt(victim.blockPosition()),MobSpawnType.MOB_SUMMONED,null,null);
        PrisonGolem.transferVictimNbt(victim,servant);
        owned.setTrueOwner(master);owned.setOwnerId(master.getUUID());owned.setHostile(false);owned.setNatural(false);
        servant.setHealth(servant.getMaxHealth()*LIFE.get()/100F);servant.setPersistenceRequired();
        if(guard.prison!=null && guard.dimension.equals(level.dimension().location().toString()) && level.hasChunkAt(guard.prison)){
            var anchor=MobilePrisonBlockEntity.findAnchor(level,guard.prison);
            if(anchor!=null)servant.moveTo(MobilePrisonBlockEntity.interiorOf(anchor),victim.getYRot(),victim.getXRot());
        }
        if(level.addFreshEntity(servant)){event.setCanceled(true);victim.discard();}
    }
}
