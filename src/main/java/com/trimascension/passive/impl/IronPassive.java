package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;

public class IronPassive extends PassiveAbility {

    // Stable identifier for the knockback resistance attribute modifier
    private static final Identifier KBR_MODIFIER_ID =
            Identifier.fromNamespaceAndPath("trimascension", "iron_passive_kbr");

    // 40% knockback resistance (range 0.0–1.0 maps to 0–100%)
    private static final double KBR_VALUE = 0.4;

    @Override
    public void applyTick(ServerPlayer player) {
        // Resistance I — 10% damage reduction from all sources
        player.addEffect(new MobEffectInstance(
                MobEffects.RESISTANCE,
                40,    // duration: 40 ticks (2 seconds)
                0,     // amplifier: Resistance I
                false, // ambient
                false  // show particles
        ));

        // Knockback Resistance attribute modifier — applied once, kept while active
        var kbrAttribute = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbrAttribute != null && kbrAttribute.getModifier(KBR_MODIFIER_ID) == null) {
            kbrAttribute.addTransientModifier(new AttributeModifier(
                    KBR_MODIFIER_ID,
                    KBR_VALUE,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.RESISTANCE);

        // Remove the knockback resistance modifier
        var kbrAttribute = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbrAttribute != null) {
            kbrAttribute.removeModifier(KBR_MODIFIER_ID);
        }
    }

    @Override
    public String getColorId() {
        return "iron";
    }

    @Override
    public String getDisplayName() {
        return "Iron Fortitude";
    }
}
