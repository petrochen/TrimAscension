package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class EyeAbility extends TrimAbility {

    // Track active laser players: UUID -> remaining ticks
    private static final Map<UUID, Integer> activeLasers = new HashMap<>();
    private static boolean tickRegistered = false;

    public static void registerTickHandler() {
        if (tickRegistered) return;
        tickRegistered = true;

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Map.Entry<UUID, Integer>> it = activeLasers.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, Integer> entry = it.next();
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                if (player == null) {
                    it.remove();
                    continue;
                }

                int remaining = entry.getValue() - 1;
                if (remaining <= 0) {
                    it.remove();
                    continue;
                }
                entry.setValue(remaining);

                // Fire laser every 4 ticks (5 times per second) for performance
                if (remaining % 4 != 0) continue;

                ServerLevel world = (ServerLevel) player.level();
                Vec3 start = player.getEyePosition();
                Vec3 direction = player.getLookAngle();
                Vec3 end = start.add(direction.scale(20.0));

                // Particles along beam
                for (int i = 0; i <= 30; i++) {
                    double t = i / 30.0;
                    Vec3 pos = start.lerp(end, t);
                    world.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
                }

                // Damage entities in the beam path
                AABB searchBox = new AABB(start, end).inflate(1.0);
                for (Entity candidate : world.getEntities(player, searchBox)) {
                    if (!(candidate instanceof LivingEntity target)) continue;
                    AABB entityBox = target.getBoundingBox().inflate(0.3);
                    if (entityBox.clip(start, end).isPresent()) {
                        target.hurtServer(world, world.damageSources().magic(), 3.0f); // 1.5 hearts per hit
                    }
                }

                // Sound every 10 ticks
                if (remaining % 10 == 0) {
                    world.playSound(null, player.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 0.7f, 1.2f);
                }
            }
        });
    }

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Start 5-second continuous laser (100 ticks)
        activeLasers.put(player.getUUID(), 100);
    }

    @Override
    public int getCooldownTicks() {
        return 300; // 5 sec laser + 10 sec cooldown after = 15 sec total
    }

    @Override
    public String getTrimId() {
        return "eye";
    }

    @Override
    public String getDisplayName() {
        return "Laser Beam";
    }
}
