package com.mlgmagichoodini.animania.common.handler;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ItemHandler {

    public static Item animaniaManual;
    public static Item entityEggRandomAnimal;

    public static final List<Item> entityEggList = new ArrayList<>();
    public static final List<ItemStack> resourceTabItems = new ArrayList<>();

    public static void postRegister(Item manual, Item eggRandomAnimal) {
        animaniaManual = manual;
        entityEggRandomAnimal = eggRandomAnimal;
    }

    public static void addItemToTab(ItemStack stack) {
        resourceTabItems.add(stack);
    }
}