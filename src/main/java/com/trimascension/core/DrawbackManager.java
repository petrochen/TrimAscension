package com.trimascension.core;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks ability usage and applies "Overheat" drawback penalties when a player
 * activates their ability more than {@value #MAX_USES_BEFORE_OVERHEAT} times
 * within {@value #WINDOW_MS} milliseconds.
 *
 * <p>Overheat effects:
 * <ul>
 *   <li>Mining Fatigue II — 10 seconds</li>
 *   <li>Slowness II — 10 seconds</li>
 *   <li>Weakness I — 10 seconds</li>
 * </ul>
 *
 * <p>Call {@link #recordUse(ServerPlayer)} every time an ability is activated
 * (after cooldown / full-set checks pass). Call {@link #tick()} every server tick
 * to clean up stale records.
 */
public class DrawbackManager {

    /** Maximum ability activations allowed within the sliding window before Overheat triggers. */
    private static final int MAX_USES_BEFORE_OVERHEAT = 3;

    /** Sliding window length in milliseconds (60 seconds). */
    private static final long WINDOW_MS = 60_000L;

    /** Duration of each Overheat status effect in ticks (10 seconds × 20 ticks/s). */
    private static final int OVERHEAT_DURATION_TICKS = 200;

    /**
     * Per-player queue of timestamps (ms) for recent ability activations.
     * Entries older than {@link #WINDOW_MS} are pruned on every {@link #tick()} call
     * and on every {@link #recordUse(ServerPlayer)} call.
     */
    private static final Map<UUID, Deque<Long>> usageTimes = new HashMap<>();

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Records one ability activation for the given player and applies the
     * Overheat drawback if the usage threshold has been exceeded.
     *
     * @param player the server-side player who just activated their ability
     */
    public static void recordUse(ServerPlayer player) {
        UUID uuid = player.getUUID();
        long now = System.currentTimeMillis();

        Deque<Long> times = usageTimes.computeIfAbsent(uuid, k -> new ArrayDeque<>());

        // Prune entries outside the window before adding the new one
        pruneOld(times, now);

        times.addLast(now);

        if (times.size() > MAX_USES_BEFORE_OVERHEAT) {
            applyOverheat(player);
        }
    }

    /**
     * Cleans up stale usage records for all tracked players.
     * Should be called once per server tick (or at least once per second).
     */
    public static void tick() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Deque<Long>>> it = usageTimes.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Deque<Long>> entry = it.next();
            pruneOld(entry.getValue(), now);
            if (entry.getValue().isEmpty()) {
                it.remove();
            }
        }
    }

    /**
     * Removes all usage history for a player (e.g. on disconnect).
     *
     * @param uuid the player's UUID
     */
    public static void clearPlayer(UUID uuid) {
        usageTimes.remove(uuid);
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private static void pruneOld(Deque<Long> times, long now) {
        while (!times.isEmpty() && now - times.peekFirst() > WINDOW_MS) {
            times.pollFirst();
        }
    }

    private static void applyOverheat(ServerPlayer player) {
        // Mining Fatigue II
        player.addEffect(new MobEffectInstance(
            MobEffects.MINING_FATIGUE, OVERHEAT_DURATION_TICKS, 1, false, true, true));

        // Slowness II
        player.addEffect(new MobEffectInstance(
            MobEffects.SLOWNESS, OVERHEAT_DURATION_TICKS, 1, false, true, true));

        // Weakness I
        player.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS, OVERHEAT_DURATION_TICKS, 0, false, true, true));

        player.sendSystemMessage(
            Component.literal("§cYour power overheats! You feel weakened...")
        );
    }
}
