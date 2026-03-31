package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class RaiserAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.0f, 1.0f);
        BlockPos base = player.blockPosition();

        // Place 5 stone blocks directly beneath (or at) the player's feet going down,
        // building a pillar upward by placing blocks below and raising the player.
        // Strategy: place blocks at feet level and below, then launch the player upward.

        // Place 5-block column starting from 1 below feet going down
        for (int i = 0; i < 5; i++) {
            BlockPos pillarPos = base.offset(0, -i, 0);
            // Only place if it's air/replaceable and not where player stands initially
            if (i == 0) {
                // Place at player's current foot block if air
                if (world.getBlockState(pillarPos).isAir()) {
                    world.setBlockAndUpdate(pillarPos, Blocks.STONE.defaultBlockState());
                }
            } else {
                if (world.getBlockState(pillarPos).isAir() ||
                        world.getBlockState(pillarPos).canBeReplaced()) {
                    world.setBlockAndUpdate(pillarPos, Blocks.STONE.defaultBlockState());
                }
            }
        }

        // Also build the pillar upward to elevate the player (place blocks under them)
        // Place blocks starting at base level to push player up by 5 blocks
        Vec3 pos = player.position();
        for (int h = 1; h <= 5; h++) {
            BlockPos underPlayer = base.offset(0, h - 1, 0);
            if (world.getBlockState(underPlayer).isAir() ||
                    world.getBlockState(underPlayer).canBeReplaced()) {
                world.setBlockAndUpdate(underPlayer, Blocks.STONE.defaultBlockState());
            }
        }

        // CLOUD particles burst under player
        ParticleHelper.spawnBurst(world, pos.add(0, 0.5, 0), 25, ParticleTypes.CLOUD);

        // Teleport player on top of the pillar
        player.teleportTo(world, pos.x, pos.y + 5, pos.z,
                Set.of(), player.getYRot(), player.getXRot(), false);

        // Launch player upward with velocity
        player.push(0, 0.8, 0);
        player.hurtMarked = true;

        // Slow Falling for 3 seconds (60 ticks)
        player.addEffect(new MobEffectInstance(
                MobEffects.SLOW_FALLING, 60, 0, false, true));
    }

    @Override
    public int getCooldownTicks() {
        return 160;
    }

    @Override
    public String getTrimId() {
        return "raiser";
    }

    @Override
    public String getDisplayName() {
        return "Earth Pillar";
    }
}
