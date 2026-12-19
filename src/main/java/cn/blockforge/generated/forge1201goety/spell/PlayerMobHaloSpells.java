package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.ISummonSpell;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.GhastServant;
import com.Polarice3.Goety.common.entities.ally.MiniGhast;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.Polarice3.Goety.common.entities.hostile.servants.ObsidianMonolith;
import com.Polarice3.Goety.common.entities.neutral.BlazeServant;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant;
import com.Polarice3.Goety.common.entities.projectiles.AbstractCyclone;
import com.Polarice3.Goety.common.entities.projectiles.Cyclone;
import com.Polarice3.Goety.common.entities.projectiles.FireTornado;
import com.Polarice3.Goety.common.entities.projectiles.HellBlast;
import com.Polarice3.Goety.common.entities.projectiles.HellBolt;
import com.Polarice3.Goety.common.entities.projectiles.Lavaball;
import com.Polarice3.Goety.common.entities.projectiles.ModFireball;
import com.Polarice3.Goety.common.entities.projectiles.ModWitherSkull;
import com.Polarice3.Goety.common.entities.projectiles.NetherMeteor;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import cn.blockforge.generated.goetysupreme.util.ServantOwnerGear;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 玩家生物仆从施放「启示录会接管」的法术时的仆从版实现。
 *
 * <p>背景：启示录（Goety Revelation）用 Mixin 在这些法术的 {@code SpellResult} 里无条件
 * {@code (Player) caster} 强转，仆从不是 Player 就会 {@code ClassCastException} 崩服。
 * 所以仆从这边必须绕开原方法，自己执行一份。</p>
 *
 * <p>光环加成怎么来的：启示录「晋升之环」对这几个法术的效果，恰好等于 Goety 本体
 * 「不洁套」的强化版（Fireball→HellBolt、Blaze→Inferno、Lavaball→HellBlast），
 * 所以只要把原版的 {@code hasUnholySet(caster)} 判断扩展成
 * 「不洁套 <b>或</b> 主人戴晋升之环」，加成就和启示录光环版一致。
 * WitherSkull 的启示录光环版是 NetherMeteor，单独分支处理。</p>
 *
 * <p>所有启示录物品都用注册名（{@code goety_revelation:ascension_halo}）判断，
 * 不引用启示录的类，没装启示录时也安全。</p>
 */
public final class PlayerMobHaloSpells {

