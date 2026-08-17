package com.mlgmagichoodini.animania.common.tileentities;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ItemHandlerNest extends ItemStackHandler {

    private final TileEntityNest te;

    public ItemHandlerNest(TileEntityNest nest) {
        super(1);
        this.te = nest;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 3;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        // Insertion is handled manually by TileEntityNest.insertItem()
        // to enforce bird-type awareness and stack limits.
        // Returning the full stack blocks automation from bypassing that logic.
        return stack;
    }

    @Override
    protected void onContentsChanged(int slot) {
        te.setChanged();
        super.onContentsChanged(slot);
    }
}