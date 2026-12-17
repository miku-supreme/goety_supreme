package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.wild.BlossomSpell;
import com.Polarice3.Goety.common.magic.spells.wild.PoisonDartSpell;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** 只调整施法角度；保留上游 shootFromRotation 的原速、附魔、随机散射和施法者惯性。 */
public final class SpellArc {
    private SpellArc() {}
    public static boolean supports(ISpell spell){return spell instanceof BlossomSpell || spell instanceof PoisonDartSpell;}
    public static Vec3 find(LivingEntity caster,LivingEntity target,ISpell spell,SpellStat stats){
        boolean thorn=spell instanceof BlossomSpell;
        float speed=stats.getVelocity();
        if(thorn || WandUtil.enchantedFocus(caster))speed+=WandUtil.getLevels(ModEnchantments.VELOCITY.get(),caster)/3F;
        return find(caster,target,speed,thorn?0.03F:BallisticAim.ARROW_GRAVITY);
    }
    public static Vec3 find(LivingEntity caster,LivingEntity target,double speed,double gravity){
        if(target==null || !target.isAlive() || speed<=0)return null;
        Vec3 origin=caster.getEyePosition().add(0,-0.1,0);
        Vec3 inherited=caster.getDeltaMovement().multiply(1,caster.onGround()?0:1,1);
        Vec3 center=target.getBoundingBox().getCenter();
        double drag=caster.isUnderWater() && gravity!=BallisticAim.ARROW_GRAVITY?0.8F:BallisticAim.ARROW_DRAG;
        Vec3 v=solve(origin,center,target.getDeltaMovement(),inherited,speed,gravity,drag);
        if(v==null)return null;
        Vec3 pos=origin,motion=v.add(inherited);
        for(int i=1;i<=60;i++) {
            Vec3 next=pos.add(motion);
            var box=target.getBoundingBox().move(BallisticAim.leadOffset(target,i));
            var intercept=box.clip(pos,next);
            if(caster.level().clip(new ClipContext(pos,intercept.orElse(next),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,caster)).getType()!=HitResult.Type.MISS)return null;
            if(box.contains(pos)||intercept.isPresent())return v;
            pos=next;motion=motion.scale(drag).add(0,-gravity,0);
        }
        return null;
    }
    static Vec3 solve(Vec3 from,Vec3 center,Vec3 lead,Vec3 inherited,double speed,double g,double drag){
        double sum=0,drop=0;
        for(int n=1;n<=60;n++) {
            double next=sum*drag+1;
            for(int step=1;step<=4;step++) {
                double part=step/4.0, s=sum+(next-sum)*part;
                Vec3 delta=center.add(BallisticAim.leadOffset(lead,n-1+part)).subtract(from);
                Vec3 needed=delta.add(0,drop+g*sum*part,0).scale(1/s).subtract(inherited);
                if(needed.lengthSqr()<=speed*speed)return needed.normalize().scale(speed);
            }
            drop+=g*sum;sum=next;
        }
        return null;
    }
    public static void face(LivingEntity caster,Vec3 v){
        caster.setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));
        caster.setXRot((float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance())));
        caster.setYHeadRot(caster.getYRot());
    }
}
