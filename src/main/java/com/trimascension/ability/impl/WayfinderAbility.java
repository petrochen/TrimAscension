package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class WayfinderAbility extends TrimAbility {

    // Per-player saved positions: UUID -> saved Vec3
    private static final Map<UUID, Vec3> savedPositions = new HashMap<>();
    // Track the saved world registration key to avoid cross-dimension teleports
    private static final Map<UUID, String> savedDimensions = new HashMap<>();

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        UUID uuid = player.getUUID();
        String currentDim = world.dimension().identifier().toString();

        Vec3 existing = savedPositions.get(uuid);
        String existingDim = savedDimensions.get(uuid);

        if (existing == null || !currentDim.equals(existingDim)) {
            // First use (or different dimension): save current position
            savedPositions.put(uuid, player.position());
            savedDimensions.put(uuid, currentDim);
            // Spawn a marker beacon particle burst at the saved spot
            Vec3 pos = player.position();
            world.sendParticles(ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER,
                    pos.x, pos.y + 0.5, pos.z,
                    20, 0.5, 0.5, 0.5, 0.1);
            // PORTAL particles at save location
            world.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 1.0, pos.z, 20, 0.5, 1.0, 0.5, 0.1);
            world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§6[Wayfinder] Position saved!"), true);
        } else {
            // Second use: teleport back
            Vec3 target = existing;
            player.teleportTo(world, target.x, target.y, target.z,
                    Set.of(), player.getYRot(), player.getXRot(), false);
            // Clear saved position after use
            savedPositions.remove(uuid);
            savedDimensions.remove(uuid);
            // Visual effect at destination
            world.sendParticles(ParticleTypes.PORTAL,
                    target.x, target.y + 1.0, target.z,
                    30, 0.5, 1.0, 0.5, 0.1);
            world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§6[Wayfinder] Teleported to saved position!"), true);
        }
    }

    @Override
    public int getCooldownTicks() {
        return 100;
    }

    @Override
    public String getTrimId() {
        return "wayfinder";
    }

    @Override
    public String getDisplayName() {
        return "Teleport Marker";
    }
}
