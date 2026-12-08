package cn.blockforge.generated.goetysupreme.worldgen;

import cn.blockforge.generated.goetysupreme.util.ModStructures;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Optional;

/** 矿坑按实际模板占地的九点地面中位数放置，地下层偏移沿用模板地面层y=7。 */
public class RuinedMineStructure extends Structure {
    public static final Codec<RuinedMineStructure> CODEC = simpleCodec(RuinedMineStructure::new);
    private static final int GROUND_LAYER = 7;

    public RuinedMineStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.RUINED_MINE.get();
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        StructureTemplate template = context.structureTemplateManager().getOrCreate(RuinedMinePiece.TEMPLATE_LOCATION);
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) {
            return Optional.empty();
        }
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX() - size.getX() / 2;
        int z = chunk.getMiddleBlockZ() - size.getZ() / 2;
        int[] xs = {0, size.getX() / 2, size.getX() - 1};
        int[] zs = {0, size.getZ() / 2, size.getZ() - 1};
        int[] heights = new int[xs.length * zs.length];
        int index = 0;
        for (int dx : xs) {
            for (int dz : zs) {
                heights[index++] = context.chunkGenerator().getFirstOccupiedHeight(x + dx, z + dz,
                        Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            }
        }
        int originY = TemplateTerrainGeometry.medianGround(heights) - GROUND_LAYER;
        if (originY <= context.heightAccessor().getMinBuildHeight()
                || originY + size.getY() > context.heightAccessor().getMaxBuildHeight()) {
            return Optional.empty();
        }
        // 生物群系在地表采样，piece使用自己的地下偏移，不能拿地下室Y判定地表群系。
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder ->
                builder.addPiece(new RuinedMinePiece(context.structureTemplateManager(), new BlockPos(x, originY, z))));
    }
}
