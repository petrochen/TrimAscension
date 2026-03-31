package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

public class RedstonePassive extends PassiveAbility {

    @Override
    public void applyTick(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();

        // Place a redstone block directly below the player's feet if replaceable
        BlockPos feetPos = player.blockPosition();
        BlockPos belowPos = feetPos.below();
        BlockState belowState = world.getBlockState(belowPos);

        if (belowState.isAir() || belowState.canBeReplaced()) {
            world.setBlockAndUpdate(belowPos, Blocks.REDSTONE_BLOCK.defaultBlockState());
        }

        // Activate/power mechanisms (comparators, pistons, etc.) within 2-block radius
        // by sending block updates around the player position
        BlockPos playerPos = player.blockPosition();
        world.updateNeighborsAt(playerPos, Blocks.REDSTONE_BLOCK);
    }

    @Override
    public void onRemove(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        BlockPos belowPos = player.blockPosition().below();
        BlockState belowState = world.getBlockState(belowPos);

        // Remove the redstone block we placed (only if it's still a redstone block)
        if (belowState.is(Blocks.REDSTONE_BLOCK)) {
            world.setBlockAndUpdate(belowPos, Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    public String getColorId() {
        return "redstone";
    }

    @Override
    public String getDisplayName() {
        return "Redstone Pulse";
    }
}
