package com.mlgmagichoodini.animania.common.items;

import com.mlgmagichoodini.animania.Constants;
import com.mlgmagichoodini.animania.api.data.EntityGender;
import com.mlgmagichoodini.animania.common.blocks.ModBlocks;
import com.mlgmagichoodini.animania.common.entities.RandomAnimalType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(BuiltInRegistries.ITEM, Constants.MOD_ID);

    // --- Manual ---
    public static final DeferredHolder<Item, ItemManual> ANIMANIA_MANUAL =
            ITEMS.register("animania_manual", ItemManual::new);

    // --- Random animal egg ---
    public static final DeferredHolder<Item, ItemEntityEgg> EGG_RANDOM_ANIMAL =
            ITEMS.register("egg_random_animal", () ->
                    new ItemEntityEgg("random", new RandomAnimalType(), EntityGender.RANDOM));

    // --- Block items ---
    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_MUD =
            ITEMS.register("block_mud", () ->
                    new BlockItem(ModBlocks.BLOCK_MUD.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_TROUGH =
            ITEMS.register("block_trough", () ->
                    new BlockItem(ModBlocks.BLOCK_TROUGH.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_NEST =
            ITEMS.register("block_nest", () ->
                    new BlockItem(ModBlocks.BLOCK_NEST.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_STRAW =
            ITEMS.register("block_straw", () ->
                    new BlockItem(ModBlocks.BLOCK_STRAW.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_SALT_LICK =
            ITEMS.register("block_salt_lick", () ->
                    new BlockItem(ModBlocks.BLOCK_SALT_LICK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_SEEDS_WHEAT =
            ITEMS.register("block_seeds_wheat", () ->
                    new BlockItem(ModBlocks.BLOCK_SEEDS_WHEAT.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_SEEDS_PUMPKIN =
            ITEMS.register("block_seeds_pumpkin", () ->
                    new BlockItem(ModBlocks.BLOCK_SEEDS_PUMPKIN.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_SEEDS_MELON =
            ITEMS.register("block_seeds_melon", () ->
                    new BlockItem(ModBlocks.BLOCK_SEEDS_MELON.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> ITEM_BLOCK_SEEDS_BEETROOT =
            ITEMS.register("block_seeds_beetroot", () ->
                    new BlockItem(ModBlocks.BLOCK_SEEDS_BEETROOT.get(), new Item.Properties()));

    // --- Egg items (populated by addons — stubs for NestContent.resolveItems()) ---
    // These will be registered by the farm/extra addon modules and referenced here.
    // Declared as late-init holders; filled when addon DeferredRegisters fire.
    public static DeferredHolder<Item, Item> BROWN_EGG;
    public static DeferredHolder<Item, Item> PEACOCK_EGG_WHITE;
    public static DeferredHolder<Item, Item> PEACOCK_EGG_BLUE;

    // --- Slop bucket (registered in AnimaniaNeoForge alongside the fluid) ---
    // Referenced via AnimaniaNeoForge.SLOP_BUCKET directly.
}