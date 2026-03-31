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

public class RibAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 center = player.position();
        double radius = 6.0;

        // Apply Wither II to all entities within 6 blocks for 5 seconds (100 ticks)
        AABB searchBox = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        List<Entity> nearby = world.getEntities(player, searchBox);

        for (Entity entity : nearby) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (target.position().distanceTo(center) > radius) continue;

            // Wither II, amplifier 1 = level II, 100 ticks = 5 seconds
            target.addEffect(new MobEffectInstance(
                    MobEffects.WITHER, 100, 1, false, true));
        }

        // SOUL_FIRE_FLAME particles in sphere
        ParticleHelper.spawnSphere(world, center.add(0, 1.0, 0), 2.5, 30, ParticleTypes.SOUL_FIRE_FLAME);

        // Dark/wither particles in a sphere around the player
        for (int i = 0; i < 40; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.acos(2 * Math.random() - 1);
            double r = 2.5 * Math.cbrt(Math.random());
            double px = center.x + r * Math.sin(phi) * Math.cos(theta);
            double py = center.y + 1.0 + r * Math.cos(phi);
            double pz = center.z + r * Math.sin(phi) * Math.sin(theta);
            world.sendParticles(ParticleTypes.SQUID_INK,
                    px, py, pz, 1, 0.0, 0.0, 0.0, 0.05);
        }
    }

    @Override
    public int getCooldownTicks() {
        return 240;
    }

    @Override
    public String getTrimId() {
        return "rib";
    }

    @Override
    public String getDisplayName() {
        return "Wither Pulse";
    }
}
