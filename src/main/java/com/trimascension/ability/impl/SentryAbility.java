package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

public class SentryAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.0f, 1.0f);

        // Resistance IV for 5 seconds (100 ticks), amplifier 3 = level IV
        player.addEffect(new MobEffectInstance(
                MobEffects.RESISTANCE, 100, 3, false, true));

        // Spawn shield particles in a ring around the player
        Vec3 pos = player.position();
        int particleCount = 24;
        for (int i = 0; i < particleCount; i++) {
            double angle = (2 * Math.PI * i) / particleCount;
            double x = pos.x + Math.cos(angle) * 1.2;
            double z = pos.z + Math.sin(angle) * 1.2;
            world.sendParticles(ParticleTypes.ENCHANT,
                    x, pos.y + 1.0, z,
                    2, 0.0, 0.1, 0.0, 0.05);
        }

        // Sphere of ENCHANT particles around the player
        ParticleHelper.spawnSphere(world, pos.add(0, 1.0, 0), 1.5, 30, ParticleTypes.ENCHANT);
    }

    @Override
    public int getCooldownTicks() {
        return 200;
    }

    @Override
    public String getTrimId() {
        return "sentry";
    }

    @Override
    public String getDisplayName() {
        return "Guardian Shield";
    }
}
