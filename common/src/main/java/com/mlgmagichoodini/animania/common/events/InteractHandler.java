package com.mlgmagichoodini.animania.common.events;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.interfaces.IAnimaniaAnimal;
import com.mlgmagichoodini.animania.common.blocks.BlockSeeds;
import com.mlgmagichoodini.animania.common.handler.AdvancementHandler;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import com.mlgmagichoodini.animania.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class InteractHandler {

    public static void onRightClickItem(Player player, Level level, ItemStack stack, HitResult ray) {
        if (stack.isEmpty()) return;

        boolean isSeed = stack.is(Items.WHEAT_SEEDS) || stack.is(Items.PUMPKIN_SEEDS)
                || stack.is(Items.MELON_SEEDS) || stack.is(Items.BEETROOT_SEEDS);
        if (!isSeed) return;
        if (AnimaniaConfigDefaults.isShiftSeedPlacement() && !player.isShiftKeyDown()) return;

        if (ray == null || ray.getType() != HitResult.Type.BLOCK) return;
        BlockHitResult blockHit = (BlockHitResult) ray;
        Direction facing = blockHit.getDirection();
        BlockPos pos = blockHit.getBlockPos();

        if (!level.getBlockState(pos).canBeReplaced())
            pos = pos.relative(facing);

        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);

        boolean validGround = belowState.isFaceSturdy(level, below, Direction.UP)
                && !(belowState.getBlock() instanceof FarmBlock);
        if (!validGround) return;
        if (!level.getBlockState(pos).canBeReplaced()) return;

        BlockState seedState;
        if (stack.is(Items.WHEAT_SEEDS))
            seedState = Services.PLATFORM.getSeedsBlock().defaultBlockState();
        else if (stack.is(Items.PUMPKIN_SEEDS))
            seedState = Services.PLATFORM.getSeedsBlock().defaultBlockState().setValue(BlockSeeds.VARIANT, BlockSeeds.SeedType.PUMPKIN);
        else if (stack.is(Items.MELON_SEEDS))
            seedState = Services.PLATFORM.getSeedsBlock().defaultBlockState().setValue(BlockSeeds.VARIANT, BlockSeeds.SeedType.MELON);
        else
            seedState = Services.PLATFORM.getSeedsBlock().defaultBlockState().setValue(BlockSeeds.VARIANT, BlockSeeds.SeedType.BEETROOT);

        level.setBlock(pos, seedState, 3);
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (!player.isCreative()) stack.shrink(1);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GRASS_PLACE, SoundSource.PLAYERS,
                0.2F, ((AnimaniaCommon.RANDOM.nextFloat() - AnimaniaCommon.RANDOM.nextFloat()) * 0.2F + 1.0F) / 0.8F);
    }

    public static void onEntityInteract(Player player, Entity target, ItemStack stack) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!(target instanceof IAnimaniaAnimal)) return;
        AdvancementHandler.feedAnimal.trigger(serverPlayer, stack, target);
    }
}