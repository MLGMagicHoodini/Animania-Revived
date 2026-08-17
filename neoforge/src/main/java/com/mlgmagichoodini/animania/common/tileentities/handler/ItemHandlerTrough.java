package com.mlgmagichoodini.animania.common.tileentities.handler;

import com.mlgmagichoodini.animania.common.blocks.BlockTrough;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ItemHandlerTrough extends ItemStackHandler {

    public ItemHandlerTrough() {
        super(1);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 3;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!stack.isEmpty() && (stack.is(Items.WHEAT) || BlockTrough.isModdedFoodItem(stack))) {
            return super.insertItem(slot, stack, simulate);
        }
        return stack;
    }
}