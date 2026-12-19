package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.WitherWarlordHelmetEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.Polarice3.Goety.utils.BlockFinder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 骨质聚晶（Goety {@code SkeletonSpell}）的两处本模组强化：
 *
 * <ol>
 *   <li><b>数量</b>：凋灵战盔 + 淬炼之戒 + 下界魔杖时，召唤的凋灵骷髅数量 2 → 4（用户 2026-12-09）；</li>
 *   <li><b>站位</b>：上面这 4 只凋灵骷髅固定排成「主人身前 1 格、彼此间隔 1 格」的一排
 *       （用户 2026-12-13）。排版写法照本工程先锋阵列
 *       {@code BulwarkGuardSummonSpell#summon}（:114-122）——前方沿 {@code getStepX/getStepZ}、
 *       横排沿 {@code getStepZ/getStepX}，并保留同样的「碰撞就退回随机半径」兜底。</li>
 * </ol>
 *
 * <p>只有「下界魔杖 + 凋灵战盔 + 戒指」这套组合才走新站位；其它杖（含普通下界魔杖的 2~5 随机数量）
 * 仍然沿用 Goety 原来的 {@code BlockFinder.SummonRadius} 随机落点。
 */
@Mixin(targets = "com.Polarice3.Goety.common.magic.spells.necromancy.SkeletonSpell", remap = false)
public abstract class GoetySkeletonSpellWarlordCountMixin {

    /** 这一次施法是否启用「身前 1 格一排」。 */
    @Unique
    private boolean goetySupreme$formationActive;

    /** 这一排里当前是第几只（0 起）。 */
    @Unique
    private int goetySupreme$formationIndex;

    /** 这一次施法的施法者。 */
    @Unique
    private LivingEntity goetySupreme$formationCaster;

    @ModifyVariable(method = "SpellResult", at = @At("STORE"), index = 7, remap = false, require = 0)
    private int goetySupreme$boostWitherSkeletonCount(int count, ServerLevel level,
            LivingEntity caster, ItemStack staff) {
        if (count == 2 && WitherWarlordHelmetEffects.isNetherWand(staff)
                && WitherWarlordHelmetEffects.wearsHelmetAndTemperedRing(caster)) {
            return 4;
        }
        return count;
    }

    /** 每次施法开始时重置站位状态。 */
    @Inject(method = "SpellResult", at = @At("HEAD"), remap = false, require = 0)
    private void goetySupreme$beginFormation(ServerLevel level, LivingEntity caster, ItemStack staff,
            SpellStat stat, CallbackInfo ci) {
        this.goetySupreme$formationActive = WitherWarlordHelmetEffects.isNetherWand(staff)
                && WitherWarlordHelmetEffects.wearsHelmetAndTemperedRing(caster);
        this.goetySupreme$formationIndex = 0;
        this.goetySupreme$formationCaster = caster;
    }

    /** 把随机落点换成阵列落点（只在上面那套组合下生效）。 */
    @Redirect(method = "SpellResult", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/utils/BlockFinder;SummonRadius(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;)Lnet/minecraft/core/BlockPos;"),
            remap = false, require = 0)
    private BlockPos goetySupreme$witherSkeletonFormation(BlockPos origin, Entity entity, Level level) {
        LivingEntity caster = this.goetySupreme$formationCaster;
        if (!this.goetySupreme$formationActive || caster == null) {
            return BlockFinder.SummonRadius(origin, entity, level);
        }
        int index = this.goetySupreme$formationIndex++;
        // 用户口径：主人身前 1 格、相邻间隔 1 格；这一排固定 4 只（与上面的数量强化一致）。
        final int count = 4;
        double forward = 1.0D;
        double spacing = 1.0D;
        double offset = (index - (count - 1) / 2.0D) * spacing;
        Direction direction = caster.getDirection();
        int stepX = direction.getStepX();
        int stepZ = direction.getStepZ();
        double x = caster.getX() + forward * stepX + offset * stepZ;
        double z = caster.getZ() + forward * stepZ + offset * stepX;
        double y = caster.getY();
        if (level.noCollision(entity, entity.getBoundingBox().move(x, y, z))) {
            return BlockPos.containing(x, y, z);
        }
        // 兜底照先锋阵列（BulwarkGuardSummonSpell:119-122）：站不下就退回随机半径。
        BlockPos fallback = BlockFinder.SummonRadius(origin, entity, level);
        return fallback == null ? origin : fallback;
    }

    /** 与先锋一样，在 finalizeSpawn 之后设置朝向，保留落地位置与原始强化调用。 */
    @ModifyArg(method = "SpellResult", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/common/magic/spells/necromancy/SkeletonSpell;buffSummon(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;I)V"),
            index = 1, remap = false, require = 1)
    private LivingEntity goetySupreme$witherSkeletonFacing(LivingEntity summoned) {
        LivingEntity caster = this.goetySupreme$formationCaster;
        if (this.goetySupreme$formationActive && caster != null && summoned instanceof WitherSkeletonServant servant) {
            servant.setYHeadRot(caster.getYHeadRot());
            servant.setYRot(caster.getYRot());
            servant.setYBodyRot(caster.getYRot());
            servant.yHeadRotO = servant.getYHeadRot();
            servant.yBodyRotO = servant.yRotO = servant.getYRot();
        }
        return summoned;
    }
}
