package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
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

public class WardAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 end = start.add(direction.scale(15.0));

        // Spawn sonic boom visual particles along the path
        int steps = 30;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 pos = start.lerp(end, t);
            world.sendParticles(ParticleTypes.SONIC_BOOM,
                    pos.x, pos.y, pos.z,
                    1, 0.0, 0.0, 0.0, 0.0);
        }

        // Find first entity hit along the ray
        AABB searchBox = new AABB(start, end).inflate(1.5);
        List<Entity> candidates = world.getEntities(player, searchBox);

        LivingEntity firstHit = null;
        double closestDist = Double.MAX_VALUE;

        for (Entity candidate : candidates) {
            if (!(candidate instanceof LivingEntity target)) continue;
            AABB entityBox = target.getBoundingBox().inflate(0.3);
            if (entityBox.clip(start, end).isPresent()) {
                double dist = target.position().distanceTo(player.position());
                if (dist < closestDist) {
                    closestDist = dist;
                    firstHit = target;
                }
            }
        }

        if (firstHit != null) {
            // Deal 10 damage ignoring armor using OUT_OF_WORLD (bypasses armor)
            firstHit.hurtServer(world, world.damageSources().fellOutOfWorld(), 20.0f); // 10 hearts = 20 HP
            // SONIC_BOOM particle burst at impact point
            Vec3 hitPos = firstHit.position();
            world.sendParticles(ParticleTypes.SONIC_BOOM, hitPos.x, hitPos.y + 1.0, hitPos.z, 5, 0.3, 0.3, 0.3, 0.0);
        }
    }

    @Override
    public int getCooldownTicks() {
        return 500;
    }

    @Override
    public String getTrimId() {
        return "ward";
    }

    @Override
    public String getDisplayName() {
        return "Sonic Boom";
    }
}
