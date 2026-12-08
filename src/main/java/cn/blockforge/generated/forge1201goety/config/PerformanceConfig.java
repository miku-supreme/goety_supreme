package cn.blockforge.generated.goetysupreme.config;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class PerformanceConfig {

    public static ForgeConfigSpec.BooleanValue CLASS_WARMUP_ENABLED;

    public static ForgeConfigSpec.BooleanValue CLASS_WARMUP_GOETY_FAMILY;

    public static ForgeConfigSpec.ConfigValue<List<? extends String>> CLASS_WARMUP_MODS;

    public static ForgeConfigSpec.BooleanValue SKULL_CLOUD_SMOKE_NO_COLLISION;

    /** 湮灭凋灵击杀目标时是否在主人聊天栏播报。默认开启。 */
    public static ForgeConfigSpec.BooleanValue WITHER_ANNIHILATION_KILL_MESSAGE;

    /** 黑大帅「后撤步」射出的凋灵之首是否破坏方块。默认关闭。 */
    public static ForgeConfigSpec.BooleanValue WARLORD_SKULL_DESTROYS_BLOCKS;

    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Client performance options.").push("performance");

        CLASS_WARMUP_ENABLED = builder
                .define("class_warmup_enabled", true);

        CLASS_WARMUP_GOETY_FAMILY = builder
                .define("class_warmup_goety_family", true);

        CLASS_WARMUP_MODS = builder
                .defineListAllowEmpty("class_warmup_mods",
                        List.of("goety", "goety_supreme", "jerotes", "jerotesvillage",
                                "mutantmonsters", "mutantmore", "cataclysm", "citadel"),
                        entry -> entry instanceof String name && !name.isBlank());

        SKULL_CLOUD_SMOKE_NO_COLLISION = builder
                .define("skull_cloud_smoke_no_collision", true);

        WITHER_ANNIHILATION_KILL_MESSAGE = builder
                .comment("Send a chat message to the owner when the Annihilation Wither kills a mob.")
                .define("wither_annihilation_kill_message", true);

        WARLORD_SKULL_DESTROYS_BLOCKS = builder
                .comment("Let the Warlord's Wither Skulls destroy blocks on impact.")
                .define("warlord_skull_destroys_blocks", false);

        builder.pop();
        SPEC = builder.build();
    }

    private PerformanceConfig() {
    }
}
