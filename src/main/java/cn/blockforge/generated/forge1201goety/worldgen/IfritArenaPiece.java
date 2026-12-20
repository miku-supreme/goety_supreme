package cn.blockforge.generated.goetysupreme.worldgen;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** 原竞技场模板的分区块放置与底层支撑，外围地形不挖空、不做beard整形。 */
public final class IfritArenaPiece extends TemplateStructurePiece {
    public static final String TEMPLATE_NAME = "ifrit_arena";
    public static final ResourceLocation TEMPLATE_LOCATION = ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, TEMPLATE_NAME);

    public IfritArenaPiece(StructureTemplateManager manager, BlockPos pos, Rotation rotation) {
        super(ModStructures.IFRIT_ARENA_PIECE.get(), 0, manager, TEMPLATE_LOCATION, TEMPLATE_LOCATION.toString(),
                settings(manager, rotation), pos);
        this.template = PreparedStructureTemplates.arena(manager.getOrCreate(TEMPLATE_LOCATION));
    }

    public IfritArenaPiece(StructureTemplateManager manager, CompoundTag tag) {
        super(ModStructures.IFRIT_ARENA_PIECE.get(), tag, manager,
                location -> settings(manager, Rotation.valueOf(tag.getString("ArenaRotation"))));
        this.template = PreparedStructureTemplates.arena(manager.getOrCreate(TEMPLATE_LOCATION));
    }

    private static StructurePlaceSettings settings(StructureTemplateManager manager, Rotation rotation) {
        var size = manager.getOrCreate(TEMPLATE_LOCATION).getSize();
        return new StructurePlaceSettings().setRotation(rotation).setIgnoreEntities(false)
                .setRotationPivot(new BlockPos(size.getX() / 2, 0, size.getZ() / 2));
    }

    // 旧档存的是裸路径；父类在构造期间就用这个位置计算包围盒，不能等放置时再换模板。
    @Override
    protected ResourceLocation makeTemplateLocation() {
        return TEMPLATE_LOCATION;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pos) {
        super.postProcess(level, structureManager, generator, random, box, chunk, pos);
        // 沿用原版结构fillColumnDown，只延长模板最底层已有地基，不在建筑外围造方形平台。
        for (BlockPos local : PreparedStructureTemplates.basePositions(template)) {
            BlockPos world = net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
                    .calculateRelativePosition(placeSettings, local).offset(templatePosition);
            if (box.isInside(world) && level.getBlockState(world).isSolidRender(level, world)) {
                fillColumnDown(level, level.getBlockState(world), world.getX(), world.getY() - 1, world.getZ(), box);
            }
        }
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        // 原竞技场没有DATA标记；核心方块和祭坛的NBT由模板完整加载。
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Template", TEMPLATE_LOCATION.toString());
        tag.putString("ArenaRotation", placeSettings.getRotation().name());
    }
}
