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
    private int evaluated=-1;
    private Vec3 cached=Vec3.ZERO;
    private java.util.List<ProjectileForecast.Shot> airborne=java.util.List.of();
    boolean jumpIntersects(PlayerMobServant mob,int t,Vec3 before,Vec3 after){
        if(evaluated!=mob.tickCount)return false;
        for(var shot:airborne){
            if(t>=shot.points().length || shot.guarded())continue;
            var from=shot.points()[t-1].subtract(before);var to=shot.points()[t].subtract(after);
            var box=mob.getBoundingBox().inflate(shot.margin());
            if(box.contains(from) || box.contains(to) || box.clip(from,to).isPresent() || t==shot.points().length-1 && shot.splash()>0
                    && mob.getBoundingBox().distanceToSqr(to)<=shot.splash()*shot.splash()){
                if(cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob))cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"跳跃弹道交叉",shot.id(),t);
                return true;
            }
        }
        return false;
    }

    Vec3 guardReturn(PlayerMobServant mob,PlayerMobHazards nav,Vec3 intended){
        if(evaluated!=mob.tickCount || airborne.isEmpty() || !mob.onGround() || cached.lengthSqr()>0 || nav.escapingFire() || nav.trapped())return Vec3.ZERO;
        var keep=forecast.guardReturn(airborne,mob.getBoundingBox(),intended,mob.getAttributeValue(Attributes.MOVEMENT_SPEED),DODGE_DURATION.get(),nav::safeStep);
        if(keep.lengthSqr()>0){
            mob.projectileDangerUntil=mob.tickCount;nav.trace("延续侧闪，暂缓返程");
            if(cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob))cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"返程复核",intended.toString(),keep.toString(),forecast.reason());
        }
        return keep;
    }
    Vec3 movement(PlayerMobServant mob, PlayerMobHazards hazards) {
        if(evaluated==mob.tickCount)return cached;
        evaluated=mob.tickCount;
        airborne=java.util.List.of();
        return cached=evaluate(mob,hazards);
    }
    private Vec3 evaluate(PlayerMobServant mob,PlayerMobHazards hazards){
        int radius=DODGE_RADIUS.get();
        if(radius==0 || mob.level().isClientSide || mob.isPassenger() || mob.isNoAi()
                || mob.onGround() && mob.meleeTiming.waiting() || hazards.trapped()) return Vec3.ZERO;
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
        airborne=shots;
        if(!mob.onGround())return airborneEvasion(mob,hazards);
        LivingEntity target=mob.getTarget();
        Vec3 advance=target==null || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)<=mob.meleeAttackReachSqr()
                ? Vec3.ZERO : target.position().subtract(mob.position()).multiply(1,0,1).normalize();
        if(mob.tactics.onCircuit() || mob.tactics.retreating() || mob.eatingBite){
            var hunter=mob.tactics.pursuingBoss();
            if(hunter!=null)target=hunter;
            advance=target==null?Vec3.ZERO:mob.position().subtract(target.position()).multiply(1,0,1).normalize();
        }
        double speed=mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        Vec3 move=forecast.choose(mob.tickCount,shots,mob.getBoundingBox(),mob.getDeltaMovement().multiply(1,0,1),advance,
                speed,mob.getHealth()+mob.getAbsorptionAmount(),DODGE_DURATION.get(),DODGE_COOLDOWN.get(),DODGE_BARRAGE.get(),
                DODGE_EMERGENCY.get(),hazards::safeStep);
        if (move.lengthSqr()>0) hazards.trace("弹道侧闪");
        if(!shots.isEmpty() && cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob)){
            var risk=ProjectileForecast.risk(shots,mob.getBoundingBox(),mob.getDeltaMovement().multiply(1,0,1),DODGE_DURATION.get());
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"弹道决策",risk.hits(),risk.loss(),move.toString(),forecast.reason());
        }
        return move;
    }

    // 击飞后比较保持惯性与正常空中转向的落脚点。无法确认落点时不把未知地形当安全。
    Vec3 saferLanding(PlayerMobServant p,PlayerMobHazards nav){
        if(p.onGround() || p.isInWater() || p.isInLava() || p.isNoGravity() || p.onClimbable() || p.isFallFlying()
                || p.isPassenger() || p.isUsingItem() || nav.trapped() || p.projectileDangerUntil>=p.tickCount
                || !p.recoveryActive() || p.hurtTime==0 && p.fallDistance<=0)return Vec3.ZERO;
        double gravity=p.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
        Vec3 chosen=Vec3.ZERO;double base=Double.POSITIVE_INFINITY,best=base;
        for(int k=-1;k<16;k++){
            Vec3 dir=k<0?Vec3.ZERO:new Vec3(1,0,0).yRot((float)(k*Math.PI/8));
            Vec3 delta=Vec3.ZERO,v=p.getDeltaMovement();float fall=p.fallDistance;
            for(int tick=1;tick<=20;tick++){
                Vec3 step=v.add(dir.scale(.02F*.98F));Vec3 next=delta.add(step);var box=p.getBoundingBox().move(next);
                var pos=net.minecraft.core.BlockPos.containing(p.position().add(next));
                if(!p.level().hasChunkAt(pos) || !p.isWithinRestriction(pos) || !p.level().getWorldBorder().isWithinBounds(box))break;
                if(k>=0 && (nav.unsafe(box) || nav.crosses(next) || jumpIntersects(p,tick,delta,next)))break;
                if(!p.level().noCollision(p,box)){
                    if(step.y>=0 || !p.level().noCollision(p,p.getBoundingBox().move(next.x,delta.y,next.z)))break;
                    if(k>=0 && !PlayerMobCover.viable(p,nav,pos.above()))break;
                    double loss=p.estimatedLandingLoss(fall);
                    if(k<0)base=best=loss;
                    else if(loss<best){best=loss;chosen=dir;}
                    break;
                }
                if(step.y<0)fall-=(float)step.y;else fall=0;
                delta=next;v=new Vec3(step.x*.91F,(step.y-gravity)*.98F,step.z*.91F);
            }
            if(!Double.isFinite(base) || best<=0)break;
        }
        if(Double.isFinite(base) && base>0 && cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(p))
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(p,"落点比较",base,best,chosen.toString());
        return chosen;
    }
    // 对比当前惯性与两种可用转向的实际轨迹。只改变输入，空中不消耗地面闪避的响应记录。
    private Vec3 airborneEvasion(PlayerMobServant mob,PlayerMobHazards nav){
        if(airborne.isEmpty() || mob.isInWater() || mob.isInLava() || mob.isNoGravity() || mob.onClimbable() || mob.isFallFlying())return Vec3.ZERO;
        Vec3 velocity=mob.getDeltaMovement();double g=mob.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
        Vec3 best=Vec3.ZERO,urgentLine=Vec3.ZERO;double bestLoss=Double.POSITIVE_INFINITY;
        for(int side:new int[]{0,1,-1}){
            Vec3 input=Vec3.ZERO,at=Vec3.ZERO,v=velocity;
            if(side!=0){
                var line=urgentLine;
                input=new Vec3(-line.z,0,line.x).normalize().scale(side);
                if(input.lengthSqr()==0)continue;
            }
            double loss=0;boolean unsafe=false;var hit=new java.util.HashSet<Integer>();
            for(int t=1;t<=DODGE_LOOKAHEAD.get();t++){
                Vec3 next=at.add(v).add(input.scale(.02F*.98F));var box=mob.getBoundingBox().move(next);
                if(!mob.level().noCollision(mob,box)){
                    if(side!=0 && (!mob.level().noCollision(mob,mob.getBoundingBox().move(next.x,at.y,next.z))
                            || !mob.level().loadedAndEntityCanStandOn(net.minecraft.core.BlockPos.containing(box.getCenter().x,box.minY,box.getCenter().z),mob)))unsafe=true;
                    break;
                }
                if(side!=0 && (nav.unsafe(box) || !mob.isWithinRestriction(net.minecraft.core.BlockPos.containing(box.getCenter())) || !mob.level().getWorldBorder().isWithinBounds(box))){unsafe=true;break;}
                for(var shot:airborne){
                    if(shot.guarded() || t>=shot.points().length || hit.contains(shot.id()))continue;
                    var from=shot.points()[t-1].subtract(at);var to=shot.points()[t].subtract(next);var expanded=mob.getBoundingBox().inflate(shot.margin());
                    if(expanded.contains(from)||expanded.contains(to)||expanded.clip(from,to).isPresent() || t==shot.points().length-1 && shot.splash()>0 && mob.getBoundingBox().distanceToSqr(to)<=shot.splash()*shot.splash()){
                        if(side==0 && hit.isEmpty())urgentLine=shot.points()[t].subtract(shot.points()[t-1]);
                        hit.add(shot.id());loss+=shot.damage();
                    }
                }
                at=next;v=new Vec3((v.x+input.x*.02F*.98F)*.91F,(v.y-g)*.98F,(v.z+input.z*.02F*.98F)*.91F);
            }
            if(side==0 && hit.isEmpty())return Vec3.ZERO;
            if(!unsafe && loss<bestLoss){bestLoss=loss;best=input;}
        }
        mob.projectileDangerUntil=mob.tickCount+1;
        if(cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob))cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"腾空避险",best.toString(),bestLoss);
        return best;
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
        if (v.dot(offset)<=0 && power.dot(offset)<=0 && !(p instanceof WitherBolt && mob.getBoundingBox().inflate(.3F).contains(pos))) return null;
        var flight=ProjectileForecast.travel(pos,v,power,drag,gravity,DODGE_LOOKAHEAD.get(),(from,to)->{
            var hit=mob.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            return hit.getType()==HitResult.Type.MISS ? null : hit.getLocation();
        });
        Vec3[] path=flight.points();
        boolean impact=flight.impact();
        // 1.20.1 AbstractHurtingProjectile → ProjectileUtil.getEntityHitResult 默认扩张目标箱 0.3F。
        double margin=p instanceof WitherBolt?.3F:Math.max(p.getBbWidth()/2,mob.getPickRadius());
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
        if(time>0 && !guarded)mob.projectileDangerUntil=mob.tickCount;
        if(time>0 && cn.blockforge.generated.goetysupreme.entity.BattleTrace.enabled(mob))
            cn.blockforge.generated.goetysupreme.entity.BattleTrace.event(mob,"弹道预警",p.getId(),net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(p.getType()).toString(),time,damage,guarded,preview.splash());
        return new ProjectileForecast.Shot(p.getId(),path,margin,preview.splash(),damage,guarded);
    }
}
