package cn.blockforge.generated.goetysupreme.worldgen;

import cn.blockforge.generated.goetysupreme.util.ModStructures;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public final class WatchtowerStructure extends Structure {
    public static final Codec<WatchtowerStructure> CODEC = simpleCodec(WatchtowerStructure::new);
    public WatchtowerStructure(StructureSettings settings) {super(settings);}
    @Override public StructureType<?> type(){return ModStructures.WATCHTOWER.get();}

    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx){
        var size=ctx.structureTemplateManager().getOrCreate(WatchtowerPiece.ID).getSize();
        if(size.getY()<=WatchtowerPiece.SURFACE)return Optional.empty();
        var gen=ctx.chunkGenerator();var height=ctx.heightAccessor();
        int x=ctx.chunkPos().getMiddleBlockX(), z=ctx.chunkPos().getMiddleBlockZ();
        var column=gen.getBaseColumn(x,z,height,ctx.randomState());
        // 模板外场脚底在第七层。只找下界顶层基岩以下、可容纳整座塔的天然洞厅。
        int ceiling=Math.min(height.getMaxBuildHeight(),height.getMinBuildHeight()+gen.getGenDepth());
        int air=0;
        for(int y=ceiling-1;y>=gen.getSeaLevel();--y){
            var state=column.getBlock(y);
            if(state.isAir()){++air;continue;}
            if(air>=size.getY()-WatchtowerPiece.SURFACE && state.isSolid() && state.getFluidState().isEmpty()){
                var center=new BlockPos(x,y+1,z);
                var origin=center.offset(-size.getX()/2,-WatchtowerPiece.SURFACE,-size.getZ()/2);
                var rot=Rotation.getRandom(ctx.random());
                return Optional.of(new GenerationStub(center,builder->builder.addPiece(
                        new WatchtowerPiece(ctx.structureTemplateManager(),origin,rot,ctx.random()))));
            }
            air=0;
        }
        return Optional.empty();
    }
}
