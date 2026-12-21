package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

public final class PrisonZombie extends Zombie {
    public PrisonZombie(EntityType<? extends Zombie> type,Level level){super(type,level);}
    public static AttributeSupplier.Builder attributes(AttributeSupplier.Builder base){
        return base.add(Attributes.MAX_HEALTH,25).add(Attributes.ATTACK_DAMAGE,4).add(Attributes.MOVEMENT_SPEED,.25);
    }
    @Override protected boolean isSunSensitive(){return false;}
    static boolean slow(Mob attacker,Entity target,boolean hit){
        if(hit && !attacker.level().isClientSide && target instanceof LivingEntity living)
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),attacker);
        return hit;
    }
    @Override public boolean doHurtTarget(Entity target){return slow(this,target,super.doHurtTarget(target));}
}
