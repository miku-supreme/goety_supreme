package com.Polarice3.Goety.client.particles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class RisingCircleParticleOption implements ParticleOptions {
    private final int delay;

    public RisingCircleParticleOption(int delay) {
        this.delay = delay;
    }

    public int getDelay() {
        return this.delay;
    }

    @Override
    public ParticleType<RisingCircleParticleOption> getType() {
        return null;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.delay);
    }

    @Override
    public String writeToString() {
        return "goety:rising_circle";
    }
}
