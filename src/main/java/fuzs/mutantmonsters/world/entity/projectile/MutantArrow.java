package fuzs.mutantmonsters.world.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;

public class MutantArrow extends Arrow {
    public MutantArrow(EntityType<? extends MutantArrow> entityType, Level level) {
        super(entityType, level);
    }

    public MutantArrow(Level level, LivingEntity owner) {
        super(EntityType.ARROW, level);
    }

    public void shoot(LivingEntity shooter, float velocity, float inaccuracy) {
    }
}
