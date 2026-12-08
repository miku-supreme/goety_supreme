package com.Polarice3.Goety.common.ritual;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

public class ConvertRitual extends Ritual {
    public ConvertRitual(RitualRecipe recipe, boolean tame, boolean newEquip) {
        super(recipe);
    }

    @Override
    public boolean isValid(Level level, BlockPos pos, DarkAltarBlockEntity altar, Player player,
            ItemStack stack, List<Ingredient> remainingIngredients) {
        return true;
    }

    @Override
    public void finish(Level level, BlockPos pos, DarkAltarBlockEntity altar, Player player,
            ItemStack stack) {
    }

    public Entity createSummonedEntity(EntityType<?> type, Level level, BlockPos pos,
            DarkAltarBlockEntity altar, Player player) {
        throw new UnsupportedOperationException("compile-time stub");
    }

    public void initSummoned(LivingEntity entity, Level level, BlockPos pos,
            DarkAltarBlockEntity altar, Player player) {
    }
}
