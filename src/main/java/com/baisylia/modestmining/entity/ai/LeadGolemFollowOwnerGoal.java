package com.baisylia.modestmining.entity.ai;

import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class LeadGolemFollowOwnerGoal extends Goal {
    private static final double START_DISTANCE_SQR = 5.0 * 5.0;
    private static final double STOP_DISTANCE_SQR = 2.5 * 2.5;
    private static final int REPATH_INTERVAL = 10;

    private final LeadGolemEntity golem;
    private final double speedModifier;
    @Nullable
    private Player owner;
    private int timeToRecalcPath;

    public LeadGolemFollowOwnerGoal(LeadGolemEntity golem, double speedModifier) {
        this.golem = golem;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean shouldFollow(@Nullable Player player, double minDistanceSqr) {
        return player != null && player.isAlive() && !player.isSpectator()
                && !this.golem.isPassenger() && !this.golem.mayBeLeashed()
                && this.golem.distanceToSqr(player) > minDistanceSqr;
    }

    @Override
    public boolean canUse() {
        this.owner = this.golem.getOwner();
        return this.shouldFollow(this.owner, START_DISTANCE_SQR);
    }

    @Override
    public boolean canContinueToUse() {
        this.owner = this.golem.getOwner();
        return this.shouldFollow(this.owner, STOP_DISTANCE_SQR);
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        this.golem.getLookControl().setLookAt(this.owner, this.golem.getMaxHeadYRot() + 20, this.golem.getMaxHeadXRot());
        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(REPATH_INTERVAL);
            this.golem.getNavigation().moveTo(this.owner, this.speedModifier);
        }
    }

    @Override
    public void stop() {
        this.owner = null;
        this.golem.getNavigation().stop();
    }
}
