package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fml.ModList;

public final class RlyehCast {
    private RlyehCast() {}
    public static void sap(LivingEntity target) {
        target.addEffect(new MobEffectInstance(GoetyEffects.SAPPED.get(), 5 * 20, 1));
    }

    public static void curse(LivingEntity target) {
        if (!ModList.get().isLoaded("goetyominous")) return;
        try {
            Class.forName("com.qiuyue.goetyominous.utils.ac.CurseOfRlyehHelper")
                    .getMethod("applyCurse", LivingEntity.class).invoke(null, target);
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            // 老版本凶兆无此接口时只保留窒息本身。
        }
    }

    public static boolean enemy(Projectile shot, LivingEntity target) {
        return shot.getOwner() instanceof LivingEntity owner && target != owner && target.isAlive()
                && owner.canAttack(target) && !MobUtil.areAllies(owner, target);
    }

    public static LivingEntity nearest(Projectile shot, Set<UUID> struck) {
        // 沿用连锁雷暴的九格转移范围，弹射不能穿墙或回到已命中的目标。
        LivingEntity best = null;
        double limit = 9 * 9;
        for (var target : shot.level().getEntitiesOfClass(LivingEntity.class, shot.getBoundingBox().inflate(9))) {
            double distance = shot.distanceToSqr(target);
            if (distance > limit || (struck != null && struck.contains(target.getUUID())) || !enemy(shot, target)) continue;
            if (shot.level().clip(new ClipContext(shot.position(), target.getBoundingBox().getCenter(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shot)).getType() != HitResult.Type.MISS) continue;
            best = target;
            limit = distance;
        }
        return best;
    }

    public static void steer(Projectile shot, Set<UUID> struck) {
        if (shot.level().isClientSide || shot.isRemoved()) return;
        var target = nearest(shot, struck);
        if (target == null) return;
        var velocity = shot.getDeltaMovement();
        var aim = target.getBoundingBox().getCenter().subtract(shot.position()).normalize();
        shot.setDeltaMovement(velocity.normalize().add(aim.scale(0.5)).normalize().scale(velocity.length()));
        shot.hurtMarked = true;
    }
}
