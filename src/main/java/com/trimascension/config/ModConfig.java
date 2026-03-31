package com.trimascension.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import com.trimascension.TrimAscension;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ModConfig {

    // --- Public static fields (live values used at runtime) ---
    public static double COOLDOWN_MULTIPLIER = 1.0;
    public static double ABILITY_DAMAGE_MULTIPLIER = 1.0;
    public static boolean PASSIVE_EFFECT_ENABLED = true;
    public static boolean BOSS_LOCK_ENABLED = true;
    public static Map<String, Double> TRIM_COOLDOWN_OVERRIDES = new HashMap<>();

    // --- Config file path (relative to game run directory) ---
    private static final String CONFIG_FILE_NAME = "config/trim_ascension.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // --- Internal data class that mirrors the JSON structure ---
    private static class ConfigData {
        @SerializedName("cooldown_multiplier")
        double cooldownMultiplier = 1.0;

        @SerializedName("ability_damage_multiplier")
        double abilityDamageMultiplier = 1.0;

        @SerializedName("passive_effect_enabled")
        boolean passiveEffectEnabled = true;

        @SerializedName("boss_lock_enabled")
        boolean bossLockEnabled = true;

        @SerializedName("trim_cooldown_overrides")
        Map<String, Double> trimCooldownOverrides = new HashMap<>();
    }

    public static void init() {
        // Resolve config path relative to the current working directory (game root)
        Path configPath = Path.of(CONFIG_FILE_NAME);

        if (Files.exists(configPath)) {
            load(configPath);
        } else {
            saveDefaults(configPath);
        }

        TrimAscension.LOGGER.info(
            "Trim Ascension: Config loaded — cooldownMultiplier={}, damageMult={}, passiveEnabled={}, bossLock={}",
            COOLDOWN_MULTIPLIER, ABILITY_DAMAGE_MULTIPLIER, PASSIVE_EFFECT_ENABLED, BOSS_LOCK_ENABLED
        );
    }

    private static void load(Path path) {
        try (Reader reader = Files.newBufferedReader(path)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data == null) {
                TrimAscension.LOGGER.warn("Trim Ascension: config file was empty, using defaults.");
                return;
            }
            COOLDOWN_MULTIPLIER = data.cooldownMultiplier;
            ABILITY_DAMAGE_MULTIPLIER = data.abilityDamageMultiplier;
            PASSIVE_EFFECT_ENABLED = data.passiveEffectEnabled;
            BOSS_LOCK_ENABLED = data.bossLockEnabled;
            TRIM_COOLDOWN_OVERRIDES = data.trimCooldownOverrides != null
                ? data.trimCooldownOverrides
                : new HashMap<>();
        } catch (IOException e) {
            TrimAscension.LOGGER.error("Trim Ascension: failed to read config file: {}", e.getMessage());
        }
    }

    private static void saveDefaults(Path path) {
        try {
            // Ensure the config directory exists
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            ConfigData defaults = new ConfigData();
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(defaults, writer);
            }
            TrimAscension.LOGGER.info("Trim Ascension: created default config at {}", path.toAbsolutePath());
        } catch (IOException e) {
            TrimAscension.LOGGER.error("Trim Ascension: failed to write default config: {}", e.getMessage());
        }
    }

    /** Persist the current in-memory values back to disk. */
    public static void save() {
        Path configPath = Path.of(CONFIG_FILE_NAME);
        ConfigData data = new ConfigData();
        data.cooldownMultiplier = COOLDOWN_MULTIPLIER;
        data.abilityDamageMultiplier = ABILITY_DAMAGE_MULTIPLIER;
        data.passiveEffectEnabled = PASSIVE_EFFECT_ENABLED;
        data.bossLockEnabled = BOSS_LOCK_ENABLED;
        data.trimCooldownOverrides = TRIM_COOLDOWN_OVERRIDES;

        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            TrimAscension.LOGGER.error("Trim Ascension: failed to save config: {}", e.getMessage());
        }
    }
}
