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
    /** 直射只解除AI额外的默认射程门槛，不改变弹体寿命或索敌半径。 */
    public static boolean direct(PlayerMobWandCasting.FocusEntry e){
        return switch(e.itemId()){
            case "goety:soul_bolt_focus","goety:magic_bolt_focus","goety_ladder:soul_cannon_spell_focus",
                    "goety_ladder:soulboltpro_spell_focus","goetyominous:sharp_soul_bolt_focus" -> true;
            default -> false;
        };
    }
    public static boolean supports(ISpell spell){
        if(spell instanceof BlossomSpell || spell instanceof PoisonDartSpell)return true;
        var type=spell.getClass();
        if(type.getName().startsWith("com.Polarice3.Goety.common.magic.spells."))return switch(type.getSimpleName()){
            case "IceSpikeSpell","MagmaSpell","SmackStoneSpell","VoidBombSpell","SwordSpell"->true;
            default->false;
        };
        return type.getName().equals("com.qiuyue.goetyominous.common.magic.spells.SoulBombSpell")
                || type.getName().equals("com.qiuyue.goetyominous.common.magic.spells.PoisonBallSpell");
    }
    public static Vec3 find(LivingEntity caster,LivingEntity target,PlayerMobWandCasting.FocusEntry entry,SpellStat stats){
        return fromOffset(caster,target,entry,stats,Vec3.ZERO);
    }
    public static Vec3 fromOffset(LivingEntity caster,LivingEntity target,PlayerMobWandCasting.FocusEntry entry,SpellStat stats,Vec3 offset){
        // 候选阶段尚未装入聚晶，显式绑定此次杖和实际附魔，避免取到上一发的速度。
        try(var ignored=PlayerMobWandFocusContext.use(caster,entry.wand(),entry.stack())){
            var spell=entry.spell();String name=spell.getClass().getSimpleName();
            float velocity=WandUtil.getLevels(ModEnchantments.VELOCITY.get(),caster);
            float speed=stats.getVelocity()+velocity/3F;
            double gravity=0.03F;
            Vec3 origin=caster.getEyePosition().add(0,-.1,0);
            switch(name){
                case "SoulBombSpell"->{speed=1.4F+stats.getVelocity()+velocity*.2F;gravity=.15F;}
                case "PoisonBallSpell"->speed=1.5F+velocity*.1F;
                case "IceSpikeSpell"->{if(entry.rightStaff())speed*=1.5F;gravity=BallisticAim.ARROW_GRAVITY;}
                case "SwordSpell","PoisonDartSpell"->gravity=BallisticAim.ARROW_GRAVITY;
                case "VoidBombSpell"->{gravity=.025F;origin=caster.position().add(0,caster.getBbHeight()+1F,0);}
            }
            return findFrom(caster,target,speed,gravity,origin.add(offset));
        }
    }
    public static Vec3 find(LivingEntity caster,LivingEntity target,ISpell spell,SpellStat stats){
        boolean thorn=spell instanceof BlossomSpell;
        float speed=stats.getVelocity();
        if(thorn || WandUtil.enchantedFocus(caster))speed+=WandUtil.getLevels(ModEnchantments.VELOCITY.get(),caster)/3F;
        return find(caster,target,speed,thorn?0.03F:BallisticAim.ARROW_GRAVITY);
    }
    public static Vec3 find(LivingEntity caster,LivingEntity target,double speed,double gravity){
        return findFrom(caster,target,speed,gravity,caster.getEyePosition().add(0,-0.1,0));
    }
    private static Vec3 findFrom(LivingEntity caster,LivingEntity target,double speed,double gravity,Vec3 origin){
        if(target==null || !target.isAlive() || speed<=0)return null;
        Vec3 inherited=caster.getDeltaMovement().multiply(1,caster.onGround()?0:1,1);
        Vec3 center=target.getBoundingBox().getCenter();
        double drag=caster.isUnderWater() && gravity!=BallisticAim.ARROW_GRAVITY?0.8F:BallisticAim.ARROW_DRAG;
        var path=caster instanceof cn.blockforge.generated.goetysupreme.entity.PlayerMobServant && (!target.onGround() || target.hurtTime>0)
                ?new ServantSpellLead.Path(target):null;
        Vec3 v=solution(origin,center,target.getDeltaMovement(),inherited,speed,gravity,drag,false,path);
        if(v==null)return null;
        if(clear(caster,target,origin,inherited,v,gravity,drag,path))return v;
        Vec3 high=solution(origin,center,target.getDeltaMovement(),inherited,speed,gravity,drag,true,path);
        return high!=null && clear(caster,target,origin,inherited,high,gravity,drag,path)?high:null;
    }
    private static boolean clear(LivingEntity caster,LivingEntity target,Vec3 origin,Vec3 inherited,Vec3 v,double gravity,double drag,ServantSpellLead.Path path){
        Vec3 pos=origin,motion=v.add(inherited);
        for(int i=1;i<=60;i++) {
            Vec3 next=pos.add(motion);
            var box=target.getBoundingBox().move(path==null?BallisticAim.leadOffset(target,i):path.at(i));
            var intercept=box.clip(pos,next);
            if(caster.level().clip(new ClipContext(pos,intercept.orElse(next),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,caster)).getType()!=HitResult.Type.MISS)return false;
            if(box.contains(pos)||intercept.isPresent())return true;
            pos=next;motion=motion.scale(drag).add(0,-gravity,0);
        }
        return false;
    }
    static Vec3 solve(Vec3 from,Vec3 center,Vec3 lead,Vec3 inherited,double speed,double g,double drag){
        return solution(from,center,lead,inherited,speed,g,drag,false);
    }
    private static Vec3 solution(Vec3 from,Vec3 center,Vec3 lead,Vec3 inherited,double speed,double g,double drag,boolean high){
        return solution(from,center,lead,inherited,speed,g,drag,high,null);
    }
    private static Vec3 solution(Vec3 from,Vec3 center,Vec3 lead,Vec3 inherited,double speed,double g,double drag,boolean high,ServantSpellLead.Path path){
        Vec3 prev=null;
        double sum=0,drop=0;
        for(int n=1;n<=60;n++) {
            double next=sum*drag+1;
            for(int step=1;step<=4;step++) {
                double part=step/4.0, s=sum+(next-sum)*part;
                Vec3 delta=center.add(path==null?BallisticAim.leadOffset(lead,n-1+part):path.at(n-1).lerp(path.at(n),part)).subtract(from);
                Vec3 needed=delta.add(0,drop+g*sum*part,0).scale(1/s).subtract(inherited);
                boolean reachable=needed.lengthSqr()<=speed*speed;
                if((!high && reachable)||(high && !reachable && prev!=null && prev.lengthSqr()<=speed*speed)){
                    if(prev==null)return needed.normalize().scale(speed);
                    double a=prev.length(),b=needed.length();
                    return prev.lerp(needed,a==b?1:(speed-a)/(b-a)).normalize().scale(speed);
                }
                prev=needed;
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
