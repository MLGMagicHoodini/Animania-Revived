package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.IPlaying;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class GenericAIPlay <
        T extends PathfinderMob & ISleeping & IPlaying,
        U extends PathfinderMob & ISleeping & IPlaying>
        extends Goal {

    private final T entity;
    private final Class<U> playmateClass;

    public boolean isRunning = false;
    public boolean isChaser = false;
    public U playmate = null;

    @SuppressWarnings("unchecked")
    public GenericAIPlay(T entity, Class<? extends U> playmateClass) {
        this.entity = entity;
        this.playmateClass = (Class<U>) playmateClass;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (isRunning) return true;
        if (entity.getSleeping()) return false;

        List<U> nearby = AnimaniaHelper.getEntitiesInRangeWithPredicate(
                playmateClass, 5, entity.level(), entity,
                e -> !e.getSleeping() && !e.getPlayAI().isRunning);

        if (nearby.isEmpty()) return false;
        return entity.getRandom().nextDouble() < 0.2;
    }

    @Override
    public boolean canContinueToUse() {
        if (entity.getRandom().nextDouble() < 0.1) return false;
        return canUse();
    }

    @Override
    public void start() {
        if (isRunning) return;

        List<U> nearby = AnimaniaHelper.getEntitiesInRangeWithPredicate(
                playmateClass, 5, entity.level(), entity,
                e -> !e.getSleeping() && !e.getPlayAI().isRunning);

        if (nearby.isEmpty()) return;

        this.playmate = nearby.get(0);
        this.isRunning = true;
        this.isChaser = true;

        GenericAIPlay<?, ?> otherAI = playmate.getPlayAI();
        setPlaymate(otherAI, entity);
        otherAI.isRunning = true;
        otherAI.isChaser = false;
    }

    @Override
    public void stop() {
        isRunning = false;
        isChaser = false;
        playmate = null;
        entity.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (!isRunning || playmate == null) return;

        if (isChaser) {
            if (entity.getNavigation().isDone())
                entity.getNavigation().moveTo(playmate, 1.0D);

            if (entity.distanceTo(playmate) <= 0.5D) {
                GenericAIPlay<?, ?> otherAI = playmate.getPlayAI();
                otherAI.isChaser = true;
                this.isChaser = false;
            }
        } else {
            if (entity.getNavigation().isDone()) {
                Vec3 away = DefaultRandomPos.getPosAway(entity, 16, 7, playmate.position());
                if (away != null)
                    entity.getNavigation().moveTo(away.x, away.y, away.z, 1.0D);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setPlaymate(GenericAIPlay<?, ?> ai, PathfinderMob entity) {
        ((GenericAIPlay) ai).playmate = entity;
    }
}