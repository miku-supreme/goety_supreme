package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 蛇龙弩台专属弩箭。
 *
 * <p>逐项对照 J 村 1.1.6 {@code SerponCrossbowTurretArrowEntity}
 * （{@code entity/Shoot/Arrow/SerponCrossbowTurretArrowEntity.java}）：
 * <ul>
 *   <li>构造速度 7.0（J 村 {@code super(..., 7.0)}）；</li>
 *   <li>基础穿透 8（{@code basePierce()}）；</li>
 *   <li>水中惯性 0.99（{@code getWaterInertia()}）；</li>
 *   <li>不能反弹（{@code canRebound() = false}）；</li>
 *   <li>特殊伤害：对执战者 65、对火免/抗火 20、其余 0；</li>
 *   <li>{@code life <= 60} 且未落地时无重力，{@code life > 120} 后停更粒子。</li>
 * </ul>
 *
 * <p>J 村的 {@code BaseArrowEntity} 是核心库类，本工程没有替身；这里直接继承原版
 * {@link Arrow}，用同样的数值把上面五条行为补回来。
 */
public class SerponCrossbowTurretArrowServantEntity extends Arrow {

    /** 基础穿透：J 村 {@code basePierce() = 8}。 */
    private static final int BASE_PIERCE = 8;

    /** 无重力窗口：J 村 {@code life <= 60 && !onGround()}。 */
    private static final int NO_GRAVITY_TICKS = 60;

    /** 存活上限：J 村 {@code life > 120} 后不再补粒子（这里直接弃置，避免无限飞）。 */
    private static final int MAX_LIFE = 120;

    private int life;

    public SerponCrossbowTurretArrowServantEntity(EntityType<? extends SerponCrossbowTurretArrowServantEntity> type,
            Level level) {
        super(type, level);
        this.setBaseDamage(7.0D);
        this.setPierceLevel((byte) BASE_PIERCE);
        this.pickup = Pickup.DISALLOWED;
    }

    public SerponCrossbowTurretArrowServantEntity(Level level, LivingEntity shooter) {
        this(EntityTypesHolder.TYPE, level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    /**
     * 穿友军：照本工程 {@code SerponJavelinEntity.canHitEntity}（:58-64）的口径，
     * 友军这里直接返回 false——箭既不结算伤害也不停下，会继续往前飞（等于穿透）。
     */
    @Override
    public boolean canHitEntity(Entity target) {
        if (this.getOwner() instanceof LivingEntity owner
                && cn.blockforge.generated.goetysupreme.util.ServantFaction.isAllyOf(owner, target)) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if(life<=MAX_LIFE && !inGround)level().addParticle(AbstractJerotesServant.jerotesParticle(
                    "serpon_sirocco",net.minecraft.core.particles.ParticleTypes.FLAME),getX(),getY(),getZ(),0,0,0);
            this.life++;
            return;
        }
        if (this.life > MAX_LIFE && !this.inGround) {
            this.discard();
            return;
        }
        this.life++;
    }

    /**
     * Special damage belongs to the single vanilla arrow hit. Adjusting base damage by bonus / speed
     * makes Arrow's ceil(speed * baseDamage) add the exact integer bonus while preserving the
     * normal arrow enchantments, knockback, potion effects, pierce bookkeeping, and one hurt event.
     */
    @Override
    protected void onHitEntity(net.minecraft.world.phys.EntityHitResult result) {
        Entity target = result.getEntity();
        float bonus = specialDamage(target);
        double speed = this.getDeltaMovement().length();
        if (bonus <= 0.0F || speed <= 1.0E-6D) {
            super.onHitEntity(result);
            return;
        }
        double originalBaseDamage = this.getBaseDamage();
        this.setBaseDamage(originalBaseDamage + bonus / speed);
        try {
            super.onHitEntity(result);
        } finally {
            this.setBaseDamage(originalBaseDamage);
        }
    }

    private float specialDamage(Entity entity) {
        if (entity instanceof AbstractArrow) {
            return 0.0F;
        }
        if (isSerponCombatExecuter(entity)) {
            return 65.0F;
        }
        boolean fireImmune = entity.isInvulnerableTo(this.damageSources().inFire())
                || entity.fireImmune() || entity.getType().fireImmune()
                || (entity instanceof LivingEntity living
                        && living.hasEffect(MobEffects.FIRE_RESISTANCE));
        return fireImmune ? 20.0F : 0.0F;
    }

    /** 用注册名判定执战者（避免软引用 J 村仆从类）。 */
    private static boolean isSerponCombatExecuter(Entity entity) {
        var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id != null && "goety_supreme".equals(id.getNamespace())
                && "serpon_combat_executer".equals(id.getPath());
    }

    @Override
    public boolean isNoGravity() {
        return super.isNoGravity() || (this.life <= NO_GRAVITY_TICKS && !this.onGround());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", this.life);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.life = tag.getInt("Life");
    }

    /** 延迟取注册对象，避免类初始化顺序问题。 */
    private static final class EntityTypesHolder {
        private static final EntityType<SerponCrossbowTurretArrowServantEntity> TYPE =
                cn.blockforge.generated.goetysupreme.util.ModEntityTypes.SERPON_CROSSBOW_TURRET_ARROW_SERVANT.get();
    }
}
