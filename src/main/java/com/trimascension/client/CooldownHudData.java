package com.trimascension.client;

public class CooldownHudData {
    private static String currentAbilityName = "";
    private static long cooldownEndTime = 0L;
    private static long totalCooldownMs = 0L;

    public static void setCooldown(String name, int ticks) {
        currentAbilityName = name;
        totalCooldownMs = ticks * 50L;
        cooldownEndTime = System.currentTimeMillis() + totalCooldownMs;
    }

    public static long getRemainingMs() {
        if (cooldownEndTime == 0L) return 0L;
        return Math.max(0L, cooldownEndTime - System.currentTimeMillis());
    }

    /**
     * Returns a value from 1.0 (just activated, full cooldown) to 0.0 (cooldown finished).
     */
    public static double getProgress() {
        if (totalCooldownMs <= 0L) return 0.0;
        long remaining = getRemainingMs();
        return (double) remaining / (double) totalCooldownMs;
    }

    public static boolean isActive() {
        return getRemainingMs() > 0L;
    }

    public static String getCurrentAbilityName() {
        return currentAbilityName;
    }
}
