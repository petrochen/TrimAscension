package com.trimascension.event;

import com.trimascension.combo.ComboClass;
import com.trimascension.combo.ComboRegistry;
import com.trimascension.core.ArmorSetDetector;
import com.trimascension.core.DrawbackManager;
import com.trimascension.core.EffectManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class TickHandler {
    private static int tickCounter = 0;
    private static final Map<UUID, String> lastColor = new HashMap<>();
    private static final Map<UUID, String> lastCombo = new HashMap<>();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;

            // Tick drawback manager every server tick to prune stale records
            DrawbackManager.tick();

            if (tickCounter % 20 != 0) return; // Run every second

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                Optional<String> color = ArmorSetDetector.detectArmorColor(player);
                Optional<String> trim = ArmorSetDetector.detectFullTrimSet(player);

                // Handle passives
                String currentColor = color.orElse(null);
                String previousColor = lastColor.get(player.getUUID());
                if (!Objects.equals(currentColor, previousColor)) {
                    EffectManager.removeAllPassives(player);
                    lastColor.put(player.getUUID(), currentColor);
                }
                if (currentColor != null) {
                    EffectManager.applyPassives(player);
                }

                // Handle combos
                String comboKey = currentColor != null && trim.isPresent()
                    ? currentColor + "+" + trim.get() : null;
                String previousCombo = lastCombo.get(player.getUUID());
                if (!Objects.equals(comboKey, previousCombo)) {
                    // Remove old combo
                    if (previousCombo != null) {
                        String[] parts = previousCombo.split("\\+");
                        ComboClass oldCombo = ComboRegistry.findCombo(parts[0], parts[1]);
                        if (oldCombo != null) oldCombo.onRemove(player);
                    }
                    lastCombo.put(player.getUUID(), comboKey);
                }
                if (comboKey != null) {
                    ComboClass combo = ComboRegistry.findCombo(currentColor, trim.get());
                    if (combo != null) combo.applyComboEffects(player);
                }
            }
        });
    }
}
