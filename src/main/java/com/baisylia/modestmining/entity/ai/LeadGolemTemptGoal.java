package com.baisylia.modestmining.entity.ai;

import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import com.baisylia.modestmining.item.ModItems;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class LeadGolemTemptGoal extends Goal {
    private static final double RANGE_SQR = 10.0 * 10.0;
    private static final double STOP_DISTANCE_SQR = 2.5 * 2.5;

    private final LeadGolemEntity golem;
    private final double speedModifier;
    @Nullable
    private Player owner;
    private int calmDown;

    public LeadGolemTemptGoal(LeadGolemEntity golem, double speedModifier) {
        this.golem = golem;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isTempting(@Nullable Player player) {
        return player != null && player.isAlive() && !player.isSpectator()
                && this.golem.distanceToSqr(player) < RANGE_SQR
                && (player.getMainHandItem().is(ModItems.LEAD_INGOT.get()) || player.getOffhandItem().is(ModItems.LEAD_INGOT.get()));
    }

    @Override
    public boolean canUse() {
        if (this.calmDown > 0) {
            this.calmDown--;
            return false;
        }
        this.owner = this.golem.getOwner();
        return this.isTempting(this.owner);
    }

    @Override
    public boolean canContinueToUse() {
        return this.isTempting(this.owner);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        this.golem.getLookControl().setLookAt(this.owner, this.golem.getMaxHeadYRot() + 20, this.golem.getMaxHeadXRot());
        if (this.golem.distanceToSqr(this.owner) < STOP_DISTANCE_SQR) {
            this.golem.getNavigation().stop();
        } else {
            this.golem.getNavigation().moveTo(this.owner, this.speedModifier);
        }
    }

    @Override
    public void stop() {
        this.owner = null;
        this.golem.getNavigation().stop();
        this.calmDown = reducedTickDelay(20);
    }
}
