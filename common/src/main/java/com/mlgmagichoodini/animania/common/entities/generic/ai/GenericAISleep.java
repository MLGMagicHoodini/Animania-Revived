package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.EnumSet;
import java.util.function.Function;

public class GenericAISleep<T extends PathfinderMob & ISleeping> extends GenericAISearchBlock {

    private final T entity;
    private final Block bedBlock;
    private final Block bedBlock2;
    private final Function<Long, Boolean> shouldSleep;
    private int delay;

    public GenericAISleep(T entity, double speed, Block bed1, Block bed2, Class<?> parentClass) {
        this(entity, speed, bed1, bed2, parentClass, worldTime -> worldTime >= 13000L);
    }

    public GenericAISleep(T entity, double speed, Block bed1, Block bed2,
                          Class<?> parentClass, Function<Long, Boolean> shouldSleepFunction) {
        super(entity, speed, AnimaniaConfigDefaults.getAiBlockSearchRange(), true, Direction.UP);
        this.entity = entity;
        this.bedBlock = bed1;
        this.bedBlock2 = bed2;
        this.shouldSleep = shouldSleepFunction;
        this.delay = 0;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (entity instanceof TamableAnimal tame && tame.isOrderedToSit()) return false;

        if (++delay <= AnimaniaConfigDefaults.getTicksBetweenAIFirings() + entity.getRandom().nextInt(100))
            return false;

        Level level = entity.level();
        long worldTime = level.getDayTime() % 24000L;
        BlockPos pos = entity.blockPosition();

        if (entity.getSleeping()) {
            if (!shouldSleep.apply(worldTime)
                    || entity.isOnFire()
                    || (level.isRaining() && level.canSeeSky(pos))) {
                entity.setSleeping(false);
                entity.setSleepingPos(NO_POS);
            }
            delay = 0;
            return false;
        }

        if (!shouldSleep.apply(worldTime)) return false;
        if (level.isRaining() && level.canSeeSky(pos)) return false;
        if (entity.getRandom().nextInt(3) != 0) return false;

        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !entity.getSleeping();
    }

    @Override
    public void tick() {
        super.tick();
        if (isAtDestination()) {
            entity.setSleeping(true);
            entity.setSleepingPos(entity.blockPosition());
            delay = 0;
        }
    }

    @Override
    protected boolean shouldMoveTo(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(bedBlock);
    }

    @Override
    protected boolean shouldMoveToSecondary(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(bedBlock2);
    }
}