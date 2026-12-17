package cn.blockforge.generated.goetysupreme.client.particles;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 带颜色的嘴部声纹。
 * 结构照灾变（Cataclysm）下界合金巨兽的 {@code RoarParticleOptions}：
 * 颜色走 RGB 参数、{@link #getType()} 直接返回注册实例，不依赖构造时传入的 type。
 */
public record TintedRoarWaveOption(int r, int g, int b) implements ParticleOptions {
    public static void gray(net.minecraft.world.entity.LivingEntity mob) {
        if(!(mob.level() instanceof net.minecraft.server.level.ServerLevel server))return;
        var mouth=mob.getEyePosition().add(mob.getLookAngle().scale(mob.getBbWidth()*0.5)).add(0,-mob.getBbHeight()*0.10,0);
        var wave=new TintedRoarWaveOption(128,128,128);
        // 单个定向粒子包传体型，沿用原声纹的贴图和寿命，不改现有 RGB 包格式。
        for(var player:server.players())server.sendParticles(player,wave,true,mouth.x,mouth.y,mouth.z,0,mob.getBbHeight()/2,0,0,1);
    }

    public static final Codec<TintedRoarWaveOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("r").forGetter(TintedRoarWaveOption::r),
            Codec.INT.fieldOf("g").forGetter(TintedRoarWaveOption::g),
            Codec.INT.fieldOf("b").forGetter(TintedRoarWaveOption::b)
    ).apply(instance, TintedRoarWaveOption::new));

    public static final ParticleOptions.Deserializer<TintedRoarWaveOption> DESERIALIZER =
            new ParticleOptions.Deserializer<>() {

                @NotNull
                @Override
                public TintedRoarWaveOption fromCommand(@NotNull ParticleType<TintedRoarWaveOption> particleType,
                        @NotNull StringReader reader) throws CommandSyntaxException {
                    reader.expect(' ');
                    int r = reader.readInt();
                    reader.expect(' ');
                    int g = reader.readInt();
                    reader.expect(' ');
                    int b = reader.readInt();
                    return new TintedRoarWaveOption(r, g, b);
                }

                @NotNull
                @Override
                public TintedRoarWaveOption fromNetwork(@NotNull ParticleType<TintedRoarWaveOption> particleType,
                        @NotNull FriendlyByteBuf buffer) {
                    return new TintedRoarWaveOption(buffer.readInt(), buffer.readInt(), buffer.readInt());
                }
            };

    @Override
    public void writeToNetwork(@NotNull FriendlyByteBuf buffer) {
        buffer.writeInt(this.r);
        buffer.writeInt(this.g);
        buffer.writeInt(this.b);
    }

    @Override
    public @NotNull String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()) + " "
                + this.r + " " + this.g + " " + this.b;
    }

    public static ParticleType<TintedRoarWaveOption> createType() {
        return new ParticleType<>(false, DESERIALIZER) {
            @Override
            public Codec<TintedRoarWaveOption> codec() {
                return CODEC;
            }
        };
    }

    @Override
    public @NotNull ParticleType<TintedRoarWaveOption> getType() {
        return GeneratedMod.TINTED_ROAR_WAVE.get();
    }
}
