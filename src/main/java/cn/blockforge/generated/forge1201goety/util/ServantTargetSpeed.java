package cn.blockforge.generated.goetysupreme.util;

import java.util.UUID;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 傀儡类仆从「发现目标时移动速度 +20%」。
 *
 * <p>数值与实现方式照本工程既有写法：{@code AbstractSerpon.java:383-384} 的
 * {@code new AttributeModifier(uuid, name, 0.2D, Operation.MULTIPLY_BASE)}
 * ——{@code MULTIPLY_BASE 0.2} 就是 +20%。{@code FrostYetiServant} 的
 * {@code RUSH_SPEED_UUID} 也是同一套「加/移除临时修饰符」机制。</p>
 *
 * <p>UUID 四个傀儡共用：属性修饰符挂在各自实体的 {@code AttributeInstance} 上，
 * 不同实体之间不会互相影响。</p>
 */
public final class ServantTargetSpeed {

    /** 四个傀儡共用的修饰符 id。 */
    private static final UUID SPEED_UUID =
            UUID.fromString("4d1f2c9a-7b3e-4a56-9c8d-6f2b1e0a3c57");

    /** +20%（MULTIPLY_BASE 的 0.2）。 */
    private static final double BONUS = 0.2D;

    private ServantTargetSpeed() {
    }

    /** 每 tick 调一次：有存活目标就挂加速，丢了就摘掉。 */
    public static void tick(Mob entity) {
        if (entity == null || entity.level().isClientSide) {
            return;
        }
        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        LivingEntity target = entity.getTarget();
        boolean hasTarget = target != null && target.isAlive();
        boolean active = speed.getModifier(SPEED_UUID) != null;
        if (hasTarget && !active) {
            speed.addTransientModifier(new AttributeModifier(SPEED_UUID,
                    "servant target speed", BONUS, AttributeModifier.Operation.MULTIPLY_BASE));
        } else if (!hasTarget && active) {
            speed.removeModifier(SPEED_UUID);
        }
    }
}
