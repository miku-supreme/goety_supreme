package com.Polarice3.Goety.api.magic;

import net.minecraft.network.chat.Component;

public enum SpellType {
    NONE,
    NECROMANCY,
    NETHER,
    ILL,
    FROST,
    GEOMANCY,
    WIND,
    STORM,
    ABYSS,
    WILD,
    VOID;

    public Component getName() {
        return Component.translatable("spell.goety." + name().toLowerCase(java.util.Locale.ROOT));
    }
}
