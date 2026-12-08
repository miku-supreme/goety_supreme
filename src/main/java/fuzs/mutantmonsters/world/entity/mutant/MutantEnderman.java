package fuzs.mutantmonsters.world.entity.mutant;

import fuzs.mutantmonsters.animation.Animation;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class MutantEnderman extends Monster {

    public static final Animation MELEE_ANIMATION = new Animation(10);
    public static final Animation THROW_ANIMATION = new Animation(14);
    public static final Animation STARE_ANIMATION = new Animation(100);
    public static final Animation TELEPORT_ANIMATION = new Animation(10);
    public static final Animation SCREAM_ANIMATION = new Animation(165);
    public static final Animation CLONE_ANIMATION = new Animation(600);
    public static final Animation TELESMASH_ANIMATION = new Animation(30);
    public static final Animation DEATH_ANIMATION = new Animation(280);

    public int hasTarget;

    private Animation animation = Animation.NONE;
    private int animationTick;

    public MutantEnderman(EntityType<? extends MutantEnderman> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder registerAttributes() {
        return Monster.createMonsterAttributes();
    }

    public static void teleportAttack(LivingEntity entity) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public Animation getAnimation() {
        return animation;
    }

    public void setAnimation(Animation animation) {
        this.animation = animation;
    }

    public Animation[] getAnimations() {
        return new Animation[] {MELEE_ANIMATION, THROW_ANIMATION, STARE_ANIMATION, TELEPORT_ANIMATION,
                SCREAM_ANIMATION, CLONE_ANIMATION, TELESMASH_ANIMATION, DEATH_ANIMATION};
    }

    public int getAnimationTick() {
        return animationTick;
    }

    public void setAnimationTick(int tick) {
        this.animationTick = tick;
    }

    public boolean isAnimationPlaying() {
        return animation != Animation.NONE;
    }

    public int getHeldBlock(int arm) {
        return 0;
    }

    public void setHeldBlock(int arm, int blockStateId, int holdTick) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public int getHeldBlockTick(int arm) {
        return 0;
    }

    public int getActiveArm() {
        return 0;
    }

    public boolean isClone() {
        return false;
    }

    public Optional<BlockPos> getTeleportPosition() {
        return Optional.empty();
    }

    public float getArmScale(float partialTick) {
        return 0.0F;
    }
}
