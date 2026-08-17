package com.mlgmagichoodini.animania.common.blocks;

import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import com.mlgmagichoodini.animania.common.tileentities.TileEntityTrough;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

public class BlockTrough extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    // Trough is 1 block wide × 2 blocks long; VoxelShapes per facing
    protected static final VoxelShape SHAPE_NS = box(0.0D, 0.0D, 4.0D, 16.0D, 8.0D, 12.0D);
    protected static final VoxelShape SHAPE_EW = box(4.0D, 0.0D, 0.0D, 12.0D, 8.0D, 16.0D);

    public BlockTrough() {
        super(Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(2.0F)
                .noOcclusion()
                .randomTicks()
        );
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    // --- Shape ---

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return (facing == Direction.NORTH || facing == Direction.SOUTH) ? SHAPE_NS : SHAPE_EW;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // --- Placement: facing from placer + invisiblock ---

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (placer == null) return;

        Direction facing = placer.getDirection();
        BlockPos invisiPos = getInvisiblockPos(pos, facing);

        if (level.getBlockState(invisiPos).canBeReplaced()) {
            level.setBlock(invisiPos, ModBlocks.BLOCK_INVISIBLOCK.get().defaultBlockState(), 3);
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntityTrough te) {
            te.setTroughFacing(facing);
        }
    }

    // --- Block Entity ---

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityTrough(pos, state);
    }

    @Override
    public MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(props -> new BlockTrough());
    }

    // --- Rain filling ---

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
        float temp = level.getBiome(pos).value().getBaseTemperature();
        if (temp >= 0.15F && level.isRaining() && level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) == pos.getY() + 1) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileEntityTrough te) {
                FluidStack contained = te.fluidHandler.getFluid();
                boolean empty = contained.isEmpty();
                boolean isWaterAndNotFull = !empty && contained.getFluid() == Fluids.WATER && contained.getAmount() < 1000;
                boolean slotEmpty = te.itemHandler.getStackInSlot(0).isEmpty();

                if (slotEmpty && (empty || isWaterAndNotFull)) {
                    te.fluidHandler.fill(new FluidStack(Fluids.WATER, 100), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    te.setChanged();
                }
            }
        }
    }

    // --- Entity collision (item pickup into trough) ---

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
        if (level.isClientSide() || !(entity instanceof ItemEntity itemEntity)) return;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TileEntityTrough te)) return;

        ItemStack stack = itemEntity.getItem();
        FluidStack fluid = te.fluidHandler.getFluid();
        ItemStack slotStack = te.itemHandler.getStackInSlot(0);

        // Solid food
        if (!stack.isEmpty() && (stack.is(Items.WHEAT) || isModdedFoodItem(stack))) {
            boolean canInsert = (slotStack.isEmpty() && fluid.isEmpty())
                    || (!slotStack.isEmpty() && slotStack.getCount() < 3);
            if (canInsert) {
                ItemStack toInsert = stack.copy();
                toInsert.setCount(1);
                ItemStack remaining = te.itemHandler.insertItem(0, toInsert, false);
                if (remaining.isEmpty()) stack.shrink(1);
                updateComparators(level, pos, state);
            }
        }
        // Water bucket
        else if (!stack.isEmpty() && slotStack.isEmpty() && fluid.isEmpty()) {
            tryFillFromItem(level, pos, te, itemEntity, stack, Fluids.WATER, SoundEvents.BUCKET_EMPTY);
        }
        // Slop bucket
        else if (!stack.isEmpty() && slotStack.isEmpty() && fluid.isEmpty()) {
            // TODO: replace Fluids.WATER with ModFluids.SLOP once fluid registration is done
        }
    }

    // --- Player interaction ---

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TileEntityTrough te)) return InteractionResult.PASS;

        ItemStack slotStack = te.itemHandler.getStackInSlot(0);
        FluidStack fluid = te.fluidHandler.getFluid();

        // Extract solid food
        if (!slotStack.isEmpty()) {
            ItemStack extract = te.itemHandler.extractItem(0, 1, false);
            player.getInventory().add(extract);
            updateComparators(level, pos, state);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack heldItem, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TileEntityTrough te)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        ItemStack slotStack = te.itemHandler.getStackInSlot(0);
        FluidStack fluid = te.fluidHandler.getFluid();

        // Solid food
        if (!heldItem.isEmpty() && (heldItem.is(Items.WHEAT) || isModdedFoodItem(heldItem))) {
            boolean canInsert = (slotStack.isEmpty() && fluid.isEmpty())
                    || (!slotStack.isEmpty() && slotStack.getCount() < 3);
            if (canInsert) {
                ItemStack toInsert = heldItem.copy();
                toInsert.setCount(1);
                ItemStack remaining = te.itemHandler.insertItem(0, toInsert, false);
                if (!player.isCreative() && remaining.isEmpty()) heldItem.shrink(1);
                updateComparators(level, pos, state);
                return ItemInteractionResult.CONSUME;
            }
        }
        // Water bucket → fill
        else if (slotStack.isEmpty() && (fluid.isEmpty() || (fluid.getFluid() == Fluids.WATER && fluid.getAmount() < 1000))) {
            if (tryFillTrough(level, pos, te, player, hand, heldItem, Fluids.WATER, SoundEvents.BUCKET_EMPTY)) {
                updateComparators(level, pos, state);
                return ItemInteractionResult.CONSUME;
            }
        }
        // Empty bucket → drain
        else if (!fluid.isEmpty() && fluid.getAmount() >= 1000) {
            if (tryDrainTrough(level, pos, te, player, hand, heldItem)) {
                updateComparators(level, pos, state);
                return ItemInteractionResult.CONSUME;
            }
        }

        // TODO: slop fluid interactions once ModFluids.SLOP is registered

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    // --- Fluid helpers ---

    private boolean tryFillTrough(Level level, BlockPos pos, TileEntityTrough te,
                                  Player player, InteractionHand hand, ItemStack heldItem,
                                  net.minecraft.world.level.material.Fluid fluid, net.minecraft.sounds.SoundEvent sound) {
        IFluidHandlerItem handler = FluidUtil.getFluidHandler(heldItem).orElse(null);
        if (handler == null) return false;
        FluidStack contained = handler.getFluidInTank(0);
        if (contained.isEmpty() || contained.getFluid() != fluid) return false;

        te.fluidHandler.fill(new FluidStack(fluid, 1000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.6F, 0.8F);
        te.setChanged();

        if (!player.isCreative()) {
            handler.drain(1000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
            player.setItemInHand(hand, handler.getContainer());
        }
        return true;
    }

    private boolean tryDrainTrough(Level level, BlockPos pos, TileEntityTrough te,
                                   Player player, InteractionHand hand, ItemStack heldItem) {
        IFluidHandlerItem handler = FluidUtil.getFluidHandler(heldItem).orElse(null);
        if (handler == null) return false;

        FluidStack toDrain = te.fluidHandler.drain(1000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE);
        if (toDrain.isEmpty()) return false;

        if (!player.isCreative()) {
            te.fluidHandler.drain(1000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
            handler.fill(toDrain, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
            player.setItemInHand(hand, handler.getContainer());
        }
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.6F, 0.8F);
        te.setChanged();
        return true;
    }

    private void tryFillFromItem(Level level, BlockPos pos, TileEntityTrough te,
                                 ItemEntity itemEntity, ItemStack stack,
                                 net.minecraft.world.level.material.Fluid fluid,
                                 net.minecraft.sounds.SoundEvent sound) {
        IFluidHandlerItem handler = FluidUtil.getFluidHandler(stack).orElse(null);
        if (handler == null) return;
        FluidStack contained = handler.getFluidInTank(0);
        if (contained.isEmpty() || contained.getFluid() != fluid) return;

        te.fluidHandler.fill(new FluidStack(fluid, 1000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.6F, 0.8F);
        handler.drain(1000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        itemEntity.setItem(handler.getContainer());
        te.setChanged();
        updateComparators(level, pos, level.getBlockState(pos));
    }

    // --- Break: remove invisiblock, drop inventory ---

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockPos invisiPos = getInvisiblockPos(pos, state.getValue(FACING));
            if (level.getBlockState(invisiPos).is(ModBlocks.BLOCK_INVISIBLOCK.get())) {
                level.removeBlock(invisiPos, false);
            }

            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileEntityTrough te) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), te.itemHandler.getStackInSlot(0));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    // --- Comparator ---

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TileEntityTrough te)) return 0;

        ItemStack slotStack = te.itemHandler.getStackInSlot(0);
        if (!slotStack.isEmpty()) {
            return ItemHandlerHelper.calcRedstoneFromInventory(te.itemHandler);
        }

        FluidStack fluid = te.fluidHandler.getFluid();
        if (!fluid.isEmpty()) {
            return fluid.getAmount() / 66;
        }

        return 0;
    }

    private void updateComparators(Level level, BlockPos pos, BlockState state) {
        level.updateNeighbourForOutputSignal(pos, this);
        BlockPos invisiPos = getInvisiblockPos(pos, state.getValue(FACING));
        level.updateNeighbourForOutputSignal(invisiPos, ModBlocks.BLOCK_INVISIBLOCK.get());
    }

    // --- Rotation / Mirror ---

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    // --- Food check ---

    public static boolean isModdedFoodItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String[] foods = AnimaniaConfigDefaults.getTroughFood();
        ItemStack[] items = AnimaniaHelper.getItemStackArray(foods);
        for (ItemStack food : items) {
            if (ItemStack.isSameItem(food, stack)) return true;
        }
        return false;
    }

    // --- Invisiblock position helper ---

    public static BlockPos getInvisiblockPos(BlockPos pos, Direction facing) {
        // The invisiblock occupies the second half of the trough, perpendicular to facing
        return switch (facing) {
            case SOUTH -> pos.east();
            case NORTH -> pos.west();
            case EAST  -> pos.south();
            case WEST  -> pos.north();
            default    -> pos.east();
        };
    }
}