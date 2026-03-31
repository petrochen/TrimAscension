package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class ShaperAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Get the horizontal look direction (yaw only, ignore pitch)
        float yaw = player.getYRot();
        double radians = Math.toRadians(yaw);
        // In MC, yaw 0 = south (+Z), 90 = west (-X), 180 = north (-Z), 270 = east (+X)
        double dirX = -Math.sin(radians);
        double dirZ = Math.cos(radians);

        // Perpendicular (wall width direction)
        double perpX = Math.cos(radians);
        double perpZ = Math.sin(radians);

        // Wall is 3 blocks in front of player
        Vec3 playerPos = player.position();
        Vec3 wallCenter = playerPos.add(dirX * 3, 0, dirZ * 3);

        BlockPos basePosCenter = new BlockPos(
                (int) Math.floor(wallCenter.x),
                (int) Math.floor(wallCenter.y),
                (int) Math.floor(wallCenter.z));

        // CLOUD particles burst at wall center
        Vec3 wallCenterVec = new Vec3(basePosCenter.getX() + 0.5, basePosCenter.getY() + 1.5, basePosCenter.getZ() + 0.5);
        ParticleHelper.spawnBurst(world, wallCenterVec, 20, ParticleTypes.CLOUD);

        // Place 5-wide, 3-high wall of stone
        for (int w = -2; w <= 2; w++) {
            for (int h = 0; h < 3; h++) {
                BlockPos wallPos = basePosCenter.offset(
                        (int) Math.round(perpX * w),
                        h,
                        (int) Math.round(perpZ * w));
                if (world.getBlockState(wallPos).isAir() ||
                        world.getBlockState(wallPos).canBeReplaced()) {
                    world.setBlockAndUpdate(wallPos, Blocks.STONE.defaultBlockState());
                }
            }
        }
    }

    @Override
    public int getCooldownTicks() {
        return 160;
    }

    @Override
    public String getTrimId() {
        return "shaper";
    }

    @Override
    public String getDisplayName() {
        return "Terrain Shift";
    }
}
