package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class DuneBoss extends TrimBoss {

    public DuneBoss() {
        super("dune", "Sand Revenant", EntityType.HUSK);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(300.0);
        }
        boss.setHealth(300.0f);

        // Speed I
        boss.addEffect(new MobEffectInstance(MobEffects.SPEED, Integer.MAX_VALUE, 0, false, false));
        // Invisibility
        boss.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
    }
}
