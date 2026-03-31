package com.trimascension.combo.impl;

import com.trimascension.combo.ComboClass;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

public class StormbringerCombo extends ComboClass {

    @Override
    public String getRequiredColor() {
        return "copper";
    }

    @Override
    public String getRequiredTrim() {
        return "tide";
    }

    @Override
    public String getComboName() {
        return "Stormbringer";
    }

    @Override
    public void applyComboEffects(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        boolean raining = world.isRaining();
        boolean inWater = player.isUnderWater() || player.isInWater();

        // Speed II when it is raining
        if (raining) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.SPEED,
                    40, 1,   // Speed II
                    false, false
            ));
        } else {
            player.removeEffect(MobEffects.SPEED);
        }

        // Lightning-on-hit simulation: grant a short burst of Strength I + Speed I
        // to represent the storm-charged strike bonus.  Because applyComboEffects is
        // called every 20 ticks we keep the buff cycling at 40-tick intervals so it
        // stays active as long as the player is in combat during rain.
        if (raining) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.STRENGTH,
                    40, 0,   // Strength I
                    false, false
            ));
        } else {
            player.removeEffect(MobEffects.STRENGTH);
        }

        // Drawback: Weakness I when in water
        if (inWater) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS,
                    40, 0,   // Weakness I
                    false, false
            ));
        } else {
            player.removeEffect(MobEffects.WEAKNESS);
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.SPEED);
        player.removeEffect(MobEffects.STRENGTH);
        player.removeEffect(MobEffects.WEAKNESS);
    }
}
