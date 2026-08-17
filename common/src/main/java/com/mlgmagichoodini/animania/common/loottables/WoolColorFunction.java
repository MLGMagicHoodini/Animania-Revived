package com.mlgmagichoodini.animania.common.loottables;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class WoolColorFunction extends LootItemConditionalFunction {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "wool_color");

    public static final MapCodec<WoolColorFunction> CODEC = RecordCodecBuilder.<WoolColorFunction>mapCodec(inst ->
            commonFields(inst).apply(inst, WoolColorFunction::new));

    public WoolColorFunction(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Override
    public LootItemFunctionType<WoolColorFunction> getType() {
        return ModLootFunctions.WOOL_COLOR.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);

        if (entity instanceof Sheep sheep && !sheep.isSheared()) {
            DyeColor color = sheep.getColor();
            net.minecraft.world.level.block.Block woolBlock = switch (color) {
                case WHITE      -> net.minecraft.world.level.block.Blocks.WHITE_WOOL;
                case ORANGE     -> net.minecraft.world.level.block.Blocks.ORANGE_WOOL;
                case MAGENTA    -> net.minecraft.world.level.block.Blocks.MAGENTA_WOOL;
                case LIGHT_BLUE -> net.minecraft.world.level.block.Blocks.LIGHT_BLUE_WOOL;
                case YELLOW     -> net.minecraft.world.level.block.Blocks.YELLOW_WOOL;
                case LIME       -> net.minecraft.world.level.block.Blocks.LIME_WOOL;
                case PINK       -> net.minecraft.world.level.block.Blocks.PINK_WOOL;
                case GRAY       -> net.minecraft.world.level.block.Blocks.GRAY_WOOL;
                case LIGHT_GRAY -> net.minecraft.world.level.block.Blocks.LIGHT_GRAY_WOOL;
                case CYAN       -> net.minecraft.world.level.block.Blocks.CYAN_WOOL;
                case PURPLE     -> net.minecraft.world.level.block.Blocks.PURPLE_WOOL;
                case BLUE       -> net.minecraft.world.level.block.Blocks.BLUE_WOOL;
                case BROWN      -> net.minecraft.world.level.block.Blocks.BROWN_WOOL;
                case GREEN      -> net.minecraft.world.level.block.Blocks.GREEN_WOOL;
                case RED        -> net.minecraft.world.level.block.Blocks.RED_WOOL;
                case BLACK      -> net.minecraft.world.level.block.Blocks.BLACK_WOOL;
            };
            return new ItemStack(woolBlock, 1);
        }

        return ItemStack.EMPTY;
    }
}