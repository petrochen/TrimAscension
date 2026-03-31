package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

public class BoltAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 start = player.position();
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 end = start.add(direction.scale(10.0));

        // Damage entities within 2 blocks of the path
        AABB pathBox = new AABB(start, end).inflate(2.0);
        List<Entity> candidates = world.getEntities(player, pathBox);

        for (Entity entity : candidates) {
            if (!(entity instanceof LivingEntity target)) continue;
            Vec3 entityPos = target.position();
            double dist = distanceToSegment(entityPos, start, end);
            if (dist <= 2.0) {
                target.hurtServer(world, world.damageSources().playerAttack(player), 8.0f);
            }
        }

        // ELECTRIC_SPARK particles along dash path
        ParticleHelper.spawnBeam(world, start, end, 20, ParticleTypes.ELECTRIC_SPARK);

        // Teleport player to destination
        player.teleportTo(world, end.x, end.y, end.z,
                Set.of(), player.getYRot(), player.getXRot(), false);

        // Summon lightning bolt at destination
        net.minecraft.world.entity.LightningBolt lightning =
                EntityType.LIGHTNING_BOLT.create(world, EntitySpawnReason.COMMAND);
        if (lightning != null) {
            lightning.setPos(end.x, end.y, end.z);
            lightning.setCause(player);
            world.addFreshEntity(lightning);
        }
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
        return "bolt";
    }

    @Override
    public String getDisplayName() {
        return "Overdrive Dash";
    }
}
