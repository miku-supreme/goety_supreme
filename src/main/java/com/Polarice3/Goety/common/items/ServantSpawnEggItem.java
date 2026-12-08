package com.Polarice3.Goety.common.items;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;

public class ServantSpawnEggItem extends ForgeSpawnEggItem {
    public ServantSpawnEggItem(RegistryObject<? extends EntityType<? extends Mob>> type,
            int primaryColor, int secondaryColor, Item.Properties properties) {
        super(() -> type.get(), primaryColor, secondaryColor, properties);
    }
}
