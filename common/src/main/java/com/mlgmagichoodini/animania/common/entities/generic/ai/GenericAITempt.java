package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Set;

public class GenericAITempt<T extends PathfinderMob & ISleeping & IFoodEating> extends TemptGoal {

    private final T temptedEntity;

    public GenericAITempt(T entity, double speed, ItemStack temptItem, boolean scaredByMovement) {
        super(entity, speed, Ingredient.of(temptItem), scaredByMovement);
        this.temptedEntity = entity;
    }

    public GenericAITempt(T entity, double speed, boolean scaredByMovement, Set<ItemStack> temptItems) {
        super(entity, speed, Ingredient.of(temptItems.stream().toArray(ItemStack[]::new)), scaredByMovement);
        this.temptedEntity = entity;
    }

    @Override
    public boolean canUse() {
        if (temptedEntity.getSleeping()) return false;
        if (temptedEntity instanceof TamableAnimal tame && tame.isOrderedToSit()) return false;
        return super.canUse();
    }

    @Override
    public void tick() {
        if (!temptedEntity.getInteracted()) temptedEntity.setInteracted(true);
        super.tick();
    }
}