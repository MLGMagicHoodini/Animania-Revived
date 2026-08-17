package com.mlgmagichoodini.animania.common.items;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.data.EntityGender;
import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemEntityEggAnimated extends ItemEntityEgg {

    public ItemEntityEggAnimated(String atype, AnimaniaType animal, EntityGender gender) {
        super(atype, animal, gender);
    }

    public static Entity getEntity(Level level, ItemStack stack) {
        if (!(stack.getItem() instanceof ItemEntityEggAnimated egg)) return null;

        String entityName = egg.getEggName().replace("entity_egg_", "");
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, entityName);

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(id);
        if (entityType == null) return null;

        return entityType.create(level);
    }
}