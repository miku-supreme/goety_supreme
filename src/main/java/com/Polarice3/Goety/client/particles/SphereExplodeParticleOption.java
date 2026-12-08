package com.Polarice3.Goety.client.particles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class SphereExplodeParticleOption implements ParticleOptions {
    public SphereExplodeParticleOption(float red, float green, float blue, float size, int speed) {
    }

    @Override
    public ParticleType<SphereExplodeParticleOption> getType() {
        return null;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
    }

    @Override
    public String writeToString() {
        return "goety:sphere_explode";
    }
}
