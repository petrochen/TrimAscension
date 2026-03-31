package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class SilenceBoss extends TrimBoss {

    public SilenceBoss() {
        super("silence", "The Void Stalker", EntityType.ENDERMAN);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(280.0);
        }
        boss.setHealth(280.0f);

        // Invisibility
        boss.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        // Speed I
        boss.addEffect(new MobEffectInstance(MobEffects.SPEED, Integer.MAX_VALUE, 0, false, false));
    }
}
