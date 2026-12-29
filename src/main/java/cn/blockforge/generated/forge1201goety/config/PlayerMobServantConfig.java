package cn.blockforge.generated.goetysupreme.config;

import cn.blockforge.generated.goetysupreme.GeneratedMod;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal;
import cn.blockforge.generated.goetysupreme.renderer.PlayerMobServantRenderer;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantSkinLayers;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PlayerMobServantConfig {
    public static final String DEFAULT_SKIN = "goety_supreme:textures/entity/player_mob_servant.png";
    public static final String PLAYER_MOBS_SKIN_NAMESPACE = "player_mobs";

    public static final List<String> DEFAULT_SPAWN_ITEMS = List.of(
            "minecraft:bow-90",
            "minecraft:crossbow-10",
            "minecraft:stone_sword-64",
            "minecraft:iron_sword-20",
            "minecraft:golden_sword-10",
            "minecraft:diamond_sword-5",
            "minecraft:netherite_sword-1");

    public static final List<String> DEFAULT_SPAWN_ITEMS_OFFHAND = List.of(
            "minecraft:shield-1",
            "minecraft:air-4");

    public static final List<String> DEFAULT_MOB_NAMES = List.of(
            "Slivewolf", "Mikumiku39super", "Player__7", "Sain_lin", "Melechlyon", "__kun__kun__",
            "Xueyuefeng", "Wu1wu2", "Uufggtydthd", "Zara_i", "TaoSu233", "Xian_ren2",
            "Rozaliya1", "Simulink__1", "Xin_tiris", "Qoocies", "Crystalskeleton9", "jakioverlord233",
            "Kingjade1", "laowang237", "toi_et_moi", "CLPOM", "1122xiaold", "Crystal", "Lynette",
            "Elysifall", "Player_VI", "advcage", "T0346", "lll252", "xf_lynette", "miku39super", "Akizuki_Ayane");

    private static final List<String> DEFAULTS_BEFORE_LYNETTE = DEFAULT_MOB_NAMES.subList(0, 30);

    /** 上一版默认名单（29 项，末位 T0346，还没有 lll252）。 */
    private static final List<String> PREVIOUS_DEFAULT_MOB_NAMES = List.of(
            "Slivewolf", "Mikumiku39super", "Player__7", "Sain_lin", "Melechlyon", "__kun__kun__",
            "Xueyuefeng", "Wu1wu2", "Uufggtydthd", "Zara_i", "TaoSu233", "Xian_ren2",
            "Rozaliya1", "Simulink__1", "Xin_tiris", "Qoocies", "Crystalskeleton9", "jakioverlord233",
            "Kingjade1", "laowang237", "toi_et_moi", "CLPOM", "1122xiaold", "Crystal", "Lynette",
            "Elysifall", "Player_VI", "advcage", "T0346");

    /** 上上一版默认名单（28 项，末位 advcage，还没有 T0346 / lll252）。 */
    private static final List<String> PREVIOUS2_DEFAULT_MOB_NAMES = List.of(
            "Slivewolf", "Mikumiku39super", "Player__7", "Sain_lin", "Melechlyon", "__kun__kun__",
            "Xueyuefeng", "Wu1wu2", "Uufggtydthd", "Zara_i", "TaoSu233", "Xian_ren2",
            "Rozaliya1", "Simulink__1", "Xin_tiris", "Qoocies", "Crystalskeleton9", "jakioverlord233",
            "Kingjade1", "laowang237", "toi_et_moi", "CLPOM", "1122xiaold", "Crystal", "Lynette",
            "Elysifall", "Player_VI", "advcage");

    /** 再上一版默认名单（26 项，末位 Elysifall，还没有 Player_VI / advcage / T0346）。 */
    private static final List<String> PREVIOUS3_DEFAULT_MOB_NAMES = List.of(
            "Slivewolf", "Mikumiku39super", "Player__7", "Sain_lin", "Melechlyon", "__kun__kun__",
            "Xueyuefeng", "Wu1wu2", "Uufggtydthd", "Zara_i", "TaoSu233", "Xian_ren2",
            "Rozaliya1", "Simulink__1", "Xin_tiris", "Qoocies", "Crystalskeleton9", "jakioverlord233",
            "Kingjade1", "laowang237", "toi_et_moi", "CLPOM", "1122xiaold", "Crystal", "Lynette",
            "Elysifall");

    /** 更早一版默认名单（25 项，末位 Lynette，还没有 Elysifall）。 */
    private static final List<String> PREVIOUS4_DEFAULT_MOB_NAMES = List.of(
            "Slivewolf", "Mikumiku39super", "Player__7", "Sain_lin", "Melechlyon", "__kun__kun__",
            "Xueyuefeng", "Wu1wu2", "Uufggtydthd", "Zara_i", "TaoSu233", "Xian_ren2",
            "Rozaliya1", "Simulink__1", "Xin_tiris", "Qoocies", "Crystalskeleton9", "jakioverlord233",
            "Kingjade1", "laowang237", "toi_et_moi", "CLPOM", "1122xiaold", "Crystal", "Lynette");

    private static final List<String> OLDER_DEFAULT_MOB_NAMES = List.of(
            "Slivewolf", "Mikumiku39super", "Player__7", "Sain_lin", "Melechlyon", "__kun__kun__",
            "Xueyuefeng", "Wu1wu2", "Uufggtydthd", "Zara_i", "TaoSu233", "Xian_ren2",
            "Rozaliya1", "Simulink__1", "Xin_tiris", "Qoocies", "Crystalskeleton9", "jakioverlord233",
            "Kingjade1", "laowang237", "toi_et_moi", "CLPOM", "1122xiaold", "Crystal");

    private static final List<String> LEGACY_DEFAULT_MOB_NAMES = List.of(
            "mireyni", "mikumiku39super", "rozaliya1", "0_uvu_0", "doilly", "xi_55",
            "baicha_yoyo", "rotten_oranges", "nekogina", "canchen0", "asdgsdfdgf", "miiik3s", "mwvvw",
            "kumuras", "miku39super", "simulink_1", "simulink__1", "lyaei", "duaa0", "asilari", "teauuud",
            "bunnyinfinity", "lunity99", "lopeeed", "cookiewi", "fentjia", "teapoot_", "lcandyl", "mxntsunndae",
            "ynsc", "pdppd91", "bakadz", "mikanunu", "miel_bun", "qoocies", "cookitos", "xin_tiris");

    public static ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static ForgeConfigSpec.DoubleValue MELEE_DAMAGE;
    public static ForgeConfigSpec.DoubleValue MELEE_ATTACK_RANGE;

    public static ForgeConfigSpec.DoubleValue MELEE_KEEP_DISTANCE_MIN;
    public static ForgeConfigSpec.DoubleValue MELEE_KEEP_DISTANCE_MAX;
    public static ForgeConfigSpec.DoubleValue BOW_DAMAGE;
    public static ForgeConfigSpec.DoubleValue ARMOR;
    public static ForgeConfigSpec.DoubleValue KNOCKBACK_RESISTANCE;
    public static ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static ForgeConfigSpec.DoubleValue MOVEMENT_SPEED;
    public static ForgeConfigSpec.DoubleValue FOLLOW_RANGE;

    public static ForgeConfigSpec.ConfigValue<List<? extends String>> MOB_NAMES;
    public static ForgeConfigSpec.ConfigValue<String> SKIN;
    public static ForgeConfigSpec.EnumValue<ModelType> MODEL;
    public static ForgeConfigSpec.BooleanValue COPY_OWNER_SKIN;

    public static ForgeConfigSpec.EnumValue<SkinLayerMode> THREE_D_SKIN_LAYERS;

    public static ForgeConfigSpec.IntValue WEAPON_CHANCE, SHIELD_CHANCE, ABYSS_CHANCE, ABYSS_CAP;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> WEAPONS, MATERIALS, ARMOR_SETS, ARMOR_MATERIALS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> SPAWN_ITEMS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> SPAWN_ITEMS_OFFHAND;

    public static ForgeConfigSpec.BooleanValue SHIELD_ENABLED;
    public static ForgeConfigSpec.BooleanValue BATTLE_DIAGNOSTICS;
    public static ForgeConfigSpec.IntValue ATTACK_POTION_CD, LINGERING_POTION_CD, HEALING_POTION_CD, SHARED_POTION_CD;
    public static ForgeConfigSpec.DoubleValue SHIELD_APPROACH_RANGE;
    public static ForgeConfigSpec.DoubleValue SHIELD_APPROACH_SPEED;

    public static ForgeConfigSpec.DoubleValue SNEAK_SPEED_MULTIPLIER;
    public static ForgeConfigSpec.IntValue SHIELD_BREAK_DISABLE_TICKS;
    public static ForgeConfigSpec.IntValue SHIELD_BLOCK_LIMIT;
    public static ForgeConfigSpec.IntValue SHIELD_CROUCH_BLOCK_LIMIT;
    public static ForgeConfigSpec.IntValue SHIELD_BLOCK_DISABLE_TICKS;
    public static ForgeConfigSpec.IntValue SHIELD_TOGGLE_WINDOW_TICKS;
    public static ForgeConfigSpec.IntValue SHIELD_TOGGLE_LIMIT;
    public static ForgeConfigSpec.IntValue SHIELD_CROUCH_FORCE_STAND_BLOCKS;
    public static ForgeConfigSpec.IntValue FORCED_STAND_TICKS;

    public static ForgeConfigSpec.DoubleValue TRIDENT_MELEE_RANGE;
    public static ForgeConfigSpec.IntValue TRIDENT_THROW_INTERVAL;
    public static ForgeConfigSpec.DoubleValue TRIDENT_THROW_DAMAGE;

    public static ForgeConfigSpec.DoubleValue ENDER_PEARL_MIN_DISTANCE;
    public static ForgeConfigSpec.DoubleValue ENDER_PEARL_DAMAGE;
    public static ForgeConfigSpec.IntValue ENDER_PEARL_THROW_INTERVAL;

    public static ForgeConfigSpec.DoubleValue EAT_RANGE;

    public static ForgeConfigSpec.DoubleValue PREBUFF_EAT_RANGE;
    public static ForgeConfigSpec.BooleanValue AUTO_PICKUP_ENABLED;
    public static ForgeConfigSpec.IntValue DODGE_RADIUS, DODGE_LOOKAHEAD, DODGE_DURATION, DODGE_COOLDOWN, DODGE_BARRAGE;
    public static ForgeConfigSpec.BooleanValue DODGE_EMERGENCY;
    public static ForgeConfigSpec.BooleanValue SEEK_SUPPLIES,OWNER_GIFTS,ALLOW_LIST;
    public static ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> PICKUP_TYPES,PICKUP_ITEMS;
    public static ForgeConfigSpec.IntValue STARTER_BREAD_COUNT;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Player Mob servant config.")
                .push("player_mob_servant");
        builder.push("debug");
        BATTLE_DIAGNOSTICS=builder.comment("自动记录玩家生物战斗诊断（含仆从名称、坐标和装备），下次启动世界生效。")
                .define("battle_diagnostics",false);
        builder.pop().push("attributes");

        MAX_HEALTH = builder
                .defineInRange("max_health", 20.0D, 1.0D, Double.MAX_VALUE);
        MELEE_DAMAGE = builder
                .defineInRange("melee_damage", 3.0D, 0.0D, Double.MAX_VALUE);
        MELEE_ATTACK_RANGE = builder
                .defineInRange("melee_attack_range", 2.0D, 0.5D, 64.0D);
        MELEE_KEEP_DISTANCE_MIN = builder
                .defineInRange("melee_keep_distance_min", 1.0D, 0.0D, 64.0D);
        MELEE_KEEP_DISTANCE_MAX = builder
                .defineInRange("melee_keep_distance_max", 1.5D, 0.0D, 64.0D);
        BOW_DAMAGE = builder
                .defineInRange("bow_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        ARMOR = builder
                .defineInRange("armor", 0.0D, 0.0D, Double.MAX_VALUE);
        KNOCKBACK_RESISTANCE = builder
                .defineInRange("knockback_resistance", 0.0D, 0.0D, Double.MAX_VALUE);
        ARMOR_TOUGHNESS = builder
                .defineInRange("armor_toughness", 0.0D, 0.0D, Double.MAX_VALUE);
        MOVEMENT_SPEED = builder
                .defineInRange("movement_speed", 0.25D, 0.0D, Double.MAX_VALUE);
        FOLLOW_RANGE = builder
                .defineInRange("follow_range", 36.0D, 1.0D, 2048.0D);

        builder.pop().push("appearance");
        MOB_NAMES = builder
                .defineListAllowEmpty("Mob Names", DEFAULT_MOB_NAMES, PlayerMobServantConfig::isMobName);
        SKIN = builder
                .define("skin", DEFAULT_SKIN, PlayerMobServantConfig::isResourceLocation);
        MODEL = builder
                .defineEnum("model", ModelType.SLIM);
        COPY_OWNER_SKIN = builder
                .define("copy_owner_skin", false);
        THREE_D_SKIN_LAYERS = builder
                .defineEnum("three_d_skin_layers", SkinLayerMode.AUTO);

        builder.pop().push("starting_equipment");
        WEAPON_CHANCE=builder.defineInRange("weapon_chance",100,0,100);
        SHIELD_CHANCE=builder.defineInRange("shield_chance",50,0,100);
        ABYSS_CHANCE=builder.defineInRange("abyss_trident_chance",10,0,30);
        ABYSS_CAP=builder.defineInRange("abyss_trident_cap",30,0,30);
        WEAPONS=pool(builder,"weapon_types",List.of("sword@40","axe@20","bow@30","crossbow@10"));
        MATERIALS=pool(builder,"weapon_materials",List.of("stone@65","golden@10","iron@20","diamond@4","netherite@1"));
        ARMOR_SETS=pool(builder,"armor_sets",List.of("none@50","helmet@20","chestplate@15","upper@10","full@5"));
        ARMOR_MATERIALS=pool(builder,"armor_materials",List.of("leather@45","golden@20","chainmail@25","iron@9","diamond@1"));
        SPAWN_ITEMS=builder.comment("非空时替代普通武器池；物品ID@权重。")
                .defineListAllowEmpty("custom_mainhand",List.<String>of(),PlayerMobServantConfig::isWeightedItemEntry);
        SPAWN_ITEMS_OFFHAND=builder.comment("非空时替代普通副手盾牌池。")
                .defineListAllowEmpty("custom_offhand",List.<String>of(),PlayerMobServantConfig::isWeightedItemEntry);
        builder.pop().push("combat").push("potions");

        ATTACK_POTION_CD = builder.comment("攻击性喷溅药水冷却（刻）").defineInRange("attack_potion_cooldown",300,0,Integer.MAX_VALUE);
        LINGERING_POTION_CD = builder.comment("攻击性滞留药水冷却（刻）").defineInRange("lingering_potion_cooldown",400,0,Integer.MAX_VALUE);
        HEALING_POTION_CD = builder.comment("饮用、自救和友军治疗共用冷却（刻）").defineInRange("healing_potion_cooldown",200,0,Integer.MAX_VALUE);
        SHARED_POTION_CD = builder.comment("全部药水的最短使用间隔（刻）").defineInRange("shared_potion_cooldown",100,0,Integer.MAX_VALUE);
        builder.pop().pop().push("advanced").push("shield");
        SHIELD_ENABLED = builder
                .define("shield_enabled", true);
        SHIELD_APPROACH_RANGE = builder
                .defineInRange("shield_crouch_approach_range", 3.0D, 0.0D, Double.MAX_VALUE);
        SHIELD_APPROACH_SPEED = builder
                .defineInRange("shield_approach_speed", 0.45D, 0.05D, Double.MAX_VALUE);
        SNEAK_SPEED_MULTIPLIER = builder
                .defineInRange("sneak_speed_multiplier", 0.3D, 0.05D, 1.0D);
        SHIELD_BREAK_DISABLE_TICKS = builder
                .defineInRange("shield_break_disable_ticks", 100, 0, Integer.MAX_VALUE);
        SHIELD_BLOCK_LIMIT = builder
                .defineInRange("shield_block_limit", 5, 0, Integer.MAX_VALUE);
        SHIELD_CROUCH_BLOCK_LIMIT = builder
                .defineInRange("shield_crouch_block_limit", 8, 1, Integer.MAX_VALUE);
        SHIELD_BLOCK_DISABLE_TICKS = builder
                .defineInRange("shield_block_disable_ticks", 40, 0, Integer.MAX_VALUE);

        SHIELD_TOGGLE_WINDOW_TICKS = builder
                .defineInRange("shield_toggle_window_ticks", 40, 1, Integer.MAX_VALUE);
        SHIELD_TOGGLE_LIMIT = builder
                .defineInRange("shield_toggle_limit", 5, 1, Integer.MAX_VALUE);
        SHIELD_CROUCH_FORCE_STAND_BLOCKS = builder
                .defineInRange("shield_crouch_force_stand_blocks", 4, 1, Integer.MAX_VALUE);
        FORCED_STAND_TICKS = builder
                .defineInRange("shield_forced_stand_ticks", 60, 20, Integer.MAX_VALUE);

        builder.pop().pop().push("combat").push("trident");
        TRIDENT_MELEE_RANGE = builder
                .defineInRange("trident_melee_range", 6.0D, 1.0D, Double.MAX_VALUE);
        TRIDENT_THROW_INTERVAL = builder
                .defineInRange("trident_throw_interval", 20, 5, Integer.MAX_VALUE);
        TRIDENT_THROW_DAMAGE = builder
                .defineInRange("trident_throw_damage", 8.0D, 0.0D, Double.MAX_VALUE);

        builder.pop().push("ender_pearl");
        ENDER_PEARL_MIN_DISTANCE = builder
                .defineInRange("ender_pearl_min_distance", 12.0D, 1.0D, Double.MAX_VALUE);
        ENDER_PEARL_DAMAGE = builder
                .defineInRange("ender_pearl_damage", 5.0D, 0.0D, Double.MAX_VALUE);
        ENDER_PEARL_THROW_INTERVAL = builder
                .defineInRange("ender_pearl_throw_interval", 60, 5, Integer.MAX_VALUE);

        builder.pop().pop().push("survival");
        EAT_RANGE = builder
                .defineInRange("eat_range", 18.0D, 1.0D, Double.MAX_VALUE);
        PREBUFF_EAT_RANGE = builder
                .defineInRange("prebuff_eat_range", 16.0D, 1.0D, Double.MAX_VALUE);
        STARTER_BREAD_COUNT = builder.defineInRange("starter_bread_count", 3, 0, Integer.MAX_VALUE);
        builder.pop().push("advanced").push("dodge");
        DODGE_RADIUS = builder.comment("弹射物感知范围（格），0 关闭主动闪避").defineInRange("dodge_radius",12,0,64);
        DODGE_LOOKAHEAD = builder.comment("预判飞行刻数").defineInRange("dodge_lookahead",10,1,40);
        DODGE_DURATION = builder.comment("一次侧闪持续刻数").defineInRange("dodge_duration",5,1,40);
        DODGE_COOLDOWN = builder.comment("侧闪结束后的冷却刻数").defineInRange("dodge_cooldown",20,1,Integer.MAX_VALUE);
        DODGE_BARRAGE = builder.comment("预计同时命中的弹射物达到此数时斜向推进").defineInRange("dodge_barrage",3,1,Integer.MAX_VALUE);
        DODGE_EMERGENCY = builder.comment("冷却期间允许一次预计致死的紧急侧闪").define("dodge_emergency",true);
        builder.pop().pop().push("pickup");
        AUTO_PICKUP_ENABLED = builder
                .comment("玩家生物自动拾取总开关；关闭后所有个人设置均暂停。")
                .define("auto_pickup_enabled", true);
        SEEK_SUPPLIES=builder.comment("空闲时仅主动寻找缺少的食物与装备。").define("seek_missing_supplies",true);
        OWNER_GIFTS=builder.comment("额外收下主人主动扔出的物品，仍检查归属、延迟、保护物品与容量。").define("accept_owner_gifts",true);
        ALLOW_LIST=builder.comment("true 仅拾取名单物品；false 按分类拾取并排除名单物品。").define("pickup_allow_list",false);
        PICKUP_TYPES=builder.comment("全局默认分类，另可加入：聚晶、建筑方块、普通材料、其他物品。")
                .defineListAllowEmpty("pickup_categories",java.util.List.of("食物","盔甲","近战武器","远程武器","盾牌","箭矢","药水","末影珍珠","法杖","图腾","灵魂治疗","投掷武器"),s->s instanceof String);
        PICKUP_ITEMS=builder.comment("默认物品名单，最多18个注册名，例如 minecraft:rotten_flesh。界面可为本人或单个仆从单独设置。")
                .defineListAllowEmpty("pickup_items",java.util.List.<String>of(),s->s instanceof String id && net.minecraft.resources.ResourceLocation.tryParse(id)!=null);
        builder.pop().pop();
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> pool(ForgeConfigSpec.Builder b,String name,List<String> defaults){
        return b.comment("名称@正整数权重，按总权重归一化。Name@weight.").defineList(name,defaults,o->{
            if(!(o instanceof String s))return false;
            WeightedItem parsed=parseWeightedItem(s);
            return parsed!=null && defaults.stream().anyMatch(v->v.startsWith(parsed.itemId()+"@"));
        });
    }

    private PlayerMobServantConfig() {
    }

    public static List<String> mobNames() {
        List<String> names = new ArrayList<>();
        List<? extends String> configured = MOB_NAMES.get();
        if (configured == null) {
            return names;
        }
        for (String value : configured) {
            String name = trim(value);
            if (isMobName(name)) {
                names.add(name);
            }
        }
        return names;
    }

    public static List<ResourceLocation> mobSkinCandidates(String name) {
        String configured = trim(name);
        if (!isMobName(configured)) {
            return List.of();
        }
        String pathName = configured.toLowerCase(Locale.ROOT);
        LinkedHashSet<ResourceLocation> candidates = new LinkedHashSet<>();
        for (String namespace : List.of(PLAYER_MOBS_SKIN_NAMESPACE, GeneratedMod.MOD_ID)) {
            candidates.add(ResourceLocation.fromNamespaceAndPath(namespace, "skins/" + pathName + ".png"));
            candidates.add(ResourceLocation.fromNamespaceAndPath(namespace, "textures/skins/" + pathName + ".png"));
            candidates.add(ResourceLocation.fromNamespaceAndPath(namespace,
                    "textures/entity/skins/" + pathName + ".png"));
        }
        return List.copyOf(candidates);
    }

    public static ResourceLocation mobSkinLocation(String name) {
        List<ResourceLocation> candidates = mobSkinCandidates(name);
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    public static String matchMobName(String text) {
        String value = trim(text);
        if (value.isEmpty()) {
            return null;
        }
        List<String> names = mobNames();
        if (names.isEmpty()) {
            return null;
        }
        for (String name : names) {
            if (name.equalsIgnoreCase(value)) {
                return name;
            }
        }
        for (String token : value.split("[^0-9A-Za-z_]+")) {
            if (token.isEmpty()) {
                continue;
            }
            for (String name : names) {
                if (name.equalsIgnoreCase(token)) {
                    return name;
                }
            }
        }
        String best = null;
        int bestStart = Integer.MAX_VALUE;
        String lower = value.toLowerCase(Locale.ROOT);
        for (String name : names) {
            String needle = name.toLowerCase(Locale.ROOT);
            int index = lower.indexOf(needle);
            while (index >= 0) {
                if (isWordBoundary(value, index, name.length()) && index < bestStart) {
                    best = name;
                    bestStart = index;
                }
                index = lower.indexOf(needle, index + 1);
            }
        }
        return best;
    }

    private static boolean isWordBoundary(String text, int index, int length) {
        if (index > 0 && isNameChar(text.charAt(index - 1))) {
            return false;
        }
        int end = index + length;
        return end >= text.length() || !isNameChar(text.charAt(end));
    }

    private static boolean isNameChar(char value) {
        return (value >= '0' && value <= '9') || (value >= 'a' && value <= 'z')
                || (value >= 'A' && value <= 'Z') || value == '_';
    }

    public static String skin() {
        String configured = trim(SKIN.get());
        return isResourceLocation(configured) ? configured : DEFAULT_SKIN;
    }

    public static ResourceLocation skinLocation() {
        ResourceLocation location = ResourceLocation.tryParse(skin());
        return location == null ? ResourceLocation.parse(DEFAULT_SKIN) : normalizeTextureLocation(location);
    }

    private static ResourceLocation normalizeTextureLocation(ResourceLocation location) {
        String path = location.getPath();
        if (!path.startsWith("textures/")) {
            path = "textures/" + path;
        }
        if (!path.endsWith(".png")) {
            path += ".png";
        }
        return ResourceLocation.fromNamespaceAndPath(location.getNamespace(), path);
    }

    public static boolean useSlimArms() {
        return MODEL.get() == ModelType.SLIM;
    }

    public static boolean use3DSkinLayers() {
        SkinLayerMode mode = THREE_D_SKIN_LAYERS.get();
        if (mode == SkinLayerMode.ON) {
            return true;
        }
        if (mode == SkinLayerMode.OFF) {
            return false;
        }
        return is3DSkinLayersLoaded();
    }

    /** 模组列表运行期不变，这个检测结果算一次就够；原来放在渲染热路径上每帧每实体都遍历一遍 ModList。 */
    private static Boolean threeDSkinLayersLoaded;

    private static boolean is3DSkinLayersLoaded() {
        if (threeDSkinLayersLoaded == null) {
            boolean[] found = {false};
            ModList.get().forEachModContainer((id, container) -> {
                String lower = id.toLowerCase(Locale.ROOT);
                if (lower.contains("skinlayer") || lower.contains("skin_layer") || lower.contains("3dskin")) {
                    found[0] = true;
                }
            });
            threeDSkinLayersLoaded = found[0];
        }
        return threeDSkinLayersLoaded;
    }

    public static List<? extends String> mainhandItems() {
        return listOrEmpty(SPAWN_ITEMS.get());
    }

    public static List<? extends String> offhandItems() {
        return listOrEmpty(SPAWN_ITEMS_OFFHAND.get());
    }

    public static boolean isResourceLocation(Object value) {
        return value instanceof String string && isResourceLocation(trim(string));
    }

    public static boolean isMobName(Object value) {
        if (!(value instanceof String string)) {
            return false;
        }
        String name = trim(string);
        return !name.isEmpty() && !name.equals(".") && !name.equals("..")
                && name.length() <= 64 && name.indexOf('/') < 0 && name.indexOf('\\') < 0
                && isMobNameText(name);
    }

    private static boolean isMobNameText(String name) {
        for (int i = 0; i < name.length(); i++) {
            char value = name.charAt(i);
            if ((value >= 'a' && value <= 'z') || (value >= 'A' && value <= 'Z')
                    || (value >= '0' && value <= '9') || value == '_' || value == '-' || value == '.') {
                continue;
            }
            return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void invalidateEquipment(ModConfigEvent event){
        if(event.getConfig().getSpec()==SupremeServantConfigs.SPEC)
            cn.blockforge.generated.goetysupreme.entity.PlayerMobServant.invalidateEquipmentTables();
    }

    @SubscribeEvent
    public static void migrateLegacyMobNames(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() != SupremeServantConfigs.SPEC) {
            return;
        }
        List<? extends String> current = MOB_NAMES.get();
        if (!matchesDefaultMobNames(current, LEGACY_DEFAULT_MOB_NAMES)
                && !matchesDefaultMobNames(current, OLDER_DEFAULT_MOB_NAMES)
                && !matchesDefaultMobNames(current, PREVIOUS4_DEFAULT_MOB_NAMES)
                && !matchesDefaultMobNames(current, PREVIOUS3_DEFAULT_MOB_NAMES)
                && !matchesDefaultMobNames(current, PREVIOUS2_DEFAULT_MOB_NAMES)
                && !matchesDefaultMobNames(current, PREVIOUS_DEFAULT_MOB_NAMES)
                && !matchesDefaultMobNames(current, DEFAULTS_BEFORE_LYNETTE)
                && !matchesDefaultMobNames(current, DEFAULT_MOB_NAMES.subList(0, 32))) {
            return;
        }
        MOB_NAMES.set(DEFAULT_MOB_NAMES);
        event.getConfig().save();
    }

    private static boolean matchesDefaultMobNames(List<? extends String> current, List<String> defaults) {
        if (current == null || current.size() != defaults.size()) {
            return false;
        }
        for (int i = 0; i < current.size(); i++) {
            if (!defaults.get(i).equals(current.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isWeightedItemEntry(Object value) {
        return value instanceof String string && parseWeightedItem(string) != null;
    }

    public static WeightedItem parseWeightedItem(String value) {
        String entry = trim(value);
        if (entry.isEmpty()) {
            return null;
        }

        String itemId = entry;
        int weight = 1;
        int atSeparator = entry.lastIndexOf('@');
        int dashSeparator = entry.lastIndexOf('-');
        int separator = atSeparator > 0 ? atSeparator : -1;
        if (separator < 0 && dashSeparator > 0 && isPositiveInteger(entry.substring(dashSeparator + 1))) {
            separator = dashSeparator;
        }
        if (separator > 0 && separator < entry.length() - 1) {
            itemId = entry.substring(0, separator).trim();
            try {
                weight = Integer.parseInt(entry.substring(separator + 1).trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return weight > 0 && isResourceLocation(itemId) ? new WeightedItem(itemId, weight) : null;
    }

    private static boolean isPositiveInteger(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static List<? extends String> listOrEmpty(List<? extends String> values) {
        return values == null ? List.of() : values;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean isResourceLocation(String value) {
        if (value.isEmpty()) {
            return false;
        }
        int separator = value.indexOf(':');
        if (separator == 0 || separator != value.lastIndexOf(':')) {
            return false;
        }
        String namespace = separator < 0 ? "minecraft" : value.substring(0, separator);
        String path = separator < 0 ? value : value.substring(separator + 1);
        return !path.isEmpty() && ResourceLocation.isValidNamespace(namespace)
                && ResourceLocation.isValidPath(path);
    }

    public record WeightedItem(String itemId, int weight) {
    }

    public enum ModelType {
        DEFAULT,
        SLIM
    }

    public enum SkinLayerMode {

        AUTO,

        ON,

        OFF
    }
}
