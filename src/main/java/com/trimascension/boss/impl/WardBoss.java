package com.trimascension.boss.impl;

import com.trimascension.boss.TrimBoss;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class WardBoss extends TrimBoss {

    public WardBoss() {
        super("ward", "Deep Warden", EntityType.WARDEN);
    }

    @Override
    public void customizeBoss(LivingEntity boss) {
        var maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(500.0);
        }
        boss.setHealth(500.0f);
        // Warden is already extremely powerful — no extra effects needed
    }
}
