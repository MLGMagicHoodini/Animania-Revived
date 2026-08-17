package com.mlgmagichoodini.animania.common.loottables;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

import java.util.List;

public class AddMoreFunction extends LootItemConditionalFunction {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "add_more");

    private final NumberProvider count;

    public static final MapCodec<AddMoreFunction> CODEC = RecordCodecBuilder.mapCodec(inst ->
            commonFields(inst).and(
                    NumberProviders.CODEC.fieldOf("count").forGetter(f -> f.count)
            ).apply(inst, AddMoreFunction::new));

    public AddMoreFunction(List<LootItemCondition> conditions, NumberProvider count) {
        super(conditions);
        this.count = count;
    }

    @Override
    public LootItemFunctionType<AddMoreFunction> getType() {
        return ModLootFunctions.ADD_MORE.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        int amount = this.count.getInt(context);
        stack.grow(amount);
        return stack;
    }
}