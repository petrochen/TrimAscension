package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;

public class CopperPassive extends PassiveAbility {

    // Track how many ticks the player has continuously worn this passive.
    // Speed amplifier increases in stages:
    //   0 –  600 ticks (0–30 s)  → Speed I  (amplifier 0)
    //   600 – 1200 ticks (30–60 s) → Speed II (amplifier 1)
    //   1200+ ticks (60 s+)        → Speed III (amplifier 2)
    private int activeTicks = 0;
    private static final int TIER_1 = 600;
    private static final int TIER_2 = 1200;

    @Override
    public void applyTick(ServerPlayer player) {
        activeTicks++;

        int amplifier;
        if (activeTicks >= TIER_2) {
            amplifier = 2; // Speed III
        } else if (activeTicks >= TIER_1) {
            amplifier = 1; // Speed II
        } else {
            amplifier = 0; // Speed I
        }

        player.addEffect(new MobEffectInstance(
                MobEffects.SPEED,
                40,        // duration: 40 ticks (2 seconds)
                amplifier, // increases over time
                false,     // ambient
                false      // show particles
        ));
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.SPEED);
        activeTicks = 0;
    }

    @Override
    public String getColorId() {
        return "copper";
    }

    @Override
    public String getDisplayName() {
        return "Copper Momentum";
    }
}
