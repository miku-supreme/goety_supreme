package cn.blockforge.generated.goetysupreme.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 只忽略「空气」的处理器。
 *
 * <p><b>为什么不用原版的 {@code BlockIgnoreProcessor.STRUCTURE_AND_AIR}</b>：
 * 那个常量除了空气，还会把 {@code structure_block} 一起忽略掉，而我们的数据标记
 * （{@code structure_block} + {@code mode=DATA} + {@code metadata=coal_golem}）
 * 正是靠它触发的 —— 用了它 {@code handleDataMarker} 永远不会被调用，煤炭傀儡就生成不了。
 *
 * <p>所以这里只拦 {@code isAir()}，其它方块（包括 structure_block）照常走流程。
 */
public class IgnoreAirProcessor extends StructureProcessor {

    public static final IgnoreAirProcessor INSTANCE = new IgnoreAirProcessor();

    public static final Codec<IgnoreAirProcessor> CODEC =
            Codec.unit(INSTANCE).stable();

    @Override
    public net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType<?> getType() {
        return cn.blockforge.generated.goetysupreme.util.ModProcessors.IGNORE_AIR.get();
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos,
            StructureTemplate.StructureBlockInfo blockInfo,
            StructureTemplate.StructureBlockInfo relativeBlockInfo,
            StructurePlaceSettings settings) {
        if (relativeBlockInfo.state().isAir()) {
            return null;
        }
        return relativeBlockInfo;
    }
}
