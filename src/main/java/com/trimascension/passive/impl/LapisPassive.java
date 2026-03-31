package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;

public class LapisPassive extends PassiveAbility {

    // Track how many ticks the player has had this passive, for periodic XP boost
    private int tickCounter = 0;
    // Give a small XP boost every 200 ticks (10 seconds) as a proxy for 20% XP gain
    private static final int XP_BOOST_INTERVAL = 200;
    private static final int XP_BOOST_AMOUNT = 2;

    @Override
    public void applyTick(ServerPlayer player) {
        // Night Vision with 400-tick duration so it never flickers between refreshes
        player.addEffect(new MobEffectInstance(
                MobEffects.NIGHT_VISION,
                400,   // duration: 400 ticks (20 seconds) — well above the 20-tick refresh
                0,     // amplifier: level I
                false, // ambient
                false  // show particles
        ));

        // Periodic XP boost (simulates ~20% more XP over time)
        tickCounter++;
        if (tickCounter >= XP_BOOST_INTERVAL) {
            tickCounter = 0;
            player.giveExperiencePoints(XP_BOOST_AMOUNT);
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.NIGHT_VISION);
        tickCounter = 0;
    }

    @Override
    public String getColorId() {
        return "lapis";
    }

    @Override
    public String getDisplayName() {
        return "Lapis Insight";
    }
}
