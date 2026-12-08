package fuzs.mutantmonsters.animation;

import net.minecraft.world.entity.Entity;

public interface AnimatedEntity {
    Animation getAnimation();

    void setAnimation(Animation animation);

    Animation[] getAnimations();

    int getAnimationTick();

    void setAnimationTick(int tick);

    default boolean isAnimationPlaying() {
        return getAnimation() != Animation.NONE;
    }

    static void sendAnimationPacket(Entity entity, Animation animation) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }
}
