package com.mlgmagichoodini.animania.common.fluids;

import com.mlgmagichoodini.animania.Constants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

/**
 * Fluid registration stubs for Animania Revived.
 *
 * NeoForge and Fabric have divergent fluid registration APIs, so the actual
 * DeferredRegister calls live in the platform entry points:
 *   - AnimaniaNeoForge.java / AnimaniaForge.java  → ForgeFlowingFluid.Properties
 *   - AnimaniaFabric.java                         → FabricFlowingFluid / Registry.register
 *
 * This class holds shared constants (ResourceLocations, fluid properties) that
 * both sides can reference, keeping common code free of platform imports.
 */
public class ModFluids {

    // ResourceLocations used by both platforms for fluid + block + bucket registration
    public static final ResourceLocation SLOP_STILL_RL   = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "slop");
    public static final ResourceLocation SLOP_FLOWING_RL = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "slop_flowing");
    public static final ResourceLocation SLOP_BLOCK_RL   = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "slop_fluid_block");
    public static final ResourceLocation SLOP_BUCKET_RL  = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "slop_bucket");

    /**
     * Shared block behaviour for the slop fluid block.
     * Used by both platform entry points when registering the LiquidBlock.
     */
    public static BlockBehaviour.Properties slopBlockProperties() {
        return BlockBehaviour.Properties.of()
                .noCollission()
                .strength(100.0F)
                .noLootTable()
                .liquid()
                .replaceable()
                .pushReaction(PushReaction.DESTROY);
    }

    // Prevent instantiation
    private ModFluids() {}
}