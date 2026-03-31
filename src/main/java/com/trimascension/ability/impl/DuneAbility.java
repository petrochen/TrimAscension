package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class DuneAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.BRUSH_SAND, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 center = player.position();
        double radius = 8.0;

        // Apply Blindness and Wither I (as 2 damage/sec proxy) to all entities in range
        AABB searchBox = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        List<Entity> nearby = world.getEntities(player, searchBox);

        for (Entity entity : nearby) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (target.position().distanceTo(center) > radius) continue;

            // Blindness for 4 seconds (80 ticks)
            target.addEffect(new MobEffectInstance(
                    MobEffects.BLINDNESS, 80, 0, false, true));
            // Wither I for 4 seconds (80 ticks) — ~2 damage per second proxy
            target.addEffect(new MobEffectInstance(
                    MobEffects.WITHER, 80, 0, false, true));
        }

        // Sandy-colored DUST particles in sphere around player (color as ARGB int: R=0xF0, G=0xC8, B=0x73)
        DustParticleOptions sandDust = new DustParticleOptions(0xFFF0C873, 1.5f);
        ParticleHelper.spawnSphere(world, center.add(0, 1.0, 0), radius * 0.5, 50, sandDust);
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "dune";
    }

    @Override
    public String getDisplayName() {
        return "Sandstorm";
    }
}
