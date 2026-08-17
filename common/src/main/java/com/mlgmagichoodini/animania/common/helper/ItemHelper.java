package com.mlgmagichoodini.animania.common.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class ItemHelper {

    // Item overloads
    public static void spawnItem(Level level, BlockPos pos, Item item, int count) {
        spawnItem(level, pos, new ItemStack(item, count));
    }

    public static void spawnItem(Level level, BlockPos pos, Item item) {
        spawnItem(level, pos, new ItemStack(item));
    }

    // Block overloads
    public static void spawnItem(Level level, BlockPos pos, Block block, int count) {
        spawnItem(level, pos, new ItemStack(block, count));
    }

    public static void spawnItem(Level level, BlockPos pos, Block block) {
        spawnItem(level, pos, new ItemStack(block));
    }

    // Core spawn method
    public static void spawnItem(Level level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, stack);
        AnimaniaHelper.spawnEntity(level, item);
    }

    public static int getSlotForItem(Item item, Player player) {
        // Main inventory (slots 0-35)
        List<ItemStack> main = player.getInventory().items;
        for (int i = 0; i < main.size(); i++) {
            if (!main.get(i).isEmpty() && main.get(i).getItem() == item)
                return i;
        }

        // Armor slots (slots 36-39)
        List<ItemStack> armor = player.getInventory().armor;
        for (int i = 0; i < armor.size(); i++) {
            if (!armor.get(i).isEmpty() && armor.get(i).getItem() == item)
                return 36 + i;
        }

        // Offhand (slot 40)
        List<ItemStack> offhand = player.getInventory().offhand;
        for (int i = 0; i < offhand.size(); i++) {
            if (!offhand.get(i).isEmpty() && offhand.get(i).getItem() == item)
                return 40;
        }

        return -1;
    }
}