package cn.blockforge.generated.goetysupreme.ai;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.ServantMineAvoidance;
import com.Polarice3.Goety.common.entities.projectiles.GroundProjectile;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.common.entities.projectiles.ScatterMine;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 每个仆从的局部导航快照。共享记忆只存位置和标识，不持有世界或实体引用。 */
public final class PlayerMobHazards extends GroundPathNavigation {
    private record Warning(UUID owner, BlockPos pos, UUID source, long until) {}
    private static final Map<Level, List<Warning>> WARNINGS = new WeakHashMap<>();
    private List<AABB> zones = List.of();
    private long sampled = Long.MIN_VALUE;
    private boolean detouring;

    public PlayerMobHazards(PlayerMobServant servant, Level level) {
        super(servant, level);
    }

    private static boolean friendly(PlayerMobServant self, Entity caster) {
        return caster != null && (caster == self || caster == self.getTrueOwner()
                || caster == self.getMasterOwner() || caster instanceof LivingEntity living && MobUtil.areAllies(living, self));
    }

    private static AABB danger(PlayerMobServant self, Entity e) {
        if (!e.isAlive()) return null;
        if (e instanceof ScatterMine mine) {
            if (friendly(self, mine.getOwner())) return null;
            // Goety ScatterMine.trigger 使用的实际触发箱。
            double r = 0.6D + mine.getExtraRadius();
            return mine.getBoundingBox().inflate(r, r / 2, r);
        }
        if (e instanceof GroundProjectile ground) {
            if (friendly(self, ground.getOwner()) || ground instanceof Hellfire && ground.lifeTicks <= 13) return null;
            return e.getBoundingBox();
        }
        if (e instanceof AreaEffectCloud cloud && !friendly(self, cloud.getOwner())
                && cloud.getPotion().getEffects().stream().anyMatch(effect -> effect.getEffect().getCategory() == MobEffectCategory.HARMFUL)) {
            return cloud.getBoundingBox();
        }
        if (e instanceof Projectile p && !(p instanceof AbstractArrow) && !p.onGround()
                && p.getOwner() instanceof LivingEntity caster && !friendly(self, caster)
                && self.isHostileTowardServant(caster) && p.getDeltaMovement().lengthSqr() < self.getSpeed() * self.getSpeed()) {
            return p.getBoundingBox().expandTowards(p.getDeltaMovement());
        }
        return null;
    }

    public static void remember(PlayerMobServant self, DamageSource damage, int duration) {
        if (self.level().isClientSide || !self.isAlive()) return;
        Entity direct = damage.getDirectEntity();
        if (friendly(self, damage.getEntity())) return;
        // 近战、摔落、饥饿和持续燃烧不是地面法术；爆炸的直接来源可能是远处施法者。
        boolean blast = damage.is(DamageTypeTags.IS_EXPLOSION);
        if (direct instanceof LivingEntity && !blast) return;
        if (direct instanceof AbstractArrow || damage.is(DamageTypeTags.IS_FALL)) return;
        Entity local = direct != null && !(direct instanceof LivingEntity)
                && direct.getBoundingBox().intersects(self.getBoundingBox()) ? direct : null;
        if (!blast && local == null) {
            // 无直接来源的持续药效不能作为陷阱。只在脚边有法术实体时记录位置。
            boolean spell = !self.level().getEntities(self, self.getBoundingBox(), e ->
                    e instanceof com.Polarice3.Goety.api.entities.ISpellEntity || e instanceof AreaEffectCloud).isEmpty();
            if (!spell || damage.typeHolder().unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(true)) return;
        }
        if (local instanceof Projectile
                && local.getDeltaMovement().lengthSqr() > self.getSpeed() * self.getSpeed()) return;
        UUID group = group(self);
        var list = WARNINGS.computeIfAbsent(self.level(), ignored -> new ArrayList<>());
        BlockPos pos = self.blockPosition();
        long now = self.level().getGameTime();
        list.removeIf(w -> w.until <= now || w.owner.equals(group) && w.pos.equals(pos));
        list.add(new Warning(group, pos, local == null || blast ? null : local.getUUID(), now + duration));
    }

    private static UUID group(PlayerMobServant self) {
        return self.getOwnerId() == null ? self.getUUID() : self.getOwnerId();
    }

    private static List<AABB> scan(Level level, PlayerMobServant self, AABB box) {
        List<AABB> areas = new ArrayList<>();
        for (Entity e : level.getEntities(self, box, e -> e instanceof ScatterMine || e instanceof GroundProjectile
                || e instanceof AreaEffectCloud || e instanceof Projectile)) {
            AABB area = danger(self, e);
            if (area != null) areas.add(area);
        }
        var warnings = WARNINGS.get(level);
        if (warnings != null && level instanceof net.minecraft.server.level.ServerLevel server) {
            UUID owner = group(self);
            warnings.removeIf(w -> w.until <= level.getGameTime() || w.source != null && server.getEntity(w.source) == null);
            for (Warning w : warnings) {
                if (!w.owner.equals(owner)) continue;
                Entity source = w.source == null ? null : server.getEntity(w.source);
                AABB area = source == null ? new AABB(w.pos) : source.getBoundingBox();
                if (area.intersects(box)) areas.add(area);
            }
        }
        return areas;
    }

    private void refresh() {
        if (sampled == mob.tickCount || level.isClientSide) return;
        sampled = mob.tickCount;
        zones = scan(level, (PlayerMobServant)mob, mob.getBoundingBox().inflate(ServantMineAvoidance.SCAN_RADIUS));
    }

    private boolean unsafe(AABB box) {
        for (AABB zone : zones) if (zone.intersects(box)) return true;
        return false;
    }

    public static boolean landing(Level level, PlayerMobServant self, AABB box) {
        if (level.isClientSide) return false;
        for (var zone : scan(level, self, box.inflate(ServantMineAvoidance.DESTINATION_CLEARANCE))) {
            if (zone.intersects(box)) return true;
        }
        return false;
    }

    public boolean trapped() {
        refresh();
        return unsafe(mob.getBoundingBox());
    }

    public boolean crosses(Vec3 step) {
        refresh();
        return !unsafe(mob.getBoundingBox()) && unsafe(mob.getBoundingBox().expandTowards(step));
    }

    @Override public void tick() {
        refresh();
        boolean blocked = !isDone() && crosses(getPath().getNextEntityPos(mob).subtract(mob.position()));
        if (blocked && !detouring) recomputePath();
        detouring = blocked;
        super.tick();
    }

    @Override protected PathFinder createPathFinder(int limit) {
        nodeEvaluator = new WalkNodeEvaluator() {
            @Override public int getNeighbors(Node[] nodes, Node current) {
                int count = super.getNeighbors(nodes, current);
                refresh();
                if (zones.isEmpty()) return count;
                for (int i = 0; i < count; i++) {
                    Node n = nodes[i];
                    AABB body = mob.getDimensions(mob.getPose()).makeBoundingBox(n.x + 0.5, n.y, n.z + 0.5);
                    if (unsafe(body)) n.costMalus = Math.max(n.costMalus, BlockPathTypes.DANGER_OTHER.getMalus());
                }
                return count;
            }
        };
        nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(nodeEvaluator, limit);
    }
}
