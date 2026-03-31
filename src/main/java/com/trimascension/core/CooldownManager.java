package com.trimascension.core;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {
    private static final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public static void init() {
        // Nothing to register, just ensure class loads
    }

    public static void setCooldown(ServerPlayer player, String ability, int ticks) {
        cooldowns.computeIfAbsent(player.getUUID(), k -> new HashMap<>())
            .put(ability, System.currentTimeMillis() + (ticks * 50L));
    }

    public static boolean isOnCooldown(ServerPlayer player, String ability) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUUID());
        if (playerCooldowns == null) return false;
        Long expiry = playerCooldowns.get(ability);
        if (expiry == null) return false;
        if (System.currentTimeMillis() >= expiry) {
            playerCooldowns.remove(ability);
            return false;
        }
        return true;
    }

    public static long getRemainingCooldownMs(ServerPlayer player, String ability) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUUID());
        if (playerCooldowns == null) return 0;
        Long expiry = playerCooldowns.get(ability);
        if (expiry == null) return 0;
        long remaining = expiry - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    public static void clearPlayer(UUID uuid) {
        cooldowns.remove(uuid);
    }
}
