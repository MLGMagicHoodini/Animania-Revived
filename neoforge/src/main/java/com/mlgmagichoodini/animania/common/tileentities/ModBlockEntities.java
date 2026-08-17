package com.mlgmagichoodini.animania.common.tileentities;

import com.mlgmagichoodini.animania.Constants;
import com.mlgmagichoodini.animania.common.blocks.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTrough>> TROUGH =
            BLOCK_ENTITIES.register("trough", () ->
                    BlockEntityType.Builder.of(TileEntityTrough::new,
                                    ModBlocks.BLOCK_TROUGH.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityNest>> NEST =
            BLOCK_ENTITIES.register("nest", () ->
                    BlockEntityType.Builder.of(TileEntityNest::new,
                                    ModBlocks.BLOCK_NEST.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySaltLick>> SALT_LICK =
            BLOCK_ENTITIES.register("salt_lick", () ->
                    BlockEntityType.Builder.of(TileEntitySaltLick::new,
                                    ModBlocks.BLOCK_SALT_LICK.get())
                            .build(null));

    // TODO: WATER_BOTTLE — re-add once BlockWaterBottle is ported to ModBlocks
    // public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityWaterBottle>> WATER_BOTTLE =
    //         BLOCK_ENTITIES.register("water_bottle", () ->
    //                 BlockEntityType.Builder.of(TileEntityWaterBottle::new,
    //                                 ModBlocks.BLOCK_WATER_BOTTLE.get())
    //                         .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityInvisiblock>> INVISIBLOCK =
            BLOCK_ENTITIES.register("invisiblock", () ->
                    BlockEntityType.Builder.of(TileEntityInvisiblock::new,
                                    ModBlocks.BLOCK_INVISIBLOCK.get())
                            .build(null));
}