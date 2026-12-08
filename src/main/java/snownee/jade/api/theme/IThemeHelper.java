package snownee.jade.api.theme;

import net.minecraft.network.chat.MutableComponent;

public interface IThemeHelper {
    static IThemeHelper get() {
        return null;
    }

    MutableComponent seconds(int ticks);
}
