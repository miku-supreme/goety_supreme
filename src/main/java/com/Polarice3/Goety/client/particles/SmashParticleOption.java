package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.utils.ColorUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class SmashParticleOption implements ParticleOptions {
    public SmashParticleOption(ColorUtil color, float width, int lifespan) {
    }

    public SmashParticleOption(ColorUtil color, float width, float height, int lifespan) {
    }

    public SmashParticleOption(ColorUtil color, float width, float height, float speed, int lifespan) {
    }

    @Override
    public ParticleType<?> getType() {
        return null;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
    }

    @Override
    public String writeToString() {
        return "";
    }
}
