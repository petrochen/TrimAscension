package com.trimascension.combo.impl;

import com.trimascension.combo.ComboClass;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;

public class InfernalBerserkerCombo extends ComboClass {

    @Override
    public String getRequiredColor() {
        return "gold";
    }

    @Override
    public String getRequiredTrim() {
        return "host";
    }

    @Override
    public String getComboName() {
        return "Infernal Berserker";
    }

    @Override
    public void applyComboEffects(ServerPlayer player) {
        float maxHealth     = player.getMaxHealth();
        float currentHealth = player.getHealth();
        float healthPercent = currentHealth / maxHealth;

        // Strength scales with missing health:
        //   > 50 % HP  -> Strength I  (amplifier 0)
        //   < 50 % HP  -> Strength II (amplifier 1)
        //   < 25 % HP  -> Strength III (amplifier 2)
        int strengthAmp;
        if (healthPercent < 0.25f) {
            strengthAmp = 2;   // Strength III
        } else if (healthPercent < 0.50f) {
            strengthAmp = 1;   // Strength II
        } else {
            strengthAmp = 0;   // Strength I
        }

        player.addEffect(new MobEffectInstance(
                MobEffects.STRENGTH,
                40, strengthAmp,
                false, false
        ));

        // Fire Resistance — always active
        player.addEffect(new MobEffectInstance(
                MobEffects.FIRE_RESISTANCE,
                40, 0,
                false, false
        ));

        // Drawback: Hunger III — rapid hunger drain
        // Amplifier 2 = Hunger III (level 3)
        player.addEffect(new MobEffectInstance(
                MobEffects.HUNGER,
                40, 2,
                false, false
        ));
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.STRENGTH);
        player.removeEffect(MobEffects.FIRE_RESISTANCE);
        player.removeEffect(MobEffects.HUNGER);
    }
}
