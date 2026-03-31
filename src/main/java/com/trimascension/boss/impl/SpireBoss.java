package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class SpireBoss extends TrimBoss {

    public SpireBoss() {
        super("spire", "Frost Titan", EntityType.STRAY);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(280.0);
        }
        boss.setHealth(280.0f);

        // Slowness aura applied to self as a visual (boss itself moves normally due to internal logic)
        boss.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, Integer.MAX_VALUE, 0, false, false));
    }
}
