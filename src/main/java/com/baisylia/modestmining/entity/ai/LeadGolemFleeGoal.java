package com.baisylia.modestmining.entity.ai;

import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class LeadGolemFleeGoal extends Goal {
    private static final double MIN_DISTANCE = 5.0;
    private static final double MAX_DISTANCE = 10.0;

    private final LeadGolemEntity golem;
    private final double speedModifier;
    @Nullable
    private Vec3 target;

    public LeadGolemFleeGoal(LeadGolemEntity golem, double speedModifier) {
        this.golem = golem;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        Vec3 fleeFrom = this.golem.getFleeFrom();
        if (fleeFrom == null) {
            return false;
        }
        this.golem.clearFleeFrom();
        this.target = this.findTarget(fleeFrom);
        return this.target != null;
    }

    @Nullable
    private Vec3 findTarget(Vec3 fleeFrom) {
        for (int i = 0; i < 10; i++) {
            Vec3 pos = DefaultRandomPos.getPosAway(this.golem, (int) MAX_DISTANCE, 4, fleeFrom);
            if (pos == null) {
                pos = LandRandomPos.getPos(this.golem, (int) MAX_DISTANCE, 4);
            }
            if (pos != null) {
                double distance = pos.distanceTo(this.golem.position());
                if (distance >= MIN_DISTANCE && distance <= MAX_DISTANCE) {
                    return pos;
                }
            }
        }
        return null;
    }

    @Override
    public void start() {
        if (this.target != null) {
            this.golem.getNavigation().moveTo(this.target.x, this.target.y, this.target.z, this.speedModifier);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return !this.golem.getNavigation().isDone();
    }

    @Override
    public void stop() {
        this.target = null;
        this.golem.getNavigation().stop();
    }
}
