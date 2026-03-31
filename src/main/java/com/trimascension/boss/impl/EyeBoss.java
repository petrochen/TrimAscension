package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class EyeBoss extends TrimBoss {

    public EyeBoss() {
        super("eye", "The Watcher", EntityType.GUARDIAN);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        // Set max health to 300 HP (150 hearts)
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(300.0);
        }
        boss.setHealth(300.0f);

        // Speed II
        boss.addEffect(new MobEffectInstance(MobEffects.SPEED, Integer.MAX_VALUE, 1, false, false));
        // Strength II
        boss.addEffect(new MobEffectInstance(MobEffects.STRENGTH, Integer.MAX_VALUE, 1, false, false));
    }
}
