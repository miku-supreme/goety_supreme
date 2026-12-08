package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.utils.ColorUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class WindBlowParticleOption implements ParticleOptions {

    private final ColorUtil color;
    private final int width;
    private final float height;

    public WindBlowParticleOption(ColorUtil color, int width, float height) {
        this.color = color;
        this.width = width;
        this.height = height;
    }

    public WindBlowParticleOption(ColorUtil color, int width, float height, int life) {
        this(color, width, height);
    }

    @Override
    public ParticleType<?> getType() {
        return null;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.color == null ? 1.0F : this.color.red);
        buffer.writeFloat(this.color == null ? 1.0F : this.color.green);
        buffer.writeFloat(this.color == null ? 1.0F : this.color.blue);
        buffer.writeInt(this.width);
        buffer.writeFloat(this.height);
    }

    @Override
    public String writeToString() {
        return "goety:wind_blow";
    }
}
