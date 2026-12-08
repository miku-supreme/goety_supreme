package com.Polarice3.Goety.common.ritual;

import com.Polarice3.Goety.common.crafting.RitualRecipe;
import java.util.function.Function;

public class ModRitualFactory {
    public ModRitualFactory(Function<RitualRecipe, ? extends Ritual> constructor) {
    }

    public Ritual create(RitualRecipe recipe) {
        throw new UnsupportedOperationException("compile-time stub");
    }
}
