package com.mlgmagichoodini.animania.common.tileentities;

import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderTE;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import com.mlgmagichoodini.animania.common.tileentities.handler.FluidHandlerTrough;
import com.mlgmagichoodini.animania.common.tileentities.handler.ItemHandlerTrough;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class TileEntityTrough extends BlockEntity implements IFoodProviderTE {

    public ItemHandlerTrough itemHandler;
    public FluidHandlerTrough fluidHandler;

    private TroughContent troughType = TroughContent.EMPTY;
    private int troughRotation;

    private int oldItemCount = 0;
    private int oldFluidCount = 0;

    public TileEntityTrough(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TROUGH.get(), pos, state);
        this.itemHandler = new ItemHandlerTrough();
        this.fluidHandler = new FluidHandlerTrough(1000);
    }

    public void tick() {
        if (level == null || level.isClientSide()) return;

        ItemStack stack = this.itemHandler.getStackInSlot(0);
        FluidStack fluid = this.fluidHandler.getFluid();

        if (!stack.isEmpty()) {
            int count = stack.getCount();
            if (count != oldItemCount) {
                setChanged();
                oldItemCount = count;
            }
            if (count == 0 && fluid.isEmpty() && this.troughType != TroughContent.EMPTY)
                setTroughType(TroughContent.EMPTY);
            else if (count >= 1 && this.troughType != TroughContent.FOOD)
                setTroughType(TroughContent.FOOD);
        } else if (!fluid.isEmpty()) {
            if (this.troughType != TroughContent.LIQUID)
                setTroughType(TroughContent.LIQUID);
            if (fluid.getAmount() != oldFluidCount) {
                setChanged();
                oldFluidCount = fluid.getAmount();
            }
        } else if (this.troughType != TroughContent.EMPTY) {
            setTroughType(TroughContent.EMPTY);
        }
    }

    public void setTroughType(TroughContent type) {
        this.troughType = type;
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public TroughContent getTroughContent() { return this.troughType; }
    public int getTroughRotation()          { return this.troughRotation; }

    public void setTroughFacing(net.minecraft.core.Direction facing) {
        this.troughRotation = switch (facing) {
            case SOUTH -> 0;
            case NORTH -> 1;
            case EAST  -> 2;
            case WEST  -> 3;
            default    -> 0;
        };
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        loadAdditional(pkt.getTag() != null ? pkt.getTag() : new CompoundTag(), registries);
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.itemHandler.serializeNBT(registries));
        tag.put("fluid", this.fluidHandler.writeToNBT(registries, new CompoundTag()));
        tag.putByte("Rot", (byte) (this.troughRotation & 255));
        tag.putString("TroughType", this.troughType.name());
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.troughRotation = tag.getByte("Rot");
        if (tag.contains("TroughType"))
            this.troughType = TroughContent.valueOf(tag.getString("TroughType"));
        this.itemHandler = new ItemHandlerTrough();
        this.fluidHandler = new FluidHandlerTrough(1000);
        this.itemHandler.deserializeNBT(registries, tag.getCompound("items"));
        this.fluidHandler.readFromNBT(registries, tag.getCompound("fluid"));
    }

    @Override
    public void setChanged() {
        super.setChanged();
        AnimaniaHelper.sendTileEntityUpdate(this);
    }

    // --- IFoodProviderTE ---

    @Override
    public boolean canConsumeSolid(@Nullable Set<ItemStack> foodItems) {
        if (foodItems == null) return false;
        return AnimaniaHelper.containsItemStack(foodItems, this.itemHandler.getStackInSlot(0));
    }

    @Override
    public boolean canConsumeLiquid(int amount) {
        FluidStack contained = this.fluidHandler.getFluid();
        return !contained.isEmpty() && contained.getAmount() >= amount;
    }

    @Override
    public void consumeSolidOrLiquid(int liquidAmount, int itemAmount) {
        if (!this.itemHandler.getStackInSlot(0).isEmpty()) {
            consumeSolid(itemAmount);
        } else if (!this.fluidHandler.getFluid().isEmpty()) {
            consumeLiquid(liquidAmount);
        }
    }

    @Override
    public void consumeSolid(int amount) {
        this.itemHandler.getStackInSlot(0).shrink(amount);
    }

    @Override
    public void consumeLiquid(int amount) {
        this.fluidHandler.drain(amount, IFluidHandler.FluidAction.EXECUTE);
    }

    public enum TroughContent {
        EMPTY, LIQUID, FOOD
    }
}