package cn.blockforge.generated.goetysupreme.worldgen;

import cn.blockforge.generated.goetysupreme.util.ModStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** 单模板竞技场：高度仍取原JSON的32—36，不再由拼图包络修改周围地形。 */
public final class IfritArenaStructure extends Structure {
    public static final Codec<IfritArenaStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            settingsCodec(instance),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight)
    ).apply(instance, IfritArenaStructure::new));
    private final HeightProvider startHeight;

    public IfritArenaStructure(StructureSettings settings, HeightProvider startHeight) {
        super(settings);
        this.startHeight = startHeight;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.IFRIT_ARENA.get();
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Vec3i size = context.structureTemplateManager().getOrCreate(IfritArenaPiece.TEMPLATE_LOCATION).getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) {
            return Optional.empty();
        }
        int y = startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        if (y <= context.heightAccessor().getMinBuildHeight()
                || y + size.getY() > context.heightAccessor().getMaxBuildHeight()) {
            return Optional.empty();
        }
        BlockPos center = openCenter(context, y, size);
        BlockPos origin = center.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        Rotation rotation = Rotation.getRandom(context.random());
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(
                new IfritArenaPiece(context.structureTemplateManager(), origin, rotation))));
    }

    // 在结构起始区块内优先选头顶开阔的位置。高度和随机旋转仍由原配置决定。
    private static BlockPos openCenter(GenerationContext context, int y, Vec3i size) {
        var chunk = context.chunkPos();
        BlockPos best = new BlockPos(chunk.getMiddleBlockX(), y, chunk.getMiddleBlockZ());
        int bestScore = -1;
        for (int x : new int[]{chunk.getMiddleBlockX(),chunk.getMinBlockX(),chunk.getMaxBlockX()}) {
            for (int z : new int[]{chunk.getMiddleBlockZ(),chunk.getMinBlockZ(),chunk.getMaxBlockZ()}) {
                var column = context.chunkGenerator().getBaseColumn(x,z,context.heightAccessor(),context.randomState());
                int score = 0;
                for (int h=y;h<y+size.getY();h++) {
                    if (column.getBlock(h).isAir()) score++;
                }
                if (score>bestScore) {
                    bestScore=score;
                    best=new BlockPos(x,y,z);
                    if (score==size.getY()) return best;
                }
            }
        }
        return best;
    }
}
