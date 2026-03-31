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

public class SilenceAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Invisibility for 10 seconds (200 ticks)
        player.addEffect(new MobEffectInstance(
                MobEffects.INVISIBILITY, 200, 0, false, true));

        // Speed I for 10 seconds (200 ticks), amplifier 0 = level I
        player.addEffect(new MobEffectInstance(
                MobEffects.SPEED, 200, 0, false, true));

        // REVERSE_PORTAL particles poof around player
        Vec3 pos = player.position();
        ParticleHelper.spawnBurst(world, pos.add(0, 1.0, 0), 30, ParticleTypes.REVERSE_PORTAL);
    }

    @Override
    public int getCooldownTicks() {
        return 300;
    }

    @Override
    public String getTrimId() {
        return "silence";
    }

    @Override
    public String getDisplayName() {
        return "Invisibility Phase";
    }
}
