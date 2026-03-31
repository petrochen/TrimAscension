package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class WildAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 center = player.position();
        double radius = 8.0;

        // Heal all players within 8 blocks for 6 HP (3 hearts)
        AABB searchBox = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        List<ServerPlayer> nearbyPlayers = world.getEntitiesOfClass(
                ServerPlayer.class, searchBox,
                p -> p.position().distanceTo(center) <= radius);

        for (ServerPlayer target : nearbyPlayers) {
            target.heal(6.0f);
        }

        // HAPPY_VILLAGER + COMPOSTER particles burst around player
        ParticleHelper.spawnBurst(world, center.add(0, 1.0, 0), 20, ParticleTypes.HAPPY_VILLAGER);
        ParticleHelper.spawnSphere(world, center.add(0, 1.0, 0), 2.0, 20, ParticleTypes.COMPOSTER);

        // Grow all crops in 8-block radius
        int radiusInt = (int) radius;
        BlockPos playerPos = player.blockPosition();
        for (int dx = -radiusInt; dx <= radiusInt; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -radiusInt; dz <= radiusInt; dz++) {
                    if (dx * dx + dz * dz > radiusInt * radiusInt) continue;
                    BlockPos pos = playerPos.offset(dx, dy, dz);
                    BlockState state = world.getBlockState(pos);
                    if (state.getBlock() instanceof CropBlock crop) {
                        // Set crop to max age
                        int maxAge = crop.getMaxAge();
                        world.setBlockAndUpdate(pos, crop.getStateForAge(maxAge));
                    }
                }
            }
        }
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "wild";
    }

    @Override
    public String getDisplayName() {
        return "Nature's Blessing";
    }
}
