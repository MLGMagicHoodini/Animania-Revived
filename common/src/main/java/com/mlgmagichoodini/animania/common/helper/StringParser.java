package com.mlgmagichoodini.animania.common.helper;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;


public class StringParser {

    @Nullable
    public static Block getBlock(String string) {
        string = stripNbt(string);
        string = stripMeta(string);

        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(string));
        if (block == null)
            new InvalidConfigException("Block Parsing Error. Invalid Name: " + string).printException();

        return block;
    }

    @Nullable
    public static BlockState getBlockState(String string) {
        Block block = getBlock(string);
        if (block == null) return null;
        return block.defaultBlockState();
    }

    @Nullable
    public static Item getItem(String string) {
        string = stripNbt(string);
        string = stripMeta(string);

        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(string));
    }

    public static ItemStack getItemStack(String string) {
        Item item = getItem(string);
        if (item == null) return ItemStack.EMPTY;

        ItemStack stack = new ItemStack(item, 1);
        CompoundTag tag = getTagCompound(string);
        if (tag != null)
            stack.applyComponents(
                    net.minecraft.core.component.DataComponentPatch.builder()
                            .set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                                    net.minecraft.world.item.component.CustomData.of(tag))
                            .build());

        return stack;
    }

    @Nullable
    public static CompoundTag getTagCompound(String string) {
        if (!string.contains("{")) {
            if (string.contains("}"))
                new InvalidConfigException("Missing { at: " + string).printException();
            return null;
        }

        if (!string.contains("}")) {
            new InvalidConfigException("Missing } at: " + string).printException();
            return null;
        }

        String nbt = string.substring(string.indexOf("{"));
        try {
            return TagParser.parseTag(nbt);
        } catch (Exception e) {
            new InvalidConfigException("Error while parsing NBT: " + e.getMessage()).printException();
            return null;
        }
    }

    // Strip NBT portion from string
    private static String stripNbt(String string) {
        CompoundTag tag = getTagCompound(string);
        if (tag != null)
            string = string.substring(0, string.indexOf("{"));
        return string;
    }

    // Strip meta (#number) from string — kept for backwards compat with config strings
    // but meta itself is ignored since 1.13+
    private static String stripMeta(String string) {
        if (string.contains("#"))
            string = string.substring(0, string.indexOf("#"));
        return string;
    }
}