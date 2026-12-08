package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.goetysupreme.config.GolemServantConfig;
import cn.blockforge.generated.goetysupreme.entity.AbstractFrostGolemServant;
import cn.blockforge.generated.goetysupreme.entity.AbstractGolemServant;
import cn.blockforge.generated.goetysupreme.entity.IronGolemServant;
import cn.blockforge.generated.goetysupreme.config.IronGuardFocusConfig;

public class IronGolemServant extends AbstractGolemServant {

    public static final double VANILLA_WANDER_SPEED = 0.6D;

    public IronGolemServant(EntityType<? extends IronGolemServant> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder registerAttributes() {
        return baseAttributes(GolemServantConfig.IRON);
    }

    @Override
    public GolemServantConfig.Section configSection() {
        return GolemServantConfig.IRON;
    }

    @Override
    public double wanderSpeed() {
        return VANILLA_WANDER_SPEED;
    }

    @Override
    public int attackSwingAnimation() {
        return ATTACK_SWING;
    }

    @Override
    public void applyMeleeHitKnockback(Entity target) {
        applyVanillaGolemKnockback(target);
    }

    /**
     * 仪式与聚晶共享同一个上限：返回与聚晶召唤同一个 config 值，
     * 这样祭坛仪式和聚晶不会再各走各的（仪式默认是硬编码 64）。
     */
    @Override
    public int getSummonLimit(net.minecraft.world.entity.LivingEntity owner) {
        return IronGuardFocusConfig.SUMMON_LIMIT.get();
    }
}
