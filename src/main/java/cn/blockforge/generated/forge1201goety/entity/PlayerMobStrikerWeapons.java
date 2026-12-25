package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.ai.MeleeTiming;
import cn.blockforge.generated.goetysupreme.config.SupremeMobsConfig;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** 仅预估，不试打、不改装备属性、不触发伤害事件。 */
final class PlayerMobStrikerWeapons {
    record Score(double perTick, double hit) implements Comparable<Score> {
        @Override public int compareTo(Score other){
            int cmp=Double.compare(perTick,other.perTick);
            return cmp==0?Double.compare(hit,other.hit):cmp;
        }
    }
    static Score score(double hit,double speed,int window){
        int interval=MeleeTiming.interval(speed);
        return new Score(interval==Integer.MAX_VALUE?0:hit/Math.max(interval,window),hit);
    }
    private final PlayerMobServant mob;
    private final LivingEntity target;
    private final int window;
    private final int defense;
    private final AttributeInstance damage,speed;

    PlayerMobStrikerWeapons(PlayerMobServant mob, LivingEntity target){
        this.mob=mob;this.target=target;
        damage=withoutHand(Attributes.ATTACK_DAMAGE);speed=withoutHand(Attributes.ATTACK_SPEED);
        defense=EnchantmentHelper.getDamageProtection(target.getArmorSlots(),mob.damageSources().mobAttack(mob));
        window=target instanceof AbstractGreenSmith?AbstractGreenSmith.HURT_INVULNERABLE_TICKS:
                target instanceof AbstractWitherWarlord?Math.max(10,SupremeMobsConfig.WITHER_WARLORD_INVULN_TICKS.get()):
                target instanceof Apostle?Math.max(10,MobsConfig.BossInvulnerabilityTime.get()):10;
    }
    private AttributeInstance withoutHand(Attribute attr){
        var copy=new AttributeInstance(attr,ignored->{});
        copy.replaceFrom(mob.getAttribute(attr));
        for(var mod:mob.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND).get(attr))copy.removeModifier(mod.getId());
        return copy;
    }
    private static double equipped(AttributeInstance base,ItemStack item){
        var copy=new AttributeInstance(base.getAttribute(),ignored->{});
        copy.replaceFrom(base);
        for(var mod:item.getAttributeModifiers(EquipmentSlot.MAINHAND).get(base.getAttribute())){
            copy.removeModifier(mod.getId());copy.addTransientModifier(mod);
        }
        return copy.getValue();
    }
    Score evaluate(ItemStack item){
        double raw=equipped(damage,item);
        if(mob.shouldAttemptJumpAttack(target,item))raw*=1.5D;
        float hit=(float)raw+EnchantmentHelper.getDamageBonus(item,target.getMobType());
        if(target instanceof AbstractGreenSmith smith){
            hit=AbstractGreenSmith.applyDamageCap(hit);
            if(smith.isFieldActive())hit*=Math.max(.05F,.2F-smith.soulJarUpgrades*AbstractGreenSmith.SOUL_JAR_FIELD_REDUCTION_PER_LEVEL);
        } else if(target instanceof AbstractWitherWarlord)hit=AbstractWitherWarlord.applyDamageCap(hit);
        else if(target instanceof Apostle apostle){
            if(apostle.isInNether())hit*=1-MobsConfig.ApostleNetherDamageReduction.get()/100F;
            if(!target.level().getNearbyPlayers(net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat()
                    .selector(com.Polarice3.Goety.utils.MobUtil.NO_CREATIVE_OR_SPECTATOR),target,target.getBoundingBox().inflate(32)).isEmpty())hit/=2;
            if(item.getEnchantmentLevel(Enchantments.SMITE)>0)hit*=1-MobsConfig.ApostleSmiteDamageReduction.get()/100F;
        }
        hit=CombatRules.getDamageAfterAbsorb(hit,target.getArmorValue(),(float)target.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        hit=CombatRules.getDamageAfterMagicAbsorb(hit,defense);
        if(target instanceof Apostle)hit=Math.min(hit,AttributesConfig.ApostleDamageCap.get().floatValue());
        return score(Math.max(0,hit),equipped(speed,item),window);
    }
}
