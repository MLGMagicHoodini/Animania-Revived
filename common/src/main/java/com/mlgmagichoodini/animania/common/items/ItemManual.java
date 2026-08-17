package com.mlgmagichoodini.animania.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemManual extends AnimaniaItem {

    public ItemManual() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            // TODO: open manual GUI once client/manual module is ported
            // if (!ManualResourceLoader.errored)
            //     openManualGui(stack);
            // else
            //     player.sendSystemMessage(Component.literal("Error while building the book! Please double-check your json files!").withStyle(ChatFormatting.RED));
        }

        return InteractionResultHolder.success(stack);
    }
}