package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class HostAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 center = player.position();
        double radius = 6.0;

        // Spawn flame particles in a ring around the player
        int particleCount = 32;
        for (int i = 0; i < particleCount; i++) {
            double angle = (2 * Math.PI * i) / particleCount;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.sendParticles(ParticleTypes.FLAME,
                    x, center.y + 0.5, z,
                    3, 0.1, 0.2, 0.1, 0.05);
        }

        // LAVA particles ring
        ParticleHelper.spawnRing(world, center.add(0, 0.3, 0), radius * 0.7, 20, ParticleTypes.LAVA);

        // Set all entities on fire and deal 6 fire damage
        AABB searchBox = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        List<Entity> nearby = world.getEntities(player, searchBox);

        for (Entity entity : nearby) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (target.position().distanceTo(center) > radius) continue;

            // Set on fire for 5 seconds (100 ticks)
            target.igniteForSeconds(5);
            // Deal 6 fire damage (3 hearts)
            target.hurtServer(world, world.damageSources().inFire(), 6.0f);
        }
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "host";
    }

    @Override
    public String getDisplayName() {
        return "Fire Nova";
    }
}
