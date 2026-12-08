package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec;
import cn.blockforge.generated.goetysupreme.event.CorruptedFocusLaserEvents;
import cn.blockforge.generated.goetysupreme.entity.GreenSmithLaserBeam;
import cn.blockforge.generated.goetysupreme.renderer.GreenSmithLaserRenderer;

public final class CorruptedFocusLaserConfig {

    public static ForgeConfigSpec.BooleanValue ENABLED;

    public static void buildInto(ForgeConfigSpec.Builder builder) {
        builder.comment("Corrupted focus laser.")
                .push("corrupted_focus_laser");
        ENABLED = builder
                .define("enabled", false);
        builder.pop();
    }

    public static boolean enabled() {
        try {
            return ENABLED != null && Boolean.TRUE.equals(ENABLED.get());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private CorruptedFocusLaserConfig() {
    }
}
