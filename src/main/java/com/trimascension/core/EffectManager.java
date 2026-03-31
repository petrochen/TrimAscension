package com.trimascension.core;

import com.trimascension.passive.PassiveAbility;
import com.trimascension.passive.PassiveRegistry;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class EffectManager {

    public static void applyPassives(ServerPlayer player) {
        Optional<String> color = ArmorSetDetector.detectArmorColor(player);
        if (color.isPresent()) {
            PassiveAbility passive = PassiveRegistry.getPassive(color.get());
            if (passive != null) {
                passive.applyTick(player);
            }
        }
    }

    public static void removeAllPassives(ServerPlayer player) {
        for (PassiveAbility passive : PassiveRegistry.getAll()) {
            passive.onRemove(player);
        }
    }
}
