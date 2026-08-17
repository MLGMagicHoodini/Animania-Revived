package com.mlgmagichoodini.animania.network;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public final class ModPackets {
    private ModPackets() {}

    private static final ResourceLocation MANUAL_RL =
            ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "animania_manual");

    // Called client-side (S2C)
    public static void handleTileEntitySync(TileEntitySyncPayload payload, Level level) {
        if (level == null) return;
        CompoundTag tag = payload.tag();
        if (tag == null) return;

        BlockPos pos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
        CompoundTag tileData = tag.getCompound("data");

        var be = level.getBlockEntity(pos);
        if (be != null) {
            be.loadWithComponents(tileData, level.registryAccess());
        }
    }

    // Called server-side (C2S)
    public static void handleCloseManual(CloseManualPayload payload, ServerPlayer player) {
        Item manual = BuiltInRegistries.ITEM.get(MANUAL_RL);

        ItemStack main = player.getMainHandItem();
        ItemStack off  = player.getOffhandItem();

        ItemStack stack = ItemStack.EMPTY;
        if (main.getItem() == manual) {
            stack = main;
        } else if (off.getItem() == manual) {
            stack = off;
        }

        if (stack.isEmpty()) return;

        CompoundTag tag = stack.get(DataComponents.CUSTOM_DATA) != null
                ? stack.get(DataComponents.CUSTOM_DATA).copyTag()
                : new CompoundTag();

        tag.putString("currentTopic", payload.currentTopic());
        tag.putString("lastTopic", payload.lastTopic());

        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}