package com.trimascension.combo.impl;

import com.trimascension.TrimAscension;
import com.trimascension.combo.ComboClass;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;

public class ImmortalWardenCombo extends ComboClass {

    // Stable UUID-like identifier for the knockback-resistance modifier so we
    // can add/remove it without duplicating entries.
    private static final Identifier KNOCKBACK_MODIFIER_ID =
            TrimAscension.id("immortal_warden_knockback");

    @Override
    public String getRequiredColor() {
        return "netherite";
    }

    @Override
    public String getRequiredTrim() {
        return "ward";
    }

    @Override
    public String getComboName() {
        return "Immortal Warden";
    }

    @Override
    public void applyComboEffects(ServerPlayer player) {
        float maxHealth = player.getMaxHealth();
        float currentHealth = player.getHealth();
        float healthPercent = currentHealth / maxHealth;

        // Resistance III when below 30 % HP
        if (healthPercent < 0.30f) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.RESISTANCE,
                    40, 2,   // Resistance III (amplifier 2 = level 3)
                    false, false
            ));
        } else {
            player.removeEffect(MobEffects.RESISTANCE);
        }

        // Absorption I — always
        player.addEffect(new MobEffectInstance(
                MobEffects.ABSORPTION,
                40, 0,   // Absorption I
                false, false
        ));

        // Permanent Slowness II drawback
        player.addEffect(new MobEffectInstance(
                MobEffects.SLOWNESS,
                40, 1,   // Slowness II
                false, false
        ));

        // Knockback resistance via attribute modifier (full knockback immunity = 1.0)
        var knockbackAttr = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockbackAttr != null && !knockbackAttr.hasModifier(KNOCKBACK_MODIFIER_ID)) {
            knockbackAttr.addPermanentModifier(new AttributeModifier(
                    KNOCKBACK_MODIFIER_ID,
                    1.0,  // 100 % knockback resistance
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.RESISTANCE);
        player.removeEffect(MobEffects.ABSORPTION);
        player.removeEffect(MobEffects.SLOWNESS);

        // Remove the knockback resistance modifier
        var knockbackAttr = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockbackAttr != null) {
            knockbackAttr.removeModifier(KNOCKBACK_MODIFIER_ID);
        }
    }
}
