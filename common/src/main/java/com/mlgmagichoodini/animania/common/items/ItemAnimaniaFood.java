package com.mlgmagichoodini.animania.common.items;

import com.mlgmagichoodini.animania.common.helper.RomanNumberHelper;
import com.mlgmagichoodini.animania.common.helper.TimeHelper;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ItemAnimaniaFood extends Item {

    private final MobEffectInstance[] effects;
    private final String name;

    public ItemAnimaniaFood(int amount, float saturation, String name, MobEffectInstance... effects) {
        super(buildProperties(amount, saturation, effects));
        this.name = name;
        this.effects = effects;
    }

    private static Properties buildProperties(int amount, float saturation, MobEffectInstance[] effects) {
        FoodProperties.Builder food = new FoodProperties.Builder()
                .nutrition(amount)
                .saturationModifier(saturation)
                .alwaysEdible(); // matches AnimaniaConfig.gameRules.eatFoodAnytime default of true

        return new Properties().food(food.build());
    }

    public String getFoodName() {
        return this.name;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide()
                && AnimaniaConfigDefaults.isFoodsGiveBonusEffects()
                && this.effects != null
                && entity instanceof Player player) {
            for (MobEffectInstance effect : this.effects) {
                player.addEffect(new MobEffectInstance(
                        effect.getEffect(),
                        effect.getDuration(),
                        effect.getAmplifier(),
                        effect.isAmbient(),
                        false));
            }
        }

        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (AnimaniaConfigDefaults.isFoodsGiveBonusEffects() && this.effects != null) {
            for (MobEffectInstance effect : this.effects) {
                var mobEffect = effect.getEffect().value();
                if (mobEffect.isBeneficial()) {
                    String effectName = mobEffect.getDescriptionId()
                            .replace("effect.minecraft.", "")
                            .replace("_", "");
                    int amplifier = effect.getAmplifier();
                    boolean isInstant = mobEffect.isInstantenous();

                    tooltip.add(Component.translatable("tooltip.an." + effectName)
                            .append(" " + RomanNumberHelper.toRoman(amplifier + 1))
                            .append(!isInstant ? " (" + TimeHelper.getTime(effect.getDuration()) + ")" : "")
                            .withStyle(ChatFormatting.GREEN));
                }
            }
        }

        if (AnimaniaConfigDefaults.isEatFoodAnytime())
            tooltip.add(Component.translatable("tooltip.an.edibleanytime")
                    .withStyle(ChatFormatting.GOLD));
    }
}