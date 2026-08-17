package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public interface IFoodProviderTE {

    default boolean canConsume(@Nullable Set<ItemStack> foodItems, @Nullable Fluid[] foodFluids) {
        return canConsumeSolid(foodItems) || (foodFluids != null && foodFluids.length > 0 && canConsumeLiquid(100));
    }

    // Can this provider supply food from the given solid food items?
    boolean canConsumeSolid(@Nullable Set<ItemStack> foodItems);

    // Can this provider supply liquid (water)?
    boolean canConsumeLiquid(int amount);

    void consumeSolidOrLiquid(int liquidAmount, int itemAmount);

    void consumeSolid(int amount);

    void consumeLiquid(int amount);
}