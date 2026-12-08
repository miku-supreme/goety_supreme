package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class MobUtil {
    private MobUtil() {
    }

    public static net.minecraft.world.entity.LivingEntity getOwner(Entity entity) {
        return null;
    }

    public static void setBaseAttributes(net.minecraft.world.entity.ai.attributes.AttributeInstance instance,
            double value) {
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    public static void summonTame(Entity entity, Player player) {
        if (entity instanceof IOwned owned) {
            owned.setTrueOwner(player);
        }
        if (entity instanceof IServant servant) {
            servant.setWandering(false);
        }
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
    }

    public static void moveDownToGround(Entity entity) {
    }

    public static void knockBack(Entity target, Entity source, double x, double y, double z) {
    }

    public static void push(Entity entity, double x, double y, double z) {
    }

    public static int getSummonLifespan(Level level) {
        return 20 * (30 + level.getRandom().nextInt(90));
    }

    public static List<Entity> getTargets(Level level, LivingEntity entity, double range, double radius) {
        return new ArrayList<>();
    }

    public static boolean isOwnedTargetable(Entity entity, LivingEntity attacker) {
        return false;
    }

    public static void instaLook(Mob mob, Entity target) {
    }

    public static void rotateTo(Mob looker, LivingEntity target, float speed) {
    }

    public static boolean areAllies(Entity first, Entity second) {
        return false;
    }

    public static boolean isDirectlyLooking(LivingEntity looker, LivingEntity looked) {
        net.minecraft.world.phys.Vec3 view = looker.getViewVector(1.0F).normalize();
        net.minecraft.world.phys.Vec3 to = new net.minecraft.world.phys.Vec3(
                looked.getX() - looker.getX(),
                looked.getEyeY() - looker.getEyeY(),
                looked.getZ() - looker.getZ());
        double distance = to.length();
        if (distance < 1.0E-4D) {
            return true;
        }
        boolean aligned = view.dot(to.normalize()) > 1.0D - 0.025D / distance;
        return aligned && looker.hasLineOfSight(looked);
    }

    public static void forcefulKnockBack(LivingEntity target, double strength, double x, double z,
            double maxUp) {
    }

    public static void disableShield(Entity entity) {
    }

    public static void explosionDamage(Level level, Entity source,
            net.minecraft.world.damagesource.DamageSource damageSource,
            net.minecraft.core.BlockPos pos, float radius, float damage) {
    }
}
