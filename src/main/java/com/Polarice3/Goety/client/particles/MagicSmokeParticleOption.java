package com.Polarice3.Goety.client.particles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class MagicSmokeParticleOption implements ParticleOptions {

    public int colorFrom;
    public int colorTo;
    public int duration;
    public float size;
    public float gravity;

    public MagicSmokeParticleOption(int colorFrom, int colorTo, int duration, float size) {
        this(colorFrom, colorTo, duration, size, 0.0F);
    }

    public MagicSmokeParticleOption(int colorFrom, int colorTo, int duration, float size, float gravity) {
        this.colorFrom = colorFrom;
        this.colorTo = colorTo;
        this.duration = duration;
        this.size = size;
        this.gravity = gravity;
    }

    @Override
    public ParticleType<?> getType() {
        return null;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
    }

    @Override
    public String writeToString() {
        return "goety:magic_smoke";
    }
}
