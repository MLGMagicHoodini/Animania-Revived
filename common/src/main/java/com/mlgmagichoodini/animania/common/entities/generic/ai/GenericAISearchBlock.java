package com.mlgmagichoodini.animania.common.entities.generic.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class GenericAISearchBlock extends Goal {

    public static final BlockPos NO_POS = new BlockPos(-1, -1, -1);

    protected final PathfinderMob creature;
    protected final double movementSpeed;
    protected final int searchRange;
    protected final boolean hasSecondary;
    protected final List<Direction> destinationOffset;

    protected BlockPos destinationBlock = NO_POS;
    protected BlockPos seekingBlockPos = NO_POS;
    protected BlockPos oldBlockPos = NO_POS;

    private boolean isAtDestination = false;
    private boolean isDone = false;
    private int walkTries = 0;
    private int blacklistTimer = 0;
    private final Set<BlockPos> nonValidPositions = new HashSet<>();

    public GenericAISearchBlock(PathfinderMob creature, double speed, int range,
                                boolean hasSecondary, Direction... offsets) {
        this.creature = creature;
        this.movementSpeed = speed;
        this.searchRange = range;
        this.hasSecondary = hasSecondary;
        this.destinationOffset = new ArrayList<>();
        for (Direction d : offsets) this.destinationOffset.add(d);
    }

    public GenericAISearchBlock(PathfinderMob creature, double speed, int range,
                                Direction... offsets) {
        this(creature, speed, range, false, offsets);
    }

    // --- Lifecycle ---

    @Override
    public boolean canUse() {
        blacklistTimer++;
        if (blacklistTimer > 10) {
            nonValidPositions.clear();
            blacklistTimer = 0;
            seekingBlockPos = NO_POS;
        }

        if (seekingBlockPos.equals(NO_POS))
            return searchForDestination();

        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (destinationBlock.equals(NO_POS) || seekingBlockPos.equals(NO_POS) || isDone)
            return false;
        Level level = creature.level();
        return shouldMoveTo(level, seekingBlockPos)
                || (hasSecondary && shouldMoveToSecondary(level, seekingBlockPos));
    }

    @Override
    public void start() {
        creature.getNavigation().moveTo(
                destinationBlock.getX() + 0.5D,
                destinationBlock.getY(),
                destinationBlock.getZ() + 0.5D,
                movementSpeed);
        walkTries = 0;
    }

    @Override
    public void stop() {
        isAtDestination = false;
        destinationBlock = NO_POS;
        seekingBlockPos = NO_POS;
        walkTries = 0;
        isDone = false;
    }

    @Override
    public void tick() {
        if (!canContinueToUse()) {
            stop();
            return;
        }

        if (destinationBlock.equals(NO_POS)) return;

        double distSq = creature.distanceToSqr(
                destinationBlock.getX() + 0.5D,
                destinationBlock.getY(),
                destinationBlock.getZ() + 0.5D);

        if (distSq > 2.5D) {
            isAtDestination = false;
            walkTries++;

            boolean standingStill =
                    creature.xOld == creature.getX() &&
                            creature.yOld == creature.getY() &&
                            creature.zOld == creature.getZ();

            if (standingStill && walkTries % 40 == 0) {
                creature.getNavigation().moveTo(
                        destinationBlock.getX() + 0.5D,
                        destinationBlock.getY(),
                        destinationBlock.getZ() + 0.5D,
                        movementSpeed);
                creature.getLookControl().setLookAt(
                        seekingBlockPos.getX() + 0.5D,
                        seekingBlockPos.getY(),
                        seekingBlockPos.getZ() + 0.5D,
                        10.0F, creature.getMaxHeadXRot());
            }

            if (standingStill && walkTries > 100) {
                nonValidPositions.add(seekingBlockPos);
                stop();
                searchForDestination();
            }
        } else {
            isAtDestination = true;
            blacklistTimer = 0;
        }

        if (isAtDestination) {
            nonValidPositions.clear();
            blacklistTimer = 0;
            isDone = true;
        }
    }

    @Override
    public boolean isInterruptable() {
        return true;
    }

    protected boolean isAtDestination() {
        return isAtDestination;
    }

    // --- Block search ---

    protected boolean searchForDestination() {
        BlockPos origin = creature.blockPosition();
        if (origin.equals(oldBlockPos)) return false;
        oldBlockPos = origin;

        BlockPos secondaryDest = null;
        BlockPos secondarySeek = null;
        int yRange = Math.max(1, searchRange / 2);
        Level level = creature.level();

        Collections.shuffle(destinationOffset);

        for (int range = 0; range < searchRange; range++) {
            for (int y = 0; y <= yRange; y = y > 0 ? -y : 1 - y) {
                for (int x = 0; x <= range; x = x > 0 ? -x : 1 - x) {
                    for (int z = (x < range && x > -range) ? range : 0; z <= range; z = z > 0 ? -z : 1 - z) {
                        BlockPos candidate = origin.offset(x, y - 1, z);
                        if (nonValidPositions.contains(candidate)) continue;

                        boolean primary = shouldMoveTo(level, candidate);
                        boolean secondary = !primary && hasSecondary
                                && secondarySeek == null
                                && shouldMoveToSecondary(level, candidate);

                        if (!primary && !secondary) continue;

                        if (destinationOffset.isEmpty()) {
                            if (creature.getNavigation().createPath(candidate, 0) != null) {
                                if (primary) {
                                    destinationBlock = candidate;
                                    seekingBlockPos = candidate;
                                    return true;
                                }
                                secondaryDest = candidate;
                                secondarySeek = candidate;
                            }
                        } else {
                            for (Direction facing : destinationOffset) {
                                VoxelShape shape = level.getBlockState(candidate)
                                        .getCollisionShape(level, candidate);
                                BlockPos offsetPos = shape.isEmpty()
                                        ? candidate
                                        : candidate.relative(facing);

                                if (creature.getNavigation().createPath(offsetPos, 0) != null) {
                                    if (primary) {
                                        destinationBlock = offsetPos;
                                        seekingBlockPos = candidate;
                                        return true;
                                    }
                                    secondaryDest = offsetPos;
                                    secondarySeek = candidate;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (secondarySeek != null) {
            destinationBlock = secondaryDest;
            seekingBlockPos = secondarySeek;
            return true;
        }

        return false;
    }

    // --- Subclass hooks ---

    protected abstract boolean shouldMoveTo(Level level, BlockPos pos);

    protected boolean shouldMoveToSecondary(Level level, BlockPos pos) {
        return false;
    }
}