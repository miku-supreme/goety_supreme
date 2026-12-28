package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.PrisonServantResolver;
import com.Polarice3.Goety.api.entities.IOwned;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 警卫和傀儡共享收监流程。是否触发、如何选监狱及收监后的表现由各自的技能决定。 */
final class PrisonCapture {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final ResourceLocation PRISONER = ResourceLocation.fromNamespaceAndPath("goety", "prisoner");

    private PrisonCapture() {}

    private static EntityType<?> resolve(ServerLevel level, LivingEntity victim) {
        EntityType<?> type = victim.getType();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (id == null || isCaptureBanned(id)) return null;
        // 特判不得回退到后缀匹配，否则 villager 会误选 zombie_villager_servant。
        if (type == EntityType.VILLAGER) {
            EntityType<?> prisoner = BuiltInRegistries.ENTITY_TYPE.getOptional(PRISONER).orElse(null);
            if (prisoner == null) {
                LOGGER.warn("[goety_supreme] 村民收押时找不到 goety:prisoner，已跳过转化（{} {} {} @ {}）",
                        victim.getX(), victim.getY(), victim.getZ(), level.dimension().location());
            }
            return prisoner;
        }
        // 不能用 instanceof Zombie，以免误收僵尸村民、尸壳和溺尸。
        if (type == EntityType.ZOMBIE || victim instanceof PrisonZombie) {
            return ModEntityTypes.PRISON_ZOMBIE_SERVANT.get();
        }
        return PrisonServantResolver.resolve(level, id, victim.getMaxHealth());
    }

    static Mob convert(ServerLevel level, LivingEntity victim, LivingEntity owner,
                       float healthPercent, float minimumHealth, Consumer<Mob> place) {
        if (owner == null || victim instanceof Player || victim.isRemoved() || victim.level() != level) return null;
        EntityType<?> type = resolve(level, victim);
        if (type == null || !(type.create(level) instanceof Mob servant) || !(servant instanceof IOwned owned)) return null;
        servant.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), victim.getXRot());
        owned.setTrueOwner(owner);
        owned.setOwnerId(owner.getUUID());
        servant.finalizeSpawn(level, level.getCurrentDifficultyAt(victim.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        transferVictimNbt(victim, servant);
        // load 会读回位置与归属；无有效监狱时仍应出现在目标原处。
        servant.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), victim.getXRot());
        owned.setTrueOwner(owner);
        owned.setOwnerId(owner.getUUID());
        owned.setHostile(false);
        owned.setNatural(false);
        servant.setHealth(Math.max(minimumHealth, servant.getMaxHealth() * healthPercent / 100.0F));
        servant.setPersistenceRequired();
        place.accept(servant);
        if (!level.addFreshEntity(servant)) return null;
        victim.discard();
        return servant;
    }

    private static boolean isCaptureBanned(ResourceLocation id) {
        return id.equals(ResourceLocation.fromNamespaceAndPath("goety", "vizier_clone"))
                || id.equals(ResourceLocation.fromNamespaceAndPath("minecraft", "ender_dragon"))
                || id.equals(ResourceLocation.fromNamespaceAndPath("goety", "ender_keeper"))
                || id.equals(ResourceLocation.fromNamespaceAndPath("goety", "obsidian_monolith"))
                || id.equals(ResourceLocation.fromNamespaceAndPath("twilightforest", "lich"))
                || id.equals(ResourceLocation.fromNamespaceAndPath("goetyawaken", "hostile_mushroom_monstrosity"));
    }

    private static final java.util.List<String> CAPTURE_CARRY_BAN = java.util.List.of(
            "id", "UUID", "UUIDMost", "UUIDLeast", "Pos", "Motion", "Rotation",
            "FallDistance", "Fire", "Air", "Health", "AbsorptionAmount", "HurtTime",
            "HurtByTimestamp", "DeathTime", "AttributeModifiers", "Passengers",
            "Team", "Tags", "Owner", "Leashed", "DataOwner", "PersistenceRequired",
            "Invulnerable", "HandItems", "ArmorItems", "bodyArmorItem", "Saddle", "GoetyOwner");

    private static void transferVictimNbt(LivingEntity victim, LivingEntity servant) {
        CompoundTag carry = new CompoundTag();
        try {
            victim.saveWithoutId(carry);
        } catch (RuntimeException | LinkageError ignored) {
            return;
        }
        for (String ban : CAPTURE_CARRY_BAN) {
            carry.remove(ban);
        }
        carry.putFloat("Health", servant.getMaxHealth());
        try {
            servant.load(carry);
        } catch (RuntimeException | LinkageError ignored) {
        }
        net.minecraft.world.entity.EquipmentSlot[] slots = {
                net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                net.minecraft.world.entity.EquipmentSlot.OFFHAND,
                net.minecraft.world.entity.EquipmentSlot.HEAD,
                net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.FEET};
        for (net.minecraft.world.entity.EquipmentSlot slot : slots) {
            ItemStack worn = victim.getItemBySlot(slot);
            if (!worn.isEmpty()) {
                servant.setItemSlot(slot, worn.copy());
            }
        }
    }
}
