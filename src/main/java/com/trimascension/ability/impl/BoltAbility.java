package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class BoltAbility extends TrimAbility {

    private static final double DASH_DISTANCE = 12.0;
    private static final int DASH_TICKS = 6;
    private static final double DAMAGE_RADIUS = 2.5;
    private static final float DASH_DAMAGE = 8.0f;

    private static final Map<UUID, DashState> activeDashes = new HashMap<>();
    private static boolean tickRegistered = false;

    private static class DashState {
        final Vec3 start;
        final Vec3 direction;
        final double totalDistance;
        final Set<Integer> hitEntities = new HashSet<>();
        int ticksRemaining;

        DashState(Vec3 start, Vec3 direction, double distance, int ticks) {
            this.start = start;
            this.direction = direction;
            this.totalDistance = distance;
            this.ticksRemaining = ticks;
        }
    }

    public static void registerTickHandler() {
        if (tickRegistered) return;
        tickRegistered = true;

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Map.Entry<UUID, DashState>> it = activeDashes.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, DashState> entry = it.next();
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                DashState dash = entry.getValue();

                if (player == null) {
                    it.remove();
                    continue;
                }

                dash.ticksRemaining--;
                ServerLevel world = (ServerLevel) player.level();

                // Calculate next position
                double progress = 1.0 - ((double) dash.ticksRemaining / DASH_TICKS);
                Vec3 nextPos = dash.start.add(dash.direction.scale(dash.totalDistance * progress));

                // Check if next position is safe (feet + head blocks must not be solid)
                BlockPos feetPos = BlockPos.containing(nextPos.x, nextPos.y, nextPos.z);
                BlockPos headPos = feetPos.above();
                BlockState feetBlock = world.getBlockState(feetPos);
                BlockState headBlock = world.getBlockState(headPos);

                boolean blocked = feetBlock.isSolidRender() || headBlock.isSolidRender();

                if (blocked) {
                    // Stop dash — place player at last safe position (current pos)
                    dash.ticksRemaining = 0;
                    finishDash(player, world);
                    it.remove();
                    continue;
                }

                // Move player
                player.teleportTo(world, nextPos.x, nextPos.y, nextPos.z,
                        Set.of(), player.getYRot(), player.getXRot(), false);

                // Check if player is inside ground (Y correction)
                BlockPos groundCheck = player.blockPosition().below();
                if (!world.getBlockState(player.blockPosition()).isAir()
                        && world.getBlockState(player.blockPosition()).isSolidRender()) {
                    // Push player up to surface
                    for (int i = 1; i <= 3; i++) {
                        BlockPos above = player.blockPosition().above(i);
                        if (world.getBlockState(above).isAir()) {
                            player.teleportTo(world, player.getX(), above.getY(), player.getZ(),
                                    Set.of(), player.getYRot(), player.getXRot(), false);
                            break;
                        }
                    }
                }

                // Particles
                world.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        15, 0.3, 0.5, 0.3, 0.1);
                world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        player.getX(), player.getY() + 0.5, player.getZ(),
                        5, 0.2, 0.2, 0.2, 0.02);

                // Damage enemies near current position
                AABB hitBox = player.getBoundingBox().inflate(DAMAGE_RADIUS);
                for (Entity entity : world.getEntities(player, hitBox)) {
                    if (!(entity instanceof LivingEntity target)) continue;
                    if (target == player) continue;
                    if (dash.hitEntities.contains(target.getId())) continue;
                    if (target.distanceTo(player) > DAMAGE_RADIUS) continue;

                    target.hurtServer(world, world.damageSources().playerAttack(player), DASH_DAMAGE);
                    dash.hitEntities.add(target.getId());

                    world.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                            20, 0.3, 0.3, 0.3, 0.1);
                }

                // Dash finished naturally
                if (dash.ticksRemaining <= 0) {
                    finishDash(player, world);
                    it.remove();
                }
            }
        });
    }

    private static void finishDash(ServerPlayer player, ServerLevel world) {
        // Lightning bolt at final position
        net.minecraft.world.entity.LightningBolt lightning =
                EntityType.LIGHTNING_BOLT.create(world, EntitySpawnReason.COMMAND);
        if (lightning != null) {
            lightning.setPos(player.getX(), player.getY(), player.getZ());
            lightning.setCause(player);
            world.addFreshEntity(lightning);
        }

        world.playSound(null, player.blockPosition(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8f, 1.2f);
    }

    @Override
    public void activate(ServerPlayer player) {
        if (activeDashes.containsKey(player.getUUID())) return;

        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0f, 1.5f);

        Vec3 start = player.position();
        Vec3 direction = player.getLookAngle().normalize();
        // Keep mostly horizontal
        direction = new Vec3(direction.x, direction.y * 0.3, direction.z).normalize();

        activeDashes.put(player.getUUID(), new DashState(start, direction, DASH_DISTANCE, DASH_TICKS));
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "bolt";
    }

    @Override
    public String getDisplayName() {
        return "Overdrive Dash";
    }
}
