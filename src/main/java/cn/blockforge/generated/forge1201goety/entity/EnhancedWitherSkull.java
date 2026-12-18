package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.entity.EnhancedWitherSkull;
import cn.blockforge.generated.goetysupreme.renderer.EnhancedWitherSkullRenderer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.entity.ServantWitherSkull;
import cn.blockforge.generated.goetysupreme.util.WitherServantFriendlyFire;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public class EnhancedWitherSkull extends ServantWitherSkull {

    public static final double SPEED_POWER = 0.2D;

    public static final float EXPLOSION_POWER = 2.0F;

    private float explosionPower = EXPLOSION_POWER;

    private static final net.minecraft.core.particles.ParticleOptions SIDE_DUST = new net.minecraft.core.particles.DustParticleOptions(
            new org.joml.Vector3f(207/255F,211/255F,222/255F),1.0F);

    @Override public net.minecraft.core.particles.ParticleOptions getTrailParticle(){
        if(cn.blockforge.generated.goetysupreme.network.ShotStyle.is(this,8)
                || getPersistentData().getBoolean("goety_storm:side_skull"))return SIDE_DUST;
        return super.getTrailParticle();
    }

    public EnhancedWitherSkull(EntityType<? extends WitherSkull> type, Level level) {
        super(type, level);
    }

    public EnhancedWitherSkull(Level level, LivingEntity owner, Vec3 dir) {
        this(ModEntityTypes.ENHANCED_WITHER_SKULL.get(), level);
        setOwner(owner);
        setRot(owner.getYRot(), owner.getXRot());
        double length = dir.length();
        if (length > 1.0E-6D) {
            xPower = dir.x / length * SPEED_POWER;
            yPower = dir.y / length * SPEED_POWER;
            zPower = dir.z / length * SPEED_POWER;
        }
    }

    public void setExplosionPower(float power) {
        this.explosionPower = Math.max(0.0F, power);
    }

    @Override
    public void recreateFromPacket(net.minecraft.network.protocol.game.ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        // 原版把生成包中的真实推力硬归一为 0.1；保留包中三轴值，兼容反弹后重新追踪。
        xPower=packet.getXa();
        yPower=packet.getYa();
        zPower=packet.getZa();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("ExplosionPower", this.explosionPower);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.explosionPower = tag.contains("ExplosionPower")
                ? tag.getFloat("ExplosionPower") : EXPLOSION_POWER;
    }

    @Override
    public float explosionPower() {
        return this.explosionPower;
    }

    @Override
    public void spawnImpactCloud() {
        spawnCloud(300, 2);
    }

    @SubscribeEvent
    public static void doubleEnhancedSkullDamage(LivingHurtEvent event) {
        if (event.getAmount() <= 0.0F) {
            return;
        }
        DamageSource source = event.getSource();
        Entity direct = source.getDirectEntity();
        Entity causing = source.getEntity();
        boolean projectileHit = direct instanceof EnhancedWitherSkull;
        boolean explosionHit = causing instanceof EnhancedWitherSkull && source.is(DamageTypes.EXPLOSION);
        if (projectileHit || explosionHit) {
            event.setAmount(event.getAmount() * 2.0F);
        }
    }
}
