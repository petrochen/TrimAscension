package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TideAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.DOLPHIN_SPLASH, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 center = player.position();
        double radius = 8.0;

        // AOE knockback all entities within 8 blocks
        AABB searchBox = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        List<Entity> nearby = world.getEntities(player, searchBox);

        for (Entity entity : nearby) {
            if (!(entity instanceof LivingEntity target)) continue;
            double dist = target.position().distanceTo(center);
            if (dist > radius) continue;

            // Direction away from player
            Vec3 dir = target.position().subtract(center).normalize();
            double strength = 1.5 * (1.0 - dist / radius); // stronger at center
            target.push(dir.x * strength, 0.4 + strength * 0.3, dir.z * strength);
            target.hurtMarked = true;
        }

        // Dolphin's Grace for 5 seconds (100 ticks), amplifier 0 = level I
        player.addEffect(new MobEffectInstance(
                MobEffects.DOLPHINS_GRACE, 100, 0, false, true));

        // SPLASH + BUBBLE particles in a ring around player
        ParticleHelper.spawnRing(world, center.add(0, 0.1, 0), radius * 0.5, 24, ParticleTypes.SPLASH);
        ParticleHelper.spawnRing(world, center.add(0, 0.5, 0), radius * 0.5, 24, ParticleTypes.BUBBLE);
    }

    @Override
    public int getCooldownTicks() {
        return 160;
    }

    @Override
    public String getTrimId() {
        return "tide";
    }

    @Override
    public String getDisplayName() {
        return "Water Surge";
    }
}
