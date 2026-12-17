package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.entities.IOwned;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Explosion;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

/**
 * 本模组生物/弹体爆炸的统一友军保护。
 *
 * <p>覆盖黑大帅的凋零之首、海晶石士兵爆炸箭、蛇龙火焰火球、蛇龙佩尔陨石，
 * 以及以后新增的本模组爆炸源：爆炸命中前从受影响列表移除施放者的主人/友军，
 * 使其既不吃爆炸伤害，也不被爆炸击飞；不改方块破坏、不改非本模组爆炸。
 * 凋零之首的直击另在 {@link #onLivingAttack(LivingAttackEvent)} 里按同一套友军判定取消。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class ModExplosionFriendlyFire {

    private ModExplosionFriendlyFire() {
    }

    @SubscribeEvent
    public static void onDetonate(ExplosionEvent.Detonate event) {
        Explosion explosion = event.getExplosion();
        event.getAffectedEntities().removeIf(target->SpellLineage.protectedHit(explosion.getDirectSourceEntity(),
                explosion.getIndirectSourceEntity(),target) || SpellLineage.protects(explosion.getDamageSource().getDirectEntity(),target));
        LivingEntity origin = resolveOrigin(explosion);
        if (origin == null || !isModSource(explosion.getDirectSourceEntity(), origin)) {
            return;
        }
        List<Entity> affected = event.getAffectedEntities();
        affected.removeIf(entity -> isAlly(origin, entity));
    }

    /**
     * 黑大帅的凋零之首（EnhancedWitherSkull / ServantWitherSkull / 原版 WitherSkull）直击友军时取消，
     * 与现有 WitherServantFriendlyFire 对凋灵仆从弹体的直击保护一致；爆炸伤害由 onDetonate 处理。
     */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        Entity direct = event.getSource().getDirectEntity();
        if(SpellLineage.protectedHit(direct,event.getSource().getEntity(),event.getEntity())){
            event.setCanceled(true);
            return;
        }
        if (!(direct instanceof WitherSkull)) {
            return;
        }
        LivingEntity origin = unwrap(direct);
        if (origin == null || !isModSource(direct, origin)) {
            return;
        }
        if (isAlly(origin, event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @Nullable
    private static LivingEntity resolveOrigin(Explosion explosion) {
        LivingEntity origin = unwrap(explosion.getDirectSourceEntity());
        if (origin == null) {
            origin = unwrap(explosion.getIndirectSourceEntity());
        }
        if (origin == null) {
            origin = unwrap(explosion.getDamageSource().getEntity());
        }
        if (origin == null) {
            origin = unwrap(explosion.getDamageSource().getDirectEntity());
        }
        return origin;
    }

    @Nullable
    private static LivingEntity unwrap(@Nullable Entity entity) {
        Entity current = entity;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current instanceof ModExplosionOwner provider) {
                current = provider.getExplosionOwner();
                continue;
            }
            if (current instanceof Projectile projectile) {
                current = projectile.getOwner();
                continue;
            }
            if (current instanceof LivingEntity living) {
                return living;
            }
            if (current instanceof IOwned owned) {
                current = owned.getTrueOwner();
                continue;
            }
            if (current instanceof OwnableEntity ownable) {
                current = ownable.getOwner();
                continue;
            }
            return null;
        }
        return null;
    }

    private static boolean isModSource(Entity direct, LivingEntity origin) {
        return isModEntity(direct) || isModEntity(origin);
    }

    private static boolean isModEntity(@Nullable Entity entity) {
        if (entity == null) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id != null && GeneratedMod.MOD_ID.equals(id.getNamespace());
    }

    /**
     * 沿用工程统一友军判定：ServantFaction 管主人/同主人仆从/IOwned/OwnableEntity，
     * RagingStarSupport 管双方 isAlliedTo 与主人关系，覆盖队伍、跨模组宠物和嵌套主人链。
     */
    private static boolean isAlly(LivingEntity origin, @Nullable Entity entity) {
        if (entity == null) {
            return false;
        }
        if (entity == origin) {
            return true;
        }
        if (origin.isAlliedTo(entity) || entity.isAlliedTo(origin)) {
            return true;
        }
        if (ServantFaction.isAllyOf(origin, entity)) {
            return true;
        }
        return entity instanceof LivingEntity target && RagingStarSupport.isFriendlyUnit(origin, target);
    }
}
