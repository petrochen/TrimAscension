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

public class CoastAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.TURTLE_EGG_BREAK, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Resistance IV (amplifier 3) for 8 seconds (160 ticks)
        player.addEffect(new MobEffectInstance(
                MobEffects.RESISTANCE, 160, 3, false, true));

        // Slowness IV (amplifier 3) for 8 seconds (160 ticks)
        player.addEffect(new MobEffectInstance(
                MobEffects.SLOWNESS, 160, 3, false, true));

        // DRIPPING_WATER particles sphere around player
        Vec3 pos = player.position();
        ParticleHelper.spawnSphere(world, pos.add(0, 1.0, 0), 1.5, 30, ParticleTypes.DRIPPING_WATER);
    }

    @Override
    public int getCooldownTicks() {
        return 300;
    }

    @Override
    public String getTrimId() {
        return "coast";
    }

    @Override
    public String getDisplayName() {
        return "Turtle Shell";
    }
}
