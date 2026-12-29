package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.world.entity.LivingEntity;

/** 与 Goety 死灵法师一致：12 格站位，连续 5 刻可见。施法期间仍保留视线历史。 */
final class CasterStance {
    private int targetId, seen;

    void observe(Summoned mob){
        if(mob.level().isClientSide)return;
        var target=mob.getTarget();
        // aiStep 的起点可能仍保留上刻 Sensing 缓存，不能拿它给新一刻累加可见时间。
        if(target==null || !target.isAlive() || !mob.hasLineOfSight(target)){
            seen=0;
            return;
        }
        seen=targetId==target.getId()?Math.min(5,seen+1):1;
        targetId=target.getId();
    }

    boolean inPosition(Summoned mob,LivingEntity target){
        return mob.distanceToSqr(target)<=12D*12D && target.getId()==targetId && seen>=5;
    }

    void update(Summoned mob,LivingEntity target,boolean hold){
        if(hold || mob.isStaying() || inPosition(mob,target)){
            mob.getNavigation().stop();
        }else if((mob.distanceToSqr(target)>12D*12D || seen==0 || targetId!=target.getId())
                && (mob.getNavigation().isDone() || !target.blockPosition().equals(mob.getNavigation().getTargetPos()))){
            mob.getNavigation().moveTo(target,1D);
        }
    }
}
