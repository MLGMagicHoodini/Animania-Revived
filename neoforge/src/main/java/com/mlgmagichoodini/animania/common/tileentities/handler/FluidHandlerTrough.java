package com.mlgmagichoodini.animania.common.tileentities.handler;

import com.mlgmagichoodini.animania.AnimaniaNeoForge;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class FluidHandlerTrough extends FluidTank {

    public FluidHandlerTrough(int capacity) {
        super(capacity);
    }

    @Override
    public boolean isFluidValid(FluidStack fluid) {
        return fluid.getFluid() == Fluids.WATER
                || fluid.getFluid() == AnimaniaNeoForge.SLOP_STILL.get();
    }
}