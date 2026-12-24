package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.utils.MobUtil;
import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ProjectileWeaponItem;

/** 同主、同一交战圈的稳定快照。其他种类仆从只观察，不写入其目标或装备。 */
final class PlayerMobSquadTactics {
    static int demand(int allies,int enemies,int capable,int existing,int area) {
        if(allies<4 || enemies<3 || capable==0)return 0;
        int desired=enemies>=allies ? Math.max(1,(capable+1)/2) : 1;
        return Math.max(0,Math.max(1,desired-area)-existing);
    }

    static boolean sameOwner(PlayerMobServant self,LivingEntity other){
        if(self==other)return true;
        if(self.getOwnerId()==null)return false;
        if(other instanceof PlayerMobServant ally)return self.getOwnerId().equals(ally.getOwnerId());
        LivingEntity owner=MobUtil.getOwner(other);
        return owner!=null && (self.getOwnerId().equals(owner.getUUID())
                || owner instanceof PlayerMobServant p && self.getOwnerId().equals(p.getOwnerId()));
    }

    static void assign(PlayerMobServant self,LivingEntity target) {
        var nearby=self.level().getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(16),Mob::isAlive);
        List<PlayerMobServant> team=new ArrayList<>();
        Set<LivingEntity> friends=new HashSet<>();
        friends.add(self);
        for(Mob ally:nearby) if(ally.getTarget()!=null && ally.getTarget().isAlive() && sameOwner(self,ally)
                && (ally.getTarget()==target || ally.getTarget().distanceToSqr(target)<=16*16)) friends.add(ally);
        int existing=0,area=0,enemies=1;
        List<PlayerMobServant> fighters=new ArrayList<>();
        for(LivingEntity ally:friends) {
            if(ally instanceof PlayerMobServant p) {
                team.add(p);
                var profile=p.tactics.profile();
                if(profile.caster()) { if(profile.area()) area++;continue; }
                if(profile.melee() && !p.isStaying() && !p.isPassenger() && !p.eatingBite && !p.fleeEatActive
                        && p.getHealth()>p.getMaxHealth()*0.5F && !p.isUnderPanicEscape() && !p.tactics.recovering()) fighters.add(p);
            } else if(ally instanceof Mob m && m.getTarget()!=null && !(m.getMainHandItem().getItem() instanceof ProjectileWeaponItem)
                    && (m.swinging || m.isWithinMeleeAttackRange(m.getTarget()))) existing++;
        }
        for(Mob e:nearby) if(e!=target && !friends.contains(e) && self.isValidCombatTargetForGoal(e)
                && (friends.contains(e.getTarget()) || e.getTarget()!=null && e.getTarget()==self.getTrueOwner()
                || e.distanceToSqr(target)<36 && MobUtil.isOwnedTargetable(self,e))) enemies++;
        int slots=demand(friends.size(),enemies,fighters.size(),existing,area);
        fighters.sort(Comparator.comparingDouble((PlayerMobServant p)->p.getHealth()+p.getAbsorptionAmount()
                -PlayerMobArmor.estimate(p,p.damageSources().mobAttack(target),p.getMaxHealth())).reversed()
                .thenComparing(p->!p.tactics.profile().shield()).thenComparing(p->!p.tactics.profile().sword())
                .thenComparing(p->!p.tactics.front()).thenComparingDouble(p->p.distanceToSqr(target)).thenComparing(Entity::getUUID));
        team.sort(Comparator.comparing(Entity::getUUID));
        for(int i=0;i<team.size();i++) {
            var p=team.get(i);int rank=fighters.indexOf(p);
            p.tactics.assign(rank>=0 && rank<slots, i,team.size());
        }
    }
}
