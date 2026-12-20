package cn.blockforge.generated.goetysupreme.worldgen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** 只处理运行时副本，用户模板文件、方块实体和实体内容保持原样。 */
final class PreparedStructureTemplates {
    private static final Map<StructureTemplate, StructureTemplate> CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<StructureTemplate, StructureTemplate> ARENAS =
            Collections.synchronizedMap(new WeakHashMap<>());

    static StructureTemplate arena(StructureTemplate original) {
        return ARENAS.computeIfAbsent(original, key -> prepare(key,true));
    }

    private static final Map<StructureTemplate, java.util.List<net.minecraft.core.BlockPos>> BASE_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    static java.util.List<net.minecraft.core.BlockPos> basePositions(StructureTemplate template) {
        synchronized (BASE_CACHE) {
            return BASE_CACHE.computeIfAbsent(template, key -> {
                CompoundTag data = key.save(new CompoundTag());
                ListTag palette = data.getList("palette", Tag.TAG_COMPOUND);
                return data.getList("blocks", Tag.TAG_COMPOUND).stream().map(CompoundTag.class::cast)
                        .filter(block -> block.getList("pos", Tag.TAG_INT).getInt(1) == 0)
                        .filter(block -> !isAir(palette.getCompound(block.getInt("state")).getString("Name")))
                        .map(block -> {
                            ListTag pos = block.getList("pos", Tag.TAG_INT);
                            return new net.minecraft.core.BlockPos(pos.getInt(0), 0, pos.getInt(2));
                        }).toList();
            });
        }
    }

    private PreparedStructureTemplates() {
    }

    static StructureTemplate get(StructureTemplate original) {
        synchronized (CACHE) {
            return CACHE.computeIfAbsent(original, key -> prepare(key,false));
        }
    }

    private static StructureTemplate prepare(StructureTemplate original, boolean arena) {
        CompoundTag data = original.save(new CompoundTag());
        ListTag palette = data.getList("palette", Tag.TAG_COMPOUND);
        // 两个随包模板都是单调色板；资源包改成多调色板时保持原样，避免错误删块。
        if (palette.isEmpty()) {
            return original;
        }
        ListTag blocks = data.getList("blocks", Tag.TAG_COMPOUND);
        TemplateTerrainGeometry shape = new TemplateTerrainGeometry(
                original.getSize().getX(), original.getSize().getY(), original.getSize().getZ());
        for (Tag entry : blocks) {
            CompoundTag block = (CompoundTag) entry;
            String name = palette.getCompound(block.getInt("state")).getString("Name");
            if (!isAir(name) && !"minecraft:structure_void".equals(name)) {
                ListTag pos = block.getList("pos", Tag.TAG_INT);
                shape.include(pos.getInt(0), pos.getInt(1), pos.getInt(2));
            }
        }
        // 竞技场的最低层是完整方形下界岩；只投影其上的实际建筑，不把四角算作战斗区。
        blocks.removeIf(entry -> {
            CompoundTag block = (CompoundTag) entry;
            if (!isAir(palette.getCompound(block.getInt("state")).getString("Name"))) {
                return false;
            }
            ListTag pos = block.getList("pos", Tag.TAG_INT);
            if (arena && shape.hasSuperstructure(pos.getInt(0),pos.getInt(2))) return false;
            return !shape.isInteriorAir(pos.getInt(0), pos.getInt(1), pos.getInt(2));
        });
        // 矿坑模板同一位置同时存了傀儡实体和DATA标记，保留标记生成路径及两个矿车。
        ListTag entities = data.getList("entities", Tag.TAG_COMPOUND);
        entities.removeIf(entry -> {
            CompoundTag entity = (CompoundTag) entry;
            if (!"goety_supreme:hostile_coal_golem".equals(entity.getCompound("nbt").getString("id"))) {
                return false;
            }
            ListTag entityPos = entity.getList("blockPos", Tag.TAG_INT);
            return blocks.stream().map(CompoundTag.class::cast).anyMatch(block -> {
                ListTag pos = block.getList("pos", Tag.TAG_INT);
                return "coal_golem".equals(block.getCompound("nbt").getString("metadata"))
                        && entityPos.equals(pos);
            });
        });
        StructureTemplate result = new StructureTemplate();
        result.load(BuiltInRegistries.BLOCK.asLookup(), data);
        return result;
    }

    private static boolean isAir(String name) {
        return "minecraft:air".equals(name) || "minecraft:cave_air".equals(name)
                || "minecraft:void_air".equals(name);
    }
}
