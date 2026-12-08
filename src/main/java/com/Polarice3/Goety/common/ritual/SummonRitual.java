package com.Polarice3.Goety.common.ritual;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SummonRitual extends Ritual {
    public SummonRitual(RitualRecipe recipe, boolean tame, boolean noVariant) {
        super(recipe);
    }

    public void initSummoned(LivingEntity entity, Level level, BlockPos pos,
            DarkAltarBlockEntity altar, Player player) {
    }
}
