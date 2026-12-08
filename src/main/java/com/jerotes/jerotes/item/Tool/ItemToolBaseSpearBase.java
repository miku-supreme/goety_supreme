package com.jerotes.jerotes.item.Tool;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public class ItemToolBaseSpearBase {

    public boolean stabAttack(EquipmentSlot slot, Entity target, float damage,
            boolean hurt, boolean knockback, boolean dismount, LivingEntity attacker) {
        return false;
    }
}
