package com.trimascension.passive.impl;

import com.trimascension.passive.PassiveAbility;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class ResinPassive extends PassiveAbility {

    private static final double STICKY_AURA_RADIUS = 5.0;

    @Override
    public void applyTick(ServerPlayer player) {
        // 1. Poison Immunity — remove Poison if the player has it
        if (player.hasEffect(MobEffects.POISON)) {
            player.removeEffect(MobEffects.POISON);
        }

        // 2. Resistance I for the player — passive toughness
        player.addEffect(new MobEffectInstance(
                MobEffects.RESISTANCE,
                40,    // duration: 40 ticks (2 seconds)
                0,     // amplifier: Resistance I
                false, // ambient
                false  // show particles
        ));

        // 3. Sticky Aura — apply Slowness I to all living entities within 5 blocks
        ServerLevel world = (ServerLevel) player.level();
        AABB searchBox = player.getBoundingBox().inflate(STICKY_AURA_RADIUS);
        List<Entity> nearbyEntities = world.getEntities(player, searchBox);

        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity living && !(entity instanceof ServerPlayer)) {
                living.addEffect(new MobEffectInstance(
                        MobEffects.SLOWNESS,
                        40,    // duration: 40 ticks (2 seconds)
                        0,     // amplifier: Slowness I
                        false, // ambient
                        false  // show particles
                ));
            }
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.RESISTANCE);
        // Note: We intentionally do NOT remove Slowness from nearby mobs on removal,
        // as those effects will expire naturally after 40 ticks (2 seconds).
    }

    @Override
    public String getColorId() {
        return "resin";
    }

    @Override
    public String getDisplayName() {
        return "Resin Grip";
    }
}
