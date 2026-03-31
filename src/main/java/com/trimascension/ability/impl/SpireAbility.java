package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class SpireAbility extends TrimAbility {

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 1.0f);
        Vec3 center = player.position();
        double radius = 6.0;

        // Apply Slowness V + Mining Fatigue III to enemies within 6 blocks for 5 seconds
        AABB searchBox = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        List<Entity> nearby = world.getEntities(player, searchBox);
        List<LivingEntity> affected = new ArrayList<>();

        for (Entity entity : nearby) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (target.position().distanceTo(center) > radius) continue;

            // Slowness V (amplifier 4), 100 ticks = 5 seconds
            target.addEffect(new MobEffectInstance(
                    MobEffects.SLOWNESS, 100, 4, false, true));
            // Mining Fatigue III (amplifier 2), 100 ticks = 5 seconds
            target.addEffect(new MobEffectInstance(
                    MobEffects.MINING_FATIGUE, 100, 2, false, true));
            affected.add(target);
        }

        // SNOWFLAKE particles burst
        ParticleHelper.spawnBurst(world, center.add(0, 1.0, 0), 40, ParticleTypes.SNOWFLAKE);

        // Place temporary ice blocks around each affected enemy (at their feet)
        for (LivingEntity target : affected) {
            BlockPos targetPos = target.blockPosition();
            // Place ice in a small ring around the target at foot level
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    BlockPos icePos = targetPos.offset(dx, 0, dz);
                    if (world.getBlockState(icePos).isAir()) {
                        world.setBlockAndUpdate(icePos, Blocks.ICE.defaultBlockState());
                        // Schedule block removal after 5 seconds (100 ticks)
                        world.getBlockTicks().schedule(world.createTick(icePos, Blocks.ICE, 100));
                    }
                }
            }
        }
    }

    @Override
    public int getCooldownTicks() {
        return 240;
    }

    @Override
    public String getTrimId() {
        return "spire";
    }

    @Override
    public String getDisplayName() {
        return "Ice Prison";
    }
}
