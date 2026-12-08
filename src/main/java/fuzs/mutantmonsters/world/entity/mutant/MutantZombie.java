package fuzs.mutantmonsters.world.entity.mutant;

import fuzs.mutantmonsters.animation.Animation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class MutantZombie extends Monster {
    public static final Animation SLAM_GROUND_ANIMATION = new Animation(25);
    public static final Animation THROW_ANIMATION = new Animation(15);
    public static final Animation ROAR_ANIMATION = new Animation(120);

    public int throwHitTick = -1;
    public int throwFinishTick = -1;
    public int vanishTime;

    private Animation animation = Animation.NONE;

    public MutantZombie(EntityType<? extends MutantZombie> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder registerAttributes() {
        return Monster.createMonsterAttributes();
    }

    public Animation getAnimation() {
        return animation;
    }

    public void setAnimation(Animation animation) {
        this.animation = animation;
    }

    public Animation[] getAnimations() {
        return new Animation[] {SLAM_GROUND_ANIMATION, THROW_ANIMATION, ROAR_ANIMATION};
    }

    public int getAnimationTick() {
        return 0;
    }

    public int getLives() {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public void setAnimationTick(int tick) {
    }

    public boolean isAnimationPlaying() {
        return animation != Animation.NONE;
    }
}
