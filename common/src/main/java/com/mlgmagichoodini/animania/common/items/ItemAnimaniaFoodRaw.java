package com.mlgmagichoodini.animania.common.items;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ItemAnimaniaFoodRaw extends ItemAnimaniaFood {

    public ItemAnimaniaFoodRaw(String name) {
        super(1, 1f, name, new MobEffectInstance(MobEffects.CONFUSION, 200, 3, false, false));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // Raw food intentionally shows no tooltip
    }
}