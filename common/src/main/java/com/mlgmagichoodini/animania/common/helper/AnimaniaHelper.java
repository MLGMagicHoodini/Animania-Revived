package com.mlgmagichoodini.animania.common.helper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;

public class AnimaniaHelper {

    public static final org.slf4j.Logger LOGGER =
            org.slf4j.LoggerFactory.getLogger("animania_revived");

    public static ItemStack[] getItemStackArray(String[] ids) {
        java.util.List<ItemStack> stacks = new java.util.ArrayList<>();
        for (String id : ids) {
            net.minecraft.world.item.Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            if (item != net.minecraft.world.item.Items.AIR)
                stacks.add(new ItemStack(item));
        }
        return stacks.toArray(new ItemStack[0]);
    }

    private static final Random RANDOM = new Random();

    // ==================================================
    // Item Helpers
    // ==================================================

    public static void addItem(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack))
            player.drop(stack, false);
    }

    public static boolean containsItemStack(Iterable<ItemStack> stacks, ItemStack toSearch) {
        for (ItemStack s : stacks) {
            if (ItemStack.isSameItem(s, toSearch))
                return true;
        }
        return false;
    }

    public static ItemStack addTooltipToStack(ItemStack stack, String tooltip) {
        stack = stack.copy();
        var lore = new ItemLore(
                List.of(Component.literal(tooltip).withStyle(ChatFormatting.GRAY)),
                List.of(Component.literal(tooltip).withStyle(ChatFormatting.GRAY))
        );
        stack.set(DataComponents.LORE, lore);
        return stack;
    }

    public static boolean isWaterContainer(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) return true;
        if (stack.is(Items.POTION)) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return contents != null && contents.is(Potions.WATER);
        }
        return false;
    }

    public static ItemStack emptyContainer(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) return new ItemStack(Items.BUCKET);
        if (stack.is(Items.POTION))       return new ItemStack(Items.GLASS_BOTTLE);
        return ItemStack.EMPTY;
    }

    // ==================================================
    // Entity Helpers
    // ==================================================

    // Centered on an Entity
    public static <T extends LivingEntity> List<T> getEntitiesInRange(
            Class<T> filterEntity, double range, Level level, Entity theEntity) {
        List<T> list = level.getEntitiesOfClass(filterEntity, new AABB(
                theEntity.getX() - range, theEntity.getY() - range, theEntity.getZ() - range,
                theEntity.getX() + range, theEntity.getY() + range, theEntity.getZ() + range));
        list.removeIf(e -> e == theEntity);
        return list;
    }

    public static <T extends LivingEntity> List<T> getEntitiesInRangeWithPredicate(
            Class<T> filterEntity, double range, Level level, Entity theEntity, Predicate<T> predicate) {
        List<T> list = getEntitiesInRange(filterEntity, range, level, theEntity);
        list.removeIf(predicate.negate());
        return list;
    }

    // Centered on a BlockPos
    @SuppressWarnings("unchecked")
    public static <T extends LivingEntity> List<T> getEntitiesInRange(
            Class<? extends T> filterEntity, double range, Level level, BlockPos pos) {
        return level.getEntitiesOfClass((Class<T>) filterEntity, new AABB(
                pos.getX() - range, pos.getY() - range, pos.getZ() - range,
                pos.getX() + range, pos.getY() + range, pos.getZ() + range));
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> List<T> getEntitiesInRangeGeneric(
            Class<? extends T> filterEntity, double range, Level level, Entity theEntity) {
        return level.getEntitiesOfClass((Class<T>) filterEntity, new AABB(
                theEntity.getX() - range, theEntity.getY() - range, theEntity.getZ() - range,
                theEntity.getX() + range, theEntity.getY() + range, theEntity.getZ() + range));
    }

    // ==================================================
    // Entity Spawning
    // ==================================================

    public static boolean spawnEntity(Level level, Entity entity) {
        if (!level.isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) level;
            while (serverLevel.getEntity(entity.getUUID()) != null) {
                entity.setUUID(UUID.randomUUID());
            }
        }
        return level.addFreshEntity(entity);
    }

    // ==================================================
    // Network / TileEntity Sync
    // ==================================================

    public static void sendTileEntityUpdate(BlockEntity tile) {
        if (tile == null || tile.getLevel() == null || tile.getLevel().isClientSide()) return;
        Level level = tile.getLevel();
        BlockPos pos = tile.getBlockPos();
        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
    }

    // ==================================================
    // Resource Location Helpers
    // ==================================================

    public static ResourceLocation[] getResourceLocations(String... strings) {
        ResourceLocation[] res = new ResourceLocation[strings.length];
        for (int i = 0; i < strings.length; i++) {
            res[i] = ResourceLocation.parse(strings[i]);
        }
        return res;
    }
}