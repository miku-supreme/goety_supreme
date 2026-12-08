package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.WitherServantConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.goetysupreme.entity.AbstractWildMage;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.entity.SkeletonHorseServant;
import cn.blockforge.generated.goetysupreme.entity.WitherSkeletonHorseServant;

public class WitherSkeletonHorseServant extends SkeletonHorseServant {

    @Override
    public int getSummonLimit(net.minecraft.world.entity.LivingEntity owner) {
        int own = cn.blockforge.generated.goetysupreme.config.ServantCapConfig.WITHER_SKELETON_HORSE_SERVANT.get();
        int total = cn.blockforge.generated.goetysupreme.config.ServantCapConfig.SKELETON_HORSE_SERVANT.get();
        int plainHorses = 0;
        if (owner != null && owner.level() instanceof net.minecraft.server.level.ServerLevel server) {
            for (net.minecraft.server.level.ServerLevel lv : server.getServer().getAllLevels()) {
                for (net.minecraft.world.entity.Entity e : lv.getAllEntities()) {
                    if (e.getType() == cn.blockforge.generated.goetysupreme.util.ModEntityTypes.SKELETON_HORSE_SERVANT.get()
                            && e instanceof com.Polarice3.Goety.api.entities.IOwned o && o.getTrueOwner() == owner) {
                        ++plainHorses;
                    }
                }
            }
        }
        // 照 Goety 凶魂/恶魂的做法：predicate 匹配共同基类，两边共用一个计数。
        // count = 两种马总数；这里给出「总数允许到多少」：凋灵马自身上限 own，再叠上已有的普通骷髅马数，
        // 但总数封顶 total —— 即「凋灵马 ≤ own 且 两种马合计 ≤ total」。
        return Math.max(0, Math.min(total, own + plainHorses));
    }

    @Override
    public java.util.function.Predicate<net.minecraft.world.entity.Entity> summonPredicate() {
        return e -> e instanceof SkeletonHorseServant;
    }

    public static final float RENDER_SCALE = 1.2F;

    public static final int WITHER_TICKS = 3 * 20;

    public static final int WITHER_AMPLIFIER = 0;

    public static final double NETHERITE_ARMOR_KNOCKBACK_RESISTANCE = 0.6D;

    public WitherSkeletonHorseServant(EntityType<? extends WitherSkeletonHorseServant> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, WitherServantConfig.WITHER_SKELETON_HORSE_MAX_HEALTH.get())
            .add(Attributes.MOVEMENT_SPEED, WitherServantConfig.WITHER_SKELETON_HORSE_MOVEMENT_SPEED.get())
            .add(Attributes.ARMOR, WitherServantConfig.WITHER_SKELETON_HORSE_ARMOR.get())
            .add(Attributes.ATTACK_DAMAGE, WitherServantConfig.WITHER_SKELETON_HORSE_ATTACK_DAMAGE.get())
            .add(Attributes.FOLLOW_RANGE, WitherServantConfig.WITHER_SKELETON_HORSE_FOLLOW_RANGE.get())
            // 跳跃强度：基础值占位，finalizeSpawn 里照 AbstractHorse#generateJumpStrength 随机覆盖。
            .add(Attributes.JUMP_STRENGTH, 0.7D);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public double netheriteHorseArmorKnockbackResistance() {
        return NETHERITE_ARMOR_KNOCKBACK_RESISTANCE;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, WITHER_TICKS, WITHER_AMPLIFIER), this);
        }
        return hit;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && super.canBeAffected(effect);
    }

    private static final float VOICE_PITCH = 0.8F;

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * VOICE_PITCH;
    }
}
