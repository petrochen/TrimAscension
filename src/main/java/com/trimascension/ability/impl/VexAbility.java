package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Random;

public class VexAbility extends TrimAbility {

    private static final Random RANDOM = new Random();

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.VEX_CHARGE, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 pos = player.position();

        // Find nearest hostile mob for vex targeting
        AABB searchBox = AABB.ofSize(pos, 32, 32, 32);
        List<Monster> hostiles = world.getEntitiesOfClass(Monster.class, searchBox, e -> true);
        LivingEntity target = hostiles.stream()
                .min((a, b) -> Double.compare(
                        a.position().distanceTo(pos),
                        b.position().distanceTo(pos)))
                .orElse(null);

        for (int i = 0; i < 3; i++) {
            Vex vex = EntityType.VEX.create(world, EntitySpawnReason.COMMAND);
            if (vex == null) continue;

            double offsetX = (RANDOM.nextDouble() - 0.5) * 3.0;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 3.0;
            double spawnX = pos.x + offsetX;
            double spawnZ = pos.z + offsetZ;
            vex.setPos(spawnX, pos.y + 1.0, spawnZ);

            if (target != null) {
                vex.setTarget(target);
            }

            world.addFreshEntity(vex);

            // WITCH particles at summon location
            world.sendParticles(ParticleTypes.WITCH, spawnX, pos.y + 1.0, spawnZ, 12, 0.3, 0.5, 0.3, 0.05);
        }
    }

    @Override
    public int getCooldownTicks() {
        return 300;
    }

    @Override
    public String getTrimId() {
        return "vex";
    }

    @Override
    public String getDisplayName() {
        return "Summon Vex Spirits";
    }
}
