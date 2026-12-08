package cn.blockforge.generated.goetysupreme.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/**
 * 渡魂之镰挥砍的刀光。
 *
 * <p>整套参数照 1.20.1 原版 {@code SweepAttackParticle}：{@code lifetime = 4}、
 * {@code quadSize = 1.0F}、{@code getQuadSize} 的 {@code 32.0F} 收束、
 * {@code getLightColor} 恒 {@code 15728880}、{@code PARTICLE_SHEET_LIT}；
 * 贴图沿用原版 {@code minecraft:sweep_0}~{@code sweep_7} 这 8 帧
 * （资源 JSON 见 {@code assets/goety_supreme/particles/soul_sweep.json}）。
 *
 * <p>原版没有换色通道，所以这里自己 {@code setColor} 成灵魂青 {@code 0x9FE8E2}
 * ——颜色取自 {@code SoulReaperServantSpawnEgg} 的副色，不另造色值。
 */
public final class SoulSweepParticle extends TextureSheetParticle {

    /** 灵魂青 0x9FE8E2，取自渡魂之镰仆从刷怪蛋副色。 */
    private static final float RED = 0x9F / 255.0F;
    private static final float GREEN = 0xE8 / 255.0F;
    private static final float BLUE = 0xE2 / 255.0F;

    private final SpriteSet sprites;

    private SoulSweepParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.lifetime = 4;
        this.quadSize = 1.0F;
        this.setColor(RED, GREEN, BLUE);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.setSpriteFromAge(this.sprites);
        }
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_LIT;
    }

    @Override
    public float getQuadSize(float scaleFactor) {
        return this.quadSize * Mth.clamp(
                ((float) this.age + scaleFactor) / (float) this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new SoulSweepParticle(level, x, y, z, this.sprites);
        }
    }
}
