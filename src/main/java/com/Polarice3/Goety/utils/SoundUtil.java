package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public final class SoundUtil {

    public static void playNecromancerSummon(Entity entity) {
        if (!entity.isSilent()) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    ModSounds.NECROMANCER_SUMMON.get(), entity.getSoundSource(), 1.4F, 0.7F);
        }
    }

    public static void playSoulBolt(net.minecraft.world.entity.LivingEntity livingEntity) {
    }

    private SoundUtil() {
    }
}
