package cn.blockforge.generated.goetysupreme.worldgen;

import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;

public final class WatchtowerPiece extends TemplateStructurePiece {
    static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("goety_supreme","heartless_watchtower");
    static final int SURFACE=7;
    // 原件中脚底为实地、周围 3×3 至少四格净空的位置。所有区块共享一次洗牌结果。
    private static final int[][] OUTSIDE={{8,2},{11,2},{14,5},{17,8},{20,8},{20,11},{20,14},
            {20,17},{20,20},{20,23},{2,29},{20,29},{5,32}};
    private final int[] patrol;
    static int[] choose(RandomSource random){
        int[] order=java.util.stream.IntStream.range(0,OUTSIDE.length).toArray();
        for(int i=0;i<6;i++){
            int j=i+random.nextInt(order.length-i), tmp=order[i];order[i]=order[j];order[j]=tmp;
        }
        return java.util.Arrays.copyOf(order,6);
    }
    WatchtowerPiece(StructureTemplateManager manager,BlockPos pos,Rotation rotation,RandomSource random){
        super(ModStructures.WATCHTOWER_PIECE.get(),0,manager,ID,ID.toString(),settings(manager,rotation),pos);
        patrol=choose(random);
    }
    public WatchtowerPiece(StructureTemplateManager manager,CompoundTag tag){
        super(ModStructures.WATCHTOWER_PIECE.get(),tag,manager,loc->settings(manager,Rotation.valueOf(tag.getString("TowerRotation"))));
        patrol=tag.getIntArray("Patrol");
    }
    private static StructurePlaceSettings settings(StructureTemplateManager manager,Rotation rotation){
        var size=manager.getOrCreate(ID).getSize();
        return new StructurePlaceSettings().setRotation(rotation).setRotationPivot(new BlockPos(size.getX()/2,0,size.getZ()/2));
    }
    @Override protected ResourceLocation makeTemplateLocation(){return ID;}
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context,CompoundTag tag){
        super.addAdditionalSaveData(context,tag);tag.putString("TowerRotation",placeSettings.getRotation().name());
        tag.putIntArray("Patrol",patrol);
    }
    @Override protected void handleDataMarker(String name,BlockPos pos,ServerLevelAccessor level,RandomSource random,BoundingBox box){}
    private BlockPos at(BlockPos local){return StructureTemplate.calculateRelativePosition(placeSettings,local).offset(templatePosition);}
    @Override public void postProcess(WorldGenLevel level,StructureManager structures,ChunkGenerator gen,RandomSource random,
                                      BoundingBox box,ChunkPos chunk,BlockPos origin){
        super.postProcess(level,structures,gen,random,box,chunk,origin);
        for(int x:new int[]{7,13}){
            var chestPos=at(new BlockPos(x,4,17));
            if(box.isInside(chestPos) && level.getBlockEntity(chestPos) instanceof com.Polarice3.Goety.common.blocks.entities.LoftyChestBlockEntity chest){
                chest.setLootTable(ResourceLocation.fromNamespaceAndPath("goety_supreme","chests/heartless_watchtower"),random.nextLong());
                chest.setChanged();
            }
        }
        for(var base:PreparedStructureTemplates.basePositions(template)){
            var p=at(base);
            if(box.isInside(p) && level.getBlockState(p).isSolidRender(level,p))
                fillColumnDown(level,level.getBlockState(p),p.getX(),p.getY()-1,p.getZ(),box);
        }
        // 按实际区块裁剪，模板的转向和守卫落点始终一致。没有区块加载时补刷逻辑。
        spawn(level,box,new BlockPos(8,18,16),false,Items.NETHERITE_SWORD);
        spawn(level,box,new BlockPos(12,18,16),false,Items.NETHERITE_AXE);
        for(int i=0;i<patrol.length;i++){
            int[] seat=OUTSIDE[patrol[i]];
            spawn(level,box,new BlockPos(seat[0],SURFACE,seat[1]),i<2,null);
        }
    }
    private void spawn(WorldGenLevel level,BoundingBox box,BlockPos local,boolean bulwark,net.minecraft.world.item.Item weapon){
        var pos=at(local);if(!box.isInside(pos))return;
        Mob mob=bulwark?ModEntityTypes.HEARTLESS_BULWARK_GUARD.get().create(level.getLevel()):EntityType.WITHER_SKELETON.create(level.getLevel());
        if(mob==null)return;
        mob.moveTo(pos,0,0);mob.finalizeSpawn(level,level.getCurrentDifficultyAt(pos),MobSpawnType.STRUCTURE,null,null);
        if(weapon!=null){
            mob.setItemSlot(EquipmentSlot.HEAD,Items.NETHERITE_HELMET.getDefaultInstance());
            mob.setItemSlot(EquipmentSlot.CHEST,Items.NETHERITE_CHESTPLATE.getDefaultInstance());
            mob.setItemSlot(EquipmentSlot.LEGS,Items.NETHERITE_LEGGINGS.getDefaultInstance());
            mob.setItemSlot(EquipmentSlot.FEET,Items.NETHERITE_BOOTS.getDefaultInstance());
            mob.setItemSlot(EquipmentSlot.MAINHAND,weapon.getDefaultInstance());
        }
        mob.setPersistenceRequired();level.addFreshEntityWithPassengers(mob);
    }
}
