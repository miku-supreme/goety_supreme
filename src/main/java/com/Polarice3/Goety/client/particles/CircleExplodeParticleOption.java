package com.Polarice3.Goety.client.particles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class CircleExplodeParticleOption implements ParticleOptions {
    public CircleExplodeParticleOption(float red, float green, float blue, float size, int speed) {
    }

    @Override
    public ParticleType<CircleExplodeParticleOption> getType() {
        return null;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
    }

    @Override
    public String writeToString() {
        return "goety:circle_explode";
    }
}
