package cn.blockforge.generated.goetysupreme.compat;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.ToolActions;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

/** 只在 J 村加载后解析原生接口。三个成员类提供实际回调，原生类型只出现在惰性内部类。 */
public final class JvillageGuard {
    private JvillageGuard() {}
    public interface Member {
        int getShieldLevel();
        boolean shieldCanUse();
        boolean isDamageSourceBlocks(DamageSource source);
        void disableShield();
        void disableShieldTry();
        void disableShieldBreak(int ticks);
    }

    public static boolean frontal(Mob mob, DamageSource source, Vec3 look) {
        if (source.is(DamageTypeTags.BYPASSES_SHIELD) || source.getDirectEntity() instanceof AbstractArrow a && a.getPierceLevel()>0) return false;
        Vec3 pos=source.getSourcePosition();
        if (pos==null) return false;
        Vec3 delta=pos.vectorTo(mob.position());
        return new Vec3(delta.x,0,delta.z).normalize().dot(look)<0;
    }

    public static <T extends Mob & Member> void blocked(T mob,LivingEntity attacker) {
        if (attacker==null || mob.level().isClientSide) return;
        if (JerotesVillageCompat.isJerotesVillageLoaded()) Native.forceBreak(mob,attacker);
        if (attacker.getMainHandItem().canDisableShield(mob.getUseItem(),mob,attacker) || attacker.canDisableShield()) mob.disableShield();
        mob.disableShieldTry();
    }

    public static void damageShield(Mob mob,float amount) {
        if (mob.level().isClientSide || !(amount>=3F) || !JerotesBreakRules.shieldCanBreak(mob.level())) return;
        ItemStack stack=mob.getUseItem();
        if (!stack.canPerformAction(ToolActions.SHIELD_BLOCK)) return;
        var hand=mob.getUsedItemHand();
        stack.hurtAndBreak(1+net.minecraft.util.Mth.floor(amount),mob,m -> m.broadcastBreakEvent(hand));
        if (stack.isEmpty()) {
            if (mob.getItemInHand(hand)==stack) mob.setItemInHand(hand,ItemStack.EMPTY);
            mob.stopUsingItem();
            mob.playSound(SoundEvents.SHIELD_BREAK,0.8F,0.8F+mob.getRandom().nextFloat()*0.4F);
        }
    }

    public static boolean sweep(Summoned mob, Entity primary,double width,double height) {
        if (mob.level().isClientSide || mob.getMainHandItem().isEmpty() || !JerotesVillageCompat.isJerotesVillageLoaded()) return false;
        Native.sweep(mob,primary,width,height);
        return true;
    }

    public static boolean apostleHit(Summoned caster,LivingEntity victim,int action,float damage,float knockback) {
        return JerotesVillageCompat.isJerotesVillageLoaded() && Native.apostleHit(caster,victim,action,damage,knockback);
    }
    public static void sweepEffect(Mob mob) {
        if (JerotesVillageCompat.isJerotesVillageLoaded()) Native.effect(mob);
    }

    public static void tick(Mob mob) {
        if (JerotesVillageCompat.isJerotesVillageLoaded() && !mob.level().isClientSide()) {
            Native.guard(mob);
        }
    }

    public static boolean poseLeft(Mob mob) {
        return (mob.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT)
                != (mob.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND);
    }

    public static boolean weaponUp(Mob mob) {
        return mob.isUsingItem() && mob.attackAnim <= 0 && mob.getItemInHand(mob.getUsedItemHand() ==
                net.minecraft.world.InteractionHand.MAIN_HAND ? net.minecraft.world.InteractionHand.OFF_HAND :
                net.minecraft.world.InteractionHand.MAIN_HAND).isEmpty()
                && JerotesVillageCompat.isBlockableTwoHandedWeapon(mob.getUseItem());
    }

    public static Goal melee(PathfinderMob mob, double speed, Goal fallback) {
        return JerotesVillageCompat.isJerotesVillageLoaded() ? Native.melee(mob,speed) : fallback;
    }

    public static AABB attackBox(Mob mob) {
        AABB box=mob.getBoundingBox();
        if (mob.getVehicle()!=null) {
            AABB mount=mob.getVehicle().getBoundingBox();
            box=new AABB(Math.min(box.minX,mount.minX),box.minY,Math.min(box.minZ,mount.minZ),
                    Math.max(box.maxX,mount.maxX),box.maxY,Math.max(box.maxZ,mount.maxZ));
        }
        double horizontal=Math.sqrt((double)2.04F)-(double)0.6F;
        return box.inflate(horizontal,0,horizontal).inflate(0.5D);
    }

    private static final class Native {
        static void effect(Mob mob) { com.jerotes.jerotes.util.Main.sweepAttack(mob); }
        static boolean apostleHit(Summoned caster,LivingEntity victim,int action,float damage,float knockback) {
            if (victim==caster || caster.isAlliedTo(victim) || !caster.canAttack(victim) || !caster.hasLineOfSight(victim)
                    || com.jerotes.jerotes.util.AttackFind.FindCanNotAttack(caster,victim)
                    || (action<3 && !com.jerotes.jerotes.util.Main.canSee(victim,caster))) return false;
            var secondary=com.jerotes.jerotes.util.AttackFind.findDamageType(caster,net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK_NO_AGGRO,caster);
            com.jerotes.jerotes.util.AttackFind.attackBegin(caster,victim);
            boolean hit=com.jerotes.jerotes.util.AttackFind.attackAfterCustomDamage(caster,victim,caster.getServantAttack(),damage,knockback,false,0F);
            com.jerotes.jerotes.util.AttackFind.attackAfterCustomDamage(caster,victim,secondary,damage,knockback,false,0F);
            return hit;
        }
        static void guard(Mob mob) {
            if (mob instanceof com.jerotes.jerotes.entity.Interface.UseShieldEntity shield) shield.useBlockingItem(mob);
        }
        static void forceBreak(Member mob,LivingEntity attacker) {
            if (attacker instanceof com.jerotes.jerotes.entity.Interface.BreakShieldEntity breaker) mob.disableShieldBreak(breaker.getShieldBreakStrength());
        }
        static void sweep(Summoned mob, Entity primary,double width,double height) {
            var area=primary.getBoundingBox().inflate(width,height,width);
            for (LivingEntity victim : mob.level().getEntitiesOfClass(LivingEntity.class,area)) {
                if (victim==mob || victim==primary || !victim.isAlive() || mob.isAlliedTo(victim) || !mob.canAttack(victim)
                        || !mob.hasLineOfSight(victim) || com.jerotes.jerotes.util.AttackFind.FindCanNotAttack(mob,victim,primary)
                        || com.jerotes.jerotes.util.AttackFind.FindCanNotAttack(mob,victim)) continue;
                com.jerotes.jerotes.util.AttackFind.attackBegin(mob,victim);
                com.jerotes.jerotes.util.AttackFind.attackAfterCustomDamage(mob,victim,mob.getServantAttack(),0.5F,0.5F,false,0F);
            }
            com.jerotes.jerotes.util.Main.sweepAttack(mob);
        }
        static Goal melee(PathfinderMob mob,double speed) {
            return new com.jerotes.jerotes.goal.JerotesMeleeAttackGoal(mob,speed,true);
        }
    }
}
