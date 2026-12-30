package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.common.entities.projectiles.SpellHurtingProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** 仅对仆从本次施法产生的直射弹预判，不碰普通弓弩、分裂副弹及存档读取。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class ServantSpellLead {
    private ServantSpellLead(){}
    private static final Set<String> BOLTS=Set.of("SoulBolt","WitherBolt","NecroBolt","PoisonBolt","MagicBolt","VoidBolt","SharpSoulBolt");
    private static final class Inertia {
        static final java.lang.reflect.Method METHOD=net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(AbstractHurtingProjectile.class,"m_6884_");
    }
    @SubscribeEvent public static void launch(EntityJoinLevelEvent event){
        if(event.getLevel().isClientSide() || event.loadedFromDisk() || !(event.getEntity() instanceof SpellHurtingProjectile bolt)
                || !BOLTS.contains(bolt.getClass().getSimpleName()) || !(bolt.getOwner() instanceof PlayerMobServant caster)
                || PlayerMobWandFocusContext.forCaster(caster)==null)return;
        LivingEntity target=caster.getTarget();
        if(target==null||target.level()!=event.getLevel()||!caster.isValidCombatTargetForGoal(target)||target.isSpectator())return;
        Vec3 power=new Vec3(bolt.xPower,bolt.yPower,bolt.zPower),motion=bolt.getDeltaMovement();
        if(target.getDeltaMovement().lengthSqr()==0 || (motion.lengthSqr()==0 && power.lengthSqr()==0))return;
        double inertia;
        try{inertia=((Number)Inertia.METHOD.invoke(bolt)).doubleValue();}
        catch(ReflectiveOperationException|LinkageError ex){return;}
        Vec3 from=bolt.position(),center=target.getBoundingBox().getCenter();
        var path=new Path(target);
        Vec3 aim=ProjectileIntercept.moving(from,center,path::at,motion.length(),power.length(),inertia);
        if(aim==null || aim.distanceToSqr(from)<1e-8 || target.level().clip(new ClipContext(from,aim,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,caster)).getType()!=HitResult.Type.MISS)return;
        // 旋转整个发射向量保留原来的散布和速度；不修改原始弹体生命周期及伤害。
        Vec3 forward=bolt.getClass().getSimpleName().equals("SharpSoulBolt")?caster.getViewVector(1).normalize():power.lengthSqr()>0?power.normalize():motion.normalize();
        Vec3 desired=aim.subtract(from).normalize();
        if(forward.dot(desired)<=0)return;
        var turn=new org.joml.Quaternionf().rotationTo(forward.toVector3f(),desired.toVector3f());
        if(power.lengthSqr()>0){var v=new Vec3(turn.transform(power.toVector3f())).normalize().scale(power.length());bolt.xPower=v.x;bolt.yPower=v.y;bolt.zPower=v.z;}
        if(motion.lengthSqr()>0)bolt.setDeltaMovement(new Vec3(turn.transform(motion.toVector3f())).normalize().scale(motion.length()));
    }
    public static final class Path {
        private final LivingEntity target;
        private final boolean fall,knocked;
        private final double gravity;
        private Vec3 velocity;
        private final ArrayList<Vec3> points=new ArrayList<>();
        private boolean grounded,stopped;
        public Path(LivingEntity target){
            this.target=target;velocity=target.getDeltaMovement();grounded=target.onGround();
            knocked=target.hurtTime>0 && (velocity.y>0 || !grounded || velocity.horizontalDistance()>BallisticAim.MAX_LEAD_SPEED);
            fall=!target.isNoGravity() && !target.isFallFlying() && !target.isInWater() && !target.isInLava()
                    && !(target instanceof FlyingMob) && !(target instanceof net.minecraft.world.entity.player.Player p && p.getAbilities().flying);
            var attr=target.getAttribute(ForgeMod.ENTITY_GRAVITY.get());gravity=attr==null?.08D:attr.getValue();points.add(Vec3.ZERO);
        }
        public Vec3 at(int tick){
            if(!knocked && grounded)return BallisticAim.leadOffset(target,tick);
            if(!fall)return BallisticAim.capHorizontalSpeed(velocity).scale(tick);
            while(!stopped && points.size()<=tick){
                Vec3 previous=points.get(points.size()-1);var bounds=target.getBoundingBox().move(previous);
                if(!target.level().hasChunkAt(BlockPos.containing(bounds.getCenter().add(velocity)))){stopped=true;break;}
                Vec3 move=Entity.collideBoundingBox(target,velocity,bounds,target.level(),List.of());
                points.add(previous.add(move));
                boolean floor=velocity.y<0 && Math.abs(move.y-velocity.y)>1e-7;
                double drag=.91F;
                if(floor){var pos=BlockPos.containing(bounds.getCenter().x+move.x,bounds.minY+move.y-.5D,bounds.getCenter().z+move.z);drag*=target.level().getBlockState(pos).getFriction(target.level(),pos,target);}
                velocity=new Vec3(Math.abs(move.x-velocity.x)>1e-7?0:move.x*drag,floor?0:(move.y-gravity)*.98F,Math.abs(move.z-velocity.z)>1e-7?0:move.z*drag);
                if(floor && velocity.horizontalDistanceSqr()<1e-6)stopped=true;
                if(floor)velocity=velocity.with(net.minecraft.core.Direction.Axis.Y,-gravity*.98F);
            }
            return points.get(Math.min(tick,points.size()-1));
        }
    }
}
