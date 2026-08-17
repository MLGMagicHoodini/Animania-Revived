package com.mlgmagichoodini.animania.common.items;

import com.mlgmagichoodini.animania.api.data.AnimalContainer;
import com.mlgmagichoodini.animania.api.data.EntityGender;
import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;
import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mlgmagichoodini.animania.common.ModSoundEvents;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ItemEntityEgg extends Item {

    private static final Random RANDOM = new Random();

    private final String eggName;
    public final AnimaniaType type;
    public final EntityGender gender;

    public static final Map<AnimalContainer, Item> ANIMAL_EGGS = new HashMap<>();
    public static final Map<AnimalContainer, Integer> ANIMAL_COLOR_PRIMARY = new HashMap<>();
    public static final Map<AnimalContainer, Integer> ANIMAL_COLOR_SECONDARY = new HashMap<>();
    public static final Map<AnimalContainer, Boolean> ANIMAL_USES_COLOR = new HashMap<>();

    public ItemEntityEgg(String atype, AnimaniaType animal, EntityGender gender) {
        super(new Properties().stacksTo(64));
        this.eggName = "entity_egg_" + atype;
        this.type = animal;
        this.gender = gender;
        ANIMAL_EGGS.put(new AnimalContainer(animal, gender), this);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        ItemStack stack = ctx.getItemInHand();

        LivingEntity entity = spawnEntity(level);
        if (entity == null) return InteractionResult.FAIL;

        entity.moveTo(
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                Mth.wrapDegrees(RANDOM.nextFloat() * 360.0F),
                0.0F);

        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME))
            entity.setCustomName(stack.getHoverName());

        if (player != null && !player.getAbilities().instabuild)
            stack.shrink(1);

        level.playSound(null,
                player != null ? player.getX() : pos.getX(),
                player != null ? player.getY() : pos.getY(),
                player != null ? player.getZ() : pos.getZ(),
                ModSoundEvents.COMBO,
                SoundSource.PLAYERS,
                0.8F,
                ((RANDOM.nextFloat() - RANDOM.nextFloat()) * 0.2F + 1.0F) / 0.8F);

        entity.setYHeadRot(entity.getYRot());
        entity.yBodyRot = entity.getYRot();

        if (entity instanceof IFoodEating foodEating)
            foodEating.setInteracted(true);

        AnimaniaHelper.spawnEntity(level, entity);
        return InteractionResult.SUCCESS;
    }

    private LivingEntity spawnEntity(Level level) {
        if (this.gender == EntityGender.RANDOM) {
            Class<? extends AnimaniaType> clazz = this.type.getClass();
            AnimaniaType[] types = clazz.getEnumConstants();
            if (types != null && types.length > 0)
                return EntityGender.getEntity(types[RANDOM.nextInt(types.length)], this.gender, level);
            return EntityGender.getEntity(this.type, this.gender, level);
        }
        return EntityGender.getEntity(this.type, this.gender, level);
    }

    public AnimalContainer getAnimal() {
        return new AnimalContainer(this.type, this.gender);
    }

    public String getEggName() {
        return this.eggName;
    }

    @Override
    public Component getName(ItemStack stack) {
        String path = stack.getItem() instanceof ItemEntityEgg egg
                ? egg.getEggName().replace("entity_egg_", "")
                : "unknown";
        return Component.translatable("entity.animania_revived." + path);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.animania_entity_egg.desc1")
                .append(" ")
                .append(Component.translatable("item.animania_entity_egg.desc2")
                        .withStyle(ChatFormatting.DARK_GRAY))
                .withStyle(ChatFormatting.GOLD));
    }
}