package cn.blockforge.generated.goetysupreme.worldgen;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.HostileCoalGolem;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;

/**
 * 废弃矿坑（ruined_mine）的模板片段。
 *
 * 与普通模板片段的两处不同：
 * <ul>
 *   <li>{@code setIgnoreEntities(false)} —— 结构里有两个运输矿车（实体），必须一起生成；</li>
 *   <li>数据标记 {@code coal_golem} 生成的敌对煤炭傀儡会先 {@code setDormant(true)}，
 *       冻结在苏醒动画第一帧，等玩家靠近 8 格才醒来。</li>
 * </ul>
 */
public class RuinedMinePiece extends TemplateStructurePiece {

    public static final String TEMPLATE_NAME = "ruined_mine";
    public static final ResourceLocation TEMPLATE_LOCATION =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, TEMPLATE_NAME);
    /** 结构 nbt 里数据标记的 metadata 字符串。 */
    public static final String MARKER_COAL_GOLEM = "coal_golem";

    /** 构造时缓存的模板（postProcess 里拿不到 StructureTemplateManager）。 */
    private final StructureTemplate cachedTemplate;

    public RuinedMinePiece(StructureTemplateManager templateManager, BlockPos pos) {
        super(ModStructures.RUINED_MINE_PIECE.get(), 0, templateManager,
                TEMPLATE_LOCATION, TEMPLATE_LOCATION.toString(), makeSettings(templateManager), pos);
        this.cachedTemplate = PreparedStructureTemplates.get(templateManager.getOrCreate(TEMPLATE_LOCATION));
        this.template = this.cachedTemplate;
    }

    public RuinedMinePiece(StructureTemplateManager templateManager, CompoundTag tag) {
        super(ModStructures.RUINED_MINE_PIECE.get(), tag, templateManager,
                location -> makeSettings(templateManager));
        this.cachedTemplate = PreparedStructureTemplates.get(templateManager.getOrCreate(TEMPLATE_LOCATION));
        this.template = this.cachedTemplate;
    }

    private static StructurePlaceSettings makeSettings(StructureTemplateManager templateManager) {
        StructureTemplate template = templateManager.getOrCreate(TEMPLATE_LOCATION);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                // 保留实体：两个运输矿车要跟着结构一起生成
                .setIgnoreEntities(false)
                .setRotationPivot(new BlockPos(
                        template.getSize().getX() / 2, 0, template.getSize().getZ() / 2));
        // 【不要加 KeepNearWaterProcessor】
        // 它的规则是「方块周围 2 格内有水就 return null」，等于把靠水的方块整批丢掉。
        // 结构只要挨着河/湖，就会成片缺失 —— 实测表现就是「建筑上半截不见了」。
        // 水灌进遗迹可以接受，方块凭空消失不行。
        // 【不要再加 BlockIgnoreProcessor.STRUCTURE_BLOCK】
        // TemplateStructurePiece.postProcess 的流程是：
        //   placeInWorld(...) 成功
        //   → filterBlocks(pos, settings, Blocks.STRUCTURE_BLOCK)   ← 这里会套用 processor
        //   → 对结果逐个 handleDataMarker
        // 一旦加了 STRUCTURE_BLOCK 处理器，structure_block 会在 filterBlocks 阶段就被过滤成空列表，
        // handleDataMarker 一次都不会被调用 —— 傀儡永远不生成。
        // 标记方块会被正常放置，但 handleDataMarker 里会 setBlock(AIR) 把它清掉。
        return settings;
    }

    /**
     * 逻辑全部交回基类 {@link TemplateStructurePiece#postProcess}。
     *
     * <p>基类自己做三件事：{@code placeSettings.setBoundingBox(box)} → 放置 → 用
     * {@code filterBlocks(STRUCTURE_BLOCK)} 取出数据标记并逐个回调 {@link #handleDataMarker}。
     * 之前手动重写这一段，虽然方块放下了，但 {@code handleDataMarker} 一次都没被调用
     * （日志里 0 次），所以结构里的煤炭傀儡永远不生成。
     *
     * <p>运行时模板已过滤外围空气，但保留内部空气及全部实心方块，不能再按地面高度裁剪建筑。
     */
    // 旧档存的是裸路径；父类在构造期间就用这个位置计算包围盒，不能等放置时再换模板。
    @Override
    protected ResourceLocation makeTemplateLocation() {
        return TEMPLATE_LOCATION;
    }

    @Override
    public void postProcess(net.minecraft.world.level.WorldGenLevel level,
                            net.minecraft.world.level.StructureManager manager,
                            net.minecraft.world.level.chunk.ChunkGenerator generator,
                            RandomSource random,
                            BoundingBox box,
                            net.minecraft.world.level.ChunkPos chunkPos,
                            BlockPos pos) {
        super.postProcess(level, manager, generator, random, box, chunkPos, pos);
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level,
                                    RandomSource random, BoundingBox box) {
        if (!MARKER_COAL_GOLEM.equals(name)) {
            return;
        }
        HostileCoalGolem golem = ModEntityTypes.HOSTILE_COAL_GOLEM.get().create(level.getLevel());
        if (golem == null) {
            return;
        }
        // 照灾变 Cursed_Pyramid_Structure#handleDataMarker 的写法，一步不多：
        //   setPersistenceRequired() → moveTo(pos) → finalizeSpawn(...) → addFreshEntity → setBlock(AIR)
        golem.setPersistenceRequired();
        golem.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        golem.finalizeSpawn(level, level.getCurrentDifficultyAt(pos),
                MobSpawnType.STRUCTURE, null, null);
        // 遗迹傀儡：初始休眠，玩家靠近 8 格才触发苏醒动画
        golem.setDormant(true);
        // 【必须用 ServerLevelAccessor.addFreshEntity】
        // 照灾变 Cursed_Pyramid_Structure.handleDataMarker 的写法：
        //   worldIn.addFreshEntity(xxx); worldIn.setBlock(pos, AIR, 2);
        // 之前写成 level.getLevel().addFreshEntity(...) 绕过了 WorldGenRegion，
        // chunk 生成未完成时实体会被静默丢弃 —— 这就是「煤炭傀儡经常生成不了」的原因。
        level.addFreshEntity(golem);
        // 清掉数据标记方块，避免实体卡在 structure_block 里
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Template", TEMPLATE_LOCATION.toString());
    }
}
