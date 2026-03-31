package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

public class NetheritePassive extends PassiveAbility {

    private static final int LAVA_WALK_RADIUS = 3;

    @Override
    public void applyTick(ServerPlayer player) {
        // Fire Resistance — keeps player safe from fire and lava
        player.addEffect(new MobEffectInstance(
                MobEffects.FIRE_RESISTANCE,
                40,    // duration: 40 ticks (2 seconds)
                0,     // amplifier: Fire Resistance I
                false, // ambient
                false  // show particles
        ));

        // Lava Walking: scan a 3-block radius around the player's feet.
        // For each lava source block at or just below foot level, place a magma block.
        ServerLevel world = (ServerLevel) player.level();
        BlockPos playerPos = player.blockPosition();

        for (int dx = -LAVA_WALK_RADIUS; dx <= LAVA_WALK_RADIUS; dx++) {
            for (int dz = -LAVA_WALK_RADIUS; dz <= LAVA_WALK_RADIUS; dz++) {
                // Check the block at foot level and one below
                for (int dy = -1; dy <= 0; dy++) {
                    BlockPos checkPos = playerPos.offset(dx, dy, dz);
                    BlockState checkState = world.getBlockState(checkPos);

                    // Only act on lava source blocks (fluid level 0 = source)
                    if (checkState.is(Blocks.LAVA)
                            && checkState.getFluidState().isSource()) {
                        // Place a magma block over the lava so the player can walk on it
                        BlockPos surfacePos = checkPos.above();
                        BlockState surfaceState = world.getBlockState(surfacePos);
                        if (surfaceState.isAir() || surfaceState.canBeReplaced()) {
                            world.setBlockAndUpdate(surfacePos, Blocks.MAGMA_BLOCK.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.FIRE_RESISTANCE);

        // Revert any magma blocks we placed back to air in the vicinity.
        // We can only safely remove magma blocks that sit directly above a lava source,
        // which is the condition under which we placed them.
        ServerLevel world = (ServerLevel) player.level();
        BlockPos playerPos = player.blockPosition();

        for (int dx = -LAVA_WALK_RADIUS; dx <= LAVA_WALK_RADIUS; dx++) {
            for (int dz = -LAVA_WALK_RADIUS; dz <= LAVA_WALK_RADIUS; dz++) {
                for (int dy = -1; dy <= 0; dy++) {
                    BlockPos surfacePos = playerPos.offset(dx, dy + 1, dz);
                    BlockState surfaceState = world.getBlockState(surfacePos);
                    BlockPos lavaPos = surfacePos.below();
                    BlockState lavaState = world.getBlockState(lavaPos);

                    if (surfaceState.is(Blocks.MAGMA_BLOCK)
                            && lavaState.is(Blocks.LAVA)
                            && lavaState.getFluidState().isSource()) {
                        world.setBlockAndUpdate(surfacePos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    @Override
    public String getColorId() {
        return "netherite";
    }

    @Override
    public String getDisplayName() {
        return "Netherite Endurance";
    }
}
