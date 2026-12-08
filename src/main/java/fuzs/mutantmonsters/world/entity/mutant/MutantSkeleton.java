package fuzs.mutantmonsters.world.entity.mutant;

import fuzs.mutantmonsters.animation.Animation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public class MutantSkeleton extends PathfinderMob {
    public static final Animation MELEE_ANIMATION = new Animation(14);
    public static final Animation CONSTRICT_RIBS_ANIMATION = new Animation(20);
    public static final Animation SHOOT_ANIMATION = new Animation(32);
    public static final Animation MULTI_SHOT_ANIMATION = new Animation(30);

    public MutantSkeleton(EntityType<? extends MutantSkeleton> entityType, Level level) {
        super(entityType, level);
    }

    public Animation getAnimation() {
        return Animation.NONE;
    }

    public int getAnimationTick() {
        return 0;
    }
}
