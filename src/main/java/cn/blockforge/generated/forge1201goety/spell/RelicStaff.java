package cn.blockforge.generated.goetysupreme.spell;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.magic.SummonSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

final class RelicStaff {
    private RelicStaff() {}
    static boolean axis(ItemStack stack) { return matches(stack, "goeticlegacy", "axis_mundi"); }
    static boolean winds(ItemStack stack) { return matches(stack, "goeticlegacy", "eight_winds_staff"); }
    static boolean key(ItemStack stack) { return matches(stack, "goetyominous", "key_of_rlyeh"); }

    private static boolean matches(ItemStack stack, String mod, String path) {
        if (stack == null || stack.isEmpty() || !ModList.get().isLoaded(mod)) return false;
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !mod.equals(id.getNamespace()) || !path.equals(id.getPath())) return false;
        if (!mod.equals("goeticlegacy")) return true;
        try {
            Object item = stack.getItem();
            int tier = (Integer)item.getClass().getMethod("getStaffLevel").invoke(item);
            if (tier < 2) return false;
            return !path.equals("axis_mundi") || Boolean.TRUE.equals(Class.forName(
                    "com.qoocies.goeticlegacy.utils.goety.AxisStaffEnhancement").getMethod("masterEnabled").invoke(null));
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            return false;
        }
    }

    static int available(ServerLevel level, LivingEntity caster, SummonSpell spell, int requested) {
        int remaining = spell.summonLimit();
        var matches = spell.summonPredicate();
        for (var entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && living.isAlive() && entity instanceof IOwned owned
                    && matches.test(living) && owned.getTrueOwner() == caster && --remaining <= 0) return 0;
        }
        return Math.min(requested, remaining);
    }

    // 复用哨戒的两格半径及沉降仆从的三格外圈，保留浮点坐标以免六边形变形。
    static boolean place(ServerLevel level, LivingEntity caster, LivingEntity mob, int index, int vertices, boolean floating) {
        double angle = Math.toRadians(caster.getYRot()) + (index + (vertices == 4 ? 0.5 : 0)) * Math.PI * 2 / vertices;
        double radius = floating ? 2 : 3;
        mob.moveTo(caster.getX() - radius * Math.sin(angle), caster.getY() + (floating ? 1 : 0),
                caster.getZ() + radius * Math.cos(angle), floating ? 0 : caster.getYRot(), 0);
        return level.hasChunkAt(mob.blockPosition()) && level.noCollision(mob)
                && level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox()).isEmpty();
    }
}
