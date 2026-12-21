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
        // 以原件地基、外墙和北侧石砖通道为采样锚点；相同列跨方向复用。
        var columns=new java.util.HashMap<Long,net.minecraft.world.level.NoiseColumn>();
        java.util.function.BiFunction<Integer,Integer,net.minecraft.world.level.NoiseColumn> at=(a,b)->
                columns.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(a,b),k->gen.getBaseColumn(a,b,height,ctx.randomState()));
        int ceiling=Math.min(height.getMaxBuildHeight(),height.getMinBuildHeight()+gen.getGenDepth());
        int clearance=size.getY()-WatchtowerPiece.SURFACE;
        int best=Integer.MAX_VALUE;BlockPos selected=null;Rotation rotation=null;
        int[][] samples={{-8,-12},{0,-12},{8,-12},{-8,0},{8,0},{-8,12},{0,12},{8,12},
                {-4,-4},{4,-4},{-4,4},{4,4},{-1,-17}};
        search:for(int cx:new int[]{x,ctx.chunkPos().getMinBlockX(),ctx.chunkPos().getMaxBlockX()}){
            var column=at.apply(cx,z);int air=0;
            for(int y=ceiling-1;y>=gen.getSeaLevel();--y){
                var state=column.getBlock(y);
                if(state.isAir()){++air;continue;}
                int open=air;air=0;
                if(open<clearance || !state.isSolid() || !state.getFluidState().isEmpty())continue;
                var center=new BlockPos(cx,y+1,z);
                directions:for(var rot:Rotation.getShuffled(ctx.random())){
                    int penalty=0;
                    for(int[] point:samples){
                        var delta=new BlockPos(point[0],0,point[1]).rotate(rot);
                        var c=at.apply(cx+delta.getX(),z+delta.getZ());
                        // 地基深度内必须找到支撑；拒绝悬崖、岩浆与埋住塔心的岩层。
                        int depth=0;
                        while(depth<WatchtowerPiece.SURFACE && c.getBlock(y-depth).isAir())depth++;
                        if(depth==WatchtowerPiece.SURFACE || !c.getBlock(y-depth).isSolid() || !c.getBlock(y-depth).getFluidState().isEmpty())continue directions;
                        penalty+=depth;
                        boolean tower=Math.abs(point[0])==4;
                        for(int h=1;h<=(tower?clearance:WatchtowerPiece.SURFACE);h++){
                            var block=c.getBlock(y+h);
                            if(!block.getFluidState().isEmpty() || (tower && !block.isAir()))continue directions;
                            if(!block.isAir())penalty++;
                        }
                        if(penalty>=best)continue directions;
                    }
                    best=penalty;selected=center;rotation=rot;
                    if(best==0)break search;
                }
            }
        }
        if(selected==null)return Optional.empty();
        var origin=selected.offset(-size.getX()/2,-WatchtowerPiece.SURFACE,-size.getZ()/2);
        var rot=rotation;
        return Optional.of(new GenerationStub(selected,builder->builder.addPiece(
                new WatchtowerPiece(ctx.structureTemplateManager(),origin,rot,ctx.random()))));
    }
}
