package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;

import java.util.*;

public class AmethystPassive extends PassiveAbility {

    private static final Set<UUID> activePlayers = new HashSet<>();
    private static final int DODGE_CHANCE_PERCENT = 20;
    private static final int PEARL_COOLDOWN_REDUCTION_TICKS = 40; // reduce by 2 seconds
    private static boolean listenersRegistered = false;

    public static void registerListeners() {
        if (listenersRegistered) return;
        listenersRegistered = true;

        // Dodge: cancel damage with 20% chance
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player && activePlayers.contains(player.getUUID())) {
                if (player.getRandom().nextInt(100) < DODGE_CHANCE_PERCENT) {
                    // Dodged! Show particles
                    ServerLevel world = (ServerLevel) player.level();
                    world.sendParticles(
                        ParticleTypes.ENCHANT,
                        player.getX(), player.getY() + 1, player.getZ(),
                        15, 0.5, 0.5, 0.5, 0.1
                    );
                    return false; // cancel damage
                }
            }
            return true;
        });

        // Ender pearl cooldown reduction: check every tick for players who just threw a pearl
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!activePlayers.contains(player.getUUID())) continue;

                // Reduce ender pearl cooldown if active
                var cooldownManager = player.getCooldowns();
                ItemStack pearlStack = new ItemStack(Items.ENDER_PEARL);
                if (cooldownManager.isOnCooldown(pearlStack)) {
                    cooldownManager.addCooldown(pearlStack, 5);
                }
            }
        });
    }

    @Override
    public void applyTick(ServerPlayer player) {
        activePlayers.add(player.getUUID());
    }

    @Override
    public void onRemove(ServerPlayer player) {
        activePlayers.remove(player.getUUID());
    }

    @Override
    public String getColorId() {
        return "amethyst";
    }

    @Override
    public String getDisplayName() {
        return "Amethyst Refraction";
    }
}
