package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class HostBoss extends TrimBoss {

    public HostBoss() {
        super("host", "Blaze King", EntityType.BLAZE);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(300.0);
        }
        boss.setHealth(300.0f);

        // Fire Resistance
        boss.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }
}
