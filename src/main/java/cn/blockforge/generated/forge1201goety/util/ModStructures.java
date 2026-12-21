package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.worldgen.RuinedMinePiece;
import cn.blockforge.generated.goetysupreme.worldgen.RuinedMineStructure;
import cn.blockforge.generated.goetysupreme.worldgen.WatchtowerStructure;
import cn.blockforge.generated.goetysupreme.worldgen.WatchtowerPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 结构注册：林中傀儡废墟。
 * <p>
 * 建筑本体来自用户朋友 Iynette 造的《林中傀儡废墟》（litematic 17×19×18，1693 个方块），
 * 已转成 {@code data/goety_supreme/structures/forest_golem_ruins.nbt}；
 * 绿宝石块正上方放了一个 {@code structure_block(mode=data)} 标记，落地时生成敌对煤炭傀儡。
 */
public final class ModStructures {

    private ModStructures() {
    }

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, GeneratedMod.MOD_ID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, GeneratedMod.MOD_ID);

    public static final RegistryObject<StructureType<WatchtowerStructure>> WATCHTOWER =
            STRUCTURE_TYPES.register("heartless_watchtower", () -> () -> WatchtowerStructure.CODEC);
    public static final RegistryObject<StructurePieceType> WATCHTOWER_PIECE =
            STRUCTURE_PIECES.register("heartless_watchtower", () -> (StructurePieceType) (context,tag) ->
                    new WatchtowerPiece(context.structureTemplateManager(),tag));

    public static final RegistryObject<StructureType<cn.blockforge.generated.goetysupreme.worldgen.IfritArenaStructure>> IFRIT_ARENA =
            STRUCTURE_TYPES.register("ifrit_arena", () -> () -> cn.blockforge.generated.goetysupreme.worldgen.IfritArenaStructure.CODEC);

    public static final RegistryObject<StructurePieceType> IFRIT_ARENA_PIECE =
            STRUCTURE_PIECES.register("ifrit_arena", () -> (StructurePieceType) (context, tag) ->
                    new cn.blockforge.generated.goetysupreme.worldgen.IfritArenaPiece(context.structureTemplateManager(), tag));

    public static final RegistryObject<StructureType<RuinedMineStructure>> RUINED_MINE =
            STRUCTURE_TYPES.register("ruined_mine", () -> () -> RuinedMineStructure.CODEC);

    public static final RegistryObject<StructurePieceType> RUINED_MINE_PIECE =
            STRUCTURE_PIECES.register("ruined_mine",
                    () -> (StructurePieceType) (context, tag) ->
                            new RuinedMinePiece(context.structureTemplateManager(), tag));
}
