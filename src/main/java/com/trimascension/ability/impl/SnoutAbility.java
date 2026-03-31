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
import java.util.Set;

public class SnoutAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ATTACK, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 start = player.position();
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 end = start.add(direction.scale(8.0));

        // Damage entities along the path (within 3 blocks of each step)
        AABB pathBox = new AABB(start, end).inflate(3.0);
        List<Entity> candidates = world.getEntities(player, pathBox);

        for (Entity entity : candidates) {
            if (!(entity instanceof LivingEntity target)) continue;
            // Check proximity to the path line
            Vec3 entityPos = target.position();
            double dist = distanceToSegment(entityPos, start, end);
            if (dist <= 3.0) {
                target.hurtServer(world, world.damageSources().playerAttack(player), 8.0f);
            }
        }

        // FLAME trail along charge path
        ParticleHelper.spawnBeam(world, start, end, 20, ParticleTypes.FLAME);

        // Teleport player forward 8 blocks
        player.teleportTo(world, end.x, end.y, end.z,
                Set.of(), player.getYRot(), player.getXRot(), false);

        // Strength II for 3 seconds (60 ticks), amplifier 1 = level II
        player.addEffect(new MobEffectInstance(
                MobEffects.STRENGTH, 60, 1, false, true));
    }

    /**
     * Computes the minimum distance from point p to line segment (a, b).
     */
    private double distanceToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        Vec3 ap = p.subtract(a);
        double t = ap.dot(ab) / ab.dot(ab);
        t = Math.max(0, Math.min(1, t));
        Vec3 closest = a.add(ab.scale(t));
        return p.distanceTo(closest);
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "snout";
    }

    @Override
    public String getDisplayName() {
        return "Berserk Charge";
    }
}
