package com.mlgmagichoodini.animania.common.blocks;

import com.mlgmagichoodini.animania.Constants;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(BuiltInRegistries.BLOCK, Constants.MOD_ID);

    public static final DeferredHolder<Block, BlockMud> BLOCK_MUD =
            BLOCKS.register("block_mud", () -> new BlockMud(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .sound(SoundType.SLIME_BLOCK)
                    .friction(0.6F)
                    .randomTicks()
                    .noOcclusion()));

    public static final DeferredHolder<Block, BlockInvisiblock> BLOCK_INVISIBLOCK =
            BLOCKS.register("block_invisiblock", () -> new BlockInvisiblock());

    public static final DeferredHolder<Block, BlockStraw> BLOCK_STRAW =
            BLOCKS.register("block_straw", () -> new BlockStraw(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .noCollission()
                    .instabreak()
                    .ignitedByLava()));

    public static final DeferredHolder<Block, BlockSeeds> BLOCK_SEEDS_WHEAT =
            BLOCKS.register("block_seeds_wheat", () -> new BlockSeeds(BlockBehaviour.Properties.of()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .noCollission()
                    .randomTicks()
                    .instabreak()));

    public static final DeferredHolder<Block, BlockSeeds> BLOCK_SEEDS_PUMPKIN =
            BLOCKS.register("block_seeds_pumpkin", () -> new BlockSeeds(BlockBehaviour.Properties.of()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .noCollission()
                    .randomTicks()
                    .instabreak()));

    public static final DeferredHolder<Block, BlockSeeds> BLOCK_SEEDS_MELON =
            BLOCKS.register("block_seeds_melon", () -> new BlockSeeds(BlockBehaviour.Properties.of()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .noCollission()
                    .randomTicks()
                    .instabreak()));

    public static final DeferredHolder<Block, BlockSeeds> BLOCK_SEEDS_BEETROOT =
            BLOCKS.register("block_seeds_beetroot", () -> new BlockSeeds(BlockBehaviour.Properties.of()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .noCollission()
                    .randomTicks()
                    .instabreak()));

    public static final DeferredHolder<Block, BlockTrough> BLOCK_TROUGH =
            BLOCKS.register("block_trough", () -> new BlockTrough());

    public static final DeferredHolder<Block, BlockNest> BLOCK_NEST =
            BLOCKS.register("block_nest", () -> new BlockNest(BlockBehaviour.Properties.of()
                    .sound(SoundType.GRASS)
                    .strength(0.5F)
                    .noOcclusion()
                    .randomTicks()));

    public static final DeferredHolder<Block, BlockSaltLick> BLOCK_SALT_LICK =
            BLOCKS.register("block_salt_lick", () -> new BlockSaltLick(BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(SoundType.STONE)));
}