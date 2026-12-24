package cn.blockforge.generated.goetysupreme.entity;
import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import cn.blockforge.generated.goetysupreme.compat.SakuraGearCompat;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.*;

/** 按当前弹道和射击周期比较，修补和耐久不算输出。 */
final class PlayerMobRangedWeaponEvaluator {
    static double power(ItemStack s){
        int n=s.getItem() instanceof BowItem?s.getEnchantmentLevel(Enchantments.POWER_ARROWS):0;
        return n>0?(n+1)*.5D:0;
    }
    record Score(boolean ready,double rate,int control,int fire) implements Comparable<Score>{
        public int compareTo(Score other){
            int c=Boolean.compare(ready,other.ready);
            if(c==0)c=Double.compare(rate,other.rate);
            if(c==0)c=Integer.compare(control,other.control);
            if(c==0)c=Integer.compare(fire,other.fire);
            return c;
        }
    }
    private int line=1,spread=1;
    private final LivingEntity target;
    private final double bonus;
    PlayerMobRangedWeaponEvaluator(PlayerMobServant mob,LivingEntity target){
        this.target=target;
        bonus=mob.getSummonPotency()*PlayerMobServant.POTENCY_RANGED_DAMAGE_BONUS;
        Vec3 start=mob.getEyePosition(),end=target.getBoundingBox().getCenter(),delta=end.subtract(start);
        boolean left=false,right=false;
        for(var e:mob.level().getEntitiesOfClass(Mob.class,new AABB(start,end).inflate(3),
                e->e!=target && e!=mob && mob.isValidCombatTargetForGoal(e) && (mob.isHostileTowardServant(e)
                        || com.Polarice3.Goety.utils.MobUtil.isOwnedTargetable(mob,e)) && mob.hasLineOfSight(e))){
            AABB box=e.getBoundingBox();
            if(box.clip(start,end).isPresent())line++;
            if(box.clip(start,start.add(delta.yRot((float)Math.toRadians(10)))).isPresent())left=true;
            if(box.clip(start,start.add(delta.yRot((float)Math.toRadians(-10)))).isPresent())right=true;
        }
        spread+=(left?1:0)+(right?1:0);
    }
    Score score(ItemStack s){
        double arrow=(PlayerMobServantConfig.BOW_DAMAGE.get()+bonus)*PlayerMobServant.ARROW_REFERENCE_SPEED;
        if(s.getItem() instanceof BowItem){
            int ticks=SakuraGearCompat.isCrystalBow(s)?SakuraGearCompat.BOW_OVERCHARGE_TICKS:20;
            int punch=target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)>=1?0:s.getEnchantmentLevel(Enchantments.PUNCH_ARROWS);
            return new Score(false,(arrow+power(s)*PlayerMobServant.ARROW_REFERENCE_SPEED)/(ticks+1),punch,
                    target.fireImmune() || target.isOnFire()?0:s.getEnchantmentLevel(Enchantments.FLAMING_ARROWS));
        }
        if(s.getItem() instanceof CrossbowItem){
            int hits=Math.max(Math.min(line,1+s.getEnchantmentLevel(Enchantments.PIERCING)),s.getEnchantmentLevel(Enchantments.MULTISHOT)>0?spread:1);
            return new Score(CrossbowItem.isCharged(s),arrow*hits/(CrossbowItem.getChargeDuration(s)+5+2),0,0);
        }
        return new Score(false,(PlayerMobServantConfig.TRIDENT_THROW_DAMAGE.get()+bonus)/Math.max(1,PlayerMobServantConfig.TRIDENT_THROW_INTERVAL.get()),0,0);
    }
}
