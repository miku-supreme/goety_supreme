package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.ai.MeleeTiming;
import cn.blockforge.generated.goetysupreme.util.BallisticAim;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;

/** 只读取当前保护状态；不修改受害者计时器。 */
public final class PlayerMobAttackValue {
    private PlayerMobAttackValue(){}
    public static int protection(LivingEntity target){
        int time=MeleeTiming.protection(target.invulnerableTime);
        if(target instanceof AbstractGreenSmith smith)return Math.max(time,smith.hurtInvulnerable);
        if(target instanceof AbstractWitherWarlord warlord)return Math.max(time,warlord.remainingHitProtection());
        if(target instanceof Apostle apostle)return apostle.isSettingUpSecond()?Integer.MAX_VALUE:
                Math.max(time,Math.max(apostle.moddedInvul,apostle.obsidianInvul));
        return time;
    }
    public static int meleeWait(PlayerMobServant mob,LivingEntity target){
        ItemStack item=mob.getMainHandItem();
        if(!item.isEmpty() && !BuiltInRegistries.ITEM.getKey(item.getItem()).getNamespace().equals("minecraft"))
            return MeleeTiming.protection(target.invulnerableTime);
        return protection(target);
    }
    public static boolean projectileArmor(LivingEntity target){
        return target instanceof AbstractWitherWarlord w && w.hasWitherArmor()
                || target instanceof net.minecraft.world.entity.boss.wither.WitherBoss vanilla && vanilla.isPowered();
    }
    public static boolean delayShot(PlayerMobServant mob, LivingEntity target){
        if(projectileArmor(target))return true;
        int wait=protection(target);
        ItemStack weapon=mob.getMainHandItem();
        if(wait<=0 || !BuiltInRegistries.ITEM.getKey(weapon.getItem()).getNamespace().equals("minecraft"))return false;
        if(weapon.getEnchantmentLevel(Enchantments.PIERCING)>0 || weapon.getEnchantmentLevel(Enchantments.MULTISHOT)>0)return false;
        double max=weapon.getItem() instanceof TridentItem?PlayerMobServant.TRIDENT_MAX_SPEED:PlayerMobServant.ARROW_MAX_SPEED;
        return BallisticAim.solveArrow(mob.getEyePosition(),target,BallisticAim.ARROW_MIN_SPEED,max).ticks()<wait;
    }
    public static boolean controlled(LivingEntity mob){
        return mob.isFullyFrozen() || mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                || mob.hasEffect(GoetyEffects.FREEZING.get()) || mob.hasEffect(GoetyEffects.SPASMS.get());
    }
    static boolean control(Mob enemy){
        if(CombatObservations.controller(enemy))return true;
        var id=BuiltInRegistries.ENTITY_TYPE.getKey(enemy.getType());
        if(enemy instanceof net.minecraft.world.entity.monster.Stray)return true;
        if(id.getNamespace().equals("goety") && switch(id.getPath()){
            case "cairn_necromancer","cairn_necromancer_servant","stray_servant" -> true;
            default -> false;
        })return true;
        LivingEntity victim=enemy.getTarget();
        return victim!=null && victim.getLastHurtByMob()==enemy && controlled(victim);
    }

    static final class Targets {
        private final PlayerMobServant self;
        private final Set<LivingEntity> claimed=new HashSet<>();
        private final List<AABB> covered=new ArrayList<>();
        private final List<Mob> nearby;
        private final boolean sweeping;
        Targets(PlayerMobServant mob,List<Mob> nearby){
            self=mob;this.nearby=nearby;sweeping=PlayerMobServant.canSweepWith(mob.getMainHandItem());
            for(Mob other:nearby)if(other instanceof PlayerMobServant p && p!=mob && p.isAlive()
                    && PlayerMobSquadTactics.sameOwner(mob,p) && !p.tactics.kiting() && !p.tactics.recovering()){
                var foe=p.getTarget();if(foe==null || !foe.isAlive())continue;
                claimed.add(foe);
                if(PlayerMobServant.canSweepWith(p.getMainHandItem()))covered.add(foe.getBoundingBox().inflate(1,.25,1));
            }
        }
        boolean occupied(LivingEntity foe){return claimed.contains(foe);}
        private boolean overlapping(LivingEntity foe){
            for(var box:covered)if(box.intersects(foe.getBoundingBox()))return true;
            return false;
        }
        int coverage(Mob foe){
            if(!sweeping || protection(foe)>0)return 0;
            int hits=0;AABB sweep=foe.getBoundingBox().inflate(1,.25,1);
            for(var e:nearby)if(e!=foe && e.isAlive() && sweep.intersects(e.getBoundingBox())
                    && self.isValidCombatTargetForGoal(e) && (e instanceof net.minecraft.world.entity.monster.Enemy || e.getTarget()==self)
                    && !claimed.contains(e) && !overlapping(e)
                    && protection(e)==0)hits++;
            return hits;
        }
        int overlap(Mob e){return occupied(e)?2:overlapping(e)?1:0;}
    }
}
