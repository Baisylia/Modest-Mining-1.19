package com.baisylia.modestmining.event;

import com.baisylia.modestmining.ModestMining;
import com.baisylia.modestmining.block.ModBlocks;
import com.baisylia.modestmining.entity.ModEntityTypes;
import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = ModestMining.MOD_ID)
public class LeadGolemEvents {

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Player player)) {
            return;
        }

        BlockPos placed = event.getPos();
        BlockState state = event.getPlacedBlock();
        BlockPos base;
        if (isHead(state) && level.getBlockState(placed.below()).is(ModBlocks.LEAD_BLOCK.get())) {
            base = placed.below();
        } else if (state.is(ModBlocks.LEAD_BLOCK.get()) && isHead(level.getBlockState(placed.above()))) {
            base = placed;
        } else {
            return;
        }

        LeadGolemEntity golem = ModEntityTypes.LEAD_GOLEM.get().create(level);
        if (golem == null) {
            return;
        }

        clear(level, base.above());
        clear(level, base);

        golem.moveTo(base.getX() + 0.5, base.getY() + 0.05, base.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
        golem.setYHeadRot(golem.getYRot());
        golem.setYBodyRot(golem.getYRot());
        golem.setOwnerUUID(player.getUUID());
        level.addFreshEntity(golem);

        for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(nearby, golem);
        }
    }

    private static boolean isHead(BlockState state) {
        return state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.JACK_O_LANTERN);
    }

    private static void clear(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        level.blockUpdated(pos, Blocks.AIR);
    }
}
