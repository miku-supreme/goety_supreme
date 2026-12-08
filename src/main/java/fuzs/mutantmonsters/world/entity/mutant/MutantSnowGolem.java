package fuzs.mutantmonsters.world.entity.mutant;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import java.util.UUID;

public class MutantSnowGolem extends PathfinderMob implements RangedAttackMob {
    public MutantSnowGolem(EntityType<? extends MutantSnowGolem> entityType, Level level) {
        super(entityType, level);
    }

    public boolean isThrowing() {
        return false;
    }

    public int getThrowingTick() {
        return 0;
    }

    public boolean hasJackOLantern() {
        return false;
    }

    public void setJackOLantern(boolean worn) {
    }

    public void setOwnerId(UUID ownerId) {
    }

    public boolean getSwimJump() {
        return false;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceModifier) {
    }
}
