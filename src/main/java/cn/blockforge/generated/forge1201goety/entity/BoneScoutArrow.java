package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import cn.blockforge.generated.goetysupreme.entity.BoneScoutArrow;
import cn.blockforge.generated.goetysupreme.entity.GoetySkeletonServant;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.entity.MutantSkeletonServantArrow;

public class BoneScoutArrow extends Arrow {

    public BoneScoutArrow(EntityType<? extends BoneScoutArrow> entityType, Level level) {
        super(entityType, level);
    }

    public BoneScoutArrow(Level level, LivingEntity shooter) {
        super(ModEntityTypes.BONE_SCOUT_ARROW.get(), level);
        setOwner(shooter);
        setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }

    @Override
    public boolean canHitEntity(Entity target) {
        return !(getOwner() instanceof GoetySkeletonServant servant && servant.isAlliedTo(target))
                && super.canHitEntity(target);
    }

    @Override
    public void onHitEntity(EntityHitResult result) {
        // 照 MutantSkeletonServantArrow 的写法：保存目标无敌帧 → 清零打一次 → 还原（取较大值），
        // 不能像原来那样清零后不管，否则同一刻的后续伤害会全部无视无敌帧结算。
        LivingEntity target = null;
        int invulnerable = 0;
        if (!level().isClientSide() && result.getEntity() instanceof LivingEntity living) {
            target = living;
            invulnerable = living.invulnerableTime;
            living.invulnerableTime = 0;
        }
        super.onHitEntity(result);
        if (target != null) {
            target.invulnerableTime = Math.max(invulnerable, target.invulnerableTime);
        }
    }
}
