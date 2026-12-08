package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.worldgen.IgnoreAirProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** 结构处理器注册。 */
public final class ModProcessors {

    private ModProcessors() {
    }

    public static final DeferredRegister<StructureProcessorType<?>> PROCESSOR_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, GeneratedMod.MOD_ID);

    /** 只忽略空气、保留 structure_block（数据标记）的处理器。 */
    public static final RegistryObject<StructureProcessorType<IgnoreAirProcessor>> IGNORE_AIR =
            PROCESSOR_TYPES.register("ignore_air", () -> () -> IgnoreAirProcessor.CODEC);

    /** 靠水的方块不覆盖（防止挖开河岸导致水灌进遗迹）。 */
    public static final RegistryObject<StructureProcessorType<cn.blockforge.generated.goetysupreme.worldgen.KeepNearWaterProcessor>> KEEP_NEAR_WATER =
            PROCESSOR_TYPES.register("keep_near_water",
                    () -> () -> cn.blockforge.generated.goetysupreme.worldgen.KeepNearWaterProcessor.CODEC);
}
