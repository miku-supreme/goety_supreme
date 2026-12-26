package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** 短期行为记录：弱键、无实体回指，不写入存档；同一敌人每刻最多更新一次运动样本。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class CombatObservations {
    private CombatObservations(){}
        static void trace(PlayerMobServant mob,LivingEntity e){Memory m=recent.get(e);if(m!=null)if(BattleTrace.enabled(mob))BattleTrace.note(mob,"画像",e.tickCount,m.melee,m.shot,m.previousShot,m.area,m.blink,m.summon,m.switched,m.airStart,m.resisted,m.control,m.shooting(e.tickCount),m.close(e.tickCount));}
    private static final Map<LivingEntity,Memory> recent=new WeakHashMap<>();
    // 与小队受击记录同一个 40 刻窗口；在不同帧内的射击或伤害才算新的证据。
    static final class Memory {
        private static final int NONE=-1000;
        int sampled=NONE,melee=NONE,shot=NONE,previousShot=NONE,summon=NONE,area=NONE,blink=NONE;
        int lastDamage=NONE,victim,switched=NONE,airStart=NONE;
        int pending=NONE,miss=NONE,resisted=NONE,control=NONE;
        Vec3 last;
        void ranged(int t){if(t!=shot){previousShot=shot;shot=t;}}
        void damage(int t,int id,boolean direct){
            if(lastDamage!=NONE && victim!=id){
                if(lastDamage==t)area=t;
                if(t-lastDamage<40)switched=t;
            }
            victim=id;lastDamage=t;
            if(direct)melee=t;else ranged(t);
        }
        boolean shooting(int t){return t-previousShot<40 && shot>melee;}
        boolean close(int t){return t-melee<40 && melee>=shot;}
        void resolve(int t){
            if(pending!=NONE && pending<t){
                if(t-pending<40 && pending-miss<40)resisted=pending;
                miss=pending;pending=NONE;
            }
        }
        void accepted(){pending=miss=resisted=NONE;}
    }
    private static Memory state(LivingEntity e){return recent.computeIfAbsent(e,ignored->new Memory());}
    static Memory observe(LivingEntity e){
        Memory m=state(e);int t=e.tickCount;
        if(m.sampled==t)return m;
        m.resolve(t);
        if(e.onGround() || e.isInWater() || e.isPassenger())m.airStart=Memory.NONE;
        else if(m.airStart==Memory.NONE || t!=m.sampled+1)m.airStart=t;
        if(m.last!=null && t==m.sampled+1 && e.position().distanceToSqr(m.last)>Math.max(36,e.getDeltaMovement().lengthSqr()*4))m.blink=t;
        m.last=e.position();m.sampled=t;return m;
    }
    static boolean controller(Mob e){Memory m=recent.get(e);return m!=null && e.tickCount-m.control<40;}
    static boolean areaThreat(LivingEntity e){Memory m=recent.get(e);return m!=null && e.tickCount-m.area<40;}
    @SubscribeEvent public static void effect(net.minecraftforge.event.entity.living.MobEffectEvent.Added event){
        if(!(event.getEntity().level() instanceof ServerLevel) || !(event.getEffectSource() instanceof Mob source) || event.getEntity()==source)return;
        var effect=event.getEffectInstance().getEffect();
        if(effect==net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN || effect==com.Polarice3.Goety.common.effects.GoetyEffects.FREEZING.get()
                || effect==com.Polarice3.Goety.common.effects.GoetyEffects.SPASMS.get())state(source).control=source.tickCount;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void join(EntityJoinLevelEvent event){
        if(!(event.getLevel() instanceof ServerLevel) || event.loadedFromDisk())return;
        if(event.getEntity() instanceof Projectile p && p.getOwner() instanceof Mob shooter && shooter.getTarget()!=null
                && !(p instanceof net.minecraft.world.entity.projectile.ThrownEnderpearl))
            state(shooter).ranged(shooter.tickCount);
        else if(event.getEntity() instanceof Mob child && child instanceof IOwned owned && owned.getTrueOwner() instanceof Mob caster && caster.getTarget()!=null)
            state(caster).summon=caster.tickCount;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void hurt(LivingDamageEvent event){
        if(event.getAmount()<=0 || !(event.getEntity().level() instanceof ServerLevel))return;
        var source=event.getSource();var victim=event.getEntity();
        if(source.getEntity() instanceof Mob actor && actor!=victim){
            boolean direct=source.getDirectEntity()==actor && !source.is(DamageTypeTags.IS_PROJECTILE)
                    && (actor.isWithinMeleeAttackRange(victim) || actor.getBoundingBox().inflate(actor.getBbWidth()).intersects(victim.getBoundingBox()));
            state(actor).damage(actor.tickCount,victim.getId(),direct);
            if(actor instanceof PlayerMobServant && source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow){
                Memory m=recent.get(victim);if(m!=null)m.accepted();
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void impact(ProjectileImpactEvent event){
        if(!(event.getProjectile() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow) || arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident
                || !(arrow.level() instanceof ServerLevel) || !(arrow.getOwner() instanceof PlayerMobServant servant)
                || !(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Mob target)
                || !servant.isValidCombatTargetForGoal(target) || target.isBlocking() || target.isInvulnerable()
                || target.getAbsorptionAmount()>0 || PlayerMobAttackValue.protection(target)>0)return;
        Memory m=state(target);m.resolve(target.tickCount);m.pending=target.tickCount;
    }
    static boolean avoidArrows(LivingEntity e){Memory m=recent.get(e);if(m==null)return false;m.resolve(e.tickCount);return e.tickCount-m.resisted<40;}
    static boolean powerful(LivingEntity e){
        var attack=e.getAttribute(Attributes.ATTACK_DAMAGE);
        return attack!=null && attack.getValue()>=Attributes.MAX_HEALTH.getDefaultValue()*.5;
    }
}
