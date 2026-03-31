package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class TideBoss extends TrimBoss {

    public TideBoss() {
        super("tide", "Leviathan Core", EntityType.ELDER_GUARDIAN);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(350.0);
        }
        boss.setHealth(350.0f);

        // Water Breathing
        boss.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, Integer.MAX_VALUE, 0, false, false));
    }
}
