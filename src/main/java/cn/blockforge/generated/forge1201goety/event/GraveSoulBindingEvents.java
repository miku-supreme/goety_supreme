package cn.blockforge.generated.goetysupreme.event;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.joml.Vector3f;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.GraveSoulNecromancerServant;

/** 墓魂缠身：接入命令聚晶真实命令入口，按碰撞箱接近绑定墓灵巨像。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class GraveSoulBindingEvents {
    private static final String BOUND = "GoetySupremeGraveSoulBound";
    private static final String BOUND_OWNER = "GoetySupremeGraveSoulOwner";
    private static final String BOUND_NECRO = "GoetySupremeGraveSoulNecromancer";
    private static final String BOUND_LEVEL = "GoetySupremeGraveSoulLevel";
    private static final String BOUND_DATA = "GoetySupremeGraveSoulEntityData";
    private static final String BOUND_HAUNT = "GoetySupremeBoundGraveGolem";
    private static final String COMMAND_FOCUS = "goety:command_focus";
    private static final String GRAVE_GOLEM = "goety:grave_golem";
    private static final String GRAVE_SOIL = "goety:grave_soil";
    private static final String ECTOPLASM = "goety:ectoplasm";

    private GraveSoulBindingEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        Player player = event.getEntity();
        if (isGraveGolem(target) && player.isCrouching() && isBoundToPlayer(target, player)
                && player.getItemInHand(event.getHand()).isEmpty()) {
            if (!event.getLevel().isClientSide) {
                release(target, player);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!isGraveGolem(target) || !hasKey(ForgeRegistries.ITEMS.getKey(stack.getItem()), COMMAND_FOCUS)
                || stack.getTag() == null || !stack.getTag().hasUUID("Servant")) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }
        Entity entity = server.getEntity(stack.getTag().getUUID("Servant"));
        if (!(entity instanceof GraveSoulNecromancerServant necromancer)
                || !canBind(target, necromancer, player)) {
            return;
        }
        necromancer.setCommandPosEntity(target);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!hasKey(ForgeRegistries.BLOCKS.getKey(state.getBlock()), GRAVE_SOIL)
                || !hasKey(ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem()), ECTOPLASM)) {
            return;
        }
        if (event.getLevel().isClientSide) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }
        if (!event.getEntity().getAbilities().instabuild) {
            event.getItemStack().shrink(1);
        }
        int spawned = 0;
        net.minecraft.world.entity.EntityType<?> hauntType = ForgeRegistries.ENTITY_TYPES.getValue(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goety", "haunt"));
        for (int i = 0; i < 3; ++i) {
            Entity haunt = hauntType == null ? null : hauntType.create(server);
            if (haunt == null) {
                continue;
            }
            BlockPos pos = event.getPos().above();
            haunt.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, event.getEntity().getYRot(), 0.0F);
            if (haunt instanceof Summoned summoned) {
                summoned.setTrueOwner(event.getEntity());
            }
            if (server.addFreshEntity(haunt)) {
                server.sendParticles(com.Polarice3.Goety.client.particles.ModParticleTypes.MAGIC_RUNES.get(),
                        haunt.getX(), haunt.getY() + 1.0F, haunt.getZ(),
                        0, 0.24F, 0.0F, 1.0F, 1.0);
                ++spawned;
            }
        }
        if (spawned > 0) {
            server.levelEvent(2001, event.getPos(), net.minecraft.world.level.block.Block.getId(state));
            server.setBlockAndUpdate(event.getPos(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            server.playSound(null, event.getPos(), com.Polarice3.Goety.init.ModSounds.GRAVE_GOLEM_ROAR.get(),
                    SoundSource.HOSTILE, 2.0F, 1.0F);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity golem = event.getEntity();
        if (!(golem.level() instanceof ServerLevel server)) {
            return;
        }
        if (!isBound(golem)) {
            return;
        }
        CompoundTag data = golem.getPersistentData();
        int level = data.getInt(BOUND_LEVEL);
        if (!data.getBoolean("GoetySupremeGraveSoulStatsApplied")
                || statsNeedRepair(golem, level)) {
            applyStats(golem, level);
            data.putBoolean("GoetySupremeGraveSoulStatsApplied", true);
        }
        if (level >= 2) {
            // 强健效果由每只强化墓灵在加入世界时获得，巨像本体不应获得该效果。
        }
        int orbitTick = golem.tickCount % 200;
        if (orbitTick < 100) {
            double angle = orbitTick * Math.PI * 2.0D / 100.0D;
            double radius = golem.getBbWidth();
            double x = golem.getX() + Math.cos(angle) * radius;
            double y = golem.getY(0.5D);
            double z = golem.getZ() + Math.sin(angle) * radius;
            server.sendParticles(ParticleTypes.SOUL, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(new DustParticleOptions(new Vector3f(0.65F, 0.9F, 1.0F), 1.0F),
                    x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LivingEntity haunt)
                || !(haunt.level() instanceof ServerLevel server)) {
            return;
        }
        var id=ForgeRegistries.ENTITY_TYPES.getKey(haunt.getType());
        boolean original=hasKey(id,"goety:haunt"),cube=hasKey(id,"goety:grave_cube");
        if(!original && !cube && !hasKey(id,"goetyominous:necro_haunt"))return;
        Entity owner = haunt instanceof IOwned owned ? owned.getTrueOwner() : null;
        if(cube && owner instanceof LivingEntity host && colossus(host) && !event.loadedFromDisk()){
            var roster=cn.blockforge.generated.goetysupreme.data.GraveCubeRoster.get(server);
            if(roster.count(host.getUUID())>=8 && !roster.contains(haunt.getUUID())){event.setCanceled(true);return;}
            roster.track(haunt.getUUID(),host.getUUID());
        }
        if(cube && event.loadedFromDisk() && haunt instanceof IOwned owned && owned.getOwnerId()!=null)
            cn.blockforge.generated.goetysupreme.data.GraveCubeRoster.get(server).track(haunt.getUUID(),owned.getOwnerId());
        if (!(owner instanceof LivingEntity golem) || !isBound(golem)) {
            return;
        }
        if(!original && !colossus(golem))return;
        int level = golem.getPersistentData().getInt(BOUND_LEVEL);
        if (level >= 2) {
            haunt.getPersistentData().putUUID(BOUND_HAUNT, golem.getUUID());
            if (original && haunt instanceof Summoned summoned) {
                summoned.setHasLifespan(false);
            }
            haunt.addEffect(new MobEffectInstance(GoetyEffects.BUFF.get(), -1, 0, false, false));
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN)) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity golem && isBound(golem)) {
            event.setCanceled(true);
            event.getEntity().hurt(event.getEntity().damageSources().magic(), event.getAmount());
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        healBoundGolem(event.getEntity());
        releaseBoundNecromancerOnDeath(event.getEntity());
    }

    @SubscribeEvent
    public static void onLivingDrops(net.minecraftforge.event.entity.living.LivingDropsEvent event) {
        releaseBoundNecromancerOnDeath(event.getEntity());
    }

    private static void releaseBoundNecromancerOnDeath(LivingEntity golem) {
        if (!isGraveGolem(golem) || !isBound(golem) || !(golem.level() instanceof ServerLevel server)) {
            return;
        }
        CompoundTag data = golem.getPersistentData();
        if (data.getBoolean("GoetySupremeGraveSoulReleasedOnDeath")) {
            return;
        }
        GraveSoulNecromancerServant necromancer = cn.blockforge.generated.goetysupreme.util.ModEntityTypes
                .HAUNT_NECROMANCER_SERVANT.get().create(server);
        if (necromancer == null) {
            return;
        }
        if (data.contains(BOUND_DATA, net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            necromancer.load(data.getCompound(BOUND_DATA).copy());
        } else {
            if (data.hasUUID(BOUND_NECRO)) {
                necromancer.setUUID(data.getUUID(BOUND_NECRO));
            }
            necromancer.setNecroLevel(data.getInt(BOUND_LEVEL));
        }
        if (data.hasUUID(BOUND_OWNER)) {
            net.minecraft.server.level.ServerPlayer owner = server.getServer().getPlayerList()
                    .getPlayer(data.getUUID(BOUND_OWNER));
            if (owner != null) {
                necromancer.setTrueOwner(owner);
            }
        }
        necromancer.setFollowing();
        necromancer.moveTo(golem.getX(), golem.getY() + 1.0D, golem.getZ(), golem.getYRot(), 0.0F);
        necromancer.setPersistenceRequired();
        if (server.addFreshEntity(necromancer)) {
            data.putBoolean("GoetySupremeGraveSoulReleasedOnDeath", true);
        }
    }

    /** 只绑定同主人、同维度、存活且尚未绑定的巨像，重复命令不会叠加属性。 */
    public static boolean canBind(LivingEntity golem, GraveSoulNecromancerServant necromancer, Player player) {
        return golem != null && isGraveGolem(golem) && golem.isAlive() && necromancer.isAlive()
                && golem.level() == necromancer.level() && necromancer.level() == player.level()
                && necromancer.getTrueOwner() == player && golem instanceof IOwned owned
                && owned.getTrueOwner() == player && !isBound(golem);
    }

    public static boolean tryBindCommand(GraveSoulNecromancerServant necromancer) {
        LivingEntity target = necromancer.getCommandPosEntity();
        if (!(necromancer.level() instanceof ServerLevel)
                || !(necromancer.getTrueOwner() instanceof Player player)
                || !canBind(target, necromancer, player)
                // 直接复用Goety IServant.commandMode的实体接近判定，依据双方AABB，不看巨像中心距离。
                || !necromancer.getBoundingBox().inflate(1.25D).intersects(target.getBoundingBox())) {
            return false;
        }
        bind(target, necromancer, player);
        return true;
    }

    private static void bind(LivingEntity golem, GraveSoulNecromancerServant necromancer, Player player) {
        CompoundTag data = golem.getPersistentData();
        necromancer.setCommandPosEntity(null);
        necromancer.setCommandPos(null);
        data.put(BOUND_DATA, necromancer.saveWithoutId(new CompoundTag()));
        if (golem.getEffect(GoetyEffects.BUFF.get()) != null) {
            data.put("GoetySupremeGraveSoulPriorBuff", golem.getEffect(GoetyEffects.BUFF.get()).save(new CompoundTag()));
        }
        data.putBoolean(BOUND, true);
        data.putUUID(BOUND_OWNER, player.getUUID());
        data.putUUID(BOUND_NECRO, necromancer.getUUID());
        data.putInt(BOUND_LEVEL, necromancer.getNecroLevel());
        data.putBoolean("GoetySupremeGraveSoulHideSkull", true);
        syncVisual(golem);
        applyStats(golem, necromancer.getNecroLevel());
        data.putBoolean("GoetySupremeGraveSoulStatsApplied", true);
        golem.level().playSound(null, golem.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE,
                SoundSource.HOSTILE, 1.0F, 1.0F);
        necromancer.discard();
    }

    private static void release(LivingEntity golem, Player player) {
        if (!(golem.level() instanceof ServerLevel server)) {
            return;
        }
        CompoundTag data = golem.getPersistentData();
        GraveSoulNecromancerServant necromancer = cn.blockforge.generated.goetysupreme.util.ModEntityTypes
                .HAUNT_NECROMANCER_SERVANT.get().create(server);
        if (necromancer == null) {
            return;
        }
        if (data.contains(BOUND_DATA, net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            CompoundTag saved = data.getCompound(BOUND_DATA).copy();
            necromancer.load(saved);
            // setNecroLevel会回满血，解除绑定必须恢复封存时的实际血量。
            if (saved.contains("Health", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                necromancer.setHealth(saved.getFloat("Health"));
            }
        } else {
            // 兼容旧版已经绑定的巨像，它只保存过UUID与等级。
            if (data.hasUUID(BOUND_NECRO)) {
                necromancer.setUUID(data.getUUID(BOUND_NECRO));
            }
            necromancer.setNecroLevel(data.getInt(BOUND_LEVEL));
        }
        necromancer.setTrueOwner(player);
        necromancer.setCommandPosEntity(null);
        necromancer.setCommandPos(null);
        necromancer.moveTo(golem.getX(), golem.getY() + 1.0D, golem.getZ(), golem.getYRot(), 0.0F);
        if (!server.addFreshEntity(necromancer)) {
            return;
        }
        server.playSound(null, golem.blockPosition(), SoundEvents.BEACON_DEACTIVATE,
                SoundSource.BLOCKS, 1.5F, 0.7F);
        // 只有实体确实还原成功才解绑，创建/加入失败不会丢掉死法。
        restoreStats(golem);
        golem.setHealth(Math.min(golem.getHealth(), golem.getMaxHealth()));
        if (data.getInt(BOUND_LEVEL) >= 2) {
            golem.removeEffect(GoetyEffects.BUFF.get());
            if (data.contains("GoetySupremeGraveSoulPriorBuff", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                MobEffectInstance previous = MobEffectInstance.load(data.getCompound("GoetySupremeGraveSoulPriorBuff"));
                if (previous != null) {
                    golem.addEffect(previous);
                }
            }
        }
        data.remove("GoetySupremeGraveSoulPriorBuff");
        data.remove(BOUND);
        data.remove(BOUND_OWNER);
        data.remove(BOUND_NECRO);
        data.remove(BOUND_LEVEL);
        data.remove(BOUND_DATA);
        data.remove("GoetySupremeGraveSoulHideSkull");
        data.remove("GoetySupremeGraveSoulStatsApplied");
        syncVisual(golem);
    }

    @SubscribeEvent
    public static void onStartTracking(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof LivingEntity golem && isGraveGolem(golem)
                && event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            cn.blockforge.generated.goetysupreme.network.ModNetwork.CHANNEL.send(
                    net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), visualPacket(golem));
        }
    }

    private static cn.blockforge.generated.goetysupreme.network.GraveSoulBoundVisualPacket visualPacket(
            LivingEntity golem) {
        return new cn.blockforge.generated.goetysupreme.network.GraveSoulBoundVisualPacket(
                golem.getId(), golem.getUUID(), isBound(golem));
    }

    private static void syncVisual(LivingEntity golem) {
        cn.blockforge.generated.goetysupreme.network.ModNetwork.CHANNEL.send(
                net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> golem), visualPacket(golem));
    }

    private static boolean statsNeedRepair(LivingEntity golem, int level) {
        CompoundTag data = golem.getPersistentData();
        if (!data.contains("GoetySupremeGraveSoulHealth")
                || !data.contains("GoetySupremeGraveSoulArmor")
                || !data.contains("GoetySupremeGraveSoulToughness")
                || !data.contains("GoetySupremeGraveSoulAttack")) {
            return true;
        }
        int stages = Math.max(1, Math.min(3, level + 1));
        return attributeValue(golem, Attributes.MAX_HEALTH)
                        != data.getDouble("GoetySupremeGraveSoulHealth") + 20.0D * stages
                || attributeValue(golem, Attributes.ARMOR)
                        != data.getDouble("GoetySupremeGraveSoulArmor") + 4.0D * stages
                || attributeValue(golem, Attributes.ARMOR_TOUGHNESS)
                        != data.getDouble("GoetySupremeGraveSoulToughness") + stages
                || attributeValue(golem, Attributes.ATTACK_DAMAGE)
                        != data.getDouble("GoetySupremeGraveSoulAttack") + 2.0D * stages;
    }

    private static double attributeValue(LivingEntity entity,
            net.minecraft.world.entity.ai.attributes.Attribute attribute) {
        AttributeInstance instance = entity.getAttribute(attribute);
        return instance == null ? Double.NaN : instance.getBaseValue();
    }

    private static void applyStats(LivingEntity golem, int level) {
        CompoundTag data = golem.getPersistentData();
        saveAttribute(data, "Health", golem.getAttribute(Attributes.MAX_HEALTH));
        saveAttribute(data, "Armor", golem.getAttribute(Attributes.ARMOR));
        saveAttribute(data, "Toughness", golem.getAttribute(Attributes.ARMOR_TOUGHNESS));
        saveAttribute(data, "Attack", golem.getAttribute(Attributes.ATTACK_DAMAGE));
        int stages = Math.max(1, Math.min(3, level + 1));
        // Goety Grave Golem 基础值为 180 最大生命、0 护甲、0 韧性、16 攻击。
        setAttribute(golem.getAttribute(Attributes.MAX_HEALTH),
                data.getDouble("GoetySupremeGraveSoulHealth") + 20.0D * stages);
        setAttribute(golem.getAttribute(Attributes.ARMOR),
                data.getDouble("GoetySupremeGraveSoulArmor") + 4.0D * stages);
        setAttribute(golem.getAttribute(Attributes.ARMOR_TOUGHNESS),
                data.getDouble("GoetySupremeGraveSoulToughness") + stages);
        setAttribute(golem.getAttribute(Attributes.ATTACK_DAMAGE),
                data.getDouble("GoetySupremeGraveSoulAttack") + 2.0D * stages);
        golem.setHealth(golem.getMaxHealth());
    }

    private static void restoreStats(LivingEntity golem) {
        CompoundTag data = golem.getPersistentData();
        restoreAttribute(golem.getAttribute(Attributes.MAX_HEALTH), data, "Health");
        restoreAttribute(golem.getAttribute(Attributes.ARMOR), data, "Armor");
        restoreAttribute(golem.getAttribute(Attributes.ARMOR_TOUGHNESS), data, "Toughness");
        restoreAttribute(golem.getAttribute(Attributes.ATTACK_DAMAGE), data, "Attack");
    }

    private static void saveAttribute(CompoundTag data, String name, AttributeInstance attribute) {
        String key = "GoetySupremeGraveSoul" + name;
        if (attribute != null && !data.contains(key)) {
            data.putDouble(key, attribute.getBaseValue());
        }
    }

    private static void restoreAttribute(AttributeInstance attribute, CompoundTag data, String name) {
        if (attribute != null && data.contains("GoetySupremeGraveSoul" + name)) {
            attribute.setBaseValue(data.getDouble("GoetySupremeGraveSoul" + name));
        }
    }

    private static void setAttribute(AttributeInstance attribute, double value) {
        if (attribute != null) {
            attribute.setBaseValue(value);
        }
    }

    private static void addLevel(AttributeInstance attribute, double amount) {
        if (attribute != null) {
            attribute.setBaseValue(attribute.getBaseValue() + amount);
        }
    }

    public static void applyBoundSmashDamage(LivingEntity golem, Entity target) {
        if (!isBound(golem) || !(target instanceof LivingEntity livingTarget)
                || target == golem || !(golem.level() instanceof ServerLevel server)) {
            return;
        }
        var key = net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        GeneratedMod.MOD_ID, "grave_soul_smash"));
        var holder = server.registryAccess().registryOrThrow(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(key);
        Entity owner = golem instanceof IOwned owned ? owned.getTrueOwner() : null;
        livingTarget.hurt(new net.minecraft.world.damagesource.DamageSource(holder, golem, owner), 6.0F);
    }

    private static void healBoundGolem(LivingEntity haunt) {
        CompoundTag data = haunt.getPersistentData();
        if (!data.hasUUID(BOUND_HAUNT) || !(haunt.level() instanceof ServerLevel server)) {
            return;
        }
        Entity entity = server.getEntity(data.getUUID(BOUND_HAUNT));
        if (entity instanceof LivingEntity golem && isBound(golem)
                && golem.getPersistentData().getInt(BOUND_LEVEL) >= 2) {
            golem.heal(haunt.getMaxHealth() * 0.5F);
        }
    }

    private static boolean isBound(LivingEntity entity) {
        return entity.getPersistentData().getBoolean(BOUND);
    }

    private static boolean isBoundToPlayer(LivingEntity entity, Player player) {
        CompoundTag data = entity.getPersistentData();
        return isBound(entity) && data.hasUUID(BOUND_OWNER) && data.getUUID(BOUND_OWNER).equals(player.getUUID());
    }

    public static boolean colossus(Entity entity){
        return entity!=null && net.minecraftforge.fml.ModList.get().isLoaded("goetyominous") && hasKey(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()),"goetyominous:grave_colossus");
    }
    @SubscribeEvent public static void left(net.minecraftforge.event.entity.EntityLeaveLevelEvent event){
        Entity e=event.getEntity();
        if(e.level() instanceof ServerLevel server && e.getRemovalReason()!=null && e.getRemovalReason().shouldDestroy()
                && hasKey(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()),"goety:grave_cube"))
            cn.blockforge.generated.goetysupreme.data.GraveCubeRoster.get(server).forget(e.getUUID());
    }
    public static void expire(LivingEntity haunt){
        if(!(haunt.level() instanceof ServerLevel) || !haunt.isAlive() || !hasKey(ForgeRegistries.ENTITY_TYPES.getKey(haunt.getType()),"goetyominous:necro_haunt"))return;
        LivingEntity golem=haunt instanceof IOwned owned?owned.getTrueOwner():null;
        if(colossus(golem) && golem.isAlive() && isBound(golem)){
            if(haunt.getPersistentData().getBoolean("GoetySupremeHauntExpired"))return;
            haunt.getPersistentData().putBoolean("GoetySupremeHauntExpired",true);
            golem.heal(2F);
            healBoundGolem(haunt);
        }
    }
    private static boolean isGraveGolem(LivingEntity entity) {
        return hasKey(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()), GRAVE_GOLEM) || colossus(entity);
    }

    private static boolean hasKey(net.minecraft.resources.ResourceLocation key, String expected) {
        return key != null && expected.equals(key.toString());
    }

}
