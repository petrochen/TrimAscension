package com.trimascension.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class ParticleHelper {

    // Ring of particles around a position
    public static void spawnRing(ServerLevel world, Vec3 center, double radius, int count, ParticleOptions particle) {
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);
            world.sendParticles(particle, x, center.y, z, 1, 0, 0, 0, 0);
        }
    }

    // Beam of particles from start to end
    public static void spawnBeam(ServerLevel world, Vec3 start, Vec3 end, int density, ParticleOptions particle) {
        Vec3 direction = end.subtract(start);
        double length = direction.length();
        Vec3 step = direction.normalize().scale(length / density);
        Vec3 current = start;
        for (int i = 0; i < density; i++) {
            world.sendParticles(particle, current.x, current.y, current.z, 1, 0, 0, 0, 0);
            current = current.add(step);
        }
    }

    // Sphere of particles
    public static void spawnSphere(ServerLevel world, Vec3 center, double radius, int count, ParticleOptions particle) {
        for (int i = 0; i < count; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.acos(2 * Math.random() - 1);
            double x = center.x + radius * Math.sin(phi) * Math.cos(theta);
            double y = center.y + radius * Math.sin(phi) * Math.sin(theta);
            double z = center.z + radius * Math.cos(phi);
            world.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    // Spiral effect
    public static void spawnSpiral(ServerLevel world, Vec3 center, double radius, double height, int count, ParticleOptions particle) {
        for (int i = 0; i < count; i++) {
            double angle = 4 * Math.PI * i / count;
            double y = center.y + (height * i / count);
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);
            world.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    // Explosion burst
    public static void spawnBurst(ServerLevel world, Vec3 center, int count, ParticleOptions particle) {
        world.sendParticles(particle, center.x, center.y, center.z, count, 0.5, 0.5, 0.5, 0.1);
    }
}
