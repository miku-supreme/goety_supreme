package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.utils.MobUtil;
import java.util.*;
import cn.blockforge.generated.goetysupreme.data.SquadBook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

    private static SquadBook.Team roster(SquadBook book,LivingEntity e){
        var captain=book.leading(e.getUUID());
        return captain==null?book.assigned(e.getUUID()):captain;
    }

    static void assign(PlayerMobServant self,LivingEntity target) {
        if(!(self.level() instanceof ServerLevel level))return;
        var book=SquadBook.get(level);
        var flag=roster(book,self);
        double range=self.getAttributeValue(Attributes.FOLLOW_RANGE);
        boolean raid=PlayerMobBattlefield.leader(target);
        // 用同一个主目标建立战斗圈，避免分处首领两侧的队友各自数出不同的人数。
        var nearby=PlayerMobBattlefield.around(level,target,range);
        List<PlayerMobServant> team=new ArrayList<>();
        Set<LivingEntity> friends=new HashSet<>();
        friends.add(self);
        // 名册只按 UUID 查询本维度已加载成员，参战资格和永久归属分开。
        List<Mob> candidates=nearby;
        if(flag!=null){
            candidates=new ArrayList<>();
            var ids=new ArrayList<>(flag.roster());ids.add(flag.captain);
            for(var id:ids)if(level.getEntity(id) instanceof Mob m && m.isAlive())candidates.add(m);
        }
        for(Mob ally:candidates) {
            if(ally==self || !ally.isAlive() || !sameOwner(self,ally) || roster(book,ally)!=flag)continue;
            if(ally.distanceToSqr(target)>range*range && !(ally instanceof PlayerMobServant p && p.tactics.fighting(target) && p.tactics.kiting()))continue;
            if(ally instanceof PlayerMobServant p && (p.tactics.regrouping() || p.tactics.otherBattle(target)))continue;
            if(ally.getTarget()!=null && ally.getTarget().isAlive() && (ally.getTarget()==target
                    || ally.getTarget().distanceToSqr(target)<=16*16 && !PlayerMobBattlefield.leader(ally.getTarget()))
                    || ally instanceof PlayerMobServant p && p.tactics.fighting(target)) friends.add(ally);
        }
        int existing=0,area=0,enemies=1;
        List<PlayerMobServant> fighters=new ArrayList<>();
        for(LivingEntity ally:friends) {
            if(ally instanceof PlayerMobServant p) {
                team.add(p);
                var profile=p.tactics.profile();
                if(profile.caster()) { if(profile.area()) area++;continue; }
                if(profile.melee() && p.distanceToSqr(target)<=range*range && !p.isStaying() && !p.isPassenger() && !p.eatingBite && !p.fleeEatActive
                        && p.getHealth()>p.getMaxHealth()*0.5F && !p.isUnderPanicEscape() && !p.tactics.recovering()) fighters.add(p);
            } else if(ally instanceof Mob m && m.getTarget()!=null && !(m.getMainHandItem().getItem() instanceof ProjectileWeaponItem)
                    && (m.swinging || m.isWithinMeleeAttackRange(m.getTarget()))) existing++;
        }
        for(Mob e:nearby) if(e!=target && !friends.contains(e) && self.isValidCombatTargetForGoal(e)
                && (friends.contains(e.getTarget()) || e.getTarget()!=null && e.getTarget()==self.getTrueOwner()
                || e.distanceToSqr(target)<36 && MobUtil.isOwnedTargetable(self,e))) enemies++;
        // 四人才能建立战斗组；同一场战斗减员时延续，独自作战时不能只跑不打。
        boolean established=team.stream().anyMatch(p->p.tactics.fighting(target));
        var owner=raid?PlayerMobBattlefield.participant(self,target):null;
        LivingEntity boss=(friends.size()>=4 || (flag!=null || established || owner!=null) && friends.size()>1) && raid ? target : null;
        for(var p:team)p.tactics.trackBoss(boss);
        fighters.removeIf(p->p.tactics.kiting());
        // 已有远程主攻可以持续输出时，优先把确实打不到首领的纯近战调去清杂。
        boolean reserveNeeded=boss!=null && team.stream().anyMatch(p->!p.tactics.kiting()
                && !p.tactics.recovering() && (p.tactics.profile().ranged() || p.tactics.profile().caster()));
        Set<PlayerMobServant> reserves=new HashSet<>();
        if(reserveNeeded)for(var p:fighters)if(p.tactics.limited(target)
                && p.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav && nav.preferRange(target))reserves.add(p);
        int slots=demand(boss==null?friends.size():Math.max(4,friends.size()),enemies,fighters.size(),existing,area);
        int cleaners=slots;
        if(!reserves.isEmpty() && enemies>1){cleaners=Math.max(1,cleaners);slots=Math.max(slots,cleaners);}
        // 单个首领也要有人接敌；已有前排或没有合适武器时不硬凑。
        if(boss!=null && existing==0 && !fighters.isEmpty())slots=Math.max(1,slots);
        fighters.sort(Comparator.comparing((PlayerMobServant p)->!reserves.contains(p))
                .thenComparing(Comparator.comparingDouble((PlayerMobServant p)->p.getHealth()+p.getAbsorptionAmount()
                -PlayerMobArmor.estimate(p,p.damageSources().mobAttack(target),p.getMaxHealth())).reversed())
                .thenComparing(p->!p.tactics.profile().shield()).thenComparing(p->!p.tactics.profile().sword())
                .thenComparing(p->!p.tactics.front()).thenComparingDouble(p->p.distanceToSqr(target)).thenComparing(Entity::getUUID));
        team.sort(Comparator.comparing(Entity::getUUID));
        PlayerMobServant main=null;
        Vec3 sum=Vec3.ZERO; int count=0;
        if(boss!=null){
            for(var p:team){
                if(p.tactics.kiting() || p.tactics.recovering() || p.isStaying() || p.isPassenger()
                        || p.distanceToSqr(target)>range*range || p.getPriorityTarget()!=null && p.getPriorityTarget()!=target)continue;
                sum=sum.add(p.position());count++;
                if(target instanceof Mob m && m.getTarget()==p && PlayerMobBattlefield.heavy(target) && team.size()>1)continue;
                if(p.tactics.profile().caster() || !p.tactics.canPressure(target))continue;
                if(main==null || (reserves.contains(p)!=reserves.contains(main)?!reserves.contains(p):betterStriker(p,main,target)))main=p;
            }
            // 仅剩正面承伤者有输出能力时也保留主攻；真正紧急撤离时不强派。
            if(main==null && target instanceof Mob enemy && enemy.getTarget() instanceof PlayerMobServant p && fighters.contains(p)
                    && !p.tactics.recovering() && p.tactics.canPressure(target) && (p.getPriorityTarget()==null || p.getPriorityTarget()==target))main=p;
            if(main!=null) {
                fighters.remove(main);
                if(!main.tactics.profile().ranged())slots=cleaners;
            }
        }
        if(owner!=null && target instanceof Mob m && m.getTarget()!=owner){sum=sum.add(owner.position());count++;}
        Vec3 center=count==0?target.position():sum.scale(1D/count);
        for(int i=0;i<team.size();i++) {
            var p=team.get(i);int rank=fighters.indexOf(p);
            p.tactics.assign(p==main || rank>=0 && rank<slots, rank>=0 && rank<cleaners, i,team.size());
            p.tactics.strategy(main,center,flag==null?null:flag.id);
        }
    }
    private static boolean betterStriker(PlayerMobServant p,PlayerMobServant current,LivingEntity boss){
        if(p.tactics.inRangeNow(boss)!=current.tactics.inRangeNow(boss))return p.tactics.inRangeNow(boss);
        if(p.hasLineOfSight(boss)!=current.hasLineOfSight(boss))return p.hasLineOfSight(boss);
        if(p.dangerLevel()!=current.dangerLevel())return p.dangerLevel()<current.dangerLevel();
        if(p.tactics.striker()!=current.tactics.striker())return p.tactics.striker();
        if(p.tactics.profile().ranged()!=current.tactics.profile().ranged())return p.tactics.profile().ranged();
        return p.distanceToSqr(boss)<current.distanceToSqr(boss);
    }
}
