package com.Polarice3.Goety.common.entities.ally.undead.skeleton;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class WitherSkeletonServant extends Summoned {
    public WitherSkeletonServant(EntityType<? extends Summoned> type, Level level) {
        super(type, level);
    }
}
