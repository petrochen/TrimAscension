package com.trimascension.passive;

import com.trimascension.passive.impl.AmethystPassive;
import com.trimascension.passive.impl.CopperPassive;
import com.trimascension.passive.impl.EmeraldPassive;
import com.trimascension.passive.impl.GoldPassive;
import com.trimascension.passive.impl.IronPassive;
import com.trimascension.passive.impl.LapisPassive;
import com.trimascension.passive.impl.NetheritePassive;
import com.trimascension.passive.impl.RedstonePassive;
import com.trimascension.passive.impl.ResinPassive;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class PassiveRegistry {
    private static final Map<String, PassiveAbility> passives = new HashMap<>();

    public static void init() {
        register(new RedstonePassive());
        register(new LapisPassive());
        register(new EmeraldPassive());
        register(new GoldPassive());
        register(new NetheritePassive());
        register(new IronPassive());
        register(new CopperPassive());
        register(new AmethystPassive());
        register(new ResinPassive());

        // Register event listeners for passives that need them
        AmethystPassive.registerListeners();
    }

    public static void register(PassiveAbility passive) {
        passives.put(passive.getColorId(), passive);
    }

    public static PassiveAbility getPassive(String colorId) {
        return passives.get(colorId);
    }

    public static Collection<PassiveAbility> getAll() {
        return passives.values();
    }
}
