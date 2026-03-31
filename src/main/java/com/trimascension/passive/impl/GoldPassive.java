package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;

public class GoldPassive extends PassiveAbility {

    @Override
    public void applyTick(ServerPlayer player) {
        // Luck I — simulates a ~10% loot drop bonus via the Luck attribute
        // Piglins already ignore players wearing gold armor natively in MC
        player.addEffect(new MobEffectInstance(
                MobEffects.LUCK,
                40,    // duration: 40 ticks (2 seconds)
                0,     // amplifier: Luck I
                false, // ambient
                false  // show particles
        ));
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.LUCK);
    }

    @Override
    public String getColorId() {
        return "gold";
    }

    @Override
    public String getDisplayName() {
        return "Gold Fortune";
    }
}
