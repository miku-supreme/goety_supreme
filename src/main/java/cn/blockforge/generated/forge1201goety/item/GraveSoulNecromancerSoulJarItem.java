package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ReviveCooldown;
import cn.blockforge.generated.goetysupreme.util.ServantFeedHeal;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/** 迷你墓灵魂罐：可升级墓灵死灵法师，也可像常规魂罐一样复活它。 */
public class GraveSoulNecromancerSoulJarItem extends ReviveServantItem {
    private static final String ENTITY_TAG = "GraveSoulNecromancer";
    private static final String OWNER_TAG = "GraveSoulNecromancerOwner";

    public GraveSoulNecromancerSoulJarItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static boolean tryFeed(AbstractNecromancer necromancer, Player player, ItemStack stack,
            InteractionHand hand) {
        if (!(necromancer instanceof GraveSoulNecromancerServant graveSoul)
                || player == null || stack == null || !isGraveSoulJar(stack)
                || graveSoul.getTrueOwner() != player
                || graveSoul.getNecroLevel() >= GraveSoulNecromancerServant.maxGraveLevel()
                || ReviveCooldown.isOnCooldown(player, stack)) {
            return false;
        }
        if (!necromancer.level().isClientSide) {
            graveSoul.setNecroLevel(graveSoul.getNecroLevel() + 1);
            ReviveCooldown.grantAfterRevive(player, stack);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            if (necromancer.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SOUL, graveSoul.getX(), graveSoul.getY(0.8D), graveSoul.getZ(),
                        24, 0.4D, 0.7D, 0.4D, 0.02D);
            }
            player.swing(hand);
        }
        return true;
    }

    private static boolean isGraveSoulJar(ItemStack stack) {
        return stack.is(GeneratedMod.MINI_GRAVE_SOUL_JAR.get());
    }

    public static void storeNecromancer(GraveSoulNecromancerServant necromancer, ItemStack stack, Player owner) {
        CompoundTag entityTag = new CompoundTag();
        necromancer.save(entityTag);
        stack.getOrCreateTag().put(ENTITY_TAG, entityTag);
        if (owner != null) {
            stack.getOrCreateTag().putUUID(OWNER_TAG, owner.getUUID());
            ReviveCooldown.grantOnDelivery(owner, stack);
        }
    }

    private static CompoundTag storedNecromancerTag(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return null;
        }
        if (tag.contains(ENTITY_TAG, CompoundTag.TAG_COMPOUND)) {
            return tag.getCompound(ENTITY_TAG);
        }
        // 兼容此前使用 Goety ReviveServantItem 保存格式的魂罐。
        if (tag.contains("entity", CompoundTag.TAG_COMPOUND)) {
            CompoundTag legacy = tag.getCompound("entity");
            String id = legacy.getString("entity");
            if (id.isEmpty()) {
                id = legacy.getString("id");
            }
            if ("goety_supreme:haunt_necromancer_servant".equals(id)
                    || "goety_supreme:grave_soul_necromancer_servant".equals(id)) {
                return legacy;
            }
        }
        return null;
    }

    private static GraveSoulNecromancerServant getStoredNecromancer(ItemStack stack, Level level) {
        CompoundTag entityTag = storedNecromancerTag(stack);
        if (entityTag == null) {
            return null;
        }
        GraveSoulNecromancerServant necromancer = ModEntityTypes.HAUNT_NECROMANCER_SERVANT.get().create(level);
        if (necromancer != null) {
            necromancer.load(entityTag);
        }
        return necromancer;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!isGraveSoulJar(stack)) {
            return InteractionResult.PASS;
        }
        if (ReviveCooldown.isOnCooldown(player, stack)) {
            return InteractionResult.FAIL;
        }
        if (target instanceof AbstractNecromancer necromancer
                && tryFeed(necromancer, player, stack, hand)) {
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        GraveSoulNecromancerServant stored = getStoredNecromancer(stack, player.level());
        if (stored != null && isHauntBody(target)) {
            return reviveStored(stack, player, target, hand, stored);
        }
        return InteractionResult.PASS;
    }

    private InteractionResult reviveStored(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand, GraveSoulNecromancerServant stored) {
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || (tag.hasUUID(OWNER_TAG)
                ? !tag.getUUID(OWNER_TAG).equals(player.getUUID())
                : stored.getTrueOwner() != player)) {
            return InteractionResult.PASS;
        }
        ServerLevel server = (ServerLevel) player.level();
        if (!ServantLimits.hasRoom(server, player, stored.getType())) {
            return InteractionResult.CONSUME;
        }
        stored.moveTo(target.getX(), target.getY(), target.getZ(), player.getYRot(), 0.0F);
        stored.setTrueOwner(player);
        stored.setHealth(stored.getMaxHealth());
        stored.setPersistenceRequired();
        if (!server.addFreshEntity(stored)) {
            return InteractionResult.FAIL;
        }
        target.discard();
        ReviveCooldown.grantAfterRevive(player, stack);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.swing(hand);
        server.sendParticles(ParticleTypes.SOUL, stored.getX(), stored.getY(1.0D), stored.getZ(),
                24, 0.4D, 0.7D, 0.4D, 0.01D);
        return InteractionResult.sidedSuccess(false);
    }

    private static boolean isHauntBody(LivingEntity target) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        return key != null && key.equals(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goety", "haunt"));
    }
}
