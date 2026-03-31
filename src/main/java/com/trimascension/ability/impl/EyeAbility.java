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

public class EyeAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        Vec3 end = start.add(direction.scale(20.0));

        // Spawn end_rod particles along the beam
        int steps = 40;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 pos = start.lerp(end, t);
            world.sendParticles(ParticleTypes.END_ROD,
                    pos.x, pos.y, pos.z,
                    1, 0.0, 0.0, 0.0, 0.0);
        }

        // Find entities along the ray using an expanding box and check intersection
        AABB searchBox = new AABB(start, end).inflate(1.0);
        List<Entity> candidates = world.getEntities(player, searchBox);

        for (Entity candidate : candidates) {
            if (!(candidate instanceof LivingEntity target)) continue;
            // Check if the entity's bounding box intersects the ray
            AABB entityBox = target.getBoundingBox().inflate(0.3);
            if (entityBox.clip(start, end).isPresent()) {
                target.hurtServer(world, world.damageSources().magic(), 12.0f); // 6 hearts = 12 HP
            }
        }
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "eye";
    }

    @Override
    public String getDisplayName() {
        return "Laser Beam";
    }
}