    /** 晋升之环的注册名（启示录物品，零硬依赖判断）。 */
    private static final ResourceLocation ASCENSION_HALO =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "ascension_halo");

    /** 启示录混入会强转 Player、仆从施放必崩或光环时崩的法术。 */
    private static final Set<String> GUARDED = Set.of(
            "FireballSpell", "BlazeSpell", "WitherSkullSpell", "LavaballSpell",
            "CycloneSpell", "GhastSpell", "ZombieSpell", "BarricadeSpell");

    private PlayerMobHaloSpells() {
    }

    /** 这个法术是否需要仆从版接管（避免启示录 Mixin 的 Player 强转）。 */
    public static boolean isGuarded(ISpell spell) {
        return spell != null && GUARDED.contains(spell.getClass().getSimpleName());
    }

    /**
     * 这些法术的启示录强转写在 {@code if (hasHalo) {...}} 内部，
     * 非光环时并不会崩，可以安全回落原版实现。
     * 其余（Fireball/WitherSkull/Ghast/Cyclone/Lavaball）的强转在 HEAD 无条件执行，绝不能回落。
     */
    public static boolean safeToFallback(ISpell spell) {
        if (spell == null) {
            return false;
        }
        String name = spell.getClass().getSimpleName();
        return "ZombieSpell".equals(name) || "BarricadeSpell".equals(name);
    }

    /** 顶层主人是否戴着晋升之环（复用工程「仆从查主人 curios」的既有链路）。 */
    public static boolean ownerHasHalo(LivingEntity caster) {
        return ServantOwnerGear.ownerHasCurio(caster, PlayerMobHaloSpells::isAscensionHalo);
    }

    /**
     * 光环对施法前摇的处理：启示录在 {@code defaultCastDuration} 上减半。
     *
     * @return 处理后的前摇；未受影响的法术原样返回
     */
    public static int scaleCastDuration(ISpell spell, int duration) {
        if (spell == null || duration <= 0) {
            return duration;
        }
        return switch (spell.getClass().getSimpleName()) {
            case "FireballSpell", "WitherSkullSpell", "LavaballSpell" -> duration / 2;
            default -> duration;
        };
    }

    /**
     * 光环对法术冷却的处理：启示录在 {@code defaultSpellCooldown} 上归零或减半。
     * 旋风的 Mixin 是「先 halfValueCondition 再 /2」，所以等效 /4。
     *
     * @return 处理后的冷却；未受影响的法术原样返回
     */
    public static int scaleCooldown(ISpell spell, int cooldown) {
        if (spell == null || cooldown <= 0) {
            return cooldown;
        }
        return switch (spell.getClass().getSimpleName()) {
            case "FireballSpell" -> 0;
            case "WitherSkullSpell", "LavaballSpell" -> cooldown / 2;
            case "CycloneSpell" -> cooldown / 4;
            default -> cooldown;
        };
    }

    /**
     * 只认「晋升之环」（{@code goety_revelation:ascension_halo}）。
     * 终末之环 {@code goety_revelation:halo_of_the_end}（RevelationFix 的 OdamaneHalo，
     * 父类是 SimpleDescriptiveCurio 而非 AscensionHalo）**不参与**这套联动。
     */
    private static boolean isAscensionHalo(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && ASCENSION_HALO.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /** 不洁套 或 晋升之环：两者都触发启示录等效的强化版实体。 */
    private static boolean empowered(LivingEntity caster) {
        return CuriosFinder.hasUnholySet(caster) || ownerHasHalo(caster);
    }

    /**
     * 以仆从为施法者执行该法术。
     *
     * @return true 表示已处理（调用方不要再调原 {@code SpellResult}）；
     *         false 表示本类还没有对应实现（调用方应跳过施法，绝不能落到原方法免得崩）。
     */
    public static boolean cast(ServerLevel level, LivingEntity caster, ItemStack staff,
            ISpell spell, SpellStat stat) {
        if (spell == null || stat == null) {
            return false;
        }
        return switch (spell.getClass().getSimpleName()) {
            case "FireballSpell" -> fireball(level, (Spell) spell, caster, staff, stat);
            case "BlazeSpell" -> blaze(level, (SummonSpell) spell, caster, staff, stat);
            case "LavaballSpell" -> lavaball(level, (Spell) spell, caster, staff, stat);
            case "WitherSkullSpell" -> witherSkull(level, (Spell) spell, caster, staff, stat);
            case "CycloneSpell" -> cyclone(level, (Spell) spell, caster, staff, stat);
            case "GhastSpell" -> ghast(level, (SummonSpell) spell, caster, staff, stat);
            // 下面两个的启示录强转在 if (hasHalo) 内：非光环时安全回落原版，只接管光环分支
            case "ZombieSpell" -> haloNetherStaff(caster, staff)
                    && zombieHalo(level, (SummonSpell) spell, caster, stat);
            case "BarricadeSpell" -> haloNetherStaff(caster, staff)
                    && barricadeHalo(level, (Spell) spell, caster, stat);
            default -> false;
        };
    }

    /** 启示录光环分支的统一前提：主人戴晋升之环 + 手持下界之杖。 */
    public static boolean haloNetherStaff(LivingEntity caster, ItemStack staff) {
        return ownerHasHalo(caster) && staff != null
                && staff.is(com.Polarice3.Goety.common.items.ModItems.NETHER_STAFF.get());
    }

    // ===================== 火球 =====================

    /** 照 Goety {@code FireballSpell.SpellResult}；强化时（不洁套/晋升之环）改发 HellBolt。 */
    private static boolean fireball(ServerLevel level, Spell spell, LivingEntity caster,
            ItemStack staff, SpellStat stat) {
        float damage = SpellConfig.FireballDamage.get().floatValue() * WandUtil.damageMultiply();
        int potency = stat.getPotency();
        int burning = stat.getBurning();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            burning += WandUtil.getLevels(com.Polarice3.Goety.common.enchantments.ModEnchantments.BURNING.get(), caster);
        }
        boolean empowered = empowered(caster);
        Vec3 look = caster.getViewVector(1.0F);
        double x = caster.getX() + look.x / 2.0D;
        double y = caster.getEyeY() - 0.2D;
        double z = caster.getZ() + look.z / 2.0D;
        Vec3 origin = new Vec3(x, y, z);
        if (ItemHelper.hasMaleficHelm(caster) && spell.rightStaff(staff)) {
            origin = MobUtil.vecFromCenterToFrontOfFace(caster, 0.5D, 0.0F);
            look = MobUtil.vecCenterFaceVector(caster, 2.0D, 0.0F);
        }
        AbstractHurtingProjectile projectile = empowered
                ? new HellBolt(origin.x, origin.y, origin.z, look.x, look.y, look.z, level)
                : new ModFireball(level, origin.x, origin.y, origin.z, look.x, look.y, look.z);
        projectile.setOwner(caster);
        applyFireballStats(projectile, caster, spell, potency, burning, damage);
        level.addFreshEntity(projectile);

        if (spell.rightStaff(staff)) {
            for (int i = 0; i < 2; ++i) {
                double dx = caster.getX() + look.x / 2.0D + level.getRandom().nextGaussian();
                double dy = caster.getEyeY() - 0.2D;
                double dz = caster.getZ() + look.z / 2.0D + level.getRandom().nextGaussian();
                Vec3 sideOrigin = new Vec3(dx, dy, dz);
                Vec3 sideLook = look;
                if (ItemHelper.hasMaleficHelm(caster)) {
                    float offset = i == 0 ? -10.0F : 10.0F;
                    sideOrigin = MobUtil.vecFromCenterToFrontOfFace(caster, 0.5D, offset);
                    sideLook = MobUtil.vecCenterFaceVector(caster, 2.0D, offset);
                }
                AbstractHurtingProjectile extra = empowered
                        ? new HellBolt(sideOrigin.x, sideOrigin.y, sideOrigin.z,
                                sideLook.x, sideLook.y, sideLook.z, level)
                        : new ModFireball(level, sideOrigin.x, sideOrigin.y, sideOrigin.z,
                                sideLook.x, sideLook.y, sideLook.z);
                extra.setOwner(caster);
                applyFireballStats(extra, caster, spell, potency, burning, damage);
                level.addFreshEntity(extra);
            }
        }
        SoundEvent sound = empowered ? ModSounds.HELL_BOLT_SHOOT.get() : SoundEvents.BLAZE_SHOOT;
        spell.playSound(level, caster, sound, 2.0F, spell.projPitch(level.getRandom()));
        return true;
    }

    private static void applyFireballStats(AbstractHurtingProjectile projectile, LivingEntity caster,
            Spell spell, int potency, int burning, float damage) {
        if (projectile instanceof ModFireball fireball) {
            if (spell.isShifting(caster)) {
                fireball.setDangerous(false);
            }
            fireball.setExtraDamage(potency);
            fireball.setFiery(burning);
        } else if (projectile instanceof HellBolt hellBolt) {
            hellBolt.setDamage(damage + potency);
            hellBolt.setFiery(burning);
        }
    }

    // ===================== 烈焰人 / 狱焰 =====================

    /** 照 Goety {@code BlazeSpell.SpellResult}；强化时（不洁套/晋升之环）改召 Inferno。 */
    private static boolean blaze(ServerLevel level, SummonSpell spell, LivingEntity caster,
            ItemStack staff, SpellStat stat) {
        spell.commonResult(level, caster);
        int potency = stat.getPotency();
        int duration = stat.getDuration();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(com.Polarice3.Goety.common.enchantments.ModEnchantments.DURATION.get(), caster) + 1;
        }
        if (spell.isShifting(caster)) {
            return true;
        }
        boolean empowered = empowered(caster);
        int count = 1;
        if (spell.rightStaff(staff)) {
            count = 2 + level.random.nextInt(4);
        }
        for (int i = 0; i < count; ++i) {
            BlazeServant servant = empowered
                    ? new Inferno(ModEntityType.INFERNO.get(), level)
                    : new BlazeServant(ModEntityType.BLAZE_SERVANT.get(), level);
            BlockPos pos = BlockFinder.SummonRadius(caster.blockPosition(), servant, level);
            if (caster.isUnderWater()) {
                pos = BlockFinder.SummonWaterRadius(caster, level);
            }
            servant.setTrueOwner(caster);
            servant.moveTo(pos, 0.0F, 0.0F);
            MobUtil.moveDownToGround(servant);
            servant.setLimitedLife(MobUtil.getSummonLifespan(level) * duration);
            servant.setPersistenceRequired();
            servant.finalizeSpawn(level, level.getCurrentDifficultyAt(caster.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null, null);
            spell.buffSummon(caster, servant, potency);
            ((ISummonSpell) spell).SummonSap(caster, servant);
            ((ISummonSpell) spell).setTarget(caster, servant);
            if (level.addFreshEntity(servant)) {
                ((ISummonSpell) spell).uponSummon(level, caster, staff, servant);
            }
            spell.summonAdvancement(caster, servant);
        }
        spell.SummonDown(caster);
        spell.playSound(level, caster, ModSounds.SUMMON_SPELL_FIERY.get());
        return true;
    }

    // ===================== 岩浆球 =====================

    /** 照 Goety {@code LavaballSpell.SpellResult}；强化时（不洁套/晋升之环）改发 HellBlast。 */
    private static boolean lavaball(ServerLevel level, Spell spell, LivingEntity caster,
            ItemStack staff, SpellStat stat) {
        int potency = stat.getPotency();
        int burning = stat.getBurning();
        float radius = (float) stat.getRadius();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            burning += WandUtil.getLevels(com.Polarice3.Goety.common.enchantments.ModEnchantments.BURNING.get(), caster);
            radius += WandUtil.getLevels(com.Polarice3.Goety.common.enchantments.ModEnchantments.RADIUS.get(), caster) / 2.0F;
        }
        boolean empowered = empowered(caster);
        Vec3 look = caster.getViewVector(1.0F);
        AbstractHurtingProjectile main = empowered
                ? new HellBlast(caster.getX() + look.x / 2.0D, caster.getEyeY() - 0.2D,
                        caster.getZ() + look.z / 2.0D, look.x, look.y, look.z, level)
                : new Lavaball(level, caster.getX() + look.x / 2.0D, caster.getEyeY() - 0.2D,
                        caster.getZ() + look.z / 2.0D, look.x, look.y, look.z);
        main.setOwner(caster);
        applyLavaballStats(main, spell, caster, staff, potency, burning, radius, true);
        level.addFreshEntity(main);

        if (spell.rightStaff(staff)) {
            for (int i = 0; i < 2; ++i) {
                double dx = caster.getX() + look.x / 2.0D + level.random.nextGaussian();
                double dz = caster.getZ() + look.z / 2.0D + level.random.nextGaussian();
                AbstractHurtingProjectile extra = empowered
                        ? new HellBlast(dx, caster.getEyeY() - 0.2D, dz, look.x, look.y, look.z, level)
                        : new Lavaball(level, dx, caster.getEyeY() - 0.2D, dz, look.x, look.y, look.z);
                extra.setOwner(caster);
                applyLavaballStats(extra, spell, caster, staff, potency, burning, radius, false);
                level.addFreshEntity(extra);
            }
        }
        spell.playSound(level, caster, SoundEvents.GHAST_SHOOT, 2.0F, spell.projPitch(level.getRandom()));
        return true;
    }

    private static void applyLavaballStats(AbstractHurtingProjectile projectile, Spell spell,
            LivingEntity caster, ItemStack staff, int potency, int burning, float radius,
            boolean mainShot) {
        if (projectile instanceof Lavaball lavaball) {
            // 照原版：主弹按 rightStaff 决定升级，副弹无条件升级
            if (!mainShot || spell.rightStaff(staff)) {
                lavaball.setUpgraded(true);
            }
            if (spell.isShifting(caster)) {
                lavaball.setDangerous(false);
            }
            lavaball.setExtraDamage(potency);
            lavaball.setFiery(burning);
            lavaball.setExplosionPower(lavaball.getExplosionPower() + radius);
        } else if (projectile instanceof HellBlast hellBlast) {
            hellBlast.setExtraDamage(potency);
            hellBlast.setRadius(hellBlast.getRadius() + radius);
            hellBlast.setFiery(burning);
        }
    }

    // ===================== 凋灵之首 / 下界流星 =====================

    /**
     * 照 Goety {@code WitherSkullSpell.SpellResult}。
     * 启示录光环版改发 {@link NetherMeteor}，这里在「主人戴晋升之环」时对齐。
     */
    private static boolean witherSkull(ServerLevel level, Spell spell, LivingEntity caster,
            ItemStack staff, SpellStat stat) {
        Vec3 look = caster.getViewVector(1.0F);
        float extraBlast = (float) (stat.getRadius()
                + WandUtil.getLevels(com.Polarice3.Goety.common.enchantments.ModEnchantments.RADIUS.get(), caster) / 2.0F);
        boolean halo = ownerHasHalo(caster);
        if (halo) {
            // 启示录光环版：NetherMeteor（带 potency / burning / radius 加成）
            NetherMeteor meteor = new NetherMeteor(level,
                    caster.getX() + look.x / 2.0D, caster.getEyeY() - 0.2D,
                    caster.getZ() + look.z / 2.0D, look.x, look.y, look.z);
            meteor.setOwner(caster);
            if (spell.isShifting(caster)) {
                meteor.setDangerous(true);
            }
            meteor.setExtraDamage((float) WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.POTENCY.get(), caster));
            meteor.setFiery(WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.BURNING.get(), caster));
            meteor.setExplosionPower(meteor.getExplosionPower() + extraBlast);
            level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                    SoundEvents.BLAZE_SHOOT, caster.getSoundSource(), 1.0F, 1.0F);
            level.addFreshEntity(meteor);
            return true;
        }
        ModWitherSkull main = new ModWitherSkull(
                caster.getX() + look.x / 2.0D, caster.getEyeY() - 0.2D,
                caster.getZ() + look.z / 2.0D, look.x, look.y, look.z, level);
        main.setOwner(caster);
        applyWitherSkullStats(main, spell, caster, stat, extraBlast);
        level.addFreshEntity(main);
        if (spell.rightStaff(staff)) {
            for (int i = 0; i < 2; ++i) {
                ModWitherSkull extra = new ModWitherSkull(
                        caster.getX() + look.x / 2.0D + level.random.nextGaussian(),
                        caster.getEyeY() - 0.2D,
                        caster.getZ() + look.z / 2.0D + level.random.nextGaussian(),
                        look.x, look.y, look.z, level);
                extra.setOwner(caster);
                applyWitherSkullStats(extra, spell, caster, stat, extraBlast);
                level.addFreshEntity(extra);
            }
        }
        spell.playSound(level, caster, 2.0F,
                (caster.getRandom().nextFloat() - caster.getRandom().nextFloat()) * 0.2F + 1.0F);
        return true;
    }

    private static void applyWitherSkullStats(ModWitherSkull skull, Spell spell, LivingEntity caster,
            SpellStat stat, float extraBlast) {
        if (spell.isShifting(caster)) {
            skull.setDangerous(true);
        }
        skull.setExtraDamage(stat.getPotency() + WandUtil.getPotencyLevel(caster));
        skull.setFiery(stat.getBurning() + WandUtil.getLevels(
                com.Polarice3.Goety.common.enchantments.ModEnchantments.BURNING.get(), caster));
        skull.setExplosionPower(skull.getExplosionPower() + extraBlast);
    }

    // ===================== 旋风 / 火焰龙卷 =====================

    /**
     * 照 Goety {@code CycloneSpell.SpellResult}；启示录光环版换成
     * {@link FireTornado} 并用它自己那套硬编码数值（和原版不同），所以单独分支。
     */
    private static boolean cyclone(ServerLevel level, Spell spell, LivingEntity caster,
            ItemStack staff, SpellStat stat) {
        Vec3 view = caster.getViewVector(1.0F);
        LivingEntity target = spell.getTarget(caster);
        if (ownerHasHalo(caster)) {
            // 启示录光环版：FireTornado（无目标也走同一支），数值照启示录 Mixin
            FireTornado tornado = new FireTornado(level,
                    caster.getX() + view.x / 2.0D, caster.getEyeY() - 0.2D,
                    caster.getZ() + view.z / 2.0D, view.x, view.y, view.z);
            tornado.setOwnerId(caster.getUUID());
            if (target != null) {
                tornado.setTarget(target);
            }
            float size = 2.0F;
            float damage = 7.0F;
            if (spell.rightStaff(staff)) {
                size += 1.0F;
                damage += 1.0F;
            }
            tornado.setOwner(caster);
            tornado.setDamage(damage * (WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.POTENCY.get(), caster) + 1));
            tornado.setTotalLife(2400 * (WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.DURATION.get(), caster) + 1));
            tornado.setBoltSpeed(WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.VELOCITY.get(), caster));
            tornado.setSize(size + (float) WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.RADIUS.get(), caster) / 10.0F);
            level.addFreshEntity(tornado);
            level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                    ModSounds.APOSTLE_PREPARE_SPELL.get(), caster.getSoundSource(), 1.0F, 1.0F);
            return true;
        }

        int potency = stat.getPotency();
        int duration = stat.getDuration();
        float velocity = stat.getVelocity();
        double radius = stat.getRadius();
        Vec3 dir = view;
        if (target != null) {
            dir = new Vec3(target.getX() - caster.getX(),
                    target.getY(0.5D) - caster.getY(0.5D), target.getZ() - caster.getZ());
        }
        AbstractCyclone cyclone = CuriosFinder.hasUnholySet(caster)
                ? new FireTornado(level, caster, dir.x, dir.y, dir.z)
                : new Cyclone(level, caster, dir.x, dir.y, dir.z);
        cyclone.setOwner(caster);
        if (target != null) {
            cyclone.setTarget(target);
        }
        if (spell.rightStaff(staff)) {
            radius += 1.0F;
            potency += 1;
        }
        if (WandUtil.enchantedFocus(caster)) {
            potency *= (WandUtil.getPotencyLevel(caster) + 1);
            duration *= (WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.DURATION.get(), caster) + 1);
            velocity += WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.VELOCITY.get(), caster);
            radius += (WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.RADIUS.get(), caster) / 10.0F);
        }
        cyclone.setDamage(potency);
        cyclone.setTotalLife(duration);
        cyclone.setBoltSpeed((int) velocity);
        cyclone.setSize((float) radius);
        cyclone.setPos(caster.getX() + view.x / 2.0D, caster.getEyeY() - 0.2D, caster.getZ() + view.z / 2.0D);
        level.addFreshEntity(cyclone);
        spell.playSound(level, caster, 1.0F, 1.0F);
        return true;
    }

    // ===================== 恶魂 / 恶魇 =====================

    /** 照 Goety {@code GhastSpell.SpellResult}；光环版强制召 Malghast（位置重算，照启示录 Mixin）。 */
    private static boolean ghast(ServerLevel level, SummonSpell spell, LivingEntity caster,
            ItemStack staff, SpellStat stat) {
        spell.commonResult(level, caster);
        int potency = stat.getPotency();
        int duration = stat.getDuration();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(
                    com.Polarice3.Goety.common.enchantments.ModEnchantments.DURATION.get(), caster) + 1;
        }
        if (spell.isShifting(caster)) {
            return true;
        }
        boolean halo = ownerHasHalo(caster) && spell.rightStaff(staff);
        boolean nether = spell.NetherPower(caster);
        int count = 3;
        if (spell.rightStaff(staff)) {
            count = 3 + level.random.nextInt(3);
        }
        if (nether) {
            count -= 2;
        }
        for (int i = 0; i < count; ++i) {
            BlockPos pos;
            Malghast ghast;
            if (halo) {
                // 启示录光环版：位置重算在主人脚下 5×5，实体强制 Malghast
                pos = caster.blockPosition().offset(-2 + caster.getRandom().nextInt(5), 1,
                        -2 + caster.getRandom().nextInt(5));
                ghast = new Malghast(ModEntityType.MALGHAST.get(), level);
                ghast.setTrueOwner(caster);
                ghast.moveTo(pos, caster.getYRot(), 0.0F);
                ghast.finalizeSpawn(level, level.getCurrentDifficultyAt(pos),
                        MobSpawnType.MOB_SUMMONED, null, null);
                ((ISummonSpell) spell).SummonSap(caster, ghast);
                int boost = net.minecraft.util.Mth.clamp(potency, 0, 10);
                ghast.setFireBallDamage(boost - EffectsUtil.getAmplifierPlus(caster,
                        net.minecraft.world.effect.MobEffects.WEAKNESS));
                float extraBlast = net.minecraft.util.Mth.clamp(potency, 0,
                        SpellConfig.MaxRadiusLevel.get()) / 2.5F;
                ghast.setExplosionPower(ghast.getExplosionPower() + extraBlast);
                ((ISummonSpell) spell).setTarget(caster, ghast);
                level.addFreshEntity(ghast);
                spell.summonAdvancement(caster, ghast);
                continue;
            }
            pos = caster.blockPosition().offset(-2 + caster.getRandom().nextInt(5), 1,
                    -2 + caster.getRandom().nextInt(5));
            ghast = new MiniGhast(ModEntityType.MINI_GHAST.get(), level);
            if (nether) {
                ghast = new GhastServant(ModEntityType.GHAST_SERVANT.get(), level);
                if (CuriosFinder.hasUnholySet(caster)) {
                    ghast = new Malghast(ModEntityType.MALGHAST.get(), level);
                }
                pos = BlockFinder.SummonFlyingRadius(caster.blockPosition().above(2), ghast, level, 12);
            }
            ghast.setTrueOwner(caster);
            ghast.moveTo(pos, caster.getYRot(), 0.0F);
            ghast.finalizeSpawn(level, level.getCurrentDifficultyAt(pos),
                    MobSpawnType.MOB_SUMMONED, null, null);
            ghast.setLimitedLife(MobUtil.getSummonLifespan(level) * duration);
            ((ISummonSpell) spell).SummonSap(caster, ghast);
            int boost = net.minecraft.util.Mth.clamp(potency, 0, 10);
            ghast.setFireBallDamage(boost - EffectsUtil.getAmplifierPlus(caster,
                    net.minecraft.world.effect.MobEffects.WEAKNESS));
            float extraBlast = net.minecraft.util.Mth.clamp(potency, 0,
                    SpellConfig.MaxRadiusLevel.get()) / 2.5F;
            ghast.setExplosionPower(ghast.getExplosionPower() + extraBlast);
            ((ISummonSpell) spell).setTarget(caster, ghast);
            if (level.addFreshEntity(ghast)) {
                ((ISummonSpell) spell).uponSummon(level, caster, staff, ghast);
            }
            spell.summonAdvancement(caster, ghast);
        }
        spell.SummonDown(caster);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.SUMMON_SPELL.get(), caster.getSoundSource(), 1.0F, 1.0F);
        return true;
    }

    // ===================== 僵尸（光环分支：猪灵蛮兵） =====================

    /** 照启示录 {@code ZombieSpellMixin} 的光环版：改召 {@link ZPiglinBruteServant}。 */
    private static boolean zombieHalo(ServerLevel level, SummonSpell spell, LivingEntity caster,
            SpellStat stat) {
        spell.commonResult(level, caster);
        boolean shifting = spell.isShifting(caster);
        int count = shifting ? 1 : 2 + level.random.nextInt(4);
        for (int i = 0; i < count; ++i) {
            ZPiglinBruteServant brute = new ZPiglinBruteServant(
                    ModEntityType.ZPIGLIN_BRUTE_SERVANT.get(), level);
            BlockPos pos = BlockFinder.SummonRadius(caster.blockPosition(), brute, level);
            if (caster.isUnderWater()) {
                pos = BlockFinder.SummonWaterRadius(caster, level);
            }
            brute.setTrueOwner(caster);
            brute.moveTo(pos, 0.0F, 0.0F);
            MobUtil.moveDownToGround(brute);
            brute.setPersistenceRequired();
            brute.finalizeSpawn(level, level.getCurrentDifficultyAt(caster.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null, null);
            if (stat.getPotency() > 0) {
                int boost = net.minecraft.util.Mth.clamp(stat.getPotency() - 1, 0, 10);
                brute.addEffect(new MobEffectInstance(GoetyEffects.BUFF.get(),
                        EffectsUtil.infiniteEffect(), boost, false, false));
            }
            if (shifting) {
                // 照启示录 ZombieSpellMixin：潜行时升级 + 下界合金套 + 移动速度
                brute.setUpgraded(true);
                brute.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_AXE));
                brute.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
                brute.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                brute.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
                brute.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
                brute.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                        EffectsUtil.infiniteEffect(), 1, false, false, true));
            }
            ((ISummonSpell) spell).SummonSap(caster, brute);
            ((ISummonSpell) spell).setTarget(caster, brute);
            level.addFreshEntity(brute);
            spell.summonAdvancement(caster, brute);
        }
        spell.SummonDown(caster);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.SUMMON_SPELL_FIERY.get(), caster.getSoundSource(), 1.0F, 1.0F);
        return true;
    }

    // ===================== 城壁（光环分支：黑曜石方尖碑） =====================

    /**
     * 照启示录 {@code BarricadeSpellMixin} 的光环版：在视线命中的方块上方立
     * {@link ObsidianMonolith}。启示录原本还会把方尖碑记进玩家的
     * {@code PlayerAbilityHelper}，那是 Player 专用接口，仆从这边跳过。
     */
    private static boolean barricadeHalo(ServerLevel level, Spell spell, LivingEntity caster,
            SpellStat stat) {
        HitResult hit = spell.rayTrace(level, caster, 16, 3.0D);
        if (!(hit instanceof BlockHitResult blockHit)) {
            return true;
        }
        BlockPos pos = blockHit.getBlockPos().above();
        Vec3 center = Vec3.atBottomCenterOf(pos);
        ObsidianMonolith monolith = (ObsidianMonolith) ModEntityType.OBSIDIAN_MONOLITH.get()
                .create(level);
        if (monolith == null) {
            return true;
        }
        monolith.setTrueOwner(caster);
        monolith.moveTo(center.x, center.y, center.z);
        monolith.finalizeSpawn(level, level.getCurrentDifficultyAt(pos),
                MobSpawnType.MOB_SUMMONED, null, null);
        level.addFreshEntity(monolith);
        return true;
    }
}
