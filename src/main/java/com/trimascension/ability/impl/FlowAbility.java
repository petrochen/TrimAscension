package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class FlowAbility extends TrimAbility {

    // Maps player UUID -> tick count remaining for the temporal field
    private static final Map<UUID, Integer> activeFields = new HashMap<>();

    // Duration: 5 seconds = 100 ticks
    private static final int FIELD_DURATION = 100;
    private static final double RADIUS = 8.0;

    /**
     * Must be called once during mod init to register the tick handler.
     */
    public static void registerTickHandler() {
        ServerTickEvents.END_SERVER_TICK.register(FlowAbility::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        if (activeFields.isEmpty()) return;

        Iterator<Map.Entry<UUID, Integer>> iter = activeFields.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<UUID, Integer> entry = iter.next();
            UUID uuid = entry.getKey();
            int remaining = entry.getValue() - 1;

            if (remaining <= 0) {
                iter.remove();
                continue;
            }
            entry.setValue(remaining);

            // Find the player
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player == null) {
                iter.remove();
                continue;
            }

            ServerLevel world = (ServerLevel) player.level();
            Vec3 center = player.position();

            AABB searchBox = AABB.ofSize(center, RADIUS * 2, RADIUS * 2, RADIUS * 2);

            // Apply Slowness IV + Mining Fatigue III to nearby entities
            for (Entity entity : world.getEntities(player, searchBox)) {
                if (!(entity instanceof LivingEntity target)) continue;
                if (target.position().distanceTo(center) > RADIUS) continue;

                // Re-apply every tick with short duration to maintain the effect
                target.addEffect(new MobEffectInstance(
                        MobEffects.SLOWNESS, 5, 3, false, false));
                target.addEffect(new MobEffectInstance(
                        MobEffects.MINING_FATIGUE, 5, 2, false, false));
            }

            // Stop all projectiles (arrows, etc.) in radius
            for (Entity entity : world.getEntitiesOfClass(Projectile.class, searchBox,
                    e -> e.position().distanceTo(center) <= RADIUS)) {
                entity.setDeltaMovement(Vec3.ZERO);
                entity.hurtMarked = true;
            }
        }
    }

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.0f);
        UUID uuid = player.getUUID();

        // Start (or restart) the temporal field for this player
        activeFields.put(uuid, FIELD_DURATION);

        // Apply Slowness I to self for duration
        player.addEffect(new MobEffectInstance(
                MobEffects.SLOWNESS, FIELD_DURATION, 0, false, true));

        // REVERSE_PORTAL + ENCHANT particles sphere
        Vec3 pos = player.position();
        ParticleHelper.spawnSphere(world, pos.add(0, 1.0, 0), RADIUS * 0.5, 40, ParticleTypes.REVERSE_PORTAL);
        ParticleHelper.spawnSphere(world, pos.add(0, 1.0, 0), RADIUS * 0.3, 30, ParticleTypes.ENCHANT);
    }

    @Override
    public int getCooldownTicks() {
        return 500;
    }

    @Override
    public String getTrimId() {
        return "flow";
    }

    @Override
    public String getDisplayName() {
        return "Temporal Field";
    }
}
