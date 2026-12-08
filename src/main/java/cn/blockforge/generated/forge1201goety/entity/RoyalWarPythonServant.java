package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.goetysupreme.config.JerotesVillageServantConfig;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.entity.RoyalWarPythonServant;
import cn.blockforge.generated.goetysupreme.entity.WarPythonPartEntity;
import cn.blockforge.generated.goetysupreme.entity.WarPythonServant;

public class RoyalWarPythonServant extends WarPythonServant {

    public RoyalWarPythonServant(EntityType<? extends RoyalWarPythonServant> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // 照 1.1.6.6 的旧字节码恢复（1.1.6.7 里这段被删过，导致属性表缺项）。
        return Mob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.35D)
            .add(Attributes.MAX_HEALTH, 65.0D)
            .add(Attributes.ARMOR, 12.0D)
            .add(Attributes.ATTACK_KNOCKBACK, 0.4D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
            .add(Attributes.ATTACK_DAMAGE, 12.0D)
            .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    public String servantTexturePath() {
        return "textures/entity/royal_war_python.png";
    }

    @Override
    public JerotesVillageServantConfig.Section configSection() {
        return JerotesVillageServantConfig.ROYAL_WAR_PYTHON;
    }

    @Override
    public EntityType<WarPythonPartEntity> partType() {
        return ModEntityTypes.ROYAL_WAR_PYTHON_PART.get();
    }

    @Override
    public float partRadius() {
        return 0.48F;
    }

    /**
     * 仪式与聚晶共享同一个上限：取两侧配置里的较大值，避免仪式（默认 64）和聚晶各走各的。
     */
    @Override
    public int getSummonLimit(net.minecraft.world.entity.LivingEntity owner) {
        return Math.max(cn.blockforge.generated.goetysupreme.config.JerotesVillageServantConfig.CAP_ROYAL_WAR_PYTHON.get(),
                Math.max(4, cn.blockforge.generated.goetysupreme.config.WarPythonFocusConfig.ROYAL_SUMMON_LIMIT.get()));
    }
}
