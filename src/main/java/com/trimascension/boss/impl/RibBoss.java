package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class RibBoss extends TrimBoss {

    public RibBoss() {
        super("rib", "Wither Remnant", EntityType.WITHER_SKELETON);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(300.0);
        }
        boss.setHealth(300.0f);

        // Wither effect on self (for visual, level 0 so it's not lethal to itself)
        boss.addEffect(new MobEffectInstance(MobEffects.WITHER, Integer.MAX_VALUE, 0, false, false));
        // Fire Resistance
        boss.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }
}
