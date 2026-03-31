package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;

public class EmeraldPassive extends PassiveAbility {

    @Override
    public void applyTick(ServerPlayer player) {
        // Regeneration I — refreshed every 20 ticks, duration 40 so it never drops
        player.addEffect(new MobEffectInstance(
                MobEffects.REGENERATION,
                40,    // duration: 40 ticks (2 seconds)
                0,     // amplifier: Regeneration I
                false, // ambient
                false  // show particles
        ));
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.REGENERATION);
    }

    @Override
    public String getColorId() {
        return "emerald";
    }

    @Override
    public String getDisplayName() {
        return "Emerald Vitality";
    }
}
