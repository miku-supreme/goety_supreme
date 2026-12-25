package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobArmor;
import com.Polarice3.Goety.common.entities.projectiles.*;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import java.util.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import static cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig.*;

/** 只覆盖本刻移动输入，原有攻击、施法、蓄力和目标仍由各自的 Goal 管理。 */
final class PlayerMobProjectileAvoidance {
    private final ProjectileForecast forecast=new ProjectileForecast();

    Vec3 movement(PlayerMobServant mob, PlayerMobHazards hazards) {
        int radius=DODGE_RADIUS.get();
        if(radius==0 || mob.level().isClientSide || !mob.onGround() || mob.isPassenger() || mob.isNoAi()
                || mob.meleeTiming.waiting() || hazards.trapped()) return Vec3.ZERO;
        var shots=new ArrayList<ProjectileForecast.Shot>();
        for(Projectile p:mob.level().getEntitiesOfClass(Projectile.class,mob.getBoundingBox().inflate(radius))) {
            if (!p.isAlive() || p.distanceToSqr(mob) > radius*(double)radius || p instanceof ThrownEnderpearl
                    || p instanceof FishingHook || p instanceof AbstractArrow && p.getDeltaMovement().lengthSqr()==0) continue;
            Entity owner=p.getOwner();
            if(owner==mob || owner!=null && (owner==mob.getTrueOwner() || owner==mob.getMasterOwner() || MobUtil.areAllies(owner,mob))) continue;
            if (p instanceof ThrownPotion potion && PotionUtils.getMobEffects(potion.getItem()).stream()
                    .noneMatch(e -> e.getEffect().getCategory()==MobEffectCategory.HARMFUL)) continue;
            var shot=project(mob,p,owner);
            if(shot!=null) shots.add(shot);
        }
        LivingEntity target=mob.getTarget();
        Vec3 advance=target==null || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)<=mob.meleeAttackReachSqr()
                ? Vec3.ZERO : target.position().subtract(mob.position()).multiply(1,0,1).normalize();
        double speed=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        Vec3 move=forecast.choose(mob.tickCount,shots,mob.getBoundingBox(),mob.getDeltaMovement().multiply(1,0,1),advance,
                speed,mob.getHealth()+mob.getAbsorptionAmount(),DODGE_DURATION.get(),DODGE_COOLDOWN.get(),DODGE_BARRAGE.get(),
                DODGE_EMERGENCY.get(),hazards::safeStep);
        if (move.lengthSqr()>0) hazards.trace("弹道侧闪");
        return move;
    }

    private static ProjectileForecast.Shot project(PlayerMobServant mob, Projectile p, Entity owner) {
        Vec3 pos=p.position(), v=p.getDeltaMovement(), power=Vec3.ZERO;
        double drag=1, gravity=0, splash=0;
        if (p instanceof AbstractHurtingProjectile fire) {
            power=new Vec3(fire.xPower,fire.yPower,fire.zPower);
            drag=0.95F;
            if(p instanceof SpellHurtingProjectile spell) {
                drag=(spell instanceof WitherBolt ? 0.95F : spell instanceof NecroBolt ? 0.9F : 0.82F)+spell.boltSpeed;
                gravity=spell.getGravity();
            }
            if(p instanceof WitherBolt || p instanceof LargeFireball || p instanceof WitherSkull) splash=1;
        } else if (p instanceof AbstractArrow || p instanceof ThrowableProjectile) {
            gravity=p.isNoGravity()?0:p instanceof AbstractArrow || p instanceof ThrownPotion ? 0.05F : 0.03F;
            drag=0.99F;
        }
        if (p.isInWater()) drag=p instanceof AbstractArrow ? 0.6F : 0.8F;
        Vec3 offset=mob.getBoundingBox().getCenter().subtract(pos);
        if (v.dot(offset)<=0 && power.dot(offset)<=0) return null;
        var flight=ProjectileForecast.travel(pos,v,power,drag,gravity,DODGE_LOOKAHEAD.get(),(from,to)->{
            var hit=mob.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            return hit.getType()==HitResult.Type.MISS ? null : hit.getLocation();
        });
        Vec3[] path=flight.points();
        boolean impact=flight.impact();
        double margin=Math.max(p.getBbWidth()/2,mob.getPickRadius());
        if (impact && p instanceof ThrownPotion) splash=4;
        var preview=new ProjectileForecast.Shot(p.getId(),path,margin,impact?splash:0,1,false);
        int time=preview.hit(mob.getBoundingBox(),mob.getDeltaMovement().multiply(1,0,1),DODGE_DURATION.get());
        boolean arrow=p instanceof AbstractArrow && !(p instanceof ThrownTrident);
        boolean blockable=arrow && !mob.tactics.onCircuit() && !mob.damageSources().arrow((AbstractArrow)p,owner)
                .is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD) && ((AbstractArrow)p).getPierceLevel()==0 && !p.isOnFire()
                && mob.getViewVector(1).dot(offset)<0;
        if (time>0 && blockable && (!mob.isUsingItem() || mob.isUsingShield()) && !mob.isCastingWand() && owner instanceof LivingEntity shooter && mob.canGuardWithShield(shooter)) {
            mob.tactics.guardIncoming(time);
            mob.startShieldGuard(shooter);
        }
        boolean guarded=blockable && mob.isBlocking();
        if(time>0 && time<path.length && splash==0 && !guarded && mob.canRunJump() && mob.onGround()
                && mob.getMoveControl() instanceof PlayerMobStrafeMoveControl controller){
            double y=mob.getY(),vy=mob.stridePower(),g=mob.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
            for(int i=0;i<time;i++){y+=vy;vy=(vy-g)*.98F;}
            if(y>Math.max(path[time-1].y,path[time].y)+margin)controller.stride.avoidLow();
        }
        float raw=owner instanceof LivingEntity living && living.getAttribute(Attributes.ATTACK_DAMAGE)!=null
                ? (float)living.getAttributeValue(Attributes.ATTACK_DAMAGE):mob.getMaxHealth();
        if (arrow) raw=Mth.ceil(((AbstractArrow)p).getBaseDamage()*p.getDeltaMovement().length());
        if (p instanceof SpellHurtingProjectile spell) raw+=spell.getExtraDamage();
        var source=p instanceof WitherBolt ? mob.damageSources().indirectMagic(p,owner)
                : p instanceof SoulBolt || p instanceof NecroBolt ? ModDamageSource.indirectSoul(p,owner)
                : p instanceof AbstractArrow a ? mob.damageSources().arrow(a,owner) : mob.damageSources().magic();
        double damage=PlayerMobArmor.estimate(mob,source,Math.max(1,raw));
        if (time>0 && arrow && blockable && damage<mob.getHealth()+mob.getAbsorptionAmount()
                && damage<raw && mob.getTarget()!=null && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,mob.getTarget())<=mob.meleeAttackReachSqr()) guarded=true;
        return new ProjectileForecast.Shot(p.getId(),path,margin,preview.splash(),damage,guarded);
    }
}
