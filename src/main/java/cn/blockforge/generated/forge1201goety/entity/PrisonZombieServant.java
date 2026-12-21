package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;

public final class PrisonZombieServant extends ZombieServant {
    public PrisonZombieServant(EntityType<? extends PrisonZombieServant> type,Level level){super(type,level);}
    @Override protected boolean isSunSensitive(){return false;}
    // 保留独立注册的基础属性，避免上游用普通僵尸仆从配置覆盖。
    @Override public void setConfigurableAttributes(){}
    @Override public boolean doHurtTarget(Entity target){return PrisonZombie.slow(this,target,super.doHurtTarget(target));}
}
