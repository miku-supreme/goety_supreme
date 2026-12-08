package cn.blockforge.generated.goetysupreme.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * 靠水保护：目标位置周围 2 格内有水时，这个方块不放置。
 *
 * <p>遗迹的 air 会挖开河岸，水就顺着挖空的地方灌进来。加了这层之后，
 * 水边的方块保留原样（不被结构覆盖、也不被 air 挖掉），河流保持封闭。
 */
public class KeepNearWaterProcessor extends StructureProcessor {

    public static final KeepNearWaterProcessor INSTANCE = new KeepNearWaterProcessor();

    public static final Codec<KeepNearWaterProcessor> CODEC =
            Codec.unit(INSTANCE).stable();

    private static final int RADIUS = 2;

    @Override
    public net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType<?> getType() {
        return cn.blockforge.generated.goetysupreme.util.ModProcessors.KEEP_NEAR_WATER.get();
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos,
            StructureTemplate.StructureBlockInfo blockInfo,
            StructureTemplate.StructureBlockInfo relativeBlockInfo,
            StructurePlaceSettings settings) {
        // 【关键】数据标记方块绝对不能过滤掉。
        // TemplateStructurePiece.postProcess 是靠 filterBlocks(pos, settings, STRUCTURE_BLOCK) 找标记的，
        // 这个查找同样会套用 processor —— 一旦在这里把 structure_block 滤掉，
        // handleDataMarker 就永远不会被调用，傀儡也就永远不生成（实测日志：postProcess 18 次、handleDataMarker 0 次）。
        if (relativeBlockInfo.state().is(Blocks.STRUCTURE_BLOCK)) {
            return relativeBlockInfo;
        }
        for (BlockPos check : BlockPos.betweenClosed(
                pos.offset(-RADIUS, -RADIUS, -RADIUS),
                pos.offset(RADIUS, RADIUS, RADIUS))) {
            if (level.getBlockState(check).is(Blocks.WATER)) {
                return null;
            }
        }
        return relativeBlockInfo;
    }
}
