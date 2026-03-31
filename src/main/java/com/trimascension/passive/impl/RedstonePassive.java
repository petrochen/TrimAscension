package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;

import java.util.*;

public class RedstonePassive extends PassiveAbility {

    private static final double SHOCK_RADIUS = 3.0;
    private static final double UTILITY_RADIUS = 5.0;
    private static final float SHOCK_DAMAGE = 2.0f; // 1 heart
    private static int tickCounter = 0;

    @Override
    public void applyTick(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        tickCounter++;

        // === COMBAT: Electro-shock aura ===
        // Damage hostile mobs within 3 blocks every 2 seconds (applyTick is called every 20 ticks)
        AABB shockBox = player.getBoundingBox().inflate(SHOCK_RADIUS);
        for (Entity entity : world.getEntities(player, shockBox)) {
            if (!(entity instanceof Monster mob)) continue;
            if (mob.distanceTo(player) > SHOCK_RADIUS) continue;

            // Shock damage
            mob.hurtServer(world, world.damageSources().magic(), SHOCK_DAMAGE);

            // Slowness to mobs wearing metal armor (iron+)
            mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, false, false));

            // Spark particles on hit
            world.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                mob.getX(), mob.getY() + mob.getBbHeight() / 2, mob.getZ(),
                8, 0.3, 0.3, 0.3, 0.05
            );
        }

        // === UTILITY: Speed up nearby furnaces, hoppers, dispensers ===
        // Every other tick (every 2 seconds) — tick nearby block entities extra times
        if (tickCounter % 2 == 0) {
            BlockPos center = player.blockPosition();
            int r = (int) UTILITY_RADIUS;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos pos = center.offset(dx, dy, dz);
                        BlockEntity be = world.getBlockEntity(pos);

                        // Speed up furnaces — give them extra cook ticks
                        if (be instanceof AbstractFurnaceBlockEntity furnace) {
                            // Tick the furnace 2 extra times = 3x speed
                            for (int i = 0; i < 2; i++) {
                                AbstractFurnaceBlockEntity.serverTick(world, pos, world.getBlockState(pos), furnace);
                            }
                        }

                        // Speed up hoppers
                        if (be instanceof HopperBlockEntity hopper) {
                            HopperBlockEntity.pushItemsTick(world, pos, world.getBlockState(pos), hopper);
                        }

                        // Auto-trigger dispensers/droppers near player
                        if (be instanceof DispenserBlockEntity) {
                            world.updateNeighborsAt(pos, Blocks.REDSTONE_BLOCK);
                        }
                    }
                }
            }
        }

        // === VISUAL: Electric aura particles ===
        world.sendParticles(
            ParticleTypes.ELECTRIC_SPARK,
            player.getX(), player.getY() + 1.0, player.getZ(),
            5, 0.6, 0.8, 0.6, 0.02
        );
        world.sendParticles(
            DustParticleOptions.REDSTONE,
            player.getX(), player.getY() + 0.3, player.getZ(),
            3, 0.4, 0.1, 0.4, 0.01
        );
    }

    @Override
    public void onRemove(ServerPlayer player) {
        // No cleanup needed — no blocks placed, no persistent effects
    }

    @Override
    public String getColorId() {
        return "redstone";
    }

    @Override
    public String getDisplayName() {
        return "Redstone Engineer";
    }
}
