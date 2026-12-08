package com.Polarice3.Goety.common.entities;

import com.Polarice3.Goety.common.entities.ally.BearServant;
import com.Polarice3.Goety.common.entities.ally.Gnasher;
import com.Polarice3.Goety.common.entities.ally.Leapleaf;
import com.Polarice3.Goety.common.entities.ally.Wavewhisperer;
import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneCube;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneMonstrosity;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.WitherSkeletonServant;
import com.Polarice3.Goety.common.entities.neutral.PoisonAnemone;
import com.Polarice3.Goety.common.entities.neutral.PoisonQuillVine;
import com.Polarice3.Goety.common.entities.neutral.QuickGrowingKelp;
import com.Polarice3.Goety.common.entities.neutral.QuickGrowingVine;
import com.Polarice3.Goety.common.entities.neutral.Wartling;
import com.Polarice3.Goety.common.entities.projectiles.BioMine;
import com.Polarice3.Goety.common.entities.projectiles.FlyingItem;
import com.Polarice3.Goety.common.entities.projectiles.PoisonBolt;
import com.Polarice3.Goety.common.entities.util.TridentStorm;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntityType {
    public static final RegistryObject<EntityType<WitherSkeletonServant>> WITHER_SKELETON_SERVANT = null;
    public static final RegistryObject<EntityType<FlyingItem>> FLYING_ITEM = null;

    public static final RegistryObject<EntityType<?>> SPIDER_SERVANT = null;
    public static final RegistryObject<EntityType<?>> BONE_SPIDER_SERVANT = null;
    public static final RegistryObject<EntityType<?>> ICY_SPIDER_SERVANT = null;
    public static final RegistryObject<EntityType<?>> CAVE_SPIDER_SERVANT = null;
    public static final RegistryObject<EntityType<?>> WEB_SPIDER_SERVANT = null;

    public static final RegistryObject<EntityType<QuickGrowingVine>> QUICK_GROWING_VINE = null;
    public static final RegistryObject<EntityType<PoisonQuillVine>> POISON_QUILL_VINE = null;
    public static final RegistryObject<EntityType<BioMine>> BIOMINE = null;
    public static final RegistryObject<EntityType<BearServant>> BEAR_SERVANT = null;
    public static final RegistryObject<EntityType<Whisperer>> WHISPERER = null;
    public static final RegistryObject<EntityType<Leapleaf>> LEAPLEAF = null;
    public static final RegistryObject<EntityType<PoisonBolt>> POISON_BOLT = null;
    public static final RegistryObject<EntityType<Wavewhisperer>> WAVEWHISPERER = null;
    public static final RegistryObject<EntityType<QuickGrowingKelp>> QUICK_GROWING_KELP = null;
    public static final RegistryObject<EntityType<PoisonAnemone>> POISON_ANEMONE = null;
    public static final RegistryObject<EntityType<Gnasher>> GNASHER = null;

    public static final RegistryObject<EntityType<TridentStorm>> TRIDENT_STORM = null;

    public static final RegistryObject<EntityType<com.Polarice3.Goety.common.entities.util.SummonApostle>>
            SUMMON_APOSTLE = null;

    public static final RegistryObject<EntityType<?>> SKELETON_SERVANT = null;
    public static final RegistryObject<EntityType<?>> ZOMBIE_SERVANT = null;

    public static final RegistryObject<EntityType<RedstoneMonstrosity>> REDSTONE_MONSTROSITY = null;
    public static final RegistryObject<EntityType<RedstoneCube>> REDSTONE_CUBE = null;

    public static final RegistryObject<EntityType<Wartling>> WARTLING = null;

    private ModEntityType() {
    }
}
