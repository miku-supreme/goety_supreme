package cn.blockforge.generated.goetysupreme.compat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import cn.blockforge.generated.goetysupreme.block.AbominableSnowGolemSnowBlock;
import cn.blockforge.generated.goetysupreme.block.MutantEndermanServantThrownBlock;
import cn.blockforge.generated.goetysupreme.entity.AbominableSnowGolemServant;
import cn.blockforge.generated.goetysupreme.entity.EnderHandHeldBlockEntity;
import cn.blockforge.generated.goetysupreme.entity.EndersoulCloneServant;
import cn.blockforge.generated.goetysupreme.entity.EndersoulFragmentServant;
import cn.blockforge.generated.goetysupreme.entity.MutantEndermanServant;
import cn.blockforge.generated.goetysupreme.entity.MutantSkeletonServant;
import cn.blockforge.generated.goetysupreme.entity.MutantSkeletonServantArrow;
import cn.blockforge.generated.goetysupreme.entity.MutantSnowGolemServant;
import cn.blockforge.generated.goetysupreme.entity.MutantZombieServant;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

public final class MutantMonstersCompat {

    public static final String MUTANT_MONSTERS_MOD_ID = "mutantmonsters";

    private static Boolean mutantMonstersLoaded = null;

    private MutantMonstersCompat() {
    }

    public static boolean isLoaded() {
        if (mutantMonstersLoaded == null) {
            mutantMonstersLoaded = ModList.get().isLoaded(MUTANT_MONSTERS_MOD_ID);
        }
        return mutantMonstersLoaded;
    }

    public static final class Entities {

        public static final DeferredRegister<EntityType<?>> MUTANT_ENTITY_TYPES =
                DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GeneratedMod.MOD_ID);

        public static final RegistryObject<EntityType<MutantZombieServant>> MUTANT_ZOMBIE_SERVANT =
                MUTANT_ENTITY_TYPES.register("mutant_zombie_servant", () -> EntityType.Builder
                        .of(MutantZombieServant::new, MobCategory.MISC)
                        .sized(1.8F, 3.2F)
                        .clientTrackingRange(8)
                        .build("mutant_zombie_servant"));

        public static final RegistryObject<EntityType<MutantSnowGolemServant>> MUTANT_SNOW_GOLEM_SERVANT =
                MUTANT_ENTITY_TYPES.register("mutant_snow_golem_servant", () -> EntityType.Builder
                        .of(MutantSnowGolemServant::new, MobCategory.MISC)
                        .sized(1.15F, 2.3F)
                        .clientTrackingRange(8)
                        .build("mutant_snow_golem_servant"));

        public static final RegistryObject<EntityType<MutantSkeletonServant>> MUTANT_SKELETON_SERVANT =
                MUTANT_ENTITY_TYPES.register("mutant_skeleton_servant", () -> EntityType.Builder
                        .of(MutantSkeletonServant::new, MobCategory.MISC)
                        .sized(1.2F, 3.6F)
                        .clientTrackingRange(8)
                        .build("mutant_skeleton_servant"));

        public static final RegistryObject<EntityType<MutantEndermanServant>> MUTANT_ENDERMAN_SERVANT =
                MUTANT_ENTITY_TYPES.register("mutant_enderman_servant", () -> EntityType.Builder
                        .of(MutantEndermanServant::new, MobCategory.MISC)
                        .sized(1.2F, 4.2F)
                        .clientTrackingRange(8)
                        .build("mutant_enderman_servant"));

        public static final RegistryObject<EntityType<MutantSkeletonServantArrow>> MUTANT_SKELETON_ARROW =
                MUTANT_ENTITY_TYPES.register("mutant_skeleton_arrow", () -> EntityType.Builder
                        .<MutantSkeletonServantArrow>of(MutantSkeletonServantArrow::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1)
                        .build("mutant_skeleton_arrow"));

        public static final RegistryObject<EntityType<EndersoulCloneServant>> ENDERSOUL_CLONE_SERVANT =
                MUTANT_ENTITY_TYPES.register("endersoul_clone_servant", () -> EntityType.Builder
                        .of(EndersoulCloneServant::new, MobCategory.MISC)
                        .sized(0.6F, 2.9F).clientTrackingRange(8).updateInterval(2).noSave()
                        .build("endersoul_clone_servant"));

        public static final RegistryObject<EntityType<EndersoulFragmentServant>> ENDERSOUL_FRAGMENT_SERVANT =
                MUTANT_ENTITY_TYPES.register("endersoul_fragment_servant", () -> EntityType.Builder
                        .of(EndersoulFragmentServant::new, MobCategory.MISC)
                        .sized(0.75F, 0.75F).clientTrackingRange(8).updateInterval(2)
                        .build("endersoul_fragment_servant"));

        public static final RegistryObject<EntityType<MutantEndermanServantThrownBlock>> MUTANT_ENDERMAN_THROWN_BLOCK =
                MUTANT_ENTITY_TYPES.register("mutant_enderman_thrown_block", () -> EntityType.Builder
                        .<MutantEndermanServantThrownBlock>of(MutantEndermanServantThrownBlock::new, MobCategory.MISC)
                        .sized(1.0F, 1.0F).clientTrackingRange(8).updateInterval(2)
                        .build("mutant_enderman_thrown_block"));

        public static final RegistryObject<EntityType<EnderHandHeldBlockEntity>> ENDER_HAND_HELD_BLOCK =
                MUTANT_ENTITY_TYPES.register("ender_hand_held_block", () -> EntityType.Builder
                        .<EnderHandHeldBlockEntity>of(EnderHandHeldBlockEntity::new, MobCategory.MISC)
                        .sized(1.0F, 1.0F).clientTrackingRange(6).updateInterval(Integer.MAX_VALUE)
                        .build("ender_hand_held_block"));

        private Entities() {
        }

        public static void register(IEventBus bus) {
            MUTANT_ENTITY_TYPES.register(bus);
        }
    }
}